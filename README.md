# Java Wallet Service - Cubeia Coding Challenge

## Overview

This project implements a basic bookkeeping (accounting) application that keeps track of funds, also known as a "wallet" in online gaming terminology. The service handles monetary transactions and maintains account balances, similar to a normal bank account.

## Challenge Details

- **Version**: v0.1.0
- **Date**: 2025-10-18
- **Estimated Time**: ~4 hours
- **Focus**: Thread safety, correctness, and concurrency

## Requirements

### Core API Methods

The service must implement the following REST API endpoints:

1. **Get Balance** - Return the balance for a specific account
2. **Transfer** - Transfer funds to or from an account
3. **List Transactions** - List transaction entries for an account
4. **Create Account** (optional) - Create an account explicitly or implicitly through transactions

### Technical Requirements

- **Correctness**: It should never be possible to get an incorrect balance of an account
- **Thread Safety**: Code must be thread-safe and work in clustered environments
- **Readability**: Code should be readable and easy to follow
- **Concurrency**: Thread safety and concurrency are important aspects

### Technology Stack

- **Java**: 17+
- **Framework**: Spring Boot (preferred)
- **Architecture**: REST API (HTTP server)
- **Testing**: curl or Postman for API testing
- **Restrictions**: Avoid using Project Lombok

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker

### Building the Project

```bash
# Clone the repository
git clone <repository-url>
cd wallet-service

# Build and test the project
mvn clean install

# Package the application
mvn clean package
```

### Running the Application

#### 1. Start PostgreSQL with Docker Compose

```bash
# Start PostgreSQL and pgAdmin
docker-compose up -d

# Check if containers are running
docker-compose ps

# View logs
docker-compose logs -f postgres
```

#### 2. Run the Application

```bash
# Run with local profile (connects to local PostgreSQL)
mvn spring-boot:run -Dspring-boot.run.profiles=local

# Or set environment variable
export SPRING_PROFILES_ACTIVE=local
mvn spring-boot:run
```

The application will start on `http://localhost:8080` by default.

## API Documentation

### Base URL
```
http://localhost:8080/wallet
```

### Endpoints TODO Add descriptions of endpoints
- GET /wallet/accounts/{accountId}/balance
- POST /wallet/accounts/create
- GET /wallet/accounts/{accountId}/transactions
- GET /user/{userId}/balance
- GET /user/{userId}/transactions
- POST /wallet/transactions/deposit
- POST /wallet/transactions/withdrawal

### Example curls
- curl -X GET "http://localhost:8080/wallet/accounts/{accountId}/balance" -H "Accept: application/json"
- curl -X POST "http://localhost:8080/wallet/accounts/create" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "id": "acc-123",
    "userId": "user-001",
    "currency": "USD",
    "balance": 1000.00
  }'
  - curl -X GET "http://localhost:8080/wallet/accounts/{accountId}/transactions" -H "Accept: application/json"
  - curl -X GET "http://localhost:8080/user/{userId}/balance" -H "Accept: application/json"
  - curl -X GET "http://localhost:8080/user/{userId}/transactions" -H "Accept: application/json"
  - curl -X POST "http://localhost:8080/wallet/transactions/deposit" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "type": "DEPOSIT",
    "accountId": "acc-123",
    "amount": 150.00,
    "description": "Deposit"
  }'
- curl -X POST "http://localhost:8080/wallet/transactions/withdrawal" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "type": "WITHDRAWAL",
    "accountId": "acc-123",
    "amount": 150.00,
    "description": "Withdrawal"
  }'

## Implementation Notes

- Postgres for storing data, liquibase for database creation
- Consider database-level locking for account operations
- Implement proper transaction management to ensure consistency
- Use `@Transactional` annotations for database operations
- Implement proper validation for transfer amounts
- Handle edge cases like insufficient funds gracefully
- Use uuid

## Development Guidelines

1. **Code Quality**: Follow Java coding standards and Spring Boot best practices
2. **Error Handling**: Implement comprehensive error handling with meaningful error messages
3. **Validation**: Validate all input parameters and business rules
4. **Logging**: Add appropriate logging for debugging and monitoring
5. **Documentation**: Include JavaDoc comments for public APIs

## Future Enhancements

- Authentication and authorization
- Rate limiting
- Metrics and monitoring
- Docker containerization
- Integration testing (database)
- Add simple bets
- Add transfer between accounts
- Manage deposits/withdrawals on user accounts
- Manage transfers between users