package com.mybuz.activity.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("Task")
public class Task extends Activity {

    @Column(name = "task_type", length = 50)
    private String taskType; // Call, Email, Meeting, Other

    @Column(name = "reminder_time")
    private Integer reminderTime; // Minutes before due date

    @Column(name = "reminder_sent")
    private Boolean reminderSent = false;

    // Getters and Setters
    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public Integer getReminderTime() {
        return reminderTime;
    }

    public void setReminderTime(Integer reminderTime) {
        this.reminderTime = reminderTime;
    }

    public Boolean getReminderSent() {
        return reminderSent;
    }

    public void setReminderSent(Boolean reminderSent) {
        this.reminderSent = reminderSent;
    }
}
