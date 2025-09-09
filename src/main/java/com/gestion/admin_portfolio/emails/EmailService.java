package com.gestion.admin_portfolio.emails;

public interface EmailService {
    // To send a simple email
    String sendSimpleMail(EmailModel details);

    // Method
    // To send an email with attachment
    String sendMailWithAttachment(EmailModel details);

    // Send with HTML
    String sendMailWithTemplate(EmailModel details);

}
