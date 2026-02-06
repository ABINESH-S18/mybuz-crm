package com.mybuz.user.service;

import com.mybuz.user.dto.UserDTO;
import com.mybuz.user.model.AppUser;
import com.mybuz.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public List<AppUser> findAll() {
        return userRepository.findAll();
    }

    public Optional<AppUser> findById(UUID id) {
        return userRepository.findByIdAndDeletedAtIsNull(id);
    }

    public Optional<AppUser> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<AppUser> update(UUID id, UserDTO userDTO) {
        return userRepository.findById(id).map(user -> {
            if (userDTO.getFirstName() != null) {
                user.setFirstName(userDTO.getFirstName());
            }
            if (userDTO.getLastName() != null) {
                user.setLastName(userDTO.getLastName());
            }
            if (userDTO.getEmail() != null) {
                user.setEmail(userDTO.getEmail());
            }
            if (userDTO.getStatus() != null) {
                user.setStatus(AppUser.UserStatus.valueOf(userDTO.getStatus()));
            }
            return userRepository.save(user);
        });
    }

    public boolean delete(UUID id) {
        return userRepository.findById(id).map(user -> {
            user.setDeletedAt(LocalDateTime.now());
            userRepository.save(user);
            return true;
        }).orElse(false);
    }
}
