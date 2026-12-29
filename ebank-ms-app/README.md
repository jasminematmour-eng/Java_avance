# 🏦 EBank – Architecture Micro-services (Partie 1)

Projet réalisé en suivant la **Partie 1** du cours *« La Totale – Architectures Micro-services, Spring Cloud, Spring AI, MCP, Angular »* du Pr. Mohamed YOUSSFI (YouTube : <https://www.youtube.com/watch?v=cdFz3VemT1Q>).

L'objectif de cette première partie est de construire une application bancaire découpée en micro-services Spring Boot, qui communiquent entre eux, s'enregistrent dans un annuaire (Eureka), sont exposés via une Gateway unique et sont protégés contre les pannes par un Circuit Breaker.

---

## 📋 Sommaire

1. [Ce qui a été réalisé](#-ce-qui-a-été-réalisé)
2. [Architecture](#-architecture)
3. [Technologies utilisées](#-technologies-utilisées)
4. [Structure du projet](#-structure-du-projet)
5. [Les services en détail](#-les-services-en-détail)
6. [Lancer le projet](#-lancer-le-projet)
7. [Tests des API (Swagger-UI, Postman, navigateur)](#-tests-des-api)
8. [Problèmes rencontrés et solutions](#-problèmes-rencontrés-et-solutions)
9. [Suite du projet](#-suite-du-projet)

---

## ✅ Ce qui a été réalisé

| # | Tâche | Statut |
|---|-------|--------|
| 1 | Développer le service **Customer-Service** | ✅ |
| 2 | Développer le service **EBank-Service** | ✅ |
| 3 | Communication entre les deux services avec **OpenFeign** | ✅ |
| 4 | Tolérance aux pannes avec **Circuit Breaker (Resilience4J)** | ✅ |
| 5 | Développer la **Gateway** (Spring Cloud Gateway) | ✅ |
| 6 | Développer le **Discovery Service** (Eureka Server) | ✅ |
| 7 | Tester les services backend avec **Swagger-UI** et un client REST (**Postman**) | ✅ |

---

## 🧩 Architecture

```
                        ┌──────────────────────────┐
                        │   Discovery Service      │
                        │   (Eureka Server :8761)  │
                        └────────────▲─────────────┘
                                     │ enregistrement / découverte
        ┌────────────────────────────┼────────────────────────────┐
        │                            │                            │
┌───────┴────────┐          ┌────────┴────────┐          ┌────────┴────────┐
│    Gateway     │  ──────► │ Customer-Service│ ◄─────── │  EBank-Service  │
│    (:9999)     │  ──────► │    (:8056)      │  Feign   │    (:8057)      │
└───────▲────────┘          │  H2 / JPA       │ +Circuit │  H2 / JPA       │
        │                   └─────────────────┘ Breaker  └─────────────────┘
   Client REST
(Navigateur, Postman, Swagger)
```

- Le **client** n'appelle que la **Gateway** (port `9999`).
- La **Gateway** retrouve dynamiquement les services grâce à **Eureka**.
- **EBank-Service** interroge **Customer-Service** (via **OpenFeign**) pour enrichir chaque compte avec les informations du client.
- Si **Customer-Service** est indisponible, le **Circuit Breaker Resilience4J** déclenche une méthode de repli (*fallback*) : l'application continue de répondre au lieu de planter.

---

## 🛠 Technologies utilisées

- **Java 21** (JDK 21.0.12) et **Maven**
- **Spring Boot** + **Spring Web**
- **Spring Data JPA** + base **H2** en mémoire
- **Spring Cloud OpenFeign** – appels REST déclaratifs entre services
- **Spring Cloud Circuit Breaker – Resilience4J** – tolérance aux pannes
- **Spring Cloud Gateway** (WebFlux) – point d'entrée unique
- **Spring Cloud Netflix Eureka** – Discovery Service
- **springdoc-openapi / Swagger-UI** – documentation et tests des API
- **Lombok**
- **IntelliJ IDEA** comme IDE

---

## 📁 Structure du projet

```
ebank-ms-app/
├── customer-service/        # Micro-service de gestion des clients   (port 8056)
├── ebank-service/           # Micro-service de gestion des comptes   (port 8057)
├── gateway-service/         # Spring Cloud Gateway                   (port 9999)
├── discovery-service/       # Eureka Server                          (port 8761)
└── images/                  # Captures d'écran des tests
```

Package de base : `net.yassmine.*`

---

## 🔍 Les services en détail

### 1️⃣ Customer-Service — port `8056`

Gère les clients de la banque.

- **Entité** `Customer` : `id`, `name`, `email`
- **Repository** Spring Data JPA
- **Contrôleur** `CustomerRestController`
- Base **H2** en mémoire, alimentée au démarrage avec 3 clients : `yassmine`, `salma`, `salah`.

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| `GET`  | `/customers`      | Liste de tous les clients |
| `GET`  | `/customers/{id}` | Un client par son identifiant |
| `POST` | `/customers`      | Créer un nouveau client |

![Liste des clients](images/01-customer-service-liste.png)
![Client par id](images/02-customer-service-par-id.png)

### 2️⃣ EBank-Service — port `8057`

Gère les comptes bancaires.

- **Entité** `BankAccount` : `id` (UUID), `creatAt`, `balance`, `type` (`CURRENT-ACCOUNT` / `DAVING-ACCOUNT`), `customerId`, `customer`
- **Modèle** `Customer` (simple objet, non persisté) : reçu depuis Customer-Service
- **Repository** `BankAccountRepository`, **service** `EbankService`, **contrôleur** `EbankRestController`
- Base **H2** (`jdbc:h2:mem:ebankdb`), console disponible sur `/h2-console`
- Des comptes aléatoires sont créés au démarrage pour les clients `1` et `2`.

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| `GET`  | `/accounts`      | Liste de tous les comptes |
| `GET`  | `/accounts/{id}` | Un compte **avec les informations de son client** |
| `POST` | `/accounts`      | Créer un compte (`balance`, `type`, `customerId`) |

Exemple de corps pour `POST /accounts` :

```json
{
  "balance": 3400,
  "type": "CURRENT-ACCOUNT",
  "customerId": 2
}
```

![Configuration EBank-Service](images/05-ebank-config.png)
![Swagger EBank](images/06-ebank-swagger.png)
![Swagger EBank](images/07-ebank-swagger.png)

### 3️⃣ Communication inter-services avec OpenFeign

EBank-Service ne stocke pas les données clients : il les demande à Customer-Service grâce à un client **OpenFeign** (interface déclarative annotée `@FeignClient`). Lors d'un `GET /accounts/{id}`, le champ `customer` est donc rempli avec les données réelles du client (nom, email).

> Principe (à adapter au nom exact de tes classes) :
>
> ```java
> @FeignClient(name = "CUSTOMER-SERVICE")
> public interface CustomerRestClient {
>     @GetMapping("/customers/{id}")
>     @CircuitBreaker(name = "customerService", fallbackMethod = "getDefaultCustomer")
>     Customer findCustomerById(@PathVariable Long id);
>
>     default Customer getDefaultCustomer(Long id, Exception e) {
>         return new Customer(id, "Not available", "Not available");
>     }
> }
> ```

![Compte enrichi avec son client via Feign](images/17-feign-compte-avec-client.png)

### 4️⃣ Fault Tolerance avec Resilience4J (Circuit Breaker)

Quand Customer-Service est arrêté ou ne répond pas, le Circuit Breaker s'ouvre et la méthode de **fallback** renvoie un client « par défaut » au lieu de provoquer une erreur 500. On le voit dans la capture : le compte est bien retourné, mais le client est `"Not available"`.

![Fallback du Circuit Breaker](images/18-circuit-breaker-fallback.png)

### 5️⃣ Gateway-Service — port `9999`

Point d'entrée unique de l'application, basé sur **Spring Cloud Gateway**.

**Étape 1 — routage statique** (`application.yml`) : chaque route associe un chemin à l'URL d'un service.

```yaml
spring:
  cloud:
    gateway:
      server:
        webflux:
          routes:
            - id: r1
              uri: http://localhost:8056
              predicates:
                - Path=/customers/**
            - id: r2
              uri: http://localhost:8057
              predicates:
                - Path=/accounts/**
```

![Config Gateway](images/08-gateway-config.png)
![Gateway – customers](images/09-gateway-customers.png)
![Gateway – accounts](images/10-gateway-accounts.png)

**Étape 2 — routage dynamique avec Eureka** : une fois la Gateway enregistrée dans Eureka, elle retrouve les services par leur nom, sans écrire d'URL en dur :

- `http://localhost:9999/CUSTOMER-SERVICE/customers`
- `http://localhost:9999/EBANK-SERVICE/accounts`

![Routage dynamique – customers](images/15-gateway-dynamique-customers.png)
![Routage dynamique – accounts](images/16-gateway-dynamique-accounts.png)

### 6️⃣ Discovery-Service (Eureka) — port `8761`

Annuaire des micro-services. Il suffit de l'annotation `@EnableEurekaServer` sur la classe principale :

```java
@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServiceApplication.class, args);
    }
}
```

Le tableau de bord est accessible sur <http://localhost:8761>. On y voit les trois services enregistrés et à l'état **UP** : `CUSTOMER-SERVICE`, `EBANK-SERVICE` et `GATEWAY-SERVICE`.

![Discovery Service](images/11-discovery-service.png)
![Eureka – 3 services UP](images/14-eureka-3-services-up.png)

---

## ▶️ Lancer le projet

### Prérequis

- JDK 21
- Maven (ou le wrapper `mvnw` fourni)
- Un IDE (IntelliJ IDEA) ou un terminal

### Ordre de démarrage recommandé

1. **discovery-service** → <http://localhost:8761>
2. **customer-service** → <http://localhost:8056>
3. **ebank-service** → <http://localhost:8057>
4. **gateway-service** → <http://localhost:9999>

En ligne de commande, dans chaque dossier :

```bash
./mvnw spring-boot:run
```

### Récapitulatif des ports

| Service | Port | URL utile |
|---------|------|-----------|
| Discovery Service (Eureka) | `8761` | <http://localhost:8761> |
| Customer-Service | `8056` | <http://localhost:8056/swagger-ui/index.html> |
| EBank-Service | `8057` | <http://localhost:8057/swagger-ui/index.html> |
| Gateway-Service | `9999` | <http://localhost:9999/CUSTOMER-SERVICE/customers> |

---

## 🧪 Tests des API

### Swagger-UI

Chaque service expose sa documentation OpenAPI :

- Customer-Service : <http://localhost:8056/swagger-ui/index.html>
- EBank-Service : <http://localhost:8057/swagger-ui/index.html>

![Swagger Customer](images/03-customer-swagger.png)
![POST client via Swagger](images/04-customer-swagger-post.png)
![POST compte via Swagger](images/07-ebank-swagger-post.png)

### Postman / client REST

Exemples de requêtes à tester (directement ou via la Gateway) :

| Action | Requête |
|--------|---------|
| Lister les clients | `GET http://localhost:9999/CUSTOMER-SERVICE/customers` |
| Créer un client | `POST http://localhost:9999/CUSTOMER-SERVICE/customers` avec `{"name":"A","email":"a@gmail.com"}` |
| Lister les comptes | `GET http://localhost:9999/EBANK-SERVICE/accounts` |
| Compte + client | `GET http://localhost:9999/EBANK-SERVICE/accounts/{id}` |
| Créer un compte | `POST http://localhost:9999/EBANK-SERVICE/accounts` avec `{"balance":3400,"type":"CURRENT-ACCOUNT","customerId":2}` |

### Tester la tolérance aux pannes

1. Démarrer tous les services.
2. Appeler `GET /EBANK-SERVICE/accounts/{id}` → le client est renvoyé normalement.
3. **Arrêter Customer-Service**.
4. Rappeler la même URL → le compte est toujours renvoyé, avec `"name": "Not available"` (fallback Resilience4J).

---

## 🐞 Problèmes rencontrés et solutions

| Problème | Cause | Solution |
|----------|-------|----------|
| `APPLICATION FAILED TO START` : *No spring.config.import property has been defined* | Spring Cloud cherche un Config Server absent | Ajouter dans `application.properties` : `spring.cloud.config.enabled=false` et `spring.cloud.config.import-check.enabled=false` |
| Service affiché `DOWN` dans Eureka, avec un mauvais port (`customer-service:8057`) | Conflit de ports / configuration copiée d'un autre service | Donner un `server.port` distinct à chaque service (8056 / 8057 / 9999 / 8761) |
| Message *« EMERGENCY! EUREKA MAY BE INCORRECTLY CLAIMING INSTANCES ARE UP »* | Mode auto-protection d'Eureka, normal en développement local quand des services sont arrêtés | Sans gravité en local ; peut être désactivé avec `eureka.server.enable-self-preservation=false` |
| `Whitelabel Error Page` 404 sur la Gateway | Chemin ou nom de service incorrect (la casse compte : `EBANK-SERVICE`) | Vérifier le nom exact dans Eureka et l'URL appelée |

---

## 🚀 Suite du projet

Les prochaines étapes du cours (parties suivantes) :

- Configuration centralisée (Config Server)
- Sécurité avec Keycloak / OAuth2
- Spring AI et MCP
- Front-end Angular

---

## 👩‍💻 Auteur

**Yassmine** – Projet pédagogique, Partie 1 – Architecture Micro-services avec Spring Cloud.
