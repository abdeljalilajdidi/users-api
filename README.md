# Users API – Spring Boot 4 / architecture hexagonale

API REST de génération, d'import et d'authentification d'utilisateurs (JWT).

| | |
| --- | --- |
| Java | 21 |
| Framework | Spring Boot 4.2.0, Spring Security, Spring Data JPA |
| Build | Maven |
| Base de données | H2 en mémoire (aucune configuration) |
| JWT | jjwt 0.13.0 (HS256, validité 60 min) |
| Données | Datafaker 2.7.0 |
| Documentation | springdoc-openapi 3.2.1 (Swagger UI) |
| Port | **9090** |

## Lancer l'application

```bash
./mvnw spring-boot:run      # Maven Wrapper, pas besoin d'installer Maven (mvnw.cmd sous Windows)
# ou
mvn clean package && java -jar target/users-api-1.0.0.jar
```

Aucune configuration manuelle n'est nécessaire.

- Swagger UI : http://localhost:9090/swagger-ui.html
- OpenAPI JSON : http://localhost:9090/v3/api-docs
- Console H2 : http://localhost:9090/h2-console (JDBC URL `jdbc:h2:mem:usersdb`, utilisateur `sa`, mot de passe vide)

## Endpoints

| Méthode | URL | Sécurisé | Description |
| --- | --- | --- | --- |
| GET | `/api/users/generate?count=100` | non | Télécharge un fichier `users.json` de `count` utilisateurs réalistes (1 à 10 000) |
| POST | `/api/users/batch` (multipart, champ `file`) | non | Importe le fichier ; renvoie `{ "total", "imported", "notImported" }` |
| POST | `/api/auth` | non | `{ "username", "password" }` (username **ou** email) → `{ "accessToken" }` |
| GET | `/api/users/me` | oui | Profil de l'utilisateur connecté |
| GET | `/api/users/{username}` | oui | Admin : tout profil. User : uniquement le sien (sinon 403) |

Règles appliquées :
- Mot de passe généré : 6 à 10 caractères ; rôle tiré au hasard entre `user` et `admin`.
- Les données sont générées avec une locale cohérente par utilisateur :
  ville réelle, code pays ISO2, téléphone au format local.
- Import : doublons d'email ou de username refusés (en base **et** à l'intérieur du fichier),
  enregistrements incomplets refusés, mots de passe encodés en **BCrypt** avant l'enregistrement.
- Le JWT contient l'email (`sub` et claim `email`), le username et le rôle.
- Le mot de passe n'est jamais renvoyé par l'API. Les erreurs sont renvoyées en JSON
  (400, 401, 403, 404).

## Tester dans Swagger

