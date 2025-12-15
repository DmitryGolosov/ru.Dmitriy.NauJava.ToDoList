package ru.Dmitriy.NauJava.config;

import ru.Dmitriy.NauJava.entity.Role;
import ru.Dmitriy.NauJava.entity.Task;
import ru.Dmitriy.NauJava.entity.User;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.io.InputStream;
import java.util.Properties;

public class HibernateConfiguration {

    private SessionFactory sessionFactory;

    private Properties getPropertiesHibernate() {
        Properties properties = new Properties();
        try(InputStream inputStream = HibernateConfiguration.class
                .getClassLoader()
                .getResourceAsStream("hibernate.properties")) {
            if (inputStream == null) {
                return null;
            }
            properties.load(inputStream);
            return properties;
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return properties;
    }

    private Configuration createConfiguration(Properties properties) {
        Configuration configuration = new Configuration();
        configuration.setProperties(properties);
        configuration.addAnnotatedClass(User.class);
        configuration.addAnnotatedClass(Task.class);
        configuration.addAnnotatedClass(Role.class);
        return configuration;
    }

    public SessionFactory getSessionFactory() {
        Properties properties = getPropertiesHibernate();
        Configuration configuration = createConfiguration(properties);
        this.sessionFactory = configuration.buildSessionFactory();
        return sessionFactory;
    }
}
