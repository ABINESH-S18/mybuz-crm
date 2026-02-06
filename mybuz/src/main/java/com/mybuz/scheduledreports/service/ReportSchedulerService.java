package com.mybuz.scheduledreports.service;

import com.mybuz.scheduledreports.model.ScheduledReport;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ReportSchedulerService {
    
    @Autowired
    private SchedulerFactoryBean schedulerFactory;
    
    @Autowired
    private ReportExecutionService executionService;
    
    public void scheduleReport(ScheduledReport scheduledReport) {
        try {
            Scheduler scheduler = schedulerFactory.getScheduler();
            
            JobDetail jobDetail = JobBuilder.newJob(ReportExecutionJob.class)
                    .withIdentity("report-" + scheduledReport.getId().toString(), "scheduled-reports")
                    .usingJobData("scheduledReportId", scheduledReport.getId().toString())
                    .build();
            
            Trigger trigger = buildTrigger(scheduledReport);
            
            scheduler.scheduleJob(jobDetail, trigger);
        } catch (SchedulerException e) {
            throw new RuntimeException("Failed to schedule report", e);
        }
    }
    
    public void rescheduleReport(ScheduledReport scheduledReport) {
        unscheduleReport(scheduledReport.getId());
        if (scheduledReport.getIsActive()) {
            scheduleReport(scheduledReport);
        }
    }
    
    public void unscheduleReport(UUID scheduledReportId) {
        try {
            Scheduler scheduler = schedulerFactory.getScheduler();
            JobKey jobKey = new JobKey("report-" + scheduledReportId.toString(), "scheduled-reports");
            scheduler.deleteJob(jobKey);
        } catch (SchedulerException e) {
            // Ignore if job doesn't exist
        }
    }
    
    private Trigger buildTrigger(ScheduledReport scheduledReport) {
        TriggerBuilder<Trigger> triggerBuilder = TriggerBuilder.newTrigger()
                .withIdentity("trigger-" + scheduledReport.getId().toString(), "scheduled-reports")
                .startNow();
        
        switch (scheduledReport.getFrequency()) {
            case DAILY:
                return triggerBuilder.withSchedule(
                    CronScheduleBuilder.dailyAtHourAndMinute(
                        parseHour(scheduledReport.getScheduleTime()),
                        parseMinute(scheduledReport.getScheduleTime())
                    )
                ).build();
            case WEEKLY:
                int dayOfWeek = scheduledReport.getScheduleDay() != null ? scheduledReport.getScheduleDay() : 1;
                // Build cron expression for weekly: 0 minute hour ? * dayOfWeek
                // Quartz uses 1=Sunday, 2=Monday, etc.
                String cronExpr = String.format("0 %d %d ? * %d",
                    parseMinute(scheduledReport.getScheduleTime()),
                    parseHour(scheduledReport.getScheduleTime()),
                    dayOfWeek);
                return triggerBuilder.withSchedule(
                    CronScheduleBuilder.cronSchedule(cronExpr)
                ).build();
            case MONTHLY:
                return triggerBuilder.withSchedule(
                    CronScheduleBuilder.monthlyOnDayAndHourAndMinute(
                        scheduledReport.getScheduleDay() != null ? scheduledReport.getScheduleDay() : 1,
                        parseHour(scheduledReport.getScheduleTime()),
                        parseMinute(scheduledReport.getScheduleTime())
                    )
                ).build();
            case CUSTOM:
                if (scheduledReport.getCronExpression() != null) {
                    return triggerBuilder.withSchedule(
                        CronScheduleBuilder.cronSchedule(scheduledReport.getCronExpression())
                    ).build();
                }
                break;
            default:
                break;
        }
        
        // Default: daily at 9 AM
        return triggerBuilder.withSchedule(
            CronScheduleBuilder.dailyAtHourAndMinute(9, 0)
        ).build();
    }
    
    private int parseHour(String time) {
        if (time == null || !time.contains(":")) return 9;
        return Integer.parseInt(time.split(":")[0]);
    }
    
    private int parseMinute(String time) {
        if (time == null || !time.contains(":")) return 0;
        return Integer.parseInt(time.split(":")[1]);
    }
}

