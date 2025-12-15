package ru.Dmitriy.NauJava.repository;

import ru.Dmitriy.NauJava.entity.Task;
import ru.Dmitriy.NauJava.entity.User;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    void createTask(Task task, User authUser);
    Optional<Task> findTaskById(Long id);
    List<Task> findAllTasks();
    void updateTask(Long id, Task task);
    void deleteTask(Long id);
    List<Task> filterStatusTask(Boolean status, User user);

    List<Task> getTaskByUser(User authUser);
}
