package com.student.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/GetStudentServlet")
public class GetStudentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM students WHERE id=?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                out.print("{");
                out.print("\"id\":"               + rs.getInt("id")                              + ",");
                out.print("\"name\":\""            + escape(rs.getString("name"))                 + "\",");
                out.print("\"rollno\":\""           + escape(rs.getString("rollno"))               + "\",");
                out.print("\"average\":"           + rs.getDouble("average")                      + ",");
                out.print("\"attendance\":"        + rs.getDouble("attendance")                   + ",");
                out.print("\"study_hours\":"       + rs.getInt("study_hours")                     + ",");
                out.print("\"predicted_grade\":\"" + escape(rs.getString("predicted_grade"))      + "\",");
                out.print("\"risk_level\":\""      + escape(rs.getString("risk_level"))           + "\",");
                out.print("\"math\":"              + rs.getInt("math")                            + ",");
                out.print("\"science\":"           + rs.getInt("science")                         + ",");
                out.print("\"english\":"           + rs.getInt("english")                         + ",");
                out.print("\"computer\":"          + rs.getInt("computer")                        + ",");
                out.print("\"social\":"            + rs.getInt("social")                          + ",");
                out.print("\"assignment_score\":"  + rs.getInt("assignment_score")                + ",");
                out.print("\"internal_marks\":"    + rs.getInt("internal_marks")                  + ",");
                out.print("\"previous_avg\":"      + rs.getDouble("previous_avg"));
                out.print("}");
            } else {
                out.print("{\"error\":\"Student not found\"}");
            }
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"error\":\"" + escape(e.getMessage()) + "\"}");
        }
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
