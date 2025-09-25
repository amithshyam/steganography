package com.example.stegano_app.Service;

import com.example.stegano_app.Entity.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.File;
@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendEncodedImage(Message message) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

        helper.setTo(message.getReceiverMail());
        helper.setSubject("🔒 Secure Message Received");
        helper.setText(
                "Hello " + message.getReceiver().getName() + ",\n\n" +
                        "You have received a secure message from " + message.getSender().getName() + ".\n" +
                        "Please log in to the system and decode the attached image using your shared key.\n\n" +
                        "Best regards,\nStegano App"
        );

        // Attach encoded image
        File encodedFile = new File(message.getEncodedImgPath());
        helper.addAttachment("encoded_image.png", encodedFile);

        mailSender.send(mimeMessage);
    }
}




