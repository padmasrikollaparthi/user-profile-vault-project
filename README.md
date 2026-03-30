# User Profile Microservice with Spring Boot & Vault

## Objective
Build a production-ready user profile microservice using Spring Boot that integrates with HashiCorp Vault for secure secret management.  
This project demonstrates **externalized secrets management**, connecting a Spring Boot app to Vault to securely fetch database credentials and a JWT signing key.

---

## Features

- Spring Boot microservice for managing user profiles.
- Integration with **HashiCorp Vault** for secret management.
- JWT generation for newly created users.
- Containerized setup using **Docker Compose**.
- Fail-fast behavior: app does not start if Vault is unavailable.
- Fully testable endpoints with `curl` commands.

---

## Architecture Overview


+-----------------+ +-----------------+ +-----------------+
| Spring Boot | <---> | Vault (dev mode)| <---> | Vault-init script|
| User Profile | | Secrets KV | | Populates secrets|
+-----------------+ +-----------------+ +-----------------+
|
v
REST API endpoints


**Services in Docker Compose:**

1. `vault` – HashiCorp Vault in dev mode on port 8200.  
2. `vault-init` – Initializes required secrets in Vault before the app starts.  
3. `app` – Spring Boot microservice that fetches secrets from Vault.

---

## Prerequisites

- Docker & Docker Compose installed
- JDK 17 (for local builds, optional if using Docker)
- Maven (for local builds, optional if using Docker)

---

## Project Structure


user-profile-vault-project/
│
├── docker-compose.yml # Defines vault, vault-init, and app
├── Dockerfile # Builds Spring Boot application image
├── scripts/
│ └── setup-vault.sh # Script to populate Vault secrets
├── src/ # Java source code
│ ├── main/
│ │ ├── java/user_profile_service/
│ │ │ ├── controller/
│ │ │ ├── entity/
│ │ │ └── repository/
│ │ └── resources/
│ │ └── application.yml
├── pom.xml # Maven dependencies
├── .env.example # Example environment variables
└── README.md


---

## Vault Secrets

**Path:** `secret/user-profile-service`  

| Key            | Example Value                  |
|----------------|--------------------------------|
| db.username     | sa                             |
| db.password     | password123                    |
| api.signing-key | abcdefghijklmnopqrstuvwxyz123456 |

---

## Setup & Run

1. Make Vault init script executable:

```bash
chmod +x scripts/setup-vault.sh
Start all services using Docker Compose:
docker-compose down -v
docker-compose up --build
Vault runs on http://localhost:8200
App runs on http://localhost:8080
API Endpoints
1. Create User + JWT
POST /api/profile
Content-Type: application/json

Request Body:

{
  "userId": "1",
  "username": "Padma Sri",
  "email": "padma@example.com"
}

Response:

Status: 201 Created
Header: Authorization: Bearer <jwt-token>
Body: Created user object

Test with curl:

curl -X POST http://localhost:8080/api/profile \
  -H "Content-Type: application/json" \
  -d '{"userId":"1","username":"Padma Sri","email":"padma@example.com"}'
2. Get User by ID
GET /api/profile/{userId}

Response:

Status: 200 OK with user JSON
Status: 404 Not Found if user does not exist

Test with curl:

curl -X GET http://localhost:8080/api/profile/1
3. Vault Status (Admin)
GET /api/admin/vault-status

Response Example:

{
  "vaultConnected": true,
  "secretPath": "secret/user-profile-service",
  "resolvedDbUsername": "sa"
}

Shortcut endpoint for testing:

GET /api/vault-status

Test with curl:

curl -X GET http://localhost:8080/api/vault-status
Fail-Fast Behavior
The application fails to start if Vault is unavailable.
Test by stopping Vault:
docker-compose stop vault
docker restart app
The app container exits with a non-zero status code if secrets cannot be fetched.
Environment Variables

Create a .env.example in the project root:

# Vault root token for dev mode and Spring Boot authentication
VAULT_TOKEN=my-root-token
The actual VAULT_TOKEN is used in docker-compose.yml and init scripts.
Do not hardcode secrets in the source code.
Dependencies
Spring Boot Web
Spring Boot Data JPA
H2 Database
Spring Cloud Vault Config
io.jsonwebtoken:jjwt-api
Verification Checklist
 Vault container running and secrets populated
 Spring Boot app starts successfully
 POST /api/profile returns JWT
 GET /api/profile/{id} returns user
 GET /api/vault-status returns Vault status & resolved DB username
 Fail-fast works if Vault is down
 .env.example present with placeholder environment variables
Notes
This project uses Vault in dev mode for simplicity. In production:
Use AppRole, Kubernetes Auth, or AWS IAM Auth for secure authentication
Apply fine-grained policies
Use dynamic secrets with TTL
JWT validation for endpoints is not required for this task.
Application properties are resolved from Vault at bootstrap phase.

Author
K Padma Sri