# Developer Notes & Reference Guide: Core Logistics API

> **Project:** `core-logistics-api`  
> **Environment:** Java 17+, macOS, VS Code  
> **Git Status:** Local documentation only (added to `.gitignore`)

---

## 1. Project Architecture & Setup

### Core Command-Line Workflow
- **Compile & Run (Single File):**
  ```bash
  javac src/main/java/com/logistics/api/Main.java -d bin
  java -cp bin com.logistics.api.Main
  ```
- **Port Management:**
  If port `8080` is locked by a hanging background Java process (`java.net.BindException: Address already in use`):
  ```bash
  # Force-kill all running Java processes on Mac/Linux
  killall java
  ```

---

## 2. Low-Level Web Architecture (Raw Java `HttpServer`)

### Key Components

| Class / Interface | Location / Import | Description |
| :--- | :--- | :--- |
| `HttpServer` | `com.sun.net.httpserver.HttpServer` | Low-level HTTP engine. Listens on a socket port (e.g., `8080`). |
| `HttpExchange` | `com.sun.net.httpserver.HttpExchange` | The request/response envelope containing HTTP verb, headers, input/output streams. |
| `HttpHandler` | `com.sun.net.httpserver.HttpHandler` | Single-method interface (`handle(HttpExchange exchange)`) that processes requests. |

---

## 3. Input & Output Streams Deep Dive

### Stream Mechanics

```
                  [ Client / Browser / cURL ]
                             |     ^
               InputStream   |     |   OutputStream
            (getRequestBody) |     | (getResponseBody)
                             v     |
                 +-----------------------+
                 |  Java HTTP Server     |
                 |  (Port 8080 Socket)   |
                 +-----------------------+
```

1. **`InputStream` (`exchange.getRequestBody()`):**
   - Reads incoming binary byte data sent by the client.
   - Used during **`POST`**, **`PUT`**, and **`PATCH`** requests to ingest JSON/form payloads.
   - Example conversion:
     ```java
     InputStream is = exchange.getRequestBody();
     String body = new String(is.readAllBytes());
     ```
2. **`OutputStream` (`exchange.getResponseBody()`):**
   - Writes outgoing binary byte data back over the socket network connection.
   - **Mandatory for all HTTP responses** (`GET`, `POST`, etc.).
   - `os.close()` must be called to signal the end of response data, preventing connection hang.
     ```java
     String response = "{\"status\": \"running\"}";
     exchange.sendResponseHeaders(200, response.getBytes().length);
     OutputStream os = exchange.getResponseBody();
     os.write(response.getBytes());
     os.close();
     ```

---

## 4. Syntax Evolution: Anonymous Inner Classes vs. Lambdas

### Traditional Anonymous Inner Class (Java < 8)
Explicitly constructs an unnamed implementation of `HttpHandler` and overrides `handle()`.

```java
server.createContext("/api/logistics", new HttpHandler() {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        if ("GET".equals(method)) {
            // handle GET logic
        }
    }
});
```

### Modern Lambda Syntax (Java 8+)
Because `HttpHandler` is a Functional Interface (has exactly **one** abstract method), Java infers the target type, `@Override` declaration, and method signature automatically.

```java
server.createContext("/api/logistics", exchange -> {
    String method = exchange.getRequestMethod();
    if ("GET".equals(method)) {
        // handle GET logic
    }
});
```

- **`exchange`**: Variable name (parameter) representing the `HttpExchange` instance created by the server.
- **`->`**: Lambda arrow connecting input parameter to implementation body.

---

## 5. Testing Endpoints with `cURL`

Since web browsers only send `GET` requests from the address bar, terminal tools like `curl` are used to test `POST` payloads:

```bash
# Send POST request with JSON payload
curl -X POST http://localhost:8080/api/logistics \
     -H "Content-Type: application/json" \
     -d '{"packageId": "123", "weight": 10}'
```

---

## 6. Next Roadmap Phase

- [x] **Milestone 1:** Terminal & Project Structure
- [x] **Milestone 2:** Raw REST API Routing (`GET`/`POST` Streams)
- [ ] **Milestone 3:** Database Connectivity (PostgreSQL & JDBC)
- [ ] **Milestone 4:** Spring Boot Refactoring (`@RestController`, `@PostMapping`)
