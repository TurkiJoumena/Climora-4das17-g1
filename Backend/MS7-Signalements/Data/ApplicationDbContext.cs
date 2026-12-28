using Microsoft.EntityFrameworkCore;
using MS7_Signalements_Communautaires.Models;

namespace MS7_Signalements_Communautaires.Data
{
    public class ApplicationDbContext : DbContext
    {
        public ApplicationDbContext(DbContextOptions<ApplicationDbContext> options)
            : base(options)
        {
        }

        public DbSet<Signalement> Signalements { get; set; }
        public DbSet<Vote> Votes { get; set; }
        public DbSet<Moderation> Moderations { get; set; }
    }
}
