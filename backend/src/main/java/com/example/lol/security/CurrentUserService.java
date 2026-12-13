package com.example.lol.security;

import com.example.lol.entity.Role;
import com.example.lol.entity.User;
import com.example.lol.exception.ApiException;
import com.example.lol.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        return userRepository.findByUsernameIgnoreCase(authentication.getName());
    }

    public User requireUser() {
        return currentUser().orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "请先登录"));
    }

    public User requireAdmin() {
        User user = requireUser();
        if (user.getRole() != Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "需要管理员权限");
        }
        return user;
    }

    public boolean isAdmin() {
        return currentUser().map(user -> user.getRole() == Role.ADMIN).orElse(false);
    }
}
