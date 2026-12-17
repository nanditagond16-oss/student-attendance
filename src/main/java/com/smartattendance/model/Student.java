package com.smartattendance.model;

public class Student extends Person {
    private String usn;
    private String branch;
    private int semester;

    public Student(long id, String name, String usn, String branch, int semester) {
        super(id, name);
        setUsn(usn);
        setBranch(branch);
        setSemester(semester);
    }

    public String getUsn() { return usn; }
    public void setUsn(String usn) {
        if (usn == null || usn.isBlank()) throw new IllegalArgumentException("USN is required.");
        this.usn = usn.trim().toUpperCase();
    }
    public String getBranch() { return branch; }
    public void setBranch(String branch) {
        if (branch == null || branch.isBlank()) throw new IllegalArgumentException("Branch is required.");
        this.branch = branch.trim();
    }
    public int getSemester() { return semester; }
    public void setSemester(int semester) {
        if (semester < 1 || semester > 8) throw new IllegalArgumentException("Semester must be between 1 and 8.");
        this.semester = semester;
    }

    @Override public String getRoleLabel() { return "Student"; }
}
