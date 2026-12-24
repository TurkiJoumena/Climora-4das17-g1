
using System.ComponentModel.DataAnnotations;
using MS7_Signalements_Communautaires.Enums;

namespace MS7_Signalements_Communautaires.DTOs
{
    public class ModerationCreateDto
    {
        [Range(1, int.MaxValue)]
        public int AdminId { get; set; }

        [EnumDataType(typeof(ActionModeration))]
        public ActionModeration Action { get; set; }
    }
}
