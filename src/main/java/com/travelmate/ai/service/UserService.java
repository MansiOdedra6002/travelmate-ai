package com.travelmate.ai.service;

import com.travelmate.ai.entity.User;
import com.travelmate.ai.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository repo;

    public UserService(UserRepository repo) { this.repo = repo; }

    public User getOrCreateGuest() {
        return repo.findByEmail("guest@travelmate.ai").orElseGet(() -> {
            User u = User.builder().name("Guest Traveler").email("guest@travelmate.ai").password("").build();
            return repo.save(u);
        });
    }

    public Optional<User> findById(Long id) { return repo.findById(id); }

    public User save(User user) { return repo.save(user); }
}