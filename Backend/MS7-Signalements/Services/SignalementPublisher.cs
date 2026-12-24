using System.Text;
using RabbitMQ.Client;

namespace MS7_Signalements_Communautaires.Services
{
    public class SignalementPublisher
    {
        private const string Queue = "signalementQueue";
        private readonly IConfiguration _config;
        private readonly ILogger<SignalementPublisher> _log;

        public SignalementPublisher(IConfiguration config, ILogger<SignalementPublisher> log)
        {
            _config = config;
            _log = log;
        }

        // Format attendu par MS4 : "villeId|description"
        public async Task PublierAsync(int villeId, string description)
        {
            try
            {
                var factory = new ConnectionFactory
                {
                    HostName = _config["RabbitMQ:Host"] ?? "localhost",
                    UserName = _config["RabbitMQ:User"] ?? "guest",
                    Password = _config["RabbitMQ:Password"] ?? "guest"
                };
                await using var connection = await factory.CreateConnectionAsync();
                await using var channel = await connection.CreateChannelAsync();
                await channel.QueueDeclareAsync(Queue, durable: true,
                    exclusive: false, autoDelete: false);
                var body = Encoding.UTF8.GetBytes($"{villeId}|{description}");
                await channel.BasicPublishAsync("", Queue, body);
            }
            catch (Exception ex)
            {
                // Un RabbitMQ en panne ne doit pas bloquer MS7
                _log.LogWarning(ex, "Envoi RabbitMQ impossible");
            }
        }
    }
}
