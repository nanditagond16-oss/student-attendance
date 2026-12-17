package com.smartattendance.web;

import com.smartattendance.db.DatabaseConnection;
import com.smartattendance.manager.AttendanceManager;
import com.smartattendance.manager.StudentManager;
import com.smartattendance.model.Attendance;
import com.smartattendance.model.Student;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.Executors;

/** Small, framework-free HTTP layer; business rules remain in the manager classes. */
public class ApiServer {
    private final StudentManager students = new StudentManager();
    private final AttendanceManager attendance = new AttendanceManager(students);
    private final int port;

    public ApiServer(int port) { this.port=port; }

    public void start() throws IOException {
        HttpServer server=HttpServer.create(new InetSocketAddress("0.0.0.0",port),0);
        server.createContext("/",this::handle);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
        System.out.println("Smart Attendance Register is running on port " + port + (DatabaseConnection.isConfigured()?" (MySQL mode)":" (temporary in-memory demo mode)"));
    }

    private void handle(HttpExchange ex) throws IOException {
        addCors(ex);
        String path=ex.getRequestURI().getPath(); String method=ex.getRequestMethod();
        if("OPTIONS".equals(method)){ex.sendResponseHeaders(204,-1);return;}
        try {
            if(path.startsWith("/api/")){api(ex,path,method);return;}
            staticFile(ex,path);
        } catch(IllegalArgumentException e){sendJson(ex,400,Map.of("error",safe(e.getMessage())));}
          catch(Exception e){e.printStackTrace();sendJson(ex,500,Map.of("error","Something went wrong. Check the Java terminal for details."));}
    }

    private void api(HttpExchange ex,String path,String method)throws Exception {
        if("GET".equals(method)&&path.equals("/api/status")){sendJson(ex,200,Map.of("mode",DatabaseConnection.isConfigured()?"mysql":"demo","message",DatabaseConnection.isConfigured()?"Connected to MySQL":"Demo mode — data resets when the server stops"));return;}
        if("GET".equals(method)&&path.equals("/api/dashboard")){
            Map<String,Object> counts=attendance.summary(); Map<String,Object> out=new LinkedHashMap<>();out.put("totalStudents",students.count());out.putAll(counts);out.put("mode",DatabaseConnection.isConfigured()?"mysql":"demo");sendJson(ex,200,out);return;
        }
        if("GET".equals(method)&&path.equals("/api/students")){sendJson(ex,200,students.findAll(query(ex,"search")));return;}
        if(path.equals("/api/students")&&"POST".equals(method)){Map<String,String> f=form(ex);Student s=students.save(0,required(f,"name"),required(f,"usn"),required(f,"branch"),integer(f,"semester"));sendJson(ex,201,s);return;}
        if(path.startsWith("/api/students/")&&"PUT".equals(method)){long id=idFrom(path);Map<String,String> f=form(ex);Student s=students.save(id,required(f,"name"),required(f,"usn"),required(f,"branch"),integer(f,"semester"));sendJson(ex,200,s);return;}
        if(path.startsWith("/api/students/")&&"DELETE".equals(method)){students.delete(idFrom(path));sendJson(ex,200,Map.of("message","Student deleted."));return;}
        if("GET".equals(method)&&path.equals("/api/attendance")){sendJson(ex,200,attendance.findHistory(query(ex,"search")));return;}
        if("GET".equals(method)&&path.equals("/api/attendance/date")){sendJson(ex,200,attendance.findForDate(LocalDate.parse(required(query(ex,"date")))));return;}
        if("POST".equals(method)&&path.equals("/api/attendance")){Map<String,String> f=form(ex);Attendance a=attendance.mark(Long.parseLong(required(f,"studentId")),LocalDate.parse(required(f,"date")),"PRESENT".equalsIgnoreCase(required(f,"status")));sendJson(ex,201,a);return;}
        if("GET".equals(method)&&path.equals("/api/reports")){sendJson(ex,200,attendance.reports());return;}
        sendJson(ex,404,Map.of("error","API route not found."));
    }

    private void staticFile(HttpExchange ex,String path)throws IOException {
        if(!"GET".equals(ex.getRequestMethod())){sendText(ex,405,"Method not allowed");return;}
        String name=path.equals("/")?"index.html":path.substring(1);
        if(name.contains("..")||name.contains("/")){sendText(ex,404,"Not found");return;}
        String resource="/public/"+name;
        try(InputStream in=ApiServer.class.getResourceAsStream(resource)){
            if(in==null){sendText(ex,404,"Not found");return;}
            byte[] bytes=in.readAllBytes();String type=name.endsWith(".css")?"text/css; charset=utf-8":name.endsWith(".js")?"text/javascript; charset=utf-8":"text/html; charset=utf-8";
            ex.getResponseHeaders().set("Content-Type",type);ex.sendResponseHeaders(200,bytes.length);try(OutputStream out=ex.getResponseBody()){out.write(bytes);}
        }
    }

