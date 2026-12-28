using MS7_Signalements_Communautaires.Enums;

namespace MS7_Signalements_Communautaires.DTOs
{
    public class ModerationResponseDto
    {
        public int Id { get; set; }

        public string AdminId { get; set; } = string.Empty;

        public ActionModeration Action { get; set; }

        public DateTime DateModeration { get; set; }

        public int SignalementId { get; set; }
    }
}
