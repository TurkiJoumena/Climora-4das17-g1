using System.ComponentModel.DataAnnotations;
using MS7_Signalements_Communautaires.Enums;

namespace MS7_Signalements_Communautaires.Models
{
    public class Signalement
    {
        [Key]
        public int Id { get; set; }

        [Required]
        [MaxLength(64)]
        public string UserId { get; set; } = string.Empty;

        public int VilleId { get; set; }

        [Required]
        public TypePhenomene Type { get; set; }

        public StatutSignalement Statut { get; set; }
            = StatutSignalement.EN_ATTENTE;

        public DateTime DateCreation { get; set; }
            = DateTime.UtcNow;

        // Relation : un signalement possède plusieurs votes
        public ICollection<Vote> Votes { get; set; }
            = new List<Vote>();

        // Relation : un signalement possède plusieurs modérations
        public ICollection<Moderation> Moderations { get; set; }
            = new List<Moderation>();
    }
}
