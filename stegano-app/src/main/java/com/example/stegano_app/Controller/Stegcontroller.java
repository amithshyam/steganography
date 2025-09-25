package com.example.stegano_app.Controller;

import com.example.stegano_app.Entity.Message;
import com.example.stegano_app.Entity.User;
import com.example.stegano_app.Repository.UserRepository;
import com.example.stegano_app.Service.EmailService;
import com.example.stegano_app.Service.MsgService;
import com.example.stegano_app.Service.StegoDCTService;
import com.example.stegano_app.Service.Userservice;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "http://localhost:5174")
@RequestMapping("/steg")
public class Stegcontroller {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MsgService msgService;

    @Autowired
    private Userservice userService;

    @Autowired
    private StegoDCTService stegoDCTService;

    @Autowired
    private EmailService emailService;

    // Register user
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        try {
            User registered = userService.registerUser(user);
            return ResponseEntity.ok(registered);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    // Get user by email
    @GetMapping("/users/email/{mail}")
    public User getUserByEmail(@PathVariable String mail) {
        return userService.getUserByEmail(mail);
    }
    // ✅ Login user with proper HTTP status
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginRequest) {
        Optional<User> user = userService.loginUser(
                loginRequest.getMail().trim(),
                loginRequest.getPass().trim()
        );

        if (user.isPresent()) {
            return ResponseEntity.ok(user.get()); // send user object as JSON
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid Credentials ❌"));
        }
    }


    // Save message and encode into image
    @PostMapping("/msg")
    public ResponseEntity<String> saveMsg(
            @RequestParam("senderId") Long senderId,
            @RequestParam("receiverId") Long receiverId,
            @RequestParam("msg") String msgText,
            @RequestParam("key") String key,
            @RequestParam("file") MultipartFile file
    ) {
        try {
            User sender = userRepository.findById(senderId)
                    .orElseThrow(() -> new RuntimeException("Sender not found"));
            User receiver = userRepository.findById(receiverId)
                    .orElseThrow(() -> new RuntimeException("Receiver not found"));

            // Create message entity but DO NOT save yet
            Message message = new Message();
            message.setSender(sender);
            message.setReceiver(receiver);
            message.setMsg(msgText);
            message.setKey(key);
            message.setReceiverMail(receiver.getMail());

            // Encode first (this also sets encodedImgPath and saves the entity)
            String encodedPath = stegoDCTService.encodeMessageFromUpload(message, file);

            return ResponseEntity.ok("Message encoded and saved successfully ✅ Path: " + encodedPath);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    // Get message by ID
    @GetMapping("/messages/{id}")
    public ResponseEntity<?> getMessageById(@PathVariable Long id) {
        try {
            Message message = msgService.getMessageById(id);
            return ResponseEntity.ok(message);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }


    // Get all messages sent by sender email
    @GetMapping("/messages/sender/{mail}")
    public List<Message> getMessagesBySender(@PathVariable String mail) {
        User sender = userService.getUserByEmail(mail);
        return msgService.getMessagesBySender(sender);
    }

    // Get all messages received by receiver email
    @GetMapping("/messages/receiver/{mail}")
    public List<Message> getMessagesByReceiver(@PathVariable String mail) {
        User receiver = userService.getUserByEmail(mail);
        return msgService.getMessagesByReceiver(receiver);
    }

    // Send email
    @PostMapping("/emailsender")
    public String sendEmail(@RequestBody Message message) {
        try {
            emailService.sendEncodedImage(message);
            return "Secure email sent to " + message.getReceiverMail();
        } catch (MessagingException e) {
            e.printStackTrace();
            return "Error occurred while sending email";
        }
    }

    // Encode message using DCT
    @PostMapping("/dct/encode/{msgId}")
    public ResponseEntity<String> encodeDCT(@PathVariable Long msgId,
                                            @RequestParam("file") MultipartFile file) {
        try {
            Message msg = msgService.getMessageById(msgId);

            // Pass both message and uploaded file
            String encodedPath = stegoDCTService.encodeMessageFromUpload(msg, file);

            // Save updated message
            msgService.saveMsg(msg);

            return ResponseEntity.ok("Message encoded with DCT ✅ Path: " + encodedPath);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    // Decode message from uploaded encoded image
    @PostMapping("/decode")
    public ResponseEntity<String> decodeMessage(@RequestParam("file") MultipartFile file,
                                                @RequestParam("key") String key) {
        try {
            String decodedMsg = stegoDCTService.decodeFromFile(file, key);
            return ResponseEntity.ok(decodedMsg);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error decoding message: " + e.getMessage());
        }
    }
}
