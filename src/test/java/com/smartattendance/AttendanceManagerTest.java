package com.smartattendance;

import com.smartattendance.manager.AttendanceManager;
import com.smartattendance.manager.StudentManager;
import com.smartattendance.model.Person;
import com.smartattendance.model.Student;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class AttendanceManagerTest {
    @Test void studentInheritsPersonAndOverridesRoleLabel() {
        Student student = new Student(1,"Asha","1AB23CS001","Computer Science",4);
        Person person = student; // A Person reference calls Student's overridden method: polymorphism.
        assertEquals("Student", person.getRoleLabel());
        assertEquals("1AB23CS001", student.getUsn());
        assertThrows(IllegalArgumentException.class, () -> student.setSemester(9));
    }

    @Test void duplicateAttendanceForSameStudentAndDateIsRejected() throws Exception {
        StudentManager students = new StudentManager();
        Student s=students.save(0,"Test Learner",uniqueUsn(),"Computer Science",3);
        AttendanceManager attendance=new AttendanceManager(students);
        LocalDate date=LocalDate.of(2098,1,15);
        attendance.mark(s.getId(),date,true);
        assertThrows(IllegalArgumentException.class,()->attendance.mark(s.getId(),date,false));
    }

    @Test void reportShowsAttendanceAndFlagsBelowSeventyFivePercent() throws Exception {
        StudentManager students = new StudentManager();
        Student s=students.save(0,"Report Learner",uniqueUsn(),"Information Science",5);
        AttendanceManager attendance=new AttendanceManager(students);
        LocalDate date=LocalDate.of(2098,2,10);
        attendance.mark(s.getId(),date,false);
        var report=attendance.reports().stream().filter(r->r.get("studentId").equals(s.getId())).findFirst().orElseThrow();
        assertEquals(0L,report.get("attended"));
        assertEquals(1L,report.get("total"));
        assertEquals(0.0,report.get("percentage"));
        assertEquals(true,report.get("low"));
    }

    private String uniqueUsn(){return "TEST"+UUID.randomUUID().toString().replace("-","").substring(0,12);}
}
