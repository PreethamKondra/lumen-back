package com.lumen.backend.repository;

import com.lumen.backend.model.Plan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlanRepository extends JpaRepository<Plan, Long> {
    
    // Find plans by duration
    List<Plan> findByDuration(Plan.Duration duration);
    
    // Find plans by price range
    List<Plan> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    // Find plan by name (case insensitive)
    Optional<Plan> findByNameIgnoreCase(String name);
    
    // Check if plan name exists (for validation)
    boolean existsByNameIgnoreCase(String name);
    
    // Find plans with price less than specified amount
    List<Plan> findByPriceLessThan(BigDecimal price);
    
    // Find plans with price greater than specified amount
    List<Plan> findByPriceGreaterThan(BigDecimal price);
    
    // Find plans by partial name match
    List<Plan> findByNameContainingIgnoreCase(String name);
    
    // Custom query to find most subscribed plans
    @Query(value = "SELECT p.* FROM plans p " +
                   "LEFT JOIN subscriptions s ON p.plan_id = s.plan_id " +
                   "GROUP BY p.plan_id " +
                   "ORDER BY COUNT(s.sub_id) DESC", nativeQuery = true)
    List<Plan> findMostPopularPlans();
}
