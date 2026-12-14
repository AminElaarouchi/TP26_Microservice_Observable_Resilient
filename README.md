# TP26 — Microservices observables et résilients

Le projet comprend `pricing-service` (port 8082) et `book-service` (port 8081). Le profil `dev` utilise H2 ; le profil `docker` utilise MySQL. L'emprunt d'un livre décrémente son stock sous transaction et verrou SQL `PESSIMISTIC_WRITE`. L'appel au prix utilise des délais maximaux, trois essais, un circuit breaker et un prix de secours de `0.0`.

## Tests locaux

```powershell
mvn clean test
mvn -pl pricing-service spring-boot:run
mvn -pl book-service spring-boot:run -Dspring-boot.run.profiles=dev
```

Dans des terminaux séparés, appeler `GET http://localhost:8081/actuator/health`, `GET http://localhost:8082/api/prices/1` puis créer un livre et l'emprunter :

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/books -ContentType 'application/json' -Body '{"title":"Dune","author":"Herbert","stock":3}'
Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/books/1/borrow
```

`PUT http://localhost:8082/api/prices/failure/true` provoque des réponses 503 du service de prix afin de vérifier le fallback ; `false` le rétablit.

## Docker Compose

```powershell
Copy-Item .env.example .env
# Modifier les deux mots de passe dans .env.
docker compose up -d --build
docker compose ps
```

La configuration lance MySQL avec un volume, pricing-service et trois instances de book-service : ports hôtes 8081, 8083 et 8084, tous dirigés vers le port interne 8081. Les vérifications de santé MySQL et pricing retardent le démarrage des livres jusqu'à ce que leurs dépendances soient prêtes.

Créer un livre sur 8081 et lire `/api/books` sur 8083/8084 pour vérifier la base partagée. Emprunter un livre de stock 3 sur les trois ports : les trois premiers emprunts réussissent, le quatrième répond 409. `/api/debug/instance` affiche le nom de chaque conteneur.

Pour vérifier la persistance du volume : `docker compose down`, puis `docker compose up -d` et relire la liste. Pour tester la panne de prix : `docker compose stop pricing-service`, emprunter un livre encore disponible et vérifier que `price` vaut `0.0`.
