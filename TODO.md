# TODO: Authentication and Role-Based Access Implementation

## Task Overview
Set up authentication and role management for five user types with Spring Boot (Java) + custom JWT auth + PostgreSQL

---

## Phase 1: Project Setup & Dependencies
- [x] 1.1 Create Spring Boot project structure
- [x] 1.2 Add dependencies: Spring Security, JWT, PostgreSQL, Lombok, Spring Data JPA
- [x] 1.3 Configure application.properties for PostgreSQL connection
- [x] 1.4 Create database schema for users, roles, batches, invite links

## Phase 2: User Entity & Repository
- [x] 2.1 Create User entity with fields: id, email, password, name, role, institution_id, batch_id, created_at
- [x] 2.2 Create Role enum (STUDENT, TRAINER, INSTITUTION, PROGRAMME_MANAGER, MONITORING_OFFICER)
- [x] 2.3 Create UserRepository with findByEmail method
- [x] 2.4 Create Batch entity for managing student groups
- [x] 2.5 Create InviteLink entity for trainer batch invites

## Phase 3: Authentication Service (JWT)
- [x] 3.1 Create JwtUtil class for token generation/validation
- [x] 3.2 Create CustomUserDetailsService for Spring Security
- [x] 3.3 Implement password encoding with BCrypt
- [x] 3.4 Create authentication filter (JwtAuthenticationFilter)

## Phase 4: Auth Controllers & DTOs
- [x] 4.1 Create AuthController with /signup and /login endpoints
- [x] 4.2 Create DTOs: SignupRequest, LoginRequest, AuthResponse, RoleSelectionRequest
- [x] 4.3 Implement role selection on signup
- [x] 4.4 Implement login and JWT token generation

## Phase 5: Role-Based Access Control (Backend)
- [x] 5.1 Create SecurityConfig with role-based authorization
- [x] 5.2 Create custom annotations: @TrainerOnly, @StudentOnly, @InstitutionOnly, etc.
- [x] 5.3 Create RoleVerifier for backend API protection
- [x] 5.4 Implement method-level security with @PreAuthorize

## Phase 6: Dashboard Routing & Frontend Role-Gating
- [x] 6.1 Create DashboardController with role-specific endpoints
- [x] 6.2 Implement dashboard redirection based on role
- [x] 6.3 Create role-specific dashboard views
- [x] 6.4 Implement frontend menu visibility based on role

## Phase 7: Trainer Batch Invite System
- [x] 7.1 Create InviteLinkController
- [x] 7.2 Implement generateInviteLink endpoint (Trainer only)
- [x] 7.3 Implement validateInviteLink endpoint
- [x] 7.4 Auto-assign students to batch on signup with valid invite

## Phase 8: API Endpoint Protection
- [x] 8.1 Protect Create Session API - only Trainer/Institution/PM
- [x] 8.2 Protect Institution Summaries API - Institution/PM only
- [x] 8.3 Verify role on every protected API call

---

## Implementation Order:
1. Phase 1-2: Core setup and data layer
2. Phase 3-4: Authentication logic
3. Phase 5-6: Role-based access and routing
4. Phase 7-8: Invite system and API protection

---

## Phase 1-2: COMPLETED ✓
- Project structure created with Spring Boot 3.2
- All entities (User, Batch, InviteLink) created
- Role enum with 5 roles
- Repositories for all entities

## Phase 3-4: COMPLETED ✓
- JWT authentication with JwtTokenProvider
- Custom UserDetailsService for Spring Security
- Auth endpoints (/api/auth/signup, /api/auth/login)
- DTOs for request/response

## Phase 5-6: COMPLETED ✓
- SecurityConfig with role-based authorization
- Dashboard routing with role-specific endpoints
- DashboardRouteResolver for frontend role-gating

## Phase 7-8: COMPLETED ✓
- InviteLink system for batch invites
- Batch management with backend role verification
- RoleVerifier for API protection
- Backend verification on every protected API call

---

## Phase 8: COMPLETED ✓
- InviteLink system for batch invites
- Batch management with backend role verification
- RoleVerifier for API protection
- Backend verification on every protected API call

---

## Phase 9: Session Management (Task 3 - Frontend)
- [x] 9.1 Create Session entity for training sessions
- [x] 9.2 Create Attendance entity for tracking
- [x] 9.3 Create SessionRepository and AttendanceRepository
- [x] 9.4 Create DTOs: SessionRequest, AttendanceRequest
- [x] 9.5 Create SessionService with CRUD operations
- [x] 9.6 Create AttendanceService for marking and summaries
- [x] 9.7 Create SessionController with role-based endpoints
- [x] 9.8 Build frontend with role-specific dashboards

---

## Frontend Role-Specific Views (Task 3):
### Student Dashboard:
- View active sessions
- Mark attendance for enrolled sessions

### Trainer Dashboard:
- Create session (title, date, start/end time, batch)
- View attendance for their sessions
- Generate batch invite links

### Institution Dashboard:
- View all batches and trainers
- See attendance summary per batch

### Programme Manager Dashboard:
- View attendance summary across institutions

### Monitoring Officer Dashboard:
- Read-only programme-wide attendance rates
- No create, edit, or delete actions

---

## Completed Implementation:

### Backend Files:
```
src/main/java/com/sl2/
├── model/entity/
│   ├── Session.java          # Training sessions
│   └── Attendance.java       # Attendance tracking
├── repositories/
│   ├── SessionRepository.java
│   └── AttendanceRepository.java
├── dto/
│   ├── SessionRequest.java
│   └── AttendanceRequest.java
├── service/
│   ├── SessionService.java
│   └── AttendanceService.java
└── controller/
    └── SessionController.java # Role-based API endpoints
```

### Frontend Files:
```
frontend/
├── index.html    # Role-specific dashboards
├── styles.css    # Styling
└── app.js        # API calls and UI logic
```

---

## To Run the Application:
1. Create PostgreSQL database: `sl2_db`
2. Update application.yml with database credentials
3. Run backend: `mvn spring-boot:run`
4. Open frontend/index.html in browser

The backend verifies roles on every protected API call. Monitoring Officers cannot access create/update endpoints. Students cannot access institution summaries.
