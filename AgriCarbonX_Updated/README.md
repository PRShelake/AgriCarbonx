# 🌱 AgriCarbonX – Agriculture Carbon Credit Management System

**A Digital Platform Empowering Farmers Through Carbon Credit Opportunities**

AgriCarbonX is a farmer-focused Carbon Credit Management System developed using **Java 21, Spring Boot, Thymeleaf, MySQL and Spring Security**.

The application helps farmers calculate estimated carbon-credit points, submit carbon-credit applications, track application status and manage payments. It also provides an Admin module to manage farmers, review applications and control credit rates.

The system supports both session-based authentication for the web application and JWT-based authentication for REST APIs.

---

## 📌 Table of Contents

1. Project Overview
2. Key Features
3. Technology Stack
4. System Architecture
5. Database Design
6. Application Modules
7. Business Rules
8. Security Implementation
9. REST API Documentation
10. Installation and Setup
11. Project Structure
12. Screenshots
13. Testing
14. Current Limitations

---

## 🎯 Project Overview

Many farmers have limited awareness of carbon-credit opportunities and lack digital platforms to manage related agricultural information.

AgriCarbonX provides a centralized platform where farmers can:

- Register and securely log in.
- Calculate estimated carbon-credit points and amounts.
- Submit carbon-credit applications.
- Track application status.
- View payment history.
- Manage personal and bank details.

Administrators can manage farmer accounts, review applications, approve or reject requests, record payments and update the credit rate.

## ✨ Key Features

### 👨‍🌾 Farmer Module
- Farmer registration and login.
- Secure profile management.
- Carbon-credit calculator.
- Submit carbon-credit applications.
- View application history.
- Edit or delete eligible pending applications.
- Track application status.
- View payment history.

### 👨‍💼 Admin Module
- Admin dashboard.
- View all farmer applications.
- Approve or reject applications with appropriate reasons.
- Record payments for approved applications.
- Manage credit rates.
- Search and manage farmer accounts.
- Activate or deactivate farmer accounts.

### 🔐 Security Features
- Spring Security authentication.
- BCrypt password hashing.
- JWT-based REST API authentication.
- Role-based authorization.
- Session-based web authentication.
- Stateless REST API security.

---

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| Spring Boot 3.4.2 | Application framework |
| Spring MVC | Web request handling |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| Spring Security | Authentication and authorization |
| JWT (JJWT 0.13.0) | API authentication |
| Thymeleaf | Frontend rendering |
| HTML5 | Page structure |
| CSS3 | Styling |
| Bootstrap | Responsive UI |
| MySQL 8 | Relational database |
| Maven | Dependency management |
| Postman | REST API testing |
| Eclipse / STS | Development environment |
| Git & GitHub | Version control |

---

## 🏗️ System Architecture

AgriCarbonX follows a layered architecture.

```mermaid
flowchart TD
    A[Farmer / Admin] --> B[Thymeleaf Web Interface]
    A --> C[REST API Client / Postman]

    B --> D[Spring Security Session Authentication]
    C --> E[JWT Authentication]

    D --> F[Controller Layer]
    E --> G[REST API Layer]

    F --> H[Service Layer]
    G --> H

    H --> I[Repository Layer]
    I --> J[(MySQL Database)]

    J --> K[Users]
    J --> L[Applications]
    J --> M[Payments]
    J --> N[Settings]
```

### Architecture Layers

- **Controller:** Handles incoming web requests and responses.
- **API:** Provides REST endpoints for external clients.
- **Service:** Implements application business logic.
- **Repository:** Performs database operations using Spring Data JPA.
- **Entity:** Represents database tables and relationships.
- **DTO:** Transfers request and response data.
- **Config:** Manages security, JWT, web configuration and data seeding.

---

## 🗄️ Database Design

The application uses MySQL 8 with four main database tables.

| Table | Description |
|---|---|
| users | Stores Admin and Farmer information |
| applications | Stores farmer carbon-credit applications |
| payments | Stores payment records |
| settings | Stores application credit-rate settings |

### Entity Relationships

