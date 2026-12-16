package com.votenow.campaign;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;

@Component
public class CampaignStatusResolver {

    private final Clock clock;

    public CampaignStatusResolver(Clock clock) {
        this.clock = clock;
    }

    public CampaignStatus resolveEffectiveStatus(Campaign campaign) {
        return resolveEffectiveStatus(campaign.getStatus(), campaign.getStartAt(), campaign.getEndAt(), clock.instant());
    }

    public CampaignStatus resolveEffectiveStatus(CampaignStatus storedStatus, Instant startAt, Instant endAt, Instant nowUtc) {
        if (storedStatus == CampaignStatus.DRAFT || storedStatus == CampaignStatus.ENDED || storedStatus == CampaignStatus.ARCHIVED) {
            return storedStatus;
        }
        if (!nowUtc.isBefore(endAt)) {
            return CampaignStatus.ENDED;
        }
        if (storedStatus == CampaignStatus.SCHEDULED && !nowUtc.isBefore(startAt)) {
            return CampaignStatus.ACTIVE;
        }
        return storedStatus;
    }

    public Instant nowUtc() {
        return clock.instant();
    }
}
