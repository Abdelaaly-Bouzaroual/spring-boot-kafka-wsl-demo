package com.kafka.tuto.kafkademo;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    // Cette méthode écoute le topic "mon-topic-pro" automatiquement !
    @KafkaListener(topics = "mon-topic-pro", groupId = "groupe-darija")
    public void ecouterMessage(String message) {
        System.out.println("---------------------------------");
        System.out.println("📩 Message Reçu en Java : " + message);
        System.out.println("---------------------------------");
    }
}