package com.smartattendance.manager;

import com.smartattendance.db.DatabaseConnection;
import com.smartattendance.model.Attendance;
import com.smartattendance.model.Student;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/** Attendance use-cases. The database unique key is the final duplicate guard. */
public class AttendanceManager {
    private static final List<Attendance> DEMO_RECORDS = new CopyOnWriteArrayList<>();
    private final StudentManager students;
    public AttendanceManager(StudentManager students) { this.students = students; }

    public Attendance mark(long studentId, LocalDate date, boolean present) throws SQLException {
        Student student = students.findById(studentId);
        if (student == null) throw new IllegalArgumentException("Student not found.");
        if (!DatabaseConnection.isConfigured()) {
            if (DEMO_RECORDS.stream().anyMatch(a -> a.getStudentId()==studentId && a.getDate().equals(date))) throw new IllegalArgumentException("Attendance has already been saved for this student and date.");
            Attendance a=new Attendance(DEMO_RECORDS.size()+1L,studentId,student.getName(),student.getUsn(),date,present); DEMO_RECORDS.add(a); return a;
        }
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("INSERT INTO attendance(student_id,attendance_date,status) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS)){
            p.setLong(1,studentId);p.setDate(2,java.sql.Date.valueOf(date));p.setString(3,present?"PRESENT":"ABSENT");p.executeUpdate();
            try(ResultSet k=p.getGeneratedKeys()){k.next();return new Attendance(k.getLong(1),studentId,student.getName(),student.getUsn(),date,present);}
        } catch(SQLException e) { if(e.getErrorCode()==1062) throw new IllegalArgumentException("Attendance has already been saved for this student and date."); throw e; }
    }

    public List<Attendance> findHistory(String search) throws SQLException {
        String q=search==null?"":search.trim();
        if(!DatabaseConnection.isConfigured()) {
            return DEMO_RECORDS.stream().filter(a -> q.isEmpty() || a.getDate().toString().contains(q) || a.getStudentName().toLowerCase().contains(q.toLowerCase()) || a.getUsn().toLowerCase().contains(q.toLowerCase())).sorted(Comparator.comparing(Attendance::getDate).reversed()).toList();
        }
        String sql="SELECT a.id,a.student_id,s.name,s.usn,a.attendance_date,a.status FROM attendance a JOIN students s ON s.id=a.student_id WHERE CAST(a.attendance_date AS CHAR) LIKE ? OR s.name LIKE ? OR s.usn LIKE ? ORDER BY a.attendance_date DESC,s.name";
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){String term="%"+q+"%";p.setString(1,term);p.setString(2,term);p.setString(3,term);try(ResultSet r=p.executeQuery()){List<Attendance> out=new ArrayList<>();while(r.next())out.add(read(r));return out;}}
    }

    public List<Attendance> findForDate(LocalDate date) throws SQLException {
        if(!DatabaseConnection.isConfigured()) return DEMO_RECORDS.stream().filter(a->a.getDate().equals(date)).toList();
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT a.id,a.student_id,s.name,s.usn,a.attendance_date,a.status FROM attendance a JOIN students s ON s.id=a.student_id WHERE a.attendance_date=?")){p.setDate(1,java.sql.Date.valueOf(date));try(ResultSet r=p.executeQuery()){List<Attendance> out=new ArrayList<>();while(r.next())out.add(read(r));return out;}}
    }

    public Map<String,Object> summary() throws SQLException {
        List<Attendance> all=findHistory("");
        List<Attendance> today=findForDate(LocalDate.now());
        long presentToday=today.stream().filter(Attendance::isPresent).count();
        long presentOverall=all.stream().filter(Attendance::isPresent).count();
        Map<String,Object> m=new LinkedHashMap<>();m.put("present",presentToday);m.put("absent",today.size()-presentToday);m.put("overallPresent",presentOverall);m.put("overallAbsent",all.size()-presentOverall);m.put("totalMarks",all.size());m.put("percentage",all.isEmpty()?0:Math.round(presentOverall*1000.0/all.size())/10.0);return m;
    }

    public List<Map<String,Object>> reports() throws SQLException {
        List<Student> roster=students.findAll("");List<Attendance> all=findHistory("");List<Map<String,Object>> out=new ArrayList<>();
        for(Student s:roster){long total=all.stream().filter(a->a.getStudentId()==s.getId()).count();long attended=all.stream().filter(a->a.getStudentId()==s.getId()&&a.isPresent()).count();double pct=total==0?0:Math.round(attended*1000.0/total)/10.0;Map<String,Object> row=new LinkedHashMap<>();row.put("studentId",s.getId());row.put("name",s.getName());row.put("usn",s.getUsn());row.put("branch",s.getBranch());row.put("semester",s.getSemester());row.put("attended",attended);row.put("total",total);row.put("percentage",pct);row.put("low",total>0&&pct<75);out.add(row);}
        return out;
    }

    public static void removeDemoAttendanceFor(long id){DEMO_RECORDS.removeIf(a->a.getStudentId()==id);}
    private static Attendance read(ResultSet r)throws SQLException{return new Attendance(r.getLong("id"),r.getLong("student_id"),r.getString("name"),r.getString("usn"),r.getDate("attendance_date").toLocalDate(),"PRESENT".equals(r.getString("status")));}
}
