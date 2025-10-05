package com.certificatemanagementsystem.service;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.springframework.stereotype.Service;

import com.certificatemanagementsystem.model.CertificateRequest;
import com.certificatemanagementsystem.model.Student;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfWriter;

@Service
public class PDFGeneratorService {

    public String generateCertificatePdf(CertificateRequest request, Student student) throws Exception {
        String certificateType = request.getCertificateType().toLowerCase();
        String fileName = student.getStudentId() + "_" + certificateType + "_" + request.getId() + ".pdf";
        String directory = "generated-certificates";

        File folder = new File(directory);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        String fullPath = directory + "/" + fileName;

        Document document;
        if (certificateType.equals("internship")) {
            document = new Document(PageSize.A4.rotate());
        } else if (certificateType.equals("id")) {
            document = new Document(PageSize.A7);   // Small ID card
        } else {
            document = new Document(PageSize.A4);
        }

        PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(fullPath));
        document.open();

        if (!certificateType.equals("id")) {
            PdfContentByte canvas = writer.getDirectContent();
            Rectangle border = new Rectangle(document.left(), document.bottom(), document.right(), document.top());
            border.setBorder(Rectangle.BOX);
            border.setBorderWidth(2);
            border.setBorderColor(BaseColor.GRAY);
            canvas.rectangle(border);
        }

        if (!certificateType.equals("id")) {
            try {
                Image logo = Image.getInstance("src/main/resources/static/images/collegelogo.png");
                logo.scaleToFit(80, 80);
                logo.setAlignment(Image.ALIGN_CENTER);
                document.add(logo);
            } catch (Exception e) {
                System.out.println("Logo not found, skipping...");
            }

            Font collegeFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, BaseColor.DARK_GRAY);
            Font addressFont = new Font(Font.FontFamily.HELVETICA, 12);

            Paragraph college = new Paragraph("ABC College of Engineering", collegeFont);
            college.setAlignment(Element.ALIGN_CENTER);
            document.add(college);

            Paragraph address = new Paragraph("123 College Road, Tech City, India", addressFont);
            address.setAlignment(Element.ALIGN_CENTER);
            document.add(address);

