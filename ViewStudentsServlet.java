package com.student.servlet;

import java.io.IOException;
import java.sql.*;
import java.util.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ViewStudentsServlet")
public class ViewStudentsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String search = request.getParameter("search");
        String risk   = request.getParameter("risk");

        List<Map<String, Object>> students = new ArrayList<>();

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps;

            if (search != null && !search.trim().isEmpty()) {
                ps = conn.prepareStatement(
                    "SELECT * FROM students WHERE name LIKE ? OR rollno LIKE ? ORDER BY id DESC");
                ps.setString(1, "%" + search.trim() + "%");
                ps.setString(2, "%" + search.trim() + "%");
            } else if (risk != null && !risk.trim().isEmpty()) {
                ps = conn.prepareStatement(
                    "SELECT * FROM students WHERE risk_level = ? ORDER BY id DESC");
                ps.setString(1, risk.trim());
            } else {
                ps = conn.prepareStatement("SELECT * FROM students ORDER BY id DESC");
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> s = new LinkedHashMap<>();
                s.put("id",               rs.getInt("id"));
                s.put("name",             rs.getString("name"));
                s.put("rollno",           rs.getString("rollno"));
                s.put("department",       rs.getString("department") != null ? rs.getString("department") : "MCA");
                s.put("attendance",       rs.getDouble("attendance"));
                s.put("total",            rs.getInt("total"));
                s.put("average",          rs.getDouble("average"));
                s.put("predicted_grade",  rs.getString("predicted_grade") != null ? rs.getString("predicted_grade") : "C");
                s.put("risk_level",       rs.getString("risk_level") != null ? rs.getString("risk_level") : "Low");
                students.add(s);
            }
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Database error: " + e.getMessage());
        }

        request.setAttribute("students", students);
        request.getRequestDispatcher("viewStudents.jsp").forward(request, response);
    }
}