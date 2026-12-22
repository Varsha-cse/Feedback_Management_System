package com.ifet.feedback.controller;

import com.ifet.feedback.model.User;
import com.ifet.feedback.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @PostMapping("/register")
    public String saveUser(@RequestParam String name,
                           @RequestParam String email,
                           @RequestParam String password,
                           @RequestParam String role,
                           Model model) {

        if (userRepository.existsByEmail(email)) {
            model.addAttribute("error", "Email already registered");
            return "register";
        }

        if (!role.equals("STUDENT") && !role.equals("FACULTY")) {
            model.addAttribute("error", "Invalid role");
            return "register";
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);

        userRepository.save(user);

        return "redirect:/login?registered";
    }

    @PostMapping("/auth-login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null ||
                !passwordEncoder.matches(password, user.getPassword())) {
            model.addAttribute("error", "Invalid email or password");
            return "login";
        }

        session.setAttribute("email", user.getEmail());
        session.setAttribute("role", user.getRole());

        if (user.getRole().equals("FACULTY")) {
            return "redirect:/faculty";
        }

        if (user.getRole().equals("ADMIN")) {
            return "redirect:/admin";
        }

        return "redirect:/student";
    }
}