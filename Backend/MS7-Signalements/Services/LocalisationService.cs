using System.Net;
using System.Net.Http;

namespace MS7_Signalements_Communautaires.Services
{
    public class LocalisationService
    {
        private readonly HttpClient _httpClient;
        private readonly string _baseUrl;

        public LocalisationService(HttpClient httpClient, IConfiguration config)
        {
            _httpClient = httpClient;
            _baseUrl = config["Services:Ms1Url"] ?? "http://localhost:8081";
        }

        public async Task<bool> VilleExisteAsync(int villeId)
        {
            var response = await _httpClient.GetAsync(
                $"{_baseUrl}/api/villes/{villeId}"
            );

            // Si MS1 retourne 404 : la ville n'existe pas
            if (response.StatusCode == HttpStatusCode.NotFound)
            {
                return false;
            }

            // Autre erreur (500, 503...) : une exception sera déclenchée
            response.EnsureSuccessStatusCode();

            // Si MS1 retourne 200 : la ville existe
            return true;
        }
    }
}
