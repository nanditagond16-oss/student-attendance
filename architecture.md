# Smart Attendance Register — Design & Architecture

## Design direction

Use a **quiet academic admin dashboard**: white surfaces, deep navy navigation, light-blue selection states, crisp typography, and compact status colors. The interface favors clarity and familiarity over decorative visuals.

- **Core principles:** legibility first; predictable navigation; immediate feedback; responsive tables and forms.
- **Color philosophy:** navy conveys trust and structure, white provides calm working space, pale blue identifies active context, and restrained green/red communicate attendance.
- **Layout paradigm:** fixed desktop sidebar with a flexible workspace; collapses to a compact top navigation on narrow screens.
- **Signature elements:** slim blue active-navigation marker, rounded metric cards with small icon tiles, and pill-shaped attendance statuses.
- **Interaction:** explicit labels, clear save/cancel paths, confirmation before destructive actions, and visible success/error notices.
- **Motion:** short fade/slide for panel changes and hover transitions only; honor reduced-motion preferences.
- **Typography:** system sans-serif stack, with a strong compact heading hierarchy and high-contrast data labels.
- **Brand essence:** a dependable, easy-to-explain attendance tool for college classes; practical, calm, clear.
- **Brand voice:** concise and instructional. Examples: “Mark today’s class” and “Attendance saved.”
- **Wordmark:** a small outlined register/check mark beside the two-line product name.
- **Signature color:** deep navy `#142B4A`.

## Architecture

- **Frontend:** static HTML, CSS and vanilla JavaScript in `src/main/resources/public`; the browser uses same-origin REST endpoints.
- **Backend:** Java 17+ built-in `com.sun.net.httpserver.HttpServer`; no web framework. `Person` is an abstract base class; `Student` extends it; `Attendance` represents a daily status; manager classes keep business rules separate from HTTP handling.
- **Persistence:** MySQL through JDBC and prepared statements. Unique constraints enforce one attendance row per student/date. When `DB_URL` is not configured, an in-memory demo repository lets the site run immediately; it is not persistent and clearly reports demo mode.
- **Build:** Maven with MySQL Connector/J dependency. `mvn package` creates a runnable JAR; run with `mvn exec:java` during development.
- **Database:** `database/schema.sql` can be imported manually; the Java app also creates its tables at startup.

## Project structure

```text
smart-attendance-register/
├── architecture.md
├── requirements.md
├── README.md
├── pom.xml
├── database/
│   └── schema.sql
└── src/main/
    ├── java/com/smartattendance/
    │   ├── Main.java
    │   ├── model/Person.java
    │   ├── model/Student.java
    │   ├── model/Attendance.java
    │   ├── db/DatabaseConnection.java
    │   ├── manager/StudentManager.java
    │   ├── manager/AttendanceManager.java
    │   └── web/ApiServer.java
    └── resources/public/
        ├── index.html
        ├── styles.css
        └── app.js
```
