# ♻️ Smart Grama Waste Tracker

> A web-based waste management system developed using **Spring Boot, Java, MySQL, Thymeleaf, HTML, CSS, JavaScript, Bootstrap, and Spring Security** to streamline complaint registration, cleaner assignment, vehicle management, and waste collection tracking.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/SpringBoot-3.x-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-8-blue)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.1-success)
![Bootstrap](https://img.shields.io/badge/Bootstrap-5-purple)
![License](https://img.shields.io/badge/License-Academic-blue)

---

# 📌 Project Overview

Smart Grama Waste Tracker is a web application designed to simplify and improve waste management processes in villages and local communities.

The system enables citizens to register waste-related complaints, administrators to assign cleaners and vehicles, and cleaners to update the status of assigned tasks with completion evidence. The platform also provides notification support and complaint tracking to improve transparency and efficiency.

---

# ✨ Features

## 👤 Citizen Module

- Secure Registration and Login
- Submit Garbage Complaints
- Upload Complaint Images
- Capture Complaint Location
- Track Complaint Status
- View Assigned Cleaner
- View Assigned Vehicle
- View Completion Photo
- Open Complaint Location in Google Maps
- Receive Complaint Notifications

---

## 👨‍💼 Admin Module

- Secure Admin Login
- Dashboard Overview
- Manage Citizens
- Manage Cleaners
- Manage Vehicles
- View All Complaints
- Assign Cleaner
- Assign Vehicle
- Update Complaint Status
- Manage Notifications

---

## 🧹 Cleaner Module

- Secure Login
- View Assigned Complaints
- Open Navigation in Google Maps
- Start Cleaning Task
- Upload Completion Image
- Mark Complaint as Completed

---

## 🚛 Vehicle Management

- Add Vehicle
- Edit Vehicle Details
- Delete Vehicle
- Assign Vehicle to Complaint

---

## 🔔 Notification System

- Complaint Submitted
- Cleaner Assigned
- Vehicle Assigned
- Complaint Completed

---

# 🛠️ Technologies Used

## Backend

- Java 17
- Spring Boot
- Spring MVC
- Spring Security
- Spring Data JPA
- Hibernate

## Frontend

- HTML5
- CSS3
- Bootstrap 5
- JavaScript
- Thymeleaf

## Database

- MySQL

## Build Tool

- Maven

## IDE

- IntelliJ IDEA

## Maps

- Google Maps
- Leaflet.js
- OpenStreetMap

---

# 📂 Project Modules

- Authentication Module
- Citizen Management
- Complaint Management
- Cleaner Management
- Vehicle Management
- Notification Management
- Dashboard Module

---

# 🔄 Application Workflow

```text
Citizen Login
      │
      ▼
Submit Complaint
      │
      ▼
Admin Reviews Complaint
      │
      ▼
Assign Cleaner
      │
      ▼
Assign Vehicle
      │
      ▼
Cleaner Starts Work
      │
      ▼
Upload Completion Image
      │
      ▼
Complaint Completed
      │
      ▼
Citizen Can Track Status
```

---

# 🏗️ System Architecture

```text
                Citizen
                   │
                   ▼
         Spring Boot Application
                   │
      ┌────────────┼────────────┐
      │            │            │
      ▼            ▼            ▼
   Admin       Cleaner      MySQL Database
```

---

# 🗄️ Database Entities

- Users
- Roles
- Complaints
- Cleaners
- Vehicles
- Notifications

---

# 📷 Screenshots

### Login Page

(Add Screenshot)

### Citizen Dashboard

(Add Screenshot)

### Admin Dashboard

(Add Screenshot)

### Complaint Registration

(Add Screenshot)

### Cleaner Dashboard

(Add Screenshot)

### Complaint Tracking

(Add Screenshot)

---

# 🔐 Security Features

- Spring Security Authentication
- Role-Based Authorization
- Password Encryption
- CSRF Protection
- Session Management
- Input Validation

---

# 💻 Installation

## Clone Repository

```bash
git clone https://github.com/RahulC67/smart-grama-waste-tracker.git
```

---

## Navigate to Project

```bash
cd smart-grama-waste-tracker
```

---

## Configure Database

Create a MySQL database.

```sql
CREATE DATABASE grama_waste_tracker;
```

Update your database credentials in:

```text
src/main/resources/application.properties
```

---

## Install Dependencies

```bash
mvn clean install
```

---

## Run Application

```bash
mvn spring-boot:run
```

or run

```text
GramaWasteTrackerApplication.java
```

---

## Open Browser

```text
http://localhost:8080
```

---

# 📋 Requirements

- Java 17 or later
- Maven
- MySQL 8+
- IntelliJ IDEA
- Git

---

# 📁 Project Structure

```text
smart-grama-waste-tracker
│
├── src
│   ├── main
│   │   ├── java
│   │   ├── resources
│   │   └── templates
│
├── uploads
├── pom.xml
├── README.md
└── .gitignore
```

---

# 👨‍💻 Project Maintainer

**Rahul Chavhan**

---

# 🏫 Institution

**Department of Computer Science and Engineering**

**RNS Institute of Technology**

Bengaluru, Karnataka, India

---

# 📚 Research Area

- Smart Waste Management
- Web Application Development
- Environmental Sustainability
- Smart Village Solutions

---

# 🚀 Future Enhancements

- Mobile Application
- SMS & Email Notifications
- GPS-Based Cleaner Tracking
- Waste Collection Analytics Dashboard
- QR Code Integration
- IoT Smart Dustbin Integration

---

# 📜 License

This project is developed for academic and educational purposes.

---

# ⭐ Conclusion

Smart Grama Waste Tracker provides a centralized digital platform for managing waste-related complaints, assigning cleaning staff, tracking complaint progress, and improving communication between citizens and local authorities. The system enhances operational efficiency, transparency, and accountability through a secure and user-friendly web interface.

---

## ⭐ If you found this project useful, please consider giving it a star.
