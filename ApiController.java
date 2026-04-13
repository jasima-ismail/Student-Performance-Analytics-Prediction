package com.student.aistudentanalytics.controller;

import com.student.aistudentanalytics.entity.Student;
import com.student.aistudentanalytics.service.StudentService;
import com.student.aistudentanalytics.service.GenAIService.GenAIResult;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ApiController {

    @Autowired
    private StudentService service;

    @GetMapping("/students")
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(service.getAllStudents());
    }

    @GetMapping("/students/{id}")
    public ResponseEntity<?> getStudent(@PathVariable int id) {
        return service.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/student/{id}")
    public ResponseEntity<?> getStudentAlt(@PathVariable int id) {
        return getStudent(id);
    }

    @PostMapping("/students")
    public ResponseEntity<Student> addStudent(@RequestBody Student student) {
        return ResponseEntity.ok(service.saveStudent(student));
    }

    @DeleteMapping("/students/{id}")
    public ResponseEntity<Map<String, String>> deleteStudent(@PathVariable int id) {
        service.deleteById(id);

        Map<String, String> response = new HashMap<>();
        response.put("status", "deleted");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/students/risk/{level}")
    public ResponseEntity<List<Student>> getByRisk(@PathVariable String level) {
        return ResponseEntity.ok(service.getByRisk(level));
    }

    @GetMapping("/students/search")
    public ResponseEntity<List<Student>> search(@RequestParam String q) {
        return ResponseEntity.ok(service.search(q));
    }

    @GetMapping("/dashboard/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {

        Map<String, Object> stats = new LinkedHashMap<>();

        stats.put("totalStudents", service.getTotalCount());
        stats.put("overallAverage", String.format("%.1f", service.getOverallAverage()));

        // Risk distribution
        Map<String, Long> riskCounts = new HashMap<>();
        riskCounts.put("High", 0L);
        riskCounts.put("Medium", 0L);
        riskCounts.put("Low", 0L);

        for (Object[] row : service.getRiskDistribution()) {
            riskCounts.put((String) row[0], (Long) row[1]);
        }

        stats.put("riskCounts", riskCounts);

        // Subject averages
        Object[] avgs = service.getSubjectAverages();

        if (avgs != null && avgs[0] != null) {
            Map<String, String> subjects = new LinkedHashMap<>();

            subjects.put("Math", String.format("%.1f", avgs[0]));
            subjects.put("Science", String.format("%.1f", avgs[1]));
            subjects.put("English", String.format("%.1f", avgs[2]));
            subjects.put("Computer", String.format("%.1f", avgs[3]));
            subjects.put("Social", String.format("%.1f", avgs[4]));

            stats.put("subjectAverages", subjects);
        }

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/ai/analyze/{id}")
    public ResponseEntity<?> analyzeStudent(@PathVariable int id) {

        GenAIResult result = service.analyzeStudent(id);

        if (result == null) {
            return ResponseEntity.notFound().build();
        }

        // Build clean response
        Map<String, Object> response = new LinkedHashMap<>();

        response.put("studentId",      result.studentId);
        response.put("predictedGrade", result.predictedGrade);
        response.put("riskLevel",      result.riskLevel);
        response.put("aiScore",        result.aiScore);
        response.put("aiScoreGrade",   result.getAiScoreGrade());

        response.put("detailedReport",  result.detailedReport);
        response.put("recommendations", result.recommendations);
        response.put("parentMessage",   result.parentMessage);
        response.put("motivationQuote", result.motivationQuote);

        // ✅ FIX: Added trend and trendReason so the frontend trend box renders correctly
        response.put("trend",       result.trend       != null ? result.trend       : "Stable");
        response.put("trendReason", result.trendReason != null ? result.trendReason : "No trend data available");

        response.put("fromAI",    result.fromAI);
        response.put("poweredBy", result.fromAI ? "Google Gemini AI" : "Fallback Logic");

        return ResponseEntity.ok(response);
    }
}