# TaskFlow Microservices

TaskFlow Microservices is a study project for practicing backend development with Java and Spring Boot in a small but realistic microservices setup.

The target MVP includes three independent applications:

- `user-service`
- `task-service`
- `api-gateway`

At the current stage, `user-service`, `task-service`, and `api-gateway` are implemented and run with PostgreSQL through Docker Compose.

## Project Goal

This project is designed to practice:

- Java 21
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Docker and Docker Compose
- DTOs and validation
- exception handling
- service boundaries
- inter-service HTTP communication
- API Gateway routing

The main business idea of the final MVP is simple:

When a new task is created, `task-service` must verify that the referenced user exists in `user-service` before saving the task.

## Current Status

Implemented:

- `user-service` domain model, repository, DTOs, service, controller
- `task-service` domain model, repository, DTOs, service, controller
- `api-gateway` route configuration and request logging
- bidirectional JPA relations inside `task-service`
- validation for user, task, comment, and tag requests
- custom exceptions and global exception handling
- PostgreSQL connection for both services
- Dockerfiles for `user-service`, `task-service`, and `api-gateway`
- Docker Compose setup for `postgres`, `user-service`, `task-service`, and `api-gateway`
- automated tests for DTO validation, entity relations, service logic, and controller behavior
- automated tests for gateway startup and request logging
- live verification through the gateway

## Architecture

### Current Architecture

```text
Client -> API Gateway -> user-service -> users_db
Client -> API Gateway -> task-service -> tasks_db
task-service -> user-service (HTTP)
```

## Services

### `user-service`

Responsible only for user-related operations.

Current responsibilities:

- create users
- fetch a user by id
- list all users
- validate request payloads
- return structured JSON errors

Model:

- `id`
- `name`
- `email`

### `task-service`

Current responsibilities:

- create tasks
- list tasks
- list tasks by user
- get task by id
- update task status
- add comments to tasks
- add tags to tasks
- delete comments from tasks
- remove tags from tasks

Task model:

- `id`
- `title`
- `description`
- `status`
- `userId`
- `createdAt`

Comment model:

- `id`
- `content`
- `createdAt`
- `task`

Tag model:

- `id`
- `name`

Task status values:

- `NEW`
- `IN_PROGRESS`
- `DONE`

Current JPA relations inside `task-service`:

- one task -> many comments
- one comment -> one task
- one task -> many tags
- one tag -> many tasks

Important microservice note:

`task-service` stores only `userId`. It does not use a JPA relationship to `User`, because users belong to a different microservice and a different database.

### `api-gateway`

Current responsibility:

- route requests to internal services
- provide one public entry point for clients
- log `HTTP method + path + response status`

Current routes:

- `/api/users/**` -> `user-service`
- `/api/tasks/**` -> `task-service`

## User Service API

Base path:

```text
/users
```

Endpoints:

- `POST /users` - create a new user
- `GET /users` - get all users
- `GET /users/{id}` - get user by id

Example create request:

```json
{
  "name": "Alice Johnson",
  "email": "alice@example.com"
}
```

Example create response:

```json
{
  "id": 1,
  "name": "Alice Johnson",
  "email": "alice@example.com"
}
```

## Task Service API

Base path:

```text
/tasks
```

Endpoints:

- `POST /tasks` - create a new task
- `GET /tasks` - get all tasks
- `GET /tasks/{id}` - get one task by id
- `GET /tasks/user/{userId}` - get all tasks for one user
- `PUT /tasks/{id}/status` - update task status
- `POST /tasks/{id}/comments` - add a comment to a task
- `POST /tasks/{id}/tags` - add a tag to a task
- `DELETE /tasks/{taskId}/comments/{commentId}` - delete a comment from a task
- `DELETE /tasks/{taskId}/tags/{tagId}` - remove a tag relation from a task

Example create task request:

```json
{
  "title": "Finish task-service",
  "description": "Implement comments and tags",
  "userId": 1
}
```

Example task response:

```json
{
  "id": 3,
  "title": "Test nested relations",
  "description": "Verify comments and tags endpoints",
  "status": "NEW",
  "userId": 1,
  "createdAt": "2026-04-12T09:33:34.212181",
  "comments": [
    {
      "id": 1,
      "content": "First live comment",
      "createdAt": "2026-04-12T09:33:54.926902"
    }
  ],
  "tags": ["jpa"]
}
```

