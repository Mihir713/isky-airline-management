# iSky — Airline Management System

> Full-stack JavaFX desktop application with role-based access control, Spring Boot backend, and H2 persistence. Built for SE2203b at Western University.

---

## Overview

iSky is a desktop airline management system with **8 screens**, **4 user roles**, and full CRUD flight management. The UI adapts based on the logged-in user's role — conditional menu visibility, role-specific provisioning, and a SceneNavigator-driven routing system.

### Interface

- **8 screens** — Initialize (first-time setup), Login, Master Provisioning, Main Portal (role-based menu), Add New Flight, Manage Flights, Change Password, About
- **4 roles** — Master, Business Manager, Network Administrator, Line of Business Executive — each sees only their relevant controls
- **Role-based menu** — menus auto-hide based on the user's assigned role
- **Form validation** — password strength rules (length, common patterns, username match, character diversity), inline field validation

### Security

- **Salted SHA-256** — passwords stored as `salt:digest` — never plaintext
- **Forced password change** — first-time login triggers a mandatory password reset
- **Role-based provisioning** — Master creates exactly one account per role type
- **Remember me** — Java Preferences API persists the last username

### Tech Stack

| Layer | Technology |
|-------|-----------|
| **UI** | JavaFX 21.0.1 — FXML + SceneBuilder layouts |
| **Backend** | Spring Boot 3.3.0 — dependency injection + transactions |
| **Persistence** | Spring Data JPA + H2 (file-based) |
| **Language** | Java 17 (JPMS modules) |
| **Build** | Maven wrapper |

---

## Screens

| Screen | Controller | Description |
|--------|-----------|-------------|
| Initialize | `InitializeISkyController` | First-run setup — create Master account with password rules |
| Login | `LoginController` | Credential auth, remember-me, forced-change routing |
| Master Provision | `MasterProvisionController` | Create BM/NA/LOB accounts (one per role enforced) |
| Main Portal | `MainController` | Role-based menu bar with conditional visibility |
| Add New Flight | `AddNewFlightController` | Flight form with field validation |
| Manage Flights | `ManageFlightController` | TableView with inline edit + delete confirmation |
| Change Password | `ChangePasswordController` | Current/new/confirm with forced-change support |
| About | `AboutController` | Application info dialog |

---

## Architecture

```
Launcher → JavaFX Application.launch()
  → iSkyApplication.init() boots Spring context
  → start() loads first FXML scene

SceneNavigator           — utility for scene swapping
├── setUser()            — pass current user between controllers
└── loadScene()          — Spring-wired FXMLLoader factory

Controllers              — @Component @Scope("prototype")
├── receive user via setUser()
└── use Spring Data repositories

Services                 — stateless business logic
├── UserAccountService   — CRUD + auth
├── FlightService        — CRUD
└── PasswordUtil         — salted SHA-256

Domain                   — JPA entities
├── UserAccount          — credentials + role
├── Role                 — enum (4 roles)
└── Flight               — flight data
```

---

## Quick Start

```bash
git clone https://github.com/Mihir713/isky-airline-management
cd isky-airline-management

./mvnw clean install    # or mvnw.cmd on Windows
./mvnw javafx:run       # launches the desktop app
```

First launch: create a Master account on the Initialize screen, then log in to provision other roles.

---

## Configuration

`application.properties` (in `src/main/resources/`):

```properties
server.port=8080
spring.datasource.url=jdbc:h2:file:~/iSkyData/iskyDB
spring.jpa.hibernate.ddl-auto=update
spring.h2.console.enabled=true
```