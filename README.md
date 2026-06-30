# Smart Grama Waste Tracker

Spring Boot + Thymeleaf + MySQL + Spring Security project with 3 portals: Citizen, BBMP Admin, Cleaner.

## Setup

1. Create MySQL database:
   ```sql
   CREATE DATABASE grama_waste;
   ```
2. Update `src/main/resources/application.properties` with your MySQL username/password (defaults: root/root).
3. Run:
   ```
   mvn spring-boot:run
   ```
4. Visit: http://localhost:8080

## Default Admin Login
- Email: admin@grama.gov.in
- Password: admin123

## Flow
Landing Page -> Citizen / Admin / Cleaner -> Register or Login -> Role Dashboard

## Modules
- Citizen: Register, Login, Raise Complaint (with photo + GPS pin via Leaflet map), Track Complaint, Notifications, Profile
- Admin: Dashboard, Manage Users, Manage Vehicles, Manage Reports (assign cleaner+vehicle), Analytics (Chart.js)
- Cleaner: Dashboard, View Assigned Tasks, Google Maps Navigation, Update Status (In Progress -> Completed with photo upload)

## Tech Stack
- Spring Boot 3.2, Spring Security (role-based), Spring Data JPA, MySQL, Thymeleaf, Bootstrap 5, Leaflet.js (map), Chart.js (analytics)
