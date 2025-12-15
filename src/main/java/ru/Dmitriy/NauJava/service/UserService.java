package org.example.dima.service;

import org.example.dima.config.HibernateConfiguration;
import org.example.dima.entity.Role;
import org.example.dima.entity.User;
import org.example.dima.exception.UserNotFound;
import org.example.dima.repository.UserRepository;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;

public class UserService implements UserRepository {
    private final HibernateConfiguration hibernateConfiguration;

    @Autowired
    private RoleService roleService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(HibernateConfiguration hibernateConfiguration) {
        this.hibernateConfiguration = hibernateConfiguration;
    }

    private Properties getProperties() {
        Properties properties = new Properties();
        try (InputStream inputStream = UserService
                .class
                .getClassLoader()
                .getResourceAsStream("security.properties")) {
            if (inputStream == null) {
                return null;
            }
            properties.load(inputStream);
            return properties;
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        return properties;
    }

    @Override
    public void saveUser(User user) {
        Session session = null;
        Properties properties = getProperties();
        assert properties != null;
        Role userRole = roleService
                .findRoleByName("USER")
                .orElseThrow(() -> new RuntimeException("Role not found."));
        try {
            session = hibernateConfiguration.getSessionFactory().openSession();
            Transaction transactionCreateUser = session.getTransaction();
            transactionCreateUser.begin();
            user.setRoleSet(Set.of(userRole));
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            session.persist(user);
            transactionCreateUser.commit();

        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }

    @Override
    public Optional<User> findUserById(Long id) {
        try (Session session = hibernateConfiguration.getSessionFactory().openSession()) {
            Transaction transactionFindUserById = session.getTransaction();
            transactionFindUserById.begin();
            Optional<User> findUser = Optional.ofNullable(session.get(User.class, id));
            transactionFindUserById.commit();
            return findUser;
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public Optional<List<User>> findAllUser() {
        try (Session session = hibernateConfiguration.getSessionFactory().openSession()) {
            Transaction transactionFindAllUsers = session.getTransaction();
            transactionFindAllUsers.begin();
            Optional<List<User>> findUsers = Optional.ofNullable(session
                    .createQuery("from User", User.class)
                    .getResultList());
            transactionFindAllUsers.commit();
            return findUsers;
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
        return Optional.empty();
    }

    private User updateFindUser(User findUser, User updateUser) {
        findUser.setName(updateUser.getName());
        findUser.setSurname(updateUser.getSurname());
        findUser.setEmail(updateUser.getEmail());
        findUser.setPassword(updateUser.getPassword());
        return findUser;
    }

    @Override
    public void updateUserById(Long id, User user) {
        try (Session session = hibernateConfiguration.getSessionFactory().openSession()) {
            Transaction transactionUpdateUser = session.getTransaction();
            User findUser = findUserById(id)
                    .orElseThrow(() -> new UserNotFound("User not found."));
            transactionUpdateUser.begin();
            User updateUser = updateFindUser(findUser, user);
            session.merge(updateUser);
            transactionUpdateUser.commit();
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public void deleteUserById(Long id) {
        try (Session session = hibernateConfiguration.getSessionFactory().openSession()) {
            Transaction transactionDeleteUser = session.getTransaction();
            User findUser = findUserById(id).orElseThrow(() -> new UserNotFound("User not found."));
            transactionDeleteUser.begin();
            if (findUser == null) {
                return;
            }
            session.remove(findUser);
            transactionDeleteUser.commit();
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        try (Session session = hibernateConfiguration.getSessionFactory().openSession()) {
            Transaction transaction = session.getTransaction();
            transaction.begin();
            Optional<User> findUser = Optional.ofNullable(session.createQuery("from User user where user.email = :email", User.class)
                    .setParameter("email", email)
                    .uniqueResult());
            transaction.commit();
            return findUser;
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
        return Optional.empty();
    }
}
