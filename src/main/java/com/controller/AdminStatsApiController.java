package com.controller;

import com.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/stats")
public class AdminStatsApiController {

    @Autowired private UserRepository userRepository;
    @Autowired private StartupProfileRepository startupRepository;
    @Autowired private VendorProfileRepository vendorRepository;
    @Autowired private ClientOrderRepository orderRepository;

    @GetMapping("/growth")
    public Map<String, Object> getGrowthStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // Mock data for Chart.js
        stats.put("labels", new String[]{"Jan", "Feb", "Mar", "Apr", "May", "Jun"});
        stats.put("revenue", new int[]{12000, 19000, 15000, 25000, 32000, 45000});
        stats.put("users", new int[]{50, 80, 120, 200, 310, 450});
        
        return stats;
    }
}
