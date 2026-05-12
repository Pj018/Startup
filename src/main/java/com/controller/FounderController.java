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
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/founder")
public class FounderController {

    @Autowired private UserService userService;
    @Autowired private RoadmapService roadmapService;
    @Autowired private StartupProfileRepository profileRepo;
    @Autowired private RoadmapRepository roadmapRepo;
    @Autowired private RoadmapStepRepository stepRepo;
    @Autowired private LegalServiceRepository legalRepo;
    @Autowired private InvoiceRepository invoiceRepo;
    @Autowired private ExpenseRepository expenseRepo;
    @Autowired private MilestoneRepository milestoneRepo;
    @Autowired private ResourceRepository resourceRepo;
    @Autowired private ForumPostRepository forumPostRepo;
    @Autowired private ForumReplyRepository forumReplyRepo;
    @Autowired private VendorProfileRepository vendorProfileRepo;
    @Autowired private ServiceListingRepository serviceListingRepo;
    @Autowired private ClientOrderRepository orderRepo;
    @Autowired private ReviewRepository reviewRepo;
    @Autowired private SupportTicketRepository ticketRepo;
    @Autowired private PaymentService paymentService;

    private User getCurrentUser(Authentication auth) {
        return userService.findByEmail(auth.getName());
    }

    // ==================== DASHBOARD ====================
    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        StartupProfile profile = profileRepo.findByUser(user).orElse(null);

        model.addAttribute("user", user);
        model.addAttribute("profile", profile);

        if (profile != null) {
            List<Roadmap> roadmaps = roadmapService.findByProfile(profile);
            List<Milestone> milestones = milestoneRepo.findByStartupProfile(profile);
            long completedMilestones = milestoneRepo.countByStartupProfileAndStatus(profile, Milestone.Status.COMPLETED);

            model.addAttribute("roadmaps", roadmaps);
            model.addAttribute("milestones", milestones);
            model.addAttribute("completedMilestones", completedMilestones);
            model.addAttribute("totalMilestones", milestones.size());
        }

        List<Invoice> invoices = invoiceRepo.findByUser(user);
        List<Expense> expenses = expenseRepo.findByUser(user);
        BigDecimal totalRevenue = invoiceRepo.getTotalPaidByUser(user);
        BigDecimal totalExpenses = expenseRepo.getTotalExpensesByUser(user);
        List<LegalService> legalServices = legalRepo.findByUser(user);

        model.addAttribute("invoices", invoices);
        model.addAttribute("expenses", expenses);
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("totalExpenses", totalExpenses);
        model.addAttribute("legalServices", legalServices);

