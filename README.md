# Reading List

[![CI](https://github.com/gcu-wajid-ali/reading-list/actions/workflows/ci.yml/badge.svg)](https://github.com/gcu-wajid-ali/reading-list/actions/workflows/ci.yml)

A small full-stack CRUD app for keeping a personal reading list: a **Spring Boot** REST API with JPA and validation, and a **Next.js** (App Router, TypeScript) front end.

![Reading List UI](docs/reading-list-ui.png)

## Features

- Add, edit, delete and list books (title, author, status, rating, notes).
- Three statuses: **To read**, **Reading**, **Finished**, with a one-click status change on each card.
- Filter the shelf by status and search by title or author. Both are handled server-side (`?status=` and `?q=`), case-insensitively, with `%` and `_` treated as literal characters.
- A shelf summary (totals per status and the average rating) from `GET /api/books/stats`.
- Interactive API docs with Swagger UI at http://localhost:8080/swagger-ui.html.
- A real business rule: a rating (1–5) can only be given to a *finished* book. The API enforces it and the form disables the field until it applies.
- Field-level validation errors from the API are shown next to the inputs.
- Starter books are seeded on first run; data persists in a file-backed H2 database.

## Stack

| Layer    | Tech                                                         |
| -------- | ------------------------------------------------------------ |
| API      | Java 17, Spring Boot 3.3, Spring Web, Spring Data JPA, Bean Validation |
| Database | H2 (file-backed, `backend/data/`)                            |
| Web      | Next.js 15 (App Router), React 19, TypeScript, plain CSS     |
| API docs | springdoc-openapi (Swagger UI)                               |
| Tests    | JUnit 5 + MockMvc (19 tests)                                 |

## Run it

You need Java 17+ and Node 20+. Maven is bundled through the wrapper.

```bash
# 1. API on http://localhost:8080
cd backend
./mvnw spring-boot:run

# 2. Web on http://localhost:3000 (new terminal)
cd frontend
npm install
npm run dev
```

The Next.js app proxies `/api/*` to the Spring Boot service through a rewrite in `next.config.mjs`, so the browser never needs CORS. If the API runs elsewhere, set `BACKEND_URL`:

```bash
BACKEND_URL=http://api.example.com:8080 npm run dev
```

### Tests and build

```bash
cd backend && ./mvnw test
cd frontend && npm run typecheck && npm run build
```

## API

Base path: `/api/books`

| Method   | Path                  | Description                                   |
| -------- | --------------------- | --------------------------------------------- |
| `GET`    | `/api/books`          | List books, newest activity first. Optional `?status=TO_READ\|READING\|FINISHED` and `?q=` (title or author contains) |
| `GET`    | `/api/books/stats`    | `{ total, toRead, reading, finished, averageRating }` |
| `GET`    | `/api/books/{id}`     | Fetch one book (`404` if missing)             |
| `POST`   | `/api/books`          | Create a book (`201` + `Location` header)     |
| `PUT`    | `/api/books/{id}`     | Replace a book                                |
| `DELETE` | `/api/books/{id}`     | Delete a book (`204`)                         |

Request body for `POST` and `PUT`:

```json
{
  "title": "Refactoring",
  "author": "Martin Fowler",
  "status": "FINISHED",
  "rating": 5,
  "notes": "Worth rereading."
}
```

Errors share one shape:

```json
{ "message": "Validation failed", "errors": { "title": "Title is required" } }
```

Quick check with `curl`:

```bash
curl -X POST localhost:8080/api/books \
  -H 'Content-Type: application/json' \
  -d '{"title":"Clean Architecture","author":"Robert C. Martin","status":"TO_READ"}'
```

## Project layout

```
backend/    Spring Boot API (book/ domain, api/ error handling, tests)
frontend/   Next.js app (components/BookShelf, BookForm, lib/api)
docs/       Screenshot
```

## Licence

MIT
