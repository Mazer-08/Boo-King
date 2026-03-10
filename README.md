# BookMyShow Clone - Microservices Ticket Booking System

A full-stack, distributed ticket booking application built to demonstrate a microservices architecture using Java 17, Spring Boot 3, Spring Cloud, React, PostgreSQL, and Kafka.

## 🏗️ Architecture Overview

The system is designed as a collection of modular microservices that communicate with each other over REST and event-driven architectures. 

### Core Components:
1. **Frontend (React + Vite)**: A responsive and dynamic user interface utilizing Redux Toolkit for state management.
2. **API Gateway (`8080`)**: The centralized entry point for all frontend requests. It handles robust cross-cutting concerns like global CORS configurations, **JWT Authentication verification**, and intelligent request routing to down-stream services.
3. **User Service (`8081`)**: Manages user registration, login, profile management, and JWT token issuance. Backed by PostgreSQL (`userdb`).
4. **Movie Service (`8082`)**: Handles movie catalogs, theatre details, and show-seat availability mapping. Backed by PostgreSQL (`moviedb`).
5. **Booking Service (`8083`)**: Orchestrates the core logic of reserving and purchasing tickets. It uses **distributed locks** to guarantee seat locking semantics (concurrency control) and handles payment processing emulation. Backed by PostgreSQL (`bookingdb`).
6. **Notification Service (`8084`)**: Receives asynchronous events via **Kafka messaging** to send out booking confirmations, OTPs, and alerts to users.

---

## 🚀 Setup & Installation

### Prerequisites
Make sure you have the following installed on your machine:
- **Java 17** (e.g., Eclipse Adoptium JDK)
- **Maven** (Apache Maven 3.9+)
- **Node.js** (v18+ recommended)
- **PostgreSQL** (Running on default port `5432`)
- **Docker** (Recommended for running Kafka / Redis easily)

### 1. Database Configuration
Before starting the services, ensure your local PostgreSQL server is running. The default postgres password used in the start script is `root`.

Create the following databases manually in PostgreSQL:
```sql
CREATE DATABASE userdb;
CREATE DATABASE moviedb;
CREATE DATABASE bookingdb;
```

### 2. Infrastructure Setup (Kafka & Redis)
*Note: Make sure your Kafka (for messaging) and Redis (for distributed locks/caching) containers or services are up and running.*

### 3. Starting the Backend Services
We have provided a unified PowerShell script to start the API Gateway and all microservices concurrently. 

From the root `bookmyshow` directory, open PowerShell and run:
```powershell
.\start-all.ps1
```

**What this does:**
- Validates your Java and Maven paths.
- Starts `user-service`, `movie-service`, `booking-service`, `notification-service`, and `api-gateway` in isolated PowerShell windows.
- Wait approximately 30-40 seconds for all Spring Boot instances to initialize.

### 4. Starting the Frontend
Open a new terminal session, navigate to the frontend directory, and start the development server:

```bash
cd frontend
npm install
npm run dev
```
Navigate to **`http://localhost:5173`** in your browser to access the BookMyShow App!

---

## 🚦 Endpoints & Ports

| Service | Port | Base Path / Purpose |
|---------|:---:|:---|
| **API Gateway** | `8080` | Primary Entry (e.g., `http://localhost:8080/users/...`) |
| **User Service** | `8081` | Authentication, Users |
| **Movie Service** | `8082` | Theatres, Movies, Shows |
| **Booking Service** | `8083` | Seat Locking, Checkout, Payments |
| **Notification Service** | `8084` | Email/SMS Workers (Kafka Listeners) |
| **Frontend UI** | `5173` | React Application |

## 🛡️ Key Features Implemented

* **Microservices Orchestration**: Fully independent deployable services connected logically via an API Gateway configuration.
* **Security**: JWT-Auth filter explicitly integrated at the Gateway layer, rejecting invalid requests before they even touch downstream microservices.
* **Concurrency Handling**: Implemented distributed locks to prevent split-brain issues or race conditions when multiple users try locking the same seat during high-traffic shows.
* **Event-Driven Architecture**: Decoupled the Booking Service from the Notification Service leveraging Kafka, ensuring fast checkouts and eventual consistency for communications.
