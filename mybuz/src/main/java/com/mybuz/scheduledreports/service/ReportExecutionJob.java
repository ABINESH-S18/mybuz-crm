package com.mybuz.scheduledreports.service;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ReportExecutionJob implements Job {
    
    @Autowired
    private ReportExecutionService executionService;
    
    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        String scheduledReportIdStr = context.getJobDetail().getJobDataMap().getString("scheduledReportId");
        UUID scheduledReportId = UUID.fromString(scheduledReportIdStr);
        
        try {
            executionService.executeScheduledReport(scheduledReportId);
        } catch (Exception e) {
            throw new JobExecutionException("Failed to execute scheduled report", e);
        }
    }
}

