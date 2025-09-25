package com.example.stegano_app.Repository;

import com.example.stegano_app.Entity.Encode;
import com.example.stegano_app.Entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EncodedImageRepository extends JpaRepository<Encode, Long> {

    // Make sure it returns Optional<Encode>
    Optional<Encode> findByMessage(Message message);

}
