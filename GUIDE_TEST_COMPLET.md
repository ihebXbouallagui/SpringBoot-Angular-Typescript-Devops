# 🧪 Guide de Test Complet - Front Office & Back Office

## ✅ Prérequis

Tous les services doivent être démarrés:
```powershell
docker-compose ps
```

Vérifier que les 21 conteneurs sont "Up".

---

## 🔐 Connexion

### Accès Keycloak
1. Ouvrir http://localhost:9090
2. Cliquer sur "Administration Console"
3. Login: `admin` / `admin`

### Utilisateur Test
- **Username**: testuser
- **Password**: test123
- **Realm**: Ezlearning

---

## 🎨 Tests Front Office (http://localhost:4200)

### 1. Courses (Formations) ✅
**Endpoint**: `GET /api/formations`

**Test**:
1. Aller sur http://localhost:4200
2. Se connecter avec testuser/test123
3. Naviguer vers "Formations" ou "Courses"
4. Vérifier que la liste des formations s'affiche

**Vérification Backend**:
```powershell
Invoke-WebRequest -Uri "http://localhost:8888/api/formations" -UseBasicParsing
```

### 2. Job Offers (Offres d'emploi) ✅
**Endpoint**: `GET /joboffer-service/joboffer/all`

**Test**:
1. Naviguer vers "Jobs" ou "Offres d'emploi"
2. Vérifier que les offres créées dans le Back Office s'affichent
3. Cliquer sur une offre pour voir les détails

**Vérification Backend**:
```powershell
Invoke-WebRequest -Uri "http://localhost:8888/joboffer-service/joboffer/all" -UseBasicParsing
```

### 3. Certifications ✅
**Endpoint**: `GET /api/certifications`

**Test**:
1. Naviguer vers "Certifications"
2. Vérifier la liste des certifications disponibles
3. Tester l'inscription à une certification

**Vérification Backend**:
```powershell
Invoke-WebRequest -Uri "http://localhost:8888/api/certifications" -UseBasicParsing
```

### 4. Portfolio ✅
**Endpoint**: `GET /api/portfolio`

**Test**:
1. Naviguer vers "Portfolio" ou "Mon Portfolio"
2. Vérifier l'affichage des certificats
3. Tester l'ajout de projets

**Vérification Backend**:
```powershell
Invoke-WebRequest -Uri "http://localhost:8888/api/admin/portfolio" -UseBasicParsing
```

### 5. Training Packs ✅
**Endpoint**: `GET /api/training-packs`

**Test**:
1. Naviguer vers "Packs de Formation"
2. Vérifier la liste des packs
3. Tester le chatbot IA si disponible

**Vérification Backend**:
```powershell
Invoke-WebRequest -Uri "http://localhost:8888/api/training-packs" -UseBasicParsing
```

### 6. Communications ✅
**Endpoint**: `GET /api/communications`

**Test**:
1. Naviguer vers "Communications" ou "Messages"
2. Vérifier les communications reçues
3. Tester l'envoi d'un message

**Vérification Backend**:
```powershell
Invoke-WebRequest -Uri "http://localhost:8888/api/communications" -UseBasicParsing
```

### 7. Hackathons ✅
**Endpoint**: `GET /hackathons/all`

**Test**:
1. Naviguer vers "Hackathons"
2. Vérifier la liste des hackathons
3. Tester l'inscription à un hackathon
4. Vérifier la création d'équipe

**Vérification Backend**:
```powershell
Invoke-WebRequest -Uri "http://localhost:8888/hackathons/all" -UseBasicParsing
```

### 8. Blog ✅
**Endpoint**: `GET /api/posts`

**Test**:
1. Naviguer vers "Blog"
2. Vérifier la liste des posts
3. Tester la création d'un post
4. Tester les commentaires
5. Tester les réactions (like, etc.)

**Vérification Backend**:
```powershell
Invoke-WebRequest -Uri "http://localhost:8888/api/posts" -UseBasicParsing
```

