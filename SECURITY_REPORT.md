# Security Vulnerability Report
**Generated:** January 8, 2026
**Project:** Garmisch Auth Backend (Spring Boot)

---

## 🔴 CRITICAL VULNERABILITIES

### 1. Insecure CORS Configuration
**Severity:** CRITICAL  
**Location:** `src/main/kotlin/com/cws/garmisch/auth/infrastructure/security/SecurityConfig.kt:45`

**Issue:**
```kotlin
configuration.allowedOrigins = listOf("*")
```

**Risk:** Allows ANY origin to access your API, enabling cross-site scripting attacks and credential theft.

**Fix:** Configure specific allowed origins:
```kotlin
configuration.allowedOrigins = listOf(
    System.getenv("ALLOWED_ORIGINS") ?: "http://localhost:3000"
).flatMap { it.split(",") }
configuration.allowCredentials = true
```

---

### 2. Weak Default JWT Secret
**Severity:** CRITICAL  
**Location:** `src/main/resources/application.properties:21`

**Issue:**
```properties
jwt.secret=${JWT_SECRET:your-secret-key-change-this-in-production-min-256-bits}
```

**Risk:** Default JWT secret is too short and predictable. If used in production, attackers can forge authentication tokens.

**Fix:** 
1. Remove default value (force environment variable)
2. Add validation for minimum key length
3. Current `.env` file also has weak secret

---

### 3. Weak Default Database Password
**Severity:** CRITICAL  
**Location:** `.env` file

**Issue:**
```
DATABASE_PASSWORD=postgres
```

**Risk:** Using default/common password "postgres" in development. Risk of accidentally deploying to production.

**Fix:** Use strong, randomly generated passwords even in development.

---

### 4. Firebase Credentials in Project Directory
**Severity:** CRITICAL  
**Location:** Root directory

**Issue:** `firebase-service-account.json` exists in project root directory.

**Risk:** Even though it's in `.gitignore`, it could be accidentally committed or exposed through other means.

**Recommendation:** 
- Store credentials outside project directory
- Use environment-specific credential management
- Consider using secret management services (AWS Secrets Manager, HashiCorp Vault)

---

## 🟠 HIGH PRIORITY VULNERABILITIES

