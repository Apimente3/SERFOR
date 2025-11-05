package pe.gob.serfor.mcsniffs.service.Job;

import lombok.SneakyThrows;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import pe.gob.serfor.mcsniffs.entity.EmailEntity;

import javax.mail.MessagingException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

@ComponentScan(basePackages = { "pe.gob.serfor.mcsniffs.service.Job" })
public class EmailJob implements Job {


    private  EmailConfig emailConfig;
    public String _host;

    @Autowired
    private JavaMailSender sender;

    @Autowired
    public EmailJob(EmailConfig emailConfig) {
        this.emailConfig = emailConfig;
    }
    

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {}
    /*
    @Scheduled(cron = "0 0 6 * * *")
    public void executeScheduler() throws MessagingException {

        MimeMessage message = sender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message);

        String[] mails = {"correo1@example.com", "correo2@example.com", "correo3@example.com"};
        EmailEntity email = new EmailEntity();

        email.setSubject("Plan General de Manejo Forestal  a SERFOR");
        email.setEmail(mails);

        String body="<html><head>"
                +"<meta http-equiv=Content-Type content='text/html; charset=windows-1252'>"
                +"<meta name=Generator content='Microsoft Word 15 (filtered)'>"
                +"</head>"
                +"<body lang=ES-PE style='word-wrap:break-word'>"
                +"<div class=WordSection1>"
                +"<p class=MsoNormal><span lang=ES>Estimado(a)s:</span>"+"AUTORIDADES SERFOR"+" </p>"
                +"<br>"
                +"<p class=MsoNormal><span lang=ES>  Se le informa que la Inspección Ocular "+ " Se envio para Realizar La evaluación </span></p>"
                +"<p class=MsoNormal><span lang=ES>  Recordarle que tiene que evaluar la Inspeccion Ocular, deberán ser presentadas conforme al plazo establecido por ley (10 días hábiles)</span></p>"
                +"<br><br><br>"
                +"<p class=MsoNormal><b><i><span lang=ES>Atte. MCSniffs</span></i></b><i></i></p>"
                +"</div></body></html>";
        email.setContent(body);

        helper.setTo(mails);
        message.setFrom(new InternetAddress("soporte.mcsniffs@gmail.com"));

        helper.setText(body, true);
        helper.setSubject(email.getSubject());

        String[] e = {"dcgpffs07@serfor.gob.pe","rafael.stiven.azana.gil@gmail.com","16chila@gmail.com"};
        helper.setCc(e);
        // }
        sender.send(message);
    }*/
}
