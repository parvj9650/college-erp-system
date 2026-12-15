# Changes since the first version

The idea of the app is the same: Java Swing and MySQL, the same three roles, the same pages and
look, and the same tables.

## Fixed

- Register used the row number to find the course, so it could pick the wrong one. It now uses
  the real course.
- Dropping a course twice could make the seat count wrong, even negative.
- The logo button let students and faculty leave maintenance mode.
- Saving only some of the marks gave the student an F. Blank marks now stay blank.
- Marks could be negative or far above 100.
- Section Allotment said "successful" even when the course code did not exist.
- Faculty were chosen by name, so two people with the same name were mixed up.
- Dropped courses still showed up in grades and class averages.
- If adding a student failed halfway, a login without any details was left behind.
- Menus were cut off on smaller screens, and images loaded only on the original computer.

## Added

- Security: hashed passwords, account locking, automatic log out, and role checks in the database
  code. The database password is no longer in the source code.
- Pages: Manage Users, Manage Courses, Class Timings and Change Password.
- Checks for overlapping class timings (room, faculty and students).
- Maven build, automated tests, demo data, setup guide.

## Behaves differently

- In maintenance mode, students and faculty can now look at pages but not change anything. Before,
  they could not see the pages at all.
- A course cannot be dropped once its final grade has been given.
- A course that has students or grades cannot be deleted.

## New names

The package `ERPSytem` is now `erpsystem`, and the app starts from `Main`.

| Before | Now |
| --- | --- |
| `Loginpage.Frame` | `login.LoginPage` |
| `database` | `database.Database` and the `DAO` classes |
| `ahomepage` | `AdminHomePage` |
| `adduser`, `addStudent`, `addFaculty`, `addcourse` | `AddUser`, `AddStudent`, `AddFaculty`, `AddCourse` |
| `sectionallotment` | `SectionAllotment` |
| `fhomepage`, `mfhomepage` | `FacultyHomePage` |
| `facultycourse` | `FacultyCourses` |
| `Addgrade` | `AddGrades` |
| `homepage`, `mhomepage` | `StudentHomePage` |
| `timetable`, `coursecatalog`, `registercourse` | `TimeTable`, `CourseCatalog`, `RegisterCourse` |
| `myfaculty` | `MyCourses` |
| `mygrade` | `MyGrades` |

The shared layout that every page used to copy is now in `ui/BasePage`.
