package com.nequi.franchise.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Entity
@Table(name = "franchises")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Franchise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "franchise", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Branch> branches = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        log.debug("Creando nueva franquicia: {}", name);
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        log.debug("Actualizando franquicia: {} (ID: {})", name, id);
        updatedAt = LocalDateTime.now();
    }

    public void addBranch(Branch branch) {
        log.debug("Agregando sucursal: {} a franquicia: {}", branch.getName(), name);
        branches.add(branch);
        branch.setFranchise(this);
    }

    public void removeBranch(Branch branch) {
        log.debug("Removiendo sucursal: {} de franquicia: {}", branch.getName(), name);
        branches.remove(branch);
        branch.setFranchise(null);
    }
}
