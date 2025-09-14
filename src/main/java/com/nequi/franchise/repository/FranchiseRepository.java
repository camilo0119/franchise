package com.nequi.franchise.repository;

import com.nequi.franchise.model.Franchise;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FranchiseRepository extends JpaRepository<Franchise, Long> {
    
    Optional<Franchise> findByNameIgnoreCase(String name);
    
    boolean existsByNameIgnoreCase(String name);
    
    @EntityGraph(attributePaths = {"branches"})
    @Query("SELECT f FROM Franchise f")
    List<Franchise> findAllWithBranches();
    
    @EntityGraph(attributePaths = {"branches"})
    @Query("SELECT f FROM Franchise f WHERE f.id = :id")
    Optional<Franchise> findByIdWithBranches(@Param("id") Long id);
}
