package com.example.stegano_app.Repository;

import com.example.stegano_app.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByMail(String mail);
    Optional<User> findByMailAndPass(String mail, String pass); // avoid plain-text passwords in production
}
