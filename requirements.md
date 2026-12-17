# Product Requirements — Smart Attendance Register

## Requested capabilities

1. Dashboard: total students, present students, absent students, and overall attendance percentage.
2. Student management: add, view, search by name or USN, edit, and delete students (name, USN, branch, semester).
3. Attendance marking: select date, list students, record Present/Absent, save, and prevent duplicate student/date records.
4. Attendance history: inspect saved records and search by date or student.
5. Attendance reports: show attended classes, total recorded classes, percentage, and visually flag results below 75%.
6. OOP demonstration: encapsulation, inheritance, polymorphism, abstraction, and separate Person, Student, Attendance, AttendanceManager, StudentManager, DatabaseConnection classes.

## Technology and design

- Frontend: HTML, CSS, vanilla JavaScript.
- Backend: Core Java; avoid large frameworks.
- Database: MySQL via JDBC and prepared statements.
- Responsive white workspace with navy/light-blue accents and sidebar navigation.
- Supply all source, SQL, structure, and VS Code setup/run instructions.
- Keep code approachable for a second-year college demonstration.

## Reliability behavior

- USN is unique; a student cannot have two attendance entries on the same date.
- Invalid or incomplete inputs return clear errors.
- Attendance percentage is calculated from recorded attendance sessions for each student; dashboard percentage is present marks divided by all saved marks, or zero when none exist.
- If database credentials are not set, the local demo uses temporary in-memory data and indicates that records will reset on restart; configured MySQL is the persistent mode.
