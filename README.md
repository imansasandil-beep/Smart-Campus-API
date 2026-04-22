# Smart Campus API

**"Smart Campus" Sensor & Room Management RESTful API**

A high-performance JAX-RS RESTful web service for managing campus **Rooms**, **Sensors**, and **Sensor Readings**. Built with **Jersey 3.1.5** (Jakarta RESTful Web Services) and an embedded **Grizzly HTTP server**. All data is stored in-memory using thread-safe `ConcurrentHashMap` data structures.

> **Module:** 5COSC022W — Client-Server Architectures  
> **University of Westminster — School of Computer Science and Engineering**

---

## Table of Contents

- [API Overview](#api-overview)
- [Technology Stack](#technology-stack)
- [Build & Run Instructions](#build--run-instructions)
- [API Endpoints](#api-endpoints)
- [Sample curl Commands](#sample-curl-commands)
- [Report — Part 1: Service Architecture & Setup](#part-1-service-architecture--setup)
- [Report — Part 2: Room Management](#part-2-room-management)
- [Report — Part 3: Sensor Operations & Linking](#part-3-sensor-operations--linking)
- [Report — Part 4: Deep Nesting with Sub-Resources](#part-4-deep-nesting-with-sub-resources)
- [Report — Part 5: Advanced Error Handling & Logging](#part-5-advanced-error-handling--logging)

---

## API Overview

The Smart Campus API provides a RESTful interface for campus facilities managers and automated building systems to:

- **Manage Rooms** — Create, read, and decommission campus rooms with safety constraints.
- **Register Sensors** — Deploy sensors (Temperature, CO2, Occupancy, etc.) to rooms with dependency validation.
- **Record Readings** — Maintain historical sensor reading logs with automatic parent state updates.
- **Discover the API** — A root discovery endpoint provides versioning info and navigable HATEOAS links.

### Resource Hierarchy

```
/api/v1                         → Discovery (API metadata + links)
/api/v1/rooms                   → Room collection
/api/v1/rooms/{roomId}          → Individual room
/api/v1/sensors                 → Sensor collection (filterable by type)
/api/v1/sensors/{sensorId}      → Individual sensor
/api/v1/sensors/{sensorId}/readings → Sensor readings (sub-resource)
```

---

## Technology Stack

| Component | Technology |
|-----------|-----------|
| Language | Java 22 |
| API Framework | JAX-RS (Jersey 3.1.5 — Jakarta) |
| HTTP Server | Grizzly (embedded, no external container) |
| JSON Serialization | Jackson (jersey-media-json-jackson) |
| Dependency Injection | HK2 (jersey-hk2) |
| Build Tool | Apache Maven |
| Data Storage | In-memory (`ConcurrentHashMap`, `ArrayList`) |

---

## Build & Run Instructions

### Prerequisites

- **JDK 22** (or compatible)
- **Apache Maven 3.6+**

### Step 1: Clone the Repository

```bash
git clone https://github.com/YOUR-GITHUB-USERNAME/smart-campus-api.git
cd smart-campus-api
```

### Step 2: Build the Project

```bash
mvn clean compile
```

### Step 3: Run the Server

```bash
mvn exec:java
```

The server will start and display:

```
========================================================
   Smart Campus API  —  University of Westminster
========================================================
   Server started at : http://localhost:8080/
   Discovery endpoint: http://localhost:8080/api/v1
   Rooms             : http://localhost:8080/api/v1/rooms
   Sensors           : http://localhost:8080/api/v1/sensors
========================================================
   Press ENTER to stop the server...
========================================================
```

### Alternative: Run as a Fat JAR

```bash
mvn clean package
java -jar target/smart-campus-api-1.0-SNAPSHOT.jar
```

---

## API Endpoints

| Method | Endpoint | Description | Success Code |
|--------|----------|-------------|:------------:|
| `GET` | `/api/v1` | API discovery & metadata | 200 |
| `GET` | `/api/v1/rooms` | List all rooms | 200 |
| `POST` | `/api/v1/rooms` | Create a new room | 201 |
| `GET` | `/api/v1/rooms/{roomId}` | Get room by ID | 200 |
| `DELETE` | `/api/v1/rooms/{roomId}` | Delete a room | 204 |
| `GET` | `/api/v1/sensors` | List all sensors (with optional `?type=` filter) | 200 |
| `POST` | `/api/v1/sensors` | Register a new sensor | 201 |
| `GET` | `/api/v1/sensors/{sensorId}` | Get sensor by ID | 200 |
| `GET` | `/api/v1/sensors/{sensorId}/readings` | Get all readings for a sensor | 200 |
| `POST` | `/api/v1/sensors/{sensorId}/readings` | Record a new reading | 201 |

### Error Responses

| Code | Scenario |
|:----:|----------|
| 403 | POST reading to a sensor under MAINTENANCE |
| 404 | Resource not found |
| 409 | DELETE a room that still has sensors assigned |
| 415 | Wrong Content-Type (e.g., sending XML to a JSON endpoint) |
| 422 | POST sensor with a non-existent roomId |
| 500 | Unexpected internal server error |

---

## Sample curl Commands

### 1. Discovery Endpoint

```bash
curl -X GET http://localhost:8080/api/v1
```

### 2. List All Rooms

```bash
curl -X GET http://localhost:8080/api/v1/rooms
```

### 3. Create a New Room

```bash
curl -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id": "CSC-401", "name": "Computer Science Lab", "capacity": 40}'
```

### 4. Get a Specific Room

```bash
curl -X GET http://localhost:8080/api/v1/rooms/LIB-301
```

### 5. Delete a Room (Success — empty room)

First create a room with no sensors, then delete it:

```bash
curl -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id": "TEMP-ROOM", "name": "Temporary Room", "capacity": 10}'

curl -X DELETE http://localhost:8080/api/v1/rooms/TEMP-ROOM
```

### 6. Delete a Room with Sensors (409 Conflict)

```bash
curl -X DELETE http://localhost:8080/api/v1/rooms/LIB-301
```

### 7. Register a New Sensor

```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id": "HUM-001", "type": "Humidity", "status": "ACTIVE", "currentValue": 55.0, "roomId": "ENG-101"}'
```

### 8. Register a Sensor with Invalid Room (422)

```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id": "GHOST-001", "type": "Temperature", "roomId": "NON-EXISTENT"}'
```

### 9. Filter Sensors by Type

```bash
curl -X GET "http://localhost:8080/api/v1/sensors?type=Temperature"
```

### 10. Post a Sensor Reading

```bash
curl -X POST http://localhost:8080/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value": 23.7}'
```

### 11. Get Readings History

```bash
curl -X GET http://localhost:8080/api/v1/sensors/TEMP-001/readings
```

### 12. Post Reading to MAINTENANCE Sensor (403 Forbidden)

```bash
curl -X POST http://localhost:8080/api/v1/sensors/TEMP-002/readings \
  -H "Content-Type: application/json" \
  -d '{"value": 19.5}'
```

---

## Report

### Part 1: Service Architecture & Setup

#### Question 1.1 — JAX-RS Resource Class Lifecycle

JAX-RS resource classes operate with their default behavior to create a new instance for each incoming HTTP request. The runtime system creates a new resource class instance to handle each HTTP request which it discards after delivering the response. The system creates a new resource instance to handle each request because all instance data which resides in instance fields will vanish after the request ends. Our application implements a shared thread-safe Singleton system which uses DataStore as its base and operates through ConcurrentHashMap. The ConcurrentHashMap system uses segment-level locking to allow multiple threads to access data simultaneously without interrupting each other which safeguards against race conditions that might result in data loss or inconsistent system behavior

#### Question 1.2 — HATEOAS and Hypermedia

HATEOAS (Hypermedia as the Engine of Application State) is a REST constraint where responses include hyperlinks that guide the client to related resources and available actions. This provides several benefits over static documentation:
1.	Dynamic Discovery: Clients can explore API capabilities at runtime by following embedded links, rather than hard-coding URLs that might change.
2.	Loose Coupling: If the server changes its URL structure, clients that follow links dynamically adapt without code changes.
3.	Self-Describing Responses: Each response carries its own navigation map, reducing the learning curve for new client developers.

---

### Part 2: Room Management

#### Question 2.1 — Full Objects vs. IDs in List Responses

The approach of our system which returns complete room objects exceeds the ID only solution when returning moderate sized room collections. Full object returns from our system enable users to access all required information through one request which eliminates the need for multiple network accesses and prevents the client from experiencing N+1 problems which require additional requests to receive all room ID data. This process decreases total waiting time while making it easier for users to handle tasks on their side. The system uses ID-only returns to handle datasets which exceed common limits and when data transfer capacity becomes an essential limitation

#### Question 2.2 — DELETE Idempotency

The DELETE operation has idempotent behavior because multiple identical requests produce the same result as a single request. The implementation achieves successful room removal through the first call which produces a 204 No Content response. The second identical call will show that the room no longer exists and will produce a 404 Not Found response. The operation demonstrates technical idempotence because the server maintains an identical final state after one request or five requests

---

### Part 3: Sensor Operations & Linking

#### Question 3.1 — @Consumes Content-Type Mismatch

The @Consumes(MediaType.APPLICATION_JSON) annotation requires clients to provide only JSON content in their requests. If a client sends a request with a different format, such as text/plain or application/xml, the JAX-RS runtime identifies that no method matches that media type and automatically returns an HTTP 415 Unsupported Media Type. The resource method code is never executed, which protects the endpoint from unexpected or malformed data formats

#### Question 3.2 — @QueryParam vs. Path-Based Filtering

The use of query parameters with the format ?type=CO2 for filtering purposes proves to be more effective than the use of path segments which show the format /sensors/type/CO2 because parameters function as optional elements. Path segments should identify resources (nouns), whereas query parameters are designed for searching, sorting, and filtering those resources. The use of query parameters enables better "composability" because users can create multiple filters which include type and status without needing to develop extensive distinct URL paths

---

### Part 4: Deep Nesting with Sub-Resources

#### Question 4.1 — Sub-Resource Locator Pattern Benefits

The Sub-Resource Locator pattern allows a main resource class to delegate logic to a separate, dedicated class for nested paths. The design establishes distinct boundaries between different domains because each class manages only one particular entity. The system prevents one class from developing into an unmanageable "God Class" while the code structure represents the campus physical layout, which simplifies maintenance of the API system as it grows to support multiple sensors

---

### Part 5: Advanced Error Handling & Logging

#### Question 5.2 — HTTP 422 vs. 404

HTTP 422 (Unprocessable Entity) is more semantically accurate than 404 when the issue is a missing reference (like a non-existent roomId) inside a valid JSON payload. A 404 error suggests the URL endpoint itself does not exist. The 422 status code informs the client that both the URL and syntax are correct yet the request data fails validation which enables the developer to correct the payload instead of needing to modify the URL

#### Question 5.4 — Security Risks of Exposing Stack Traces

The external API consumers face a security danger because they receive internal Java stack traces which display internal system file paths and package structures and library version information. The attackers use this information which they collect through reconnaissance activities to identify the technology stack used by the system and to search for specific weaknesses in its framework components which include Jersey and Grizzly

#### Question 5.5 — JAX-RS Filters vs. Manual Logging

The use of ContainerRequestFilter and ContainerResponseFilter provides better efficiency than manual logging because it enables centralized control of all logging functions. The system achieves complete request and response tracking through its design which prevents code duplication across all methods (DRY principle). The system design maintains resource class integrity by separating logging functions from essential business operations.

---

## Project Structure

```
src/main/java/com/smartcampus/
├── Main.java                              → Application entry point (Grizzly server)
├── SmartCampusApplication.java            → JAX-RS Application subclass
├── model/
│   ├── Room.java                          → Room POJO
│   ├── Sensor.java                        → Sensor POJO
│   └── SensorReading.java                 → SensorReading POJO
├── data/
│   └── DataStore.java                     → Singleton in-memory data store
├── resource/
│   ├── DiscoveryResource.java             → GET /api/v1 (API metadata)
│   ├── RoomResource.java                  → /api/v1/rooms CRUD
│   ├── SensorResource.java                → /api/v1/sensors CRUD + sub-resource locator
│   └── SensorReadingResource.java         → /api/v1/sensors/{id}/readings (sub-resource)
├── exception/
│   ├── RoomNotEmptyException.java         → 409 Conflict
│   ├── LinkedResourceNotFoundException.java → 422 Unprocessable Entity
│   ├── SensorUnavailableException.java    → 403 Forbidden
│   └── mapper/
│       ├── RoomNotEmptyExceptionMapper.java
│       ├── LinkedResourceNotFoundExceptionMapper.java
│       ├── SensorUnavailableExceptionMapper.java
│       └── GenericExceptionMapper.java    → 500 catch-all safety net
└── filter/
    └── LoggingFilter.java                 → Request/response logging
```

---

## Pre-loaded Sample Data

The API starts with the following sample data for immediate testing:

**Rooms:**
| ID | Name | Capacity |
|----|------|:--------:|
| LIB-301 | Library Quiet Study | 50 |
| ENG-101 | Engineering Lab A | 30 |
| SCI-201 | Science Lecture Hall | 120 |

**Sensors:**
| ID | Type | Status | Room |
|----|------|--------|------|
| TEMP-001 | Temperature | ACTIVE | LIB-301 |
| CO2-001 | CO2 | ACTIVE | LIB-301 |
| OCC-001 | Occupancy | ACTIVE | ENG-101 |
| TEMP-002 | Temperature | MAINTENANCE | SCI-201 |
