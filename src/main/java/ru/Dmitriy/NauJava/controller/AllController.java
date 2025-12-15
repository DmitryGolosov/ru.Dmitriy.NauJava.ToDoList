package ru.Dmitriy.NauJava.controller;

import ru.Dmitriy.NauJava.entity.User;
import org.example.dima.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.POST})
@RestController
@RequestMapping("/api/all")
public class AllController {
    @Autowired
    private UserService userService;

    @PostMapping("/create/user")
    public ResponseEntity<String> createUser(@RequestBody User user) {
        try {
            userService.saveUser(user);
            return new ResponseEntity<>("User successfully create!", HttpStatusCode.valueOf(200));
        } catch (RuntimeException e) {
            ResponseEntity.status(HttpStatusCode.valueOf(500));
        }
        return null;
    }
}
