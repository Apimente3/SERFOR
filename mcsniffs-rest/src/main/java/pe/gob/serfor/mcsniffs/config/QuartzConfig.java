package pe.gob.serfor.mcsniffs.config;

import org.quartz.JobDetail;
import org.quartz.SimpleTrigger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.JobDetailFactoryBean;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.scheduling.quartz.SimpleTriggerFactoryBean;
import org.springframework.stereotype.Component;
import pe.gob.serfor.mcsniffs.service.Job.EmailConfig;
import pe.gob.serfor.mcsniffs.service.Job.EmailJob;

import java.util.Date;

@Component
@Configuration

@ComponentScan(basePackages = { "pe.gob.serfor.mcsniffs.service.Job" })
public class QuartzConfig {


    @Value("${spring.mail.host}")
    public String host;

    @Autowired
    private  EmailConfig emailConfig;
    @Bean
    public JobDetailFactoryBean emailJobDetail() {
        JobDetailFactoryBean jobDetailFactoryBean = new JobDetailFactoryBean();
        jobDetailFactoryBean.setJobClass(EmailJob.class);
        jobDetailFactoryBean.setDurability(true);
        return jobDetailFactoryBean;
    }

    /*@Bean
    public SimpleTriggerFactoryBean emailJobTrigger(JobDetail emailJobDetail) {
        SimpleTriggerFactoryBean triggerFactoryBean = new SimpleTriggerFactoryBean();
        triggerFactoryBean.setJobDetail(emailJobDetail);
        //triggerFactoryBean.setRepeatInterval(24 * 60 * 60 * 1000); // Repetir cada 24 horas
        triggerFactoryBean.setRepeatInterval( 60 * 1000); // Repetir cada 1min
        //triggerFactoryBean.setRepeatCount(0);
        //triggerFactoryBean.setStartTime(new Date(6 * 60 * 60 * 1000)); // Iniciar a las 6 a.m.
        triggerFactoryBean.setStartTime(new Date(1 * 60 * 60 * 1000));

        return triggerFactoryBean;
    }*/

    /*@Bean
    public SchedulerFactoryBean schedulerFactory(SimpleTrigger emailJobTrigger) {
        SchedulerFactoryBean schedulerFactoryBean = new SchedulerFactoryBean();
        schedulerFactoryBean.setTriggers(emailJobTrigger);
        return schedulerFactoryBean;
    }*/


    @Bean
    public EmailJob emailJob() {
        return new EmailJob(emailConfig);
    }


}