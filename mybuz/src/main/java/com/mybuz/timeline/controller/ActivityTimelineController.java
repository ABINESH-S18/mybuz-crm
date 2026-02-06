package com.mybuz.timeline.controller;

import com.mybuz.timeline.dto.ActivityTimelineDTO;
import com.mybuz.timeline.dto.TimelineFilterDTO;
import com.mybuz.timeline.service.ActivityTimelineService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/timeline")
//@CrossOrigin(origins = "*")
public class ActivityTimelineController {
    
    @Autowired
    private ActivityTimelineService timelineService;
    
    @PostMapping
    public ResponseEntity<ActivityTimelineDTO> createActivity(@Valid @RequestBody ActivityTimelineDTO dto) {
        ActivityTimelineDTO created = timelineService.createActivity(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @GetMapping("/entity/{entityType}/{entityId}")
    public ResponseEntity<Page<ActivityTimelineDTO>> getTimelineForEntity(
            @PathVariable String entityType,
            @PathVariable UUID entityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        Page<ActivityTimelineDTO> timeline = timelineService.getTimelineForEntity(
                entityType, entityId, org.springframework.data.domain.PageRequest.of(page, size));
        return ResponseEntity.ok(timeline);
    }
    
    @GetMapping("/entity/{entityType}/{entityId}/all")
    public ResponseEntity<List<ActivityTimelineDTO>> getAllTimelineForEntity(
            @PathVariable String entityType,
            @PathVariable UUID entityId) {
        List<ActivityTimelineDTO> timeline = timelineService.getTimelineForEntity(entityType, entityId);
        return ResponseEntity.ok(timeline);
    }
    
    @PostMapping("/filter")
    public ResponseEntity<Page<ActivityTimelineDTO>> getFilteredTimeline(@RequestBody TimelineFilterDTO filter) {
        Page<ActivityTimelineDTO> timeline = timelineService.getFilteredTimeline(filter);
        return ResponseEntity.ok(timeline);
    }
    
    @GetMapping("/entity/{entityType}/{entityId}/count")
    public ResponseEntity<Long> getActivityCount(
            @PathVariable String entityType,
            @PathVariable UUID entityId) {
        Long count = timelineService.getActivityCount(entityType, entityId);
        return ResponseEntity.ok(count);
    }
    
    @GetMapping("/entity/{entityType}/{entityId}/stats")
    public ResponseEntity<Map<com.mybuz.timeline.model.ActivityTimeline.ActivityType, Long>> getActivityStats(
            @PathVariable String entityType,
            @PathVariable UUID entityId) {
        Map<com.mybuz.timeline.model.ActivityTimeline.ActivityType, Long> stats = 
                timelineService.getActivityTypeCounts(entityType, entityId);
        return ResponseEntity.ok(stats);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteActivity(@PathVariable UUID id) {
        timelineService.deleteActivity(id);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/entity/{entityType}/{entityId}")
    public ResponseEntity<Void> deleteActivitiesForEntity(
            @PathVariable String entityType,
            @PathVariable UUID entityId) {
        timelineService.deleteActivitiesForEntity(entityType, entityId);
        return ResponseEntity.noContent().build();
    }
}

