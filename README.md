# Java Wallet Service - Cubeia Coding Challenge

## Overview

This project implements a basic bookkeeping (accounting) application that keeps track of funds, also known as a "wallet" in online gaming terminology. The service handles monetary transactions and maintains account balances, similar to a very basic bank account. Please read dev notes at the end of this document for better understanding of the project.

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

### Endpoints

- **GET /wallet/accounts/{accountId}/balance** - Retrieve the current balance for a specific wallet account
- **POST /wallet/accounts/create** - Create a new wallet account for a user with specified currency and initial balance
- **GET /wallet/accounts/{accountId}/transactions** - Get all transaction history for a specific wallet account
- **GET /user/{userId}/balance** - Retrieve balances for all accounts belonging to a specific user
- **GET /user/{userId}/transactions** - Get all transactions across all accounts for a specific user
- **POST /wallet/transactions/deposit** - Add funds to a wallet account
- **POST /wallet/transactions/withdrawal** - Remove funds from a wallet account

### Example curls

**Get Account Balance:**
```bash
curl -X GET "http://localhost:8080/wallet/accounts/{accountId}/balance" \
  -H "Accept: application/json"
```

**Create Account:**
```bash
curl -X POST "http://localhost:8080/wallet/accounts/create" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "userId": "user-001",
    "currency": "USD",
    "balance": 1000.00
  }'
```

**Get Account Transactions:**
```bash
curl -X GET "http://localhost:8080/wallet/accounts/{accountId}/transactions" \
  -H "Accept: application/json"
```

**Get User Balances:**
```bash
curl -X GET "http://localhost:8080/user/{userId}/balance" \
  -H "Accept: application/json"
```

**Get User Transactions:**
```bash
curl -X GET "http://localhost:8080/user/{userId}/transactions" \
  -H "Accept: application/json"
```

**Deposit Funds:**
```bash
curl -X POST "http://localhost:8080/wallet/transactions/deposit" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "type": "DEPOSIT",
    "accountId": "acc-123",
    "amount": 150.00,
    "description": "Deposit"
  }'
```

**Withdraw Funds:**
```bash
curl -X POST "http://localhost:8080/wallet/transactions/withdrawal" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "type": "WITHDRAWAL",
    "accountId": "acc-123",
    "amount": 150.00,
    "description": "Withdrawal"
  }'
```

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

## Dev Notes

I want to write a summary here of decissions I made while working on this project and tools used. It took me around 8~10 hours in total to complete this work, though they were splitted on timeslots I had during the weekend and monday evening.

First, I decided to store all data in a database (postgres), as I guess it is interesting for you to see how I interact with the database when receiving requests. 
In order to easy test the app locally, I decided to go for a docker-compose that gets an instance of postgres running on the local machine.
Then when running the app for the first time, liquibase is applied to the db in case it wasn't before, creating the tables and feeding them with initial data just for playing locally.

I used a standard controller - service - repo architecture, trying to split tasks following business logic in different components. I had to make some assumptions like which data should be returned when completing a request, but I didn't put much effort on this, rather I tried to focus on correctness.

For that, I thought of this service being scaled horizontally, so multiple requests could reach any of them and concurrenct access to the database could happen. I think I have accomplished at least a basic architecture to avoid corruption of data, locking rows when they are to be changed and ensuring complete transactions to be accomplished or rollbacked.

I focused on unit testing mainly, though this could also be tested with e2e, system or integration tests. 

Lastly, about AI use, I used Cursor as an IDE and ChatGPT at the same time. That doesn't mean I asked the AI to write all, but I am pretty sure if I were to do this without AI I would have needed 5~10 times more time. I mainly used Cursor (limited tokens) for refactoring or writting tests, as it has the context of the project and can do all this very quick and accurate, or even for reviewing this README (and found a couple of typos). I then would review and change code myself. Chatgpt was mainly for technical questions or asking for alternatives to dilemas I had during the implementation.

I encourage you to have a look at the commit history to see how the project was growing and evolving.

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