1. **GET /api/users/generate** avec `count = 20` → *Execute* → lien *Download file*.
   (Dans le navigateur, http://localhost:9090/api/users/generate?count=100 déclenche directement le téléchargement.)
2. **POST /api/users/batch** → *Choose File* → sélectionner `users.json` → *Execute*.
   Un second import du même fichier renvoie `imported: 0`.
3. Ouvrir `users.json`, choisir un utilisateur et copier son `username` (ou `email`) et son `password`.
4. **POST /api/auth** avec ces identifiants → copier `accessToken`.
5. Bouton **Authorize** (en haut) → coller le jeton → *Authorize*.
6. **GET /api/users/me** → profil de l'utilisateur.
7. **GET /api/users/{username}** :
   - avec un jeton `user` et le username d'un autre → **403** ;
   - avec un jeton `admin` → profil de n'importe quel utilisateur.

## Logs et traçabilité

Chaque action est tracée (SLF4J / Logback), dans la console et dans le fichier `logs/users-api.log`
(rotation à 10 Mo, 7 fichiers conservés). Chaque ligne porte l'identifiant de la requête et l'utilisateur :

```
INFO [req=2a357581 user=] ... GenerateUsersService : Génération de 100 utilisateurs demandée
INFO [req=2a357581 user=] ... GenerateUsersService : 100 utilisateurs générés en 274 ms (48 admin, 52 user)
INFO [req=2a357581 user=] ... ACCESS               : GET /api/users/generate?count=100 -> 200 (407 ms) utilisateur=anonyme
WARN [req=4510f29e user=] ... ImportUsersService   : Import - enregistrement #3 rejeté : déjà présent en base (username=..., email=...)
INFO [req=4510f29e user=] ... ImportUsersService   : Import terminé : total=100, importés=97, non importés=3 (doublons=3, invalides=0)
WARN [req=f7aaee5a user=] ... AuthenticationService: Authentification refusée : mot de passe incorrect pour username=...
WARN [req=9c01d2e4 user=karla.reis781] ... ProfileService : Accès refusé : karla.reis781 (rôle user) a tenté de consulter le profil de '...'
```

| Action | Ce qui est tracé |
| --- | --- |
| Toute requête `/api/**` | journal `ACCESS` : méthode, URL, statut, durée, utilisateur, IP ; en-tête de réponse `X-Request-Id` |
| Génération | nombre demandé, nombre généré, durée, répartition admin / user ; refus si `count` invalide |
| Import | début, chaque enregistrement rejeté avec sa raison (doublon fichier, doublon base, invalide), bilan |
| Connexion | succès (username, email, rôle), échec (identifiant inconnu ou mot de passe incorrect) |
| Profils | consultation de son profil, d'un autre profil, accès refusé (403), profil introuvable (404) |
| Sécurité | jeton invalide ou expiré, accès non authentifié (401), erreurs inattendues (500, avec la trace) |

Les mots de passe et les jetons JWT ne sont jamais écrits dans les logs (vérifié par un test).
Pour plus de détail, passer `logging.level.com.med.usersapi` à `DEBUG` dans `application.yml`.

## Tests

```bash
mvn test
```

38 tests :
- **Domaine** : règle « admin voit tout, user voit son profil », lecture du rôle.
- **Application** (Mockito, sans Spring) : génération (bornes, unicité), import (doublons base / fichier,
  invalides, encodage du mot de passe), authentification (username, email, mauvais mot de passe), profils (403, 404).
- **Adaptateurs** : Datafaker (500 utilisateurs : champs remplis, mot de passe 6-10, rôles, pas de « example/test »),
  JWT (email présent, jeton falsifié ou expiré refusé).
- **Intégration** (`@SpringBootTest` + MockMvc + H2) : parcours generate → batch → auth → me → {username},
  sécurité 401/403, fichier invalide, Swagger exposé.
- **Logs** : chaque action produit sa ligne de log, sans mot de passe ni jeton.
- **Architecture** : `domain` et `application` n'importent ni Spring, ni JPA, ni jjwt, ni Datafaker.

## Architecture hexagonale

```
com.med.usersapi
├── domain/                      Java pur : User, Role, exceptions métier
├── application/
│   ├── port/in/                 cas d'usage : GenerateUsers, ImportUsers, Authenticate, GetProfile
│   ├── port/out/                UserRepositoryPort, PasswordEncoderPort, TokenProviderPort, FakeUserGeneratorPort
│   ├── dto/                     ImportReport
│   └── service/                 implémentations des cas d'usage (sans annotation Spring)
└── infrastructure/
    ├── adapter/in/web/          contrôleurs REST, DTO, gestion des erreurs
    ├── adapter/out/persistence/ JPA + H2
    ├── adapter/out/security/    BCrypt, JWT (jjwt)
    ├── adapter/out/faker/       Datafaker
    └── config/                  Spring Security + filtre JWT, OpenAPI, câblage des services (BeanConfig)
```

Les dépendances pointent toujours vers le domaine : les adaptateurs implémentent les ports,
et les services sont instanciés dans `BeanConfig`. Le cœur métier se teste sans contexte Spring.

## Configuration (optionnelle)

`src/main/resources/application.yml` contient des valeurs par défaut. En production, définir
la variable d'environnement `APP_JWT_SECRET` (clé Base64 d'au moins 256 bits).