            document.add(Chunk.NEWLINE);
        }

        switch (certificateType) {
            case "bonafide":
                generateBonafideCertificate(document, student);
                addFooter(document);
                break;

            case "internship":
                generateInternshipCertificate(document, student);
                addFooter(document);
                break;

            case "id":
                generateIdCardCertificate(document, student, writer);
                break;

            default:
                document.add(new Paragraph("Invalid certificate type"));
        }

        document.close();
        writer.close();
        return fullPath;
    }

    // ---------- BONAFIDE ----------
    private void generateBonafideCertificate(Document document, Student student) throws Exception {
        Font titleFont = new Font(Font.FontFamily.TIMES_ROMAN, 22, Font.BOLD, BaseColor.BLUE);
        Font textFont = new Font(Font.FontFamily.TIMES_ROMAN, 14);
        Font boldFont = new Font(Font.FontFamily.TIMES_ROMAN, 14, Font.BOLD);

        Paragraph title = new Paragraph("BONAFIDE CERTIFICATE\n\n", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        Paragraph content = new Paragraph();
        content.setAlignment(Element.ALIGN_JUSTIFIED);
        content.setSpacingBefore(10);
        content.setSpacingAfter(10);

        content.add(new Chunk("This is to certify that ", textFont));
        content.add(new Chunk(student.getName(), boldFont));
        content.add(new Chunk(" (Student ID: " + student.getStudentId() + "), is a bonafide student of our institution enrolled in the academic year 2024-2025.\n\n", textFont));
        content.add(new Chunk("Email: " + student.getEmail() + "\n", textFont));
        content.add(new Chunk("This certificate is issued upon request for academic or official purposes.\n", textFont));

        document.add(content);
    }

    // ---------- INTERNSHIP ----------
    private void generateInternshipCertificate(Document document, Student student) throws Exception {
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 22, Font.BOLD, BaseColor.DARK_GRAY);
        Font textFont = new Font(Font.FontFamily.HELVETICA, 13);
        Font boldFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);

        Paragraph title = new Paragraph("INTERNSHIP COMPLETION CERTIFICATE\n\n", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        Paragraph content = new Paragraph();
        content.setSpacingBefore(10);
        content.setSpacingAfter(10);
        content.setAlignment(Element.ALIGN_JUSTIFIED);

        content.add(new Chunk("This is to certify that ", textFont));
        content.add(new Chunk(student.getName(), boldFont));
        content.add(new Chunk(" (Student ID: " + student.getStudentId() + ") has successfully completed an internship program at ", textFont));
        content.add(new Chunk("XYZ Technologies Pvt. Ltd.", boldFont));
        content.add(new Chunk(" during the period June - July 2025.\n\n", textFont));
        content.add(new Chunk("Email: " + student.getEmail() + "\n", textFont));
        content.add(new Chunk("This certificate is issued as a proof of internship completion.\n", textFont));

        document.add(content);
    }

    // ---------- ID CARD ----------
    private void generateIdCardCertificate(Document document, Student student, PdfWriter writer) throws Exception {
        Font collegeFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.BLUE);
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);
        Font textFont = new Font(Font.FontFamily.COURIER, 9);
        Font labelFont = new Font(Font.FontFamily.COURIER, 9, Font.BOLD);

        // College Logo
        try {
            Image logo = Image.getInstance("src/main/resources/static/images/collegelogo.png");
            logo.scaleAbsolute(30, 30);
            logo.setAlignment(Image.ALIGN_CENTER);
            document.add(logo);
        } catch (Exception e) {
            System.out.println("Logo not found in ID card.");
        }

        Paragraph college = new Paragraph("ABC College of Engineering\n\n", collegeFont);
        college.setAlignment(Element.ALIGN_CENTER);
        document.add(college);

        // Student Photo Circle
        try {
            Image photo = Image.getInstance("src/main/resources/static/images/student-photo.png"); // student photo
            photo.scaleAbsolute(60, 60);
            float x = (document.right() + document.left()) / 2 - 30;
            float y = document.top() - 120;

            PdfContentByte canvas = writer.getDirectContent();
            canvas.setColorStroke(BaseColor.BLACK);
            canvas.circle(x + 30, y + 30, 30);  // Circle border
            canvas.stroke();

            photo.setAbsolutePosition(x, y);
            document.add(photo);

        } catch (Exception e) {
            System.out.println("Student photo not found, skipping photo.");
        }

        document.add(Chunk.NEWLINE);

        Paragraph title = new Paragraph("STUDENT ID CARD\n\n", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        Paragraph content = new Paragraph();
        content.setAlignment(Element.ALIGN_LEFT);
        content.setSpacingBefore(5);

        content.add(new Chunk("Name: ", labelFont));
        content.add(new Chunk(student.getName() + "\n", textFont));
        content.add(new Chunk("Student ID: ", labelFont));
        content.add(new Chunk(student.getStudentId() + "\n", textFont));
        content.add(new Chunk("Email: ", labelFont));
        content.add(new Chunk(student.getEmail() + "\n", textFont));
        content.add(new Chunk("Valid: 2024-2025", textFont));

        document.add(content);
    }

    // ---------- FOOTER ----------
    private void addFooter(Document document) throws DocumentException {
        Font textFont = new Font(Font.FontFamily.TIMES_ROMAN, 12);
        Font dateFont = new Font(Font.FontFamily.TIMES_ROMAN, 12, Font.BOLD);

        document.add(Chunk.NEWLINE);
        Paragraph date = new Paragraph("Date: " + new SimpleDateFormat("dd-MM-yyyy").format(new Date()), dateFont);
        date.setAlignment(Element.ALIGN_LEFT);
        document.add(date);

        try {
            Image signature = Image.getInstance("src/main/resources/static/images/signature.png");
            signature.scaleAbsolute(100, 50);
            signature.setAlignment(Image.ALIGN_RIGHT);
            document.add(signature);

            Paragraph signer = new Paragraph("Principal / Director", textFont);
            signer.setAlignment(Element.ALIGN_RIGHT);
            document.add(signer);
        } catch (Exception e) {
            System.out.println("Signature not found, skipping signature.");
        }
    }
}
