# 🎯 Endpoints des Microservices - EzLearning

## ✅ TOUS LES 14 MICROSERVICES FONCTIONNENT!

### 📋 Liste Complète des Endpoints

| # | Service | Endpoint API Gateway | Status |
|---|---------|---------------------|--------|
| 1 | **Training (Courses)** | `http://localhost:8888/api/formations` | ✅ |
| 2 | **Job Offer** | `http://localhost:8888/joboffer-service/joboffer/all` | ✅ |
| 3 | **Certifications** | `http://localhost:8888/api/certifications` | ✅ |
| 4 | **Portfolio** | `http://localhost:8888/api/admin/portfolio` | ✅ |
| 5 | **Training Pack** | `http://localhost:8888/api/training-packs` | ✅ |
| 6 | **Communication** | `http://localhost:8888/api/communications` | ✅ |
| 7 | **Hackathon** | `http://localhost:8888/hackathons/all` | ✅ |
| 8 | **Avis** | `http://localhost:8888/api/avis` | ✅ |
| 9 | **Blog** | `http://localhost:8888/api/posts` | ✅ |
| 10 | **Ticket** | `http://localhost:8888/api/tickets` | ✅ |
| 11 | **Payment** | `http://localhost:8888/api/payments` (POST) | ✅ |
| 12 | **Validation** | `http://localhost:8888/api/testcases` | ✅ |
| 13 | **Postulation** | `http://localhost:8888/postulation/all` | ✅ |
| 14 | **Rewards** | `http://localhost:8888/api/rewards/quizzes` | ✅ |

---

## 📝 Détails des Endpoints par Service

### 1. Training Service (Courses)
**Base URL**: `http://localhost:8888/api`
- `GET /formations` - Liste des formations
- `GET /modules` - Liste des modules
- `GET /lessons` - Liste des leçons
- `GET /quizzes` - Liste des quiz
- `GET /quiz-attempts` - Tentatives de quiz

### 2. Job Offer Service
**Base URL**: `http://localhost:8888/joboffer-service`
- `GET /joboffer/all` - Toutes les offres d'emploi
- `GET /joboffer/{id}` - Offre par ID
- `POST /joboffer` - Créer une offre
- `PUT /joboffer/{id}` - Modifier une offre
- `DELETE /joboffer/{id}` - Supprimer une offre

### 3. Certifications Service
**Base URL**: `http://localhost:8888/api`
- `GET /certifications` - Liste des certifications
- `GET /notifications` - Notifications
- `GET /quiz` - Quiz de certification

### 4. Portfolio Service
**Base URL**: `http://localhost:8888/api`
- `GET /admin/portfolio` - Gestion portfolio (admin)
- `GET /portfolio` - Portfolio utilisateur
- `GET /public/certificates` - Certificats publics

### 5. Training Pack Service
**Base URL**: `http://localhost:8888/api`
- `GET /training-packs` - Liste des packs de formation
- `GET /content-packs` - Packs de contenu
- `POST /chat` - Chat avec IA
- `GET /messages` - Messages
- `POST /chatbot` - Chatbot

### 6. Communication Service
**Base URL**: `http://localhost:8888/api`
- `GET /communications` - Liste des communications
- `POST /communications` - Créer une communication
- `PUT /communications/{id}` - Modifier
- `DELETE /communications/{id}` - Supprimer

### 7. Hackathon Service
**Base URL**: `http://localhost:8888`
- `GET /hackathons/all` - Tous les hackathons
- `GET /hackathons/{id}` - Hackathon par ID
- `POST /hackathons` - Créer un hackathon
- `GET /equipes/all` - Toutes les équipes
- `GET /equipes/hackathon/{hackathonId}` - Équipes d'un hackathon
- `GET /users/all` - Tous les utilisateurs

### 8. Avis Service
**Base URL**: `http://localhost:8888/api`
- `GET /avis` - Liste des avis
- `POST /avis` - Créer un avis
- `GET /public/enrollments` - Inscriptions publiques
- `GET /course-payments` - Paiements de cours

### 9. Blog Service
**Base URL**: `http://localhost:8888/api`
- `GET /posts` - Tous les posts
- `GET /posts/{id}` - Post par ID
- `GET /posts/trending` - Posts tendance
- `GET /posts/author/{authorId}` - Posts par auteur
- `POST /posts` - Créer un post
- `GET /comments` - Tous les commentaires
- `GET /comments/post/{postId}` - Commentaires d'un post
- `POST /comments` - Créer un commentaire
- `GET /reactions` - Toutes les réactions
- `GET /reactions/post/{postId}` - Réactions d'un post
- `POST /reactions` - Créer une réaction

### 10. Ticket Service
**Base URL**: `http://localhost:8888/api`
- `GET /tickets` - Tous les tickets
- `GET /tickets/{id}` - Ticket par ID
- `GET /tickets/created-by/{userId}` - Tickets créés par utilisateur
- `GET /tickets/assigned-to/{userId}` - Tickets assignés à utilisateur
- `GET /tickets/status/{status}` - Tickets par statut
- `POST /tickets` - Créer un ticket
- `PUT /tickets/{id}` - Modifier un ticket
- `DELETE /tickets/{id}` - Supprimer un ticket
- `GET /tickets/{ticketId}/responses` - Réponses d'un ticket
- `POST /tickets/{ticketId}/responses` - Ajouter une réponse

