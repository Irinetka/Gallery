package com.example.gallery.service;

import com.example.gallery.exception.DuplicateEntityException;
import com.example.gallery.exception.EntityNotFoundException;
import com.example.gallery.exception.ValidationException;
import com.example.gallery.models.User;
import com.example.gallery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Service
@RequiredArgsConstructor
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;

    @Transactional
    public User createUser(User user) {
        validateUser(user);  // ← сначала проверка на null
        log.info("Creating user: {}", user.getUsername());
        if (userRepository.findById(user.getId()).isPresent()) {
            log.warn("Duplicate user id: {}", user.getId());
            throw new DuplicateEntityException("User with id " + user.getId() + " already exists",
                    "Use a free ID or update the existing user");
        }
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            log.warn("Duplicate username: {}", user.getUsername());
            throw new DuplicateEntityException("Username '" + user.getUsername() + "' already exists",
                    "Choose another username");
        }
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            log.warn("Duplicate email: {}", user.getEmail());
            throw new DuplicateEntityException("Email '" + user.getEmail() + "' already exists",
                    "Choose another email");
        }
        User saved = userRepository.save(user);
        log.info("User created successfully: {}", saved.getUsername());
        return saved;
    }

    public Optional<User> getUser(Long id) {
        validateId(id);
        return userRepository.findById(id);
    }

    public List<User> showUsers() { return userRepository.findAll(); }

    @Transactional
    public User update(Long id, User user) {
        validateId(id);
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found",
                        "Check the user ID; it may have been deleted"));
        if (user.getUsername() != null) existing.setUsername(user.getUsername());
        if (user.getEmail() != null) existing.setEmail(user.getEmail());
        if (user.getFullName() != null) existing.setFullName(user.getFullName());
        return userRepository.save(existing);
    }

    @Transactional
    public void deleteUser(Long id) {
        log.info("Deleting user with id: {}", id);
        validateId(id);
        if (userRepository.findById(id).isEmpty()) {
            log.error("User not found for deletion, id: {}", id);
            throw new EntityNotFoundException("User not found",
                    "Nothing to delete: user with ID " + id + " does not exist");
        }
        userRepository.deleteById(id);
        log.info("User deleted successfully, id: {}", id);
    }

    private void validateUser(User user) {
        if (user == null) throw new ValidationException("User cannot be null",
                "Provide a complete user object");
        validateId(user.getId());
        if (user.getUsername() == null || user.getUsername().isBlank())
            throw new ValidationException("Username cannot be empty", "Fill the 'username' field");
        if (user.getEmail() == null || user.getEmail().isBlank())
            throw new ValidationException("Email cannot be empty", "Fill the 'email' field");
    }

    private void validateId(Long id) {
        if (id == null || id <= 0) throw new ValidationException("Id must be positive",
                "ID must be a positive number");
    }
}