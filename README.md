# Garmisch Auth Backend

A production-ready Spring Boot authentication service with Firebase Google Sign-In, PostgreSQL, and JWT token management. Built with Clean Architecture principles using Kotlin.

## Features

- 🔐 **Firebase Authentication** - Google Sign-In integration
- 🎫 **JWT Token Management** - Custom JWT tokens issued after Firebase verification
- 🗄️ **PostgreSQL Database** - User persistence with Flyway migrations
- 🏗️ **Clean Architecture** - Domain, Application, Infrastructure, and Presentation layers
- 🔒 **Production-Ready Security** - Spring Security with stateless session management
- ✅ **Validation & Error Handling** - Global exception handler with detailed error responses
- 📝 **Password Field Ready** - Nullable password field for future password-based auth

## Architecture

```
src/main/kotlin/com/cws/garmisch/auth/
├── domain/
│   ├── entity/          # Domain entities (User)
│   └── repository/      # Repository interfaces
├── application/
│   └── usecase/         # Business logic use cases
├── infrastructure/
│   ├── firebase/        # Firebase integration
│   ├── security/        # JWT & Spring Security configuration
│   └── persistence/     # JPA implementations
└── presentation/
    ├── controller/      # REST API controllers
    ├── dto/            # Data Transfer Objects
    └── exception/      # Global exception handling
```

## Prerequisites

- Java 21
- PostgreSQL 14+
- Firebase project with Admin SDK credentials
- Gradle 9.2+ (included via wrapper)

## Setup

### 1. Database Setup

Create a PostgreSQL database:

```bash
createdb garmisch_auth
```

Or using psql:

```sql
CREATE DATABASE garmisch_auth;
```

### 2. Firebase Setup

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project or select existing one
3. Navigate to Project Settings > Service Accounts
4. Click "Generate New Private Key"
5. Save the JSON file securely (DO NOT commit to git)
6. Note the path to this file for the environment variable

### 3. Environment Variables

Create a `.env` file or set environment variables:

```bash
# Database Configuration
export DATABASE_URL="jdbc:postgresql://localhost:5432/garmisch_auth"
export DATABASE_USERNAME="postgres"
export DATABASE_PASSWORD="your_password"

# JWT Configuration (Generate a secure random string, min 256 bits)
export JWT_SECRET="your-super-secret-key-min-32-characters-long-for-256-bits"

# Firebase Configuration
export FIREBASE_SERVICE_ACCOUNT_PATH="/path/to/your/firebase-service-account.json"

# Optional
export PORT=8080
export SHOW_SQL=false
```

### 4. Generate JWT Secret

Generate a secure JWT secret:

```bash
# Using openssl
openssl rand -base64 32

# Using Node.js
node -e "console.log(require('crypto').randomBytes(32).toString('base64'))"
```

### 5. Build & Run

```bash
# Build the application
./gradlew build

# Run the application
./gradlew bootRun

# Or using environment variables inline
JWT_SECRET="your-secret" \
DATABASE_URL="jdbc:postgresql://localhost:5432/garmisch_auth" \
FIREBASE_SERVICE_ACCOUNT_PATH="/path/to/firebase.json" \
./gradlew bootRun
```

## API Endpoints

### 1. Firebase Login (Google Sign-In)

**POST** `/api/v1/auth/firebase-login`

Authenticate a user with Firebase ID token and receive a JWT.

**Request:**
```json
{
  "firebaseToken": "eyJhbGciOiJSUzI1NiIsImtpZCI6..."
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiIxMjMiLCJ...",
  "user": {
    "id": 1,
    "email": "user@example.com",
    "name": "John Doe",
    "firebaseUid": "firebase-uid-123"
  }
}
```

**Status Codes:**
- `200 OK` - Successfully authenticated
- `400 BAD_REQUEST` - Invalid request or unverified email
- `401 UNAUTHORIZED` - Invalid Firebase token

### 2. Get Current User

**GET** `/api/v1/auth/me`

Get the current authenticated user's information.

**Headers:**
```
Authorization: Bearer <jwt-token>
```

**Response:**
```json
{
  "id": 1,
  "email": "user@example.com",
  "name": "John Doe",
  "firebaseUid": "firebase-uid-123"
}
```

