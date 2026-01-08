# Quick Start Guide

Get your Garmisch Auth Backend up and running in minutes!

## Prerequisites Checklist

- [ ] Java 21 installed
- [ ] PostgreSQL installed and running
- [ ] Firebase project created
- [ ] Firebase Admin SDK credentials downloaded

## Step-by-Step Setup

### 1. Clone and Navigate to Project

```bash
cd garmisch-auth-backend-spring
```

### 2. Set Up PostgreSQL Database

```bash
# Create database
createdb garmisch_auth

# Or connect to PostgreSQL and run:
psql -U postgres
CREATE DATABASE garmisch_auth;
\q
```

### 3. Set Up Firebase

1. Visit [Firebase Console](https://console.firebase.google.com/)
2. Select your project (or create new one)
3. Go to **Project Settings** → **Service Accounts**
4. Click **Generate New Private Key**
5. Save the JSON file (e.g., `firebase-service-account.json`)
6. **Important:** Keep this file secure and NEVER commit it to git!

### 4. Configure Environment Variables

Create `.env` file from the example:

```bash
cp .env.example .env
```

Edit `.env` with your values:

```bash
# Generate a secure JWT secret
openssl rand -base64 32

# Update .env file
DATABASE_URL=jdbc:postgresql://localhost:5432/garmisch_auth
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=your_postgres_password
JWT_SECRET=<output-from-openssl-command>
FIREBASE_SERVICE_ACCOUNT_PATH=/absolute/path/to/firebase-service-account.json
```

### 5. Build the Application

```bash
./gradlew build
```

### 6. Run Database Migrations

Flyway will automatically run migrations on startup, but you can verify:

```bash
./gradlew flywayInfo
```

### 7. Start the Application

```bash
# Option 1: Using Gradle
./gradlew bootRun

# Option 2: Using the built JAR
java -jar build/libs/auth-0.0.1-SNAPSHOT.jar

# Option 3: With inline environment variables
JWT_SECRET="your-secret" \
DATABASE_URL="jdbc:postgresql://localhost:5432/garmisch_auth" \
FIREBASE_SERVICE_ACCOUNT_PATH="/path/to/firebase.json" \
./gradlew bootRun
```

The application will start on **http://localhost:8080**

### 8. Verify Installation

```bash
# Check health endpoint
curl http://localhost:8080/actuator/health

# Expected response:
# {"status":"UP"}
```

## Testing the API

### Get Firebase ID Token

You need a Firebase ID token from your frontend application. For testing, you can use:

**Option 1: Using Firebase Auth Emulator**
```bash
# Install Firebase CLI
npm install -g firebase-tools

# Start emulator
firebase emulators:start --only auth
```

**Option 2: Using a Frontend Application**

Create a simple HTML file to get the token:

```html
<!DOCTYPE html>
<html>
<head>
  <script src="https://www.gstatic.com/firebasejs/10.7.1/firebase-app-compat.js"></script>
  <script src="https://www.gstatic.com/firebasejs/10.7.1/firebase-auth-compat.js"></script>
</head>
<body>
  <button onclick="signInWithGoogle()">Sign in with Google</button>
  <div id="token"></div>

  <script>
    // Your Firebase config
    const firebaseConfig = {
      apiKey: "YOUR_API_KEY",
      authDomain: "YOUR_PROJECT.firebaseapp.com",
      projectId: "YOUR_PROJECT_ID",
    };

    firebase.initializeApp(firebaseConfig);

    async function signInWithGoogle() {
      const provider = new firebase.auth.GoogleAuthProvider();
      try {
        const result = await firebase.auth().signInWithPopup(provider);
        const token = await result.user.getIdToken();
        document.getElementById('token').innerText = token;
        console.log('Firebase Token:', token);
      } catch (error) {
        console.error('Error:', error);
      }
    }
  </script>
</body>
</html>
```

### Test the Login Endpoint

```bash
# Replace YOUR_FIREBASE_TOKEN with the actual token
curl -X POST http://localhost:8080/api/v1/auth/firebase-login \
  -H "Content-Type: application/json" \
  -d '{
    "firebaseToken": "YOUR_FIREBASE_TOKEN"
  }'

# Expected response:
# {
#   "token": "eyJhbGciOiJIUzUxMiJ9...",
#   "user": {
#     "id": 1,
#     "email": "user@example.com",
#     "name": "John Doe",
#     "firebaseUid": "firebase-uid-123"
#   }
# }
```

### Test the Protected Endpoint

```bash
# Replace YOUR_JWT_TOKEN with the token from previous response
curl -X GET http://localhost:8080/api/v1/auth/me \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Expected response:
# {
#   "id": 1,
#   "email": "user@example.com",
#   "name": "John Doe",
#   "firebaseUid": "firebase-uid-123"
# }
```

## Using Docker (Optional)

### Quick Start with Docker Compose

```bash
# Set environment variables
export JWT_SECRET=$(openssl rand -base64 32)
export FIREBASE_SERVICE_ACCOUNT_PATH=/path/to/firebase-service-account.json

# Start all services
docker-compose up -d

# View logs
docker-compose logs -f auth-service

# Stop services
docker-compose down
```

### Build and Run Manually

```bash
# Build the image
docker build -t garmisch-auth .

# Run with PostgreSQL
docker run -d --name postgres \
  -e POSTGRES_DB=garmisch_auth \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:16-alpine

# Run the auth service
docker run -d --name garmisch-auth \
  -p 8080:8080 \
  -e DATABASE_URL=jdbc:postgresql://host.docker.internal:5432/garmisch_auth \
  -e DATABASE_USERNAME=postgres \
  -e DATABASE_PASSWORD=postgres \
  -e JWT_SECRET=your-secret \
  -e FIREBASE_SERVICE_ACCOUNT_PATH=/app/firebase.json \
  -v /path/to/firebase-service-account.json:/app/firebase.json:ro \
  garmisch-auth
```

## Using Postman

1. Import `postman_collection.json` into Postman
2. Set the `baseUrl` variable to `http://localhost:8080`
3. Update the Firebase token in the "Firebase Login" request
4. Run "Firebase Login" - JWT token will be automatically saved
5. Run "Get Current User" - uses the saved JWT token

## Common Issues & Solutions

### Issue: "Firebase initialization failed"

**Solution:** Check that `FIREBASE_SERVICE_ACCOUNT_PATH` points to a valid JSON file

```bash
# Verify file exists and is readable
ls -la /path/to/firebase-service-account.json
cat /path/to/firebase-service-account.json
```

### Issue: "Connection refused" to PostgreSQL

**Solution:** Ensure PostgreSQL is running

```bash
# Check PostgreSQL status
pg_isready

# Start PostgreSQL (macOS with Homebrew)
brew services start postgresql@16

# Start PostgreSQL (Linux)
sudo systemctl start postgresql
```

### Issue: "JWT secret too short"

**Solution:** Ensure JWT_SECRET is at least 256 bits (32 characters)

```bash
# Generate a proper secret
openssl rand -base64 32
```

### Issue: "Email must be verified"

**Solution:** Firebase user email must be verified. In Firebase Console:
1. Go to Authentication → Users
2. Click on the user
3. Verify the email

## Next Steps

- [ ] Set up your frontend to integrate with the API
- [ ] Configure CORS for your frontend domain
- [ ] Set up monitoring and logging
- [ ] Configure production environment variables
- [ ] Set up CI/CD pipeline
- [ ] Add integration tests
- [ ] Configure SSL/TLS for production

## Getting Help

- Check the main [README.md](README.md) for detailed documentation
- Review error messages in logs: `./gradlew bootRun`
- Check PostgreSQL logs
- Verify Firebase configuration
- Ensure all environment variables are set correctly

## Security Reminders

- ⚠️ **Never** commit `.env` file or Firebase credentials to git
- ⚠️ Always use strong, randomly generated JWT secrets in production
- ⚠️ Keep your Firebase service account JSON file secure
- ⚠️ Use environment variables for sensitive configuration
- ⚠️ Enable SSL/TLS in production
- ⚠️ Configure CORS to allow only your frontend domain

---

**Congratulations! Your auth backend is ready! 🎉**

