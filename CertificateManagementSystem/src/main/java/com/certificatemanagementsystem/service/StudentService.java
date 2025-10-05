package com.certificatemanagementsystem.service;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.certificatemanagementsystem.model.Student;
import com.certificatemanagementsystem.repository.StudentRepository;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    public boolean validateLogin(String studentId, String password) {
        Student student = studentRepository.findByStudentId(studentId);
        return student != null && student.getPassword().equals(password);
    }

    public Student getStudentByStudentId(String studentId) {
        return studentRepository.findByStudentId(studentId);
    }
    public Student getStudentById(String studentId) {
        return studentRepository.findByStudentId(studentId);
    }

}



