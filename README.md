# SkyBook – Airline Reservation System

A full-stack Airline Reservation System built using Java, Spring Boot, MySQL, HTML, CSS and JavaScript. SkyBook allows users to search flights, book tickets, manage reservations and simulate payments. Administrators can manage flights, users and bookings.

## Features

### User Features
- User registration and login.
- Session-based login management.
- Search and view available flights.
- Book flights and enter passenger details.
- View personal booking history.
- Cancel bookings.
- View payment history.
- Logout functionality.

### Administrator Features
- Administrator role-based access.
- View all registered users.
- View all bookings.
- Add new flights.
- View, edit and delete flights.
- Manage flight information and seat availability.

## Technology Stack

| Component | Technology |
|---|---|
| Backend | Java, Spring Boot |
| Database | MySQL |
| Frontend | HTML, CSS, JavaScript |
| ORM | Spring Data JPA, Hibernate |
| Build Tool | Maven |
| Password Security | BCrypt |
| Development IDE | Visual Studio Code |
| API Testing | Postman |

## Project Structure

```text
airline-reservation/
├── src/
│   └── main/
│       ├── java/com/airline/reservation/
│       │   ├── config/
│       │   ├── controller/
│       │   ├── entity/
│       │   ├── repository/
│       │   └── service/
│       └── resources/
│           ├── static/
│           │   ├── css/
│           │   └── js/
│           ├── templates/
│           └── application.properties
├── pom.xml
└── README.md
```

## Installation and Setup

### 1. Clone the repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
cd airline-reservation
```

### 2. Configure MySQL

Create a database:

```sql
CREATE DATABASE airline_reservation;
```

Update your database username and password in `application.properties`.

Do not upload real database passwords or secrets to GitHub.

### 3. Run the application

Make sure Java 21 and MySQL are installed and running.

On Windows:

```powershell
.\mvnw.cmd clean compile
.\mvnw.cmd spring-boot:run
```

### 4. Open the application

```text
http://localhost:8081/
```

## Main API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/users/register | Register user |
| POST | /api/users/login | User login |
| GET | /api/users/me | Current user |
| POST | /api/users/logout | Logout |
| GET | /api/users | View users (admin) |
| GET | /api/flights | View flights |
| POST | /api/flights | Add flight (admin) |
| PUT | /api/flights/{id} | Update flight (admin) |
| DELETE | /api/flights/{id} | Delete flight (admin) |
| POST | /api/bookings | Create booking |
| GET | /api/bookings | View all bookings (admin) |
| GET | /api/payments/booking/{bookingId} | Payment history |

## Payment Information

The application implements simulated payment processing for demonstration purposes. It does not process real financial transactions or connect to a live payment gateway.

## Testing

The following workflows have been tested:
- User registration and login.
- Administrator login.
- Flight search and management.
- Booking and passenger details.
- Payment simulation.
- Booking history and cancellation.
- Admin user and booking management.

## Future Enhancements

- Integration with a real payment gateway.
- Email ticket confirmation.
- PDF ticket generation.
- Advanced Spring Security configuration.
- Deployment to a cloud platform.
- Flight status notifications.

## Author

**Gori Biswas**

B.Tech – Computer Science and Engineering

Project: SkyBook – Airline Reservation System
