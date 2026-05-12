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
import java.util.List;

@Controller
@RequestMapping("/learner")
public class LearnerController {

    @Autowired private UserService userService;
    @Autowired private LearningResourceRepository learningRepo;
    @Autowired private BookmarkRepository bookmarkRepo;
    @Autowired private ForumPostRepository forumPostRepo;
    @Autowired private ForumReplyRepository forumReplyRepo;
    @Autowired private SwotAnalysisRepository swotRepo;
    @Autowired private BusinessModelCanvasRepository bmcRepo;
    @Autowired private StartupCostCalculatorRepository costRepo;

    private User getCurrentUser(Authentication auth) {
        return userService.findByEmail(auth.getName());
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        model.addAttribute("user", user);
        model.addAttribute("featuredResources", learningRepo.findByFeaturedTrue());
        model.addAttribute("bookmarks", bookmarkRepo.findByUser(user));
        model.addAttribute("recentPosts", forumPostRepo.findAllByOrderByCreatedAtDesc());
        model.addAttribute("totalResources", learningRepo.count());
        model.addAttribute("totalBookmarks", bookmarkRepo.findByUser(user).size());
        
        // Progress Calculation
        int toolsCompleted = 0;
        if (swotRepo.findByUser(user).isPresent()) toolsCompleted++;
        if (bmcRepo.findByUser(user).isPresent()) toolsCompleted++;
        if (costRepo.findByUser(user).isPresent()) toolsCompleted++;
        int progress = (int) ((toolsCompleted / 3.0) * 100);
        model.addAttribute("progressPercentage", progress);
        
        return "learner/dashboard";
    }

    @GetMapping("/learning")
    public String learning(Authentication auth, Model model,
                           @RequestParam(required = false) String category,
                           @RequestParam(required = false) String search) {
        User user = getCurrentUser(auth);
        model.addAttribute("user", user);
        List<LearningResource> resources;
        if (search != null && !search.isEmpty()) {
            resources = learningRepo.findByTitleContainingIgnoreCase(search);
        } else if (category != null && !category.isEmpty()) {
            resources = learningRepo.findByCategory(category);
        } else {
            resources = learningRepo.findAll();
        }
        model.addAttribute("resources", resources);
        model.addAttribute("selectedCategory", category);
        return "learner/learning";
    }

    @GetMapping("/bookmarks")
    public String bookmarks(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        model.addAttribute("user", user);
        model.addAttribute("bookmarks", bookmarkRepo.findByUser(user));
        return "learner/bookmarks";
    }

    @PostMapping("/bookmark/add/{resourceId}")
    public String addBookmark(Authentication auth, @PathVariable Long resourceId, RedirectAttributes ra) {
        User user = getCurrentUser(auth);
        LearningResource resource = learningRepo.findById(resourceId).orElseThrow();
        if (!bookmarkRepo.existsByUserAndLearningResource(user, resource)) {
            bookmarkRepo.save(Bookmark.builder().user(user).learningResource(resource).build());
            ra.addFlashAttribute("success", "Bookmarked!");
        }
        return "redirect:/learner/learning";
    }

    @PostMapping("/bookmark/remove/{id}")
    public String removeBookmark(@PathVariable Long id, RedirectAttributes ra) {
        bookmarkRepo.deleteById(id);
        ra.addFlashAttribute("success", "Bookmark removed!");
        return "redirect:/learner/bookmarks";
    }

    @GetMapping("/community")
    public String community(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        model.addAttribute("user", user);
        model.addAttribute("posts", forumPostRepo.findAllByOrderByCreatedAtDesc());
        return "learner/community";
    }

    @PostMapping("/forum/post")
    public String createPost(Authentication auth, @RequestParam String title,
                             @RequestParam String content, @RequestParam(required = false) String category,
                             RedirectAttributes ra) {
        User user = getCurrentUser(auth);
        forumPostRepo.save(ForumPost.builder().user(user).title(title).content(content)
                .category(category != null ? category : "GENERAL").build());
        ra.addFlashAttribute("success", "Post created!");
        return "redirect:/learner/community";
    }

    @PostMapping("/forum/reply/{postId}")
    public String replyPost(Authentication auth, @PathVariable Long postId,
                            @RequestParam String content, RedirectAttributes ra) {
        User user = getCurrentUser(auth);
        ForumPost post = forumPostRepo.findById(postId).orElseThrow();
        forumReplyRepo.save(ForumReply.builder().forumPost(post).user(user).content(content).build());
        ra.addFlashAttribute("success", "Reply posted!");
        return "redirect:/learner/community";
    }

    @GetMapping("/tools")
    public String tools(Authentication auth, Model model) {
        model.addAttribute("user", getCurrentUser(auth));
        return "learner/tools";
    }

    @PostMapping("/upgrade")
    public String upgrade(Authentication auth, RedirectAttributes ra) {
        userService.upgradeToFounder(getCurrentUser(auth).getEmail());
        ra.addFlashAttribute("success", "Upgraded to Founder! Please login again.");
        return "redirect:/auth/logout";
    }

