package com.votenow.seed;

import com.votenow.auth.PlatformRole;
import com.votenow.auth.User;
import com.votenow.auth.UserRepository;
import com.votenow.auth.UserStatus;
import com.votenow.campaign.Campaign;
import com.votenow.campaign.CampaignRepository;
import com.votenow.campaign.CampaignStatus;
import com.votenow.campaign.Category;
import com.votenow.campaign.CategoryRepository;
import com.votenow.campaign.Entry;
import com.votenow.campaign.EntryRepository;
import com.votenow.campaign.EntryStatus;
import com.votenow.campaign.ResultVisibility;
import com.votenow.config.AppProperties;
import com.votenow.organization.OrgRole;
import com.votenow.organization.Organization;
import com.votenow.organization.OrganizationMember;
import com.votenow.organization.OrganizationMemberRepository;
import com.votenow.organization.OrganizationRepository;
import com.votenow.voting.Vote;
import com.votenow.voting.VoteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Component
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private static final String ORG_NAME = "CT Tech Club";
    private static final String ACTIVE_CAMPAIGN_SLUG = "ct-innovation-awards-2026";
    private static final String DRAFT_CAMPAIGN_SLUG = "spring-hackathon-draft";
    private static final String WEB_AI = "Web & AI";
    private static final String MOBILE_IOT = "Mobile & IoT";
    private static final String ASSISTANT_SLUG = "smart-campus-assistant";
    private static final String ROUTE_SLUG = "green-route-planner";
    private static final String STUDY_SLUG = "study-buddy-ai";
    private static final String NOTES_SLUG = "quantum-notes-draft";
    private static final String KICKOFF_SLUG = "hackathon-kickoff-submission";

    private record DemoOrganization(Organization org, Campaign active, Campaign draft) {}

    private final AppProperties properties;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository memberRepository;
    private final CampaignRepository campaignRepository;
    private final CategoryRepository categoryRepository;
    private final EntryRepository entryRepository;
    private final VoteRepository voteRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public DemoDataSeeder(
            AppProperties properties,
            UserRepository userRepository,
            OrganizationRepository organizationRepository,
            OrganizationMemberRepository memberRepository,
            CampaignRepository campaignRepository,
            CategoryRepository categoryRepository,
            EntryRepository entryRepository,
            VoteRepository voteRepository,
            PasswordEncoder passwordEncoder,
            Clock clock
    ) {
        this.properties = properties;
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.memberRepository = memberRepository;
        this.campaignRepository = campaignRepository;
        this.categoryRepository = categoryRepository;
        this.entryRepository = entryRepository;
        this.voteRepository = voteRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!properties.getSeed().isEnabled()) {
            return;
        }
        Instant now = clock.instant();

        ensureUser("admin@votenow.local", "Platform Admin", "Admin@123456", PlatformRole.ADMIN, now);
        User owner = ensureUser("owner@votenow.local", "Club Owner", "Owner@123456", PlatformRole.USER, now);
        User organizer = ensureUser("organizer@votenow.local", "Event Organizer", "Organizer@123456", PlatformRole.USER, now);
        ensureUser("voter@votenow.local", "Demo Voter", "Voter@123456", PlatformRole.USER, now);

        Optional<DemoOrganization> target = resolveDemoOrganization(owner.getId(), organizer.getId(), now);
        if (target.isEmpty()) {
            return;
        }

        DemoOrganization demo = target.get();
        UUID orgId = demo.org().getId();
        ensureMember(orgId, owner.getId(), OrgRole.OWNER, now);
        ensureMember(orgId, organizer.getId(), OrgRole.ORGANIZER, now);

        Campaign activeCampaign = demo.active();
        Category webAi = ensureCategory(activeCampaign.getId(), WEB_AI, "Full-stack web apps and applied machine learning", 1, now);
        Category mobileIot = ensureCategory(activeCampaign.getId(), MOBILE_IOT, "Mobile tools and connected hardware prototypes", 2, now);

        Entry entry1 = ensureEntry(
                activeCampaign.getId(), webAi.getId(),
                "Smart Campus Assistant", ASSISTANT_SLUG,
                "AI-powered Q&A bot helping freshmen navigate timetables, clubs, and campus maps.",
                null, EntryStatus.PUBLISHED, now
        );
        ensureEntry(
                activeCampaign.getId(), mobileIot.getId(),
                "Green Route Planner", ROUTE_SLUG,
                "Low-emission cycling and shuttle routing app with live air-quality alerts.",
                null, EntryStatus.PUBLISHED, now
        );
        ensureEntry(
                activeCampaign.getId(), webAi.getId(),
                "Study Buddy AI", STUDY_SLUG,
                "Collaborative flashcard and quiz generator for group exam preparation.",
                null, EntryStatus.PUBLISHED, now
        );
        ensureEntry(
                activeCampaign.getId(), mobileIot.getId(),
                "Quantum Notes Draft", NOTES_SLUG,
                "Work-in-progress draft entry demonstrating Draft visibility isolation.",
                null, EntryStatus.DRAFT, now
        );

        // Cast 1 initial vote by organizer so leaderboard has data while demo voter remains free to vote
        if (!voteRepository.existsByUserIdAndEntryId(organizer.getId(), entry1.getId())) {
            Vote vote = new Vote();
            vote.setId(UUID.randomUUID());
            vote.setUserId(organizer.getId());
            vote.setEntryId(entry1.getId());
            vote.setCreatedAt(now);
            voteRepository.save(vote);
        }

        ensureEntry(
                demo.draft().getId(), null,
                "Hackathon Kickoff Submission", KICKOFF_SLUG,
                "Published seed entry allowing immediate publish lifecycle testing.",
                null, EntryStatus.PUBLISHED, now
        );

        log.info("DemoDataSeeder verified local demo accounts and sample contests.");
    }

    private Optional<DemoOrganization> resolveDemoOrganization(UUID ownerId, UUID organizerId, Instant now) {
        List<Organization> candidates = organizationRepository
                .findAllByCreatedByAndNameIgnoreCase(ownerId, ORG_NAME);
        // An existing demo organization may have been renamed.
        if (candidates.isEmpty() && organizationRepository.count() == 0) {
            return Optional.of(createDemoOrganization(ownerId, now));
        }

        List<DemoOrganization> matches = new ArrayList<>();
        for (Organization org : candidates) {
            Optional<Campaign> active = campaignRepository.findByOrganizationIdAndSlug(org.getId(), ACTIVE_CAMPAIGN_SLUG);
            if (active.isEmpty()) {
                continue;
            }
            campaignRepository.findByOrganizationIdAndSlug(org.getId(), DRAFT_CAMPAIGN_SLUG)
                    .ifPresent(draft -> matches.add(new DemoOrganization(org, active.get(), draft)));
        }
        if (matches.size() == 1) {
            return Optional.of(matches.get(0));
        }

        log.warn("Skipping organization seed. Found {} candidates and {} matches with both demo campaigns.",
                candidates.size(), matches.size());
        for (DemoOrganization match : matches) {
            logMissingDemoData(match, ownerId, organizerId);
        }
        return Optional.empty();
    }

    private void logMissingDemoData(DemoOrganization demo, UUID ownerId, UUID organizerId) {
        UUID orgId = demo.org().getId();
        UUID campaignId = demo.active().getId();
        List<String> missing = new ArrayList<>();
        if (!memberRepository.existsByOrganizationIdAndUserId(orgId, ownerId)) {
            missing.add("Owner membership");
        }
        if (!memberRepository.existsByOrganizationIdAndUserId(orgId, organizerId)) {
            missing.add("Organizer membership");
        }
        for (String name : List.of(WEB_AI, MOBILE_IOT)) {
            if (categoryRepository.findByCampaignIdAndNormalizedName(campaignId, name.toLowerCase(Locale.ROOT)).isEmpty()) {
                missing.add("Category: " + name);
            }
        }
        for (String slug : List.of(ASSISTANT_SLUG, ROUTE_SLUG, STUDY_SLUG, NOTES_SLUG)) {
            Optional<Entry> entry = entryRepository.findByCampaignIdAndSlug(campaignId, slug);
            if (entry.isEmpty()) {
                missing.add("Entry: " + slug);
            }
            if (ASSISTANT_SLUG.equals(slug)
                    && (entry.isEmpty() || !voteRepository.existsByUserIdAndEntryId(organizerId, entry.get().getId()))) {
                missing.add("Organizer vote for Smart Campus Assistant");
            }
        }
        if (entryRepository.findByCampaignIdAndSlug(demo.draft().getId(), KICKOFF_SLUG).isEmpty()) {
            missing.add("Entry: " + KICKOFF_SLUG);
        }
        log.warn("Demo organization candidate {}. Missing records: {}", orgId, missing);
    }

    private DemoOrganization createDemoOrganization(UUID ownerId, Instant now) {
        Organization created = new Organization();
        created.setId(UUID.randomUUID());
        created.setName(ORG_NAME);
        created.setDescription("Student innovation & engineering community hosting annual contests.");
        created.setCreatedBy(ownerId);
        created.setCreatedAt(now);
        created.setUpdatedAt(now);
        Organization org = organizationRepository.save(created);
        return new DemoOrganization(org, createActiveCampaign(org, now), createDraftCampaign(org, now));
    }

    private Campaign createActiveCampaign(Organization org, Instant now) {
        Campaign c = new Campaign();
        c.setId(UUID.randomUUID());
        c.setOrganizationId(org.getId());
        c.setTitle("CT Innovation Awards 2026");
        c.setSlug(ACTIVE_CAMPAIGN_SLUG);
        c.setDescription("Annual showcase of student-built software, AI, and IoT prototypes. Cast your vote for your favorite projects!");
        c.setStartAt(now.minus(2, ChronoUnit.DAYS));
        c.setEndAt(now.plus(30, ChronoUnit.DAYS));
        c.setStatus(CampaignStatus.ACTIVE);
        c.setResultVisibility(ResultVisibility.LIVE);
        c.setCreatedAt(now);
        c.setUpdatedAt(now);
        return campaignRepository.save(c);
    }

    private Campaign createDraftCampaign(Organization org, Instant now) {
        Campaign c = new Campaign();
        c.setId(UUID.randomUUID());
        c.setOrganizationId(org.getId());
        c.setTitle("Spring Hackathon Draft");
        c.setSlug(DRAFT_CAMPAIGN_SLUG);
        c.setDescription("Upcoming hackathon ready to test Draft edits and Publish -> Scheduled transition.");
        c.setStartAt(now.plus(5, ChronoUnit.DAYS));
        c.setEndAt(now.plus(20, ChronoUnit.DAYS));
        c.setStatus(CampaignStatus.DRAFT);
        c.setResultVisibility(ResultVisibility.AFTER_END);
        c.setCreatedAt(now);
        c.setUpdatedAt(now);
        return campaignRepository.save(c);
    }

    private User ensureUser(String email, String displayName, String rawPassword, PlatformRole role, Instant now) {
        return userRepository.findByEmail(email).orElseGet(() -> {
            User u = new User();
            u.setId(UUID.randomUUID());
            u.setEmail(email);
            u.setDisplayName(displayName);
            u.setPasswordHash(passwordEncoder.encode(rawPassword));
            u.setPlatformRole(role);
            u.setStatus(UserStatus.ACTIVE);
            u.setEmailVerifiedAt(now);
            u.setCreatedAt(now);
            u.setUpdatedAt(now);
            return userRepository.save(u);
        });
    }

    private void ensureMember(UUID orgId, UUID userId, OrgRole role, Instant now) {
        if (!memberRepository.existsByOrganizationIdAndUserId(orgId, userId)) {
            OrganizationMember m = new OrganizationMember();
            m.setId(UUID.randomUUID());
            m.setOrganizationId(orgId);
            m.setUserId(userId);
            m.setRole(role);
            m.setCreatedAt(now);
            m.setUpdatedAt(now);
            memberRepository.save(m);
        }
    }

    private Category ensureCategory(UUID campaignId, String name, String description, int order, Instant now) {
        String normalized = name.trim().toLowerCase(Locale.ROOT);
        return categoryRepository.findByCampaignIdAndNormalizedName(campaignId, normalized).orElseGet(() -> {
            Category c = new Category();
            c.setId(UUID.randomUUID());
            c.setCampaignId(campaignId);
            c.setName(name);
            c.setNormalizedName(normalized);
            c.setDescription(description);
            c.setDisplayOrder(order);
            c.setCreatedAt(now);
            c.setUpdatedAt(now);
            return categoryRepository.save(c);
        });
    }

    private Entry ensureEntry(UUID campaignId, UUID categoryId, String title, String slug, String description,
                              String mediaUrl, EntryStatus status, Instant now) {
        return entryRepository.findByCampaignIdAndSlug(campaignId, slug).orElseGet(() -> {
            Entry e = new Entry();
            e.setId(UUID.randomUUID());
            e.setCampaignId(campaignId);
            e.setCategoryId(categoryId);
            e.setTitle(title);
            e.setSlug(slug);
            e.setDescription(description);
            e.setMediaUrl(mediaUrl);
            e.setStatus(status);
            e.setCreatedAt(now);
            e.setUpdatedAt(now);
            return entryRepository.save(e);
        });
    }
}
