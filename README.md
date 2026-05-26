# country-routing

Spring Boot service that computes a land route between two countries from the
[mledoze/countries](https://github.com/mledoze/countries) dataset.

## Endpoint

```
GET /routing/{origin}/{destination}
```

Origin and destination are [ISO 3166-1 alpha-3](https://en.wikipedia.org/wiki/ISO_3166-1_alpha-3)
codes (the `cca3` field of the dataset). The response contains the sequence of
border crossings, including origin and destination:

```http
GET /routing/CZE/ITA HTTP/1.1
```

```json
{
  "route": ["CZE", "AUT", "ITA"]
}
```

If origin and destination are not connected by land — because one of them is an
island, or because of disconnected components — the endpoint returns `HTTP 400`
with an `application/problem+json` body:

```http
HTTP/1.1 400 Bad Request
Content-Type: application/problem+json

{
  "type": "about:blank",
  "title": "No land route available",
  "status": 400,
  "detail": "No land route between ISL and ESP"
}
```

Unknown country codes return the same status with a clarifying `detail`.

## Build and run

Requires **JDK 21+**. Maven is supplied via the wrapper — no local install needed.

```bash
# Run the tests
./mvnw test

# Build a runnable jar
./mvnw clean package

# Start the service (default port 8080)
./mvnw spring-boot:run
# …or
java -jar target/country-routing-0.0.1-SNAPSHOT.jar
```

Smoke test:

```bash
curl -s localhost:8080/routing/CZE/ITA   # {"route":["CZE","AUT","ITA"]}
curl -s -o /dev/null -w '%{http_code}\n' localhost:8080/routing/ISL/ESP   # 400
```

## Docker

```bash
docker build -t country-routing .
docker run --rm -p 8080:8080 country-routing
```

## Design notes

* **Data loading** — the dataset (~250 entries) is fetched once at start-up by
  `CountriesDataLoader` and the resulting `CountryGraph` is published as a
  Spring bean. Request handling never touches the network or parses JSON.
* **Algorithm** — `RouteService` runs breadth-first search over the immutable
  adjacency map. The graph is unweighted, so BFS returns the route with the
  fewest border crossings in `O(V + E)` time. With `V ≈ 250` and a few
  thousand edges, every request is effectively constant time.
* **Errors** — `NoRouteFoundException` covers both *unknown code* and
  *no connection by land*; `GlobalExceptionHandler` maps it to a
  `ProblemDetail` response with status `400`.
* **Configuration** — the dataset URL is overridable via the
  `countries.dataset-url` property (see `application.properties`).

## Project layout

```
src/main/java/ai/hanka/routing/
├── CountryRoutingApplication.java   # Spring Boot entry point
├── client/CountriesDataLoader.java  # fetches countries.json once
├── config/CountryGraphConfig.java   # builds CountryGraph bean
├── controller/RoutingController.java
├── domain/Country.java              # cca3 + borders record
├── domain/CountryGraph.java         # immutable adjacency map
├── exception/GlobalExceptionHandler.java
├── exception/NoRouteFoundException.java
└── service/RouteService.java        # BFS
```
