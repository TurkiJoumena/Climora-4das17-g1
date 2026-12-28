package com.climora.previsions.consumer;

import com.climora.previsions.service.SourceActiveService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class SourceActiveChangedConsumer {

    private static final Logger log = LoggerFactory.getLogger(SourceActiveChangedConsumer.class);
    private final SourceActiveService sourceActiveService;

    public SourceActiveChangedConsumer(SourceActiveService sourceActiveService) {
        this.sourceActiveService = sourceActiveService;
    }

    @RabbitListener(queues = "${climora.rabbit.source-queue:previsions.source.queue}")
    public void recevoirSourceActiveChanged(Message message) {
        String contenu = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("===== SourceActiveChanged reçu : {}", contenu);
        sourceActiveService.rafraichir();
    }
}
