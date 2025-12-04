
# 🍃 Spring Boot + Apache Kafka (WSL Setup)

Ce projet est une démonstration technique ("Proof of Concept") illustrant l'intégration de **Spring Boot 3** avec **Apache Kafka** tournant manuellement sur un environnement **WSL 2 (Ubuntu)** sous Windows.

L'objectif principal est de résoudre le défi de connectivité réseau classique entre l'hôte Windows (où tourne l'IDE/Spring Boot) et la machine virtuelle Linux WSL (où tourne Kafka) en configurant proprement les **listeners** et l'adressage IP.

---

## 🏗️ Architecture

| Composant | Environnement | Rôle |
| :--- | :--- | :--- |
| **Spring Boot App** | Windows 11 (IntelliJ/Eclipse) | **Producer** (API REST) & **Consumer** (Console Logger) |
| **Apache Kafka** | Ubuntu (WSL 2) | Broker de messages (v3.6.1) |
| **Zookeeper** | Ubuntu (WSL 2) | Coordinateur du cluster Kafka |

---

## 🚀 Prérequis

* **Java 17+** installé sur Windows et sur WSL.
* **WSL 2** activé avec une distribution Ubuntu.
* **Apache Kafka 3.6.1** (Binaire) téléchargé sur WSL.

---

## ⚙️ 1. Configuration de Kafka (Côté WSL)

Le point critique est de permettre à Windows de "voir" le Kafka qui tourne dans WSL.

### A. Trouver l'adresse IP de WSL
Dans votre terminal Ubuntu, lancez :
```bash
ip addr show eth0 | grep inet
# Exemple de résultat : inet 172.21.119.225/20 ...
# Notez cette IP (ex: 172.21.119.225)
````

### B. Modifier `server.properties`

Éditez le fichier de configuration Kafka :

```bash
nano config/server.properties
```

Modifiez (ou décommentez) les lignes suivantes pour qu'elles ressemblent exactement à ceci (remplacez l'IP par la vôtre) :

```properties
# Écouter sur toutes les interfaces réseau (Interne + Externe)
listeners=PLAINTEXT://0.0.0.0:9092

# Annoncer l'IP réelle de WSL aux clients (Spring Boot)
# REMPLACEZ 172.21.119.225 PAR VOTRE IP WSL TROUVÉE À L'ÉTAPE A
advertised.listeners=PLAINTEXT://172.21.119.225:9092
```

-----

## 🛠️ 2. Démarrage des Services (Terminal WSL)

Il faut trois terminaux (ou onglets) ouverts dans le dossier Kafka.

**Terminal 1 : Zookeeper**

```bash
bin/zookeeper-server-start.sh config/zookeeper.properties
```

**Terminal 2 : Kafka Broker**

```bash
bin/kafka-server-start.sh config/server.properties
```

**Terminal 3 : Création du Topic**

```bash
bin/kafka-topics.sh --create --topic mon-topic-pro --partitions 3 --replication-factor 1 --bootstrap-server 172.21.119.225:9092
```

-----

## 💻 3. Configuration Spring Boot (Côté Windows)

Dans le fichier `src/main/resources/application.properties` :

```properties
spring.application.name=kafka-demo

# Connexion au Broker via l'IP WSL (Pas localhost !)
# REMPLACEZ PAR VOTRE IP WSL
spring.kafka.bootstrap-servers=172.21.119.225:9092

# Configuration du Consumer
spring.kafka.consumer.group-id=groupe-darija
spring.kafka.consumer.auto-offset-reset=earliest
spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.value-deserializer=org.apache.kafka.common.serialization.StringDeserializer

# Configuration du Producer
spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.StringSerializer
```

-----

## 🎮 Utilisation & Test

1.  Lancez l'application Spring Boot (`KafkademoApplication`).

2.  Ouvrez votre navigateur ou Postman.

3.  Testez l'envoi d'un message via l'API REST créée :

    ```text
    http://localhost:8080/envoyer?message=Salam_Kafka_Depui_Windows
    ```

4.  **Vérification :** Regardez la console de votre IDE. Vous devriez voir le flux complet (Envoi + Réception) :

    ```log
    ✅ Message envoyé par Java : Salam_Kafka_Depui_Windows
    ---------------------------------
    📩 Message Reçu en Java : Salam_Kafka_Depui_Windows
    ---------------------------------
    ```

-----

## ⚠️ Note Importante (IP Dynamique)

À chaque redémarrage complet de votre ordinateur (ou de WSL), **l'adresse IP de WSL peut changer**.
Si l'application ne se connecte plus :

1.  Vérifiez la nouvelle IP avec `ip addr show eth0`.
2.  Mettez à jour `config/server.properties` (côté Kafka).
3.  Mettez à jour `application.properties` (côté Spring).
4.  Redémarrez les services.

-----

### 🇲🇦 Note Spéciale

Projet réalisé pour apprendre l'architecture distribuée et l'intégration DevOps basique.
*Kafka c'est puissant, mais Zookeeper c'est le Moqadem \!*

```
```