    // ==================== TOOLS ====================
    @GetMapping("/tools/swot")
    public String swotTool(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        SwotAnalysis swot = swotRepo.findByUser(user).orElse(new SwotAnalysis());
        model.addAttribute("user", user);
        model.addAttribute("swot", swot);
        return "learner/swot";
    }

    @PostMapping("/tools/swot/save")
    public String saveSwot(Authentication auth, 
                           @RequestParam String strengths,
                           @RequestParam String weaknesses,
                           @RequestParam String opportunities,
                           @RequestParam String threats,
                           RedirectAttributes ra) {
        if (strengths.isBlank() && weaknesses.isBlank() && opportunities.isBlank() && threats.isBlank()) {
            ra.addFlashAttribute("error", "Please enter some details before saving your SWOT Analysis.");
            return "redirect:/learner/tools/swot";
        }
        User user = getCurrentUser(auth);
        SwotAnalysis swot = swotRepo.findByUser(user).orElse(new SwotAnalysis());
        swot.setUser(user);
        swot.setStrengths(strengths);
        swot.setWeaknesses(weaknesses);
        swot.setOpportunities(opportunities);
        swot.setThreats(threats);
        swotRepo.save(swot);
        ra.addFlashAttribute("success", "SWOT Analysis saved successfully!");
        return "redirect:/learner/tools/swot";
    }

    // ==================== BUSINESS MODEL CANVAS ====================
    @GetMapping("/tools/bmc")
    public String bmcTool(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        BusinessModelCanvas bmc = bmcRepo.findByUser(user).orElse(new BusinessModelCanvas());
        model.addAttribute("user", user);
        model.addAttribute("bmc", bmc);
        return "learner/bmc";
    }

    @PostMapping("/tools/bmc/save")
    public String saveBmc(Authentication auth, @ModelAttribute BusinessModelCanvas bmcForm, RedirectAttributes ra) {
        if (bmcForm.getKeyPartners().isBlank() && bmcForm.getValuePropositions().isBlank() && bmcForm.getCustomerSegments().isBlank()) {
            ra.addFlashAttribute("error", "Please fill in at least the core sections (Value Proposition, Partners, or Segments) before saving.");
            return "redirect:/learner/tools/bmc";
        }
        User user = getCurrentUser(auth);
        BusinessModelCanvas bmc = bmcRepo.findByUser(user).orElse(new BusinessModelCanvas());
        bmc.setUser(user);
        bmc.setKeyPartners(bmcForm.getKeyPartners());
        bmc.setKeyActivities(bmcForm.getKeyActivities());
        bmc.setKeyResources(bmcForm.getKeyResources());
        bmc.setValuePropositions(bmcForm.getValuePropositions());
        bmc.setCustomerRelationships(bmcForm.getCustomerRelationships());
        bmc.setChannels(bmcForm.getChannels());
        bmc.setCustomerSegments(bmcForm.getCustomerSegments());
        bmc.setCostStructure(bmcForm.getCostStructure());
        bmc.setRevenueStreams(bmcForm.getRevenueStreams());
        bmcRepo.save(bmc);
        ra.addFlashAttribute("success", "Business Model Canvas saved!");
        return "redirect:/learner/tools/bmc";
    }

    // ==================== COST CALCULATOR ====================
    @GetMapping("/tools/costs")
    public String costsTool(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        StartupCostCalculator costs = costRepo.findByUser(user).orElse(new StartupCostCalculator());
        model.addAttribute("user", user);
        model.addAttribute("costs", costs);
        return "learner/costs";
    }

    @PostMapping("/tools/costs/save")
    public String saveCosts(Authentication auth, @ModelAttribute StartupCostCalculator costForm, RedirectAttributes ra) {
        if (costForm.getRegistrationLegal() == 0 && costForm.getMonthlySalaries() == 0) {
            ra.addFlashAttribute("error", "Please enter some cost estimates before saving.");
            return "redirect:/learner/tools/costs";
        }
        User user = getCurrentUser(auth);
        StartupCostCalculator costs = costRepo.findByUser(user).orElse(new StartupCostCalculator());
        costs.setUser(user);
        costs.setRegistrationLegal(costForm.getRegistrationLegal());
        costs.setBrandingMarketing(costForm.getBrandingMarketing());
        costs.setEquipmentSoftware(costForm.getEquipmentSoftware());
        costs.setOfficeSetup(costForm.getOfficeSetup());
        costs.setMonthlyRent(costForm.getMonthlyRent());
        costs.setMonthlySalaries(costForm.getMonthlySalaries());
        costs.setMonthlyMarketing(costForm.getMonthlyMarketing());
        costs.setMonthlyMisc(costForm.getMonthlyMisc());
        costRepo.save(costs);
        ra.addFlashAttribute("success", "Startup costs calculated and saved!");
        return "redirect:/learner/tools/costs";
    }
}
