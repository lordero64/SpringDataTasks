package com.egorov.springdatatasks.service;

import com.egorov.springdatatasks.entity.User;
import com.egorov.springdatatasks.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OurUserDetailedService implements UserDetailsService {
    private final UserRepository userRepository;
    @Autowired
    public OurUserDetailedService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Loading user by username: {}", username);

        User user = userRepository.findByUsername(username).orElseThrow(() -> {log.warn("User not found with username: {}", username);
            return new UsernameNotFoundException("User not found with username: " + username);
        });


        log.debug("User loaded: {}, role: {}, locked: {}",
                user.getUsername(), user.getRole(), !user.isAccountNonLocked());

        return user;
    }

    public UserDetails loadUserById(Long id) throws UsernameNotFoundException {
        return userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with id: " + id));
    }
}
