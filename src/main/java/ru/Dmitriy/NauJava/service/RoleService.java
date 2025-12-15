package org.example.dima.service;

import org.example.dima.config.HibernateConfiguration;
import org.example.dima.entity.Role;
import org.example.dima.repository.RoleRepository;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

public class RoleService implements RoleRepository {
    private final HibernateConfiguration hibernateConfiguration;

    @Autowired
    public RoleService(HibernateConfiguration hibernateConfiguration) {
        this.hibernateConfiguration = hibernateConfiguration;
    }

    @Override
    public Optional<Role> findRoleByName(String nameRole) {
        try (Session session = hibernateConfiguration.getSessionFactory().openSession()) {
            Transaction transaction = session.getTransaction();
            transaction.begin();
            Role findRole = session
                    .createQuery("from Role role where role.name = :name", Role.class)
                    .setParameter("name", nameRole)
                    .uniqueResult();
            transaction.commit();
            return Optional.ofNullable(findRole);
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
        return Optional.empty();
    }
}
