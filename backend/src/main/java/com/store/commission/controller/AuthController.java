package com.store.commission.controller;

import com.store.commission.model.Employee;
import com.store.commission.repository.InMemoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private InMemoryRepository repository;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        Map<String, Object> response = new HashMap<>();

        if ("admin".equals(username) && "admin123".equals(password)) {
            response.put("token", "admin-token-" + System.currentTimeMillis());
            response.put("user", createUserInfo(0L, "系统管理员", "管理员"));
            return ResponseEntity.ok(response);
        }

        Employee employee = repository.findEmployeeByName(username);
        if (employee != null && "123456".equals(password)) {
            response.put("token", "employee-token-" + System.currentTimeMillis());
            response.put("user", createUserInfo(employee.getId(), employee.getName(), employee.getPosition()));
            return ResponseEntity.ok(response);
        }

        response.put("error", "用户名或密码错误");
        return ResponseEntity.status(401).body(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "退出成功");
        return ResponseEntity.ok(response);
    }

    private Map<String, Object> createUserInfo(Long id, String name, String position) {
        Map<String, Object> user = new HashMap<>();
        user.put("id", id);
        user.put("name", name);
        user.put("position", position);
        return user;
    }
}
