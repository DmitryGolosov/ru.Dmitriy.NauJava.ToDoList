package ru.Dmitriy.NauJava.repository;

import ru.Dmitriy.NauJava.entity.User;

import java.util.List;
import java.util.Optional;


public interface UserRepository {
    void saveUser(User user);
    Optional<User> findUserById(Long id);
    Optional<List<User>> findAllUser();
    void updateUserById(Long id, User user);
    void deleteUserById(Long id);
    Optional<User> findByEmail(String email);
}