**Status Codes:**
- `200 OK` - Success
- `401 UNAUTHORIZED` - Invalid or missing JWT token
- `404 NOT_FOUND` - User not found

## Error Responses

All errors follow this format:

```json
{
  "error": "ERROR_CODE",
  "message": "Human readable error message",
  "timestamp": 1704729600000
}
```

**Error Codes:**
- `INVALID_FIREBASE_TOKEN` - Firebase token verification failed
- `USER_NOT_FOUND` - User doesn't exist
- `VALIDATION_ERROR` - Request validation failed
- `BAD_REQUEST` - Invalid request
- `UNAUTHORIZED` - Authentication failed
- `FORBIDDEN` - Access denied
- `INTERNAL_SERVER_ERROR` - Server error

## Security Features

- ✅ Stateless JWT authentication
- ✅ BCrypt password encoder (ready for password-based auth)
- ✅ CSRF protection disabled (stateless API)
- ✅ CORS configuration
- ✅ Firebase token verification
- ✅ 7-day JWT expiration
- ✅ Unique email constraint
- ✅ Email verification requirement
- ✅ Secure password storage (nullable, ready for future use)

## Database Schema

### Users Table

```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    firebase_uid VARCHAR(255) UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    password VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

## Testing

### Using cURL

```bash
# 1. Login with Firebase token
curl -X POST http://localhost:8080/api/v1/auth/firebase-login \
  -H "Content-Type: application/json" \
  -d '{"firebaseToken":"YOUR_FIREBASE_TOKEN"}'

# 2. Get current user
curl -X GET http://localhost:8080/api/v1/auth/me \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Using Postman

1. Import the following collection or create requests manually
2. Set environment variables for `baseUrl` and `token`
3. Test the endpoints

## Production Deployment

### Environment Variables

Ensure these are set in production:

```bash
DATABASE_URL=jdbc:postgresql://your-prod-db:5432/garmisch_auth
DATABASE_USERNAME=your_prod_user
DATABASE_PASSWORD=your_secure_password
JWT_SECRET=your_production_secret_min_256_bits
FIREBASE_SERVICE_ACCOUNT_PATH=/secure/path/to/firebase-service-account.json
PORT=8080
SHOW_SQL=false
```

### Security Checklist

- [ ] Change JWT secret to a production-grade secret
- [ ] Secure Firebase service account JSON file
- [ ] Use managed database with SSL/TLS
- [ ] Configure CORS allowed origins to specific domains
- [ ] Enable HTTPS/TLS
- [ ] Set up monitoring and logging
- [ ] Configure rate limiting
- [ ] Review and restrict database permissions
- [ ] Enable automated backups
- [ ] Set up health checks

### Docker Deployment (Optional)

Create a `Dockerfile`:

```dockerfile
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
COPY build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

Build and run:

```bash
./gradlew build
docker build -t garmisch-auth .
docker run -p 8080:8080 \
  -e DATABASE_URL="..." \
  -e JWT_SECRET="..." \
  -e FIREBASE_SERVICE_ACCOUNT_PATH="/app/firebase.json" \
  -v /path/to/firebase.json:/app/firebase.json:ro \
  garmisch-auth
```

## Future Enhancements

- [ ] Password-based login/signup (database field already prepared)
- [ ] Refresh token mechanism
- [ ] Role-based access control (RBAC)
- [ ] Email verification for password-based auth
- [ ] Password reset functionality
- [ ] Account lockout after failed attempts
- [ ] Two-factor authentication (2FA)
- [ ] OAuth2 additional providers (GitHub, Apple, etc.)
- [ ] User profile management
- [ ] Audit logging

## Tech Stack

- **Kotlin** 2.2.21
- **Spring Boot** 4.0.1
- **Spring Security** (Stateless JWT)
- **PostgreSQL** (Database)
- **Flyway** (Database migrations)
- **Firebase Admin SDK** 9.4.2
- **JJWT** 0.12.6 (JWT library)
- **Gradle** 9.2.1

## Contributing

1. Follow Clean Architecture principles
2. Write meaningful commit messages
3. Add tests for new features
4. Update documentation
5. Follow Kotlin coding conventions

## License

[Add your license here]

## Support

For issues or questions, please create an issue in the repository.