```mermaid
erDiagram
    USERS ||--o{ APPLICATIONS : submits
    APPLICATIONS ||--o| PAYMENTS : receives

    USERS {
        Long id PK
        String full_name
        String email
        String password
        String role
        Boolean active
    }

    APPLICATIONS {
        Long id PK
        Long user_id FK
        String status
    }

    PAYMENTS {
        Long id PK
        Long application_id FK
    }

    SETTINGS {
        Long id PK
        Double rate_per_credit_point
    }
```

**Important database design decisions:**

- One User can have multiple CarbonApplications.
- Each CarbonApplication can have at most one Payment.
- `application_id` in the payments table has a unique constraint.
- `BankDetails` is an `@Embeddable` object stored inside the users table.
- This design maintains the required four-table database structure.

---

## 👨‍🌾 Farmer Module

The Farmer module provides the following functionality:

1. Register a new farmer account.
2. Log in securely.
3. Calculate estimated carbon-credit points.
4. Calculate estimated credit amount.
5. Submit carbon-credit applications.
6. View application status.
7. Edit or delete eligible applications.
8. View payment history.
9. Update profile and bank details.

## 👨‍💼 Admin Module

The Admin module provides:

1. Admin dashboard.
2. View all applications.
3. Review pending applications.
4. Approve applications.
5. Reject applications with reasons.
6. Mark approved applications as paid.
7. Manage credit rates.
8. Search and manage farmers.
9. Activate or deactivate farmer accounts.

---

## 📋 Business Rules

- Public registration always creates a FARMER account.
- Only ADMIN users can access administrative functionality.
- Only pending applications can be reviewed.
- Only pending and unpaid applications can be deleted.
- Only approved and unpaid applications can be marked as paid.
- Each application can have at most one payment.
- Farmers can access only their own applications and payments.
- Inactive accounts cannot log in or access protected JWT APIs.

---

## 🔐 Security Implementation

AgriCarbonX uses two authentication mechanisms.

### 1. Session-Based Authentication

Used for the Thymeleaf web application.

- Spring Security form login.
- Server-side session management.
- Role-based access for `/admin/**` and `/farmer/**`.
- Website logout invalidates the session.

### 2. JWT Authentication

Used for stateless REST APIs.

Authentication flow:

1. User submits login credentials.
2. Spring Security authenticates the credentials.
3. Application generates a signed JWT.
4. Client receives the access token.
5. Client sends the token in subsequent API requests.
6. JWT filter validates signature and expiration.
7. User is reloaded from MySQL.
8. Role-based authorization is applied.

**JWT expiration:** 24 hours.

API logout requires the client to discard its token. This project does not maintain a server-side JWT blacklist.

Passwords are stored using BCrypt hashing.

---

## 🔗 REST API Documentation

**Base URL:** `http://localhost:8080`

### Authentication APIs

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/login` | Public |
| POST | `/api/auth/logout` | Authenticated |

### Farmer APIs

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/farmer/applications` | FARMER |
| POST | `/api/farmer/applications` | FARMER |
| GET | `/api/farmer/applications/{id}` | FARMER |
| PUT | `/api/farmer/applications/{id}` | FARMER |
| DELETE | `/api/farmer/applications/{id}` | FARMER |

### Admin APIs

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/admin/applications` | ADMIN |
| GET | `/api/admin/applications/{id}` | ADMIN |
| PUT | `/api/admin/applications/{id}/review` | ADMIN |
| DELETE | `/api/admin/applications/{id}` | ADMIN |

### Authorization Header

Send the JWT token using:

```http
Authorization: Bearer YOUR_JWT_TOKEN
```

### Postman Testing

Import the following collection into Postman:

`postman/AgriCarbonX.postman_collection.json`

Set the `baseUrl` variable to:

`http://localhost:8080`

Run the Admin or Farmer login request. The collection stores the returned token for subsequent API requests.

---

## ⚙️ Installation and Setup

### Prerequisites

Install the following software:

- JDK 21
- Maven 3.9 or later
- MySQL Server 8
- Eclipse IDE or Spring Tool Suite
- Postman

### Step 1: Clone the Repository

```bash
git clone https://github.com/PRShelake/AgriCarbonx.git
```

### Step 2: Import the Project

1. Open Eclipse or STS.
2. Select File → Import.
3. Choose Maven → Existing Maven Projects.
4. Select the folder containing the project `pom.xml`.
5. Click Finish.
6. Wait for Maven dependencies to resolve.
7. Right-click the project and select Maven → Update Project.

