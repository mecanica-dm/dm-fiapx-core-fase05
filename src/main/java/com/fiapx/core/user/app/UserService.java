package com.fiapx.core.user.app;

import com.fiapx.core.shared.exception.ConflictException;
import com.fiapx.core.user.domain.model.User;
import com.fiapx.core.user.domain.repository.UserDomainRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private static final String EMAIL_IN_USE = "E-mail já cadastrado";

    private final UserDomainRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserDomainRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public User create(String name, String email, String rawPassword) {
        User user = User.create(name, email, passwordEncoder.encode(rawPassword));
        if (repository.existsByEmail(user.getEmail())) {
            throw new ConflictException(EMAIL_IN_USE);
        }
        try {
            return repository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(EMAIL_IN_USE);
        }
    }

    public Optional<User> findByEmail(String email) {
        return repository.findByEmail(User.normalizeEmail(email));
    }

    public User getById(UUID id) {
        return repository.findByIdOrThrow(id);
    }
}
