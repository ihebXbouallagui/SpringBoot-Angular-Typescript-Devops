# Configuration Keycloak pour EZ Learning

## État actuel

✅ Keycloak est configuré et fonctionne sur `http://localhost:9090`
✅ Realm "Ezlearning" créé
✅ Client "frontend" configuré avec PKCE
✅ Utilisateur de test créé

## Accès

### Console d'administration Keycloak
- URL: `http://localhost:9090/admin`
- Identifiants: `admin` / `admin`

### Frontend
- URL: `http://localhost:4200` (Front Office)
- URL: `http://localhost:4200/backoffice/` (Back Office)

### Utilisateur de test
- Username: `testuser`
- Password: `test123`
- Email: `test@ezlearning.com`

## Configuration

Le realm "Ezlearning" est configuré avec :
- Enregistrement des utilisateurs activé
- Connexion par email activée
- Réinitialisation du mot de passe activée
- Protection contre les attaques par force brute activée

Le client "frontend" est configuré avec :
- Type: Public (pas de secret client)
- PKCE activé (méthode S256)
- Redirect URIs: `http://localhost:4200/*`
- Web Origins: `http://localhost:4200`

## Reconfiguration

Si vous devez reconfigurer Keycloak, exécutez :

```powershell
powershell -ExecutionPolicy Bypass -File keycloak-setup.ps1
```

Le script va :
1. Attendre que Keycloak soit prêt
2. Créer le realm "Ezlearning" (si non existant)
3. Créer le client "frontend" (si non existant)
4. Créer l'utilisateur de test (si non existant)

## Problèmes connus

### user-service redémarre continuellement
Le service `user-service` a un conflit de beans Spring (`securityConfig`). Ce problème doit être résolu dans le code source du service. Le frontend peut fonctionner sans ce service pour les tests d'authentification.

### Keycloak healthcheck "unhealthy"
Le healthcheck Docker utilise une commande qui n'est pas disponible dans le conteneur. Keycloak fonctionne correctement malgré ce statut. Le healthcheck sera corrigé dans une prochaine mise à jour.

## Services disponibles

Tous les services sont accessibles via l'API Gateway sur `http://localhost:8888` :

- Discovery Server: `http://localhost:8761`
- API Gateway: `http://localhost:8888`
- Training Service: `http://localhost:8185`
- Avis Service: `http://localhost:8082`
- Blog Service: `http://localhost:8084`
- Certifications Service: `http://localhost:8088`
- Payment Service: `http://localhost:8087`
- Portfolio Service: `http://localhost:8086`
- Hackathon Service: `http://localhost:8081`
- Job Offer Service: `http://localhost:6010`
- Postulation Service: `http://localhost:6020`
- Ticket Service: `http://localhost:8083`
- Validation Service: `http://localhost:8089`
- Training Pack Service: `http://localhost:8095`
- Communication Service: `http://localhost:8096`
- Rewards Service: `http://localhost:8094`
- RabbitMQ Management: `http://localhost:15672` (guest/guest)
- MySQL: `localhost:3306` (root/root)
