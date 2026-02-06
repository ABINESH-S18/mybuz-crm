package com.mybuz.activity.controller;

import com.mybuz.activity.dto.ActivityDTO;
import com.mybuz.activity.service.ActivityService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/activities")
// @CrossOrigin(origins = "*")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @GetMapping
    public ResponseEntity<?> getAllActivities(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority) {
        try {
            return ResponseEntity.ok(
                    activityService.filterActivities(type, search, status, priority));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage() + "\nStack Trace: "
                            + java.util.Arrays.toString(e.getStackTrace()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ActivityDTO> getActivityById(@PathVariable UUID id) {
        return activityService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/related/{module}/{relatedId}")
    public ResponseEntity<List<ActivityDTO>> getActivitiesByRelatedEntity(
            @PathVariable String module,
            @PathVariable UUID relatedId) {
        return ResponseEntity.ok(activityService.findByRelatedEntity(module, relatedId));
    }

    @GetMapping("/assigned/{userId}")
    public ResponseEntity<List<ActivityDTO>> getActivitiesByAssignedUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(activityService.findByAssignedUser(userId));
    }

    @PostMapping
    public ResponseEntity<ActivityDTO> createActivity(@Valid @RequestBody ActivityDTO activityDTO) {
        ActivityDTO created = activityService.create(activityDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ActivityDTO> updateActivity(@PathVariable UUID id,
            @Valid @RequestBody ActivityDTO activityDTO) {
        return activityService.update(id, activityDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteActivity(@PathVariable UUID id) {
        if (activityService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
