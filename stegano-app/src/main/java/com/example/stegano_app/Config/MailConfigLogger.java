package com.example.stegano_app.Config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class MailConfigLogger implements CommandLineRunner {

    @Value("${spring.mail.username}")
    private String mailUsername;

    @Value("${spring.mail.password}")
    private String mailPassword;

    @Override
    public void run(String... args) {
        System.out.println("📧 Mail Username: " + mailUsername);
        // Print only partial password for safety
        if (mailPassword != null && mailPassword.length() > 4) {
            System.out.println("🔑 Mail Password Loaded: ****"
                    + mailPassword.substring(mailPassword.length() - 4));
        } else {
            System.out.println("⚠️ Mail Password NOT loaded!");
        }
    }
}
