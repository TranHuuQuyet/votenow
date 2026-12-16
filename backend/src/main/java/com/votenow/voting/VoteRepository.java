package com.votenow.voting;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface VoteRepository extends JpaRepository<Vote, UUID> {

    boolean existsByUserIdAndEntryId(UUID userId, UUID entryId);

    boolean existsByEntryId(UUID entryId);

    @Query("""
            SELECT v.entryId, COUNT(v.id)
            FROM Vote v
            JOIN com.votenow.campaign.Entry e ON e.id = v.entryId
            WHERE e.campaignId = :campaignId
            GROUP BY v.entryId
            """)
    List<Object[]> countVotesByEntryForCampaign(@Param("campaignId") UUID campaignId);

    @Query("""
            SELECT COUNT(v.id)
            FROM Vote v
            JOIN com.votenow.campaign.Entry e ON e.id = v.entryId
            WHERE e.campaignId = :campaignId
            """)
    long countTotalVotesForCampaign(@Param("campaignId") UUID campaignId);

    @Query("""
            SELECT COUNT(DISTINCT v.userId)
            FROM Vote v
            JOIN com.votenow.campaign.Entry e ON e.id = v.entryId
            WHERE e.campaignId = :campaignId
            """)
    long countUniqueVotersForCampaign(@Param("campaignId") UUID campaignId);

    @Query("""
            SELECT COUNT(v.id)
            FROM Vote v
            JOIN com.votenow.campaign.Entry e ON e.id = v.entryId
            JOIN com.votenow.campaign.Campaign c ON c.id = e.campaignId
            WHERE c.organizationId = :orgId
            """)
    long countTotalVotesForOrganization(@Param("orgId") UUID orgId);

    @Query("""
            SELECT v, e.campaignId
            FROM Vote v
            JOIN com.votenow.campaign.Entry e ON e.id = v.entryId
            WHERE v.userId = :userId
              AND (:campaignId IS NULL OR e.campaignId = :campaignId)
            ORDER BY v.createdAt DESC
            """)
    List<Object[]> findUserVotesWithCampaign(@Param("userId") UUID userId, @Param("campaignId") UUID campaignId);

    @Query("""
            SELECT v.entryId
            FROM Vote v
            JOIN com.votenow.campaign.Entry e ON e.id = v.entryId
            WHERE v.userId = :userId AND e.campaignId = :campaignId
            """)
    List<UUID> findVotedEntryIdsByUserAndCampaign(@Param("userId") UUID userId, @Param("campaignId") UUID campaignId);
}
