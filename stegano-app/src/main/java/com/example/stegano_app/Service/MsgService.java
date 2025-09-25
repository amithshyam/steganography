package com.example.stegano_app.Service;

import com.example.stegano_app.Entity.Message;
import com.example.stegano_app.Entity.User;
import com.example.stegano_app.Repository.MsgRepository;
import com.example.stegano_app.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MsgService {

    @Autowired
    private MsgRepository msgRepository;

    @Autowired
    private UserRepository userRepository;

    // Save message (use only after encodedImgPath is set)
    public Message saveMsg(Message message) {
        // Fetch sender and receiver from DB
        User sender = userRepository.findById(message.getSender().getUser_id())
                .orElseThrow(() -> new RuntimeException("Sender not found"));
        User receiver = userRepository.findById(message.getReceiver().getUser_id())
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        message.setSender(sender);
        message.setReceiver(receiver);
        message.setReceiverMail(receiver.getMail());

        // encodedImgPath must already be set before saving
        if (message.getEncodedImgPath() == null) {
            throw new RuntimeException("Encoded image path is null! Encode before saving.");
        }

        return msgRepository.save(message);
    }

    // Get message by ID
    public Message getMessageById(Long id) {
        return msgRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Message not found"));
    }

    // Get all messages sent by a specific user
    public List<Message> getMessagesBySender(User sender) {
        return msgRepository.findBySender(sender);
    }

    // Get all messages received by a specific user
    public List<Message> getMessagesByReceiver(User receiver) {
        return msgRepository.findByReceiver(receiver);
    }
}
