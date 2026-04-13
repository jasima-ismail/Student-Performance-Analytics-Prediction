package com.student.aistudentanalytics.controller;

import com.student.aistudentanalytics.entity.Student;
import com.student.aistudentanalytics.service.StudentService;
import com.student.aistudentanalytics.service.GenAIService.GenAIResult;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;

@Controller
public class PdfController {

    @Autowired
    private StudentService service;

    @GetMapping("/generate-pdf/{id}")
    public void generatePDF(@PathVariable int id, HttpServletResponse response) {

        try {
            Student student = service.getById(id).orElse(null);
            if (student == null) return;

            GenAIResult ai = service.analyzeStudent(student);

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=student_report.pdf");

            OutputStream out = response.getOutputStream();
            Document document = new Document();

            PdfWriter.getInstance(document, out);
            document.open();

            // Fonts
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Font sectionFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);
            Font bodyFont = new Font(Font.FontFamily.HELVETICA, 12);

            // Title
            document.add(new Paragraph("AI Student Performance Report", titleFont));
            document.add(new Paragraph("\n"));

            // Student Details
            document.add(new Paragraph("Name: " + student.getName(), bodyFont));
            document.add(new Paragraph("Roll No: " + student.getRollno(), bodyFont));
            document.add(new Paragraph("Average: " + student.getAverage(), bodyFont));
            document.add(new Paragraph("Attendance: " + student.getAttendance(), bodyFont));
            document.add(new Paragraph("\n"));

            document.add(new Paragraph("Detailed Report", sectionFont));
            document.add(new Paragraph(ai.detailedReport, bodyFont));
            document.add(new Paragraph("\n"));

            document.add(new Paragraph("Recommendations", sectionFont));
            if (ai.recommendations != null) {
                for (String rec : ai.recommendations) {
                    document.add(new Paragraph("- " + rec, bodyFont));
                }
            }
            document.add(new Paragraph("\n"));

            document.add(new Paragraph("Parent Message", sectionFont));
            document.add(new Paragraph(ai.parentMessage, bodyFont));
            document.add(new Paragraph("\n"));

            document.add(new Paragraph("Motivation", sectionFont));
            document.add(new Paragraph(ai.motivationQuote, bodyFont));
            document.add(new Paragraph("\n"));

            document.add(new Paragraph("AI Score: " + ai.aiScore + " (" + ai.getAiScoreGrade() + ")", bodyFont));

            document.close();
            out.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}