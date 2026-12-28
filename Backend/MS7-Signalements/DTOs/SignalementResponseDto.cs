using MS7_Signalements_Communautaires.Enums;

namespace MS7_Signalements_Communautaires.DTOs
{
    public class SignalementResponseDto
    {
        public int Id { get; set; }

        public string UserId { get; set; } = string.Empty;

        public int VilleId { get; set; }

        public TypePhenomene Type { get; set; }

        public StatutSignalement Statut { get; set; }

        public DateTime DateCreation { get; set; }
    }
}
