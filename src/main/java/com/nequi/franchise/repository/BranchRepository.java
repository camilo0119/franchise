package com.nequi.franchise.repository;

import com.nequi.franchise.model.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BranchRepository extends JpaRepository<Branch, Long> {
    
    List<Branch> findByFranchiseId(Long franchiseId);
    
    Optional<Branch> findByNameAndFranchiseId(String name, Long franchiseId);
    
    boolean existsByNameAndFranchiseId(String name, Long franchiseId);
}
