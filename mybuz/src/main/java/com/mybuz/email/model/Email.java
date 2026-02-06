package com.mybuz.email.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "emails")
public class Email {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Size(max = 500)
    @Column(name = "subject", nullable = false)
    private String subject;
    
    @Column(name = "body", columnDefinition = "TEXT")
    private String body;
    
    @NotBlank
    @Column(name = "from_address", nullable = false, length = 255)
    private String fromAddress;
    
    @NotBlank
    @Column(name = "to_addresses", nullable = false, columnDefinition = "TEXT")
    private String toAddresses; // Comma-separated email addresses
    
    @Column(name = "cc_addresses", columnDefinition = "TEXT")
    private String ccAddresses; // Comma-separated email addresses
    
    @Column(name = "bcc_addresses", columnDefinition = "TEXT")
    private String bccAddresses; // Comma-separated email addresses
    
    @Column(name = "reply_to", length = 255)
    private String replyTo;
    
    @Column(name = "email_type", length = 50)
    private String emailType; // Inbound, Outbound
    
    @Column(name = "status", length = 50, nullable = false)
    private String status; // Draft, Sent, Received, Failed, Archived
    
    @Column(name = "priority", length = 50)
    private String priority; // High, Normal, Low
    
    @Column(name = "is_read", nullable = false)
    private Boolean isRead = false;
    
    @Column(name = "is_starred", nullable = false)
    private Boolean isStarred = false;
    
    @Column(name = "is_important", nullable = false)
    private Boolean isImportant = false;
    
    @Column(name = "sent_date")
    private LocalDateTime sentDate;
    
    @Column(name = "received_date")
    private LocalDateTime receivedDate;
    
    @Column(name = "related_module", length = 50)
    private String relatedModule; // Account, Contact, Lead, Opportunity, Case, Activity
    
    @Column(name = "related_id")
    private UUID relatedId;
    
    @Column(name = "thread_id")
    private UUID threadId; // For email threading
    
    @Column(name = "parent_email_id")
    private UUID parentEmailId; // For replies
    
    @Column(name = "attachments", columnDefinition = "TEXT")
    private String attachments; // JSON array of attachment IDs
    
    @Column(name = "sent_by")
    private UUID sentBy;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "Draft";
        }
        if (priority == null) {
            priority = "Normal";
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public void setSubject(String subject) {
        this.subject = subject;
    }
    
    public String getBody() {
        return body;
    }
    
    public void setBody(String body) {
        this.body = body;
    }
    
    public String getFromAddress() {
        return fromAddress;
    }
    
    public void setFromAddress(String fromAddress) {
        this.fromAddress = fromAddress;
    }
    
    public String getToAddresses() {
        return toAddresses;
    }
    
    public void setToAddresses(String toAddresses) {
        this.toAddresses = toAddresses;
    }
    
    public String getCcAddresses() {
        return ccAddresses;
    }
    
    public void setCcAddresses(String ccAddresses) {
        this.ccAddresses = ccAddresses;
    }
    
    public String getBccAddresses() {
        return bccAddresses;
    }
    
    public void setBccAddresses(String bccAddresses) {
        this.bccAddresses = bccAddresses;
    }
    
    public String getReplyTo() {
        return replyTo;
    }
    
    public void setReplyTo(String replyTo) {
        this.replyTo = replyTo;
    }
    
    public String getEmailType() {
        return emailType;
    }
    
    public void setEmailType(String emailType) {
        this.emailType = emailType;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getPriority() {
        return priority;
    }
    
    public void setPriority(String priority) {
        this.priority = priority;
    }
    
    public Boolean getIsRead() {
        return isRead;
    }
    
    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }
    
    public Boolean getIsStarred() {
        return isStarred;
    }
    
    public void setIsStarred(Boolean isStarred) {
        this.isStarred = isStarred;
    }
    
    public Boolean getIsImportant() {
        return isImportant;
    }
    
    public void setIsImportant(Boolean isImportant) {
        this.isImportant = isImportant;
    }
    
    public LocalDateTime getSentDate() {
        return sentDate;
    }
    
    public void setSentDate(LocalDateTime sentDate) {
        this.sentDate = sentDate;
    }
    
    public LocalDateTime getReceivedDate() {
        return receivedDate;
    }
    
    public void setReceivedDate(LocalDateTime receivedDate) {
        this.receivedDate = receivedDate;
    }
    
    public String getRelatedModule() {
        return relatedModule;
    }
    
    public void setRelatedModule(String relatedModule) {
        this.relatedModule = relatedModule;
    }
    
    public UUID getRelatedId() {
        return relatedId;
    }
    
    public void setRelatedId(UUID relatedId) {
        this.relatedId = relatedId;
    }
    
    public UUID getThreadId() {
        return threadId;
    }
    
    public void setThreadId(UUID threadId) {
        this.threadId = threadId;
    }
    
    public UUID getParentEmailId() {
        return parentEmailId;
    }
    
    public void setParentEmailId(UUID parentEmailId) {
        this.parentEmailId = parentEmailId;
    }
    
    public String getAttachments() {
        return attachments;
    }
    
    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }
    
    public UUID getSentBy() {
        return sentBy;
    }
    
    public void setSentBy(UUID sentBy) {
        this.sentBy = sentBy;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }
    
    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}

