using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MS7_Signalements_Communautaires.DTOs;
using MS7_Signalements_Communautaires.Services;
using MS7_Signalements_Communautaires.Enums;
using System.Net.Http;

namespace MS7_Signalements_Communautaires.Controllers
{
    [ApiController]
    [Route("api/signalements")]
    public class SignalementsController : ControllerBase
    {
        private readonly SignalementService _service;
        private readonly MeteoService _meteo;

        public SignalementsController(SignalementService service, MeteoService meteo)
        {
            _service = service;
            _meteo = meteo;
        }

        // Identifiant Keycloak de l'utilisateur connecté (claim "sub" du jeton)
        private string UtilisateurId() =>
            User.FindFirst("sub")?.Value ?? "inconnu";

        // Erreur au format Problem Details (+ champ "message" lu par le front)
        private ObjectResult Erreur(int statut, string titre, string detail)
        {
            var pd = new ProblemDetails
            {
                Status = statut,
                Title = titre,
                Detail = detail,
                Instance = HttpContext.Request.Path
            };
            pd.Extensions["message"] = detail;

            return new ObjectResult(pd)
            {
                StatusCode = statut,
                ContentTypes = { "application/problem+json" }
            };
        }

        // GET : api/signalements   (public)
        [AllowAnonymous]
        [HttpGet]
        [ProducesResponseType(typeof(List<SignalementResponseDto>), StatusCodes.Status200OK)]
        public async Task<IActionResult> GetAll(
            [FromQuery] int? villeId,
            [FromQuery] StatutSignalement? statut)
        {
            var signalements = await _service.GetAllAsync(villeId, statut);

            return Ok(signalements);
        }

        // GET : api/signalements/5   (public)
        [AllowAnonymous]
        [HttpGet("{id}")]
        [ProducesResponseType(typeof(SignalementResponseDto), StatusCodes.Status200OK)]
        [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status404NotFound)]
        public async Task<IActionResult> GetById(int id)
        {
            var signalement = await _service.GetByIdAsync(id);

            if (signalement == null)
                return Erreur(404, "Signalement introuvable", "Signalement introuvable.");

            return Ok(signalement);
        }

        // POST : api/signalements   (utilisateur connecté)
        [Authorize]
        [HttpPost]
        [ProducesResponseType(typeof(SignalementResponseDto), StatusCodes.Status201Created)]
        [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status400BadRequest)]
        [ProducesResponseType(StatusCodes.Status401Unauthorized)]
        [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status503ServiceUnavailable)]
        public async Task<IActionResult> Create(
            [FromBody] SignalementCreateDto dto)
        {
            try
            {
                var signalement = await _service.CreateAsync(dto, UtilisateurId());

                // La ville n'existe pas dans MS1
                if (signalement == null)
                {
                    return Erreur(400, "Ville inconnue",
                        "La ville spécifiée n'existe pas dans MS1.");
                }

                // La ville existe : signalement créé
                return CreatedAtAction(
                    nameof(GetById),
                    new { id = signalement.Id },
                    signalement
                );
            }
            catch (HttpRequestException)
            {
                // MS1 est indisponible
                return Erreur(503, "Service indisponible",
                    "Le service MS1 Localisation est indisponible. Réessayez plus tard.");
            }
        }

        // POST : api/signalements/5/votes   (utilisateur connecté)
        [Authorize]
        [HttpPost("{id}/votes")]
        [ProducesResponseType(StatusCodes.Status200OK)]
        [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status400BadRequest)]
        [ProducesResponseType(StatusCodes.Status401Unauthorized)]
        [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status404NotFound)]
        public async Task<IActionResult> AddVote(
            int id,
            [FromBody] VoteCreateDto dto)
        {
            var resultat = await _service.AddVoteAsync(id, dto, UtilisateurId());

            if (resultat == "SIGNALEMENT_INTROUVABLE")
                return Erreur(404, "Signalement introuvable", "Signalement introuvable.");

            if (resultat == "VOTE_DEJA_EXISTANT")
                return Erreur(400, "Vote en double",
                    "Vous avez déjà voté pour ce signalement.");

            return Ok(new
            {
                message = "Vote enregistré avec succès."
            });
        }

        // POST : api/signalements/5/moderations   (ADMIN)
        [Authorize(Roles = "ADMIN")]
        [HttpPost("{id}/moderations")]
        [ProducesResponseType(StatusCodes.Status200OK)]
        [ProducesResponseType(StatusCodes.Status401Unauthorized)]
        [ProducesResponseType(StatusCodes.Status403Forbidden)]
        [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status404NotFound)]
        public async Task<IActionResult> AddModeration(
            int id,
            [FromBody] ModerationCreateDto dto)
        {
            var result = await _service.AddModerationAsync(id, dto, UtilisateurId());

            if (!result)
                return Erreur(404, "Signalement introuvable", "Signalement introuvable.");

            return Ok(new { message = "Modération effectuée avec succès." });
        }

        // GET : api/signalements/5/moderations   (ADMIN)
        [Authorize(Roles = "ADMIN")]
        [HttpGet("{id}/moderations")]
        [ProducesResponseType(typeof(List<ModerationResponseDto>), StatusCodes.Status200OK)]
        [ProducesResponseType(StatusCodes.Status401Unauthorized)]
        [ProducesResponseType(StatusCodes.Status403Forbidden)]
        [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status404NotFound)]
        public async Task<IActionResult> GetModerations(int id)
        {
            var moderations = await _service.GetModerationsBySignalementIdAsync(id);

            if (moderations == null)
                return Erreur(404, "Signalement introuvable", "Signalement introuvable.");

            return Ok(moderations);
        }

        // DELETE : api/signalements/5   (ADMIN)
        [Authorize(Roles = "ADMIN")]
        [HttpDelete("{id}")]
        [ProducesResponseType(StatusCodes.Status204NoContent)]
        [ProducesResponseType(StatusCodes.Status401Unauthorized)]
        [ProducesResponseType(StatusCodes.Status403Forbidden)]
        [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status404NotFound)]
        public async Task<IActionResult> Delete(int id)
        {
            var supprime = await _service.DeleteAsync(id);

            if (!supprime)
                return Erreur(404, "Signalement introuvable", "Signalement introuvable.");

            return NoContent();
        }

        // GET : api/signalements/5/contexte  (public : signalement + météo actuelle via MS3)
        [AllowAnonymous]
        [HttpGet("{id}/contexte")]
        [ProducesResponseType(StatusCodes.Status200OK)]
        [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status404NotFound)]
        [ProducesResponseType(typeof(ProblemDetails), StatusCodes.Status503ServiceUnavailable)]
        public async Task<IActionResult> GetContexte(int id)
        {
            var signalement = await _service.GetByIdAsync(id);
            if (signalement == null)
                return Erreur(404, "Signalement introuvable", "Signalement introuvable.");

            try
            {
                var meteo = await _meteo.GetActuelleAsync(signalement.VilleId);
                return Ok(new { signalement, meteoActuelle = meteo });
            }
            catch (HttpRequestException)
            {
                return Erreur(503, "Service indisponible",
                    "Le service MS3 Météo est indisponible.");
            }
        }
    }
}
