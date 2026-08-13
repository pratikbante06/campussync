# ◈ CampusSync — Smart College Event Management Platform

> Built for Ramdeobaba University, Nagpur · Spring Boot + React + MySQL

---

## 🚀 Quick Start (Run in 5 Minutes)

### Prerequisites
- Java 17+
- Node.js 18+
- MySQL 8.0+
- IntelliJ IDEA (recommended for backend)

---

## 1. Database Setup

```sql
CREATE DATABASE campussync_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

> The schema is auto-created by Hibernate on first run (`ddl-auto=create-drop`).
> Demo data is seeded automatically via `DataSeeder.java`.

---

## 2. Backend Setup (IntelliJ IDEA)

```bash
# 1. Open IntelliJ → File → Open → select campussync/backend/
# 2. Wait for Maven to download dependencies
# 3. Edit src/main/resources/application.properties:
#    spring.datasource.username=YOUR_MYSQL_USER
#    spring.datasource.password=YOUR_MYSQL_PASSWORD
# 4. Run CampusSyncApplication.java
```

Backend starts at: **http://localhost:8080**

---

## 3. Frontend Setup

```bash
cd campussync/frontend
npm install
npm run dev
```

Frontend starts at: **http://localhost:5173**

---

## 🔑 Demo Login Credentials

| Role | Email | Password |
|------|-------|----------|
| **Super Admin** | admin@campussync.in | Admin@123 |
| **Faculty** | ananya@campussync.in | Faculty@123 |
| **Dept Admin (CSE)** | cse.admin@campussync.in | Dept@123 |
| **Student** | arjun@student.campussync.in | Student@123 |

> All credentials are also shown on the Login page as quick-fill buttons.

---

## 📁 Project Structure

```
campussync/
├── backend/                    # Spring Boot application
│   └── src/main/java/com/campussync/
│       ├── config/             # SecurityConfig, CorsConfig, DataSeeder
│       ├── controller/         # REST controllers (10 controllers)
│       ├── dto/                # Request/Response DTOs
│       ├── entity/             # JPA entities (11 entities)
│       ├── enums/              # Role, EventStatus, etc.
│       ├── exception/          # Custom exceptions + GlobalExceptionHandler
│       ├── repository/         # Spring Data JPA repositories
│       ├── security/           # JWT, UserDetails, Filter
│       ├── service/impl/       # Business logic services
│       └── util/               # QrCodeUtil
│
└── frontend/                   # React + Vite application
    └── src/
        ├── components/
        │   ├── layout/         # Navbar, Footer, Layout
        │   └── events/         # EventCard
        ├── context/            # AuthContext (JWT state)
        ├── pages/              # All 11 pages
        ├── services/           # Axios API client
        ├── styles/             # global.css design system
        └── utils/              # helpers.js
```

---

## 🏗️ Architecture

```
React Frontend (port 5173)
        ↓ REST API calls with JWT
Spring Boot Backend (port 8080)
        ↓ JPA / Hibernate
MySQL Database (campussync_db)
```

**Role Hierarchy:** SUPER_ADMIN → FACULTY → DEPARTMENT_ADMIN → STUDENT

**Key enforcement rules:**
- Dept admins can only manage their own department's events
- Students must meet eligibility rules to register
- Duplicate QR check-ins are blocked at DB level (unique constraint)
- Event capacity enforced with `@Transactional` + count check
- JWT required for all non-public endpoints

---

## 🌱 Seeded Demo Data

On first run, `DataSeeder.java` automatically creates:

| Data | Count |
|------|-------|
| Departments | 6 (CSE, ECE, MECH, CIVIL, IT, MBA) |
| Event Categories | 7 (Technical, Cultural, Sports, Academic, Career, Social, Workshop) |
| Users | 20+ (1 Super Admin, 2 Faculty, 3 Dept Admins, 14+ Students) |
| Events | 12 (Indian college context, 3 featured, 1 completed) |
| Registrations | 15+ |
| Attendance Records | 6 (for completed CodeSprint event) |
| Feedback Form | 1 (for CodeSprint with 5 questions) |
| Notifications | 30+ |

---

## 🔌 API Overview

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/auth/login` | Public | Login → returns JWT |
| POST | `/api/auth/register` | Public | Register new user |
| GET | `/api/events/public` | Public | Paginated public events |
| GET | `/api/events/featured` | Public | Featured events for homepage |
| GET | `/api/events/upcoming` | Public | Upcoming events list |
| GET | `/api/events/stats` | Public | Platform statistics |
| GET | `/api/events/{id}` | Public | Event detail |
| POST | `/api/events` | Admin | Create event |
| PUT | `/api/events/{id}` | Admin | Update event |
| DELETE | `/api/events/{id}` | Admin | Delete event |
| POST | `/api/registrations/events/{id}` | Student | Register for event |
| DELETE | `/api/registrations/events/{id}` | Student | Cancel registration |
| GET | `/api/registrations/my` | Student | My registrations |
| POST | `/api/attendance/check-in` | Auth | QR check-in |
| POST | `/api/attendance/check-out` | Auth | Check-out |
| GET | `/api/notifications` | Auth | My notifications |
| PATCH | `/api/notifications/mark-all-read` | Auth | Mark all read |
| POST | `/api/feedback/submit` | Student | Submit feedback |
| GET | `/api/analytics/overview` | Admin | Platform analytics |
| GET | `/api/departments` | Public | All departments |
| GET | `/api/categories` | Public | All categories |

---

## 🎓 Presentation Demo Flow

1. **Open** http://localhost:5173 — show live homepage with events
2. **Login as Student** (arjun@student.campussync.in / Student@123)
3. **Browse events** — show search, filter by category/department
4. **Register for HackIndia 2025** — show QR token confirmation
5. **Student Dashboard** — show registrations, stats, notifications
6. **Logout → Login as Admin** (admin@campussync.in / Admin@123)
7. **Admin Dashboard** — show analytics: total events, students, fill rates
8. **Create a new event** — fill form, publish, show it on homepage
9. **Edit/Delete** an existing event
10. **Show mobile view** — resize browser to 375px width

---

## ⚙️ Configuration

### Change database credentials
Edit `backend/src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/campussync_db?...
spring.datasource.username=root
spring.datasource.password=yourpassword
```

### Reset demo data
Change `ddl-auto` to `create-drop` (default) — data reseeds every restart.
Change to `update` to persist data across restarts.

### Enable email notifications
```properties
campussync.mail.enabled=true
spring.mail.username=your@gmail.com
spring.mail.password=your_app_password
```

---

## 🔧 Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 17, Spring Boot 3.2, Spring Security, Spring Data JPA |
| Auth | JWT (jjwt 0.12.3), BCrypt |
| Database | MySQL 8.0, Hibernate |
| QR Codes | ZXing (Google) |
| Frontend | React 19, Vite, React Router v6 |
| HTTP | Axios with request/response interceptors |
| UI | Custom CSS design system (no UI library) |
| Fonts | Syne (display) + Inter (body) via Google Fonts |
| Notifications | react-hot-toast |
| Date handling | date-fns |

---

## 👥 Team Contribution Map

| Member | Responsibility |
|--------|---------------|
| **Backend Dev** | Entities, Services, Controllers, JWT Security, Business Logic |
| **Frontend Dev** | React UI, Routing, Pages, Components, Responsive Design |
| **DB/Integration Dev** | Schema, Seed Data, API Integration, CORS, Analytics |

