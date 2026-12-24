
using Microsoft.EntityFrameworkCore;
using MS7_Signalements_Communautaires.Data;
using MS7_Signalements_Communautaires.Services;
using Steeltoe.Discovery.Eureka;
var builder = WebApplication.CreateBuilder(args);

// Connexion à MariaDB / MySQL

var connectionString = builder.Configuration
    .GetConnectionString("DefaultConnection");

builder.Services.AddDbContext<ApplicationDbContext>(options =>
    options.UseMySql(
        connectionString,
        ServerVersion.AutoDetect(connectionString)
    )
);
// Enregistrement du service des signalements
// Enregistrement du microservice MS7 dans Eureka
builder.Services.AddEurekaDiscoveryClient();
builder.Services.AddScoped<SignalementService>();
builder.Services.AddScoped<SignalementPublisher>();
builder.Services.AddControllers()
    .AddJsonOptions(o => o.JsonSerializerOptions.Converters.Add(
        new System.Text.Json.Serialization.JsonStringEnumConverter()));
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();
builder.Services.AddHttpClient();
builder.Services.AddHttpClient<LocalisationService>();
builder.Services.AddHttpClient<MeteoService>();
var app = builder.Build();
// Test de connexion à MariaDB
using (var scope = app.Services.CreateScope())
{
    var db = scope.ServiceProvider
        .GetRequiredService<ApplicationDbContext>();

    try
    {
        bool connected = await db.Database.CanConnectAsync();
        Console.WriteLine(
            connected
                ? "Connexion MariaDB réussie !"
                : "Impossible de se connecter à MariaDB."
        );
    }
    catch (Exception ex)
    {
        Console.WriteLine("Erreur MariaDB : " + ex.Message);
    }
}

if (app.Environment.IsDevelopment())
{
    app.UseSwagger();
    app.UseSwaggerUI();
}

app.UseAuthorization();
app.MapControllers();

app.Run();
