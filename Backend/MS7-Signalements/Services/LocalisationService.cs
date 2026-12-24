
using System.Net;
using System.Net.Http;

namespace MS7_Signalements_Communautaires.Services
{
    public class LocalisationService
    {
        private readonly HttpClient _httpClient;

        public LocalisationService(HttpClient httpClient)
        {
            _httpClient = httpClient;
        }

        public async Task<bool> VilleExisteAsync(int villeId)
        {
            var response = await _httpClient.GetAsync(
                $"http://localhost:8081/api/villes/{villeId}"
            );

            // Si MS1 retourne 404 : la ville n'existe pas
            if (response.StatusCode == HttpStatusCode.NotFound)
            {
                return false;
            }

            // Si MS1 retourne une autre erreur (500, 503...)
            // une exception sera déclenchée
            response.EnsureSuccessStatusCode();

            // Si MS1 retourne 200 : la ville existe
            return true;
        }
    }
}
