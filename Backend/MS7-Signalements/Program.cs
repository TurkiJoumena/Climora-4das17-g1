using Microsoft.EntityFrameworkCore;
using MS7_Signalements_Communautaires.Data;
using MS7_Signalements_Communautaires.Services;
using Steeltoe.Discovery.Eureka;

var builder = WebApplication.CreateBuilder(args);

// Connexion à MySQL / MariaDB
var connectionString = builder.Configuration
    .GetConnectionString("DefaultConnection");

builder.Services.AddDbContext<ApplicationDbContext>(options =>
    options.UseMySql(
        connectionString,
        ServerVersion.AutoDetect(connectionString)
    )
);

// Enregistrement du microservice MS7 dans Eureka
builder.Services.AddEurekaDiscoveryClient();

// Services métier
builder.Services.AddScoped<SignalementService>();
builder.Services.AddScoped<SignalementPublisher>();   // envoi RabbitMQ vers MS4

// Les enums sont lus et écrits en texte (ex. "PLUIE_FORTE")
builder.Services.AddControllers()
    .AddJsonOptions(o => o.JsonSerializerOptions.Converters.Add(
        new System.Text.Json.Serialization.JsonStringEnumConverter()));

builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();
builder.Services.AddHttpClient();
builder.Services.AddHttpClient<LocalisationService>();   // MS1
builder.Services.AddHttpClient<MeteoService>();          // MS3

var app = builder.Build();

// Création des tables au démarrage (MySQL peut mettre quelques secondes à être prêt)
using (var scope = app.Services.CreateScope())
{
    var db = scope.ServiceProvider.GetRequiredService<ApplicationDbContext>();

    for (var essai = 1; essai <= 15; essai++)
    {
        try
        {
            await db.Database.MigrateAsync();
            Console.WriteLine("Base MySQL prete (migrations appliquees).");
            break;
        }
        catch (Exception ex)
        {
            Console.WriteLine($"MySQL pas pret (essai {essai}/15) : {ex.Message}");
            if (essai == 15) throw;
            await Task.Delay(4000);
        }
    }
}

// Swagger toujours actif (tests, démonstration, captures)
app.UseSwagger();
app.UseSwaggerUI();

app.UseAuthorization();
app.MapControllers();

app.Run();