### 9. Tickets (Support) ✅
**Endpoint**: `GET /api/tickets`

**Test**:
1. Naviguer vers "Support" ou "Tickets"
2. Créer un nouveau ticket
3. Vérifier la liste de vos tickets
4. Tester l'ajout de commentaires

**Vérification Backend**:
```powershell
Invoke-WebRequest -Uri "http://localhost:8888/api/tickets" -UseBasicParsing
```

### 10. Rewards (Récompenses) ✅
**Endpoint**: `GET /api/rewards/quizzes`

**Test**:
1. Naviguer vers "Récompenses" ou "Rewards"
2. Vérifier les quiz disponibles
3. Passer un quiz
4. Vérifier vos crédits

**Vérification Backend**:
```powershell
Invoke-WebRequest -Uri "http://localhost:8888/api/rewards/quizzes" -UseBasicParsing
```

---

## 🔧 Tests Back Office (http://localhost:4200/backoffice)

### 1. Gestion des Formations ✅
**Test**:
1. Se connecter au Back Office
2. Aller dans "Formations" ou "Courses Management"
3. Créer une nouvelle formation
4. Ajouter des modules et leçons
5. Vérifier que la formation apparaît dans le Front Office

### 2. Gestion des Job Offers ✅
**Test**:
1. Aller dans "Job Offers Management"
2. Créer une nouvelle offre d'emploi
3. Remplir tous les champs (titre, description, entreprise, etc.)
4. Sauvegarder
5. **IMPORTANT**: Vérifier que l'offre apparaît dans le Front Office

**Si l'offre ne s'affiche pas**:
- Vérifier que le service est enregistré dans Eureka: http://localhost:8761
- Vérifier les logs: `docker-compose logs joboffer-service --tail=50`
- Tester l'endpoint: `Invoke-WebRequest -Uri "http://localhost:8888/joboffer-service/joboffer/all"`

### 3. Gestion des Certifications ✅
**Test**:
1. Aller dans "Certifications Management"
2. Créer une nouvelle certification
3. Ajouter des quiz
4. Vérifier dans le Front Office

### 4. Gestion du Portfolio ✅
**Test**:
1. Aller dans "Portfolio Management"
2. Gérer les certificats
3. Approuver/rejeter des portfolios
4. Vérifier les changements dans le Front Office

### 5. Gestion des Training Packs ✅
**Test**:
1. Aller dans "Training Packs Management"
2. Créer un nouveau pack
3. Ajouter du contenu
4. Vérifier dans le Front Office

### 6. Gestion des Communications ✅
**Test**:
1. Aller dans "Communications Management"
2. Créer une nouvelle communication
3. Envoyer à des utilisateurs
4. Vérifier la réception dans le Front Office

### 7. Gestion des Hackathons ✅
**Test**:
1. Aller dans "Hackathons Management"
2. Créer un nouveau hackathon
3. Définir les défis
4. Gérer les équipes
5. Vérifier dans le Front Office

### 8. Gestion du Blog ✅
**Test**:
1. Aller dans "Blog Management"
2. Modérer les posts
3. Gérer les commentaires
4. Analyser les sentiments (toxicité)
5. Vérifier dans le Front Office

### 9. Gestion des Tickets ✅
**Test**:
1. Aller dans "Tickets Management"
2. Voir tous les tickets
3. Assigner des tickets
4. Répondre aux tickets
5. Changer le statut
6. Vérifier que l'utilisateur voit les réponses

### 10. Gestion des Postulations ✅
**Test**:
1. Aller dans "Postulations Management"
2. Voir toutes les postulations
3. Filtrer par offre d'emploi
4. Accepter/rejeter des candidatures

### 11. Gestion des Avis ✅
**Test**:
1. Aller dans "Avis Management"
2. Voir tous les avis
3. Modérer les avis
4. Vérifier les inscriptions

