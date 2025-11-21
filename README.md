# TravelBuddy

Application mobile Android native bilingue (français/anglais) permettant aux utilisateurs de consulter des villes touristiques, de se connecter et d'ajouter des favoris.

## Structure du Projet

Le projet est organisé en deux modules:

1. **Backend** - Serveur API REST en Kotlin avec Ktor
2. **App** - Application Android en Kotlin

## Prérequis

- Android Studio Giraffe (2023.1.1) ou supérieur
- JDK 17 ou supérieur
- MySQL (via XAMPP ou autre serveur)
- Android 7.0+ (API level 24+) pour exécuter l'application

## Installation

### Base de données

1. Installez et démarrez MySQL (via XAMPP par exemple)
2. Créez une nouvelle base de données nommée `travel_buddy`
3. Exécutez le script SQL suivant:

```sql
CREATE DATABASE travel_buddy;

USE travel_buddy;

CREATE TABLE cities (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    country VARCHAR(100),
    description TEXT,
    image_url VARCHAR(255)
);

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    profile_image_url VARCHAR(255),
    verification_token VARCHAR(255) UNIQUE,
    is_verified BOOLEAN DEFAULT FALSE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE favorites (
    id INT AUTO_INCREMENT PRIMARY KEY,
    city_id INT NOT NULL,
    user_id INT NOT NULL,
    added_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (city_id) REFERENCES cities(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

### Backend

1. Ouvrez le projet dans Android Studio
2. Configurez `application.conf` si nécessaire (port, base de données)
3. Exécutez le backend avec Gradle:
   ```
   ./gradlew :backend:run
   ```

### Application Android

1. Ouvrez le projet dans Android Studio
2. Assurez-vous que l'émulateur ou l'appareil est connecté
3. Exécutez l'application:
   ```
   ./gradlew :app:installDebug
   ```

## Fonctionnalités

- **Authentification** - Inscription et connexion des utilisateurs
- **Multilangue** - Support français et anglais
- **Liste des villes** - Affichage de villes touristiques
- **Favoris** - Ajout/suppression de villes aux favoris
- **Intents explicites et implicites** - Navigation entre écrans, appels, SMS, recherche web

## Développement

Le projet utilise plusieurs technologies:

- **Backend**: Ktor, Exposed ORM, MySQL
- **Frontend**: Kotlin, Retrofit, Picasso, Material Design
- **Multilingue**: ressources localisées (values-fr, values-en)

## License

Ce projet est sous licence MIT.

## Configuration de la base de données MySQL dans XAMPP

L'application TravelBuddy utilise désormais une base de données MySQL hébergée sur XAMPP au lieu d'une base de données SQLite locale. Suivez ces étapes pour configurer la base de données :

### Étape 1 : Installer XAMPP

1. Téléchargez et installez XAMPP depuis [le site officiel](https://www.apachefriends.org/index.html)
2. Lancez le panneau de contrôle XAMPP et démarrez les services Apache et MySQL

### Étape 2 : Créer la base de données

1. Ouvrez votre navigateur et accédez à `http://localhost/phpmyadmin/`
2. Cliquez sur "New" pour créer une nouvelle base de données
3. Nommez-la "travel_buddy" et choisissez l'encodage "utf8mb4_general_ci"
4. Cliquez sur "Create"

### Étape 3 : Importer le schéma de la base de données

1. Dans phpMyAdmin, sélectionnez la base de données "travel_buddy"
2. Cliquez sur l'onglet "Import"
3. Sélectionnez le fichier `database_schema.sql` fourni dans le projet
4. Cliquez sur "Go" pour importer le schéma et les données initiales

### Étape 4 : Configurer l'application

1. Ouvrez le fichier `MySqlConnector.kt` dans le projet Android
2. Si nécessaire, modifiez les paramètres de connexion (nom d'utilisateur, mot de passe, etc.) pour correspondre à votre configuration XAMPP
3. Pour les tests sur émulateur, l'adresse "10.0.2.2" est utilisée pour se connecter à localhost

```kotlin
private const val HOST = "10.0.2.2" // Adresse IP de l'hôte (10.0.2.2 correspond à localhost sur l'émulateur)
private const val PORT = "3306" // Port MySQL par défaut
private const val DATABASE_NAME = "travel_buddy" // Nom de la base de données
private const val USERNAME = "root" // Nom d'utilisateur MySQL par défaut dans XAMPP
private const val PASSWORD = "" // Mot de passe MySQL par défaut dans XAMPP (souvent vide)
```

### Étape 5 : Fonctionnement avec un appareil physique

Si vous souhaitez tester l'application sur un appareil physique (au lieu d'un émulateur), vous devez :

1. Modifier l'adresse HOST dans `MySqlConnector.kt` pour utiliser l'adresse IP de votre ordinateur sur le réseau local
2. S'assurer que votre pare-feu autorise les connexions entrantes sur le port MySQL (3306)
3. Configurer MySQL dans XAMPP pour accepter les connexions distantes :
   - Ouvrez le fichier `my.ini` dans le dossier XAMPP (`xampp/mysql/bin/my.ini`)
   - Recherchez la ligne `bind-address = 127.0.0.1` et commentez-la avec #
   - Redémarrez le service MySQL

## Dépannage

- **Erreur de connexion à la base de données** : Vérifiez que les services XAMPP sont bien démarrés et que les informations de connexion sont correctes.
- **Erreur "Communications link failure"** : Vérifiez que l'application a la permission d'accéder à Internet et que la configuration réseau est correcte.
- **Erreur de sécurité réseau** : L'application est configurée pour permettre les connexions en texte clair vers localhost, mais certains appareils peuvent bloquer ce type de connexion. Vérifiez les paramètres de sécurité de votre appareil. 