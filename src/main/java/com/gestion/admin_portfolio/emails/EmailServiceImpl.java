package com.gestion.admin_portfolio.emails;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
public class EmailServiceImpl implements EmailService{
    @Autowired
    private JavaMailSender javaMailSender;

    @Value("${spring.mail.username}") private String sender;

    // Method 1
    // Pour envoyer un e-mail
    public String sendSimpleMail(EmailModel details)
    {

        // Try pour vérifier les exceptions
        try {

            // Creating a simple mail message
            SimpleMailMessage mailMessage = new SimpleMailMessage();

            // Setting up necessary details
            mailMessage.setFrom(sender);
            mailMessage.setTo(details.getRecipient());
            mailMessage.setText(details.getMsgBody());
            mailMessage.setSubject(details.getSubject());

            // Envoi du courrier
            javaMailSender.send(mailMessage);
            return "Mail envoyé avec succès...";
        }

        // Bloc Catch pour gérer les exceptions
        catch (Exception e) {
            return "Erreur lors de l'envoi du mail : " + e.getMessage();
        }
    }

    // Method 2
    // Pour envoyer un e-mail avec pièce jointe
    public String sendMailWithAttachment(EmailModel details)
    {
        // Creating a mime message
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper mimeMessageHelper;

        try {

            // Définition de multipart comme vrai pour les pièces jointes à envoyer
            mimeMessageHelper
                    = new MimeMessageHelper(mimeMessage, true);
            mimeMessageHelper.setFrom(sender);
            mimeMessageHelper.setTo(details.getRecipient());
            mimeMessageHelper.setText(details.getMsgBody());
            mimeMessageHelper.setSubject(
                    details.getSubject());

            // Add template
            mimeMessageHelper.setText(details.getMsgBody(), true);

            // Adding the attachment
            FileSystemResource file
                    = new FileSystemResource(
                    new File(details.getAttachment()));

            mimeMessageHelper.addAttachment(
                    file.getFilename(), file);

            // Sending the mail
            javaMailSender.send(mimeMessage);
            return "Mail envoyé avec succès...";
        }

        // Bloc Catch pour gérer MessagingException
        catch (MessagingException e) {
            // Afficher un message lorsqu'une exception s'est produite
            return "Erreur lors de l'envoi du mail !!! " + e.getMessage();
        }
    }

    // Méthode pour envoyer un e-mail HTML
    public String sendMailWithTemplate(EmailModel details) {
        // Création d'un message MIME
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper mimeMessageHelper;

        try {
            // Définition de multipart comme vrai pour le contenu HTML
            mimeMessageHelper = new MimeMessageHelper(mimeMessage, true);
            mimeMessageHelper.setFrom(sender);
            mimeMessageHelper.setTo(details.getRecipient());
            mimeMessageHelper.setSubject(details.getSubject());
            mimeMessageHelper.setText(details.getMsgBody(), true);

            // Envoi du mail
            javaMailSender.send(mimeMessage);
            return "Mail envoyé avec succès...";
        } catch (MessagingException e) {
            return "Erreur lors de l'envoi du mail !!! " + e.getMessage();
        }
    }
}
