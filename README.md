# SmartBank - Backend (Spring Boot 3)

### Technology Stack
* Java 17
* Spring Boot 3
* MySQL Connector/J
* Spring Data JPA
* Spring Security with JWT (jjwt 0.11.5)
* Lombok
* Bean Validation

### How to Run
1. Ensure MySQL is running on `localhost:3306` with database `smartbank_db`.
2. Configure credentials in `src/main/resources/application.properties`.
3. Execute:
   ```bash
   mvn clean package
   mvn spring-boot:run
   ```
4. Default Admin credentials:
   - Email: `admin@smartbank.com`
   - Password: `Admin@123`
