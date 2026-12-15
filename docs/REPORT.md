# Report

## Role enforcement

- Each user has one role, stored in the database: Admin, Faculty or Student.
- After login, each role is sent to its own home page, which shows only the pages of that role.
- The role is also checked in every database method (`UserSession.require`), so a page opened in
  some other way still cannot read or change anything it should not.
- `UserSession` holds the id, username and role of the logged-in user. It is cleared on log out
  and after 15 minutes without activity.

## Maintenance mode

- The setting is stored in the `maintenance_settings` table. Only an admin can change it.
- While it is on, students and faculty see a red banner. They can open every page, but
  registering, dropping, saving grades and changing a password are refused with a message.
- The setting is checked again on every save, so it also applies to people who were already
  logged in.
- Admins keep full access.

## Passwords

- Passwords are stored as BCrypt hashes with a random salt, never as plain text.
- A new password needs at least 8 characters, with a letter and a number.
- Five wrong passwords in a row lock the account for 10 minutes.

## Grades

- There are four marks: quiz, midterm, end-semester and assignment. Together they add up to at
  most 100.
- A mark that has not been entered stays blank. The total and letter grade appear once all four
  marks are in.

| Total | Grade |
| --- | --- |
| 90 and above | A |
| 80 to 89 | B |
| 70 to 79 | C |
| 60 to 69 | D |
| Below 60 | F |

## Registration rules

A student can register for a course only if:

- they are not already registered for it
- they have fewer than 5 courses
- the course has a free seat
- its class timings do not overlap with their other courses

A course can be dropped until its final grade has been given.

## Program flow

```mermaid
flowchart TD
    Start([Start]) --> Login[Login page]
    Login --> Check{Username and<br/>password correct?}
    Check -- No --> Login
    Check -- Yes --> Role{Role?}
    Role -- Admin --> A[Admin home page]
    Role -- Faculty --> F[Faculty home page]
    Role -- Student --> S[Student home page]

    A --> A1[Maintenance]
    A --> A2[Add and manage users]
    A --> A3[Section allotment]
    A --> A4[Add and manage courses]
    A --> A5[Class timings]

    F --> F1[My courses]
    F --> F2[Class stats]
    F --> F3[Add grades]

    S --> S1[Time table]
    S --> S2[Course catalog]
    S --> S3[Register for courses]
    S --> S4[My courses]
    S --> S5[Grades]
```

Every page has a menu that leads to the other pages of that role, and a Log Out button that goes
back to the login page.

### Registering for a course

```mermaid
flowchart TD
    R[Press Register] --> M{Under<br/>maintenance?}
    M -- Yes --> No[Show the reason]
    M -- No --> D{Already<br/>registered?}
    D -- Yes --> No
    D -- No --> L{Already has<br/>5 courses?}
    L -- Yes --> No
    L -- No --> C{Seat free?}
    C -- No --> No
    C -- Yes --> T{Timings<br/>overlap?}
    T -- Yes --> No
    T -- No --> OK[Save and update the seat count]
```

## Use cases

| Student | Faculty | Admin |
| --- | --- | --- |
| Log in and log out | Log in and log out | Log in and log out |
| View the course catalog | View assigned courses | Add, edit and delete users |
| Register for a course | Add and update grades | Reset a password |
| Drop a course | View class statistics | Add, edit and delete courses |
| View the time table | Change password | Assign faculty to a course |
| View grades | | Set class timings |
| Change password | | Turn maintenance mode on or off |

## Database

```mermaid
erDiagram
    users_auth ||--o| students : "logs in as"
    users_auth ||--o| faculty : "logs in as"
    faculty |o--o{ courses : teaches
    courses ||--o{ courses_schedule : "meets at"
    students ||--o{ enrollments : has
    courses ||--o{ enrollments : has
    students ||--o{ grades : receives
    courses ||--o{ grades : "graded in"
```

### users_auth

| Column | Type | Constraints | Description |
| --- | --- | --- | --- |
| id | INT | PK, AUTO_INCREMENT | Unique user ID |
| username | VARCHAR(50) | UNIQUE, NOT NULL | Login username |
| password_hash | VARCHAR(255) | NOT NULL | BCrypt hash of the password |
| role | ENUM('Admin','Faculty','Student') | NOT NULL | User role |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Account creation time |
| failed_attempts | INT | NOT NULL, DEFAULT 0 | Wrong passwords in a row |
| locked_until | TIMESTAMP | NULL | When a locked account opens again |

### students

