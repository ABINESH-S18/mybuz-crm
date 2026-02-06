package com.mybuz.notification.service;

import com.mybuz.notification.dto.NotificationDTO;
import com.mybuz.notification.model.Notification;
import com.mybuz.notification.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class NotificationService {
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    public List<NotificationDTO> findByUserId(UUID userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<NotificationDTO> findUnreadByUserId(UUID userId) {
        return notificationRepository.findUnreadByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<NotificationDTO> findByUserIdAndType(UUID userId, String type) {
        return notificationRepository.findByUserIdAndType(userId, type).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<NotificationDTO> findByUserIdAndChannel(UUID userId, String channel) {
        return notificationRepository.findByUserIdAndChannel(userId, channel).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<NotificationDTO> searchByUserId(UUID userId, String searchTerm) {
        return notificationRepository.searchByUserId(userId, searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Long countUnreadByUserId(UUID userId) {
        return notificationRepository.countUnreadByUserId(userId);
    }
    
    public Optional<NotificationDTO> findById(UUID id) {
        return notificationRepository.findById(id)
                .map(this::convertToDTO);
    }
    
    public NotificationDTO create(NotificationDTO notificationDTO) {
        Notification notification = convertToEntity(notificationDTO);
        notification = notificationRepository.save(notification);
        return convertToDTO(notification);
    }
    
    public NotificationDTO markAsRead(UUID id) {
        return notificationRepository.findById(id).map(notification -> {
            notification.setIsRead(true);
            notification.setReadAt(LocalDateTime.now());
            notification = notificationRepository.save(notification);
            return convertToDTO(notification);
        }).orElseThrow(() -> new RuntimeException("Notification not found"));
    }
    
    public void markAllAsRead(UUID userId) {
        List<Notification> unreadNotifications = notificationRepository.findUnreadByUserId(userId);
        unreadNotifications.forEach(notification -> {
            notification.setIsRead(true);
            notification.setReadAt(LocalDateTime.now());
        });
        notificationRepository.saveAll(unreadNotifications);
    }
    
    public boolean delete(UUID id) {
        if (notificationRepository.existsById(id)) {
            notificationRepository.deleteById(id);
            return true;
        }
        return false;
    }
    
    public void deleteAllByUserId(UUID userId) {
        List<Notification> notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        notificationRepository.deleteAll(notifications);
    }
    
    public void deleteExpiredNotifications() {
        List<Notification> expired = notificationRepository.findExpiredNotifications(LocalDateTime.now());
        notificationRepository.deleteAll(expired);
    }
    
    private NotificationDTO convertToDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId().toString());
        dto.setTitle(notification.getTitle());
        dto.setMessage(notification.getMessage());
        dto.setType(notification.getType());
        dto.setChannel(notification.getChannel());
        dto.setPriority(notification.getPriority());
        dto.setIsRead(notification.getIsRead());
        dto.setReadAt(notification.getReadAt());
        dto.setUserId(notification.getUserId().toString());
        dto.setRelatedType(notification.getRelatedType());
        dto.setRelatedId(notification.getRelatedId() != null ? notification.getRelatedId().toString() : null);
        dto.setActionUrl(notification.getActionUrl());
        dto.setIcon(notification.getIcon());
        dto.setExpiresAt(notification.getExpiresAt());
        dto.setCreatedAt(notification.getCreatedAt());
        dto.setUpdatedAt(notification.getUpdatedAt());
        return dto;
    }
    
    private Notification convertToEntity(NotificationDTO dto) {
        Notification notification = new Notification();
        notification.setTitle(dto.getTitle());
        notification.setMessage(dto.getMessage());
        notification.setType(dto.getType() != null ? dto.getType() : "Info");
        notification.setChannel(dto.getChannel() != null ? dto.getChannel() : "InApp");
        notification.setPriority(dto.getPriority() != null ? dto.getPriority() : "Medium");
        notification.setUserId(UUID.fromString(dto.getUserId()));
        if (dto.getRelatedType() != null) notification.setRelatedType(dto.getRelatedType());
        if (dto.getRelatedId() != null) notification.setRelatedId(UUID.fromString(dto.getRelatedId()));
        if (dto.getActionUrl() != null) notification.setActionUrl(dto.getActionUrl());
        if (dto.getIcon() != null) notification.setIcon(dto.getIcon());
        if (dto.getExpiresAt() != null) notification.setExpiresAt(dto.getExpiresAt());
        return notification;
    }
}

