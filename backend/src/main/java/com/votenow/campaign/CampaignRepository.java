package com.votenow.campaign;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CampaignRepository extends JpaRepository<Campaign, UUID> {

    List<Campaign> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);

    Optional<Campaign> findByIdAndOrganizationId(UUID id, UUID organizationId);

    Optional<Campaign> findByOrganizationIdAndSlug(UUID organizationId, String slug);

    boolean existsByOrganizationIdAndSlug(UUID organizationId, String slug);

    boolean existsByOrganizationIdAndSlugAndIdNot(UUID organizationId, String slug, UUID id);

    List<Campaign> findByStatusNotOrderByCreatedAtDesc(CampaignStatus status);

    List<Campaign> findAllByOrderByCreatedAtDesc();
}
