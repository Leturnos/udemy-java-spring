# API Principal (`api/`)

Aplicação RESTful principal construída ao longo do curso com **Spring Boot 3.5.6** e **Java 21**, reunindo CRUD completo, paginação HAL, HATEOAS, content negotiation, upload/download de arquivos, importação de planilhas CSV/XLSX, etc.

---

## Funcionalidades e Endpoints

> **Autenticação:** todas as rotas em `/api/**` exigem o header `Authorization: Bearer <accessToken>` obtido em `POST /auth/signin`.

### Authentication (`/auth`)
- `POST /auth/signin` — Autentica credenciais (`username`, `password`) e retorna `accessToken` e `refreshToken` JWT
- `PUT /auth/refresh/{username}` — Renova os tokens enviando o `refreshToken` no header `Authorization: Bearer <refreshToken>`
- `POST /auth/createUser` — Cria um novo usuário com senha encriptada em PBKDF2 *(endpoint apenas para estudo)*

### People (`/api/person/v1`)
- `GET /api/person/v1` — Lista paginada (`page`, `size`, `direction`) com links HATEOAS/HAL
- `GET /api/person/v1/findPeopleByName/{firstName}` — Busca paginada por nome
- `GET /api/person/v1/{id}` — Busca por ID
- `POST /api/person/v1` — Criação de registro
- `POST /api/person/v1/massCreation` — Criação em massa via upload de planilha CSV ou XLSX
- `GET /api/person/v1/exportPage` — Exportação paginada em XLSX, CSV ou PDF (via header `Accept`)
- `GET /api/person/v1/export/{id}` — Exportação individual em PDF com QR Code e sub-relatório de livros
- `PUT /api/person/v1/{id}` — Atualização completa
- `PATCH /api/person/v1/{id}` — Desabilitação lógica (`enabled = false`)
- `DELETE /api/person/v1/{id}` — Remoção

### Books (`/api/book/v1`)
- `GET /api/book/v1` — Lista paginada (`page`, `size`, `direction`) com links HATEOAS/HAL
- `GET /api/book/v1/{id}` — Busca por ID
- `POST /api/book/v1` — Criação de registro
- `PUT /api/book/v1/{id}` — Atualização completa
- `DELETE /api/book/v1/{id}` — Remoção

### Files (`/api/files/v1`)
- `POST /api/files/v1` — Upload de arquivo único (`multipart/form-data`, campo `file`)
- `POST /api/files/v1/multiple` — Upload de múltiplos arquivos (campo `files`)
- `GET /api/files/v1/{fileName}` — Download de arquivo armazenado em `UPLOAD_DIR`

### Email (`/api/email/v1`)
- `POST /api/email/v1` — Envio de e-mail simples (`to`, `subject`, `body`)
- `POST /api/email/v1/withAttachment` — Envio de e-mail com anexo (`multipart/form-data`: `emailRequest` JSON + `attachment`)

### Diagnóstico
- `GET /api/test/v1` — Endpoint simples de demonstração de níveis de log (`TestLogController`)

---

## Content Negotiation e CORS

- **Formatos suportados** (via header `Accept` / `Content-Type`):
  - `application/json` (padrão)
  - `application/xml`
  - `application/x-yaml` (customizado por `YamlJackson2HttpMessageConverter`)
- **CORS**: configurado via `cors.originPatterns` no `application.yml`.

---

## Configuração e Variáveis de Ambiente

Todas as configurações possuem valores default para desenvolvimento local em `src/main/resources/application.yml` e podem ser sobrescritas via variáveis de ambiente:

| Variável | Default | Descrição |
| :--- | :--- | :--- |
| `SERVER_PORT` | `8080` | Porta HTTP da aplicação |
| `DB_HOST` | `localhost` | Host do MySQL |
| `DB_PORT` | `3308` | Porta mapeada pelo `docker-compose.yml` da raiz |
| `DB_NAME` | `spring_boot` | Nome do schema |
| `DB_USERNAME` | `root` | Usuário do banco |
| `DB_PASSWORD` | `root` | Senha do banco |
| `UPLOAD_DIR` | `../upload-dir` | Diretório de armazenamento de uploads |
| `EMAIL_USERNAME` | *(vazio)* | Usuário/e-mail SMTP |
| `EMAIL_PASSWORD` | *(vazio)* | Senha ou App Password SMTP |
| `JWT_SECRET_KEY` | `secret` | Chave secreta usada para assinar tokens JWT |

### Datasets e Migrations
- Migrations Flyway em `src/main/resources/db/migration/`.
- Planilhas de exemplo (`people-import.csv` e `people-import.xlsx`) em `src/main/resources/dataset/`.

---

## Execução, Migrations e Testes

```bash
# Subir apenas o MySQL (a partir da raiz do repositório)
docker compose up -d mysql

# Rodar a API localmente (a partir de api/)
mvn spring-boot:run

# Ou gerar o .jar e subir MySQL + API via Docker Compose (a partir da raiz)
mvn -pl api clean package -DskipTests
docker compose up -d --build

# Rodar apenas migrations via Flyway plugin (opcional)
mvn flyway:migrate

# Rodar testes unitários (sem Docker)
mvn test -Dtest="ObjectMapperTests,BookServiceTest,PersonServiceTest,PdfExporterTest"

# Rodar todos os testes (unitários + integração com Testcontainers)
mvn test
```

### Postman & Swagger
- **Swagger UI**: `http://localhost:8080/swagger-ui/index.html`
- **Importação dinâmica no Postman**: cole `http://localhost:8080/v3/api-docs` no campo **Import** com a aplicação em execução, ou utilize os arquivos versionados em `../collections/`.
