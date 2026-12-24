
using System.ComponentModel.DataAnnotations;
using MS7_Signalements_Communautaires.Enums;

namespace MS7_Signalements_Communautaires.Models
{
    public class Moderation
    {
        [Key]
        public int Id { get; set; }

        public int AdminId { get; set; }

        public ActionModeration Action { get; set; }

        public DateTime DateModeration { get; set; }
            = DateTime.UtcNow;

        public int SignalementId { get; set; }

        public Signalement? Signalement { get; set; }
    }
}
