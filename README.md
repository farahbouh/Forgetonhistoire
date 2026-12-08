<div align="center">

# Forge ton histoire

**Outil d'aide à l'écriture pour structurer un univers romanesque : personnages, lieux, événements et chronologie**

![Status](https://img.shields.io/badge/status-en%20cours-orange)
![Dernière mise à jour](https://img.shields.io/github/last-commit/farahbouh/Forgetonhistoire?label=derni%C3%A8re%20mise%20%C3%A0%20jour)

![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-6DB33F?logo=springboot&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-wrapper-02303A?logo=gradle&logoColor=white)
![API REST](https://img.shields.io/badge/API-REST-0D7377)
![Angular](https://img.shields.io/badge/Angular-interface%20connect%C3%A9e-DD0031?logo=angular&logoColor=white)
![CI](https://img.shields.io/github/actions/workflow/status/farahbouh/Forgetonhistoire/ci.yml?label=CI)
![Conventional Commits](https://img.shields.io/badge/Conventional%20Commits-1.0.0-yellow?logo=conventionalcommits)

[Installation](#mise-en-place) · [API](#api-rest) · [Signaler un bug](../../issues)

</div>

---

## Pourquoi ce projet ?

Application Java pour structurer un univers romanesque, avec gestion des personnages, lieux, événements et chronologie.

Le projet a été conçu pour centraliser les éléments narratifs dans un modèle cohérent et exploitable à travers une API REST et une interface console.

> **Avancement :** le backend Spring Boot est fonctionnel (API REST + console interactive + 28 tests JUnit). L'interface Angular est connectée et couvre un parcours complet : livres, univers, personnages (création, modification, dates, statut vivant/mort). Elle est disponible dans un dépôt séparé : [Forgetonhistoire-Web](https://github.com/farahbouh/Forgetonhistoire-Web).

---

## Stack technique

| | |
|---|---|
| **Backend** | Java 17, Spring Boot 4.2.0, Gradle |
| **API REST** | `@RestController` Spring MVC (`ForgeApiController`), JSON avec Gson |
| **Service** | `ForgeService` : logique métier, génération d'ID, persistance |
| **Données** | Fichier `bibliotheque.json`, créé et mis à jour automatiquement |
| **Console** | Menu en ligne de commande (`AppConsole` + `ConsoleRunner`), sans navigateur |
| **Tests** | JUnit 5 : `ForgeTests` (27 vérifications) + `ApiApplicationTests` (contextLoads) |
| **Lanceur** | `forge.sh` : un menu pour API / console / tests / rapport / build |
| **Frontend** | [Angular](https://github.com/farahbouh/Forgetonhistoire-Web) : composants standalone, signals, `HttpClient` |

__*Pourquoi Spring Boot ?*__

La logique métier reste en Java pur et indépendante du framework, pour garder un contrôle clair sur la conception orientée objet. Spring Boot apporte le serveur HTTP, l'injection de dépendances, la sérialisation JSON et un écosystème de tests standardisé, sans complexifier le code métier.

Le code de la version « Java pur » (avant migration) est conservé dans `old/` comme archive.

---

## Fonctionnalités

- **Organisation** : une bibliothèque contient des livres, chaque livre des univers, chaque univers des personnages, des lieux et des événements
- **Personnages** : dates de naissance et de décès, et vérification de leur cohérence (le décès ne peut pas précéder la naissance)
- **Lieux dans le temps** : un lieu peut changer de nom au fil des époques (par exemple Lugdunum, puis Lyon). Les périodes sont ordonnées et celles qui se chevauchent ou sont inversées sont refusées
- **Liens typés** : relier personnages, lieux et événements entre eux avec un type libre (famille, amitié, mentor, ennemi…), jusqu'à 5 types par cible
- **Calendrier** : une grille de dates triée, bornée, qui refuse les doublons et les dates hors limites
- **Filtrage** : retrouver les livres d'un type donné (Fantastique, Science-Fiction…)
- **Sauvegarde** : toute modification est enregistrée dans un fichier JSON, partagé par l'API et la version console
- **Version console** : utiliser l'application sans navigateur, depuis un menu dans le terminal

---

## API REST

Le serveur écoute sur `http://localhost:8080` et autorise les appels depuis une interface web (CORS via `@CrossOrigin(origins = "*")`).

| Route | Méthodes | Rôle |
|---|---|---|
| `/test` | GET | Vérifier que le serveur répond |
| `/api/livres` | GET, POST | Lister ou créer des livres |
| `/api/univers?livreId=` | GET, POST, DELETE | Lister, créer ou supprimer les univers d'un livre |
| `/api/personnages?universId=` | GET, POST, PUT, DELETE | Lister, créer, modifier ou supprimer les personnages d'un univers |
| `/api/lieux?universId=` | GET, POST, PUT | Lister, créer ou modifier les lieux d'un univers |
| `/api/evenements?universId=` | GET, POST, PUT | Lister, créer ou modifier les événements d'un univers |
| `/api/calendrier?universId=` | GET, POST | Lire ou alimenter le calendrier d'un univers |
| `/api/liens?sourceType=&sourceId=` | GET, POST, DELETE | Lister, créer ou supprimer les liens typés d'une entité |

Exemple :

```bash
curl -X POST "http://localhost:8080/api/personnages?universId=1" \
  -H "Content-Type: application/json" \
  -d '{"nom":"Baggins","prenom":"Bilbon","description":"Hobbit"}'
# {"statut":"ok","id":7}
```

Au premier lancement, si `bibliotheque.json` est vide, trois livres de démonstration (Le Seigneur des Anneaux, Star Wars, Chroniques parallèles) sont créés.

---

## Mise en place

Il vous faut Java 17 ou plus récent. Gradle est fourni par le wrapper (`gradlew`), il n'y a rien d'autre à installer : les dépendances sont téléchargées automatiquement.

**Cloner :**

```bash
git clone https://github.com/farahbouh/Forgetonhistoire.git
cd Forgetonhistoire
```

**Lanceur (recommandé) :**

```bash
./forge.sh
```

Le menu propose :

1. Lancer l'API REST (port 8080)
2. Lancer la console interactive
3. Lancer les tests (JUnit)
4. Voir le rapport HTML des tests
5. Build complet (compile + tests)
6. Quitter

**Commandes directes (sans `forge.sh`) :**

```bash
cd api

# API REST
./gradlew bootRun

# Console interactive
./gradlew bootRun --args='--forge.console=true --spring.main.web-application-type=none' --console=plain

# Tests + rapport
./gradlew test --rerun-tasks
xdg-open build/reports/tests/test/index.html

# Build complet
./gradlew build
```

Le serveur démarre sur http://localhost:8080 ; testez-le avec `http://localhost:8080/test`.

>  **API ou console, jamais les deux en même temps** : elles écrivent dans le même fichier `bibliotheque.json`.

<details>
<summary>Structure du projet</summary>

```text
.
├── api/                              # Backend Spring Boot
│   ├── build.gradle
│   ├── settings.gradle
│   ├── gradlew / gradlew.bat
│   ├── src/main/java/com/forge/api/
│   │   ├── ApiApplication.java
│   │   ├── api/ForgeApiController.java
│   │   ├── service/ForgeService.java
│   │   ├── console/{AppConsole,ConsoleRunner}.java
│   │   ├── elements/{Evenement,Lien,Lieux,Personnage}.java
│   │   ├── temporalite/{Calendrier,Compteur,Date}.java
│   │   ├── verification/comparateur.java
│   │   └── vueglobale/{Bibliotheque,Livre,Univers}.java
│   ├── src/main/resources/application.properties
│   ├── src/test/java/com/forge/api/
│   │   ├── ApiApplicationTests.java
│   │   └── ForgeTests.java           # 27 tests
│   └── bibliotheque.json             # données (non versionnées)
├── old/                              # Archive de la version Java pur
│   ├── AppConsole.java
│   ├── Main.java
│   ├── ServeurApi.java
│   ├── bibliotheque.json
│   └── gson.jar
├── forge.sh                          # Lanceur unique
└── README.md
```

</details>

<details>
<summary>Un problème au lancement ?</summary>

- **Port 8080 déjà utilisé** : `lsof -i :8080` pour identifier le processus, puis `kill -9 <PID>`.
- **Tests en cache** : `./gradlew test --rerun-tasks` pour forcer la ré-exécution.
- **Caractères accentués illisibles** : Gradle est en UTF-8 par défaut, aucun réglage à faire.
- **Repartir de zéro** : supprimez `api/bibliotheque.json` et les données de démonstration seront recréées.

</details>

---

## Prochaines étapes

**Interface Angular** (voir [Forgetonhistoire-Web](https://github.com/farahbouh/Forgetonhistoire-Web))
- Écrans pour les lieux et les événements

**API Spring Boot**
- Exposer les routes pour les lieux et les événements dans l'interface

---

## Ce que ce projet m'a appris

- Modéliser des données interconnectées en programmation orientée objet (liens entre personnages, lieux et événements)
- Gérer le temps dans un modèle : périodes, chevauchements, cohérence des dates
- Exposer un modèle Java via une API REST, avec les codes d'erreur HTTP, le CORS et la sérialisation JSON
- Migrer une application Java pur vers Spring Boot (Gradle, injection de dépendances, `@RestController`)
- Écrire des tests JUnit et les organiser par préoccupation (27 tests indépendants plutôt qu'un `main()` monolithique)
- Modéliser des relations typées entre entités, avec limite par cible et validation côté API

---

<div align="center">

Réalisé par [Farah](https://github.com/farahbouh)

Contact : [LinkedIn](https://www.linkedin.com/in/farahbouh) · [Email](mailto:farah.bouhnaida@gmail.com)

</div>