    private static Map<String,String> form(HttpExchange ex)throws IOException {
        String raw=new String(ex.getRequestBody().readAllBytes(),StandardCharsets.UTF_8);Map<String,String> out=new HashMap<>();
        for(String pair:raw.split("&")){if(pair.isEmpty())continue;String[] kv=pair.split("=",2);out.put(URLDecoder.decode(kv[0],StandardCharsets.UTF_8),URLDecoder.decode(kv.length>1?kv[1]:"",StandardCharsets.UTF_8));}return out;
    }
    private static String query(HttpExchange ex,String key){String raw=ex.getRequestURI().getRawQuery();if(raw==null)return "";for(String pair:raw.split("&")){String[] kv=pair.split("=",2);if(URLDecoder.decode(kv[0],StandardCharsets.UTF_8).equals(key))return URLDecoder.decode(kv.length>1?kv[1]:"",StandardCharsets.UTF_8);}return "";}
    private static String required(Map<String,String> f,String k){String v=f.get(k);if(v==null||v.isBlank())throw new IllegalArgumentException(k+" is required.");return v.trim();}
    private static String required(String v){if(v==null||v.isBlank())throw new IllegalArgumentException("A required value is missing.");return v;}
    private static int integer(Map<String,String> f,String k){try{return Integer.parseInt(required(f,k));}catch(NumberFormatException e){throw new IllegalArgumentException("Semester must be a number.");}}
    private static long idFrom(String path){try{return Long.parseLong(path.substring(path.lastIndexOf('/')+1));}catch(NumberFormatException e){throw new IllegalArgumentException("Invalid student id.");}}
    private static String safe(String s){return s==null?"Invalid input.":s;}
    private static void addCors(HttpExchange ex){ex.getResponseHeaders().set("Access-Control-Allow-Origin","*");ex.getResponseHeaders().set("Access-Control-Allow-Headers","Content-Type");ex.getResponseHeaders().set("Access-Control-Allow-Methods","GET,POST,PUT,DELETE,OPTIONS");}

    private static void sendJson(HttpExchange ex,int status,Object value)throws IOException{byte[] body=json(value).getBytes(StandardCharsets.UTF_8);ex.getResponseHeaders().set("Content-Type","application/json; charset=utf-8");ex.sendResponseHeaders(status,body.length);try(OutputStream out=ex.getResponseBody()){out.write(body);}}
    private static void sendText(HttpExchange ex,int status,String value)throws IOException{byte[] b=value.getBytes(StandardCharsets.UTF_8);ex.getResponseHeaders().set("Content-Type","text/plain; charset=utf-8");ex.sendResponseHeaders(status,b.length);try(OutputStream o=ex.getResponseBody()){o.write(b);}}
    private static String json(Object value){
        if(value==null)return "null";if(value instanceof String||value instanceof LocalDate)return quote(value.toString());if(value instanceof Number||value instanceof Boolean)return value.toString();
        if(value instanceof Student s){return json(Map.of("id",s.getId(),"name",s.getName(),"usn",s.getUsn(),"branch",s.getBranch(),"semester",s.getSemester(),"role",s.getRoleLabel()));}
        if(value instanceof Attendance a){Map<String,Object> m=new LinkedHashMap<>();m.put("id",a.getId());m.put("studentId",a.getStudentId());m.put("studentName",a.getStudentName());m.put("usn",a.getUsn());m.put("date",a.getDate());m.put("present",a.isPresent());return json(m);}
        if(value instanceof Collection<?> c){StringJoiner j=new StringJoiner(",","[","]");for(Object item:c)j.add(json(item));return j.toString();}
        if(value instanceof Map<?,?> m){StringJoiner j=new StringJoiner(",","{","}");m.forEach((k,v)->j.add(quote(k.toString())+":"+json(v)));return j.toString();}
        return quote(value.toString());
    }
    private static String quote(String s){StringBuilder b=new StringBuilder("\"");for(char c:s.toCharArray()){switch(c){case '"'->b.append("\\\"");case '\\'->b.append("\\\\");case '\n'->b.append("\\n");case '\r'->b.append("\\r");case '\t'->b.append("\\t");default->{if(c<32)b.append(String.format("\\u%04x",(int)c));else b.append(c);}}}return b.append('"').toString();}
}
