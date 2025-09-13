package com.lumen.backend.controller;

import com.lumen.backend.model.Plan;
import com.lumen.backend.repository.PlanRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/plans")
@CrossOrigin(origins = "*")
public class PlanController {
    
    @Autowired
    private PlanRepository planRepository;
    
    // Public endpoints - Get all plans
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllPlans() {
        try {
            List<Plan> plans = planRepository.findAll();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Plans retrieved successfully");
            response.put("data", plans);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error retrieving plans: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    // Public endpoint - Get plan by ID
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getPlanById(@PathVariable Long id) {
        try {
            Optional<Plan> plan = planRepository.findById(id);
            Map<String, Object> response = new HashMap<>();
            
            if (plan.isPresent()) {
                response.put("success", true);
                response.put("message", "Plan retrieved successfully");
                response.put("data", plan.get());
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Plan not found with ID: " + id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error retrieving plan: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    // Public endpoint - Get plans by duration
    @GetMapping("/duration/{duration}")
    public ResponseEntity<Map<String, Object>> getPlansByDuration(@PathVariable Plan.Duration duration) {
        try {
            List<Plan> plans = planRepository.findByDuration(duration);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Plans retrieved successfully");
            response.put("data", plans);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error retrieving plans: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    // Public endpoint - Get plans by price range
    @GetMapping("/price-range")
    public ResponseEntity<Map<String, Object>> getPlansByPriceRange(
            @RequestParam(required = false, defaultValue = "0") BigDecimal minPrice,
            @RequestParam(required = false, defaultValue = "9999") BigDecimal maxPrice) {
        try {
            List<Plan> plans = planRepository.findByPriceBetween(minPrice, maxPrice);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Plans retrieved successfully");
            response.put("data", plans);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error retrieving plans: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    // Public endpoint - Search plans by name
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchPlans(@RequestParam String name) {
        try {
            List<Plan> plans = planRepository.findByNameContainingIgnoreCase(name);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Plans retrieved successfully");
            response.put("data", plans);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error retrieving plans: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    // Admin only endpoints
    @PostMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> createPlan(@Valid @RequestBody Plan plan) {
        try {
            // Check if plan name already exists
            if (planRepository.existsByNameIgnoreCase(plan.getName())) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Plan with name '" + plan.getName() + "' already exists");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            }
            
            Plan savedPlan = planRepository.save(plan);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Plan created successfully");
            response.put("data", savedPlan);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error creating plan: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    @PutMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updatePlan(@PathVariable Long id, @Valid @RequestBody Plan planDetails) {
        try {
            Optional<Plan> existingPlanOpt = planRepository.findById(id);
            
            if (!existingPlanOpt.isPresent()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Plan not found with ID: " + id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            Plan existingPlan = existingPlanOpt.get();
            
            // Check if new name conflicts with existing plans (excluding current plan)
            if (!existingPlan.getName().equalsIgnoreCase(planDetails.getName()) &&
                planRepository.existsByNameIgnoreCase(planDetails.getName())) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Plan with name '" + planDetails.getName() + "' already exists");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            }
            
            existingPlan.setName(planDetails.getName());
            existingPlan.setQuota(planDetails.getQuota());
            existingPlan.setPrice(planDetails.getPrice());
            existingPlan.setDuration(planDetails.getDuration());
            existingPlan.setFeatures(planDetails.getFeatures());
            
            Plan updatedPlan = planRepository.save(existingPlan);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Plan updated successfully");
            response.put("data", updatedPlan);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error updating plan: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> deletePlan(@PathVariable Long id) {
        try {
            Optional<Plan> planOpt = planRepository.findById(id);
            
            if (!planOpt.isPresent()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Plan not found with ID: " + id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            planRepository.deleteById(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Plan deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error deleting plan: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    @GetMapping("/admin/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getPlanStats() {
        try {
            long totalPlans = planRepository.count();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalPlans", totalPlans);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Plan statistics retrieved successfully");
            response.put("data", stats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error retrieving plan statistics: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    @GetMapping("/admin/popular")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getMostPopularPlans() {
        try {
            List<Plan> plans = planRepository.findMostPopularPlans();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Popular plans retrieved successfully");
            response.put("data", plans);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error retrieving popular plans: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
