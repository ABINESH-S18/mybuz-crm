package com.mybuz.email.service;

import com.mybuz.email.dto.EmailDTO;
import com.mybuz.email.model.Email;
import com.mybuz.email.repository.EmailRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("emailEmailService")
@Transactional
public class EmailService {
    
    @Autowired
    private EmailRepository emailRepository;
    
    @Autowired(required = false)
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.from:noreply@mybuz.com}")
    private String defaultFromAddress;
    
    public List<EmailDTO> findAll() {
        return emailRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<EmailDTO> findById(UUID id) {
        return emailRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public List<EmailDTO> findByEmailAddress(String emailAddress) {
        return emailRepository.findByEmailAddress(emailAddress).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<EmailDTO> findByRelatedEntity(String module, UUID relatedId) {
        return emailRepository.findByRelatedEntity(module, relatedId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<EmailDTO> findBySentBy(UUID userId) {
        return emailRepository.findBySentBy(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<EmailDTO> search(String searchTerm) {
        return emailRepository.searchEmails(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<EmailDTO> findByStatus(String status) {
        return emailRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<EmailDTO> findByEmailType(String emailType) {
        return emailRepository.findByEmailType(emailType).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<EmailDTO> findUnread() {
        return emailRepository.findUnreadEmails().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<EmailDTO> findStarred() {
        return emailRepository.findStarredEmails().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<EmailDTO> findImportant() {
        return emailRepository.findImportantEmails().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public EmailDTO create(EmailDTO emailDTO) {
        Email email = convertToEntity(emailDTO);
        email = emailRepository.save(email);
        return convertToDTO(email);
    }
    
    public EmailDTO sendEmail(EmailDTO emailDTO) {
        Email email = convertToEntity(emailDTO);
        email.setEmailType("Outbound");
        email.setStatus("Draft");
        
        // Send email if mail sender is configured
        if (mailSender != null && emailDTO.getToAddresses() != null && !emailDTO.getToAddresses().isEmpty()) {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true);
                
                helper.setFrom(email.getFromAddress() != null ? email.getFromAddress() : defaultFromAddress);
                helper.setTo(emailDTO.getToAddresses().toArray(new String[0]));
                
                if (emailDTO.getCcAddresses() != null && !emailDTO.getCcAddresses().isEmpty()) {
                    helper.setCc(emailDTO.getCcAddresses().toArray(new String[0]));
                }
                
                if (emailDTO.getBccAddresses() != null && !emailDTO.getBccAddresses().isEmpty()) {
                    helper.setBcc(emailDTO.getBccAddresses().toArray(new String[0]));
                }
                
                helper.setSubject(email.getSubject());
                helper.setText(email.getBody(), true); // true for HTML
                
                mailSender.send(message);
                
                email.setStatus("Sent");
                email.setSentDate(LocalDateTime.now());
            } catch (MessagingException e) {
                email.setStatus("Failed");
                e.printStackTrace();
            }
        } else {
            // If mail sender not configured, just save as draft
            email.setStatus("Draft");
        }
        
        email = emailRepository.save(email);
        return convertToDTO(email);
    }
    
    public Optional<EmailDTO> update(UUID id, EmailDTO emailDTO) {
        return emailRepository.findByIdAndDeletedAtIsNull(id).map(email -> {
            updateEntityFromDTO(email, emailDTO);
            email = emailRepository.save(email);
            return convertToDTO(email);
        });
    }
    
    public boolean delete(UUID id) {
        return emailRepository.findByIdAndDeletedAtIsNull(id).map(email -> {
            email.setDeletedAt(LocalDateTime.now());
            emailRepository.save(email);
            return true;
        }).orElse(false);
    }
    
    public boolean markAsRead(UUID id) {
        return emailRepository.findByIdAndDeletedAtIsNull(id).map(email -> {
            email.setIsRead(true);
            emailRepository.save(email);
            return true;
        }).orElse(false);
    }
    
    public boolean toggleStar(UUID id) {
        return emailRepository.findByIdAndDeletedAtIsNull(id).map(email -> {
            email.setIsStarred(!email.getIsStarred());
            emailRepository.save(email);
            return true;
        }).orElse(false);
    }
    
    private EmailDTO convertToDTO(Email email) {
        EmailDTO dto = new EmailDTO();
        dto.setId(email.getId().toString());
        dto.setSubject(email.getSubject());
        dto.setBody(email.getBody());
        dto.setFromAddress(email.getFromAddress());
        dto.setToAddresses(email.getToAddresses() != null ? 
            Arrays.asList(email.getToAddresses().split(",")) : null);
        dto.setCcAddresses(email.getCcAddresses() != null ? 
            Arrays.asList(email.getCcAddresses().split(",")) : null);
        dto.setBccAddresses(email.getBccAddresses() != null ? 
            Arrays.asList(email.getBccAddresses().split(",")) : null);
        dto.setReplyTo(email.getReplyTo());
        dto.setEmailType(email.getEmailType());
        dto.setStatus(email.getStatus());
        dto.setPriority(email.getPriority());
        dto.setIsRead(email.getIsRead());
        dto.setIsStarred(email.getIsStarred());
        dto.setIsImportant(email.getIsImportant());
        dto.setSentDate(email.getSentDate());
        dto.setReceivedDate(email.getReceivedDate());
        dto.setRelatedModule(email.getRelatedModule());
        dto.setRelatedId(email.getRelatedId() != null ? email.getRelatedId().toString() : null);
        dto.setThreadId(email.getThreadId() != null ? email.getThreadId().toString() : null);
        dto.setParentEmailId(email.getParentEmailId() != null ? email.getParentEmailId().toString() : null);
        // Parse attachments JSON if needed
        dto.setSentBy(email.getSentBy() != null ? email.getSentBy().toString() : null);
        dto.setCreatedAt(email.getCreatedAt());
        dto.setUpdatedAt(email.getUpdatedAt());
        return dto;
    }
    
    private Email convertToEntity(EmailDTO dto) {
        Email email = new Email();
        updateEntityFromDTO(email, dto);
        return email;
    }
    
    private void updateEntityFromDTO(Email email, EmailDTO dto) {
        if (dto.getSubject() != null) email.setSubject(dto.getSubject());
        if (dto.getBody() != null) email.setBody(dto.getBody());
        if (dto.getFromAddress() != null) email.setFromAddress(dto.getFromAddress());
        if (dto.getToAddresses() != null) {
            email.setToAddresses(String.join(",", dto.getToAddresses()));
        }
        if (dto.getCcAddresses() != null) {
            email.setCcAddresses(String.join(",", dto.getCcAddresses()));
        }
        if (dto.getBccAddresses() != null) {
            email.setBccAddresses(String.join(",", dto.getBccAddresses()));
        }
        if (dto.getReplyTo() != null) email.setReplyTo(dto.getReplyTo());
        if (dto.getEmailType() != null) email.setEmailType(dto.getEmailType());
        if (dto.getStatus() != null) email.setStatus(dto.getStatus());
        if (dto.getPriority() != null) email.setPriority(dto.getPriority());
        if (dto.getIsRead() != null) email.setIsRead(dto.getIsRead());
        if (dto.getIsStarred() != null) email.setIsStarred(dto.getIsStarred());
        if (dto.getIsImportant() != null) email.setIsImportant(dto.getIsImportant());
        if (dto.getRelatedModule() != null) email.setRelatedModule(dto.getRelatedModule());
        if (dto.getRelatedId() != null) email.setRelatedId(UUID.fromString(dto.getRelatedId()));
        if (dto.getThreadId() != null) email.setThreadId(UUID.fromString(dto.getThreadId()));
        if (dto.getParentEmailId() != null) email.setParentEmailId(UUID.fromString(dto.getParentEmailId()));
        if (dto.getSentBy() != null) email.setSentBy(UUID.fromString(dto.getSentBy()));
    }
}

