# Loyalty Points Service + Mobile Login Components

This repository contains:
1. A small backend service (Vert.x + Java)
2. An Android login component (Kotlin + MVVM)
3. An iOS login component (SwiftUI + MVVM)

Each module is isolated and fully testable.

---

# 1. Backend – Vert.x Loyalty Service

### What it does
- Calculates loyalty points for a transaction
- Applies FX rate and promo adjustments
- Has a clean service layer
- Includes component tests using WireMock

### How to run backend tests

1. Open terminal
2. Run:
```bash
cd backend-loyalty-service
./gradlew test
```



# 2. Android Login Component (Kotlin + MVVM)

### Features
- Email and password validation
- Remember-me toggle
- Login success & error states
- Lockout after 3 failed attempts
- Network-free (offline) version for testing
- ViewModel architecture for easy testing

### How to run Android tests

1. Open terminal
2. Run:
```bash
cd android-login
./gradlew test
```

This runs **only the ViewModel unit tests** 

---

# 3. iOS Login Component (SwiftUI + MVVM)

### Features
- Same behaviour as Android version
- MVVM architecture
- Testable without UI
- Includes XCTest cases

### How to run iOS tests (if you have macOS)

1. Open Xcode
2. Open the folder:
```
ios-login
```
3. Press:
```
Command + U
```


---

# Architecture Overview

### Backend
- Vert.x Web for HTTP handling
- Service class for business logic
- External FX + Promo clients
- MVC-style organization
- Component tests using WireMock

### Android & iOS
- MVVM
- ViewModels contain all logic
- Repositories can be replaced with Fake implementations in tests
- UI stays simple and reactive

---

# What I Would Improve With More Time
- Add OpenAPI documentation
- Add integration tests with Pact
- Add CI pipeline (GitHub Actions)
- Add DI frameworks (Hilt / Swift @MainActor)
- Add secure storage for remember-me
- Add more robust error handling

---

# Conclusion

This repository demonstrates:
- Clean and testable architecture
- Well-structured backend component
- Simple and reusable mobile login flows
- Deterministic tests
- Easy-to-understand project organization

