package com.student.aistudentanalytics.service;

import com.student.aistudentanalytics.entity.Student;
import com.student.aistudentanalytics.repository.StudentRepository;
import com.student.aistudentanalytics.service.GenAIService.GenAIResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    @Autowired
    private StudentRepository repository;

    @Autowired
    private GenAIService genAIService;

    // ── CRUD ──
    public List<Student> getAllStudents()           { return repository.findAll(); }
    public Optional<Student> getById(int id)       { return repository.findById(id); }
    public void deleteById(int id)                 { repository.deleteById(id); }
    public long getTotalCount()                    { return repository.count(); }

    public List<Student> getByRisk(String risk) {
        return repository.findByRiskLevel(risk);
    }

    public List<Student> search(String q) {
        return repository.findByNameContainingIgnoreCaseOrRollnoContainingIgnoreCase(q, q);
    }

    public Double getOverallAverage() {
        Double avg = repository.getOverallAverage();
        return avg != null ? avg : 0.0;
    }

    public List<Object[]> getRiskDistribution() {
        return repository.countByRiskLevel();
    }

    public Object[] getSubjectAverages() {
        List<Object[]> result = repository.getSubjectAverages();
        return (result != null && !result.isEmpty()) ? result.get(0) : new Object[5];
    }

    public int[] getClassAverageMarks() {
        Object[] avgs = getSubjectAverages();
        int[] result = new int[5];
        for (int i = 0; i < 5; i++) {
            result[i] = (avgs[i] != null) ? ((Number) avgs[i]).intValue() : 0;
        }
        return result;
    }

    // ── Save student with grade/risk calculation ──
    public Student saveStudent(Student s) {
        int total = s.getMath() + s.getScience() + s.getEnglish() + s.getComputer() + s.getSocial();
        double avg = total / 5.0;
        s.setTotal(total);
        s.setAverage(avg);
        s.setPredictedGrade(calcGrade(avg, s.getAttendance(), s.getStudyHours()));
        s.setRiskLevel(calcRisk(avg, s.getAttendance(), s.getStudyHours(), s.getAssignmentScore()));
        return repository.save(s);
    }

    // ── GenAI analysis (called by controller and API) ──
    public GenAIResult analyzeStudent(int id) {
        Student student = repository.findById(id).orElse(null);
        if (student == null) return null;
        int[] classAvg = getClassAverageMarks();
        GenAIResult result = genAIService.analyzeStudent(student, classAvg);
        result.studentId = student.getId();
        return result;
    }

    public GenAIResult analyzeStudent(Student student) {
        int[] classAvg = getClassAverageMarks();
        GenAIResult result = genAIService.analyzeStudent(student, classAvg);
        result.studentId = student.getId();
        return result;
    }

    // ── Grade & Risk logic (used for initial save only) ──
    private String calcGrade(double avg, double att, int study) {
        if (avg >= 85 && att >= 80 && study >= 12) return "A+";
        if (avg >= 75 && att >= 75)                return "A";
        if (avg >= 60 && att >= 65)                return "B";
        if (avg >= 45)                             return "C";
        return "F";
    }

    private String calcRisk(double avg, double att, int study, int assign) {
        if (avg < 40 || att < 50 || study < 3)  return "High";
        if (avg < 55 || att < 65 || assign < 4) return "High";
        if (avg < 70 || att < 75 || study < 8)  return "Medium";
        return "Low";
    }
}