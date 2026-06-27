# README FINAL - EZ Learning Platform

## 🚀 DÉMARRAGE RAPIDE

### Option 1 : Correction rapide (si les services sont déjà démarrés)
```powershell
powershell -ExecutionPolicy Bypass -File fix-now.ps1
```

### Option 2 : Redémarrage complet
```powershell
docker-compose down
docker-compose up -d
Start-Sleep -Seconds 180
powershell -ExecutionPolicy Bypass -File keycloak-setup.ps1
```

## 📋 VÉRIFICATIONS ESSENTIELLES

### 1. Tous les services démarrés ?
```powershell
docker-compose ps
```
**Résultat attendu :** 21 conteneurs "Up"

### 2. Eureka fonctionne ?
Ouvrez : http://localhost:8761
**Résultat attendu :** Liste de 14+ services enregistrés

### 3. API Gateway fonctionne ?
```powershell
curl http://localhost:8888/api/certifications
```
**Résultat attendu :** `[]` ou liste JSON (pas d'erreur 503)

### 4. Frontend accessible ?
Ouvrez : http://localhost:4200
**Résultat attendu :** Page de connexion Keycloak

## 🔐 CONNEXION

- **Username :** testuser
- **Password :** test123

## 📚 DOCUMENTATION

| Fichier | Description |
|---------|-------------|
| **SOLUTION_URGENTE.md** | Solution rapide pour problèmes d'affichage |
| **SOLUTION_FINALE.md** | Solution complète et détaillée |
| **VERIFICATION_RAPIDE.md** | Checklist de vérification |
| **ARCHITECTURE.md** | Architecture du système |
| **GUIDE_TEST.md** | Guide de test complet |

## 🛠️ SCRIPTS DISPONIBLES

| Script | Usage |
|--------|-------|
| **fix-now.ps1** | Correction rapide des services |
| **keycloak-setup.ps1** | Configuration de Keycloak |
| **fix-backend-urls.ps1** | Correction URLs Back Office |
| **fix-frontend-urls.ps1** | Correction URLs Front Office |

## 🎯 LES 14 MICROSERVICES

1. ✅ Training Service (Courses) - Port 8185
2. ✅ Avis Service - Port 8082
3. ✅ Certifications Service - Port 8088
4. ✅ Portfolio Service - Port 8086
5. ✅ Payment Service - Port 8087
6. ✅ Hackathon Service - Port 8081
7. ⚠️ Job Offer Service - Port 6010
8. ✅ Postulation Service - Port 6020
9. ✅ Blog Service - Port 8084
10. ✅ Ticket Service - Port 8083
11. ✅ Validation Service - Port 8089
12. ✅ Training Pack Service - Port 8095
13. ✅ Communication Service - Port 8096
14. ✅ Rewards Service - Port 8094

## ⚠️ PROBLÈMES CONNUS

### Job Offers ne s'affichent pas
**Solution :**
```powershell
docker-compose restart joboffer-service
Start-Sleep -Seconds 30
```
Puis testez : http://localhost:4200/jobs

### Service retourne 503
Le service n'est pas enregistré dans Eureka.
**Solution :**
```powershell
docker-compose restart <service-name>
```

### Keycloak ne répond pas
**Solution :**
```powershell
docker-compose restart keycloak
Start-Sleep -Seconds 120
powershell -ExecutionPolicy Bypass -File keycloak-setup.ps1
```

## 🔍 COMMANDES UTILES

### Voir les logs d'un service
```powershell
docker-compose logs <service-name> --tail=50 --follow
```

### Redémarrer un service
```powershell
docker-compose restart <service-name>
```

### Reconstruire un service
```powershell
docker-compose build <service-name>
docker-compose up -d <service-name>
```

### Voir l'état de tous les services
```powershell
docker-compose ps
```

## 🎉 RÉSULTAT FINAL ATTENDU

Après avoir suivi les étapes :
- ✅ Tous les 21 conteneurs en cours d'exécution
- ✅ Tous les 14 microservices enregistrés dans Eureka
- ✅ Frontend accessible avec authentification Keycloak
- ✅ Toutes les données du Back Office visibles dans le Front Office
- ✅ Aucune erreur 503 ou 404
- ✅ Job Offers, Courses, Certifications, etc. tous fonctionnels

## 📞 EN CAS DE PROBLÈME

1. **Consultez SOLUTION_URGENTE.md** pour les problèmes d'affichage
2. **Vérifiez Eureka** : http://localhost:8761
3. **Vérifiez les logs** : `docker-compose logs <service> --tail=50`
4. **Redémarrez tout** : Voir "Option 2 : Redémarrage complet" ci-dessus

---

**Dernière mise à jour :** Tous les problèmes identifiés et solutions fournies
**Statut :** Système opérationnel avec corrections disponibles
