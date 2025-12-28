package org.example.digitalbank.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/admin-dashboard")
    public String adminDashboard(Authentication authentication, Model model) {
        if (authentication != null) {
            model.addAttribute("username", authentication.getName());
        }
        return "admin-dashboard";
    }

    @GetMapping("/user-dashboard")
    public String userDashboard(Authentication authentication, Model model) {
        if (authentication != null) {
            model.addAttribute("username", authentication.getName());
        }
        return "user-dashboard";
    }

    @GetMapping("/clients")
    public String clients(Authentication authentication, Model model) {
        if (authentication != null) {
            model.addAttribute("username", authentication.getName());
        }
        return "clients";
    }

    @GetMapping("/comptes")
    public String comptes(Authentication authentication, Model model) {
        if (authentication != null) {
            model.addAttribute("username", authentication.getName());
        }
        return "comptes";
    }

    @GetMapping("/operations")
    public String operations(Authentication authentication, Model model) {
        if (authentication != null) {
            model.addAttribute("username", authentication.getName());
        }
        return "operations";
    }

    @GetMapping("/client-accounts")
    public String clientAccounts() {
        return "client-accounts";
    }

    @GetMapping("/account-detail")
    public String accountDetail() {
        return "account-detail";
    }

    @GetMapping("/signup")
    public String signup() {
        return "signup";
    }
}