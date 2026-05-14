# Depth Chart Engine

A lightweight multi-sport depth chart backend service built for the FanDuel coding challenge. 
Handles player positioning, backup retrieval, and full depth chart output. 
Can be used directly as a Java library or through the included REST endpoints.

## Assumptions

- Position is not part of the Player model — it's contextual to the depth chart
- Depth is 0-indexed (0 = starter). Null depth appends to end
- Reinserting a player at the same position moves them — no duplicates
- Positions are sport-aware and returned in deterministic display order
- REST APIs are thin wrappers around the engine — no auth applied
- Input will not be a webpage hence no HTML parsing
- In Memory persistence is the focus to keep the challenge simple

## Architecture Overview

The core engine is `DepthChartService` — a plain Java interface that handles add, remove, getBackups, and getFullDepthChart. 
Metadata (sports, teams, positions) is managed through lightweight service/repository pairs backed by `ConcurrentHashMap`.

Key classes:

- **`DepthChartService`** / **`DefaultDepthChartService`** — core engine logic
- **`DepthChartPosition`** — manages the ordered player list for a single position
- **`DepthChartRepository`** / **`InMemoryDepthChartRepository`** — depth chart storage
- **`SportService`** / **`TeamService`** / **`PositionService`** — metadata management
- **`DepthChartController`** — depth chart REST wrapper
- **`SportController`** / **`TeamController`** / **`PositionController`** — metadata creation APIs
- **`ConfigDataLoaderCoordinator`** — optional startup data loading from JSON configs

```java
Player tomBrady = new Player(12, "Tom Brady");
depthChartService.addPlayerToDepthChart("TB", "QB", tomBrady, 0);

List<Player> backups = depthChartService.getBackups("TB", "QB", 12);
DepthChart chart = depthChartService.getFullDepthChart("TB");
System.out.println(DepthChartFormatter.format(chart));
```

## Startup Behavior

Startup data loading is controlled by a single flag:

```yaml
depthchart:
  data-loader:
    enabled: true   # load config files at startup
```

When **enabled** (default), the app loads JSON configs from `src/main/resources/config/`:

| File | Contents |
|------|----------|
| `sports.json` | Sport definitions (NFL, etc.) |
| `teams.json` | Team definitions linked to sports |
| `positions.json` | Position definitions with category and display order |
| `depth-charts.json` | Sample depth chart data |

When **disabled**, the app starts completely empty — no metadata, no depth charts. 
All data must be added through the runtime APIs or the corresponding services.

Missing or empty config files are handled gracefully and do not prevent startup.

### Config File Formats

```json
// sports.json
[{ "code": "NFL", "name": "National Football League" }]

// teams.json
[{ "sportCode": "NFL", "code": "TB", "name": "Buccaneers" }]

// positions.json
[{ "sportCode": "NFL", "code": "QB", "name": "Quarterback", "category": "OFFENSE", "displayOrder": 1 }]

// depth-charts.json
[{ "teamCode": "TB", "positionCode": "QB", "player": { "number": 12, "name": "Tom Brady" }, "depth": 0 }]
```

## Tradeoffs

**ArrayList over LinkedList** — Depth charts are tiny (3–5 players per position). ArrayList keeps insertion and indexing simple with predictable performance.

**Lightweight synchronization** — Mutations are position-scoped. `synchronized` keeps the implementation simple while allowing different positions to be modified concurrently.

**No enums for positions** — Positions are loaded dynamically via config or APIs. Different sports have different positions, and new ones can be added without code changes.

**In-memory storage** — The challenge focuses on depth chart algorithms, not persistence. The repository abstraction keeps storage concerns separate from engine logic.

**`Optional<Player>` for remove** — clearly represents absence without requiring null handling.

## Edge Cases

| Scenario | Behavior |
|----------|----------|
| Null depth | Append to end |
| Depth exceeds list size | Rejected (`InvalidDepthException`) |
| Negative depth | Rejected (`InvalidDepthException`) |
| Remove non-existent player | Returns empty |
| Backups for non-existent player | Returns empty list |
| Add player already at position | Moves to new depth (no duplicates) |
| Same player at multiple positions | Allowed |

## How to Run

### Gradle

```bash
./gradlew build      # compile + test
./gradlew bootRun    # start server at http://localhost:8080
```

### Start Empty (no pre-loaded data)

```bash
./gradlew bootRun --args='--depthchart.data-loader.enabled=false'
```

### Docker

```bash
./gradlew bootJar
docker build -t depth-chart-service .
docker run -p 8080:8080 depth-chart-service
```

## REST API

### Depth Chart Operations

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/teams/{teamCode}/depth-chart/positions/{positionCode}/players` | Add player |
| DELETE | `/api/v1/teams/{teamCode}/depth-chart/positions/{positionCode}/players/{playerNumber}` | Remove player |
| GET | `/api/v1/teams/{teamCode}/depth-chart/positions/{positionCode}/players/{playerNumber}/backups` | Get backups |
| GET | `/api/v1/teams/{teamCode}/depth-chart` | Full depth chart |

### Metadata Onboarding APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/sports` | Create a sport |
| POST | `/api/v1/sports/{sportCode}/teams` | Create a team for a sport |
| POST | `/api/v1/sports/{sportCode}/positions` | Create a position for a sport |

API docs at `http://localhost:8080/swagger-ui.html` when running (disabled in the `prod` profile).

### Quick Start: Adding a New Sport via API

```bash
# 1. Create sport
curl -X POST http://localhost:8080/api/v1/sports \
  -H "Content-Type: application/json" \
  -d '{"code": "NBA", "name": "National Basketball Association"}'

# 2. Create team
curl -X POST http://localhost:8080/api/v1/sports/NBA/teams \
  -H "Content-Type: application/json" \
  -d '{"code": "LAL", "name": "Lakers"}'

# 3. Create position
curl -X POST http://localhost:8080/api/v1/sports/NBA/positions \
  -H "Content-Type: application/json" \
  -d '{"code": "PG", "name": "Point Guard", "category": "GUARD", "displayOrder": 1}'

# 4. Add player to depth chart
curl -X POST http://localhost:8080/api/v1/teams/LAL/depth-chart/positions/PG/players \
  -H "Content-Type: application/json" \
  -d '{"player": {"number": 23, "name": "LeBron James"}, "depth": 0}'
```

## How to Test

Run all tests:

```bash
./gradlew test
```

Run the end-to-end integration tests::

```bash
./gradlew test --tests "com.fanduel.challenge.showcase.DepthChartLibraryShowcaseTest"
```

Run the showcase tests which accepts input in JSON to demonstrate integration as a library:

```bash
./gradlew test --tests "com.fanduel.challenge.showcase.JsonDepthChartShowcaseTest"
```


| Test Class | Covers |
|------------|--------|
| `DepthChartLibraryShowcaseTest` | Full PDF challenge flow, end-to-end |
| `JsonDepthChartShowcaseTest` | JSON-loaded end-to-end, all 4 use cases |