### 11. Payment Service
**Base URL**: `http://localhost:8888/api`
- `POST /payments/create-checkout-session` - Créer session de paiement Stripe
- `POST /payments/webhook` - Webhook Stripe

### 12. Validation Service
**Base URL**: `http://localhost:8888/api`
- `GET /testcases` - Tous les cas de test
- `GET /testcases/{id}` - Cas de test par ID
- `POST /testcases` - Créer un cas de test
- `GET /scores` - Scores
- `GET /classement` - Classement
- `POST /submissions` - Soumettre une solution

### 13. Postulation Service
**Base URL**: `http://localhost:8888/postulation`
- `GET /all` - Toutes les postulations
- `GET /{id}` - Postulation par ID
- `GET /joboffer/{jobOfferId}` - Postulations pour une offre
- `POST /` - Créer une postulation
- `PUT /{id}` - Modifier une postulation
- `DELETE /{id}` - Supprimer une postulation

### 14. Rewards Service
**Base URL**: `http://localhost:8888/api/rewards`
- `GET /quizzes` - Tous les quiz de récompenses
- `GET /quizzes/{id}` - Quiz par ID
- `GET /quizzes/{id}/status` - Statut du quiz
- `POST /quizzes/{id}/submit` - Soumettre un quiz
- `GET /users/{userId}/credits` - Crédits de l'utilisateur

---

## 🔧 Corrections Effectuées

### Routes API Gateway Corrigées

#### 1. Hackathon Service
**Avant**: `/api/hackathons/**` avec `StripPrefix=1`  
**Après**: `/hackathons/**` (sans StripPrefix)  
**Raison**: Le service n'utilise pas `/api` dans ses contrôleurs

#### 2. Blog Service
**Avant**: `/api/blog-service/**` avec `StripPrefix=2`  
**Après**: `/api/posts/**`, `/api/comments/**`, `/api/reactions/**`  
**Raison**: Le service utilise `/api/posts`, pas `/api/blog-service/posts`

#### 3. Ticket Service
**Avant**: `/api/ticket-service/**` avec `StripPrefix=2`  
**Après**: `/api/tickets/**`  
**Raison**: Le service utilise `/api/tickets`, pas `/api/ticket-service/tickets`

#### 4. Postulation Service
**Avant**: `/postulation-service/**` avec `StripPrefix=1`  
**Après**: `/postulation/**`  
**Raison**: Le service utilise `/postulation`, pas `/postulation-service/postulation`

### Configuration Eureka Corrigée

Services mis à jour pour utiliser `discovery-server:8761` au lieu de `localhost:8761`:
- ✅ Communication Service
- ✅ User Service
- ✅ Avis Service

### Dépendances Ajoutées

#### Rewards Service
- ✅ Ajout configuration Eureka dans `application.properties`
- ✅ Service maintenant enregistré dans Eureka

#### Validation Service
- ✅ Ajout dépendance `spring-cloud-starter-netflix-eureka-client`
- ✅ Ajout Spring Cloud dependency management
- ✅ Service maintenant enregistré dans Eureka

---

## 🚀 Accès aux Applications

### Frontend
- **Front Office**: http://localhost:4200
- **Back Office**: http://localhost:4200/backoffice

### Services Infrastructure
- **API Gateway**: http://localhost:8888
- **Eureka Discovery**: http://localhost:8761
- **Keycloak**: http://localhost:9090
- **MySQL**: localhost:3306
- **RabbitMQ Management**: http://localhost:15672

### Authentification Keycloak
- **Realm**: Ezlearning
- **Client**: frontend
- **Utilisateur test**: testuser / test123

---

## ✅ Vérification Rapide

```powershell
# Tester tous les services
$services = @(
    "http://localhost:8888/api/formations",
    "http://localhost:8888/joboffer-service/joboffer/all",
    "http://localhost:8888/api/certifications",
    "http://localhost:8888/api/admin/portfolio",
    "http://localhost:8888/api/training-packs",
    "http://localhost:8888/api/communications",
    "http://localhost:8888/hackathons/all",
    "http://localhost:8888/api/avis",
    "http://localhost:8888/api/posts",
    "http://localhost:8888/api/tickets",
    "http://localhost:8888/api/testcases",
    "http://localhost:8888/postulation/all",
    "http://localhost:8888/api/rewards/quizzes"
)

foreach ($url in $services) {
    try {
        $r = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 5
        Write-Host "✓ $url" -ForegroundColor Green
    } catch {
        Write-Host "✗ $url" -ForegroundColor Red
    }
}
```

---

## 📊 État Final

- ✅ **14/14 microservices fonctionnels** (100%)
- ✅ **Tous les services enregistrés dans Eureka**
- ✅ **Tous les conteneurs démarrés**
- ✅ **API Gateway configuré correctement**
- ✅ **Frontend accessible**
- ✅ **Keycloak configuré**

---

**Date**: 2026-05-01  
**Status**: ✅ TOUS LES SERVICES OPÉRATIONNELS
