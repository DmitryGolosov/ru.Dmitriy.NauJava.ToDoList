package org.example.dima.service.user_details;

import org.example.dima.entity.Role;
import org.example.dima.entity.User;
import org.example.dima.exception.UserNotFound;
import org.example.dima.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public class UserDetailsProject implements UserDetailsService {
    @Autowired
    UserService userService;

    private User findUserByEmail(String email) {
        return userService
                .findByEmail(email)
                .orElseThrow(() -> new UserNotFound("User not found."));
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User findUser = findUserByEmail(username);
        return org.springframework.security.core.userdetails.User
                .builder()
                .username(findUser.getEmail())
                .password(findUser.getPassword())
                .roles(findUser.getRoleSet()
                        .stream()
                        .map(Role::getName)       // берём имя каждой роли
                        .toArray(String[]::new))
                .build();
    }
}
