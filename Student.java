package com.student.aistudentanalytics.entity;

import javax.persistence.*;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    private String rollno;
    private String department;
    private int semester;
    private int math;
    private int science;
    private int english;
    private int computer;
    private int social;
    private double attendance;

    @Column(name = "assignment_score")
    private int assignmentScore;

    @Column(name = "internal_marks")
    private int internalMarks;

    @Column(name = "study_hours")
    private int studyHours;

    @Column(name = "previous_avg")
    private double previousAvg;

    private int total;
    private double average;

    @Column(name = "predicted_grade")
    private String predictedGrade;

    @Column(name = "risk_level")
    private String riskLevel;

    public Student() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRollno() { return rollno; }
    public void setRollno(String rollno) { this.rollno = rollno; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }
    public int getMath() { return math; }
    public void setMath(int math) { this.math = math; }
    public int getScience() { return science; }
    public void setScience(int science) { this.science = science; }
    public int getEnglish() { return english; }
    public void setEnglish(int english) { this.english = english; }
    public int getComputer() { return computer; }
    public void setComputer(int computer) { this.computer = computer; }
    public int getSocial() { return social; }
    public void setSocial(int social) { this.social = social; }
    public double getAttendance() { return attendance; }
    public void setAttendance(double attendance) { this.attendance = attendance; }
    public int getAssignmentScore() { return assignmentScore; }
    public void setAssignmentScore(int assignmentScore) { this.assignmentScore = assignmentScore; }
    public int getInternalMarks() { return internalMarks; }
    public void setInternalMarks(int internalMarks) { this.internalMarks = internalMarks; }
    public int getStudyHours() { return studyHours; }
    public void setStudyHours(int studyHours) { this.studyHours = studyHours; }
    public double getPreviousAvg() { return previousAvg; }
    public void setPreviousAvg(double previousAvg) { this.previousAvg = previousAvg; }
    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }
    public double getAverage() { return average; }
    public void setAverage(double average) { this.average = average; }
    public String getPredictedGrade() { return predictedGrade; }
    public void setPredictedGrade(String predictedGrade) { this.predictedGrade = predictedGrade; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
}