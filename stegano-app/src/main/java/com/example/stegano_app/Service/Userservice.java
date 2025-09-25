package com.example.stegano_app.Service;

import com.example.stegano_app.Entity.User;
import com.example.stegano_app.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class Userservice {

    @Autowired
    private UserRepository userRepository;

    // ✅ Register new user
    public User registerUser(User user) {
        if (userRepository.findByMail(user.getMail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }
        return userRepository.save(user);
    }

    // ✅ Login user (plain-text, not secure)
    public Optional<User> loginUser(String mail, String pass) {
        return userRepository.findByMailAndPass(mail, pass);
    }

    // ✅ Get user by ID
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + id));
    }

    // ✅ Get user by email
    public User getUserByEmail(String mail) {
        return userRepository.findByMail(mail)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + mail));
    }

    // ✅ Update user
    public User updateUser(Long id, User updatedUser) {
        User existingUser = getUserById(id);

        existingUser.setName(updatedUser.getName());
        existingUser.setMail(updatedUser.getMail());
        existingUser.setPass(updatedUser.getPass());

        return userRepository.save(existingUser);
    }

    // ✅ Delete user
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found with ID: " + id);
        }
        userRepository.deleteById(id);
    }

    // ✅ Get all users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
