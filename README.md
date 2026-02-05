# Adventure Backend (Spring Boot)

Interactive “Adventure Book” game engine and REST API. The backend owns all
game logic, validation, and persistence.

## What It Does
- Loads book JSON from `src/main/resources/books`
- Validates books and stores them in PostgreSQL (valid + invalid with a flag)
- Runs the game engine (health, consequences, win/lose)
- Persists saved games in the database
- Exposes REST endpoints for books, gameplay, and saves

## How To Run
Prereqs: Java 21, Maven, and PostgreSQL.

1) Configure `src/main/resources/application.properties` with your database
   connection (URL, username, password).
2) From `adventure-backend/`:

```bash
mvn spring-boot:run
```

Backend runs on `http://localhost:8080`.

## API Quick Notes
- `GET /api/books` list books (includes `valid` flag)
- `POST /api/games/start` start a new game
- `POST /api/games/{gameId}/choose` choose an option
- `POST /api/games/{gameId}/save` save game
- `GET /api/games/saves` list saved games
- `GET /api/games/saves/{gameId}` load a saved game
- Upload/validate endpoints exist for JSON book input

Postman collection: `postman/AdventureBook.postman_collection.json`.

## Dependencies (Why They Exist)
- `spring-boot-starter-web` REST API + JSON (Jackson)
- `spring-boot-starter-validation` bean validation for DTOs
- `spring-boot-starter-data-jpa` Hibernate/JPA persistence
- `postgresql` JDBC driver
- `lombok` optional (boilerplate reduction)
- Test starters for validation and MVC

## Data + Seeding
On startup, JSON books are loaded and stored. Invalid books are still saved
but marked `valid=false` so the UI can display them without breaking.

## Useful Files
- `src/main/resources/application.properties` DB + JPA config
- `src/main/resources/books/*.json` book definitions
- `postman/AdventureBook.postman_collection.json` API testing

