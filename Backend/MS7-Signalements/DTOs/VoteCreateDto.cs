
using System.ComponentModel.DataAnnotations;
using MS7_Signalements_Communautaires.Enums;

namespace MS7_Signalements_Communautaires.DTOs
{
    public class VoteCreateDto
    {
        [Range(1, int.MaxValue)]
        public int UserId { get; set; }

        [EnumDataType(typeof(ValeurVote))]
        public ValeurVote Valeur { get; set; }
    }
}
