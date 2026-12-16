import { apiRequest } from './client';
import type {
  CampaignDetailResponse,
  CampaignResponse,
  CampaignStatsResponse,
  CategoryResponse,
  EntryResponse,
  LeaderboardResponse,
  PageResponse,
  ResultVisibility,
} from './types';

export const campaignApi = {
  list: (orgId: string, page = 1, size = 20) =>
    apiRequest<PageResponse<CampaignResponse>>(`/api/v1/organizations/${orgId}/campaigns?page=${page}&size=${size}`),

  get: (orgId: string, campaignId: string) =>
    apiRequest<CampaignDetailResponse>(`/api/v1/organizations/${orgId}/campaigns/${campaignId}`),

  create: (
    orgId: string,
    payload: {
      title: string;
      slug: string;
      description?: string;
      startAt: string;
      endAt: string;
      resultVisibility?: ResultVisibility;
    }
  ) =>
    apiRequest<CampaignResponse>(`/api/v1/organizations/${orgId}/campaigns`, {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  updateDraft: (
    orgId: string,
    campaignId: string,
    payload: {
      title?: string;
      slug?: string;
      description?: string;
      startAt?: string;
      endAt?: string;
      resultVisibility?: ResultVisibility;
    }
  ) =>
    apiRequest<CampaignResponse>(`/api/v1/organizations/${orgId}/campaigns/${campaignId}`, {
      method: 'PATCH',
      body: JSON.stringify(payload),
    }),

  lifecycle: (orgId: string, campaignId: string, command: 'publish' | 'pause' | 'resume' | 'end' | 'archive', reason?: string) =>
    apiRequest<CampaignResponse>(`/api/v1/organizations/${orgId}/campaigns/${campaignId}/lifecycle`, {
      method: 'POST',
      body: JSON.stringify({ command, reason: reason || undefined }),
    }),

  stats: (orgId: string, campaignId: string) =>
    apiRequest<CampaignStatsResponse>(`/api/v1/organizations/${orgId}/campaigns/${campaignId}/stats`),

  internalLeaderboard: (orgId: string, campaignId: string) =>
    apiRequest<LeaderboardResponse>(`/api/v1/organizations/${orgId}/campaigns/${campaignId}/leaderboard?page=1&size=50`),

  createCategory: (orgId: string, campaignId: string, payload: { name: string; description?: string; displayOrder: number }) =>
    apiRequest<CategoryResponse>(`/api/v1/organizations/${orgId}/campaigns/${campaignId}/categories`, {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  deleteCategory: (orgId: string, campaignId: string, categoryId: string) =>
    apiRequest<void>(`/api/v1/organizations/${orgId}/campaigns/${campaignId}/categories/${categoryId}`, {
      method: 'DELETE',
    }),

  createEntry: (
    orgId: string,
    campaignId: string,
    payload: { title: string; slug: string; description?: string; mediaUrl?: string; categoryId?: string | null }
  ) =>
    apiRequest<EntryResponse>(`/api/v1/organizations/${orgId}/campaigns/${campaignId}/entries`, {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  publishEntry: (orgId: string, campaignId: string, entryId: string) =>
    apiRequest<EntryResponse>(`/api/v1/organizations/${orgId}/campaigns/${campaignId}/entries/${entryId}/publish`, {
      method: 'POST',
    }),

  unpublishEntry: (orgId: string, campaignId: string, entryId: string) =>
    apiRequest<EntryResponse>(`/api/v1/organizations/${orgId}/campaigns/${campaignId}/entries/${entryId}/unpublish`, {
      method: 'POST',
    }),

  deleteEntry: (orgId: string, campaignId: string, entryId: string) =>
    apiRequest<void>(`/api/v1/organizations/${orgId}/campaigns/${campaignId}/entries/${entryId}`, {
      method: 'DELETE',
    }),
};
