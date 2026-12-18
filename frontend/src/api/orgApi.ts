import { apiRequest } from './client';
import type {
  MemberResponse,
  OrgRole,
  OrganizationResponse,
  OrganizationStatsResponse,
} from './types';

export const orgApi = {
  listMy: () => apiRequest<OrganizationResponse[]>('/api/v1/organizations'),

  create: (payload: { name: string; description?: string }) =>
    apiRequest<OrganizationResponse>('/api/v1/organizations', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  get: (orgId: string) => apiRequest<OrganizationResponse>(`/api/v1/organizations/${orgId}`),

  update: (orgId: string, payload: { name: string; description?: string }) =>
    apiRequest<OrganizationResponse>(`/api/v1/organizations/${orgId}`, {
      method: 'PATCH',
      body: JSON.stringify(payload),
    }),

  listMembers: (orgId: string) => apiRequest<MemberResponse[]>(`/api/v1/organizations/${orgId}/members`),

  addMember: (orgId: string, payload: { email: string; role: OrgRole }) =>
    apiRequest<MemberResponse>(`/api/v1/organizations/${orgId}/members`, {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  updateMemberRole: (orgId: string, userId: string, role: OrgRole) =>
    apiRequest<MemberResponse>(`/api/v1/organizations/${orgId}/members/${userId}`, {
      method: 'PATCH',
      body: JSON.stringify({ role }),
    }),

  removeMember: (orgId: string, userId: string) =>
    apiRequest<void>(`/api/v1/organizations/${orgId}/members/${userId}`, {
      method: 'DELETE',
    }),

  stats: (orgId: string) => apiRequest<OrganizationStatsResponse>(`/api/v1/organizations/${orgId}/stats`),
};
