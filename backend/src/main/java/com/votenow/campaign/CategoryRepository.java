package com.votenow.campaign;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

    List<Category> findByCampaignIdOrderByDisplayOrderAscNameAsc(UUID campaignId);

    Optional<Category> findByIdAndCampaignId(UUID id, UUID campaignId);

    Optional<Category> findByCampaignIdAndNormalizedName(UUID campaignId, String normalizedName);

    boolean existsByCampaignIdAndNormalizedName(UUID campaignId, String normalizedName);

    boolean existsByCampaignIdAndNormalizedNameAndIdNot(UUID campaignId, String normalizedName, UUID id);
}
