# BBL Backend API Development Test — User API

A RESTful user-management API built with **Java 21** and **Spring Boot 3.3**, using an in-memory store. Implements all required endpoints plus the optional bonus items (unit tests, Dockerfile, CI/CD).

## Tech Stack

- Java 21
- Spring Boot 3.3.5 (Web, Validation)
- Lombok
- JUnit 5 + Mockito + AssertJ
- Maven

## Project Structure

```
user-api/
├── pom.xml
├── Dockerfile
├── .dockerignore
├── .github/workflows/ci.yml
├── src/
│   ├── main/
│   │   ├── java/com/bbl/userapi/
│   │   │   ├── UserApiApplication.java
│   │   │   ├── controller/UserController.java
│   │   │   ├── service/UserService.java
│   │   │   ├── model/User.java
│   │   │   └── exception/
│   │   │       ├── UserNotFoundException.java
│   │   │       └── GlobalExceptionHandler.java
│   │   └── resources/application.properties
│   └── test/java/com/bbl/userapi/
│       ├── controller/UserControllerTest.java
│       └── service/UserServiceTest.java
```

## Running Locally

Requires JDK 21 and Maven 3.9+.

```bash
mvn spring-boot:run
```

Server starts at `http://localhost:8080`.

## Running the Tests

```bash
mvn test
```

## Importing into an IDE

### IntelliJ IDEA
1. `File → Open` → select the `user-api` folder.
2. IntelliJ auto-detects the Maven project and downloads dependencies.
3. Enable Lombok: `Settings → Plugins → Lombok` (install if not present), then `Settings → Build → Compiler → Annotation Processors → Enable annotation processing`.
4. Set Project SDK to Java 21 (`File → Project Structure → Project SDK`).
5. Run `UserApiApplication.main()`.

### VS Code
1. Install the **Extension Pack for Java** and **Lombok Annotations Support**.
2. `File → Open Folder` → select `user-api`.
3. Set JDK 21 via the Command Palette (`Java: Configure Java Runtime`).
4. Click `Run | Debug` above `UserApiApplication`.

### Eclipse / Spring Tool Suite
1. `File → Import → Existing Maven Projects` → select `user-api`.
2. Install the Lombok jar into your Eclipse install.
3. Right-click `UserApiApplication` → `Run As → Spring Boot App`.

## API Reference

Base URL: `http://localhost:8080`

| Method | Path             | Description           | Success Status |
|--------|------------------|-----------------------|----------------|
| GET    | `/users`         | List all users        | 200 OK         |
| GET    | `/users/{id}`    | Get user by id        | 200 OK         |
| POST   | `/users`         | Create a new user     | 201 Created    |
| PUT    | `/users/{id}`    | Update existing user  | 200 OK         |
| DELETE | `/users/{id}`    | Delete user           | 204 No Content |

### User JSON Schema

```json
{
  "id": 1,
  "name": "Leanne Graham",
  "username": "Bret",
  "email": "Sincere@april.biz",
  "phone": "1-770-736-8031 x56442",
  "website": "hildegard.org"
}
```

**Validation rules** (applied on POST and PUT):
- `name`, `username`, `email` — required, must not be blank
- `email` — must be a valid email address

### Error Response Shape

```json
{
  "timestamp": "2026-05-26T10:15:30Z",
  "status": 404,
  "error": "Not Found",
  "message": "User with id 999 not found"
}
```

For validation failures, an additional `errors` map is included:

```json
{
  "timestamp": "2026-05-26T10:15:30Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": {
    "name": "name is required",
    "email": "email must be a valid email address"
  }
}
```

## Sample curl commands

```bash
# List all users
curl http://localhost:8080/users

# Get user by id
curl http://localhost:8080/users/1

# Create
curl -X POST http://localhost:8080/users \
  -H "Content-Type: application/json" \
  -d '{"name":"New User","username":"newbie","email":"new@example.com","phone":"555-0100","website":"example.com"}'

# Update
curl -X PUT http://localhost:8080/users/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Updated Name","username":"updated","email":"updated@example.com"}'

# Delete
curl -X DELETE http://localhost:8080/users/1

# Validation failure example (missing name)
curl -X POST http://localhost:8080/users \
  -H "Content-Type: application/json" \
  -d '{"username":"x","email":"x@example.com"}'
```

## Docker

Build and run:

```bash
docker build -t bbl/user-api .
docker run -p 8080:8080 bbl/user-api
```

## CI/CD

See [`.github/workflows/ci.yml`](.github/workflows/ci.yml). On every push/PR it:

1. Sets up JDK 21
2. Runs `mvn clean verify` (build + tests)
3. Uploads test reports as artifacts
4. On `main`, builds a Docker image (push step commented — uncomment after configuring registry secrets)
