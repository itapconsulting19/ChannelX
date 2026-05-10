# Chat Application Backend

A modular, clean, and extensible Spring Boot backend for a 1-to-1 chat application.

## Features
- Direct Messaging between two users.
- Message persistence in PostgreSQL.
- Message retrieval by conversation history.
- RESTful API with validation and global exception handling.
- Flyway database migrations for reliable schema updates.

Hello, This is X.

Hello This is Y.

## Architecture
The application is structured using a Clean Architecture approach:
- **Controllers:** Handles HTTP interactions and payload validation.
- **Services:** Contains core business logic and transaction boundaries.
- **Repositories:** Abstracted data access with Spring Data JPA.
- **Entities:** JPA models reflecting the database schema.
- **DTOs:** Pure data wrappers for requests and responses, keeping internal entities hidden from clients.

### Extensibility & Future Proofing
- **MessageStatus:** An enum (`SENT`, `DELIVERED`, `READ`) is included to support future read-receipt features without changing the Database table schema (as Flyway just needs expanding).
- **Decoupled Messaging:** The `MessageService` cleanly separates the saving of messages from controllers. When transitioning to WebSockets (STOMP) or a message broker like Kafka for real-time delivery, we can plug in an event listener inside `MessageService` directly after `messageRepository.save(message)` without modifying the HTTP entry points.

## How to Run

1. Start the PostgreSQL Database using Docker Compose:
```bash
docker-compose up -d
```

2. Build the project and run using Maven:
```bash
./mvnw spring-boot:run
```
*(The Flyway scripts will automatically execute and provision the tables).*

## Testing

You can use the provided comprehensive unit test suite:
```bash
./mvnw test
```

## Example Endpoints

### 1. Send Message
```http
POST /api/messages
Content-Type: application/json

{
    "senderId": 1,
    "receiverId": 2,
    "content": "Hello! How are you?"
}
```

### 2. Get Conversation
Get chronological history between User 1 and User 2:
```http
GET /api/messages/conversation?userId1=1&userId2=2
```

### 3. Get User Inbox
Get recent messages (paginated) for a user:
```http
GET /api/messages/user/1?page=0&size=20
```