        return "founder/dashboard";
    }

    // ==================== PROFILE ====================
    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        StartupProfile profile = profileRepo.findByUser(user).orElse(new StartupProfile());
        model.addAttribute("user", user);
        model.addAttribute("profile", profile);
        return "founder/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(Authentication auth,
                                @RequestParam String startupName,
                                @RequestParam String industry,
                                @RequestParam String stage,
                                @RequestParam(required = false) String description,
                                @RequestParam(required = false) String website,
                                @RequestParam(required = false) String location,
                                @RequestParam(required = false) String teamSize,
                                @RequestParam(required = false) String fundingStatus,
                                RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(auth);
        StartupProfile profile = profileRepo.findByUser(user).orElse(new StartupProfile());
        profile.setUser(user);
        profile.setStartupName(startupName);
        profile.setIndustry(industry);
        profile.setStage(stage);
        profile.setDescription(description);
        profile.setWebsite(website);
        profile.setLocation(location);
        profile.setTeamSize(teamSize);
        profile.setFundingStatus(fundingStatus);
        profileRepo.save(profile);
        redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
        return "redirect:/founder/profile";
    }

    // ==================== ROADMAP ====================
    @GetMapping("/roadmap")
    public String roadmap(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        StartupProfile profile = profileRepo.findByUser(user).orElse(null);
        if (profile != null) {
            List<Roadmap> roadmaps = roadmapService.findByProfile(profile);
            model.addAttribute("roadmaps", roadmaps);
        }
        model.addAttribute("user", user);
        model.addAttribute("profile", profile);
        return "founder/roadmap";
    }

    @PostMapping("/roadmap/generate")
    public String generateRoadmap(Authentication auth, RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(auth);
        StartupProfile profile = profileRepo.findByUser(user).orElse(null);
        if (profile != null) {
            roadmapService.generateRoadmap(profile);
            redirectAttributes.addFlashAttribute("success", "Roadmap generated successfully!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Please complete your startup profile first.");
        }
        return "redirect:/founder/roadmap";
    }

    @PostMapping("/roadmap/step/{stepId}/update")
    public String updateStep(@PathVariable Long stepId,
                             @RequestParam String status,
                             RedirectAttributes redirectAttributes) {
        roadmapService.updateStepStatus(stepId, RoadmapStep.Status.valueOf(status));
        redirectAttributes.addFlashAttribute("success", "Step updated!");
        return "redirect:/founder/roadmap";
    }

    // ==================== LEGAL SERVICES ====================
    @GetMapping("/legal")
    public String legal(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        model.addAttribute("user", user);
        model.addAttribute("legalServices", legalRepo.findByUser(user));
        return "founder/legal";
    }

    @PostMapping("/legal/request")
    public String requestLegal(Authentication auth,
                               @RequestParam String serviceType,
                               @RequestParam(required = false) String description,
                               RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(auth);
        LegalService legal = LegalService.builder()
                .user(user)
                .serviceType(serviceType)
                .description(description)
                .build();
        legalRepo.save(legal);
        redirectAttributes.addFlashAttribute("success", "Legal service request submitted!");
        return "redirect:/founder/legal";
    }

    // ==================== BILLING & FINANCE ====================
    @GetMapping("/billing")
    public String billing(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        model.addAttribute("user", user);
        model.addAttribute("invoices", invoiceRepo.findByUser(user));
        model.addAttribute("expenses", expenseRepo.findByUser(user));
        model.addAttribute("totalRevenue", invoiceRepo.getTotalPaidByUser(user));
        model.addAttribute("totalExpenses", expenseRepo.getTotalExpensesByUser(user));
        model.addAttribute("unpaidAmount", invoiceRepo.getTotalUnpaidByUser(user));
        return "founder/billing";
    }

    @PostMapping("/invoice/create")
    public String createInvoice(Authentication auth,
                                @RequestParam String invoiceNumber,
                                @RequestParam String clientName,
                                @RequestParam(required = false) String clientEmail,
                                @RequestParam BigDecimal amount,
                                @RequestParam(required = false) BigDecimal taxAmount,
                                @RequestParam(required = false) String items,
                                @RequestParam(required = false) String dueDate,
                                RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(auth);
        if (taxAmount == null) taxAmount = BigDecimal.ZERO;
        Invoice invoice = Invoice.builder()
                .user(user)
                .invoiceNumber(invoiceNumber)
                .clientName(clientName)
                .clientEmail(clientEmail)
                .amount(amount)
                .taxAmount(taxAmount)
                .totalAmount(amount.add(taxAmount))
                .items(items)
                .dueDate(dueDate != null && !dueDate.isEmpty() ? LocalDate.parse(dueDate) : null)
                .build();
        invoiceRepo.save(invoice);
        redirectAttributes.addFlashAttribute("success", "Invoice created successfully!");
        return "redirect:/founder/billing";
    }

    @PostMapping("/invoice/{id}/status")
    public String updateInvoiceStatus(@PathVariable Long id,
                                      @RequestParam String status,
                                      RedirectAttributes redirectAttributes) {
        Invoice invoice = invoiceRepo.findById(id).orElseThrow();
        invoice.setStatus(Invoice.Status.valueOf(status));
        if (status.equals("PAID")) {
            invoice.setPaidDate(LocalDate.now());
        }
        invoiceRepo.save(invoice);
        redirectAttributes.addFlashAttribute("success", "Invoice status updated!");
        return "redirect:/founder/billing";
    }

    @PostMapping("/expense/create")
    public String createExpense(Authentication auth,
                                @RequestParam String category,
                                @RequestParam BigDecimal amount,
                                @RequestParam(required = false) String description,
                                @RequestParam String expenseDate,
                                RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(auth);
        Expense expense = Expense.builder()
                .user(user)
                .category(category)
                .amount(amount)
                .description(description)
                .expenseDate(LocalDate.parse(expenseDate))
                .build();
        expenseRepo.save(expense);
        redirectAttributes.addFlashAttribute("success", "Expense recorded successfully!");
        return "redirect:/founder/billing";
    }

    // ==================== MILESTONES ====================
    @GetMapping("/milestones")
    public String milestones(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        StartupProfile profile = profileRepo.findByUser(user).orElse(null);
        if (profile != null) {
            model.addAttribute("milestones", milestoneRepo.findByStartupProfile(profile));
        }
        model.addAttribute("user", user);
        model.addAttribute("profile", profile);
        return "founder/milestones";
    }

    @PostMapping("/milestone/create")
    public String createMilestone(Authentication auth,
                                  @RequestParam String title,
                                  @RequestParam(required = false) String description,
                                  @RequestParam(required = false) String category,
                                  @RequestParam(required = false) String targetDate,
                                  RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(auth);
        StartupProfile profile = profileRepo.findByUser(user).orElse(null);
        if (profile == null) {
            redirectAttributes.addFlashAttribute("error", "Please complete your profile first.");
            return "redirect:/founder/milestones";
        }
        Milestone milestone = Milestone.builder()
                .startupProfile(profile)
                .title(title)
                .description(description)
                .category(category)
                .targetDate(targetDate != null && !targetDate.isEmpty() ? LocalDate.parse(targetDate) : null)
                .build();
        milestoneRepo.save(milestone);
        redirectAttributes.addFlashAttribute("success", "Milestone created!");
        return "redirect:/founder/milestones";
    }

    @PostMapping("/milestone/{id}/update")
    public String updateMilestone(@PathVariable Long id,
                                  @RequestParam int progress,
                                  @RequestParam String status,
                                  RedirectAttributes redirectAttributes) {
        Milestone m = milestoneRepo.findById(id).orElseThrow();
        m.setProgress(progress);
        m.setStatus(Milestone.Status.valueOf(status));
        if (status.equals("COMPLETED")) {
            m.setCompletedDate(LocalDate.now());
            m.setProgress(100);
        }
        milestoneRepo.save(m);
        redirectAttributes.addFlashAttribute("success", "Milestone updated!");
        return "redirect:/founder/milestones";
    }

    // ==================== RESOURCES ====================
    @GetMapping("/resources")
    public String resources(Authentication auth, Model model,
                            @RequestParam(required = false) String type) {
        User user = getCurrentUser(auth);
        model.addAttribute("user", user);
        if (type != null && !type.isEmpty()) {
            model.addAttribute("resources", resourceRepo.findByTypeAndActiveTrue(type));
        } else {
            model.addAttribute("resources", resourceRepo.findByActiveTrue());
        }
        model.addAttribute("selectedType", type);
        return "founder/resources";
    }

    // ==================== NETWORKING ====================
    @GetMapping("/network")
    public String network(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        model.addAttribute("user", user);
        model.addAttribute("founders", userService.findByRole(User.Role.FOUNDER));
        model.addAttribute("posts", forumPostRepo.findAllByOrderByCreatedAtDesc());
        return "founder/network";
    }

    @PostMapping("/forum/post")
    public String createPost(Authentication auth,
                             @RequestParam String title,
                             @RequestParam String content,
                             @RequestParam(required = false) String category,
                             RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(auth);
        ForumPost post = ForumPost.builder()
                .user(user)
                .title(title)
                .content(content)
                .category(category != null ? category : "GENERAL")
                .build();
        forumPostRepo.save(post);
        redirectAttributes.addFlashAttribute("success", "Post created!");
        return "redirect:/founder/network";
    }

    @PostMapping("/forum/reply/{postId}")
    public String replyPost(Authentication auth,
                            @PathVariable Long postId,
                            @RequestParam String content,
                            RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(auth);
        ForumPost post = forumPostRepo.findById(postId).orElseThrow();
        ForumReply reply = ForumReply.builder()
                .forumPost(post)
                .user(user)
                .content(content)
                .build();
        forumReplyRepo.save(reply);
        redirectAttributes.addFlashAttribute("success", "Reply posted!");
        return "redirect:/founder/network";
    }

    // ==================== HIRE EXPERTS ====================
    @GetMapping("/experts")
    public String experts(Authentication auth, Model model,
                          @RequestParam(required = false) String category) {
        User user = getCurrentUser(auth);
        model.addAttribute("user", user);
        List<VendorProfile> vendors;
        if (category != null && !category.isEmpty()) {
            vendors = vendorProfileRepo.findByVerificationStatusAndServiceCategory(
                    VendorProfile.VerificationStatus.VERIFIED, category);
        } else {
            vendors = vendorProfileRepo.findByVerificationStatus(VendorProfile.VerificationStatus.VERIFIED);
        }
        model.addAttribute("vendors", vendors);
        model.addAttribute("selectedCategory", category);

        // Fetch active service IDs for this founder
        Set<Long> activeServiceIds = orderRepo.findByFounder(user).stream()
                .filter(o -> o.getStatus() != ClientOrder.Status.COMPLETED && o.getStatus() != ClientOrder.Status.CANCELLED)
                .map(o -> o.getServiceListing().getId())
                .collect(Collectors.toSet());
        model.addAttribute("activeServiceIds", activeServiceIds);

        return "founder/experts";
    }

    @PostMapping("/order/create")
    public String createOrder(Authentication auth,
                              @RequestParam Long serviceListingId,
                              @RequestParam(required = false) String requirements,
                              RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(auth);
        ServiceListing listing = serviceListingRepo.findById(serviceListingId).orElseThrow();
        ClientOrder order = ClientOrder.builder()
                .serviceListing(listing)
                .founder(user)
                .vendor(listing.getVendorProfile().getUser())
                .requirements(requirements)
                .build();
        orderRepo.save(order);
        redirectAttributes.addFlashAttribute("success", "Order placed successfully!");
        return "redirect:/founder/orders"; // Changed redirect to the new orders page
    }

    @GetMapping("/orders")
    public String orders(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        model.addAttribute("user", user);
        model.addAttribute("orders", orderRepo.findByFounder(user));
        
        // Fetch IDs of orders this founder has already reviewed
        Set<Long> reviewedOrderIds = reviewRepo.getReviewedOrderIdsByFounder(user);
        model.addAttribute("reviewedOrderIds", reviewedOrderIds);
        
        return "founder/orders";
    }

    @PostMapping("/review/submit")
    public String submitReview(Authentication auth,
                               @RequestParam Long vendorProfileId,
                               @RequestParam Long orderId,
                               @RequestParam int rating,
                               @RequestParam String comment,
                               RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(auth);
        VendorProfile profile = vendorProfileRepo.findById(vendorProfileId).orElseThrow();
        ClientOrder order = orderRepo.findById(orderId).orElseThrow();
        
        Review review = Review.builder()
                .vendorProfile(profile)
                .reviewer(user)
                .clientOrder(order)
                .rating(rating)
                .comment(comment)
                .build();
        reviewRepo.save(review);
        
        // Update vendor's average rating
        Double avg = reviewRepo.getAverageRatingByVendor(profile);
        profile.setAverageRating(avg != null ? avg : 0.0);
        profile.setTotalReviews(reviewRepo.findByVendorProfile(profile).size());
        vendorProfileRepo.save(profile);
        
        redirectAttributes.addFlashAttribute("success", "Thank you for your feedback!");
        return "redirect:/founder/orders";
    }

    @PostMapping("/order/{id}/pay/initiate")
    @ResponseBody
    public Map<String, Object> initiatePayment(@PathVariable Long id) {
        try {
            ClientOrder order = orderRepo.findById(id).orElseThrow();
            return paymentService.createOrder(order);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return error;
        }
    }

    @PostMapping("/order/pay/success")
    public String paymentSuccess(@RequestParam String razorpay_payment_id,
                                 @RequestParam String razorpay_order_id,
                                 @RequestParam String razorpay_signature,
                                 @RequestParam Long localOrderId,
                                 RedirectAttributes redirectAttributes) {
        
        if (paymentService.verifySignature(razorpay_payment_id, razorpay_order_id, razorpay_signature)) {
            return payOrder(localOrderId, redirectAttributes); // Re-use existing logic
        } else {
            redirectAttributes.addFlashAttribute("error", "Payment verification failed!");
            return "redirect:/founder/orders";
        }
    }

    @PostMapping("/order/{id}/pay")
    public String payOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        ClientOrder order = orderRepo.findById(id).orElseThrow();
        order.setStatus(ClientOrder.Status.PAID);
        orderRepo.save(order);

        // Automatically record this as an expense
        Expense expense = Expense.builder()
                .user(order.getFounder())
                .category("SOFTWARE/SERVICE")
                .amount(order.getServiceListing().getPrice())
                .description("Payment for service: " + order.getServiceListing().getTitle())
                .expenseDate(LocalDate.now())
                .build();
        expenseRepo.save(expense);

        // Create an official Invoice record
        Invoice invoice = Invoice.builder()
                .user(order.getFounder())
                .invoiceNumber("INV-" + System.currentTimeMillis())
                .clientName(order.getFounder().getFullName())
                .clientEmail(order.getFounder().getEmail())
                .amount(order.getServiceListing().getPrice())
                .items(order.getServiceListing().getTitle())
                .status(Invoice.Status.PAID)
                .paidDate(LocalDate.now())
                .build();
        invoiceRepo.save(invoice);

        redirectAttributes.addFlashAttribute("success", "Payment successful! Invoice generated.");
        return "redirect:/founder/orders";
    }

    @GetMapping("/order/{id}/invoice")
    public String viewInvoice(@PathVariable Long id, Model model) {
        ClientOrder order = orderRepo.findById(id).orElseThrow();
        model.addAttribute("order", order);
        model.addAttribute("today", LocalDate.now());
        return "founder/invoice_template";
    }
}
