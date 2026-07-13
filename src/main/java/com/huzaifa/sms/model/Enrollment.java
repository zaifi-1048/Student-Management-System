package com.huzaifa.sms.model;

/**
 * Represents one row of the enrollments table, denormalized with the
 * student name / course name / code already joined in for easy display
 * in Swing tables (avoids a second lookup per row in the UI layer).
 */
public class Enrollment {
    private int id;
    private int studentId;
    private int courseId;
    private String studentName;
    private String rollNo;
    private String courseCode;
    private String courseName;
    private String semester;
    private String grade;

    public Enrollment() {
    }

    public Enrollment(int id, int studentId, int courseId, String studentName, String rollNo,
                       String courseCode, String courseName, String semester, String grade) {
        this.id = id;
        this.studentId = studentId;
        this.courseId = courseId;
        this.studentName = studentName;
        this.rollNo = rollNo;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.semester = semester;
        this.grade = grade;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
}
