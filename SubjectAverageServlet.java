package com.student.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/SubjectAverageServlet")
public class SubjectAverageServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            Connection conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT AVG(math), AVG(science), AVG(english), AVG(computer), AVG(social) FROM students"
            );

            if (rs.next()) {
                out.print("{");
                out.print("\"labels\":[\"Math\",\"Science\",\"English\",\"Computer\",\"Social\"],");
                out.print("\"values\":[");
                out.print(String.format("%.1f", rs.getDouble(1)) + ",");
                out.print(String.format("%.1f", rs.getDouble(2)) + ",");
                out.print(String.format("%.1f", rs.getDouble(3)) + ",");
                out.print(String.format("%.1f", rs.getDouble(4)) + ",");
                out.print(String.format("%.1f", rs.getDouble(5)));
                out.print("]}");
            } else {
                out.print("{\"labels\":[],\"values\":[]}");
            }
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
