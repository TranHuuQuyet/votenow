package com.votenow.campaign;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EntryRepository extends JpaRepository<Entry, UUID> {

    List<Entry> findByCampaignIdOrderByCreatedAtDesc(UUID campaignId);

    List<Entry> findByCampaignIdAndStatusOrderByTitleAscIdAsc(UUID campaignId, EntryStatus status);

    Optional<Entry> findByIdAndCampaignId(UUID id, UUID campaignId);

    Optional<Entry> findByCampaignIdAndSlug(UUID campaignId, String slug);

    boolean existsByCampaignIdAndSlug(UUID campaignId, String slug);

    boolean existsByCampaignIdAndSlugAndIdNot(UUID campaignId, String slug, UUID id);

    boolean existsByCategoryId(UUID categoryId);

    long countByCampaignId(UUID campaignId);

    long countByCampaignIdAndStatus(UUID campaignId, EntryStatus status);
}
