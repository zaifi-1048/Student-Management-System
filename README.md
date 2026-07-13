# Student Management System

A desktop Student Management System built with **Java Swing** and **SQLite**,
featuring student records, course management, and enrollment/grade tracking.

## Features

- **Students** — add, edit, delete, and search student records (roll no,
  name, email, phone, department, enrollment date)
- **Courses** — add, edit, delete courses with course code, name, and credit
  hours
- **Enrollment & Grades** — enroll students into courses per semester and
  assign/update letter grades
- Data is persisted locally in a single SQLite file (`student_management.db`)
  created automatically on first run — no server or manual setup needed
- Referential integrity via foreign keys (deleting a student/course cleans
  up related enrollments)

## Tech Stack

- Java 17+ (Swing for UI)
- SQLite via the [sqlite-jdbc](https://github.com/xerial/sqlite-jdbc) driver
- Maven for build/dependency management
- Plain JDBC with a DAO pattern (no ORM) — good for demonstrating raw SQL skills

## Project Structure

```
student-management-system/
├── pom.xml
├── src/main/java/com/huzaifa/sms/
│   ├── Main.java                 # application entry point
│   ├── db/DatabaseManager.java   # connection + schema setup
│   ├── model/                    # Student, Course, Enrollment POJOs
│   ├── dao/                      # StudentDAO, CourseDAO, EnrollmentDAO (SQL layer)
│   └── ui/                       # MainFrame + Swing panels (Student/Course/Enrollment)
```

## How to Run

### Option 1: Maven (recommended)

Requires JDK 17+ and Maven installed.

```bash
cd student-management-system
mvn clean package
java -jar target/student-management-system.jar
```

The `mvn package` step downloads the SQLite JDBC driver and bundles it into
one runnable "fat jar" via the shade plugin, so the final jar has no
external dependencies at runtime.

### Option 2: No Maven (manual)

1. Download the SQLite JDBC driver jar (e.g. `sqlite-jdbc-3.46.1.3.jar`) from
   [Maven Central](https://mvnrepository.com/artifact/org.xerial/sqlite-jdbc).
2. Compile:
   ```bash
   javac -d out -cp sqlite-jdbc-3.46.1.3.jar $(find src -name "*.java")
   ```
3. Run:
   ```bash
   java -cp "out:sqlite-jdbc-3.46.1.3.jar" com.huzaifa.sms.Main
   ```
   (on Windows use `;` instead of `:` in the classpath)

### Option 3: IntelliJ IDEA / Eclipse

Open the folder as a Maven project — the IDE will resolve the `sqlite-jdbc`
dependency automatically. Run `Main.java`.

## Database

On first launch, `student_management.db` is created in the working
directory with three tables: `students`, `courses`, and `enrollments`
(a join table with `student_id`, `course_id`, `semester`, `grade`). No
manual schema setup is required.

## Possible Extensions

- Export student/grade reports to PDF or CSV
- GPA calculation per student based on credit hours + grades
- Login/authentication for admin vs. read-only staff accounts
- Attendance tracking module
