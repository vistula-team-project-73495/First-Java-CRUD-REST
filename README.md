# First Java CRUD REST

A beginner-friendly Spring Boot REST API for managing customers. The project demonstrates a conventional controller-service-repository structure, validation, global error handling, H2 persistence, and automated HTTP tests.

**Student ID:** 73495

## Technologies

- Java 17
- Spring Boot 3
- Spring Web and Spring Data JPA
- Bean Validation
- H2 Database
- Maven
- Springdoc OpenAPI / Swagger UI
- JUnit 5 and MockMvc

## Requirements

- JDK 17 or newer
- Maven 3.6.3 or newer (or use the Maven wrapper if one is added)
- VS Code with the Extension Pack for Java (recommended)

## Run in VS Code

1. Open the project folder `First-Java-CRUD-REST` in VS Code.
2. Ensure VS Code uses a JDK 17+ installation (`Java: Configure Java Runtime`).
3. Open the integrated terminal in the folder containing `pom.xml`.
4. Run `mvn spring-boot:run`.
5. Wait for the startup message, then use the API at `http://localhost:8080`.

To run the automated tests, use `mvn test`. To build the application, use `mvn package`.

## Database configuration

The application uses a file-based H2 database at `./data/customers`. Data survives application restarts. Hibernate creates or updates the schema automatically, and five sample customers are inserted when the database is empty. The REST API and H2 Console access this same database.

- JDBC URL: `jdbc:h2:file:./data/customers;DB_CLOSE_ON_EXIT=FALSE`
- Username: `sa`
- Password: (blank)
- H2 Console: `http://localhost:8080/h2-console`

In the H2 Console, enter the JDBC URL and credentials above, then click **Connect**. The test profile uses an isolated in-memory database.

## API endpoints

All customer request and response bodies use JSON.

| Method | Path | Description | Success |
|---|---|---|---|
| `GET` | `/api/customers` | Return all customers | `200 OK` |
| `GET` | `/api/customers/{id}` | Return one customer | `200 OK` |
| `GET` | `/api/customers?name=John` | Case-insensitive partial match on first or last name | `200 OK` |
| `POST` | `/api/customers` | Create a customer | `201 Created` |
| `PUT` | `/api/customers/{id}` | Replace the customer's editable fields | `200 OK` |
| `DELETE` | `/api/customers/{id}` | Delete a customer | `204 No Content` |
| `GET` | `/api/customers/statistics` | Return a dynamic database count and partner ID placeholder | `200 OK` |
| `GET` | `/api/info` | Return application and student information | `200 OK` |

A missing customer returns `404 Not Found`. Invalid fields or a duplicate email return `400 Bad Request` with a JSON error object.

### Example customer

```json
{
  "firstName": "John",
  "lastName": "Smith",
  "email": "john.smith@example.com"
}
```

`POST /api/customers` returns `201 Created` and a JSON customer including the generated ID:

```json
{
  "id": 1,
  "firstName": "John",
  "lastName": "Smith",
  "email": "john.smith@example.com"
}
```

`GET /api/info` returns:

```json
{
  "studentId": "73495",
  "applicationName": "First Java CRUD REST",
  "version": "1.0.0"
}
```

`GET /api/customers/statistics` returns the actual database count. The partner ID remains an explicit placeholder until the partner contribution is merged:

```json
{
  "totalCustomers": 5,
  "contributorStudentId": "73588"
}
```

Example error (`GET /api/customers/999`):

```json
{
  "timestamp": "2026-01-01T12:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Customer with ID 999 was not found",
  "path": "/api/customers/999"
}
```

The timestamp above is illustrative; the API generates the current time.

## Swagger and Postman

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- In Postman, create requests using `http://localhost:8080` plus one of the paths above. For POST/PUT, choose **Body → raw → JSON** and set `Content-Type: application/json`.

## Partner contribution: statistics endpoint

The statistics route is already separated into `CustomerStatisticsController`; it calls the shared service, so `totalCustomers` comes dynamically from the database. `PARTNER_STUDENT_ID` is only a placeholder, not a real student ID. The partner should replace the configured value in `src/main/resources/application.properties` after agreeing on their actual ID.

Suggested Pull Request workflow:

1. The partner clones the repository and creates a focused branch, for example `feature/customer-statistics`.
2. They implement or refine the statistics endpoint, add/adjust tests, and update this documentation if needed.
3. They run `mvn test`, commit their changes, and push the branch.
4. They open a Pull Request into the agreed base branch and request a review.
5. After review and required checks pass, an authorized collaborator merges the PR.
6. Record the real merged PR links below; do not fill them until the PRs actually exist.

**Merged partner Pull Request link 1:** `https://github.com/vistula-team-project-73495/First-Java-CRUD-REST/pull/1?utm_source=chatgpt.com`

**Merged partner Pull Request link 2:** `https://github.com/DaniyarTolubaev/First-Java-CRUD-REST/pull/1?utm_source=chatgpt.com`

## Project layout

```text
First-Java-CRUD-REST/
├── doc/
│   └── README.md
├── src/
│   ├── main/
│   │   ├── java/com/example/firstjavacrudrest/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/application.properties
│   └── test/
│       ├── java/com/example/firstjavacrudrest/controller/
│       └── resources/application-test.properties
├── .gitignore
├── pom.xml
└── README.md
```
