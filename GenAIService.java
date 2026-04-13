package com.student.aistudentanalytics.service;

import com.student.aistudentanalytics.entity.Student;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

@Service
public class GenAIService {

    private static final String GEMINI_KEY = "AIzaSyC97iGiHFXEG0zdBQxB1M1LyZtg-OFo8nM";

    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=";

    public static class GenAIResult {
        public int studentId;
        public String predictedGrade;
        public String riskLevel;
        public int aiScore;
        public String detailedReport;
        public String parentMessage;
        public String motivationQuote;
        public String[] recommendations;
        public String trend;
        public String trendReason;
        public boolean fromAI;

        public String getAiScoreGrade() {
            if (aiScore >= 85) return "Excellent";
            if (aiScore >= 70) return "Good";
            if (aiScore >= 55) return "Average";
            return "Needs Improvement";
        }
    }

    public GenAIResult analyzeStudent(Student s, int[] classAvg) {

        // Calculate trend from previousAvg vs current average
        double diff = s.getAverage() - s.getPreviousAvg();
        String trend;
        String trendReason;

        if (diff >= 3) {
            trend = "Improving";
            trendReason = "Average rose by " + String.format("%.1f", diff) + " points vs last term";
        } else if (diff <= -3) {
            trend = "Declining";
            trendReason = "Average dropped by " + String.format("%.1f", Math.abs(diff)) + " points vs last term";
        } else {
            trend = "Stable";
            trendReason = "Performance is consistent with last term";
        }

        try {
            String prompt = buildPrompt(s);
            String rawResponse = callGemini(prompt);

            // ✅ DIAGNOSTIC LOG — check your Spring Boot console for this output
            System.out.println("===== GEMINI RAW RESPONSE START =====");
            System.out.println(rawResponse);
            System.out.println("===== GEMINI RAW RESPONSE END =====");

            if (rawResponse != null && !rawResponse.isEmpty()) {
                GenAIResult result = new GenAIResult();
                result.studentId = s.getId();
                result.trend = trend;
                result.trendReason = trendReason;

                extractAIResponse(rawResponse, result, s);
                result.fromAI = true;

                return result;
            } else {
                System.out.println("===== GEMINI RETURNED EMPTY RESPONSE =====");
            }

        } catch (Exception e) {
            System.out.println("===== GEMINI CALL EXCEPTION =====");
            e.printStackTrace();
        }

        GenAIResult fallbackResult = fallback(s);
        fallbackResult.trend = trend;
        fallbackResult.trendReason = trendReason;
        return fallbackResult;
    }

    private String buildPrompt(Student s) {
        return "You are an academic advisor. Analyze this student and give exactly 3 short actionable recommendations.\n\n"
                + "Student: " + s.getName() + "\n"
                + "Average: " + s.getAverage() + "%\n"
                + "Attendance: " + s.getAttendance() + "%\n"
                + "Study Hours/week: " + s.getStudyHours() + "\n"
                + "Math: " + s.getMath() + ", Science: " + s.getScience()
                + ", English: " + s.getEnglish() + ", Computer: " + s.getComputer()
                + ", Social: " + s.getSocial() + "\n"
                + "Assignment Score: " + s.getAssignmentScore() + "/10\n"
                + "Risk Level: " + s.getRiskLevel() + "\n\n"
                + "Rules: Write exactly 3 sentences. Separate each sentence with a period. "
                + "No bullet points, no numbers, no newlines. Plain text only. Keep each sentence under 20 words.";
    }

    private String callGemini(String prompt) throws Exception {

        // Safely escape the prompt for embedding in a JSON string
        String safePrompt = prompt
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");

        String body = "{\"contents\":[{\"parts\":[{\"text\":\"" + safePrompt + "\"}]}]}";

        URL url = new URL(GEMINI_URL + GEMINI_KEY);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(20000);
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }

        int statusCode = conn.getResponseCode();
        System.out.println("===== GEMINI HTTP STATUS: " + statusCode + " =====");

        InputStream stream = (statusCode >= 200 && statusCode < 300)
                ? conn.getInputStream()
                : conn.getErrorStream();

        BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
        StringBuilder response = new StringBuilder();
        String line;

        while ((line = br.readLine()) != null) {
            response.append(line);
        }

