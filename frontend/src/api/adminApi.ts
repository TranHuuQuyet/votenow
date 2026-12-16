import { apiRequest } from './client';
import type {
  AdminCampaignSummary,
  AdminOrganizationSummary,
  AdminUserSummary,
  AuditLogResponse,
  CampaignStatus,
  PageResponse,
  UserStatus,
} from './types';

export const adminApi = {
  listUsers: (params: { q?: string; status?: UserStatus | ''; page?: number; size?: number }) => {
    const sp = new URLSearchParams();
    if (params.q) sp.set('q', params.q);
    if (params.status) sp.set('status', params.status);
    sp.set('page', String(params.page ?? 1));
    sp.set('size', String(params.size ?? 20));
    return apiRequest<PageResponse<AdminUserSummary>>(`/api/v1/admin/users?${sp.toString()}`);
  },

  updateUserStatus: (userId: string, status: 'ACTIVE' | 'SUSPENDED', reason: string) =>
    apiRequest<{ userId: string; status: UserStatus; changed: boolean; message: string }>(
      `/api/v1/admin/users/${userId}/status`,
      {
        method: 'POST',
        body: JSON.stringify({ status, reason }),
      }
    ),

  listOrganizations: (params: { q?: string; page?: number; size?: number }) => {
    const sp = new URLSearchParams();
    if (params.q) sp.set('q', params.q);
    sp.set('page', String(params.page ?? 1));
    sp.set('size', String(params.size ?? 20));
    return apiRequest<PageResponse<AdminOrganizationSummary>>(`/api/v1/admin/organizations?${sp.toString()}`);
  },

  listCampaigns: (params: { q?: string; status?: CampaignStatus | ''; page?: number; size?: number }) => {
    const sp = new URLSearchParams();
    if (params.q) sp.set('q', params.q);
    if (params.status) sp.set('status', params.status);
    sp.set('page', String(params.page ?? 1));
    sp.set('size', String(params.size ?? 20));
    return apiRequest<PageResponse<AdminCampaignSummary>>(`/api/v1/admin/campaigns?${sp.toString()}`);
  },

  listAuditLogs: (params: { action?: string; from?: string; to?: string; page?: number; size?: number }) => {
    const sp = new URLSearchParams();
    if (params.action) sp.set('action', params.action);
    if (params.from) sp.set('from', params.from);
    if (params.to) sp.set('to', params.to);
    sp.set('page', String(params.page ?? 1));
    sp.set('size', String(params.size ?? 20));
    return apiRequest<PageResponse<AuditLogResponse>>(`/api/v1/admin/audit-logs?${sp.toString()}`);
  },
};
