package org.example.dima.service;

import org.example.dima.config.HibernateConfiguration;
import org.example.dima.entity.Task;
import org.example.dima.entity.User;
import org.example.dima.exception.TaskNotFound;
import org.example.dima.repository.TaskRepository;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

public class TaskService implements TaskRepository {
    private HibernateConfiguration hibernateConfiguration;

    @Autowired
    public TaskService(HibernateConfiguration hibernateConfiguration) {
        this.hibernateConfiguration = hibernateConfiguration;
    }

    @Override
    public void createTask(Task task, User authUser) {
        Transaction transaction = null;
        try (Session session = hibernateConfiguration.getSessionFactory().openSession()) {
            transaction = session.beginTransaction(); // начинаем транзакцию
            User user = session.get(User.class, authUser.getId());
            task.setUser(user);
            session.persist(task); // сохраняем задачу
            transaction.commit();  // фиксируем изменения
            System.out.println("Задача создана успешно!");
        } catch (RuntimeException e) {
            if (transaction != null) transaction.rollback(); // откат при ошибке
            e.printStackTrace();
        }
    }

    @Override
    public Optional<Task> findTaskById(Long id) {
        try (Session session = hibernateConfiguration.getSessionFactory().openSession()) {
            Transaction transactionFindTask = session.getTransaction();
            transactionFindTask.begin();
            Optional<Task> findTask = Optional.ofNullable(session.get(Task.class, id));
            transactionFindTask.commit();
            return findTask;
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<Task> findAllTasks() {
        try (Session session = hibernateConfiguration.getSessionFactory().openSession()) {
            Transaction transactionFindAllTask = session.getTransaction();
            transactionFindAllTask.begin();
            List<Task> taskList = session.createQuery("from Task", Task.class).list();
            transactionFindAllTask.commit();
            return taskList;
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
        return null;
    }

    private Task updateFindTask(Task findTask, Task update) {
        findTask.setTitle(update.getTitle());
        findTask.setDescription(update.getDescription());
        findTask.setStatus(update.getStatus());
        return findTask;
    }

    @Override
    public void updateTask(Long id, Task task) {
        try (Session session = hibernateConfiguration.getSessionFactory().openSession()) {
            Transaction updateTask = session.getTransaction();
            Task findTask = findTaskById(id)
                    .orElseThrow(() -> new TaskNotFound("This task not found."));
            updateTask.begin();
            Task newTask = updateFindTask(findTask, task);
            session.merge(newTask);
            updateTask.commit();
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public void deleteTask(Long id) {
        try (Session session = hibernateConfiguration.getSessionFactory().openSession()) {
            Transaction transactionDeleteTask = session.getTransaction();
            Task findTask = findTaskById(id)
                    .orElseThrow(() -> new TaskNotFound("Task not found."));
            transactionDeleteTask.begin();
            session.remove(findTask);
            transactionDeleteTask.commit();
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public List<Task> filterStatusTask(Boolean status, User user) {
        return user.getTaskList()
                .stream()
                .filter(task -> task.getStatus().equals(status))
                .toList();
    }

    @Override
    public List<Task> getTaskByUser(User authUser) {
        try (Session session = hibernateConfiguration.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Task t where t.user.id = :userId", Task.class)
                    .setParameter("userId", authUser.getId())
                    .list();
        } catch (RuntimeException e) {
            System.out.println("GetTaskByUser error: " + e.getMessage());
            return List.of();
        }
    }
}
