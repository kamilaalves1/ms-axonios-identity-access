# Axonios Identity & Access

Microserviço **Identity & Access** (bounded context) da plataforma Axonios — Java 21 + Spring Boot 3.2.

## Rotas implementadas

| Método | Rota | Descrição |
|--------|------|-----------|
| POST | `/auth/signup` | Registrar novo usuário |
| POST | `/auth/login` | Login (email/senha) |
| POST | `/auth/logout` | Encerrar sessão |
| POST | `/auth/refresh` | Renovar access token |
| POST | `/auth/forgot-password` | Solicitar recuperação de senha |
| POST | `/auth/reset-password` | Redefinir senha com token |
| GET | `/auth/oauth/{provider}` | Iniciar OAuth (google, microsoft) |
| GET | `/auth/oauth/{provider}/callback` | Callback OAuth |
| GET | `/profile/me` | Obter perfil |
| PUT | `/profile/me` | Atualizar perfil |
| POST | `/profile/me/avatar` | Upload de avatar |
| POST | `/profile/me/change-password` | Alterar senha |
| GET | `/users` | Listar usuários (paginado) |
| POST | `/users` | Convidar usuário |
| GET | `/users/{userId}` | Detalhes do usuário |
| DELETE | `/users/{userId}` | Remover usuário |
| PUT | `/users/{userId}/role` | Alterar role |

Todas as rotas estão prefixadas com o context path: **`/api/v1`**.

## Requisitos

- **Java 21**
- **Maven 3.9+** (ou use o wrapper: `./mvnw`)

## Configuração

- **JWT:** `app.jwt.secret` (mín. 256 bits), `app.jwt.access-token-validity`, `app.jwt.refresh-token-validity`
- **Multi-tenancy:** header **`X-Tenant-Id`** (UUID) obrigatório nas rotas protegidas e recomendado em login/signup.
- **Banco:** H2 em memória por padrão; para produção use `application-prod.yml` com PostgreSQL.

## Executar

```bash
mvn spring-boot:run
```

API: `http://localhost:8080/api/v1`  
Swagger UI: `http://localhost:8080/api/v1/swagger-ui.html`  
Actuator health: `http://localhost:8080/api/v1/actuator/health`

## Testes

```bash
mvn test
mvn verify
```

Inclui testes unitários (JUnit + Mockito) e de integração (Spring Boot Test).

## Docker

```bash
docker build -t ms-axonios-identity-access .
docker run -p 8080:8080 -e JWT_SECRET=your-256-bit-secret ms-axonios-identity-access
```

## CI/CD

Pipeline em `.github/workflows/ci-cd.yml`: build, testes e construção da imagem Docker em push para `main`/`develop`. O job de deploy é um placeholder para você configurar (K8s, ECS, Cloud Run, etc.).

## Stack

- Spring Boot 3.2, Spring Security, Spring Data JPA  
- JWT (jjwt), BCrypt  
- Swagger/OpenAPI (springdoc-openapi)  
- H2 / PostgreSQL  
- SLF4J + Logback (logs estruturados)  
- Spring Boot Actuator (health, info, metrics)
