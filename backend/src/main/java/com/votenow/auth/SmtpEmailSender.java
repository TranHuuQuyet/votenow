package com.votenow.auth;

import com.votenow.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class SmtpEmailSender implements EmailSender {

    private static final Logger log = LoggerFactory.getLogger(SmtpEmailSender.class);

    private final JavaMailSender mailSender;
    private final AppProperties properties;

    public SmtpEmailSender(JavaMailSender mailSender, AppProperties properties) {
        this.mailSender = mailSender;
        this.properties = properties;
    }

    @Override
    public void sendVerificationEmail(String recipientEmail, String verificationUrl) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(properties.getMail().getFrom());
            message.setTo(recipientEmail);
            message.setSubject("Verify your VoteNow account");
            message.setText(
                    "Welcome to VoteNow!\n\n"
                            + "Please verify your email address by opening the link below (valid for 24 hours, single-use):\n"
                            + verificationUrl + "\n\n"
                            + "If you did not create this account, you can safely ignore this message."
            );
            mailSender.send(message);
        } catch (Exception ex) {
            // Never log verificationUrl or raw tokens (FR-AUTH-01)
            log.warn("Failed to deliver verification email to recipient (SMTP error): {}", ex.getMessage());
        }
    }
}
