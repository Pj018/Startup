package com.controller;

import com.model.*;
import com.repository.*;
import com.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private StartupProfileRepository startupProfileRepository;

    @Autowired
    private VendorProfileRepository vendorProfileRepository;

    @GetMapping("/login")
    public String loginPage(Model model) {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") User user,
                               BindingResult result,
                               @RequestParam("role") String role,
                               @RequestParam(value = "startupName", required = false) String startupName,
                               @RequestParam(value = "industry", required = false) String industry,
                               @RequestParam(value = "stage", required = false) String stage,
                               @RequestParam(value = "businessName", required = false) String businessName,
                               @RequestParam(value = "serviceCategory", required = false) String serviceCategory,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        if (result.hasErrors()) {
            return "auth/register";
        }

        try {
            user.setRole(User.Role.valueOf(role.toUpperCase()));
            User savedUser = userService.registerUser(user);

            // Create profile based on role
            if (user.getRole() == User.Role.FOUNDER && startupName != null) {
                StartupProfile profile = StartupProfile.builder()
                        .user(savedUser)
                        .startupName(startupName)
                        .industry(industry != null ? industry : "TECHNOLOGY")
                        .stage(stage != null ? stage : "IDEA")
                        .build();
                startupProfileRepository.save(profile);
            } else if (user.getRole() == User.Role.VENDOR && businessName != null) {
                VendorProfile vendorProfile = VendorProfile.builder()
                        .user(savedUser)
                        .businessName(businessName)
                        .serviceCategory(serviceCategory != null ? serviceCategory : "CONSULTING")
                        .build();
                vendorProfileRepository.save(vendorProfile);
            }

            redirectAttributes.addFlashAttribute("success", "Registration successful! Please login.");
            return "redirect:/auth/login";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/auth/login";
    }
}
