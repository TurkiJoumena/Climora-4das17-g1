namespace MS7_Signalements_Communautaires.Services
{
    public class MeteoActuelleDto
    {
        public string? VilleId { get; set; }
        public string? NomVille { get; set; }
        public double Temperature { get; set; }
        public double Humidite { get; set; }
        public double VitesseVent { get; set; }
        public double Pression { get; set; }
        public string? Condition { get; set; }
        public DateTime? DateMesure { get; set; }
    }

    public class MeteoService
    {
        private readonly HttpClient _http;
        private readonly string _baseUrl;

        public MeteoService(HttpClient http, IConfiguration config)
        {
            _http = http;
            _baseUrl = config["Services:Ms3Url"] ?? "http://localhost:8083";
        }

        // null = pas de météo pour cette ville (404) ; HttpRequestException = MS3 indisponible
        public async Task<MeteoActuelleDto?> GetActuelleAsync(int villeId)
        {
            var response = await _http.GetAsync(
                $"{_baseUrl}/api/meteo/villes/{villeId}/actuelle");

            if (response.StatusCode == System.Net.HttpStatusCode.NotFound)
                return null;

            response.EnsureSuccessStatusCode();
            return await response.Content.ReadFromJsonAsync<MeteoActuelleDto>();
        }
    }
}
