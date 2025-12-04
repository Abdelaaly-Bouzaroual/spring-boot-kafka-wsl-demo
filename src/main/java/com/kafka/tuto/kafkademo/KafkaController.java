package com.kafka.tuto.kafkademo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class KafkaController {

    private final KafkaProducerService producerService;

    public KafkaController(KafkaProducerService producerService) {
        this.producerService = producerService;
    }

    // L'adresse sera : http://localhost:8080/envoyer?message=TonTexte
    @GetMapping("/envoyer")
    public String envoyer(@RequestParam("message") String message) {
        producerService.envoyerMessage(message);
        return "Message envoyé avec succès à Kafka !";
    }
}