# ebank-ms-app

Application bancaire en microservices avec un agent IA (Spring AI) qui répond aux questions sur les clients et les comptes, via une API REST, Discord et Telegram. L’agent accède aux données avec le protocole MCP.

## Architecture

```mermaid
flowchart LR
    U[Utilisateur] -->|REST, Discord, Telegram| B[ebank-bot :8058]
    B -->|LLM| O[OpenAI]
    B -->|MCP| E[ebank-service :8057]
    B -->|MCP| C[customer-service :8056]
    E -->|OpenFeign| C
```

| Service | Port | Rôle |
|---|---|---|
| discovery-service | 8761 | Annuaire Eureka |
| customer-service | 8056 | Gestion des clients, serveur MCP |
| ebank-service | 8057 | Gestion des comptes, serveur MCP |
| ebank-bot | 8058 | Agent IA, client MCP, bots Discord et Telegram |
| gateway-service | 9999 | Passerelle (facultative pour le bot) |

## Technologies

Java 21, Spring Boot 4.0.10, Spring Cloud 2025.1.5, Spring AI 2.0.3, Eureka, OpenFeign, Resilience4j, Spring Data JPA, H2, JDA 6.7.0, TelegramBots 10.0.0, Maven.

## Prérequis

- JDK 21 et Maven (ou IntelliJ IDEA)
- Une clé API OpenAI
- Un bot Discord, avec **Message Content Intent** activé, invité sur un serveur
- Un bot Telegram créé avec @BotFather

## Configuration

Définir ces variables d’environnement pour `ebank-bot` :

| Variable | Contenu |
|---|---|
| `OPENAI_API_KEY` | Clé API OpenAI |
| `DISCORD_TOKEN` | Token du bot Discord |
| `TELEGRAM_TOKEN` | Token du bot Telegram |

Ne jamais écrire ces secrets dans le code ni les publier sur Git.

## Lancement

Démarrer les services dans cet ordre, en attendant que chacun soit prêt :

1. `discovery-service`
2. `customer-service`
3. `ebank-service`
4. `ebank-bot`
5. `gateway-service` (facultatif)

Dans IntelliJ, lancer la classe `...Application` de chaque module. En ligne de commande, depuis le dossier d’un service :

```bash
mvn spring-boot:run
```

## Utilisation

| Action | Adresse |
|---|---|
| Tableau de bord Eureka | http://localhost:8761 |
| Liste des clients | http://localhost:8056/customers |
| Liste des comptes | http://localhost:8057/accounts |
| Question à l’agent | http://localhost:8058/chat?query=Liste%20des%20comptes |
| Swagger | `/swagger-ui.html` sur les ports 8056, 8057 et 8058 |
| Console H2 des comptes | http://localhost:8057/h2-console (URL JDBC : `jdbc:h2:mem:ebankdb`) |
| Via la passerelle | http://localhost:9999/CUSTOMER-SERVICE/customers |

Sur Discord ou Telegram, envoyer un message au bot, par exemple « Quels sont les comptes du client 1 ? ».

## Outils MCP

| Service | Outil | Description |
|---|---|---|
| customer-service | `getAllCustomers` | Liste les clients |
| customer-service | `getCustomerById` | Détail d’un client |
| ebank-service | `getAllBankAccounts` | Liste les comptes |
| ebank-service | `getBankAccountById` | Détail d’un compte |
| ebank-service | `getAccountsByCustomerId` | Comptes d’un client |

## Données de test

Au démarrage, 3 clients sont créés (yassmine, salma, salah), ainsi que 5 comptes par client avec un solde aléatoire. Les bases H2 sont en mémoire : les données sont perdues à l’arrêt.

## Dépannage

| Problème | Solution |
|---|---|
| `ebank-bot` ne démarre pas (connexion MCP) | Vérifier que les ports 8056 et 8057 répondent |
| `Could not resolve placeholder` | Une variable d’environnement manque |
| Le bot Discord ne répond pas | Activer Message Content Intent et vérifier les permissions |
| Erreur 401 d’OpenAI | Vérifier la clé API |
| Port déjà utilisé | Arrêter l’ancienne instance |

