package com.certificatemanagementsystem.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import com.certificatemanagementsystem.model.Student;

public interface StudentRepository extends JpaRepository<Student, String> {
	    Student findByStudentId(String studentId); // Optional helper method
}



