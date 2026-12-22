# Feedback Management System

Starter college project using Java 17, Spring Boot, Thymeleaf, and MySQL.

## Requirements
- JDK 17
- IntelliJ IDEA
- MySQL Server
- Internet connection for Maven to download dependencies

## Database
Create a MySQL database named `feedback_db`, or keep `createDatabaseIfNotExist=true` in the JDBC URL.
Default local settings are in `src/main/resources/application.properties`:
- username: root
- password: root

Change these to match your MySQL installation.

## Run
Open this folder in IntelliJ as a Maven project. Wait for Maven dependencies to download, then run `FeedbackManagementApplication`.

Open http://localhost:8080

## Important classroom-project note
This is an initial learning starter, not a secure production login system. The login page currently uses a role selector for demonstration. Before real use, implement proper account registration, password hashing, authorization, CSRF protection, and validation. Do not deploy this starter publicly with real student data before adding those protections.
