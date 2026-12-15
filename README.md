# College ERP System

A desktop app for running a college: students register for courses, faculty enter grades, and
admins manage users, courses and class timings. It is written in Java (Swing) and stores its data
in MySQL.

![Login page](docs/screenshots/login.png)

## Features

| Student | Faculty | Admin |
| --- | --- | --- |
| See the course catalog | See assigned courses | Add, edit and delete users |
| Register for and drop courses | Enter and update marks | Reset passwords |
| See a weekly time table | See class averages | Add, edit and delete courses |
| See marks and grades | | Assign faculty to courses |
| | | Set class timings |
| | | Turn maintenance mode on and off |

Everyone can change their own password.

| Register for courses | Enter grades |
| --- | --- |
| ![Register for courses](docs/screenshots/register.png) | ![Enter grades](docs/screenshots/add-grades.png) |
| **Manage courses** | **Maintenance mode** |
| ![Manage courses](docs/screenshots/manage-courses.png) | ![Maintenance mode](docs/screenshots/maintenance.png) |

## Setup

You need **JDK 17 or newer** and **MySQL 8**. Maven is also needed, but IntelliJ IDEA already
includes it.

### 1. Create the database

Run these from the project folder. MySQL asks for your root password each time.

```
mysql -u root -p -e "source database/schema.sql"
mysql -u root -p -e "source database/sample_data.sql"
```

You can also open the two files in MySQL Workbench and run them in that order.

If you already have a database from the first version of this project, run only
`database/upgrade_existing.sql` instead. It keeps your data. Take a backup first.

### 2. Create a MySQL user for the app

The app should not use the root account. Choose your own password here:

```sql
CREATE USER 'erpuser'@'localhost' IDENTIFIED BY 'your-password';
GRANT SELECT, INSERT, UPDATE, DELETE ON collegeerp.* TO 'erpuser'@'localhost';
```

### 3. Tell the app how to connect

Copy `config.example.properties` to `config.properties` and put the MySQL password in it.
`config.properties` is in `.gitignore`. **Never upload it.**

The environment variables `ERP_DB_URL`, `ERP_DB_USER` and `ERP_DB_PASSWORD` work too, and are used
before the file.

### 4. Run it

**In IntelliJ IDEA:** open the project folder, wait for Maven to load, then run
`src/main/java/erpsystem/Main.java`.

**From a terminal:**

```
mvn package
java -jar target/erp-system.jar
```

Start the app from the project folder, because that is where it looks for `config.properties`.

### Demo logins

| Username | Password | Role |
| --- | --- | --- |
| `admin1` | `admin123` | Admin |
| `faculty1`, `faculty2` | `faculty123` | Faculty |
| `student1`, `student2` | `student123` | Student |

All the people in the demo data are made up. These passwords are public, so before real use,
change the password of `admin1` and delete the other demo accounts in **Manage Users**.

## Security

- Passwords are stored as salted BCrypt hashes. Plain-text passwords from an older database are
  replaced by a hash the first time each user logs in.
- Five wrong passwords lock an account for 10 minutes. An admin can unlock it by resetting the
  password.
- Users are logged out after 15 minutes without activity.
- Every database operation checks the role of the logged-in user, not only the menus. Faculty can
  grade only the courses they teach.
- All SQL uses prepared statements, and all form input is checked.
- Registration runs in a transaction that locks the course, so two students cannot take the same
  last seat.
- Database errors are logged to the console. Users only see a simple message.

**Known limit:** the app connects straight to MySQL, so anyone who can read `config.properties` on
a computer can open the database without going through the app. Use it on computers you trust.
Removing this limit would need a server between the app and the database.

## Tests

```
mvn test
```

The tests use an in-memory database, so MySQL is not needed. `TestDatabase.java` explains how to
run them on a real MySQL server.

## Project layout

```
database/               SQL scripts: new database, demo data, upgrade
docs/                   Report, list of changes, screenshots
src/main/java/erpsystem/
  Main.java             Starts the app
  login/                Login page
  admin/ faculty/ student/   The pages of each role
  ui/                   Shared page layout, tables, forms and dialogs
  database/             All SQL, with a role check in every method
  security/             Login, sessions, password hashing, input checks
  model/                Data passed between the pages and the database
src/test/java/          Tests
```

More detail is in the [report](docs/REPORT.md) and the [list of changes](docs/CHANGES.md).

## Note

This project is not an official IIIT-Delhi system. The IIITD logo and campus photo belong to their
owners.
