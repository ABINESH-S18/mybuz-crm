package com.mybuz.timeline.service;

import com.mybuz.timeline.dto.ActivityTimelineDTO;
import com.mybuz.timeline.dto.TimelineFilterDTO;
import com.mybuz.timeline.model.ActivityTimeline;
import com.mybuz.timeline.repository.ActivityTimelineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ActivityTimelineService {
    
    @Autowired
    private ActivityTimelineRepository timelineRepository;
    
    public ActivityTimelineDTO createActivity(ActivityTimelineDTO dto) {
        ActivityTimeline activity = toEntity(dto);
        activity = timelineRepository.save(activity);
        return toDTO(activity);
    }
    
    public Page<ActivityTimelineDTO> getTimelineForEntity(String entityType, UUID entityId, Pageable pageable) {
        return timelineRepository.findByEntityTypeAndEntityIdOrderByActivityDateDesc(entityType, entityId, pageable)
                .map(this::toDTO);
    }
    
    public List<ActivityTimelineDTO> getTimelineForEntity(String entityType, UUID entityId) {
        return timelineRepository.findByEntityTypeAndEntityIdOrderByActivityDateDesc(entityType, entityId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public Page<ActivityTimelineDTO> getFilteredTimeline(TimelineFilterDTO filter) {
        Pageable pageable = PageRequest.of(
            filter.getPage() != null ? filter.getPage() : 0,
            filter.getSize() != null ? filter.getSize() : 50
        );
        
        return timelineRepository.findWithFilters(
            filter.getEntityType(),
            filter.getEntityId(),
            filter.getActivityTypes(),
            filter.getStartDate(),
            filter.getEndDate(),
            filter.getCreatedBy(),
            filter.getIsImportant(),
            filter.getIsPrivate(),
            filter.getSearchTerm(),
            pageable
        ).map(this::toDTO);
    }
    
    public Long getActivityCount(String entityType, UUID entityId) {
        return timelineRepository.countByEntity(entityType, entityId);
    }
    
    public Map<ActivityTimeline.ActivityType, Long> getActivityTypeCounts(String entityType, UUID entityId) {
        List<Object[]> results = timelineRepository.countByActivityType(entityType, entityId);
        return results.stream()
                .collect(Collectors.toMap(
                    row -> (ActivityTimeline.ActivityType) row[0],
                    row -> (Long) row[1]
                ));
    }
    
    public void deleteActivity(UUID id) {
        timelineRepository.deleteById(id);
    }
    
    public void deleteActivitiesForEntity(String entityType, UUID entityId) {
        List<ActivityTimeline> activities = timelineRepository
                .findByEntityTypeAndEntityIdOrderByActivityDateDesc(entityType, entityId);
        timelineRepository.deleteAll(activities);
    }
    
    private ActivityTimelineDTO toDTO(ActivityTimeline activity) {
        ActivityTimelineDTO dto = new ActivityTimelineDTO();
        dto.setId(activity.getId());
        dto.setEntityType(activity.getEntityType());
        dto.setEntityId(activity.getEntityId());
        dto.setActivityType(activity.getActivityType());
        dto.setTitle(activity.getTitle());
        dto.setDescription(activity.getDescription());
        dto.setActivityDate(activity.getActivityDate());
        dto.setCreatedBy(activity.getCreatedBy());
        dto.setCreatedByName(activity.getCreatedByName());
        dto.setRelatedEntityType(activity.getRelatedEntityType());
        dto.setRelatedEntityId(activity.getRelatedEntityId());
        dto.setMetadata(activity.getMetadata());
        dto.setIsImportant(activity.getIsImportant());
        dto.setIsPrivate(activity.getIsPrivate());
        dto.setCreatedAt(activity.getCreatedAt());
        return dto;
    }
    
    private ActivityTimeline toEntity(ActivityTimelineDTO dto) {
        ActivityTimeline activity = new ActivityTimeline();
        activity.setEntityType(dto.getEntityType());
        activity.setEntityId(dto.getEntityId());
        activity.setActivityType(dto.getActivityType());
        activity.setTitle(dto.getTitle());
        activity.setDescription(dto.getDescription());
        activity.setActivityDate(dto.getActivityDate() != null ? dto.getActivityDate() : java.time.LocalDateTime.now());
        activity.setCreatedBy(dto.getCreatedBy());
        activity.setCreatedByName(dto.getCreatedByName());
        activity.setRelatedEntityType(dto.getRelatedEntityType());
        activity.setRelatedEntityId(dto.getRelatedEntityId());
        activity.setMetadata(dto.getMetadata());
        activity.setIsImportant(dto.getIsImportant() != null ? dto.getIsImportant() : false);
        activity.setIsPrivate(dto.getIsPrivate() != null ? dto.getIsPrivate() : false);
        return activity;
    }
}

