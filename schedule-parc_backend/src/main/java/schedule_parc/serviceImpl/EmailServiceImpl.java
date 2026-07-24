package schedule_parc.serviceImpl;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import schedule_parc.exception.EmailSendException;
import schedule_parc.service.EmailService;
import java.io.File;
@Service
public class EmailServiceImpl implements EmailService{
	private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);
	@Value("${spring.mail.username}")
    private String from;
    
    @Autowired
    private JavaMailSender mailSender;
	 
	    
	    
	    
	@Override
	public void sendEmail(String to, String subject, String content) {
		try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);

            mailSender.send(message);
            log.info("Email sent successfully to {}", to);
        } catch (MailException e) {
            log.error("Failed to send email to {}", to, e);
            throw new EmailSendException("Failed to send email", e);
        }
		
	}

	@Override
	public void sendEmailWithAttachment(String to, String subject, String content, String attachmentPath) {
		// TODO Auto-generated method stub
		try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content);

            FileSystemResource file = new FileSystemResource(new File(attachmentPath));
            helper.addAttachment(file.getFilename(), file);

            mailSender.send(message);
            log.info("Email with attachment sent successfully to {}", to);
		} catch (MessagingException | MailException e) {
            log.error("Failed to send email with attachment to {}", to, e);
            throw new EmailSendException("Failed to send email with attachment", e);
        }
		
	}

	@Override
	public void sendHtmlEmail(String to, String subject, String htmlContent) {
		// TODO Auto-generated method stub
		try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("HTML email sent successfully to {}", to);
        } catch (MessagingException | MailException e) {
        	log.error("Failed to send HTML email to {}", to, e);
            throw new EmailSendException("Failed to send HTML email", e);
        }
    }
	}