        br.close();
        return response.toString();
    }

    private void extractAIResponse(String jsonText, GenAIResult r, Student s) {

        try {
            // Try both spacing variants Gemini may return
            String key = "\"text\": \"";
            int start = jsonText.indexOf(key);

            if (start == -1) {
                key = "\"text\":\"";
                start = jsonText.indexOf(key);
            }

            if (start == -1) {
                System.out.println("===== Could not find 'text' key in Gemini response =====");
                System.out.println("Full response: " + jsonText);
                setDefaults(r, s, "AI response not found. Check console logs.");
                return;
            }

            start += key.length();

            // ✅ Walk char-by-char to correctly handle escaped characters inside the JSON string.
            // The old bug: indexOf('"', start) stopped at the FIRST escaped quote inside the text,
            // returning an empty or near-empty string before even reaching real content.
            StringBuilder extracted = new StringBuilder();
            int i = start;

            while (i < jsonText.length()) {
                char c = jsonText.charAt(i);

                if (c == '\\' && i + 1 < jsonText.length()) {
                    char next = jsonText.charAt(i + 1);
                    switch (next) {
                        case 'n':  extracted.append('\n');  break;
                        case 't':  extracted.append('\t');  break;
                        case 'r':  extracted.append('\r');  break;
                        case '"':  extracted.append('"');   break;
                        case '\\': extracted.append('\\');  break;
                        default:   extracted.append(next);  break;
                    }
                    i += 2;
                } else if (c == '"') {
                    break; // real unescaped closing quote — end of JSON string value
                } else {
                    extracted.append(c);
                    i++;
                }
            }

            String aiOutput = extracted.toString().trim();
            System.out.println("===== EXTRACTED AI TEXT: " + aiOutput + " =====");

            if (aiOutput.isEmpty()) {
                setDefaults(r, s, "AI returned empty text. Please try again.");
                return;
            }

            r.detailedReport = aiOutput;

            // Split by period into individual recommendations
            String[] rawRecs = aiOutput.split("\\.");
            java.util.List<String> cleanRecs = new java.util.ArrayList<>();

            for (String rec : rawRecs) {
                String trimmed = rec.trim();
                if (!trimmed.isEmpty()) {
                    cleanRecs.add(trimmed);
                }
            }

            r.recommendations = cleanRecs.isEmpty()
                    ? new String[]{aiOutput}
                    : cleanRecs.toArray(new String[0]);

            // Parent message based on risk
            String risk = s.getRiskLevel() != null ? s.getRiskLevel() : "Medium";
            if ("High".equalsIgnoreCase(risk)) {
                r.parentMessage = "Your child needs immediate academic support. Please arrange extra tutoring and monitor daily study habits closely.";
            } else if ("Medium".equalsIgnoreCase(risk)) {
                r.parentMessage = "Your child is progressing but has room to improve. Encourage consistent study and attend parent-teacher meetings.";
            } else {
                r.parentMessage = "Your child is performing well! Keep encouraging them and ensure they maintain this positive momentum.";
            }

            // Motivation quote based on average
            double avg = s.getAverage();
            if (avg >= 85) {
                r.motivationQuote = "Excellence is not a destination but a continuous journey that never ends.";
            } else if (avg >= 70) {
                r.motivationQuote = "Success is the sum of small efforts repeated day in and day out.";
            } else {
                r.motivationQuote = "It does not matter how slowly you go as long as you do not stop.";
            }

            // Compute AI score and grade from average
            if (avg >= 85) {
                r.aiScore = 88; r.riskLevel = "Low";    r.predictedGrade = "A";
            } else if (avg >= 70) {
                r.aiScore = 72; r.riskLevel = "Low";    r.predictedGrade = "B";
            } else if (avg >= 55) {
                r.aiScore = 60; r.riskLevel = "Medium"; r.predictedGrade = "B";
            } else {
                r.aiScore = 45; r.riskLevel = "High";   r.predictedGrade = "C";
            }

        } catch (Exception e) {
            System.out.println("===== EXCEPTION IN extractAIResponse =====");
            e.printStackTrace();
            setDefaults(r, s, "AI parsing failed: " + e.getMessage());
        }
    }

    private void setDefaults(GenAIResult r, Student s, String reportMsg) {
        r.detailedReport  = reportMsg;
        r.recommendations = new String[]{"Try again later"};
        r.parentMessage   = "Please monitor your child's progress and encourage regular study.";
        r.motivationQuote = "Every day is a new beginning.";
        r.aiScore         = 50;
        r.riskLevel       = s.getRiskLevel()      != null ? s.getRiskLevel()      : "Medium";
        r.predictedGrade  = s.getPredictedGrade() != null ? s.getPredictedGrade() : "B";
    }

    private GenAIResult fallback(Student s) {

        GenAIResult r = new GenAIResult();
        r.studentId = s.getId();
        r.fromAI = false;

        double avg = s.getAverage();

        if (avg >= 85) {
            r.detailedReport  = "Student is performing excellently. Maintain current study habits and explore advanced topics.";
            r.recommendations = new String[]{
                "Keep up the excellent work and aim for consistent high scores",
                "Explore advanced topics and competitive exams to challenge yourself",
                "Help peers and participate in academic clubs to broaden skills"
            };
            r.aiScore        = 88;
            r.riskLevel      = "Low";
            r.predictedGrade = "A";
            r.parentMessage  = "Your child is performing exceptionally well! Encourage participation in advanced programs.";
            r.motivationQuote = "Excellence is not a destination but a continuous journey that never ends.";

        } else if (avg >= 70) {
            r.detailedReport  = "Student is performing well but can improve further with focused effort.";
            r.recommendations = new String[]{
                "Increase daily study hours to at least 2 hours for consistent improvement",
                "Focus on weaker subjects with targeted practice problems",
                "Maintain strong attendance and submit all assignments on time"
            };
            r.aiScore        = 72;
            r.riskLevel      = "Low";
            r.predictedGrade = "B";
            r.parentMessage  = "Your child is doing well. Encourage them to dedicate more time to weaker subjects.";
            r.motivationQuote = "Success is the sum of small efforts repeated day in and day out.";

        } else {
            r.detailedReport  = "Student requires focused improvement. Immediate action recommended.";
            r.recommendations = new String[]{
                "Attend all classes and improve attendance to above 90%",
                "Dedicate minimum 3 hours daily to study with focus on core subjects",
                "Seek teacher support for subjects scoring below 60%"
            };
            r.aiScore        = 45;
            r.riskLevel      = "High";
            r.predictedGrade = "C";
            r.parentMessage  = "Your child needs immediate academic support. Please arrange extra tutoring and monitor daily study habits.";
            r.motivationQuote = "It does not matter how slowly you go as long as you do not stop.";
        }

        return r;
    }
}