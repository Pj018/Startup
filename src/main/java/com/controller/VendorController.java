package com.controller;

import com.model.*;
import com.repository.*;
import com.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/vendor")
public class VendorController {

    @Autowired private UserService userService;
    @Autowired private VendorProfileRepository vendorProfileRepo;
    @Autowired private ServiceListingRepository serviceListingRepo;
    @Autowired private ClientOrderRepository orderRepo;
    @Autowired private ReviewRepository reviewRepo;

    private User getCurrentUser(Authentication auth) {
        return userService.findByEmail(auth.getName());
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        VendorProfile profile = vendorProfileRepo.findByUser(user).orElse(null);
        model.addAttribute("user", user);
        model.addAttribute("profile", profile);
        if (profile != null) {
            model.addAttribute("services", serviceListingRepo.findByVendorProfile(profile));
            model.addAttribute("orders", orderRepo.findByVendor(user));
            model.addAttribute("reviews", reviewRepo.findByVendorProfile(profile));
            model.addAttribute("pendingOrders", orderRepo.countByVendorAndStatus(user, ClientOrder.Status.PENDING));
            model.addAttribute("activeOrders", orderRepo.countByVendorAndStatus(user, ClientOrder.Status.IN_PROGRESS));
            model.addAttribute("completedOrders", orderRepo.countByVendorAndStatus(user, ClientOrder.Status.COMPLETED));
        }
        return "vendor/dashboard";
    }

    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        VendorProfile profile = vendorProfileRepo.findByUser(user).orElse(new VendorProfile());
        model.addAttribute("user", user);
        model.addAttribute("profile", profile);
        return "vendor/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(Authentication auth, @RequestParam String businessName,
                                @RequestParam String serviceCategory, @RequestParam(required = false) String description,
                                @RequestParam(required = false) String experience, @RequestParam(required = false) String certifications,
                                @RequestParam(required = false) String location, @RequestParam(required = false) String website,
                                RedirectAttributes ra) {
        User user = getCurrentUser(auth);
        VendorProfile profile = vendorProfileRepo.findByUser(user).orElse(new VendorProfile());
        profile.setUser(user);
        profile.setBusinessName(businessName);
        profile.setServiceCategory(serviceCategory);
        profile.setDescription(description);
        profile.setExperience(experience);
        profile.setCertifications(certifications);
        profile.setLocation(location);
        profile.setWebsite(website);
        vendorProfileRepo.save(profile);
        ra.addFlashAttribute("success", "Profile updated!");
        return "redirect:/vendor/profile";
    }

    @GetMapping("/services")
    public String services(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        VendorProfile profile = vendorProfileRepo.findByUser(user).orElse(null);
        model.addAttribute("user", user);
        model.addAttribute("profile", profile);
        if (profile != null) {
            model.addAttribute("services", serviceListingRepo.findByVendorProfile(profile));
        }
        return "vendor/services";
    }

    @GetMapping("/service/create")
    public String createServicePage() {
        return "redirect:/vendor/services";
    }

    @PostMapping("/service/create")
    public String createService(Authentication auth, 
                                @RequestParam String title,
                                @RequestParam(required = false) String description, 
                                @RequestParam(required = false) BigDecimal price,
                                @RequestParam(required = false) String category, 
                                @RequestParam(required = false) String deliveryTime,
                                RedirectAttributes ra) {
        User user = getCurrentUser(auth);
        
        // Ensure profile exists
        VendorProfile profile = vendorProfileRepo.findByUser(user).orElseGet(() -> {
            VendorProfile newProfile = VendorProfile.builder()
                    .user(user)
                    .businessName(user.getFullName() != null ? user.getFullName() : "My Business")
                    .serviceCategory(category != null ? category : "CONSULTING")
                    .build();
            return vendorProfileRepo.save(newProfile);
        });

        if (price == null) price = BigDecimal.ZERO;

        ServiceListing service = ServiceListing.builder()
                .vendorProfile(profile)
                .title(title)
                .description(description)
                .price(price)
                .category(category)
                .deliveryTime(deliveryTime)
                .active(true)
                .build();
                
        serviceListingRepo.save(service);
        
        ra.addFlashAttribute("success", "Service listed successfully!");
        return "redirect:/vendor/services";
    }

    @PostMapping("/service/{id}/toggle")
    public String toggleService(@PathVariable Long id, RedirectAttributes ra) {
        ServiceListing s = serviceListingRepo.findById(id).orElseThrow();
        s.setActive(!s.isActive());
        serviceListingRepo.save(s);
        ra.addFlashAttribute("success", "Service status updated!");
        return "redirect:/vendor/services";
    }

    @GetMapping("/orders")
    public String orders(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        model.addAttribute("user", user);
        model.addAttribute("orders", orderRepo.findByVendor(user));
        return "vendor/orders";
    }

    @PostMapping("/order/{id}/status")
    public String updateOrderStatus(@PathVariable Long id, @RequestParam String status, RedirectAttributes ra) {
        ClientOrder order = orderRepo.findById(id).orElseThrow();
        order.setStatus(ClientOrder.Status.valueOf(status));
        if (status.equals("COMPLETED")) order.setCompletedAt(LocalDateTime.now());
        orderRepo.save(order);
        ra.addFlashAttribute("success", "Order status updated!");
        return "redirect:/vendor/orders";
    }

    @GetMapping("/reviews")
    public String reviews(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        VendorProfile profile = vendorProfileRepo.findByUser(user).orElse(null);
        model.addAttribute("user", user);
        model.addAttribute("profile", profile);
        if (profile != null) {
            model.addAttribute("reviews", reviewRepo.findByVendorProfile(profile));
        }
        return "vendor/reviews";
    }

    @GetMapping("/analytics")
    public String analytics(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        VendorProfile profile = vendorProfileRepo.findByUser(user).orElse(null);
        model.addAttribute("user", user);
        model.addAttribute("profile", profile);
        if (profile != null) {
            model.addAttribute("totalServices", serviceListingRepo.findByVendorProfile(profile).size());
            model.addAttribute("totalOrders", orderRepo.findByVendor(user).size());
            model.addAttribute("completedOrders", orderRepo.countByVendorAndStatus(user, ClientOrder.Status.COMPLETED));
            model.addAttribute("pendingOrders", orderRepo.countByVendorAndStatus(user, ClientOrder.Status.PENDING));
            Double avgRating = reviewRepo.getAverageRatingByVendor(profile);
            model.addAttribute("avgRating", avgRating != null ? avgRating : 0.0);
            model.addAttribute("totalReviews", reviewRepo.findByVendorProfile(profile).size());
        }
        return "vendor/analytics";
    }
}
