package com.student.aistudentanalytics.controller;

import com.student.aistudentanalytics.entity.Student;
import com.student.aistudentanalytics.service.StudentService;
import com.student.aistudentanalytics.service.GenAIService.GenAIResult;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.util.ArrayList;

@Controller
public class StudentController {

    @Autowired
    private StudentService service;

    @GetMapping("/")
    public String dashboard(Model model) {

        model.addAttribute("students", service.getAllStudents());
        model.addAttribute("totalStudents", service.getTotalCount());
        model.addAttribute("avgScore", service.getOverallAverage());
        model.addAttribute("recentStudents",
                service.getAllStudents() != null ? service.getAllStudents() : new ArrayList<>());

        model.addAttribute("user", "Admin");

        return "dashboard";
    }

    @GetMapping("/students/add")
public String showAddStudentForm(Model model) {
    model.addAttribute("student", new Student());
    model.addAttribute("user", "Admin");   
    return "addStudent"; 
}


@PostMapping("/add")
public String addStudent(@ModelAttribute Student student) {
    service.saveStudent(student);
    return "redirect:/";
}

    @GetMapping("/students")
public String showAllStudents(Model model) {
    model.addAttribute("students", service.getAllStudents());
    model.addAttribute("user", "Admin");   // 🔥 ADD THIS
    return "students";
}

    @GetMapping("/advisor")
    public String advisorPage(Model model) {
        model.addAttribute("students", service.getAllStudents());
        return "advisor";
    }

    @GetMapping("/analyze/{id}")
    public String analyzeStudent(@PathVariable int id, Model model) {

        Student student = service.getById(id).orElse(null);
        if (student == null) return "redirect:/";

        GenAIResult ai = service.analyzeStudent(student);

        model.addAttribute("student", student);
        model.addAttribute("ai", ai);

        return "advisor";
    }

    @GetMapping("/pdf/{id}")
    public void generatePDF(@PathVariable int id, HttpServletResponse response) {

        try {
            Student student = service.getById(id).orElse(null);
            if (student == null) return;

            GenAIResult ai = service.analyzeStudent(student);

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=report.pdf");

            OutputStream out = response.getOutputStream();
            Document doc = new Document();

            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Font sectionFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);
            Font bodyFont = new Font(Font.FontFamily.HELVETICA, 12);

            // Title
            doc.add(new Paragraph("Student AI Performance Report", titleFont));
            doc.add(new Paragraph("\n"));

            // Student Info
            doc.add(new Paragraph("Name: " + student.getName(), bodyFont));
            doc.add(new Paragraph("Average: " + student.getAverage(), bodyFont));
            doc.add(new Paragraph("Attendance: " + student.getAttendance(), bodyFont));
            doc.add(new Paragraph("\n"));

            // AI Report
            doc.add(new Paragraph("Detailed Report:", sectionFont));
            doc.add(new Paragraph(ai.detailedReport, bodyFont));
            doc.add(new Paragraph("\n"));

            // Recommendations
            doc.add(new Paragraph("Recommendations:", sectionFont));
            if (ai.recommendations != null) {
                for (String rec : ai.recommendations) {
                    doc.add(new Paragraph("- " + rec, bodyFont));
                }
            }

            doc.add(new Paragraph("\n"));

            // Parent Message
            doc.add(new Paragraph("Parent Message:", sectionFont));
            doc.add(new Paragraph(ai.parentMessage, bodyFont));

            doc.add(new Paragraph("\n"));

            // Motivation
            doc.add(new Paragraph("Motivation:", sectionFont));
            doc.add(new Paragraph(ai.motivationQuote, bodyFont));

            doc.add(new Paragraph("\n"));

            // Score
            doc.add(new Paragraph("AI Score: " + ai.aiScore + " (" + ai.getAiScoreGrade() + ")", bodyFont));

            doc.close();
            out.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}