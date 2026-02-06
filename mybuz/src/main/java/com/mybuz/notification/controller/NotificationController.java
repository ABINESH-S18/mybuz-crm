package com.mybuz.notification.controller;

import com.mybuz.notification.dto.NotificationDTO;
import com.mybuz.notification.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
//@CrossOrigin(origins = "*")
public class NotificationController {
    
    @Autowired
    private NotificationService notificationService;
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<NotificationDTO>> getNotificationsByUser(@PathVariable UUID userId,
                                                                         @RequestParam(required = false) String type,
                                                                         @RequestParam(required = false) String channel,
                                                                         @RequestParam(required = false) Boolean unreadOnly,
                                                                         @RequestParam(required = false) String search) {
        if (unreadOnly != null && unreadOnly) {
            return ResponseEntity.ok(notificationService.findUnreadByUserId(userId));
        }
        
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(notificationService.searchByUserId(userId, search));
        }
        
        if (type != null && !type.isEmpty()) {
            return ResponseEntity.ok(notificationService.findByUserIdAndType(userId, type));
        }
        
        if (channel != null && !channel.isEmpty()) {
            return ResponseEntity.ok(notificationService.findByUserIdAndChannel(userId, channel));
        }
        
        return ResponseEntity.ok(notificationService.findByUserId(userId));
    }
    
    @GetMapping("/user/{userId}/unread/count")
    public ResponseEntity<Long> getUnreadCount(@PathVariable UUID userId) {
        return ResponseEntity.ok(notificationService.countUnreadByUserId(userId));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<NotificationDTO> getNotificationById(@PathVariable UUID id) {
        return notificationService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<NotificationDTO> createNotification(@Valid @RequestBody NotificationDTO notificationDTO) {
        NotificationDTO created = notificationService.create(notificationDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}/read")
    public ResponseEntity<NotificationDTO> markAsRead(@PathVariable UUID id) {
        NotificationDTO updated = notificationService.markAsRead(id);
        return ResponseEntity.ok(updated);
    }
    
    @PutMapping("/user/{userId}/read-all")
    public ResponseEntity<Void> markAllAsRead(@PathVariable UUID userId) {
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(@PathVariable UUID id) {
        if (notificationService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<Void> deleteAllByUser(@PathVariable UUID userId) {
        notificationService.deleteAllByUserId(userId);
        return ResponseEntity.noContent().build();
    }
}

