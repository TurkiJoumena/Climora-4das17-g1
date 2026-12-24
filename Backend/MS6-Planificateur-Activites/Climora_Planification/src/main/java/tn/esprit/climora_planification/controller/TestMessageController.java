package tn.esprit.climora_planification.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.climora_planification.producer.AlerteProducer;

@RestController
public class TestMessageController {

    private final AlerteProducer alerteProducer;

    public TestMessageController(AlerteProducer alerteProducer) {
        this.alerteProducer = alerteProducer;
    }

    @GetMapping("/test/message")
    public String envoyer(@RequestParam(defaultValue = "Activité à risque : userId=1, villeId=2, verdict=RISQUE") String message) {
        alerteProducer.envoyerMessage(message);
        return "Message envoyé : " + message;
    }
}