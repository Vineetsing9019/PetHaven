# PetHaven: Animal Shelter Pet Adoption API

A REST API for an animal shelter. People register, browse the animals and send an adoption request; the shelter's admin approves or rejects it, and each animal's status follows along (Available → Pending → Adopted).

Built with **Java 17, Spring Boot, Spring Security, Spring Data JPA, Spring Data REST and MySQL**.

[![CI](https://github.com/Vineetsing9019/PetHaven/actions/workflows/ci.yml/badge.svg)](https://github.com/Vineetsing9019/PetHaven/actions/workflows/ci.yml)
![Java 17](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-6db33f?logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-BCrypt%20%2B%20roles-6db33f?logo=springsecurity&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479a1?logo=mysql&logoColor=white)
![Tests](https://img.shields.io/badge/tests-JUnit%205%20%2B%20Mockito-25a162)
![Swagger](https://img.shields.io/badge/docs-Swagger%20UI-85ea2d?logo=swagger&logoColor=black)
![Docker](https://img.shields.io/badge/Docker%20Compose-MySQL%20%2B%20API-2496ed?logo=docker&logoColor=white)

<p align="center"><img src="docs/swagger-ui.png" alt="Swagger UI of the PetHaven API: animals, adoption and user endpoints, with the Authorize button for HTTP Basic login" width="820"></p>

<sub>Swagger UI of the API running locally (`http://localhost:8080` opens it).</sub>

## Architecture

```mermaid
flowchart LR
    C["Client<br/>Swagger UI · Postman · curl"] -->|HTTP + Basic auth| S["Spring Security<br/>BCrypt · USER / ADMIN rules"]
    S --> AC["AdoptionController<br/>UserController"]
    S --> DR["Spring Data REST<br/>/animals · /categories"]
    AC --> SV["AdoptionService · UserService<br/>(business rules, 400 / 404 / 409)"]
    SV --> R["JPA repositories"]
    DR --> R
    S -.->|loads users by email| U["MyUserDetailsService"]
    U --> R
    R --> DB[("MySQL<br/>(H2 in the demo profile)")]
```

### How an adoption works

```mermaid
sequenceDiagram
    actor U as User
    participant API as PetHaven API
    participant DB as MySQL
    actor A as Admin
    U->>API: POST /adoptions/request/{animalId}
    API->>DB: animal AVAILABLE? save request PENDING, animal PENDING
    API-->>U: request saved (or 400 if not available, 404 if unknown)
    A->>API: PUT /adoptions/{id}/approve
    API->>DB: request APPROVED, animal ADOPTED
    API-->>A: updated request
    Note over A,API: or PUT /adoptions/{id}/reject: request REJECTED, animal AVAILABLE again
```

```mermaid
stateDiagram-v2
    direction LR
    [*] --> AVAILABLE
    AVAILABLE --> PENDING: user sends a request
    PENDING --> ADOPTED: admin approves
    PENDING --> AVAILABLE: admin rejects
    ADOPTED --> [*]
```

## Live demo

**Try the API in your browser: https://pethaven-demo-api.onrender.com** (opens Swagger UI)

Click **Authorize**, log in, then open any endpoint and press **Try it out**.

| Login | Email | Password |
|---|---|---|
| User | demo@pethaven.com | demo@123 |
| Admin | admin@pethaven.com | admin@123 |

Runs on Render's free plan, so the first request after a quiet spell can take up to a minute. The online demo uses the `demo` Spring profile: an in-memory H2 database filled with sample animals on every start (`DemoData.java`), so it needs no MySQL server and resets itself.

## Features

- **Register and log in** with email and password. Passwords are stored hashed with BCrypt, and an email that is already registered is refused (409).
- **Two roles:** a USER can browse animals and send adoption requests; an ADMIN manages animals and categories and decides on requests.
- **Adoption workflow with rules:**
  - A request can only be sent for an animal that is `AVAILABLE`; the animal becomes `PENDING`.
  - Approving a request marks the animal `ADOPTED`; rejecting it makes the animal `AVAILABLE` again.
  - A request that was already decided can't be approved or rejected twice.
- **Clear errors:** 404 when an animal, user or request doesn't exist, 400 when a rule is broken, 409 for a duplicate email, 401 without a login and 403 for the wrong role.
- **Animals and categories** come with full CRUD from Spring Data REST (paging and sorting included). The user and request tables are kept private.

## API

Every call except register uses HTTP Basic auth (email + password).

| Method | Endpoint | Who | What it does |
|---|---|---|---|
| POST | `/users/register` | Anyone | Create an account (`name`, `email`, `password`, `phone`) |
| GET | `/users/login` | Logged in | Check the login and return my profile |
| GET | `/animals`, `/animals/{id}` | User, Admin | List or view animals |
| POST, PUT, PATCH, DELETE | `/animals/**` | Admin | Add, edit or remove animals |
| GET | `/categories`, `/categories/{id}` | User, Admin | List or view categories |
| POST, PUT, PATCH, DELETE | `/categories/**` | Admin | Add, edit or remove categories |
| POST | `/adoptions/request/{animalId}` | User | Send an adoption request (`message`) |
| GET | `/adoptions/my` | User | My requests and their status |
| GET | `/adoptions/all` | Admin | All requests |
| PUT | `/adoptions/{id}/approve` | Admin | Approve a request |
| PUT | `/adoptions/{id}/reject` | Admin | Reject a request |

### Example

```bash
# Register
curl -X POST http://localhost:8080/users/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Asha","email":"asha@example.com","password":"secret123","phone":"9000000000"}'

# Browse animals
curl -u asha@example.com:secret123 http://localhost:8080/animals

# Ask to adopt animal 1
curl -u asha@example.com:secret123 -X POST http://localhost:8080/adoptions/request/1 \
  -H "Content-Type: application/json" -d '{"message":"I have a big garden and lots of time."}'
```

## Data model

```mermaid
erDiagram
    CATEGORY ||--o{ ANIMAL : contains
    ANIMAL ||--o{ ADOPTION_REQUEST : "is asked for in"
    USER ||--o{ ADOPTION_REQUEST : sends
```

- **Animal:** name, breed, age, gender, description, image URL, status
- **AdoptionRequest:** request date, message, status (`PENDING` / `APPROVED` / `REJECTED`)
- **User:** name, email (unique), BCrypt password, phone, role

## Project structure

```
src/main/java/com/itvedant/pethaven
├── controller/      AdoptionController, UserController
├── services/        AdoptionService (the adoption rules), UserService
├── repositories/    JPA repositories (animals and categories exposed by Spring Data REST)
├── models/          Animal, Category, AdoptionRequest, User, UserDto
├── SecurityConfiguration.java   role rules, BCrypt, HTTP Basic
├── MyUserDetailsService.java    loads users by email for Spring Security
├── OpenApiConfig.java           Swagger UI settings (HTTP Basic "Authorize")
└── DemoData.java                sample data for the demo profile
docs/postman/                    Postman collection (18 requests, 31 checks)
.github/workflows/ci.yml         build and tests on every push
docker-compose.yml               MySQL + API in containers
```

## Run it locally

Needs Java 17+ and MySQL running on port 3306.

```bash
git clone https://github.com/Vineetsing9019/PetHaven.git
cd PetHaven

# The MySQL password comes from an environment variable, never from the code
export DB_PASSWORD=your_mysql_password      # Windows PowerShell: $env:DB_PASSWORD="your_mysql_password"

./mvnw spring-boot:run                      # Windows: mvnw.cmd spring-boot:run
```

The `pethaven_db` database and its tables are created on first start. The API runs at `http://localhost:8080`, and opening that address shows Swagger UI.

Everyone who registers is a USER. To make an admin, change the role in MySQL:

```sql
UPDATE users SET role = 'ROLE_ADMIN' WHERE email = 'admin@example.com';
```

### Without MySQL (demo profile)

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

Uses an in-memory H2 database with the sample animals and the demo logins from the table above.

### With Docker Compose (MySQL + API)

```bash
cp .env.example .env        # then set your own DB_PASSWORD in .env (never committed)
docker compose up --build
```

MySQL 8.4 starts first (on port 3307 of your computer), the API waits for its health check and runs on port 8080.

## Try it with Postman

[`docs/postman/PetHaven.postman_collection.json`](docs/postman/PetHaven.postman_collection.json) has every endpoint with checks: 18 requests and 31 assertions, run in order (register → log in → browse → ask to adopt → admin approves), plus the 401, 403, 400, 404 and 409 cases. Import it into Postman, or run it from the terminal against the demo profile:

```bash
postman collection run docs/postman/PetHaven.postman_collection.json --env-var baseUrl=http://localhost:8080
```

It registers a new email on every run, so it can be run again on the same server.

## Tests

```bash
./mvnw test
```

9 tests. Unit tests with **JUnit 5 and Mockito** cover the adoption rules and registration (8 tests, repositories mocked), and one test starts the whole application on the in-memory database. No MySQL is needed, so the same command runs in **GitHub Actions** on every push (see the CI badge).

- A request for an available animal is saved as PENDING and holds the animal
- A request for an animal that is not available is refused (400), and an unknown animal gives 404
- Approving marks the animal ADOPTED; rejecting makes it AVAILABLE again
- A request that was already decided can't be approved again
- Registering hashes the password, gives the USER role and refuses a duplicate email (409)
- The application starts with all its beans (Spring context test)

## What I learned

- Securing endpoints by role with Spring Security, and storing passwords safely with BCrypt
- Modelling one-to-many relationships with JPA and avoiding JSON loops with `@JsonIgnore`
- Keeping business rules in the service layer and returning proper HTTP status codes
- Unit testing the service layer with JUnit 5 and Mockito
- Exposing simple CRUD with Spring Data REST while keeping sensitive tables private

## Next steps

- JWT login and a React front end
- Integration tests against a real MySQL (Testcontainers)
