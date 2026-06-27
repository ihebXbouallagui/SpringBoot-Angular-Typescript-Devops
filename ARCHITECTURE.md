# Architecture EZ Learning Platform

## Vue d'ensemble

```
┌─────────────────────────────────────────────────────────────────┐
│                         FRONTEND                                 │
│  ┌──────────────────────┐    ┌──────────────────────┐          │
│  │   Front Office       │    │   Back Office        │          │
│  │   (localhost:4200)   │    │   (/backoffice/)     │          │
│  └──────────┬───────────┘    └──────────┬───────────┘          │
│             │                           │                        │
│             └───────────┬───────────────┘                        │
└─────────────────────────┼──────────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────────────┐
│                    KEYCLOAK (Port 9090)                          │
│                  Authentification & SSO                          │
└─────────────────────────┬───────────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────────────┐
│                  API GATEWAY (Port 8888)                         │
│              Routage, Load Balancing, CORS                       │
└─────────────────────────┬───────────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────────────┐
│            EUREKA DISCOVERY SERVER (Port 8761)                   │
│                  Service Registry                                │
└─────────────────────────┬───────────────────────────────────────┘
                          │
        ┌─────────────────┼─────────────────┐
        │                 │                 │
        ▼                 ▼                 ▼
┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│ Microservice │  │ Microservice │  │ Microservice │
│      1       │  │      2       │  │     ...      │
└──────┬───────┘  └──────┬───────┘  └──────┬───────┘
       │                 │                 │
       └─────────────────┼─────────────────┘
                         │
                         ▼
        ┌────────────────────────────────┐
        │                                │
        ▼                                ▼
┌──────────────┐              ┌──────────────┐
│    MySQL     │              │   RabbitMQ   │
│  (Port 3306) │              │  (Port 5672) │
└──────────────┘              └──────────────┘
```

## Composants principaux

### 1. Frontend (Port 4200)

**Technologies** : Angular 18, Nginx

**Composants** :
- **Front Office** : Interface utilisateur pour les apprenants
  - Authentification Keycloak
  - Consultation des formations
  - Gestion du portfolio
  - Recherche d'emploi
  - Participation aux hackathons

- **Back Office** : Interface d'administration
  - Gestion des certifications
  - Gestion des portfolios
  - Gestion des offres d'emploi
  - Gestion des packs de formation
  - Gestion des communications

**Configuration** :
- Base URL API : `http://localhost:8888` (API Gateway)
- Keycloak URL : `http://localhost:9090`
- Realm : `Ezlearning`
- Client ID : `frontend`

### 2. Keycloak (Port 9090)

**Rôle** : Authentification et gestion des identités

**Configuration** :
- Realm : `Ezlearning`
- Client : `frontend` (Public, PKCE activé)
- Base de données : H2 en mémoire (dev-mem)
- Admin : `admin` / `admin`

**Utilisateurs** :
- `testuser` / `test123` (utilisateur de test)

### 3. API Gateway (Port 8888)

**Technologies** : Spring Cloud Gateway

**Fonctionnalités** :
- Routage vers les microservices
- Load balancing via Eureka
- Configuration CORS
- Gestion des timeouts
- Déduplication des headers

**Routes configurées** :
- `/api/certifications/**` → Certifications Service
- `/api/portfolio/**` → Portfolio Service
- `/joboffer-service/**` → Job Offer Service
- `/api/training-packs/**` → Training Pack Service
- `/api/communications/**` → Communication Service
- `/api/formations/**` → Training Service
- `/api/avis/**` → Avis Service
- `/api/hackathons/**` → Hackathon Service
- Et bien d'autres...

**Configuration CORS** :
```properties
Allowed Origins: localhost:4200, localhost:4201, localhost:4300, localhost:3000
Allowed Methods: GET, POST, PUT, PATCH, DELETE, OPTIONS
Allowed Headers: *
Allow Credentials: true
```

### 4. Eureka Discovery Server (Port 8761)

**Rôle** : Service Registry pour la découverte de services

**Services enregistrés** :
- API Gateway
- Training Service
- Avis Service
- Certifications Service
- Portfolio Service
- Payment Service
- Hackathon Service
- Job Offer Service
- Postulation Service
- Blog Service
- Ticket Service
- Validation Service
- Training Pack Service
- Communication Service
- Rewards Service

### 5. Microservices

#### Certifications Service (Port 8088)
- Gestion des certifications
- Gestion des quiz
- Notifications
- Base de données : `certifications_db`

#### Portfolio Service (Port 8086)
- Gestion des portfolios d'apprenants
- Gestion des certificats
- Outils d'apprentissage (notes, todos, ratings)
- Base de données : `portfolio_db`

#### Job Offer Service (Port 6010)
- Gestion des offres d'emploi
- Gestion des entreprises
- Base de données : `jobOffer`

#### Postulation Service (Port 6020)
- Gestion des candidatures
- Base de données : `jobOffer`

#### Training Service (Port 8185)
- Gestion des formations
- Gestion des modules et leçons
- Gestion des quiz
- Base de données : `training_db`

#### Avis Service (Port 8082)
- Gestion des avis et évaluations
- Gestion des inscriptions
- Gestion des paiements de cours
- Base de données : `ez_learning_avis`

#### Training Pack Service (Port 8095)
- Gestion des packs de formation
- Gestion des contenus de packs
- Chatbot avec Gemini AI
- Messagerie directe

#### Communication Service (Port 8096)
- Gestion des communications
- Notifications

#### Hackathon Service (Port 8081)
- Gestion des hackathons
- Gestion des équipes
- Gestion des défis
- Base de données : `hackathon`