### Step 3: Create the Database

Open MySQL Workbench.

Execute:

`database/agricarbonx.sql`

Confirm that the database contains:

- users
- applications
- payments
- settings

### Step 4: Configure Environment Variables

The application does not store database passwords or JWT secrets in source control.

In PowerShell:

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "YOUR_LOCAL_MYSQL_PASSWORD"
$env:JWT_SECRET = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
```

If automatic Admin account creation is required, configure:

```powershell
$env:ADMIN_EMAIL = "admin@your-demo.local"
$env:ADMIN_PASSWORD = "A_NEW_STRONG_LOCAL_PASSWORD"
```

Configure these variables in the Eclipse Run Configuration if launching directly from the IDE.

### Step 5: Run the Application

Run the main class:

`com.agricarbonx.AgriCarbonXApplication`

Alternatively, from the Maven project directory:

```bash
mvn clean package
mvn spring-boot:run
```

### Step 6: Open the Application

Visit:

`http://localhost:8080`

---

## 🧪 Demo Accounts

The supplied SQL script contains synthetic classroom demo accounts.

| Role | Email | Password |
|---|---|---|
| Admin | admin@agricarbonx.demo | DemoAdmin@123 |
| Farmer | farmer@agricarbonx.demo | DemoFarmer@123 |

**Security warning:** These are demo credentials only. Change the demo passwords before using the application outside a local evaluation environment. Never use real Aadhaar, bank-account or payment details in the classroom database.

---

## 📁 Project Structure

```text
AgriCarbonX/
│
├── agricarbonx/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/agricarbonx/
│   │   │   │   ├── controller/
│   │   │   │   ├── api/
│   │   │   │   ├── service/
│   │   │   │   │   └── impl/
│   │   │   │   ├── repository/
│   │   │   │   ├── entity/
│   │   │   │   ├── dto/
│   │   │   │   └── config/
│   │   │   │
│   │   │   └── resources/
│   │   │       ├── templates/
│   │   │       ├── static/
│   │   │       └── application.properties
│   │   │
│   │   └── test/
│   │
│   └── pom.xml
│
├── database/
│   ├── agricarbonx.sql
│   └── migrate-bank-details-to-users.sql
│
├── docs/
├── postman/
│   └── AgriCarbonX.postman_collection.json
│
├── README.md
└── .gitignore
```

*Adjust this illustrative tree to match the actual uploaded folder structure.*

---

## 📸 Application Screenshots

Add screenshots of the actual running application in the `screenshots/` folder.

### Home Page

![AgriCarbonX Home Page](screenshots/home.png)

### Farmer Dashboard

![Farmer Dashboard](screenshots/farmer-dashboard.png)

### Carbon Credit Calculator

![Carbon Credit Calculator](screenshots/carbon-calculator.png)

### Admin Dashboard

![Admin Dashboard](screenshots/admin-dashboard.png)

### Application Management

![Application Management](screenshots/application-management.png)

*Replace these image paths with actual screenshots from the running application.*

---

## ⚠️ Current Limitations

- Contact form displays a confirmation but does not persist messages or send emails.
- Profile photo upload is not implemented.
- JWT logout does not revoke previously issued tokens.
- JWT tokens expire after 24 hours.
- Maven build and Postman tests should be executed on the target machine after configuring local environment variables.

## 🚀 Future Enhancements

- Integrate a real carbon-credit verification mechanism.
- Implement profile photo upload.
- Integrate email notifications.
- Implement payment gateway integration.
- Add detailed analytics and reporting.
- Add automated testing and deployment pipelines.

## 📦 Project Deliverables

- Java Spring Boot source code.
- MySQL database scripts.
- REST API endpoints.
- Postman collection.
- Thymeleaf frontend.
- Spring Security and JWT authentication.
- Project documentation.

---

## 👨‍💻 Developed As

**CDAC PG-DAC Java Full Stack Development Project**

**Project Name:** AgriCarbonX  
**Category:** Agriculture Information Management System  
**Backend:** Java, Spring Boot  
**Frontend:** Thymeleaf, HTML, CSS, Bootstrap  
**Database:** MySQL

---

⭐ If you find this project interesting, feel free to explore the repository and its implementation.
