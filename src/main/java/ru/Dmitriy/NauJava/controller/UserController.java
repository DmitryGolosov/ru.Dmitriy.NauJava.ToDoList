package ru.Dmitriy.NauJava.controller;

import org.example.dima.entity.Task;
import org.example.dima.entity.User;
import org.example.dima.exception.TaskNotFound;
import org.example.dima.exception.UserNotFound;
import org.example.dima.service.TaskService;
import org.example.dima.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {
    @Autowired
    private TaskService taskService;
    @Autowired
    private UserService userService;

    @PostMapping("/create/task")
    public ResponseEntity<String> createTask(@RequestBody Task task, Authentication authentication) {
        try {
            String email = authentication.getName();
            User authUser = userService
                    .findByEmail(email)
                    .orElseThrow(() -> new UserNotFound("User not found."));
            taskService.createTask(task, authUser);
            return new ResponseEntity<>("Task created successfully!", HttpStatusCode.valueOf(200));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatusCode.valueOf(500)).body("Internal server error: " + e.getMessage());
        }
    }

    @GetMapping("/auth/check")
    public ResponseEntity<String> checkAuth(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body("Не авторизован");
        }
        String username = authentication.getName();
        String roles = authentication.getAuthorities().toString();
        return ResponseEntity.ok("Пользователь: " + username + ", роли: " + roles);
    }

    @GetMapping("/get/all/task")
    public ResponseEntity<List<Task>> getAllTask(Authentication authentication) {
        try {
            String emailUser = authentication.getName();
            User authUser = userService.findByEmail(emailUser).orElseThrow(() -> new UserNotFound("User not found"));
            List<Task> taskList = taskService.getTaskByUser(authUser);
            System.out.println(taskList);
            return new ResponseEntity<>(taskList, HttpStatusCode.valueOf(200));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatusCode.valueOf(500)).body(null);
        }
    }

    @GetMapping("/get/task/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id, Authentication authentication) {
        try {
            String email = authentication.getName();
            User user = userService
                    .findByEmail(email)
                    .orElseThrow(() -> new UserNotFound("User not found."));
            Task findTask = user.getTaskList()
                    .stream()
                    .filter(task -> task.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new TaskNotFound("Task not found."));
            return new ResponseEntity<>(findTask, HttpStatusCode.valueOf(200));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatusCode.valueOf(500)).body(null);
        }
    }

    private Task updateFindTask(Task old, Task newTask) {
        old.setTitle(newTask.getTitle());
        old.setDescription(newTask.getDescription());
        old.setStatus(newTask.getStatus());
        return old;
    }

    // TODO: переделать данный метод
    @PutMapping("/updateTask/{id}")
    public ResponseEntity<String> updateTask(@PathVariable Long id, Authentication authentication, @RequestBody Task updateTask) {
        try {
            String email = authentication.getName();
            User authUser = userService
                    .findByEmail(email)
                    .orElseThrow(() -> new UserNotFound("User not found."));
            Task findTask = authUser.getTaskList()
                    .stream()
                    .filter(e -> e.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new TaskNotFound("Task not found."));
            Task updateFindTask = updateFindTask(findTask, updateTask);
            taskService.updateTask(updateFindTask.getId(), updateTask);
            return new ResponseEntity<>("Task is updated successfully!", HttpStatus.NO_CONTENT);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatusCode.valueOf(500)).body("Internal server error: " + e.getMessage());
        }
    }

    @DeleteMapping("/delete/task/{id}")
    public ResponseEntity<String> deleteTask(@PathVariable Long id, Authentication authentication) {
        try {
            String email = authentication.getName();
            User authUser = userService
                    .findByEmail(email)
                    .orElseThrow(() -> new UserNotFound("User is't authentication."));
            Task findTask = authUser.getTaskList()
                    .stream()
                    .filter(task -> task.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new TaskNotFound("Task not found."));
            taskService.deleteTask(findTask.getId());
            return new ResponseEntity<>("Delete task is successfully!", HttpStatusCode.valueOf(201));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatusCode.valueOf(500)).body("Internal server error: " + e.getMessage());
        }
    }

    @GetMapping("/filter/task")
    public ResponseEntity<List<Task>> filterTaskStatus(Authentication authentication,
                                                       @RequestParam(required = false) Boolean status) {
        try {
            String email = authentication.getName();
            User authUser = userService
                    .findByEmail(email)
                    .orElseThrow(() -> new UserNotFound("User is not authenthication."));
            List<Task> filterTask = taskService.filterStatusTask(status, authUser);
            return ResponseEntity.ok(filterTask);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatusCode.valueOf(500)).body(null);
        }
    }
}
