using System.Security.Claims;
using System.Text.Json;
using Microsoft.AspNetCore.Authentication.JwtBearer;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;
using Microsoft.OpenApi;
using MS7_Signalements_Communautaires.Data;
using MS7_Signalements_Communautaires.Services;
using Steeltoe.Configuration.ConfigServer;
using Steeltoe.Discovery.Eureka;

var builder = WebApplication.CreateBuilder(args);

// configuration commune lue dans le config server (Spring:Cloud:Config:Uri, dans docker http://config-server:8888)
builder.AddConfigServer();

// Connexion à MySQL / MariaDB
var connectionString = builder.Configuration
    .GetConnectionString("DefaultConnection");

builder.Services.AddDbContext<ApplicationDbContext>(options =>
    options.UseMySql(
        connectionString,
        ServerVersion.AutoDetect(connectionString)
    )
);

// ---------- Sécurité Keycloak (jeton JWT) ----------
// Issuer = adresse écrite dans le jeton (localhost:8180 vu du navigateur)
// MetadataAddress = adresse que MS7 utilise pour lire les clés (en Docker : le nom du service keycloak)
var keycloakIssuer = builder.Configuration["Keycloak:Issuer"]
    ?? "http://localhost:8180/realms/climora";
var keycloakMetadata = builder.Configuration["Keycloak:MetadataAddress"]
    ?? $"{keycloakIssuer}/.well-known/openid-configuration";

builder.Services
    .AddAuthentication(JwtBearerDefaults.AuthenticationScheme)
    .AddJwtBearer(options =>
    {
        options.MetadataAddress = keycloakMetadata;
        options.RequireHttpsMetadata = false;
        options.MapInboundClaims = false;   // on garde "sub" tel quel
        options.TokenValidationParameters = new TokenValidationParameters
        {
            ValidIssuer = keycloakIssuer,
            ValidateAudience = false,
            RoleClaimType = ClaimTypes.Role
        };
        options.Events = new JwtBearerEvents
        {
            // Les rôles Keycloak sont dans realm_access.roles : on les transforme en rôles .NET
            OnTokenValidated = context =>
            {
                var identity = context.Principal?.Identity as ClaimsIdentity;
                var realmAccess = identity?.FindFirst("realm_access")?.Value;
                if (identity != null && !string.IsNullOrEmpty(realmAccess))
                {
                    using var doc = JsonDocument.Parse(realmAccess);
                    if (doc.RootElement.TryGetProperty("roles", out var roles))
                    {
                        foreach (var role in roles.EnumerateArray())
                        {
                            var nom = role.GetString();
                            if (!string.IsNullOrEmpty(nom))
                                identity.AddClaim(new Claim(ClaimTypes.Role, nom));
                        }
                    }
                }
                return Task.CompletedTask;
            }
        };
    });
builder.Services.AddAuthorization();

// Enregistrement du microservice MS7 dans Eureka
builder.Services.AddEurekaDiscoveryClient();

// Services métier
builder.Services.AddScoped<SignalementService>();
builder.Services.AddScoped<SignalementPublisher>();   // envoi RabbitMQ vers MS4

// Erreurs au format standard Problem Details (RFC 7807)
builder.Services.AddProblemDetails();

// Les enums sont lus et écrits en texte (ex. "PLUIE_FORTE")
builder.Services.AddControllers()
    .AddJsonOptions(o => o.JsonSerializerOptions.Converters.Add(
        new System.Text.Json.Serialization.JsonStringEnumConverter()));

builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen(options =>
{
    // bouton "Authorize" : on colle le jeton Keycloak (sans le mot Bearer)
    options.AddSecurityDefinition("Bearer", new OpenApiSecurityScheme
    {
        Type = SecuritySchemeType.Http,
        Scheme = "bearer",
        BearerFormat = "JWT",
        Description = "Jeton JWT Keycloak (realm climora)"
    });
    options.AddSecurityRequirement(document => new OpenApiSecurityRequirement
    {
        [new OpenApiSecuritySchemeReference("Bearer", document)] = []
    });
});
builder.Services.AddHttpClient();
builder.Services.AddHttpClient<LocalisationService>();   // MS1
builder.Services.AddHttpClient<MeteoService>();          // MS3

var app = builder.Build();

// reponse du config server au demarrage, visible dans les logs
Console.WriteLine("Config server : " + (app.Configuration["info:configuration:fichier"]
    ?? app.Configuration["info:configuration:serveur"] ?? "pas de reponse"));

// Erreurs non prévues : réponse Problem Details (sans trace technique)
app.UseExceptionHandler();

// Creation des tables au demarrage (MySQL peut mettre quelques secondes a etre pret)
for (var essai = 1; essai <= 20; essai++)
{
    try
    {
        using var scope = app.Services.CreateScope();
        var db = scope.ServiceProvider.GetRequiredService<ApplicationDbContext>();
        await db.Database.MigrateAsync();
        Console.WriteLine("Base MySQL prete (migrations appliquees).");
        break;
    }
    catch (Exception ex)
    {
        Console.WriteLine($"MySQL pas pret (essai {essai}/20) : {ex.Message}");
        if (essai == 20) throw;
        await Task.Delay(4000);
    }
}

// Swagger toujours actif (tests, démonstration, captures)
app.UseSwagger();
app.UseSwaggerUI();

app.UseAuthentication();
app.UseAuthorization();
app.MapControllers();

// Adresse de santé annoncée à Eureka
app.MapGet("/health", () => Results.Ok(new { status = "UP" })).AllowAnonymous();

app.Run();