Example add comment request:

```json
{
  "content": "Looks good"
}
```

Example add tag request:

```json
{
  "name": "backend"
}
```

## Error Response Format

Both services return structured JSON errors:

```json
{
  "timestamp": "2026-04-11T10:10:30Z",
  "status": 404,
  "error": "Not Found",
  "message": "Task not found with id: 42",
  "path": "/tasks/42"
}
```

## Health Endpoints

Both services expose:

```text
/actuator/health
```

Example response:

```json
{
  "status": "UP"
}
```

## Tech Stack

### Backend

- Java 21
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Spring Validation
- Spring Boot Actuator

### Database

- PostgreSQL 16

### Infrastructure

- Docker
- Docker Compose
- Maven

### Planned Additions

- Swagger / OpenAPI
- richer integration tests

## Project Structure

```text
taskflow/
├── README.md
├── docker-compose.yml
├── docker/
│   └── postgres/
│       └── init/
├── user-service/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
├── task-service/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
└── api-gateway/
```

## Configuration

`user-service` default local values in [`application.yaml`](/Users/nataliiashcherba/Desktop/taskflow/user-service/src/main/resources/application.yaml):

- `SERVER_PORT=8081`
- `SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:55432/users_db`
- `SPRING_DATASOURCE_USERNAME=postgres`
- `SPRING_DATASOURCE_PASSWORD=postgres`

`task-service` default local values in [`application.yaml`](/Users/nataliiashcherba/Desktop/taskflow/task-service/src/main/resources/application.yaml):

- `SERVER_PORT=8082`
- `SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:55432/tasks_db`
- `SPRING_DATASOURCE_USERNAME=postgres`
- `SPRING_DATASOURCE_PASSWORD=postgres`

In Docker Compose, the services use:

- `SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/users_db`
- `SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/tasks_db`
- `USER_SERVICE_URL=http://user-service:8081`
- `TASK_SERVICE_URL=http://task-service:8082`

## Running The Current Stack

Start the current stack:

```bash
docker compose up --build -d
```

This starts:

- `postgres` on host port `55432`
- `user-service` on host port `8081`
- `task-service` on host port `8082`
- `api-gateway` on host port `8080`

Stop the stack:

```bash
docker compose down
```

If you also want to remove the database volume:

```bash
docker compose down -v
```

## Smoke Test Commands

Create a user through the gateway:

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice Johnson","email":"alice@example.com"}'
```

Create a task through the gateway:

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Finish task-service","description":"Implement comments and tags","userId":1}'
```

Add a comment through the gateway:

```bash
curl -X POST http://localhost:8080/api/tasks/1/comments \
  -H "Content-Type: application/json" \
  -d '{"content":"Looks good"}'
```

Add a tag through the gateway:

```bash
curl -X POST http://localhost:8080/api/tasks/1/tags \
  -H "Content-Type: application/json" \
  -d '{"name":"backend"}'
```

Delete a comment through the gateway:

```bash
curl -X DELETE http://localhost:8080/api/tasks/1/comments/1
```

Remove a tag relation through the gateway:

```bash
curl -X DELETE http://localhost:8080/api/tasks/1/tags/1
```

Get one task through the gateway:

```bash
curl http://localhost:8080/api/tasks/1
```

Check health:

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
```

## Verification

The current project state has been verified with:

- automated tests via `./mvnw test` in both services
- Docker Compose startup
- real HTTP requests against the running containerized services

Verified behavior:

- user creation works
- users are persisted in PostgreSQL
- task creation works
- task creation with a missing `userId` returns HTTP `404`
- tasks are persisted in PostgreSQL
- task status updates work
- task comments are persisted and returned in nested task responses
- task tags are persisted and returned as tag names in task responses
- deleting a comment removes the comment entity from the task
- deleting a tag removes only the relation from the task
- duplicate email returns HTTP `409`
- gateway routing works for both services
- gateway logs request method, path, and response status
- all health endpoints return `UP`

## Next Steps

The next implementation milestones are:

1. optionally add Swagger / OpenAPI
2. add more integration-style tests
3. polish gateway documentation and examples
4. optionally add richer tag/comment query endpoints
