package ru.Dmitriy.NauJava.config;

import org.example.dima.service.RoleService;
import org.example.dima.service.TaskService;
import org.example.dima.service.UserService;
import org.example.dima.service.user_details.UserDetailsProject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SpringConfig {
    @Bean(name = "db_config")
    public HibernateConfiguration hibernateConfiguration() {
        return new HibernateConfiguration();
    }

    @Bean(name = "user_service")
    public UserService userService() {
        HibernateConfiguration configDb = hibernateConfiguration();
        return new UserService(configDb);
    }

    @Bean(name = "task_service")
    public TaskService taskService() {
        HibernateConfiguration hibernateConfiguration = hibernateConfiguration();
        return new TaskService(hibernateConfiguration);
    }

    @Bean(name = "role_service")
    public RoleService roleService() {
        HibernateConfiguration hibernateConfiguration = hibernateConfiguration();
        return new RoleService(hibernateConfiguration);
    }
}
