package ru.Dmitriy.NauJava.repository;

import ru.Dmitriy.NauJava.entity.Role;

import java.util.Optional;

public interface RoleRepository {
    Optional<Role> findRoleByName(String nameRole);
}
