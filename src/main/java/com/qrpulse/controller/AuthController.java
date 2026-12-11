package com.qrpulse.controller;

import com.qrpulse.entity.AppUser;
import com.qrpulse.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public AuthController(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @GetMapping("/")
    String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    String login() {
        return "login";
    }

    @GetMapping("/register")
    String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    String register(@RequestParam String name,
                    @RequestParam String email,
                    @RequestParam String password,
                    Model model) {
        String mail = email.trim().toLowerCase();
        if (password.length() < 8) {
            model.addAttribute("error", "Password kam se kam 8 characters ka rakho.");
            return "register";
        }
        if (users.existsByEmail(mail)) {
            model.addAttribute("error", "Is email se account pehle se hai. Login karo.");
            return "register";
        }
        AppUser u = new AppUser();
        u.setName(name.trim());
        u.setEmail(mail);
        u.setPassword(encoder.encode(password));
        users.save(u);
        return "redirect:/login?registered";
    }
}
