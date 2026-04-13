package com.student.servlet;

import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/AddStudentServlet")
public class AddStudentServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Session guard
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        try {
            String name       = request.getParameter("name").trim();
            String rollno     = request.getParameter("rollno").trim().toUpperCase();
            String department = request.getParameter("department");
            int semester      = Integer.parseInt(request.getParameter("semester"));

            int math     = Integer.parseInt(request.getParameter("math"));
            int science  = Integer.parseInt(request.getParameter("science"));
            int english  = Integer.parseInt(request.getParameter("english"));
            int computer = Integer.parseInt(request.getParameter("computer"));
            int social   = Integer.parseInt(request.getParameter("social"));

            double attendance  = Double.parseDouble(request.getParameter("attendance"));
            int assignment     = Integer.parseInt(request.getParameter("assignment_score"));
            int internalMarks  = Integer.parseInt(request.getParameter("internal_marks"));
            int studyHours     = Integer.parseInt(request.getParameter("study_hours"));
            double previousAvg = Double.parseDouble(request.getParameter("previous_avg"));

            // AI Performance Calculation
            int    total   = math + science + english + computer + social;
            double average = total / 5.0;
            String grade   = calculateGrade(average, attendance, studyHours);
            String risk    = calculateRisk(average, attendance, studyHours, assignment);

            // Save to database
            Connection conn = DBConnection.getConnection();
            String sql = "INSERT INTO students(name, rollno, department, semester, " +
                    "math, science, english, computer, social, " +
                    "attendance, assignment_score, internal_marks, study_hours, previous_avg, " +
                    "total, average, predicted_grade, risk_level) " +
                    "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);        ps.setString(2, rollno);
            ps.setString(3, department);  ps.setInt(4, semester);
            ps.setInt(5, math);           ps.setInt(6, science);
            ps.setInt(7, english);        ps.setInt(8, computer);
            ps.setInt(9, social);         ps.setDouble(10, attendance);
            ps.setInt(11, assignment);    ps.setInt(12, internalMarks);
            ps.setInt(13, studyHours);    ps.setDouble(14, previousAvg);
            ps.setInt(15, total);         ps.setDouble(16, average);
            ps.setString(17, grade);      ps.setString(18, risk);
            ps.executeUpdate();
            conn.close();

            request.setAttribute("message",
                "Student \"" + name + "\" added! Predicted Grade: " + grade + " | Risk: " + risk);
            request.getRequestDispatcher("addStudent.jsp").forward(request, response);

        } catch (SQLIntegrityConstraintViolationException e) {
            request.setAttribute("error", "Roll number already exists. Please use a unique roll number.");
            request.getRequestDispatcher("addStudent.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid input — make sure all marks are valid numbers.");
            request.getRequestDispatcher("addStudent.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Server error: " + e.getMessage());
            request.getRequestDispatcher("addStudent.jsp").forward(request, response);
        }
    }

    private String calculateGrade(double avg, double att, int study) {
        if (avg >= 85 && att >= 80 && study >= 12) return "A+";
        if (avg >= 75 && att >= 75)                return "A";
        if (avg >= 60 && att >= 65)                return "B";
        if (avg >= 45)                             return "C";
        return "F";
    }

    private String calculateRisk(double avg, double att, int study, int assign) {
        if (avg < 40 || att < 50 || study < 3)  return "High";
        if (avg < 55 || att < 65 || assign < 4) return "High";
        if (avg < 70 || att < 75 || study < 8)  return "Medium";
        return "Low";
    }
}
