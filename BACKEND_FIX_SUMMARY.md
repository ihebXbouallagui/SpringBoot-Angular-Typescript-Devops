# Résolution des problèmes de connexion Backend

## Problèmes identifiés

1. **Back Office utilisait le mauvais port** : `http://localhost:8090` au lieu de `http://localhost:8888`
2. **API Gateway configuré sur le mauvais port** : Port `9090` au lieu de `8888`
3. **Conflit de port** : Keycloak utilisait le port `9090`, qui était aussi configuré pour l'API Gateway

## Solutions appliquées

### 1. Correction des URLs du Back Office (24 fichiers modifiés)

Tous les services du Back Office ont été mis à jour pour utiliser le bon port de l'API Gateway :

**Avant** : `http://localhost:8090`
**Après** : `http://localhost:8888`

**Fichiers modifiés** :
- Services de certification
- Services de portfolio
- Services de job offers
- Services de communication
- Services de training packs
- Services de hackathon
- Services de blog et tickets
- Services de postulations
- Et tous les autres services du Back Office

### 2. Correction du port de l'API Gateway

**Fichier** : `Formations/api-gateway/src/main/resources/application.properties`

**Changement** :
```properties
# Avant
server.port=9090

# Après
server.port=8888
```

### 3. Configuration CORS de l'API Gateway

L'API Gateway est déjà configuré avec CORS pour accepter les requêtes du frontend :

```properties
spring.cloud.gateway.globalcors.cors-configurations.'[/**]'.allowedOrigins=http://localhost:4200,http://localhost:4201,http://localhost:4300,http://localhost:3000,http://localhost:9090,http://localhost:8090
spring.cloud.gateway.globalcors.cors-configurations.'[/**]'.allowedMethods=GET,POST,PUT,PATCH,DELETE,OPTIONS
spring.cloud.gateway.globalcors.cors-configurations.'[/**]'.allowedHeaders=*
spring.cloud.gateway.globalcors.cors-configurations.'[/**]'.allowCredentials=true
```

## Architecture finale

```
Frontend (localhost:4200)
    ↓
API Gateway (localhost:8888)
    ↓
Eureka Discovery Server (localhost:8761)
    ↓
Microservices:
    - Certifications Service (8088)
    - Portfolio Service (8086)
    - Job Offer Service (6010)
    - Postulation Service (6020)
    - Training Pack Service (8095)
    - Communication Service (8096)
    - Training Service (8185)
    - Avis Service (8082)
    - Blog Service (8084)
    - Ticket Service (8083)
    - Validation Service (8089)
    - Payment Service (8087)
    - Hackathon Service (8081)
    - Rewards Service (8094)
```

## Services auxiliaires

- **Keycloak** : `http://localhost:9090` (authentification)
- **MySQL** : `localhost:3306`
- **RabbitMQ** : `localhost:5672` (Management: `localhost:15672`)

## Test de fonctionnement

Pour tester que tout fonctionne :

1. **Accéder au frontend** : `http://localhost:4200`
2. **Se connecter avec Keycloak** : 
   - Username: `testuser`
   - Password: `test123`
3. **Tester les fonctionnalités** :
   - Certifications : Créer une nouvelle certification
   - Portfolio : Ajouter un portfolio
   - Job Offers : Créer une entreprise et une offre d'emploi
   - Packs & Communication : Créer un pack de formation

## Commandes utiles

### Vérifier l'état des services
```powershell
docker-compose ps
```

### Voir les logs d'un service
```powershell
docker-compose logs <service-name> --tail=50
```

### Redémarrer un service
```powershell
docker-compose restart <service-name>
```

### Reconstruire et redémarrer tous les services
```powershell
docker-compose down
docker-compose build
docker-compose up -d
```

## Problèmes connus

### user-service redémarre continuellement

Le service `user-service` a un conflit de beans Spring (`securityConfig`). Ce problème doit être résolu dans le code source du service. Les autres services fonctionnent correctement sans lui.

**Solution temporaire** : Le service peut être désactivé si nécessaire en commentant sa section dans `docker-compose.yml`.

## Scripts créés

1. **keycloak-setup.ps1** : Configure automatiquement Keycloak avec le realm Ezlearning
2. **fix-backend-urls.ps1** : Corrige les URLs du Back Office (déjà exécuté)

## Vérification finale

Tous les microservices devraient maintenant être accessibles via l'API Gateway :

```bash
# Test certifications
curl http://localhost:8888/api/certifications

# Test portfolio
curl http://localhost:8888/api/portfolio

# Test job offers
curl http://localhost:8888/joboffer-service/joboffer

# Test training packs
curl http://localhost:8888/api/training-packs

# Test communications
curl http://localhost:8888/api/communications
```

## Prochaines étapes

Si vous rencontrez encore des problèmes :

1. Vérifiez les logs du service concerné
2. Vérifiez que le service est enregistré dans Eureka : `http://localhost:8761`
3. Vérifiez la configuration CORS de l'API Gateway
4. Assurez-vous que le frontend utilise bien `http://localhost:8888` pour toutes les requêtes
