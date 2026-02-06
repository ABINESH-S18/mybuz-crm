package com.mybuz.scheduledreports.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;

import javax.sql.DataSource;
import java.util.Properties;

@Configuration
public class QuartzConfig {

    @Bean
    public SchedulerFactoryBean schedulerFactoryBean() {
        SchedulerFactoryBean factory = new SchedulerFactoryBean();
        // factory.setDataSource(dataSource); // Not needed for RAMJobStore
        factory.setJobFactory(new AutowiringSpringBeanJobFactory());

        Properties props = new Properties();
        props.put("org.quartz.scheduler.instanceName", "MyBuzScheduler");
        props.put("org.quartz.scheduler.instanceId", "AUTO");
        props.put("org.quartz.jobStore.class", "org.quartz.simpl.RAMJobStore");
        // props.put("org.quartz.jobStore.driverDelegateClass",
        // "org.quartz.impl.jdbcjobstore.PostgreSQLDelegate");
        // props.put("org.quartz.jobStore.tablePrefix", "QRTZ_");
        props.put("org.quartz.threadPool.threadCount", "10");

        factory.setQuartzProperties(props);
        factory.setStartupDelay(20);
        return factory;
    }
}
