package com.uberapp.uber_backend.service;

import com.uberapp.uber_backend.entity.User;
import com.uberapp.uber_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final ApplicationContext applicationContext;

    private PasswordEncoder getPasswordEncoder() {
        return applicationContext.getBean(PasswordEncoder.class);
    }

    public User registerUser(String name, String email,
                             String password, String phone,
                             User.Role role) {
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already registered!");
        }
        if (userRepository.existsByPhone(phone)) {
            throw new RuntimeException("Phone already registered!");
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(getPasswordEncoder().encode(password));
        user.setPhone(phone);
        user.setRole(role);

        return userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
}