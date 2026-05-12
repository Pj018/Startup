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
import java.time.LocalDateTime;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private UserService userService;
    @Autowired private VendorProfileRepository vendorProfileRepo;
    @Autowired private ForumPostRepository forumPostRepo;
    @Autowired private SupportTicketRepository ticketRepo;
    @Autowired private LearningResourceRepository learningRepo;
    @Autowired private ResourceRepository resourceRepo;
    @Autowired private RoadmapRepository roadmapRepo;
    @Autowired private LegalServiceRepository legalRepo;

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        User user = userService.findByEmail(auth.getName());
        model.addAttribute("user", user);
        model.addAttribute("totalFounders", userService.countByRole(User.Role.FOUNDER));
        model.addAttribute("totalLearners", userService.countByRole(User.Role.LEARNER));
        model.addAttribute("totalVendors", userService.countByRole(User.Role.VENDOR));
        model.addAttribute("pendingVendors", vendorProfileRepo.findByVerificationStatus(VendorProfile.VerificationStatus.PENDING).size());
        model.addAttribute("openTickets", ticketRepo.countByStatus(SupportTicket.Status.OPEN));
        model.addAttribute("totalPosts", forumPostRepo.count());
        model.addAttribute("totalResources", learningRepo.count());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(Authentication auth, Model model, @RequestParam(required = false) String role) {
        model.addAttribute("user", userService.findByEmail(auth.getName()));
        if (role != null && !role.isEmpty()) {
            model.addAttribute("users", userService.findByRole(User.Role.valueOf(role)));
        } else {
            model.addAttribute("users", userService.findAll());
        }
        model.addAttribute("selectedRole", role);
        return "admin/users";
    }

    @PostMapping("/user/{id}/toggle")
    public String toggleUser(@PathVariable Long id, RedirectAttributes ra) {
        userService.toggleUserStatus(id);
        ra.addFlashAttribute("success", "User status updated!");
        return "redirect:/admin/users";
    }

    @GetMapping("/vendors")
    public String vendors(Authentication auth, Model model) {
        model.addAttribute("user", userService.findByEmail(auth.getName()));
        model.addAttribute("pendingVendors", vendorProfileRepo.findByVerificationStatus(VendorProfile.VerificationStatus.PENDING));
        model.addAttribute("verifiedVendors", vendorProfileRepo.findByVerificationStatus(VendorProfile.VerificationStatus.VERIFIED));
        model.addAttribute("rejectedVendors", vendorProfileRepo.findByVerificationStatus(VendorProfile.VerificationStatus.REJECTED));
        return "admin/vendors";
    }

    @PostMapping("/vendor/{id}/verify")
    public String verifyVendor(@PathVariable Long id, @RequestParam String status, RedirectAttributes ra) {
        VendorProfile vp = vendorProfileRepo.findById(id).orElseThrow();
        vp.setVerificationStatus(VendorProfile.VerificationStatus.valueOf(status));
        vendorProfileRepo.save(vp);
        ra.addFlashAttribute("success", "Vendor " + status.toLowerCase() + "!");
        return "redirect:/admin/vendors";
    }

    @GetMapping("/content")
    public String content(Authentication auth, Model model) {
        model.addAttribute("user", userService.findByEmail(auth.getName()));
        model.addAttribute("posts", forumPostRepo.findAllByOrderByCreatedAtDesc());
        return "admin/content";
    }

    @PostMapping("/post/{id}/delete")
    public String deletePost(@PathVariable Long id, RedirectAttributes ra) {
        forumPostRepo.deleteById(id);
        ra.addFlashAttribute("success", "Post deleted!");
        return "redirect:/admin/content";
    }

    @GetMapping("/tickets")
    public String tickets(Authentication auth, Model model) {
        model.addAttribute("user", userService.findByEmail(auth.getName()));
        model.addAttribute("tickets", ticketRepo.findAllByOrderByCreatedAtDesc());
        return "admin/tickets";
    }

    @PostMapping("/ticket/{id}/respond")
    public String respondTicket(@PathVariable Long id, @RequestParam String response,
                                @RequestParam String status, RedirectAttributes ra) {
        SupportTicket t = ticketRepo.findById(id).orElseThrow();
        t.setAdminResponse(response);
        t.setStatus(SupportTicket.Status.valueOf(status));
        if (status.equals("RESOLVED")) t.setResolvedAt(LocalDateTime.now());
        ticketRepo.save(t);
        ra.addFlashAttribute("success", "Ticket updated!");
        return "redirect:/admin/tickets";
    }

    @GetMapping("/resources")
    public String resources(Authentication auth, Model model) {
        model.addAttribute("user", userService.findByEmail(auth.getName()));
        model.addAttribute("learningResources", learningRepo.findAll());
        model.addAttribute("localResources", resourceRepo.findAll());
        return "admin/resources";
    }

    @PostMapping("/learning-resource/create")
    public String createLearningResource(@RequestParam String title, @RequestParam String category,
                                         @RequestParam String contentType, @RequestParam(required = false) String url,
                                         @RequestParam(required = false) String description,
                                         @RequestParam(required = false) boolean featured, RedirectAttributes ra) {
        learningRepo.save(LearningResource.builder().title(title).category(category)
                .contentType(contentType).url(url).description(description).featured(featured).build());
        ra.addFlashAttribute("success", "Learning resource added!");
        return "redirect:/admin/resources";
    }

    @PostMapping("/local-resource/create")
    public String createLocalResource(@RequestParam String name, @RequestParam String type,
                                      @RequestParam(required = false) String description,
                                      @RequestParam(required = false) String location,
                                      @RequestParam(required = false) String contactInfo,
                                      @RequestParam(required = false) String email, RedirectAttributes ra) {
        resourceRepo.save(Resource.builder().name(name).type(type).description(description)
                .location(location).contactInfo(contactInfo).email(email).active(true).build());
        ra.addFlashAttribute("success", "Resource added!");
        return "redirect:/admin/resources";
    }

    @PostMapping("/resource/{id}/delete")
    public String deleteResource(@PathVariable Long id, @RequestParam String resourceType, RedirectAttributes ra) {
        if ("learning".equals(resourceType)) learningRepo.deleteById(id);
        else resourceRepo.deleteById(id);
        ra.addFlashAttribute("success", "Resource deleted!");
        return "redirect:/admin/resources";
    }

    @GetMapping("/legal")
    public String legalRequests(Authentication auth, Model model) {
        model.addAttribute("user", userService.findByEmail(auth.getName()));
        model.addAttribute("requests", legalRepo.findAllByOrderByCreatedAtDesc());
        return "admin/legal";
    }

    @PostMapping("/legal/{id}/update")
    public String updateLegalRequest(@PathVariable Long id, 
                                     @RequestParam String status,
                                     @RequestParam(required = false) String notes,
                                     RedirectAttributes ra) {
        LegalService ls = legalRepo.findById(id).orElseThrow();
        ls.setStatus(LegalService.Status.valueOf(status));
        ls.setNotes(notes);
        legalRepo.save(ls);
        ra.addFlashAttribute("success", "Legal request updated!");
        return "redirect:/admin/legal";
    }
}