### 5. PostgreSQL JDBC Driver CVE
**Severity:** HIGH  
**CVE:** [CVE-2025-49146](https://github.com/advisories/GHSA-hq9p-pm7w-8p54)

**Issue:** PostgreSQL JDBC driver version in use (42.7.5) has a channel binding bypass vulnerability.

**Risk:** Man-in-the-middle attacks possible despite channel binding configuration.

**Fix:** Update to PostgreSQL JDBC driver version 42.7.7 or higher.

---

### 6. Missing Rate Limiting
**Severity:** HIGH  
**Location:** `AuthController.kt` - `/api/v1/auth/firebase-login`

**Risk:** No rate limiting on authentication endpoint allows brute force attacks.

**Fix:** Implement rate limiting using Bucket4j or Spring Security rate limiting.

---

### 7. Missing Security Headers
**Severity:** HIGH  
**Location:** `SecurityConfig.kt`

**Risk:** Missing security headers expose application to various attacks:
- No HSTS (HTTP Strict Transport Security)
- No CSP (Content Security Policy)
- No X-Frame-Options
- No X-Content-Type-Options

**Fix:** Add security headers configuration.

---

### 8. Error Messages May Leak Information
**Severity:** HIGH  
**Location:** `GlobalExceptionHandler.kt`

**Issue:**
```kotlin
logger.error("Unexpected error", ex)
```

**Risk:** Stack traces in logs might contain sensitive information. Error responses could leak implementation details.

**Current State:** Generic messages are returned to clients (good), but ensure logs don't contain sensitive data.

---

## 🟡 MEDIUM PRIORITY VULNERABILITIES

### 9. No HTTPS Enforcement
**Severity:** MEDIUM  
**Location:** Server configuration

**Risk:** No explicit HTTPS-only configuration in production.

**Fix:** Add profile-specific configuration to enforce HTTPS in production.

---

### 10. SQL Injection Risk (Low but verify)
**Severity:** MEDIUM  
**Location:** Database queries

**Status:** ✅ Using JPA/Hibernate with parameterized queries (good practice)

**Recommendation:** Continue using JPA methods; avoid raw SQL queries.

---

### 11. Missing Input Validation on JWT Token Length
**Severity:** MEDIUM  
**Location:** `JwtAuthenticationFilter.kt`

**Risk:** Extremely long tokens could cause DoS.

**Fix:** Add max token length validation.

---

### 12. Docker Compose Uses Default Credentials
**Severity:** MEDIUM  
**Location:** `docker-compose.yml`

**Issue:**
```yaml
POSTGRES_PASSWORD: postgres
```

**Fix:** Use environment variables for all sensitive values.

---

## 🟢 LOW PRIORITY / BEST PRACTICES

### 13. Add Request Size Limits
**Recommendation:** Limit request body size to prevent DoS attacks.

### 14. Add Logging for Security Events
**Recommendation:** Log all authentication failures, token validation failures.

### 15. Add Session Timeout Configuration
**Recommendation:** Although using stateless JWT, add explicit token expiration validation.

### 16. Consider Adding API Versioning Strategy
**Current:** Using `/api/v1/` (good)

### 17. Add Health Check Authentication
**Current:** Health endpoint is public (`/actuator/health`)
**Recommendation:** Consider adding authentication for detailed health info.

---

## ✅ GOOD SECURITY PRACTICES FOUND

1. ✅ Firebase credentials in `.gitignore`
2. ✅ `.env` files in `.gitignore`
3. ✅ Using BCrypt for password encoding
4. ✅ JWT token validation with expiration
5. ✅ Stateless session management
6. ✅ Using parameterized queries (JPA)
7. ✅ Firebase token verification
8. ✅ Email verification check (in Firebase)
9. ✅ Using UUID for user IDs
10. ✅ Proper exception handling with generic error messages
11. ✅ CSRF disabled for stateless API (appropriate)
12. ✅ Using latest Spring Boot 4.0.1

---

## IMMEDIATE ACTION ITEMS

### Priority 1 (Fix Immediately)
- [ ] Update PostgreSQL JDBC driver to 42.7.7+
- [ ] Change CORS configuration to specific origins
- [ ] Remove default JWT secret, make it required
- [ ] Generate strong JWT secret for development
- [ ] Move Firebase credentials outside project directory

### Priority 2 (Fix This Week)
- [ ] Add rate limiting to authentication endpoints
- [ ] Add security headers (HSTS, CSP, X-Frame-Options, etc.)
- [ ] Add HTTPS enforcement for production
- [ ] Add token length validation

### Priority 3 (Plan for Next Sprint)
- [ ] Implement comprehensive security logging
- [ ] Add request size limits
- [ ] Set up secret management service
- [ ] Add security scanning to CI/CD pipeline
- [ ] Conduct penetration testing

---

## RECOMMENDED DEPENDENCIES TO ADD

```kotlin
// Rate Limiting
implementation("com.bucket4j:bucket4j-core:8.10.1")

// Security Headers (built into Spring Security, just need configuration)

// Dependency Vulnerability Scanning
// Add to build.gradle.kts:
id("org.owasp.dependencycheck") version "10.0.4"
```

---

## TESTING RECOMMENDATIONS

1. **Add Security Tests:**
   - Test JWT token tampering
   - Test expired token rejection
   - Test rate limiting
   - Test CORS policy

2. **Penetration Testing:**
   - Use OWASP ZAP or Burp Suite
   - Test for common OWASP Top 10 vulnerabilities

3. **Dependency Scanning:**
   - Run `./gradlew dependencyCheckAnalyze` regularly
   - Set up automated scanning in CI/CD

---

## PRODUCTION DEPLOYMENT CHECKLIST

- [ ] Strong JWT secret (>256 bits, random)
- [ ] Specific CORS origins configured
- [ ] HTTPS enforced
- [ ] Security headers enabled
- [ ] Rate limiting active
- [ ] All dependencies up to date
- [ ] Secrets in vault/secret manager
- [ ] Database credentials rotated
- [ ] Monitoring and alerting set up
- [ ] Security logging enabled
- [ ] Backup strategy implemented
- [ ] Incident response plan documented

---

**Report End**

