package com.example.stegano_app.Repository;// In MsgRepository.java
import com.example.stegano_app.Entity.Message;
import com.example.stegano_app.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MsgRepository extends JpaRepository<Message,Long> {
    List<Message> findBySender(User sender);
    List<Message> findByReceiver(User receiver); // Corrected the method name
}