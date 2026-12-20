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
import java.util.Locale;
import java.util.UUID;

@Component
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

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

        Organization org = organizationRepository.findByNameIgnoreCase("CT Tech Club")
                .orElseGet(() -> {
                    Organization created = new Organization();
                    created.setId(UUID.randomUUID());
                    created.setName("CT Tech Club");
                    created.setDescription("Student innovation & engineering community hosting annual contests.");
                    created.setCreatedBy(owner.getId());
                    created.setCreatedAt(now);
                    created.setUpdatedAt(now);
                    return organizationRepository.save(created);
                });

        ensureMember(org.getId(), owner.getId(), OrgRole.OWNER, now);
        ensureMember(org.getId(), organizer.getId(), OrgRole.ORGANIZER, now);

        Campaign activeCampaign = campaignRepository.findByOrganizationIdAndSlug(org.getId(), "ct-innovation-awards-2026")
                .orElseGet(() -> {
                    Campaign c = new Campaign();
                    c.setId(UUID.randomUUID());
                    c.setOrganizationId(org.getId());
                    c.setTitle("CT Innovation Awards 2026");
                    c.setSlug("ct-innovation-awards-2026");
                    c.setDescription("Annual showcase of student-built software, AI, and IoT prototypes. Cast your vote for your favorite projects!");
                    c.setStartAt(now.minus(2, ChronoUnit.DAYS));
                    c.setEndAt(now.plus(30, ChronoUnit.DAYS));
                    c.setStatus(CampaignStatus.ACTIVE);
                    c.setResultVisibility(ResultVisibility.LIVE);
                    c.setCreatedAt(now);
                    c.setUpdatedAt(now);
                    return campaignRepository.save(c);
                });

        Category webAi = ensureCategory(activeCampaign.getId(), "Web & AI", "Full-stack web apps and applied machine learning", 1, now);
        Category mobileIot = ensureCategory(activeCampaign.getId(), "Mobile & IoT", "Mobile tools and connected hardware prototypes", 2, now);

        Entry entry1 = ensureEntry(
                activeCampaign.getId(), webAi.getId(),
                "Smart Campus Assistant", "smart-campus-assistant",
                "AI-powered Q&A bot helping freshmen navigate timetables, clubs, and campus maps.",
                null, EntryStatus.PUBLISHED, now
        );
        ensureEntry(
                activeCampaign.getId(), mobileIot.getId(),
                "Green Route Planner", "green-route-planner",
                "Low-emission cycling and shuttle routing app with live air-quality alerts.",
                null, EntryStatus.PUBLISHED, now
        );
        ensureEntry(
                activeCampaign.getId(), webAi.getId(),
                "Study Buddy AI", "study-buddy-ai",
                "Collaborative flashcard and quiz generator for group exam preparation.",
                null, EntryStatus.PUBLISHED, now
        );
        ensureEntry(
                activeCampaign.getId(), mobileIot.getId(),
                "Quantum Notes Draft", "quantum-notes-draft",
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

        Campaign draftCampaign = campaignRepository.findByOrganizationIdAndSlug(org.getId(), "spring-hackathon-draft")
                .orElseGet(() -> {
                    Campaign c = new Campaign();
                    c.setId(UUID.randomUUID());
                    c.setOrganizationId(org.getId());
                    c.setTitle("Spring Hackathon Draft");
                    c.setSlug("spring-hackathon-draft");
                    c.setDescription("Upcoming hackathon ready to test Draft edits and Publish -> Scheduled transition.");
                    c.setStartAt(now.plus(5, ChronoUnit.DAYS));
                    c.setEndAt(now.plus(20, ChronoUnit.DAYS));
                    c.setStatus(CampaignStatus.DRAFT);
                    c.setResultVisibility(ResultVisibility.AFTER_END);
                    c.setCreatedAt(now);
                    c.setUpdatedAt(now);
                    return campaignRepository.save(c);
                });

        ensureEntry(
                draftCampaign.getId(), null,
                "Hackathon Kickoff Submission", "hackathon-kickoff-submission",
                "Published seed entry allowing immediate publish lifecycle testing.",
                null, EntryStatus.PUBLISHED, now
        );

        log.info("DemoDataSeeder verified local demo accounts and sample contests.");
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
