package com.votenow.organization;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface OrganizationRepository extends JpaRepository<Organization, UUID> {

    List<Organization> findAllByCreatedByAndNameIgnoreCase(UUID createdBy, String name);

    @Query("""
            SELECT o FROM Organization o
            WHERE (:q IS NULL OR LOWER(o.name) LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY o.createdAt DESC
            """)
    Page<Organization> searchOrganizations(@Param("q") String q, Pageable pageable);
}
