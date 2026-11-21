package com.smartbank.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Send a general email
    public void sendEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);

        mailSender.send(message);
    }

    // Send an email verification link
    public void sendVerificationEmail(String to, String token) {

        String verificationLink =
                "http://localhost:8081/api/auth/verify-email?token=" + token;

        String subject = "SmartBank - Vérification de votre adresse e-mail";

        String text = """
                Bonjour,

                Merci de vous être inscrit sur SmartBank.

                Pour vérifier votre adresse e-mail, cliquez sur le lien suivant :

                %s

                Ce lien est valable pendant 24 heures.

                Si vous n'êtes pas à l'origine de cette inscription, ignorez cet e-mail.

                L'équipe SmartBank
                """.formatted(verificationLink);

        sendEmail(to, subject, text);
    }


    public void sendPasswordResetEmail(String to, String token) {

        String resetLink =
                "http://localhost:4200/reset-password?token=" + token;

        String subject = "SmartBank - Réinitialisation de votre mot de passe";

        String text = """
            Bonjour,

            Vous avez demandé la réinitialisation de votre mot de passe SmartBank.

            Cliquez sur le lien suivant pour choisir un nouveau mot de passe :

            %s

            Ce lien est valable pendant 30 minutes et ne peut être utilisé qu'une seule fois.

            Si vous n'êtes pas à l'origine de cette demande, ignorez cet e-mail.

            L'équipe SmartBank
            """.formatted(resetLink);

        sendEmail(to, subject, text);
    }

}
