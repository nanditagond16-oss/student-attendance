# Smart Attendance Register

A small college mini-project that demonstrates a real HTML/CSS/JavaScript frontend connected to a Core Java backend and MySQL through JDBC. It uses no web framework. Java serves the website and its REST API from the same application.

## 1. Design and project structure

The site has a deep-navy left sidebar and a clean white/light-blue workspace. The overview has four attendance cards and an attendance chart; Students, Mark attendance, Attendance history, and Reports are separate responsive sections.

```text
smart-attendance-register/
├── architecture.md
├── requirements.md
├── README.md
├── pom.xml
├── database/
│   └── schema.sql
├── src/
│   ├── main/
│   │   ├── java/com/smartattendance/
│   │   │   ├── Main.java
│   │   │   ├── model/Person.java
│   │   │   ├── model/Student.java
│   │   │   ├── model/Attendance.java
│   │   │   ├── db/DatabaseConnection.java
│   │   │   ├── manager/StudentManager.java
│   │   │   ├── manager/AttendanceManager.java
│   │   │   └── web/ApiServer.java
│   │   └── resources/public/
│   │       ├── index.html
│   │       ├── styles.css
│   │       ├── app.js
│   │       └── manus-routes.json
│   └── test/java/com/smartattendance/AttendanceManagerTest.java
└── target/                 (created by Maven)
```

## 2. What you need

- JDK 17 or newer (JDK 21 recommended).
- Apache Maven 3.8+.
- MySQL Server 8+ for persistent storage.
- VS Code with the **Extension Pack for Java** (Microsoft).
- A browser.

## 3. Open and build in VS Code

1. Install JDK, Maven and MySQL. In VS Code select **File → Open Folder…** and choose this project folder (the folder containing `pom.xml`).
2. Open **Terminal → New Terminal**. Check the tools with `java -version` and `mvn -version`.
3. Build and run the tests:

   ```bash
   mvn clean test package
   ```

4. For an immediate first look, run without configuring MySQL:

   ```bash
   mvn exec:java
   ```

   Open <http://localhost:3000>. The app starts with example students and marks in **temporary demo mode**. Demo records live only in memory and reset when the server stops. Use another date or the still-unmarked student to try daily attendance marking.

Stop the server with **Ctrl+C** in the terminal.

## 4. Set up MySQL persistence

### Create the database and tables

Start MySQL, then from the project root import the included schema:

```bash
mysql -u root -p < database/schema.sql
```

Enter your MySQL password when prompted. The schema creates `smart_attendance`, `students`, and `attendance`. The Java app also creates the tables when it starts with a configured `DB_URL`, so importing the SQL is optional; it is included so you can inspect the design and set up the database yourself.

For safer local development, create a separate user in MySQL (run in the MySQL client as an administrator):

```sql
CREATE USER 'attendance_app'@'localhost' IDENTIFIED BY 'choose-a-local-password';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, INDEX, REFERENCES
  ON smart_attendance.* TO 'attendance_app'@'localhost';
```

### Configure the app’s database connection

Set these environment variables in the **same terminal** where you start Maven. Replace the password with your local MySQL password.

**macOS / Linux (bash or zsh):**

```bash
export DB_URL='jdbc:mysql://localhost:3306/smart_attendance?useSSL=false&serverTimezone=UTC'
export DB_USER='attendance_app'
export DB_PASSWORD='choose-a-local-password'
mvn exec:java
```

**Windows (VS Code PowerShell terminal):**

```powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/smart_attendance?useSSL=false&serverTimezone=UTC'
$env:DB_USER = 'attendance_app'
$env:DB_PASSWORD = 'choose-a-local-password'
mvn exec:java
```

When configured, the app uses MySQL and does **not** seed the sample data. The dashboard will be empty until you add students and mark a class. New records persist in MySQL. Keep your password private; do not commit real credentials to GitHub.

## 5. Demonstrate the features

- **Overview:** shows registered students, present and absent marks for today, and overall attendance across every saved mark.
- **Students:** add, search by name/USN, edit, and delete. USN must be unique; deleting a student also removes their attendance history.
- **Mark attendance:** choose a date, select Present/Absent, optionally use “All present,” and save. A student/date pair can only be saved once. Already saved statuses are shown and cannot be duplicated; if a save was interrupted, unmarked students can still be saved.
- **Attendance history:** search by date, student name, or USN.
- **Reports:** shows classes attended, total saved class marks, calculated percentage, and a red warning below 75%.

Each student’s report percentage is `present marks ÷ total saved marks × 100`. A student with no saved marks has a 0% report and “No classes yet”; they are not flagged as low until their first class mark. Overall dashboard percentage is based on all saved attendance entries. The present/absent cards count today’s saved marks.

## 6. OOP concepts to explain in your presentation

- **Encapsulation:** model fields are `private`; validated getters/setters control how values are read and updated (`Student`, `Person`).
- **Inheritance:** `Student extends Person`, reusing a person’s identity and name behavior.
- **Polymorphism:** `Student` overrides `Person.getRoleLabel()`. `ApiServer` serializes a `Student` through the overridden role method.
- **Abstraction:** `Person` is an abstract class; it defines common person behavior but cannot be directly instantiated.
- **Separation of responsibilities:** `StudentManager` and `AttendanceManager` contain business logic; `DatabaseConnection` owns JDBC setup; `ApiServer` handles HTTP and JSON.

## 7. Database tables and safety rules

- `students`: student name, unique USN, branch, semester.
- `attendance`: student ID, date, and Present/Absent status; a foreign key links each entry to a student.
- `UNIQUE(student_id, attendance_date)` is the database-level duplicate safeguard. The Java manager also reports a friendly duplicate message.
- All MySQL values are passed with `PreparedStatement` parameters.

## 8. Troubleshooting

- **`mvn` is not recognized:** install Apache Maven and restart VS Code so its terminal refreshes PATH.
- **Connection refused:** start the MySQL service and confirm port 3306 is open.
- **Access denied:** check `DB_USER`, `DB_PASSWORD`, and the user's grants.
- **Unknown database:** run `database/schema.sql` or verify that `DB_URL` contains `smart_attendance`.
- **Port 3000 in use:** set a different `PORT` before `mvn exec:java` (e.g. `PORT=3001 mvn exec:java` on macOS/Linux, or `$env:PORT='3001'` on PowerShell).
- **Demo mode banner appears:** `DB_URL` was not present in the process environment; export/set it in the same terminal before launching Maven.
