# 🏥 Hospital Management System

## 📌 Project Overview

The **Hospital Management System** is a web-based application developed using Java and Spring Boot to simplify and manage hospital-related operations. It provides a structured way to manage patient information and perform essential patient management operations.

The project follows a layered architecture to separate business logic, data access, and API handling, making the application easier to maintain, understand, and extend.

## 🎯 Objectives

* To simplify patient information management.
* To perform CRUD operations on patient records.
* To provide REST APIs for managing hospital data.
* To store and retrieve patient information using a MySQL database.
* To build a maintainable backend application using Spring Boot and Spring Data JPA.

## 🛠️ Technologies Used

| Technology      | Purpose                                       |
| --------------- | --------------------------------------------- |
| Java            | Backend programming                           |
| Spring Boot     | Application development                       |
| Spring Data JPA | Database interaction                          |
| Hibernate       | Object-relational mapping (ORM)               |
| MySQL           | Database management                           |
| Maven           | Dependency management and build automation    |
| REST API        | Communication between clients and the backend |
| Postman         | API testing                                   |
| Bean Validation | Input validation                              |

## ✨ Features

* **Patient Management:** Manage patient information.
* **Create Patient:** Add new patient records.
* **View Patients:** Retrieve patient details.
* **Update Patient:** Modify existing patient information.
* **Delete Patient:** Remove patient records.
* **Database Integration:** Store and manage data using MySQL.
* **Input Validation:** Validate incoming patient data.
* **RESTful APIs:** Expose endpoints for patient management.
* **Layered Architecture:** Separate controller, service, repository, and entity responsibilities.

*Note: The features listed above describe the intended functionality. Adjust them if any feature has not yet been implemented in your current version.*

## 🏗️ Project Architecture

The application follows a layered architecture:

```text
Hospital Management System
          |
          v
      Controller
          |
          v
       Service
          |
          v
      Repository
          |
          v
      MySQL Database
```

### Layer Responsibilities

* **Controller Layer:** Handles HTTP requests and sends responses to clients.
* **Service Layer:** Contains business logic and manages application operations.
* **Repository Layer:** Communicates with the database using Spring Data JPA.
* **Entity Layer:** Represents database tables as Java objects.
* **DTO Layer:** Transfers patient data between the client and application without exposing the entity directly.
* **Database Layer:** Stores patient information in MySQL.

## 📂 Project Structure

```text
hospitalmanagement/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── [your package]/
│   │   │       ├── controller/
│   │   │       ├── service/
│   │   │       ├── repository/
│   │   │       ├── entity/
│   │   │       ├── dto/
│   │   │       └── HospitalManagementApplication.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
├── pom.xml
└── README.md
```

*The folder names above are illustrative. Update them to match your actual project structure.*

## ⚙️ Prerequisites

Make sure you have installed:

* Java Development Kit (JDK)
* Maven
* MySQL Server
* IntelliJ IDEA or another Java IDE
* Postman (for API testing)

## 🚀 Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/AakashGaikwad27/hospital-management-system.git
```

### 2. Open the Project

Open the cloned project in IntelliJ IDEA or your preferred Java IDE.

### 3. Create the MySQL Database

Open MySQL and execute:

```sql
CREATE DATABASE hospitalmanagement;
```

Use the database name configured in your application if it differs from the example above.

### 4. Configure Database Connection

Update your `src/main/resources/application.properties` file:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/hospitalmanagement
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Replace the username and password with your local MySQL credentials. Make sure the MySQL database name matches your configuration.

**Security tip:** Never commit real database passwords or other credentials to GitHub.

### 5. Run the Application

Using Maven:

```bash
mvn spring-boot:run
```

Alternatively, run the `HospitalManagementApplication.java` main class from your IDE.

Once the application starts successfully, access its REST APIs through Postman or another API client using the configured server port.

## 🧪 API Testing

You can test the patient management endpoints using Postman.

Typical REST operations include:

| Operation         | HTTP Method | Purpose                     |
| ----------------- | ----------- | --------------------------- |
| Create Patient    | POST        | Add a patient               |
| Get All Patients  | GET         | Retrieve all patients       |
| Get Patient by ID | GET         | Retrieve a specific patient |
| Update Patient    | PUT         | Update patient details      |
| Delete Patient    | DELETE      | Delete a patient            |

The actual endpoint paths depend on your controller mappings.

## 📚 Learning Outcomes

Through this project, I gained practical experience in:

* Developing backend applications using Java and Spring Boot.
* Designing RESTful APIs.
* Implementing CRUD operations.
* Integrating MySQL with Spring Data JPA and Hibernate.
* Understanding layered application architecture.
* Validating incoming request data.
* Testing APIs using Postman.
* Managing source code using Git and GitHub.

## 🔮 Future Enhancements

Potential improvements include:

* Doctor management.
* Appointment scheduling.
* Patient medical history.
* Billing and payment management.
* Authentication and role-based authorization.
* Hospital dashboard and reporting.
* Improved exception handling and API documentation.

## 👨‍💻 Author

**Aakash Gaikwad**

Java | Spring Boot | MySQL | REST APIs

GitHub: [AakashGaikwad27](https://github.com/AakashGaikwad27)

---

⭐ If you find this project useful, consider giving the repository a star!
