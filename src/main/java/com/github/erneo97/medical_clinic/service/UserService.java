package com.github.erneo97.medical_clinic.service;

import com.github.erneo97.medical_clinic.dto.user.UserCreateCommand;
import com.github.erneo97.medical_clinic.exception.UserNotFoundException;
import com.github.erneo97.medical_clinic.mapper.UserMapper;
import com.github.erneo97.medical_clinic.model.Role;
import com.github.erneo97.medical_clinic.model.User;
import com.github.erneo97.medical_clinic.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User createUser(UserCreateCommand command) {
        User newUser = userMapper.toUser(command);
        newUser.setPassword(passwordEncoder.encode(newUser.getPassword()));
        return userRepository.save(newUser);
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public void removeUser(Long id) {
        existByIdIfNotThrowException(id);
        userRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public boolean existsByEmailIgnoreCase(String email) {
        return userRepository.existsByEmailIgnoreCase(email);
    }

    private void existByIdIfNotThrowException(Long id) {
        if( !userRepository.existsById(id) ) {
            throw new UserNotFoundException(id);
        }
    }
}
