package com.nequi.franchise.repository;

import com.nequi.franchise.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    List<Product> findByBranchId(Long branchId);
    
    Optional<Product> findByNameAndBranchId(String name, Long branchId);
    
    boolean existsByNameAndBranchId(String name, Long branchId);
    
    @Query(value = "SELECT p.* FROM products p " +
            "INNER JOIN branches b ON p.branch_id = b.id " +
            "INNER JOIN franchises f ON b.franchise_id = f.id " +
            "WHERE f.id = :franchiseId " +
            "AND p.stock = (SELECT MAX(p2.stock) FROM products p2 " +
            "               INNER JOIN branches b2 ON p2.branch_id = b2.id " +
            "               WHERE b2.id = b.id)", nativeQuery = true)
    List<Product> findProductWithMaxStockByBranchForFranchise(@Param("franchiseId") Long franchiseId);
}
