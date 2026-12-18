
using System.ComponentModel.DataAnnotations;
using MS7_Signalements_Communautaires.Enums;

namespace MS7_Signalements_Communautaires.DTOs
{
    public class SignalementCreateDto
    {
        [Range(1, int.MaxValue)]
        public int UserId { get; set; }

        [Range(1, int.MaxValue)]
        public int VilleId { get; set; }

        [EnumDataType(typeof(TypePhenomene))]
        public TypePhenomene Type { get; set; }
    }
}