| Column | Type | Constraints | Description |
| --- | --- | --- | --- |
| student_id | INT | PK, AUTO_INCREMENT | Unique student record |
| roll_no | VARCHAR(20) | UNIQUE, NOT NULL | University roll number |
| name | VARCHAR(100) | NOT NULL | Student name |
| program | VARCHAR(50) | NOT NULL | Academic program, such as B.Tech |
| year | INT | NOT NULL | Current academic year |
| email | VARCHAR(100) | NULL | Contact |
| phone | VARCHAR(15) | NULL | Contact |
| user_id | INT | FK → users_auth(id), ON DELETE CASCADE | Login of this student |

### faculty

| Column | Type | Constraints | Description |
| --- | --- | --- | --- |
| faculty_id | INT | PK, AUTO_INCREMENT | Unique faculty record |
| emp_id | VARCHAR(20) | UNIQUE, NOT NULL | Employee ID |
| name | VARCHAR(100) | NOT NULL | Faculty name |
| department | VARCHAR(100) | NULL | Department |
| email | VARCHAR(100) | NULL | Contact |
| phone | VARCHAR(15) | NULL | Contact |
| user_id | INT | FK → users_auth(id), ON DELETE CASCADE | Login of this faculty member |

### courses

| Column | Type | Constraints | Description |
| --- | --- | --- | --- |
| course_id | INT | PK, AUTO_INCREMENT | Unique course record |
| course_code | VARCHAR(20) | UNIQUE, NOT NULL | Code, such as CSE101 |
| course_name | VARCHAR(100) | NOT NULL | Course name |
| credits | INT | NOT NULL | Credits |
| faculty_id | INT | FK → faculty(faculty_id), ON DELETE SET NULL | Who teaches it |
| capacity | INT | DEFAULT 60 | Number of seats |
| enrolled | INT | DEFAULT 0 | Seats taken, counted from `enrollments` |

### courses_schedule

| Column | Type | Constraints | Description |
| --- | --- | --- | --- |
| schedule_id | INT | PK, AUTO_INCREMENT | Unique class timing |
| course_id | INT | FK → courses(course_id), NOT NULL | Course |
| day | VARCHAR(20) | NOT NULL | Day of the week |
| start_time | TIME | NOT NULL | Start |
| end_time | TIME | NOT NULL | End |
| room | VARCHAR(50) | NULL | Room |

### enrollments

| Column | Type | Constraints | Description |
| --- | --- | --- | --- |
| enrollment_id | INT | PK, AUTO_INCREMENT | Unique enrollment |
| student_id | INT | FK → students(student_id), ON DELETE CASCADE | Student |
| course_id | INT | FK → courses(course_id), ON DELETE CASCADE | Course |
| grade | VARCHAR(5) | NULL | Not used. Grades are in the `grades` table |

`(student_id, course_id)` is UNIQUE, so a student can be in a course only once.

### grades

| Column | Type | Constraints | Description |
| --- | --- | --- | --- |
| grade_id | INT | PK, AUTO_INCREMENT | Unique grade record |
| student_id | INT | FK → students(student_id), ON DELETE CASCADE | Student |
| course_id | INT | FK → courses(course_id), ON DELETE CASCADE | Course |
| quiz_marks | INT | NULL | Quiz |
| midterm_marks | INT | NULL | Midterm |
| endsem_marks | INT | NULL | End-semester exam |
| assignment_marks | INT | NULL | Assignments |
| total_marks | INT | NULL | Sum, once all four marks are in |
| letter_grade | VARCHAR(5) | NULL | A, B, C, D or F, once all four marks are in |

`(student_id, course_id)` is UNIQUE, so each student has one grade record per course.

### maintenance_settings

| Column | Type | Constraints | Description |
| --- | --- | --- | --- |
| id | INT | PK | Always 1 |
| is_maintenance | TINYINT(1) | NOT NULL, DEFAULT 0 | 1 while maintenance mode is on |

## Testing

`mvn test` runs the automated tests. They cover:

| Area | What is checked |
| --- | --- |
| Login | Right and wrong passwords, locking, old plain-text passwords, changing a password |
| Permissions | Each role can do only its own work, and maintenance mode blocks changes |
| Registration | Right course, duplicates, 5-course limit, full course, overlapping timings, dropping, two students and one seat |
| Grades | Letter scale, blank marks, impossible marks, class averages |
| Admin work | Adding, editing and deleting users and courses, section allotment, timing clashes |
| Input | Text, numbers, email, phone and time fields |
