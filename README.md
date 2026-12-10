# Animal Pictures

A small Spring Boot microservice that fetches random cat, dog and bear pictures from public APIs,
stores them in an embedded H2 database, and serves the latest stored picture per animal.

## API

| Method | Endpoint | What it does |
|---|---|---|
| `POST` | `/api/pictures/{animal}?count=N` | Fetches N random pictures (1–10, default 1) and stores them. Returns metadata as JSON. |
| `GET` | `/api/pictures/{animal}/latest` | Returns the last stored picture as an image. `404` if none stored yet. |
| `GET` | `/api/images/{id}` | Returns one stored picture by its id. Used by the UI to show every fetched picture. |

`{animal}` is `cat`, `dog` or `bear`. A simple UI is served at <http://localhost:8080>.

Examples:
```bash
curl -X POST "http://localhost:8080/api/pictures/dog?count=3"
curl -o bear.jpg http://localhost:8080/api/pictures/bear/latest
```

## Run with Docker (nothing else needed)

```bash
docker compose up --build
```
Open <http://localhost:8080>. Pictures are kept in a Docker volume between restarts.

## Run without Docker

Requires Java 17+. Maven is not needed: the included Maven wrapper (`./mvnw`) downloads it.
```bash
./mvnw spring-boot:run
# or
./mvnw package && java -jar target/animal-pictures-1.0.0.jar
```
The database file is created in `./data`.

## Browse the database (local run only)

When running without Docker, H2's built-in browser is at <http://localhost:8080/h2-console>.
JDBC URL `jdbc:h2:file:./data/animals`, user `sa`, no password.

```sql
SELECT ID, ANIMAL, CONTENT_TYPE, LENGTH(IMAGE_DATA) AS BYTES, CREATED_AT
FROM ANIMAL_PICTURE ORDER BY ID DESC;
```

**In Docker the console is deliberately not reachable.** H2 refuses console connections that
come from outside its own machine, and requests into a container count as outside. I kept that
default: the container image is the artifact meant for deployment, and a database console should
never be exposed there. In production the console would be disabled entirely.

To check that data survives in Docker: fetch some pictures, run `docker compose down` and
`docker compose up` again, then click **Show latest**. The database lives in a Docker volume.

## Tests

```bash
./mvnw test
```
The tests go through the real REST layer and an in-memory H2 database. Only the external
animal APIs are mocked, so the tests run offline and do not break when a third-party API is down.

## Design notes

- **Cat API:** `placekitten.com` is down (HTTP 521), so cats come from `cataas.com`
  (listed in public-apis). Dogs use `place.dog`, bears use `placebear.com`.
- **Random pictures:** place.dog and placebear return the same image for the same size,
  so a random size is requested each time.
- **Images stored as bytes, not URLs:** the sources are random, so a URL would not show the
  same picture again.
- **Embedded H2:** ships with the app, so no database setup is needed in either mode.
- **Thumbnail view (beyond the brief):** when you fetch N pictures, the UI shows all N, not just the
  latest. The POST returns the ids; the page loads each image from `/api/images/{id}`.
- **Input check in two layers:** the page checks the 1–10 range before sending, and the API checks it
  again, since anyone can call the API directly.
- **Error handling:** unknown animal or invalid count → `400`; upstream API failure → `502`
  with a clear message.

## With more time I would

- Add retries with backoff and a circuit breaker around the external APIs.
- Move to PostgreSQL (via docker compose) and store images in object storage (e.g. S3)
  instead of the database for larger volumes.
- Add a Helm chart for Kubernetes: a Deployment, a Service and a PersistentVolumeClaim
  for the data, plus readiness/liveness probes via Spring Boot Actuator.
- Run the tests and build the Docker image on every push with GitHub Actions.
- Add OpenAPI/Swagger documentation and an endpoint to list stored pictures.

## How this was built

Built with Claude (Claude Code) as a pair-programmer: I defined the design and requirements,
reviewed the generated code, and tested the result.
