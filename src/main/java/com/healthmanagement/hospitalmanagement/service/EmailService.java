package com.healthmanagement.hospitalmanagement.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.io.UnsupportedEncodingException;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromEmail;

    @Value("${app.mail.sender-name}")
    private String senderName;

    @Value("${app.verification.token-expiration-minutes}")
    private int expirationMinutes;

    public void sendVerificationEmail(
            String email,
            String firstname,
            String token
    ) {

        String safeFirstname = HtmlUtils.htmlEscape(firstname);
        String safeToken = HtmlUtils.htmlEscape(token);

        String subject = "Verify Your Hospital Management Account";

        String content = """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;padding:30px;background:#f1f5f9;
                font-family:Arial,sans-serif;color:#1e293b;">

                    <div style="max-width:600px;margin:auto;background:#ffffff;
                    border-radius:12px;overflow:hidden;">

                        <div style="background:#0f766e;padding:25px;
                        text-align:center;color:white;">
                            <h1 style="margin:0;font-size:24px;">
                                Hospital Management System
                            </h1>
                            <p>Secure Healthcare Platform</p>
                        </div>

                        <div style="padding:30px;">

                            <h2>Verify Your Email Address</h2>

                            <p>Hello %s,</p>

                            <p>Thank you for registering with our
                            Hospital Management System.</p>

                            <p>Use the verification token below to
                            verify your email address.</p>

                            <div style="background:#f0fdfa;
                            border:1px solid #99f6e4;
                            padding:20px;border-radius:8px;
                            text-align:center;word-break:break-all;
                            font-family:monospace;font-size:16px;">
                                %s
                            </div>

                            <p>This token will expire in
                            <strong>%d minutes.</strong></p>

                            <p>After email verification, your account
                            must be activated by an administrator
                            before you can log in.</p>

                            <p>If you did not request this verification,
                            you can safely ignore this email.</p>

                            <p>Do not share your verification token
                            with anyone.</p>

                            <p>Regards,<br>
                            <strong>Hospital Management Team</strong></p>

                        </div>

                        <div style="background:#f8fafc;padding:20px;
                        text-align:center;font-size:12px;color:#64748b;">
                            This is an automated email.
                            Please do not reply.
                        </div>

                    </div>

                </body>
                </html>
                """.formatted(
                safeFirstname,
                safeToken,
                expirationMinutes
        );

        sendHtmlEmail(email, subject, content);
    }

    public void sendHtmlEmail(
            String email,
            String subject,
            String content
    ) {

        try {

            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(message, false, "UTF-8");

            helper.setFrom(fromEmail, senderName);
            helper.setTo(email);
            helper.setSubject(subject);
            helper.setText(content, true);

            mailSender.send(message);

            log.info("Email submitted successfully to SMTP server");

        } catch (MessagingException |
                 UnsupportedEncodingException |
                 MailException exception) {

            log.error(
                    "Email delivery failed: {}",
                    exception.getClass().getSimpleName()
            );

            throw new IllegalStateException(
                    "Unable to send email"
            );
        }
    }
}