# RESTful API with Spring Boot & Java — Udemy Course

Repositório dos estudos do curso **Spring Boot 2026 REST API's do 0 à AWS e GCP c/ Java e Docker** (Udemy), organizado como um **monorepo enxuto**: aplicação principal consolidada em `api/`, módulos didáticos históricos preservados em `studies-archive/` e histórico completo das seções versionado via **Git tags**.

---

## Organização do Repositório

```text
.
├── .github/                     # Workflows de CI/CD (GitHub Actions)
├── api/                         # Aplicação principal evoluída (Spring Boot 3.5.6 + Java 21)
├── collections/                 # Coleção e environment do Postman centralizados
├── studies-archive/             # Módulos didáticos únicos e patches dos desafios
│   ├── fundamentals-greeting-math/  # Seções 04–05: GreetingController e MathController
│   ├── api-versioning-v1-v2/        # Seção 10: Versionamento v1/v2 com PersonMapper
│   ├── custom-json-serializer/      # Seção 12: ObjectMapperConfig e GenderSerializer
│   ├── hello-docker/                # Seção 16: Exercício introdutório de Docker
│   └── challenges-patches/          # 14 arquivos .patch (base ↔ challenge ↔ solution)
├── upload-dir/                  # Diretório padrão para upload/download de arquivos
├── docker-compose.yml           # Orquestração MySQL, API e Portainer via Docker Compose
├── .env.example                 # Template de variáveis de ambiente
└── pom.xml                      # POM agregador Maven (reactor com 5 módulos)
```

---

## Pré-requisitos

- **Java 21+**
- **Maven 3.x** (ou Maven integrado da IDE)
- **Docker & Docker Compose** (necessário para o MySQL local e testes de integração com Testcontainers)

---

## Como Executar

1. **(Opcional)** Crie um `.env` na raiz caso queira customizar porta, banco ou diretório de uploads:
   ```bash
   cp .env.example .env
   ```

2. **Escolha como subir a aplicação**:

   - **Opção A — Tudo via Docker Compose (MySQL + API + Portainer)**:
     ```bash
     # Gerar o .jar da API em api/target/
     mvn -pl api clean package -DskipTests

     # Construir a imagem e subir MySQL, API e Portainer (o Flyway aplica as migrations no startup)
     docker compose up -d --build
     ```

   - **Opção B — Desenvolvimento local (apenas MySQL no Docker + API via Maven/IDE)**:
     ```bash
     # Subir somente o MySQL a partir da raiz do repositório
     docker compose up -d mysql

     # Executar a API localmente
     cd api
     mvn spring-boot:run
     ```

3. **Acesse a documentação, endpoints e painel**:
   - **Swagger UI**: `http://localhost:8080/swagger-ui/index.html`
   - **OpenAPI Spec**: `http://localhost:8080/v3/api-docs`
   - **Portainer**: `http://localhost:9000` *(gerenciamento de containers ao subir via Docker Compose)*
   - **Postman**: importe os arquivos em `collections/` (`SpringBoot_Course.postman_collection.json` e `Dev_Environment.postman_environment.json`) ou importe diretamente via URL do `/v3/api-docs`.

---

## Comandos Úteis (Build e Testes)

```bash
# Compilar todos os módulos do monorepo a partir da raiz
mvn test-compile

# Executar testes unitários da API principal (não exige Docker)
mvn -pl api test -Dtest="ObjectMapperTests,BookServiceTest,PersonServiceTest,PdfExporterTest"

# Executar todos os testes da API (inclui Testcontainers — exige Docker ativo)
mvn -pl api test

# Executar um módulo preservado em studies-archive
mvn -pl studies-archive/fundamentals-greeting-math spring-boot:run
```

Mais detalhes específicos da API (endpoints, content negotiation, variáveis de ambiente e migrations) estão em [api/README.md](api/README.md). Detalhes dos módulos arquivados e patches estão em [studies-archive/README.md](studies-archive/README.md).

---

## Stack Principal

- **Backend**: Java 21, Spring Boot 3.5.6 (`spring-boot-starter-web`, `data-jpa`, `hateoas`, `security`, `mail`)
- **Segurança**: Spring Security (stateless), Auth0 `java-jwt` (access & refresh tokens), PBKDF2
- **Banco e Migrations**: MySQL 9.7.4, Flyway (`V1` a `V18`)
- **Mapeamento e Serialização**: Dozer Mapper, Jackson (JSON, XML e YAML)
- **Arquivos, Planilhas e Relatórios**: Multipart Upload/Download, Apache Commons CSV, Apache POI (`.xlsx`), JasperReports (`.pdf`), ZXing (QR Code)
- **Documentação**: SpringDoc OpenAPI (`swagger-ui`)
- **Qualidade e Testes**: JUnit 5, Mockito, Testcontainers (`mysql`), REST Assured
- **Containers e CI/CD**: Docker, Docker Compose, Portainer, GitHub Actions

---

## Histórico das Seções (Git Tags)

Para manter o repositório limpo sem perder nenhum estágio intermediário do curso, cada seção foi marcada com uma **Git tag** imutável:

| Tag | Conteúdo / Seção |
| :--- | :--- |
| `study/sec-04` | First steps with Spring Boot |
| `study/sec-05` | Path params and exceptions |
| `study/sec-06` | HTTP verbs |
| `study/sec-07` | Spring Data JPA and MySQL |
| `study/sec-08` | Logs |
| `study/sec-09` | DTO and unit tests |
| `study/sec-10` | API versioning |
| `study/sec-11` | Flyway migrations |
| `study/sec-12` | Custom JSON serialization |
| `study/sec-13` | Content negotiation |
| `study/sec-14` | HATEOAS, JUnit and Mockito |
| `study/sec-15` | Swagger/OpenAPI and Books challenges |
| `study/sec-16` | Docker containerization |
| `study/sec-17` | Integration tests with Testcontainers |
| `study/sec-18` | CORS |
| `study/sec-19` | PATCH verb and XML/YAML tests |
| `study/sec-20` | Query params, pagination and HAL |
| `study/sec-21` | File upload and download |
| `study/sec-22` | Excel and CSV processing |
| `study/sec-23` | JasperReports PDF export and QR Code |
| `study/sec-24` | Email sending with Spring Mail and attachments |
| `study/sec-25` | Spring Security and JWT authentication |
| `study/sec-26` | Authenticated integration tests with JWT |
| `study/sec-28` | Dockerizing the API with Docker Compose, Portainer and GitHub Actions |
| `archive/pre-refactor-2026-11` | Snapshot completo anterior à consolidação do monorepo |

Para consultar uma seção antiga sem alterar a branch atual:
```bash
# Criar uma branch temporária de inspeção a partir da tag
git switch -c inspect-sec-15 study/sec-15

# Ou apenas navegar em detached HEAD
git checkout study/sec-15
```
