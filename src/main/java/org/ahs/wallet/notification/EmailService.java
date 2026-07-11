package org.ahs.wallet.notification;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ahs.wallet.account.Account;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender javaMailSender;
//    private final EmailProperties emailProperties;

    @Value("${email.mail-sender}")
    private final String mailSender;

    @Async
    public void sendEmailToReceiver(BigDecimal amount, Account account,
                                    Instant transDate, String transId) throws Exception {
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        String subject = messageForReceiver(amount, account.getEmail(), transDate, transId);
        helper.setTo(account.getEmail());
        helper.setSubject(subject);
        helper.setFrom(mailSender);

        String htmlContent = loadTemplate("templates/email-template.html");

        htmlContent = htmlContent
                .replace("{{BODY_PARAGRAPH_2}}", subject);
        helper.setText(htmlContent, true);
        javaMailSender.send(message);
    }

    @Async
    public void sendEmailToSender(BigDecimal amount, Account account,
                                  Instant transDate, String transId) throws Exception {
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");


        String subject = messageForSender(amount, account.getEmail(), transDate, transId);

        helper.setTo(account.getEmail());
        helper.setSubject(subject);
        helper.setFrom(mailSender);

        String htmlContent = loadTemplate("templates/email-template.html");

        htmlContent = htmlContent
                .replace("{{BODY_PARAGRAPH_2}}", subject);
//                .replace("{{HERO_TITLE}}", heroTitle)
//                .replace("{{SUBTITLE}}", subtitle)
//                .replace("{{BODY_PARAGRAPH_1}}", bodyParagraph1)
//                .replace("{{CTA_TEXT}}", ctaText)
//                .replace("{{CTA_LINK}}", ctaLink);

        helper.setText(htmlContent, true);
        javaMailSender.send(message);
    }

    private String loadTemplate(String path) throws IOException {
        try (InputStream is = new ClassPathResource(path).getInputStream()) {
            return StreamUtils.copyToString(is, StandardCharsets.UTF_8);
        }
    }

    private String messageForReceiver(BigDecimal amount, String accountSender,
                                      Instant transDate, String transId) {
        return amount.toString() + " L.E were successfully received to "
                + accountSender + ".\n" +
                "\n" +
                "Transaction date: " + transDate + "\n" +
                "Transaction ID: " + transId;
    }

    private String messageForSender(BigDecimal amount, String accountSender,
                                    Instant transDate, String transId) {
        return amount.toString() + " L.E were successfully transferred to "
                + accountSender + ".\n" +
                "\n" +
                "Transaction date: " + transDate + "\n" +
                "Transaction ID: " + transId;
    }

}
