# Smart Healthcare Appointment System

A complete Spring Boot 3 based **Smart Healthcare Appointment System** that helps a hospital manage:

- Doctors (SQL – MySQL)
- Patients (SQL – MySQL)
- Appointments (SQL – MySQL) with **double-booking prevention**
- Prescriptions (NoSQL – MongoDB)
- Medical Records (NoSQL – MongoDB)

-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

The project integrates core **Spring concepts**:

- Spring Boot 3
- Spring Data JPA (MySQL) + Spring Data MongoDB
- Bean Validation
- Spring Security (Basic Auth, Role-based Authorization)
- AOP Logging
- Caching with Caffeine
- Global Exception Handling
- Unit Testing with JUnit + Mockito
- OpenAPI / Swagger documentation

-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

##  Tech Stack

- **Language:** Java 21  
- **Framework:** Spring Boot 3  
- **Build Tool:** Maven  
- **Relational DB:** MySQL (`smart_healthcare`)  
- **NoSQL DB:** MongoDB (`smart_healthcare`)  
- **Security:** Spring Security (Basic Auth, Roles)  
- **Caching:** Spring Cache + Caffeine  
- **API Docs:** Springdoc OpenAPI (Swagger UI)  
- **Testing:** JUnit 5, Mockito  

-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

## Architecture Overview

### **Relational (MySQL) – via JPA/Hibernate**
- `User`, `Role` → authentication & authorization  
- `Doctor` → doctor profile & specialty  
- `Patient` → patient profile & contact info  
- `Appointment` → appointment time, doctor, patient, status  

### **NoSQL (MongoDB)**
- `Prescription` (collection: `prescriptions`)  
  Stores medicines, doctor/patient info, notes, createdAt  
- `MedicalRecord` (collection: `medical_records`)  
  Includes diagnosis, symptoms, medications, allergies, notes, lab results  

-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

##  Roles & Permissions

Built-in roles (seeded automatically):

- `ROLE_ADMIN`  
- `ROLE_DOCTOR`  
- `ROLE_PATIENT`  

### Default users

| Role    | Username   | Password      |
|---------|------------|---------------|
| Admin   | admin      | aisha12345    |
| Doctor  | doctor1    | doctor12345   |
| Patient | patient1   | patient12345  |

Use **Basic Auth** in Postman → Authorization → Basic Auth

------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

##  Project Structure

```text
src/main/java/com/smarthealth/smart_healthcare_appointment
├── model/                # JPA entities
├── nosql/                # MongoDB documents
├── repository/           # SQL + Mongo repositories
├── service/              # Service interfaces
├── service/impl/         # Business logic
├── controller/           # REST Controllers
├── security/             # UserDetails + Auth
├── config/               # Security, Cache, OpenAPI
├── aop/                  # LoggingAspect
├── exception/            # GlobalExceptionHandler
└── bootstrap/            # DataInitializer

------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

Test classes:
src/test/java/com/smarthealth/smart_healthcare_appointment/service/impl
├── AppointmentServiceImplTest.java
├── DoctorServiceImplTest.java
├── PatientServiceImplTest.java
├── MedicalRecordServiceImplTest.java
└── PrescriptionServiceImplTest.java


-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------


How to Run the Project:

-Database Setup: -> MySQL
Create database:

CREATE DATABASE smart_healthcare
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;


Update your MySQL username/password inside:
application.yml



MongoDB
Make sure Mongo is running on: -> mongodb://localhost:27017


Build the Project:
mvn spring-boot:run

or:
java -jar target/smart-healthcare-appointment-0.0.1-SNAPSHOT.jar


API Documentation (Swagger):
http://localhost:8082/swagger-ui/index.html

-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

Security Summary:
-Admin:
1)Manage doctors
2)Manage patients
3)View all data (admin-only endpoints)

-Doctor:
1)View their appointments
2)Complete appointments
3)Create prescriptions
4)Create medical records

-Patient:
1)Book appointment
2)Cancel appointment
3)View their own prescriptions
4)View their own medical records

-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

Testing the System (Postman Guide):

Login

Use Basic Auth with:
-admin / aisha12345
-doctor1 / doctor12345
-patient1 / patient12345


-Admin Endpoints

Create Doctor:
POST /api/doctors

Create Patient:
POST /api/patients


-Patient Endpoints

Book Appointment:
POST /api/appointments

Cancel Appointment:
PUT /api/appointments/{id}/cancel


-Doctor Endpoints

View Upcoming Appointments:
GET /api/appointments/doctor/{doctorId}/upcoming

Complete Appointment:
PUT /api/appointments/{id}/complete

Create Prescription:
POST /api/prescriptions

Create Medical Record:
POST /api/records











