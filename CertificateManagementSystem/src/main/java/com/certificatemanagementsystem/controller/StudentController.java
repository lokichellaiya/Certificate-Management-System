package com.certificatemanagementsystem.controller;


import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.util.List;
import java.nio.file.Path;
import java.nio.file.Paths;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.certificatemanagementsystem.model.CertificateRequest;
import com.certificatemanagementsystem.model.Student;
import com.certificatemanagementsystem.service.CertificateService;
import com.certificatemanagementsystem.service.StudentService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private CertificateService certificateService;

    // 1. Student Login Page
    @GetMapping("/login")
    public String loginForm() {
        return "student/login";
    }

    // ✅ FIXED: Correct mapping
    @PostMapping("/login")
    public String studentLogin(@RequestParam String studentId,
                               @RequestParam String password,
                               Model model,
                               HttpSession session) {
        Student student = studentService.getStudentByStudentId(studentId);

        if (student != null && student.getPassword().equals(password)) {
            session.setAttribute("studentId", student.getStudentId());
            return "redirect:/student/dashboard?studentId=" + studentId;
        } else {
            model.addAttribute("error", "Invalid credentials");
            return "student/login";
        }
    }

    @GetMapping("/dashboard")
    public String studentDashboard(HttpSession session, Model model) {
        String studentId = (String) session.getAttribute("studentId");
        if (studentId == null) {
            return "redirect:/student/login";
        }
        model.addAttribute("studentId", studentId);
        return "student/dashboard";
    }

    // 2. Apply for Certificate
    @GetMapping("/apply")
    public String applyForm(HttpSession session, Model model) {
        String studentId = (String) session.getAttribute("studentId");
        if (studentId == null) {
            return "redirect:/student/login";
        }
        model.addAttribute("studentId", studentId);
        return "student/apply-certificate";
    }

    @PostMapping("/apply")
    public String applySubmit(@RequestParam String certificateType,
                              HttpSession session,
                              Model model) {
        String studentId = (String) session.getAttribute("studentId");
        if (studentId == null) {
            return "redirect:/student/login";
        }

        CertificateRequest request = new CertificateRequest();
        request.setStudentId(studentId);
        request.setCertificateType(certificateType);
        certificateService.applyForCertificate(request);

        model.addAttribute("message", "Request submitted successfully!");
        model.addAttribute("studentId", studentId);
        return "student/dashboard";
    }

    // 3. View Status
    @GetMapping("/status")
    public String viewStatus(HttpSession session, Model model) {
        String studentId = (String) session.getAttribute("studentId");
        if (studentId == null) {
            return "redirect:/student/login";
        }

        List<CertificateRequest> requests = certificateService.getRequestsByStudentId(studentId);
        model.addAttribute("requests", requests);
        model.addAttribute("studentId", studentId);
        return "student/status";
    }

    // 4. Download Approved Certificate
    @GetMapping("/download/{id}")
    @ResponseBody
    public ResponseEntity<Resource> downloadPdf(@PathVariable Long id) throws Exception {
        CertificateRequest request = certificateService.getRequestById(id);
        File file = new File(request.getPdfFilePath());

        InputStreamResource resource = new InputStreamResource(new FileInputStream(file));

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + file.getName())
            .contentLength(file.length())
            .contentType(MediaType.APPLICATION_PDF)
            .body(resource);
    }
 


}