#### Blog Service (Port 8084)
- Gestion des articles de blog
- Base de données : `blog`

#### Ticket Service (Port 8083)
- Gestion des tickets de support
- Base de données : `ticket`

#### Validation Service (Port 8089)
- Validation de code
- Gestion des test cases
- Gestion des scores et classements
- Base de données : `validation`

#### Payment Service (Port 8087)
- Gestion des paiements
- Base de données : `payment_db`

#### Rewards Service (Port 8094)
- Gestion des récompenses
- Base de données : `learning`

### 6. Bases de données et messagerie

#### MySQL (Port 3306)
- **Credentials** : `root` / `root`
- **Bases de données** :
  - `training_db` : Formations
  - `ez_learning_avis` : Avis
  - `certifications_db` : Certifications
  - `portfolio_db` : Portfolios
  - `payment_db` : Paiements
  - `hackathon` : Hackathons
  - `blog` : Blog
  - `ticket` : Tickets
  - `validation` : Validation
  - `jobOffer` : Offres d'emploi
  - `learning` : Utilisateurs et récompenses

#### RabbitMQ (Port 5672)
- **Management UI** : http://localhost:15672
- **Credentials** : `guest` / `guest`
- **Utilisation** : Messagerie asynchrone entre services

## Flux de données

### 1. Authentification
```
User → Frontend → Keycloak → Frontend (Token JWT)
```

### 2. Requête API
```
Frontend → API Gateway → Eureka (Service Discovery) → Microservice → MySQL
                                                                    ↓
                                                                RabbitMQ (Events)
```

### 3. Communication inter-services
```
Service A → RabbitMQ → Service B
```

## Sécurité

### Authentification
- **Keycloak** : OAuth 2.0 / OpenID Connect
- **PKCE** : Activé pour le client frontend
- **JWT** : Tokens signés par Keycloak

### CORS
- Configuré au niveau de l'API Gateway
- Origines autorisées : localhost:4200, localhost:4201, etc.
- Credentials autorisés

### Réseau
- Tous les services communiquent via le réseau Docker interne
- Seuls les ports nécessaires sont exposés à l'hôte

## Scalabilité

### Load Balancing
- **Eureka** : Service discovery automatique
- **API Gateway** : Load balancing automatique via `lb://SERVICE-NAME`

### Résilience
- **Timeouts** : Configurés au niveau de l'API Gateway
- **Retry** : Possible via Spring Cloud Gateway
- **Circuit Breaker** : Peut être ajouté si nécessaire

## Monitoring

### Eureka Dashboard
- URL : http://localhost:8761
- Vue d'ensemble de tous les services enregistrés
- Statut de santé des services

### RabbitMQ Management
- URL : http://localhost:15672
- Monitoring des queues et exchanges
- Statistiques de messages

### Logs
```powershell
# Logs d'un service spécifique
docker-compose logs <service-name> --tail=50 --follow

# Logs de tous les services
docker-compose logs --tail=50 --follow
```

## Déploiement

### Développement (actuel)
```powershell
docker-compose up -d
```

### Production (recommandations)
1. Utiliser des bases de données externes (pas de conteneurs)
2. Configurer Keycloak avec une base de données PostgreSQL
3. Utiliser des secrets pour les mots de passe
4. Configurer HTTPS pour tous les services
5. Utiliser un reverse proxy (Nginx/Traefik)
6. Mettre en place un monitoring (Prometheus/Grafana)
7. Configurer des backups automatiques

## Variables d'environnement

### API Gateway
- `SERVER_PORT` : 8888
- `EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE` : http://discovery-server:8761/eureka/

### Microservices
- `SPRING_DATASOURCE_URL` : URL de connexion MySQL
- `EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE` : URL Eureka
- `SPRING_RABBITMQ_HOST` : Hôte RabbitMQ

### Keycloak
- `KEYCLOAK_ADMIN` : admin
- `KEYCLOAK_ADMIN_PASSWORD` : admin
- `KC_DB` : dev-mem

## Ports utilisés

| Service | Port interne | Port externe |
|---------|-------------|--------------|
| Frontend | 4200 | 4200 |
| API Gateway | 8888 | 8888 |
| Keycloak | 8080 | 9090 |
| Eureka | 8761 | 8761 |
| MySQL | 3306 | 3306 |
| RabbitMQ | 5672 | 5672 |
| RabbitMQ Management | 15672 | 15672 |
| Training Service | 8085 | 8185 |
| Avis Service | 8082 | 8082 |
| Certifications Service | 8088 | 8088 |
| Portfolio Service | 8086 | 8086 |
| Payment Service | 8087 | 8087 |
| Hackathon Service | 8080 | 8081 |
| Job Offer Service | 6010 | 6010 |
| Postulation Service | 6020 | 6020 |
| Blog Service | 8084 | 8084 |
| Ticket Service | 8083 | 8083 |
| Validation Service | 8089 | 8089 |
| Training Pack Service | 8095 | 8095 |
| Communication Service | 8096 | 8096 |
| Rewards Service | 8084 | 8094 |

## Technologies utilisées

### Frontend
- Angular 18
- TypeScript
- Keycloak Angular
- RxJS
- Tailwind CSS

### Backend
- Spring Boot 3.2.5
- Spring Cloud Gateway
- Spring Cloud Netflix Eureka
- Spring Data JPA
- Spring Security OAuth2

### Infrastructure
- Docker & Docker Compose
- MySQL 8.0
- RabbitMQ 3
- Keycloak 23.0
- Nginx (pour le frontend)

### Build
- Maven 3.9.4
- Node.js 18
- Angular CLI
