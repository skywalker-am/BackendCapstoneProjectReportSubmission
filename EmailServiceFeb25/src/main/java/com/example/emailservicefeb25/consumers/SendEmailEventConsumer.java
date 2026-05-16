package com.example.emailservicefeb25.consumers;

import com.example.emailservicefeb25.dtos.SendEmailDto;
import com.example.emailservicefeb25.utils.EmailUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import javax.mail.Authenticator;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import java.util.Properties;

@Component
public class SendEmailEventConsumer {
    private ObjectMapper objectMapper;

    public SendEmailEventConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * This method handles the incoming message for sending an email.
     * It deserializes the JSON message into a SendEmailDto object and processes it.
     *
     * @param message The JSON message containing email details.
     * @throws JsonProcessingException If there is an error during JSON processing.
     */

    @KafkaListener(topics = "sendEmail", groupId = "emailService")
    public void handleSendEmailEvent(String message) throws JsonProcessingException {
        SendEmailDto emailDto = objectMapper.readValue(
                message,
                SendEmailDto.class
        );

        String to = emailDto.getEmail();
        String subject = emailDto.getSubject();
        String body = emailDto.getBody();

        //Implement the logic to send the email

        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com"); //SMTP Host
        props.put("mail.smtp.port", "587"); //TLS Port
        props.put("mail.smtp.auth", "true"); //enable authentication
        props.put("mail.smtp.starttls.enable", "true"); //enable STARTTLS

        //create Authenticator object to pass in Session.getInstance argument
        Authenticator auth = new Authenticator() {
            //override the getPasswordAuthentication method
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication("xmljackson@gmail.com", "tpvujzhxypkqxyyy");
            }
        };

        Session session = Session.getInstance(props, auth);

        EmailUtil.sendEmail(session, to, subject, body);
    }
}
