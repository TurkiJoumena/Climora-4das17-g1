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

        // GET : api/signalements
        [HttpGet]
        public async Task<IActionResult> GetAll(
            [FromQuery] int? villeId,
            [FromQuery] StatutSignalement? statut)
        {
            var signalements = await _service.GetAllAsync(villeId, statut);

            return Ok(signalements);
        }

        // GET : api/signalements/5
        [HttpGet("{id}")]
        public async Task<IActionResult> GetById(int id)
        {
            var signalement = await _service.GetByIdAsync(id);

            if (signalement == null)
                return NotFound(new { message = "Signalement introuvable." });

            return Ok(signalement);
        }

        // POST : api/signalements
        [HttpPost]
        public async Task<IActionResult> Create(
            [FromBody] SignalementCreateDto dto)
        {
            try
            {
                var signalement = await _service.CreateAsync(dto);

                // La ville n'existe pas dans MS1
                if (signalement == null)
                {
                    return BadRequest(new
                    {
                        message = "La ville spécifiée n'existe pas dans MS1."
                    });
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
                return StatusCode(503, new
                {
                    message = "Le service MS1 Localisation est indisponible. Réessayez plus tard."
                });
            }
        }

        // POST : api/signalements/5/votes
        [HttpPost("{id}/votes")]
        public async Task<IActionResult> AddVote(
            int id,
            [FromBody] VoteCreateDto dto)
        {
            var resultat = await _service.AddVoteAsync(id, dto);

            if (resultat == "SIGNALEMENT_INTROUVABLE")
            {
                return NotFound(new
                {
                    message = "Signalement introuvable."
                });
            }

            if (resultat == "VOTE_DEJA_EXISTANT")
            {
                return BadRequest(new
                {
                    message = "Vous avez déjà voté pour ce signalement."
                });
            }

            return Ok(new
            {
                message = "Vote enregistré avec succès."
            });
        }

        // POST : api/signalements/5/moderations
        [HttpPost("{id}/moderations")]
        public async Task<IActionResult> AddModeration(
            int id,
            [FromBody] ModerationCreateDto dto)
        {
            var result = await _service.AddModerationAsync(id, dto);

            if (!result)
                return NotFound(new { message = "Signalement introuvable." });

            return Ok(new { message = "Modération effectuée avec succès." });
        }

        // GET : api/signalements/5/moderations
        [HttpGet("{id}/moderations")]
        public async Task<IActionResult> GetModerations(int id)
        {
            var moderations = await _service.GetModerationsBySignalementIdAsync(id);

            if (moderations == null)
            {
                return NotFound(new
                {
                    message = "Signalement introuvable."
                });
            }

            return Ok(moderations);
        }

        // GET : api/signalements/5/contexte  (signalement + météo actuelle via MS3)
        [HttpGet("{id}/contexte")]
        public async Task<IActionResult> GetContexte(int id)
        {
            var signalement = await _service.GetByIdAsync(id);
            if (signalement == null)
                return NotFound(new { message = "Signalement introuvable." });

            try
            {
                var meteo = await _meteo.GetActuelleAsync(signalement.VilleId);
                return Ok(new { signalement, meteoActuelle = meteo });
            }
            catch (HttpRequestException)
            {
                return StatusCode(503, new
                {
                    message = "Le service MS3 Météo est indisponible."
                });
            }
        }
    }
}
