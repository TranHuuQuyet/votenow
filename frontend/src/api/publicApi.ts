import { apiRequest } from './client';
import type {
  CampaignStatus,
  LeaderboardResponse,
  PageResponse,
  PublicCampaignDetail,
  PublicCampaignSummary,
  PublicEntryResponse,
  VoteResponse,
} from './types';

export const publicApi = {
  listCampaigns: (params: { q?: string; status?: CampaignStatus | ''; page?: number; size?: number }) => {
    const sp = new URLSearchParams();
    if (params.q) sp.set('q', params.q);
    if (params.status) sp.set('status', params.status);
    sp.set('page', String(params.page ?? 1));
    sp.set('size', String(params.size ?? 12));
    return apiRequest<PageResponse<PublicCampaignSummary>>(`/api/v1/public/campaigns?${sp.toString()}`);
  },

  getCampaign: (campaignId: string) =>
    apiRequest<PublicCampaignDetail>(`/api/v1/public/campaigns/${campaignId}`),

  listEntries: (
    campaignId: string,
    params: { categoryId?: string; q?: string; page?: number; size?: number }
  ) => {
    const sp = new URLSearchParams();
    if (params.categoryId) sp.set('categoryId', params.categoryId);
    if (params.q) sp.set('q', params.q);
    sp.set('page', String(params.page ?? 1));
    sp.set('size', String(params.size ?? 20));
    return apiRequest<PageResponse<PublicEntryResponse>>(`/api/v1/public/campaigns/${campaignId}/entries?${sp.toString()}`);
  },

  getLeaderboard: (
    campaignId: string,
    params: { categoryId?: string; page?: number; size?: number }
  ) => {
    const sp = new URLSearchParams();
    if (params.categoryId) sp.set('categoryId', params.categoryId);
    sp.set('page', String(params.page ?? 1));
    sp.set('size', String(params.size ?? 20));
    return apiRequest<LeaderboardResponse>(`/api/v1/public/campaigns/${campaignId}/leaderboard?${sp.toString()}`);
  },

  castVote: (entryId: string) =>
    apiRequest<VoteResponse>('/api/v1/votes', {
      method: 'POST',
      body: JSON.stringify({ entryId }),
    }),

  myVotes: (campaignId?: string) => {
    const suffix = campaignId ? `?campaignId=${encodeURIComponent(campaignId)}` : '';
    return apiRequest<VoteResponse[]>(`/api/v1/votes/me${suffix}`);
  },
};
