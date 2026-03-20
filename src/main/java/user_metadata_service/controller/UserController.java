package user_metadata_service.controller;


import user_metadata_service.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import user_metadata_service.service.UserService;

import java.util.UUID;

@RestController
@RequestMapping("/user")
@Slf4j
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        long start = System.currentTimeMillis();
        User saved = userService.createUser(user);
        long latency = System.currentTimeMillis() - start;
        log.info("RequestID={}, Latency={}ms", UUID.randomUUID(), latency);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable String id) {
        long start = System.currentTimeMillis();
        User found = userService.getUser(id);
        long latency = System.currentTimeMillis() - start;
        log.info("RequestID={}, Latency={}ms", UUID.randomUUID(), latency);
        return ResponseEntity.ok(found);
    }
}