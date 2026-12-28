using Microsoft.EntityFrameworkCore;
using MS7_Signalements_Communautaires.Data;
using MS7_Signalements_Communautaires.DTOs;
using MS7_Signalements_Communautaires.Enums;
using MS7_Signalements_Communautaires.Models;

namespace MS7_Signalements_Communautaires.Services
{
    public class SignalementService
    {
        private readonly ApplicationDbContext _context;
        private readonly LocalisationService _localisationService;
        private readonly SignalementPublisher _publisher;

        public SignalementService(
            ApplicationDbContext context,
            LocalisationService localisationService,
            SignalementPublisher publisher)
        {
            _context = context;
            _localisationService = localisationService;
            _publisher = publisher;
        }

        // 1. Récupérer tous les signalements
        public async Task<List<SignalementResponseDto>> GetAllAsync(
            int? villeId,
            StatutSignalement? statut)
        {
            var query = _context.Signalements.AsQueryable();

            if (villeId.HasValue)
            {
                query = query.Where(s => s.VilleId == villeId.Value);
            }

            if (statut.HasValue)
            {
                query = query.Where(s => s.Statut == statut.Value);
            }

            return await query
                .Select(s => new SignalementResponseDto
                {
                    Id = s.Id,
                    UserId = s.UserId,
                    VilleId = s.VilleId,
                    Type = s.Type,
                    Statut = s.Statut,
                    DateCreation = s.DateCreation
                })
                .ToListAsync();
        }

        // 2. Récupérer un signalement par son ID
        public async Task<SignalementResponseDto?> GetByIdAsync(int id)
        {
            return await _context.Signalements
                .Where(s => s.Id == id)
                .Select(s => new SignalementResponseDto
                {
                    Id = s.Id,
                    UserId = s.UserId,
                    VilleId = s.VilleId,
                    Type = s.Type,
                    Statut = s.Statut,
                    DateCreation = s.DateCreation
                })
                .FirstOrDefaultAsync();
        }

        // 3. Créer un signalement avec vérification de la ville dans MS1
        public async Task<SignalementResponseDto?> CreateAsync(
            SignalementCreateDto dto,
            string userId)
        {
            bool villeExiste;

            try
            {
                villeExiste = await _localisationService
                    .VilleExisteAsync(dto.VilleId);
            }
            catch (HttpRequestException)
            {
                throw new HttpRequestException(
                    "Le service MS1 Localisation est indisponible."
                );
            }

            if (!villeExiste)
                return null;

            // Enregistrer le signalement si la ville existe
            var signalement = new Signalement
            {
                UserId = userId,
                VilleId = dto.VilleId,
                Type = dto.Type,
                Statut = StatutSignalement.EN_ATTENTE,
                DateCreation = DateTime.UtcNow
            };

            _context.Signalements.Add(signalement);
            await _context.SaveChangesAsync();

            return new SignalementResponseDto
            {
                Id = signalement.Id,
                UserId = signalement.UserId,
                VilleId = signalement.VilleId,
                Type = signalement.Type,
                Statut = signalement.Statut,
                DateCreation = signalement.DateCreation
            };
        }

        // 4. Ajouter un vote avec protection contre les doublons
        public async Task<string> AddVoteAsync(
            int signalementId,
            VoteCreateDto dto,
            string userId)
        {
            var signalement = await _context.Signalements
                .FindAsync(signalementId);

            if (signalement == null)
                return "SIGNALEMENT_INTROUVABLE";

            var voteExiste = await _context.Votes
                .AnyAsync(v =>
                    v.SignalementId == signalementId &&
                    v.UserId == userId);

            if (voteExiste)
                return "VOTE_DEJA_EXISTANT";

            var vote = new Vote
            {
                UserId = userId,
                Valeur = dto.Valeur,
                SignalementId = signalementId
            };

            _context.Votes.Add(vote);
            await _context.SaveChangesAsync();

            return "VOTE_ENREGISTRE";
        }

        // 5. Ajouter une modération
        public async Task<bool> AddModerationAsync(
            int signalementId,
            ModerationCreateDto dto,
            string adminId)
        {
            var signalement = await _context.Signalements
                .FindAsync(signalementId);

            if (signalement == null)
                return false;

            var moderation = new Moderation
            {
                AdminId = adminId,
                Action = dto.Action,
                SignalementId = signalementId,
                DateModeration = DateTime.UtcNow
            };

            if (dto.Action == ActionModeration.VALIDER)
            {
                signalement.Statut = StatutSignalement.CONFIRME;
            }
            else if (dto.Action == ActionModeration.SUPPRIMER)
            {
                signalement.Statut = StatutSignalement.REJETE;
            }

            _context.Moderations.Add(moderation);
            await _context.SaveChangesAsync();

            // Signalement confirme : prevenir MS4 (RabbitMQ)
            if (dto.Action == ActionModeration.VALIDER)
            {
                await _publisher.PublierAsync(
                    signalement.VilleId,
                    $"{signalement.Type} confirmé par la modération");
            }

            return true;
        }

        // 6. Récupérer l'historique des modérations
        public async Task<List<ModerationResponseDto>?>
            GetModerationsBySignalementIdAsync(int signalementId)
        {
            var signalementExiste = await _context.Signalements
                .AnyAsync(s => s.Id == signalementId);

            if (!signalementExiste)
                return null;

            return await _context.Moderations
                .Where(m => m.SignalementId == signalementId)
                .Select(m => new ModerationResponseDto
                {
                    Id = m.Id,
                    AdminId = m.AdminId,
                    Action = m.Action,
                    DateModeration = m.DateModeration,
                    SignalementId = m.SignalementId
                })
                .ToListAsync();
        }

        // 7. Supprimer un signalement (avec ses votes et ses modérations)
        public async Task<bool> DeleteAsync(int signalementId)
        {
            var signalement = await _context.Signalements
                .FindAsync(signalementId);

            if (signalement == null)
                return false;

            _context.Votes.RemoveRange(
                _context.Votes.Where(v => v.SignalementId == signalementId));
            _context.Moderations.RemoveRange(
                _context.Moderations.Where(m => m.SignalementId == signalementId));
            _context.Signalements.Remove(signalement);

            await _context.SaveChangesAsync();
            return true;
        }
    }
}
