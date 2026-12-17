package com.smartattendance;

import com.smartattendance.db.DatabaseConnection;
import com.smartattendance.manager.AttendanceManager;
import com.smartattendance.manager.StudentManager;
import com.smartattendance.web.ApiServer;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "3000"));
        if (DatabaseConnection.isConfigured()) {
            DatabaseConnection.initializeSchema();
        } else {
            seedDemoData();
        }
        new ApiServer(port).start();
    }

    /** Example rows exist only in temporary demo mode; MySQL is never seeded automatically. */
    private static void seedDemoData() throws Exception {
        StudentManager students = new StudentManager();
        long[][] ids = new long[5][1];
        String[][] details = {
            {"Asha Kumar", "1AB23CS001", "Computer Science"},
            {"Rahul Nair", "1AB23CS014", "Computer Science"},
            {"Meera Shah", "1AB23IS009", "Information Science"},
            {"Kiran Rao", "1AB23EC021", "Electronics"},
            {"Nisha Das", "1AB23CS033", "Computer Science"}
        };
        int[] semesters = {4,4,4,4,4};
        for (int i=0;i<details.length;i++) {
            ids[i][0]=students.save(0,details[i][0],details[i][1],details[i][2],semesters[i]).getId();
        }
        AttendanceManager records = new AttendanceManager(students);
        boolean[][] present = {{true,true,true,true,true},{true,true,true,true,false},{true,true,false,true,true},{true,false,true,false,true},{true,false,false,true,false}};
        LocalDate first=LocalDate.now().minusDays(4);
        for(int day=0;day<5;day++) {
            for(int i=0;i<details.length;i++) {
                if(day==4 && i==4) continue; // Leave one student unmarked so the register can be demonstrated today.
                records.mark(ids[i][0],first.plusDays(day),present[i][day]);
            }
        }
    }
}
