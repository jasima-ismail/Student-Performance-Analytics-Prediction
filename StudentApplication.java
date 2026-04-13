package com.student.aistudentanalytics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StudentApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudentApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("  AI Student Analytics - Phase 3");
        System.out.println("  Spring Boot + Hibernate + GenAI");
        System.out.println("  http://localhost:8082");
        System.out.println("========================================\n");
    }
}