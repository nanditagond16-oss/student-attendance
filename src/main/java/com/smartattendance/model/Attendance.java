package com.smartattendance.model;

import java.time.LocalDate;

public class Attendance {
    private final long id;
    private final long studentId;
    private final String studentName;
    private final String usn;
    private final LocalDate date;
    private final boolean present;

    public Attendance(long id, long studentId, String studentName, String usn, LocalDate date, boolean present) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.usn = usn;
        this.date = date;
        this.present = present;
    }
    public long getId() { return id; }
    public long getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getUsn() { return usn; }
    public LocalDate getDate() { return date; }
    public boolean isPresent() { return present; }
}
