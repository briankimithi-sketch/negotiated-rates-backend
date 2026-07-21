package com.abcbank.negotiatedrates.utils;

import jakarta.activation.DataHandler;
import jakarta.activation.DataSource;
import jakarta.activation.FileDataSource;
import jakarta.mail.BodyPart;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

import org.springframework.stereotype.Component;

import com.abcbank.negotiatedrates.config.AppConfigProperties;

import java.util.Properties;

@Component
public class Emailer {

    private final AppConfigProperties appConfigProperties;

    public Emailer(AppConfigProperties appConfigProperties) {
        this.appConfigProperties = appConfigProperties;
    }

    public boolean send(String from, String to, String subject, String body) {
        Properties properties = System.getProperties();
        properties.setProperty("mail.smtp.host", appConfigProperties.getSmtphost());
        Session session = Session.getDefaultInstance(properties, null);

        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.addRecipient(Message.RecipientType.TO, new InternetAddress(to));
            message.setSubject(subject);
            message.setText(body, "utf-8", "html");
            Transport.send(message);
            System.out.println("message sent successfully...");
            return true;
        } catch (MessagingException mex) {
            mex.printStackTrace();
            return false;
        }
    }

    public boolean send(String from, String[] to, String[] cc, String subject, String body, String[] files) {
        Properties properties = System.getProperties();
        properties.setProperty("mail.smtp.host", appConfigProperties.getSmtphost());
        Session session = Session.getDefaultInstance(properties, null);

        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            for(String rcpt : to) {
                System.out.println("To: " + rcpt);
                message.addRecipient(Message.RecipientType.TO, new InternetAddress(rcpt));
            }

            for(String rcpt : cc) {
                message.addRecipient(Message.RecipientType.CC, new InternetAddress(rcpt));
            }
            message.setSubject(subject);

            BodyPart messageBodyPart = new MimeBodyPart();
            messageBodyPart.setText(body);

            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(messageBodyPart);

            for(String file : files) {
                messageBodyPart = new MimeBodyPart();
                DataSource source = new FileDataSource(file);
                messageBodyPart.setDataHandler(new DataHandler(source));
                messageBodyPart.setFileName(file.substring(file.lastIndexOf("/") + 1));
                multipart.addBodyPart(messageBodyPart);
            }
            message.setContent(multipart);

            Transport.send(message);

            System.out.println("message sent successfully...");
            return true;
        } catch (MessagingException mex) {
            mex.printStackTrace();
            return false;
        }
    }
}
