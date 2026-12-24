# Student and lesson API instructions

- Java 8, Spring Boot 2.1 and JUnit 4. Run `mvn clean verify` with JDK 8; the managed Lombok version does not work on current JDKs.
- Tests use embedded H2 with `create-drop`. Do not connect them to a MySQL server or to the database file under `src/main/resources/data`.
- Upgrade `springfox-swagger2` and `springfox-swagger-ui` together, then check that `/student-lesson/swagger-ui.html` lists the endpoints.
- Cover enrollment changes in `EnrollmentApiTest`: unenrolling must keep the students that were not named.
