# Security Quick Reference

## 🚨 Critical: Read This First

### Immediate Actions Required

1. **Verify JWT Secret**
   ```bash
   # Check your .env file has a strong secret (already updated)
   cat .env | grep JWT_SECRET
   
   # If you need to generate a new one:
   openssl rand -base64 32
   ```

2. **Configure CORS for Your Frontend**
   ```bash
   # Edit .env file:
   ALLOWED_ORIGINS=http://localhost:3000,https://yourfrontend.com
   ```

3. **Move Firebase Credentials (Recommended)**
   ```bash
   # Move outside project directory
   mkdir -p ~/secure/garmisch
   mv firebase-service-account.json ~/secure/garmisch/
   
   # Update .env
   FIREBASE_SERVICE_ACCOUNT_PATH=/Users/yourusername/secure/garmisch/firebase-service-account.json
   ```

---

## 📋 What Changed

### Security Fixes Applied ✅
- PostgreSQL driver updated to 42.7.7 (fixes CVE)
- CORS now requires specific origins (no more wildcard `*`)
- JWT secret validation enforced on startup
- Security headers added (HSTS, CSP, X-Frame-Options)
- Token length validation (max 1024 chars)
- Request size limits (max 10MB)

### Configuration Updates ✅
- `.env` - Updated with strong JWT secret
- `.env.example` - Better security guidance
- `application.properties` - No default secrets, added limits
- `docker-compose.yml` - Uses environment variables

---

## 🧪 Quick Test

### 1. Rebuild and Test
```bash
# Build project
./gradlew clean build

# Run application
./gradlew bootRun

# In another terminal, test security headers:
curl -I http://localhost:8080/actuator/health
# Look for: Strict-Transport-Security, Content-Security-Policy, X-Frame-Options
```

### 2. Test CORS
```bash
# Test allowed origin (should work)
curl -H "Origin: http://localhost:3000" \
     -H "Access-Control-Request-Method: POST" \
     -X OPTIONS http://localhost:8080/api/v1/auth/me

# Test unauthorized origin (should fail)
curl -H "Origin: http://malicious.com" \
     -H "Access-Control-Request-Method: POST" \
     -X OPTIONS http://localhost:8080/api/v1/auth/me
```

### 3. Test JWT Validation
```bash
# Application should refuse to start with weak secret
JWT_SECRET="weak" ./gradlew bootRun
# Expected: Error about JWT secret being too short
```

---

## 📚 Documentation Files

| File | Purpose |
|------|---------|
| `SECURITY_SCAN_SUMMARY.md` | Executive summary with statistics |
| `SECURITY_REPORT.md` | Detailed vulnerability analysis |
| `SECURITY_FIXES.md` | List of applied fixes and config changes |
| `SECURITY_QUICK_REFERENCE.md` | This file - quick actions guide |

---

## 🔐 Environment Variables Reference

### Required
```bash
DATABASE_URL=jdbc:postgresql://localhost:5432/garmisch_auth
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=<strong-password>
JWT_SECRET=<output-from-openssl-rand-base64-32>
FIREBASE_SERVICE_ACCOUNT_PATH=/path/to/firebase-service-account.json
```

### Optional but Recommended
```bash
ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173
JWT_EXPIRATION_DAYS=7
PORT=8080
SHOW_SQL=false
```

---

## 🚀 Deployment Checklist

### Development ✅
- [x] Strong JWT secret generated
- [x] CORS configured for localhost
- [x] Security headers enabled
- [x] Request limits configured

### Production 🔄
- [ ] Production JWT secret set (different from dev)
- [ ] CORS configured for production domain(s)
- [ ] HTTPS/SSL certificates configured
- [ ] Firebase credentials in secure location
- [ ] Strong database password set
- [ ] Secret management service configured (recommended)
- [ ] Rate limiting implemented (recommended)
- [ ] Monitoring and alerting set up

---

## 🆘 Troubleshooting

### Error: "JWT_SECRET is too short"
**Solution:** Generate a new secret with `openssl rand -base64 32` and update .env

### Error: "CORS policy: No 'Access-Control-Allow-Origin'"
**Solution:** Add your frontend URL to ALLOWED_ORIGINS in .env

### Error: "Firebase initialization failed"
**Solution:** Check FIREBASE_SERVICE_ACCOUNT_PATH points to valid JSON file

### Application won't start
**Solution:** Check all required environment variables are set

---

## 📞 Need Help?

1. Check `SECURITY_REPORT.md` for detailed vulnerability info
2. Check `SECURITY_FIXES.md` for configuration examples
3. Check `QUICKSTART.md` for setup instructions
4. Check application logs: `./gradlew bootRun`

---

## ✅ Security Checklist

Before committing code:
- [ ] No hardcoded secrets
- [ ] No sensitive data in logs
- [ ] .env not committed (in .gitignore)
- [ ] Firebase credentials not committed (in .gitignore)

Before deploying:
- [ ] Strong, unique JWT secret
- [ ] Production CORS origins configured
- [ ] HTTPS enabled
- [ ] Database uses strong password
- [ ] All dependencies up to date
- [ ] Security tests passing

---

**Last Updated:** January 8, 2026

