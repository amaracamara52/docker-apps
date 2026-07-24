package schedule_parc.service;

public interface EmailService {
	void sendEmail(String to, String subject, String content);
    void sendEmailWithAttachment(String to, String subject, String content, String attachmentPath);
    void sendHtmlEmail(String to, String subject, String htmlContent);
}
