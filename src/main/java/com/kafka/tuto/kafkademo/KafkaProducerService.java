package com.kafka.tuto.kafkademo;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    // On injecte le KafkaTemplate (l'outil fourni par Spring pour parler à Kafka)
    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaProducerService(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void envoyerMessage(String message) {
        // On envoie le message au topic "mon-topic-pro"
        kafkaTemplate.send("mon-topic-pro", message);
        System.out.println("✅ Message envoyé par Java : " + message);
    }
}