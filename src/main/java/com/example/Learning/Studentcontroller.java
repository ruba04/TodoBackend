package com.example.Learning;

import com.example.Learning.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/student")

public class Studentcontroller {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;


    @PostMapping("/register")
    public String register(@RequestBody Student student) {
        if (studentRepository.findByEmail(student.getEmail()).isPresent()) {
            return "Email already registered!";
        }
        student.setPassword(passwordEncoder.encode(student.getPassword()));
        student.setTodos(new ArrayList<>()); // Initialize empty todo list
        studentRepository.save(student);
        return "Student registered successfully!";
    }


    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Student student) {
        Optional<Student> dbStudent = studentRepository.findByEmail(student.getEmail());
        Map<String, String> response = new HashMap<>();

        if (dbStudent.isPresent() && passwordEncoder.matches(student.getPassword(), dbStudent.get().getPassword())) {
            String token = jwtService.generateToken(student.getEmail());
            response.put("message", "Login successful");
            response.put("token", token);
        } else {
            response.put("message", "Invalid email or password");
        }
        return response;
    }


    @PostMapping("/todo")
    public String addTodo(@RequestHeader("Authorization") String authHeader, @RequestBody Map<String, String> req) {
        String token = authHeader.substring(7);
        String email = jwtService.extractEmail(token);

        Optional<Student> studentOpt = studentRepository.findByEmail(email);
        if (studentOpt.isEmpty()) {
            return "Invalid token or user not found!";
        }

        Student student = studentOpt.get();
        List<String> todos = student.getTodos() == null ? new ArrayList<>() : student.getTodos();
        todos.add(req.get("todo")); // Add new todo
        student.setTodos(todos);
        studentRepository.save(student);
        return "Todo added successfully!";
    }


    @GetMapping("/todo")
    public List<String> getTodos(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        String email = jwtService.extractEmail(token);

        Optional<Student> studentOpt = studentRepository.findByEmail(email);
        return studentOpt.map(Student::getTodos).orElse(Collections.emptyList());
    }


    @DeleteMapping("/todo/{index}")
    public String deleteTodo(@RequestHeader("Authorization") String authHeader, @PathVariable int index) {
        String token = authHeader.substring(7);
        String email = jwtService.extractEmail(token);

        Optional<Student> studentOpt = studentRepository.findByEmail(email);
        if (studentOpt.isEmpty()) {
            return "Invalid token or user not found!";
        }

        Student student = studentOpt.get();
        List<String> todos = student.getTodos();
        if (todos == null || index < 0 || index >= todos.size()) {
            return "Invalid index!";
        }

        todos.remove(index);
        student.setTodos(todos);
        studentRepository.save(student);
        return "Todo deleted successfully!";
    }
}
