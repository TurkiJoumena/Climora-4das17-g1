using System.ComponentModel.DataAnnotations;
using MS7_Signalements_Communautaires.Enums;

namespace MS7_Signalements_Communautaires.Models
{
    public class Vote
    {
        [Key]
        public int Id { get; set; }

        [Required]
        [MaxLength(64)]
        public string UserId { get; set; } = string.Empty;

        public ValeurVote Valeur { get; set; }

        public int SignalementId { get; set; }

        public Signalement? Signalement { get; set; }
    }
}
