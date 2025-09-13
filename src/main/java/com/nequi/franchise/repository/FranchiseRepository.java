package com.nequi.franchise.repository;

import com.nequi.franchise.model.Franchise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FranchiseRepository extends JpaRepository<Franchise, Long> {
    
    Optional<Franchise> findByNameIgnoreCase(String name);
    
    boolean existsByNameIgnoreCase(String name);
}
