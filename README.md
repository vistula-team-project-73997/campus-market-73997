# Campus Market · Cross-application REST integration

**Individual submission · Student 73997**  
I developed both applications for this demonstration. There is no separate partner student ID. The two services use separate repositories, databases and HTTP servers. Both adapt the Spring Boot controller and repository from my [previous Java CRUD assignment](https://github.com/vistula-team-project-73997/First-Java-CRUD-REST).

| Application | GitHub | Public deployment |
|---|---|---|
| Campus Market | [Source](https://github.com/vistula-team-project-73997/campus-market-73997) | [Open app](https://campus-market-73997.onrender.com) |
| Studio Supply | [Source](https://github.com/vistula-team-project-73997/studio-supply-73997) | [Open app](https://studio-supply-73997.onrender.com) |

Campus Market manages art supplies for students. Its web interface lets you search both catalogues and add, edit or remove local records. The external section displays read-only products from Studio Supply. Each Java backend fetches the other server’s public JSON. The local endpoint never forwards requests or queries the other database.

## Architecture

```mermaid
flowchart LR
    U[Market UI] --> A[Campus Market backend]
    A <--> DA[(Market H2)]
    A -->|GET /api/products| B[Studio Supply backend]
    B -->|GET /api/products| A
    B <--> DB[(Supply H2)]
    V[Supply UI] --> B
```

## Local setup

Install JDK 21, set JAVA_HOME and clone both repositories. In separate terminals, run `./mvnw spring-boot:run` in each folder (Windows PowerShell `.\mvnw.cmd spring-boot:run`). Campus Market uses [8080](http://127.0.0.1:8080) and Studio Supply uses [8081](http://127.0.0.1:8081). Each application creates its own H2 file under data/ and seeds sample products once. Stop the other app and select Refresh all to test the outage message and independent local CRUD. Restart it and click Retry. The partner URL can be overridden with PARTNER_BASE_URL.

Run `./mvnw test` in either repository to check validation, database isolation, CRUD and supplier failure handling using two local HTTP servers.

## REST API

| Method | Path | Successful result |
| --- | --- | --- |
| GET | /api/products | 200, local JSON array |
| GET | /api/products?name=studio | 200, case-insensitive name search |
| GET | /api/products/{id} | 200, one record |
| POST | /api/products | 201, record and Location header |
| PUT | /api/products/{id} | 200, replacement record |
| DELETE | /api/products/{id} | 204, empty body |
| GET | /api/partners/peer/products | 200, supplier array |
| GET | /api/info | 200, student ID, supplier URLs and write protection status |

Example requests in Bash against a fresh local database. Use the actual returned ID for subsequent writes.

```bash
base=http://127.0.0.1:8080
curl "$base/api/products?name=studio"
curl "$base/api/partners/peer/products"
curl -i "$base/api/products" -H 'Content-Type: application/json' -d '{"name":"Ink","price":12.50,"currency":"PLN","stock":6}'
curl "$base/api/products/5"
curl -X PUT "$base/api/products/5" -H 'Content-Type: application/json' -d '{"name":"Ink","price":12.50,"currency":"PLN","stock":5}'
curl -i -X DELETE "$base/api/products/5"
```

Example filtered response

```json
[{"id":1,"name":"Studio sketchbook","category":"Paper","description":"A4, 80 sheets of heavyweight paper","price":39.90,"currency":"PLN","stock":16,"updatedAt":"2026-12-27T18:00:00Z"}]
```

Example POST response

```json
{"id":5,"name":"Ink","description":null,"category":null,"price":12.50,"currency":"PLN","stock":6,"updatedAt":"2026-12-27T18:05:00Z"}
```

The server sets id and updatedAt. Name is required (100 characters maximum). Description and category are optional (1000 and 50 characters). Supply a nonnegative price with up to two decimals, a three-letter uppercase currency and nonnegative integer stock. Invalid requests return 400, unauthenticated protected writes 401 and missing records 404. An unavailable supplier returns 503 with `{"error":"Supplier unavailable"}`.

## Hosting

The Dockerfile builds the Java 21 service and activates the prod profile. Deploy each repository as its own free Render web service. Set MARKET_WRITE_KEY to a unique random secret of at least 20 characters. The UI prompts for the editor key when saving or deleting. Public reads need no key. For API writes add `Authorization: Bearer <key>`. Local development uses EDITOR_KEY only if set.

The default hosted H2 files are ephemeral. When a free instance is replaced the sample inventory returns and edits may be lost. To retain edits across replacements, configure separate PostgreSQL databases using DB_URL (JDBC), DB_USER and DB_PASSWORD per service. The UI loads local data independently and allows 55 seconds for the other service to wake up. Retry if necessary.

## Screenshots

Local verification with the two Java services running independently.

![Local and external products](docs/connected.png)

![Supplier outage](docs/offline.png)

