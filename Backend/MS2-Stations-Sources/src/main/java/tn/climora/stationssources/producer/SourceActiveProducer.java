package tn.climora.stationssources.producer;

import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import tn.climora.stationssources.config.RabbitMQConfig;
import tn.climora.stationssources.web.dto.SourceActiveChangedEvent;
import tools.jackson.databind.json.JsonMapper;

// previent ms3 (observation) ou ms5 (prevision) que leur source active a change :
// publie sur source.exchange avec la cle source.changed.OBSERVATION ou source.changed.PREVISION
@Service
public class SourceActiveProducer {

    private final RabbitTemplate rabbitTemplate;
    private final JsonMapper jsonMapper;

    public SourceActiveProducer(RabbitTemplate rabbitTemplate, JsonMapper jsonMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.jsonMapper = jsonMapper;
    }

    public void publierChangement(SourceActiveChangedEvent event) {
        String cle = "source.changed." + event.typeDonnees();
        String message = jsonMapper.writeValueAsString(event);
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.SOURCE_EXCHANGE, cle, message);
            System.out.println("SOURCE_ACTIVE_CHANGED publie (" + cle + ") : " + message);
        } catch (AmqpException e) {
            // la bascule ne doit pas echouer si rabbitmq est arrete
            System.out.println("RabbitMQ injoignable, changement de source non publie : " + e.getMessage());
        }
    }
}
