package com.votenow.campaign;

import com.votenow.common.ApiException;
import com.votenow.common.ValidationUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final EntryRepository entryRepository;
    private final CampaignRepository campaignRepository;
    private final Clock clock;

    public CategoryService(
            CategoryRepository categoryRepository,
            EntryRepository entryRepository,
            CampaignRepository campaignRepository,
            Clock clock
    ) {
        this.categoryRepository = categoryRepository;
        this.entryRepository = entryRepository;
        this.campaignRepository = campaignRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<CampaignDtos.CategoryResponse> listCategories(UUID orgId, UUID campaignId) {
        requireOrgCampaign(orgId, campaignId);
        return categoryRepository.findByCampaignIdOrderByDisplayOrderAscNameAsc(campaignId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CampaignDtos.CategoryResponse createCategory(UUID orgId, UUID campaignId, CampaignDtos.CategoryRequest request) {
        Campaign campaign = requireOrgCampaign(orgId, campaignId);
        ensureNotArchived(campaign);
        if (request == null) {
            throw ApiException.badRequest("VALIDATION_ERROR", "Request body is required");
        }
        String name = ValidationUtils.validateRequiredText("name", request.name(), 2, 80);
        String normalized = name.toLowerCase(Locale.ROOT);
        String description = ValidationUtils.validateOptionalText("description", request.description(), 500);
        int order = request.displayOrder() == null ? 0 : request.displayOrder();
        if (order < 0) {
            throw ApiException.validation("displayOrder", "displayOrder must be >= 0");
        }
        if (categoryRepository.existsByCampaignIdAndNormalizedName(campaignId, normalized)) {
            throw ApiException.conflict("CATEGORY_NAME_EXISTS", "A category with this name already exists in this campaign");
        }

        Instant now = clock.instant();
        Category category = new Category();
        category.setId(UUID.randomUUID());
        category.setCampaignId(campaignId);
        category.setName(name);
        category.setNormalizedName(normalized);
        category.setDescription(description);
        category.setDisplayOrder(order);
        category.setCreatedAt(now);
        category.setUpdatedAt(now);
        categoryRepository.save(category);
        return toResponse(category);
    }

    @Transactional
    public CampaignDtos.CategoryResponse updateCategory(UUID orgId, UUID campaignId, UUID categoryId, CampaignDtos.CategoryRequest request) {
        Campaign campaign = requireOrgCampaign(orgId, campaignId);
        ensureNotArchived(campaign);
        if (request == null) {
            throw ApiException.badRequest("VALIDATION_ERROR", "Request body is required");
        }
        Category category = categoryRepository.findByIdAndCampaignId(categoryId, campaignId)
                .orElseThrow(() -> ApiException.notFound("CATEGORY_NOT_FOUND", "Category not found in this campaign"));

        if (request.name() != null) {
            String name = ValidationUtils.validateRequiredText("name", request.name(), 2, 80);
            String normalized = name.toLowerCase(Locale.ROOT);
            if (categoryRepository.existsByCampaignIdAndNormalizedNameAndIdNot(campaignId, normalized, categoryId)) {
                throw ApiException.conflict("CATEGORY_NAME_EXISTS", "A category with this name already exists in this campaign");
            }
            category.setName(name);
            category.setNormalizedName(normalized);
        }
        if (request.description() != null) {
            category.setDescription(ValidationUtils.validateOptionalText("description", request.description(), 500));
        }
        if (request.displayOrder() != null) {
            if (request.displayOrder() < 0) {
                throw ApiException.validation("displayOrder", "displayOrder must be >= 0");
            }
            category.setDisplayOrder(request.displayOrder());
        }
        category.setUpdatedAt(clock.instant());
        categoryRepository.save(category);
        return toResponse(category);
    }

    @Transactional
    public void deleteCategory(UUID orgId, UUID campaignId, UUID categoryId) {
        Campaign campaign = requireOrgCampaign(orgId, campaignId);
        ensureNotArchived(campaign);
        Category category = categoryRepository.findByIdAndCampaignId(categoryId, campaignId)
                .orElseThrow(() -> ApiException.notFound("CATEGORY_NOT_FOUND", "Category not found in this campaign"));

        // FR-CAM-03 2c: block deleting category referenced by any entry
        if (entryRepository.existsByCategoryId(categoryId)) {
            throw ApiException.conflict("CATEGORY_IN_USE", "Cannot delete a category that is still assigned to entries");
        }
        categoryRepository.delete(category);
    }

    public CampaignDtos.CategoryResponse toResponse(Category c) {
        return new CampaignDtos.CategoryResponse(
                c.getId(), c.getCampaignId(), c.getName(), c.getDescription(), c.getDisplayOrder(), c.getCreatedAt(), c.getUpdatedAt()
        );
    }

    private Campaign requireOrgCampaign(UUID orgId, UUID campaignId) {
        return campaignRepository.findByIdAndOrganizationId(campaignId, orgId)
                .orElseThrow(() -> ApiException.notFound("CAMPAIGN_NOT_FOUND", "Campaign not found in this organization"));
    }

    private void ensureNotArchived(Campaign campaign) {
        if (campaign.getStatus() == CampaignStatus.ARCHIVED) {
            throw ApiException.conflict("CAMPAIGN_ARCHIVED", "Archived campaigns cannot be modified");
        }
    }
}
