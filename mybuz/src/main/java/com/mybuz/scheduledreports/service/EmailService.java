package com.mybuz.scheduledreports.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.scheduledreports.model.ScheduledReport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.nio.file.Path;
import java.util.List;

@Service("scheduledReportsEmailService")
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Value("${spring.mail.from:noreply@mybuz.com}")
    private String fromEmail;
    
    public boolean sendReportEmail(ScheduledReport scheduledReport, Path reportFile) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            
            // Parse recipient emails
            List<String> recipients = objectMapper.readValue(
                scheduledReport.getRecipientEmails(),
                new TypeReference<List<String>>() {}
            );
            
            helper.setTo(recipients.toArray(new String[0]));
            helper.setFrom(fromEmail);
            helper.setSubject(scheduledReport.getEmailSubject() != null 
                ? scheduledReport.getEmailSubject() 
                : "Scheduled Report: " + scheduledReport.getScheduleName());
            helper.setText(scheduledReport.getEmailBody() != null 
                ? scheduledReport.getEmailBody() 
                : "Please find the attached scheduled report.");
            
            // Attach report file
            FileSystemResource file = new FileSystemResource(reportFile.toFile());
            helper.addAttachment(reportFile.getFileName().toString(), file);
            
            mailSender.send(message);
            return true;
            
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}

