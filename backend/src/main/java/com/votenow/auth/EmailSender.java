package com.votenow.auth;

public interface EmailSender {

    void sendVerificationEmail(String recipientEmail, String verificationUrl);
}
