# MediCare Clinic Portal

A full-stack clinic appointment and patient management portfolio project.

## Technology
- Java 17
- Spring Boot 3.3
- Spring Web, Spring Data JPA, Bean Validation
- MySQL
- HTML, CSS and vanilla JavaScript
- Maven

## Features
- Create and view patient records
- Book appointments and view appointment schedules
- Update appointment status (BOOKED, COMPLETED, CANCELLED)
- Dashboard summary cards
- Search patients by name, email or phone
- Input validation and clear API error responses
- Responsive browser interface

> Portfolio/demo project: it is not a production medical-record system. Do not enter real patient or sensitive health information.

## Requirements
Install:
1. JDK 17 or newer
2. Maven 3.8+
3. MySQL 8+
4. VS Code or IntelliJ IDEA (optional)

Check installations in PowerShell:
```powershell
java -version
mvn -version
mysql --version
```

## 1. Create the database
Open MySQL Workbench and run:
```sql
CREATE DATABASE medicare_portal;
```

## 2. Configure the database
Open `src/main/resources/application.properties` and replace the username/password with your own MySQL credentials.

Default example:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/medicare_portal?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

## 3. Start the application
Open PowerShell in this project folder:
```powershell
mvn spring-boot:run
```
Wait until Spring Boot reports that the application has started, then open:
http://localhost:8080

## 4. Try the application
- Add a patient using the Patients section.
- Book an appointment for that patient.
- Change the appointment status from the schedule.
- Use the dashboard cards to see the updated totals.

## API endpoints
| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/dashboard` | Dashboard totals |
| GET | `/api/patients` | List/search patients |
| POST | `/api/patients` | Add a patient |
| GET | `/api/appointments` | List appointments |
| POST | `/api/appointments` | Book appointment |
| PATCH | `/api/appointments/{id}/status` | Change appointment status |

Example patient JSON:
```json
{
  "fullName": "Ada Okafor",
  "email": "ada@example.com",
  "phone": "08012345678",
  "dateOfBirth": "1998-04-12"
}
```

Example appointment JSON:
```json
{
  "patientId": 1,
  "doctorName": "Dr. James",
  "appointmentDate": "2026-12-10T10:30:00",
  "reason": "General consultation"
}
```

## Push to GitHub
Create an empty GitHub repository, then run:
```powershell
git init
git add .
git commit -m "Build MediCare clinic portal with Spring Boot"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/medicare-clinic-portal.git
git push -u origin main
```

Do not commit database passwords or real patient information.
