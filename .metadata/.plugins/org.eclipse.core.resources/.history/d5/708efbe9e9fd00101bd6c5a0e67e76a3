package com.mybuz.activity.service;

import com.mybuz.activity.dto.ActivityDTO;
import com.mybuz.activity.model.*;
import com.mybuz.activity.repository.ActivityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ActivityService {

    @Autowired
    private ActivityRepository activityRepository;

    public List<ActivityDTO> findAll() {
        return activityRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ActivityDTO> findByType(String activityType) {
        Class<? extends Activity> typeClass = getActivityTypeClass(activityType);
        return activityRepository.findByActivityType(typeClass).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ActivityDTO> filterActivities(String type, String search, String status, String priority) {
        Class<? extends Activity> typeClass = null;
        if (type != null && !type.trim().isEmpty()) {
            typeClass = getActivityTypeClass(type);
            if (typeClass == Activity.class) {
                typeClass = null;
            }
        }

        String searchParam = (search != null && !search.trim().isEmpty()) ? search.trim() : null;
        String statusParam = (status != null && !status.trim().isEmpty()) ? status.trim() : null;
        String priorityParam = (priority != null && !priority.trim().isEmpty()) ? priority.trim() : null;

        // If no filters are applied, use the more stable findByDeletedAtIsNull
        if (typeClass == null && searchParam == null && statusParam == null && priorityParam == null) {
            return activityRepository.findByDeletedAtIsNull().stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        }

        return activityRepository.filterActivities(
                typeClass,
                searchParam,
                statusParam,
                priorityParam).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<ActivityDTO> findById(UUID id) {
        return activityRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }

    public List<ActivityDTO> findByRelatedEntity(String module, UUID relatedId) {
        return activityRepository.findByRelatedEntity(module, relatedId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ActivityDTO> findByAssignedUser(UUID userId) {
        return activityRepository.findByAssignedUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ActivityDTO> search(String searchTerm) {
        return activityRepository.searchActivities(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ActivityDTO> findByStatus(String status) {
        return activityRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ActivityDTO> findByPriority(String priority) {
        return activityRepository.findByPriority(priority).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ActivityDTO create(ActivityDTO activityDTO) {
        Activity activity = createActivityFromDTO(activityDTO);
        activity = activityRepository.save(activity);
        return convertToDTO(activity);
    }

    public Optional<ActivityDTO> update(UUID id, ActivityDTO activityDTO) {
        return activityRepository.findByIdAndDeletedAtIsNull(id).map(existingActivity -> {
            updateActivityFromDTO(existingActivity, activityDTO);
            Activity updated = activityRepository.save(existingActivity);
            return convertToDTO(updated);
        });
    }

    public boolean delete(UUID id) {
        return activityRepository.findByIdAndDeletedAtIsNull(id).map(activity -> {
            activity.setDeletedAt(LocalDateTime.now());
            activityRepository.save(activity);
            return true;
        }).orElse(false);
    }

    private Activity createActivityFromDTO(ActivityDTO dto) {
        Activity activity;

        switch (dto.getActivityType()) {
            case "Task":
                Task task = new Task();
                if (dto.getTaskType() != null)
                    task.setTaskType(dto.getTaskType());
                if (dto.getReminderTime() != null)
                    task.setReminderTime(dto.getReminderTime());
                if (dto.getReminderSent() != null)
                    task.setReminderSent(dto.getReminderSent());
                activity = task;
                break;
            case "Call":
                Call call = new Call();
                if (dto.getCallDirection() != null)
                    call.setCallDirection(dto.getCallDirection());
                if (dto.getCallDurationSeconds() != null) {
                    call.setCallDuration(Duration.ofSeconds(dto.getCallDurationSeconds()));
                }
                if (dto.getCallResult() != null)
                    call.setCallResult(dto.getCallResult());
                if (dto.getPhoneNumber() != null)
                    call.setPhoneNumber(dto.getPhoneNumber());
                activity = call;
                break;
            case "Meeting":
                Meeting meeting = new Meeting();
                if (dto.getLocation() != null)
                    meeting.setLocation(dto.getLocation());
                if (dto.getMeetingType() != null)
                    meeting.setMeetingType(dto.getMeetingType());
                if (dto.getDurationSeconds() != null) {
                    meeting.setDuration(Duration.ofSeconds(dto.getDurationSeconds()));
                }
                if (dto.getAttendees() != null)
                    meeting.setAttendees(dto.getAttendees());
                if (dto.getRecurring() != null)
                    meeting.setRecurring(dto.getRecurring());
                if (dto.getRecurrencePattern() != null)
                    meeting.setRecurrencePattern(dto.getRecurrencePattern());
                activity = meeting;
                break;
            default:
                activity = new Task(); // Default to Task
        }

        updateCommonFields(activity, dto);
        return activity;
    }

    private void updateActivityFromDTO(Activity activity, ActivityDTO dto) {
        updateCommonFields(activity, dto);

        if (activity instanceof Task && dto.getActivityType().equals("Task")) {
            Task task = (Task) activity;
            if (dto.getTaskType() != null)
                task.setTaskType(dto.getTaskType());
            if (dto.getReminderTime() != null)
                task.setReminderTime(dto.getReminderTime());
            if (dto.getReminderSent() != null)
                task.setReminderSent(dto.getReminderSent());
        } else if (activity instanceof Call && dto.getActivityType().equals("Call")) {
            Call call = (Call) activity;
            if (dto.getCallDirection() != null)
                call.setCallDirection(dto.getCallDirection());
            if (dto.getCallDurationSeconds() != null) {
                call.setCallDuration(Duration.ofSeconds(dto.getCallDurationSeconds()));
            }
            if (dto.getCallResult() != null)
                call.setCallResult(dto.getCallResult());
            if (dto.getPhoneNumber() != null)
                call.setPhoneNumber(dto.getPhoneNumber());
        } else if (activity instanceof Meeting && dto.getActivityType().equals("Meeting")) {
            Meeting meeting = (Meeting) activity;
            if (dto.getLocation() != null)
                meeting.setLocation(dto.getLocation());
            if (dto.getMeetingType() != null)
                meeting.setMeetingType(dto.getMeetingType());
            if (dto.getDurationSeconds() != null) {
                meeting.setDuration(Duration.ofSeconds(dto.getDurationSeconds()));
            }
            if (dto.getAttendees() != null)
                meeting.setAttendees(dto.getAttendees());
            if (dto.getRecurring() != null)
                meeting.setRecurring(dto.getRecurring());
            if (dto.getRecurrencePattern() != null)
                meeting.setRecurrencePattern(dto.getRecurrencePattern());
        }
    }

    private void updateCommonFields(Activity activity, ActivityDTO dto) {
        if (dto.getSubject() != null)
            activity.setSubject(dto.getSubject());
        if (dto.getDescription() != null)
            activity.setDescription(dto.getDescription());
        if (dto.getStatus() != null)
            activity.setStatus(dto.getStatus());
        if (dto.getPriority() != null)
            activity.setPriority(dto.getPriority());
        // if (dto.getAssignedUserId() != null)
        // activity.setAssignedUserId(UUID.fromString(dto.getAssignedUserId()));
        if (dto.getRelatedModule() != null)
            activity.setRelatedModule(dto.getRelatedModule());
        // if (dto.getRelatedId() != null)
        // activity.setRelatedId(UUID.fromString(dto.getRelatedId()));
        if (dto.getAssignedUserId() != null && !dto.getAssignedUserId().isBlank()) {
            activity.setAssignedUserId(UUID.fromString(dto.getAssignedUserId()));
        }

        if (dto.getRelatedId() != null && !dto.getRelatedId().isBlank()) {
            activity.setRelatedId(UUID.fromString(dto.getRelatedId()));
        }
        if (dto.getDueDate() != null)
            activity.setDueDate(dto.getDueDate());
        if (dto.getStartDate() != null)
            activity.setStartDate(dto.getStartDate());
    }

    private ActivityDTO convertToDTO(Activity activity) {
        if (activity == null)
            return null;
        ActivityDTO dto = new ActivityDTO();

        if (activity.getId() != null) {
            dto.setId(activity.getId().toString());
        }

        // Determine activity type
        if (activity instanceof Task) {
            dto.setActivityType("Task");
            Task task = (Task) activity;
            dto.setTaskType(task.getTaskType());
            dto.setReminderTime(task.getReminderTime());
            dto.setReminderSent(task.getReminderSent());
        } else if (activity instanceof Call) {
            dto.setActivityType("Call");
            Call call = (Call) activity;
            dto.setCallDirection(call.getCallDirection());
            if (call.getCallDuration() != null) {
                try {
                    dto.setCallDurationSeconds(call.getCallDuration().getSeconds());
                } catch (Exception e) {
                    // Ignore duration errors
                }
            }
            dto.setCallResult(call.getCallResult());
            dto.setPhoneNumber(call.getPhoneNumber());
        } else if (activity instanceof Meeting) {
            dto.setActivityType("Meeting");
            Meeting meeting = (Meeting) activity;
            dto.setLocation(meeting.getLocation());
            dto.setMeetingType(meeting.getMeetingType());
            if (meeting.getDuration() != null) {
                try {
                    dto.setDurationSeconds(meeting.getDuration().getSeconds());
                } catch (Exception e) {
                    // Ignore duration errors
                }
            }
            dto.setAttendees(meeting.getAttendees());
            dto.setRecurring(meeting.getRecurring());
            dto.setRecurrencePattern(meeting.getRecurrencePattern());
        }

        // Common fields
        dto.setSubject(activity.getSubject());
        dto.setDescription(activity.getDescription());
        dto.setStatus(activity.getStatus());
        dto.setPriority(activity.getPriority());
        dto.setAssignedUserId(activity.getAssignedUserId() != null ? activity.getAssignedUserId().toString() : null);
        dto.setRelatedModule(activity.getRelatedModule());
        dto.setRelatedId(activity.getRelatedId() != null ? activity.getRelatedId().toString() : null);
        dto.setDueDate(activity.getDueDate());
        dto.setStartDate(activity.getStartDate());
        dto.setCreatedAt(activity.getCreatedAt());
        dto.setUpdatedAt(activity.getUpdatedAt());

        return dto;
    }

    private Class<? extends Activity> getActivityTypeClass(String activityType) {
        switch (activityType) {
            case "Task":
                return Task.class;
            case "Call":
                return Call.class;
            case "Meeting":
                return Meeting.class;
            default:
                return Activity.class;
        }
    }
}
