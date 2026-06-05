# Application de Localisation (GPS + Google Maps)

Une application Android robuste permettant de suivre la position GPS en temps réel, de l'envoyer à un serveur distant via Volley, et d'afficher l'historique des positions sur une carte Google Maps.

## 🚀 Fonctionnalités

- **Suivi GPS en Temps Réel** : Récupération automatique de la latitude, longitude, altitude et précision.
- **Synchronisation Serveur** : Envoi automatique des coordonnées à un serveur PHP/MySQL distant via des requêtes POST.
- **Sécurité et Identification** : Identification unique de chaque appareil (via ANDROID_ID ou IMEI) avec le préfixe de variable `drk_`.
- **Affichage sur Carte** : Visualisation de l'historique des positions avec des marqueurs dynamiques sur Google Maps.
- **Gestion des Permissions** : Gestion complète des permissions de localisation à l'exécution (Runtime Permissions).

## 🛠️ Stack Technique

- **Langage** : Java
- **Réseau** : [Volley](https://github.com/google/volley) (Gestion des requêtes HTTP)
- **Cartographie** : Google Maps SDK for Android
- **Backend** : PHP / MySQL (Scripts `createPosition.php` et `showPositions.php`)
- **Build System** : Gradle (KTS)

## 📋 Prérequis

1.  **Serveur Web** : Un serveur (XAMPP, WAMP ou distant) avec les scripts PHP fournis dans le dossier `/localisation`.
2.  **Base de données** : Une table MySQL nommée `position` avec les colonnes `latitude`, `longitude`, `date`, et `imei`.
3.  **Clé API Google Maps** : Une clé valide configurée dans la console Google Cloud.

## 🔧 Configuration

### 1. Clé Google Maps
Ouvrez le fichier `app/src/main/res/values/google_maps_api.xml` et remplacez :
```xml
<string name="google_maps_key">VOTRE_CLE_API</string>
```

### 2. Adresse du Serveur
Dans `MainActivity.java` et `MapsActivity.java`, mettez à jour la variable `drk_insertUrl` et `drk_showUrl` avec l'adresse IP de votre serveur :
```java
private final String drk_insertUrl = "http://VOTRE_IP/localisation/createPosition.php";
```

## 📸 Aperçu

- **Écran Principal** : Affiche les coordonnées actuelles et permet de lancer la carte.
- **Écran Carte** : Affiche tous les points enregistrés en base de données sous forme de marqueurs.

## 🛡️ Sécurité (Développement)
L'application utilise `android:usesCleartextTraffic="true"` dans le `AndroidManifest.xml` pour permettre les tests sur des serveurs locaux en HTTP.

---
*Développé dans le cadre du TP Localisation.*