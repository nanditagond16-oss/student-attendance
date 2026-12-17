package com.smartattendance.manager;

import com.smartattendance.db.DatabaseConnection;
import com.smartattendance.model.Student;
import java.sql.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/** Business rules for student records, separated from HTTP request handling. */
public class StudentManager {
    private static final List<Student> DEMO_STUDENTS = new CopyOnWriteArrayList<>();
    private static long nextDemoId = 1;

    public List<Student> findAll(String search) throws SQLException {
        if (!DatabaseConnection.isConfigured()) {
            String q = search == null ? "" : search.trim().toLowerCase();
            return DEMO_STUDENTS.stream().filter(s -> q.isEmpty() || s.getName().toLowerCase().contains(q) || s.getUsn().toLowerCase().contains(q)).toList();
        }
        String q = search == null ? "" : search.trim();
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement("SELECT id,name,usn,branch,semester FROM students WHERE name LIKE ? OR usn LIKE ? ORDER BY name")) {
            p.setString(1, "%" + q + "%"); p.setString(2, "%" + q + "%");
            try (ResultSet r = p.executeQuery()) { List<Student> out = new ArrayList<>(); while (r.next()) out.add(read(r)); return out; }
        }
    }

    public Student findById(long id) throws SQLException {
        if (!DatabaseConnection.isConfigured()) return DEMO_STUDENTS.stream().filter(s -> s.getId() == id).findFirst().orElse(null);
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement("SELECT id,name,usn,branch,semester FROM students WHERE id=?")) {
            p.setLong(1,id); try (ResultSet r=p.executeQuery()) { return r.next()?read(r):null; }
        }
    }

    public Student save(long id, String name, String usn, String branch, int semester) throws SQLException {
        Student clean = new Student(id, name, usn, branch, semester);
        if (!DatabaseConnection.isConfigured()) {
            final Student candidate = clean;
            boolean duplicate = DEMO_STUDENTS.stream().anyMatch(s -> s.getUsn().equalsIgnoreCase(candidate.getUsn()) && s.getId()!=id);
            if (duplicate) throw new IllegalArgumentException("That USN is already registered.");
            if (id == 0) { clean = new Student(nextDemoId++, name, usn, branch, semester); DEMO_STUDENTS.add(clean); }
            else { DEMO_STUDENTS.removeIf(s -> s.getId()==id); DEMO_STUDENTS.add(clean); }
            return clean;
        }
        if (id == 0) {
            try (Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("INSERT INTO students(name,usn,branch,semester) VALUES(?,?,?,?)",Statement.RETURN_GENERATED_KEYS)) {
                bind(p,clean); p.executeUpdate(); try(ResultSet k=p.getGeneratedKeys()){k.next();return new Student(k.getLong(1),name,usn,branch,semester);}
            }
        }
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("UPDATE students SET name=?,usn=?,branch=?,semester=? WHERE id=?")) {
            bind(p,clean); p.setLong(5,id); if(p.executeUpdate()==0) throw new IllegalArgumentException("Student not found."); return clean;
        }
    }

    public void delete(long id) throws SQLException {
        if (!DatabaseConnection.isConfigured()) { DEMO_STUDENTS.removeIf(s -> s.getId()==id); AttendanceManager.removeDemoAttendanceFor(id); return; }
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM students WHERE id=?")){p.setLong(1,id);p.executeUpdate();}
    }

    public long count() throws SQLException {
        if(!DatabaseConnection.isConfigured()) return DEMO_STUDENTS.size();
        try(Connection c=DatabaseConnection.getConnection();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT COUNT(*) FROM students")){r.next();return r.getLong(1);}
    }
    private static Student read(ResultSet r)throws SQLException{return new Student(r.getLong("id"),r.getString("name"),r.getString("usn"),r.getString("branch"),r.getInt("semester"));}
    private static void bind(PreparedStatement p,Student s)throws SQLException{p.setString(1,s.getName());p.setString(2,s.getUsn());p.setString(3,s.getBranch());p.setInt(4,s.getSemester());}
}