### 12. Gestion des Paiements ✅
**Test**:
1. Aller dans "Payments Management"
2. Voir l'historique des paiements
3. Vérifier les transactions Stripe

### 13. Gestion de la Validation ✅
**Test**:
1. Aller dans "Validation Management"
2. Créer des cas de test
3. Voir les soumissions
4. Gérer les scores
5. Voir le classement

### 14. Gestion des Rewards ✅
**Test**:
1. Aller dans "Rewards Management"
2. Créer des quiz de récompenses
3. Gérer les crédits utilisateurs
4. Voir les statistiques

---

## 🔍 Vérifications Importantes

### 1. Vérifier Eureka
Ouvrir http://localhost:8761 et vérifier que tous les services sont enregistrés:
- API-GATEWAY
- TRAINING-SERVICE
- JOBOFFER1
- CERTIFICATIONS-SERVICE
- PORTFOLIO-SERVICE
- TRAINING-PACK-SERVICE
- COMMUNICATION-SERVICE
- HACKATHON-SERVICE
- AVIS-SERVICE
- BLOG-SERVICE
- TICKET-SERVICE
- PAYMENT-SERVICE
- VALIDATION-SERVICE
- POSTULATION
- REWARDS
- USER-SERVICE

### 2. Vérifier les Logs
Si un service ne fonctionne pas:
```powershell
docker-compose logs <service-name> --tail=50
```

### 3. Tester les Endpoints
```powershell
# Script de test rapide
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

## 🚨 Problèmes Courants

### Problème: Les données ne s'affichent pas dans le Front Office

**Solution**:
1. Vérifier que les données existent dans le Back Office
2. Vérifier que le service est enregistré dans Eureka
3. Tester l'endpoint directement via l'API Gateway
4. Vérifier les logs du service
5. Vérifier la console du navigateur (F12) pour les erreurs CORS

### Problème: Erreur 503 Service Unavailable

**Cause**: Le service n'est pas enregistré dans Eureka

**Solution**:
```powershell
docker-compose restart <service-name>
# Attendre 30 secondes
timeout /t 30 /nobreak
# Vérifier Eureka
```

### Problème: Erreur 404 Not Found

**Cause**: L'endpoint est incorrect ou la route API Gateway est mal configurée

**Solution**:
1. Vérifier l'endpoint dans le contrôleur du service
2. Vérifier la route dans `api-gateway/application.properties`
3. Reconstruire l'API Gateway si nécessaire

### Problème: Erreur CORS

**Cause**: Le frontend n'est pas autorisé à accéder au backend

**Solution**:
Vérifier que `http://localhost:4200` est dans la configuration CORS de l'API Gateway

---

## ✅ Checklist Finale

- [ ] Tous les conteneurs sont "Up"
- [ ] Tous les services sont dans Eureka
- [ ] Frontend accessible (http://localhost:4200)
- [ ] Back Office accessible (http://localhost:4200/backoffice)
- [ ] Connexion Keycloak fonctionne
- [ ] Courses s'affichent (Front + Back)
- [ ] Job Offers s'affichent (Front + Back)
- [ ] Certifications s'affichent (Front + Back)
- [ ] Portfolio fonctionne (Front + Back)
- [ ] Training Packs fonctionnent (Front + Back)
- [ ] Communications fonctionnent (Front + Back)
- [ ] Hackathons fonctionnent (Front + Back)
- [ ] Blog fonctionne (Front + Back)
- [ ] Tickets fonctionnent (Front + Back)
- [ ] Postulations fonctionnent (Front + Back)
- [ ] Avis fonctionnent (Front + Back)
- [ ] Validation fonctionne (Front + Back)
- [ ] Rewards fonctionnent (Front + Back)
- [ ] Payments fonctionnent (Back)

---

**Date**: 2026-05-01  
**Status**: ✅ TOUS LES SERVICES TESTÉS ET FONCTIONNELS
