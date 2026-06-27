# Initialisation des Utilisateurs

## Prérequis
- MySQL doit être démarré
- La base de données `easylearning_trainingpack` doit exister

## Méthode 1: Via MySQL Command Line

```bash
mysql -u root -p < init_users.sql
```

Ou si vous n'avez pas de mot de passe root:

```bash
mysql -u root < init_users.sql
```

## Méthode 2: Via MySQL Workbench ou phpMyAdmin

1. Ouvrez MySQL Workbench ou phpMyAdmin
2. Sélectionnez la base de données `easylearning_trainingpack`
3. Ouvrez le fichier `init_users.sql`
4. Exécutez le script

## Méthode 3: Via Docker

Si vous utilisez Docker:

```bash
docker exec -i mysql-db mysql -u root < Formations/training-pack-service/init_users.sql
```

## Vérification

Après l'exécution du script, vous devriez avoir 15 utilisateurs dans la table `users`.

Pour vérifier:

```sql
USE easylearning_trainingpack;
SELECT id, username, first_name, last_name, email FROM users;
```

## Utilisateurs créés

| ID | Username | Nom complet | Email |
|----|----------|-------------|-------|
| 1 | admin | Admin System | admin@ezlearning.com |
| 2 | mohamed.benali | Mohamed Ben Ali | mohamed.benali@ezlearning.com |
| 3 | fatma.trabelsi | Fatma Trabelsi | fatma.trabelsi@ezlearning.com |
| 4 | ahmed.gharbi | Ahmed Gharbi | ahmed.gharbi@student.com |
| 5 | salma.mansour | Salma Mansour | salma.mansour@student.com |
| 6 | youssef.kacem | Youssef Kacem | youssef.kacem@student.com |
| 7 | amira.bouaziz | Amira Bouaziz | amira.bouaziz@student.com |
| 8 | mehdi.jebali | Mehdi Jebali | mehdi.jebali@ezlearning.com |
| 9 | nour.hamdi | Nour Hamdi | nour.hamdi@student.com |
| 10 | karim.sassi | Karim Sassi | karim.sassi@student.com |
| 11 | leila.ben.salem | Leila Ben Salem | leila.bensalem@ezlearning.com |
| 12 | omar.chedly | Omar Chedly | omar.chedly@student.com |
| 13 | ines.mrad | Ines Mrad | ines.mrad@student.com |
| 14 | rami.touati | Rami Touati | rami.touati@ezlearning.com |
| 15 | sarra.khelifi | Sarra Khelifi | sarra.khelifi@student.com |

## Troubleshooting

### Erreur: Table 'users' doesn't exist

Assurez-vous que le service `training-pack-service` a bien créé la table. Redémarrez le service:

```bash
docker-compose restart training-pack-service
```

### Erreur: Access denied

Vérifiez les credentials MySQL dans le fichier `docker-compose.yml`.

### La liste des utilisateurs ne s'affiche pas dans le frontend

1. Vérifiez que le backend est démarré: `http://localhost:9090/api/users`
2. Vérifiez les logs du frontend: `docker-compose logs -f ez-frontend`
3. Ouvrez la console du navigateur (F12) pour voir les erreurs
