package com.student.aistudentanalytics.repository;

import com.student.aistudentanalytics.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Integer> {

    List<Student> findByRiskLevel(String riskLevel);

    List<Student> findByNameContainingIgnoreCaseOrRollnoContainingIgnoreCase(String name, String rollno);

    @Query("SELECT s.riskLevel, COUNT(s) FROM Student s GROUP BY s.riskLevel")
    List<Object[]> countByRiskLevel();

    @Query("SELECT AVG(s.math), AVG(s.science), AVG(s.english), AVG(s.computer), AVG(s.social) FROM Student s")
    List<Object[]> getSubjectAverages();

    @Query("SELECT AVG(s.average) FROM Student s")
    Double getOverallAverage();
}