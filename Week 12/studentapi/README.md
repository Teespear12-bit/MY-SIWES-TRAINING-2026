# AETSS — Student Management System (`studentapi`)

A full-stack Student Management System built with **Java 21**, **Spring Boot 4.1.2**, **Spring Data JPA**, **MySQL 8.0**, **Thymeleaf**, **HTML/CSS**, and **Vanilla JavaScript**.

I built this project to handle everyday academic administration in one clean web interface: managing students, departments, and courses, registering students for courses, and checking real-time enrollment stats on a dashboard.


## Table of Contents

- [What the App Can Do](#what-the-app-can-do)
- [Tech Stack](#tech-stack)
- [Project Structure (File-by-File Guide)](#project-structure-file-by-file-guide)
- [How the Controllers & Layers Work](#how-the-controllers--layers-work)
- [User Walkthrough (How Every Page & Flow Works)](#user-walkthrough-how-every-page--flow-works)
- [How to Run This Locally](#how-to-run-this-locally)
- [Known Limitations & Future Improvements](#known-limitations--future-improvements)



## What the App Can Do

- **Analytics Dashboard (`/AETSS/dashboard`)**
  - Shows total student enrollment, level breakdowns (`100LVL`–`500LVL`), the 5 most recently added students, departments ranked by student count, and the most popular courses.
- **Student Management (`/AETSS/studentMG`)**
  - Add, view, search, edit, and delete student records.
  - Supports both server-side search (by Student ID, First/Last Name, or Department ID) and instant client-side search + level filtering on the full student table.
  - Validates form inputs (`@Valid`) and prevents duplicate emails with clear error alerts.
- **Course Registration (`/AETSS/studentMG/students/register-course-page`)**
  - Look up any student by their Student ID, see all courses they are currently registered for, enroll them in new courses (blocking duplicates), or remove an existing course with confirmation.
- **Department & Course Management (`/AETSS/departments`, `/AETSS/courses`)**
  - Full CRUD workflows for departments and courses, with foreign-key protection that stops you from deleting a department or course that still has students enrolled.


## Tech Stack

- **Backend:** Java 21, Spring Boot 4.1.2 (Spring Web MVC, Spring Data JPA, Spring Validation)
- **Frontend:** Thymeleaf, HTML5, CSS3, Vanilla JavaScript
- **Database:** MySQL 8.0
- **Build & Testing:** Maven Wrapper (`mvnw`), JUnit 5, Mockito



## Project Structure (File-by-File Guide)

If you are opening this repo for the first time, here is what each file and folder does:

```text
studentapi/
├── database/
│   └── schema.sql                          # Exported MySQL DDL for departments, students, courses & students_course
├── docs/
│   └── screenshots/                        # Browser screenshots embedded in this README
├── src/main/java/com/student/studentapi/
│   ├── StudentapiApplication.java          # Entry point that starts the Spring Boot server
│   ├── controller/
│   │   ├── StudentViewController.java      # Routes & handlers for Home, Dashboard, Student CRUD, Search, and Course Registration
│   │   └── CourseDepartmentController.java # Routes & handlers for Department and Course CRUD + enrolled student rosters
│   ├── dto/
│   │   ├── CreateStudentRequest.java       # Form-backing DTO with validation rules (@NotBlank, @Email, @NotNull)
│   │   └── StudentResponse.java            # Clean read-only DTO passed to Thymeleaf views
│   ├── execption/
│   │   ├── DuplicateEmail.java             # Thrown when creating/updating a student with an email already in use
│   │   ├── StudentNotFound.java            # Thrown when a requested Student ID does not exist
│   │   └── GlobalExceptionHandler.java     # Catches unhandled exceptions and redirects cleanly with flash alerts
│   ├── model/
│   │   ├── Student.java                    # JPA entity mapped to `students`
│   │   ├── Department.java                 # JPA entity mapped to `departments`
│   │   ├── Course.java                     # JPA entity mapped to `courses`
│   │   └── StudentCourse.java              # JPA entity mapped to the `students_course` join table
│   ├── repository/
│   │   ├── StudentRepository.java          # JPA queries for student lookup, name/department search & email checks
│   │   ├── DepartmentRepository.java       # JPA & native SQL queries for department stats and enrollments
│   │   └── CourseRepository.java           # JPA & native SQL queries for courses and student course registrations
│   └── service/
│       └── StudentService.java             # Core student business logic, validation checks, and Entity <-> DTO mapping
├── src/main/resources/
│   ├── application.properties              # Server port (8080), MySQL datasource config & Hibernate validate mode
│   ├── static/
│   │   ├── css/                            # Custom stylesheets per page (home, dashboard, forms, tables, fragments)
│   │   └── js/                             # Client-side live table search/level filter & delete confirmations
│   └── templates/                          # Thymeleaf HTML templates + shared navbar/footer fragments
└── src/test/java/com/student/studentapi/
    ├── service/
    │   └── StudentServiceTest.java         # 10 Mockito unit tests covering StudentService business rules
    └── StudentapiApplicationTests.java     # Context load & Hibernate schema validation test
```


## How the Controllers & Layers Work

The backend follows a clean **Controller -> Service -> Repository -> MySQL** flow:

1. **`StudentViewController.java` (`/AETSS/...`)**
   - Manages the landing page (`/AETSS`), analytics dashboard (`/AETSS/dashboard`), operations hub (`/AETSS/studentMG`), student CRUD routes, search page, and course registration routes.
   - Binds HTML forms to `CreateStudentRequest`, runs `@Valid` checks, catches `DuplicateEmail` or `StudentNotFound` exceptions, and uses `RedirectAttributes` (`successMessage` / `errorMessage`) so feedback survives redirects cleanly.
   - Delegates student business logic to `StudentService` and uses `DepartmentRepository` / `CourseRepository` for dropdowns and enrollment actions.
2. **`CourseDepartmentController.java` (`/AETSS/departments` & `/AETSS/courses`)**
   - Handles creating, listing, viewing details/rosters, editing, and deleting departments and courses.
   - Before deleting a department or course, it checks if any students are still linked to it—if so, it blocks the deletion and shows a clear warning message instead of crashing with a MySQL foreign-key error.
3. **`StudentService.java` & DTOs (`dto/`)**
   - Keeps database entities separate from web forms. Incoming form data arrives as `CreateStudentRequest`, gets validated and saved as a `Student` entity, and returns to the UI as a `StudentResponse`.
4. **Repositories (`repository/`) & Native SQL**
   - Standard CRUD and lookups use Spring Data JPA derived queries (like `existsByEmail`, `findByDepartmentId`, and `findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase`).
   - Multi-table aggregations (like top departments by student count, most registered courses, and a student's registered course list) use native SQL joins against `students_course`.



## User Walkthrough (How Every Page & Flow Works)

Even before running the app, here is how everything flows once you start clicking around from the navbar or the **Student MG** menu:

### 1. Home Page (`/AETSS`) & Dashboard (`/AETSS/dashboard`)
- **Home Page:** Welcomes you to *A.E.T Sensational School (AETSS)* with a **"Register Now"** button that takes you straight to the Add Student form.
- **Dashboard:** Gives you a quick snapshot of the whole school—total student count, breakdown cards for `100LVL` through `500LVL`, the 5 newest students added, a **Quick Actions** box, and side-by-side **Academic Overview** tables ranking the top departments and most registered courses.

### 2. The Student Operations Menu (`/AETSS/studentMG`)
Clicking **Student MG** in the top navbar opens a central hub with 6 straight-to-the-point options:

- **`=> Add Student` (`/AETSS/studentMG/students/new`)**
  - Fill in First Name, Last Name, Email, Level (`100LVL`–`500LVL`), and pick a Department from a dropdown pulled straight from the `departments` table.
  - When you hit submit, it checks that no field is blank and that nobody else is already using that email before saving and sending you to the student list.
- **`=> View Students` (`/AETSS/studentMG/students`)**
  - Shows all students in one table with **View**(whih shows students details), **Edit**(edit students), and **Delete** buttons on every row.
  - Right above the table, there is a live JavaScript search bar and level dropdown that filter the rows as you type—no page reload needed.
- **`=> Search Student` (`/AETSS/studentMG/students/search`)**
  - Lets you look up records in three different ways from one screen:
    1. **By Student ID:** Finds that exact student and opens their profile page (`/AETSS/studentMG/students/{id}`).In the operation menu when you click on search student, a page comes up which askes for a students Id, click search and it shows the students details
    2. **By Name:** Matches partial first or last names (case-insensitive) and shows all matching rows.
    3. **By Department ID:** Pulls up every student in that department.
- **`=> Register Course` (`/AETSS/studentMG/students/register-course-page`)**
  - **Step 1 (ID Lookup):** Since you register courses for a specific person,In the opertion menu when you click register courses this screen first asks you to type in a **Student ID** (for example, `26023001`).
  - **Step 2 (Course Management Page):** Entering a valid ID takes you to `/AETSS/studentMG/students/{id}/register-course`, where you see the student's info at the top, a dropdown of available courses to add, and a table of their current courses with a **Remove** button next to each one. *(You can also jump here directly from any student's profile page using the **Register Courses** button.)*
- **`=> Update/Edit Student` (`/AETSS/studentMG/students/edit-page`)**
  - **Step 1 (ID Lookup):** When you click update from the menu it asks for the **Student ID** of whoever you want to update.
  - **Step 2 (Pre-Filled Edit Form):** Submitting a valid ID opens `/AETSS/studentMG/students/edit/{id}` with their current details already loaded into the inputs so you only edit what changed. *(You can also click **Edit** straight from the View Students table.)*
- **`=> Remove Student` (`/AETSS/studentMG/students/delete-page`)**
  - Asks for a **Student ID**, pops up a confirmation prompt so you don't delete someone by accident, and removes the record—or flashes a clean error message if that ID doesn't exist.

### 3. Departments (`/AETSS/departments`) & Courses (`/AETSS/courses`)
- Both tabs work the exact same way: a searchable table of every department or course, a **Create** button at the top right, **Details** to see which students are enrolled in it, **Edit** to update its info, and **Delete** with confirmation.


## How to Run This Locally

### 1. What to install
- **Java JDK 21** or newer
- **MySQL Server 8.0+**
- **Git**

### 2. Clone the Repository(using this command)
git clone https://github.com/Teespear12-bit/MY-SIWES-TRAINING-2026.git
cd "MY-SIWES-TRAINING-2026/Week 12/studentapi"

### 3. Create the MySQL Database & Import Schema
Because `application.properties` uses `spring.jpa.hibernate.ddl-auto=validate`, Hibernate checks that the tables exist before starting the server.

1. Open **MySQL Workbench** or the MySQL CLI and create the database:
   ```sql
   CREATE DATABASE IF NOT EXISTS student_management;
   USE student_management;
   ```
2. Import [`database/schema.sql`](database/schema.sql) to create `departments`, `students`, `courses`, and `students_course`:
   - **MySQL Workbench:** Open `database/schema.sql` with `student_management` selected and click Execute.
   - **PowerShell:**
     ```powershell
     Get-Content .\database\schema.sql | mysql -u root -p student_management
     ```

### 4. Set Environment Variables & Start the App
Database credentials are read from environment variables so no passwords are stored in Git.

**Windows (PowerShell):**
```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/student_management"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password" #Enter your password

.\mvnw.cmd spring-boot:run
```

### 5. Open in Your Browser
- **Home Page:** `http://localhost:8080/AETSS`
- **Dashboard:** `http://localhost:8080/AETSS/dashboard`
- **Student Operations Menu:** `http://localhost:8080/AETSS/studentMG`





## Known Limitations & Future Improvements

- **No Login or User Roles Yet:** Right now, anyone who opens the app can access all `/AETSS` pages without logging in. Adding Spring Security with separate Admin and Student accounts is the next big thing I want to build. 
- **All Students Load at Once on the Directory Page:** The search bar and level filter on the View Students page work using JavaScript on whatever rows are already loaded in the browser. That feels fast right now, but if the school had thousands of students, adding proper backend pagination would handle the load much better.
