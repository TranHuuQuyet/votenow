export type PlatformRole = 'USER' | 'ADMIN';
export type UserStatus = 'PENDING_VERIFICATION' | 'ACTIVE' | 'SUSPENDED';
export type OrgRole = 'OWNER' | 'ORGANIZER';
export type CampaignStatus = 'DRAFT' | 'SCHEDULED' | 'ACTIVE' | 'PAUSED' | 'ENDED' | 'ARCHIVED';
export type ResultVisibility = 'LIVE' | 'AFTER_END' | 'HIDDEN';
export type EntryStatus = 'DRAFT' | 'PUBLISHED' | 'UNPUBLISHED';

export interface ApiErrorPayload {
  timestamp: string;
  status: number;
  code: string;
  message: string;
  fieldErrors?: Record<string, string>;
}

export interface PageResponse<T> {
  items: T[];
  page: number;
  size: number;
  totalItems: number;
  totalPages: number;
}

export interface HealthResponse {
  status: 'UP' | 'DEGRADED';
  database: 'UP' | 'DOWN';
  timestampUtc: string;
}

export interface MembershipSummary {
  organizationId: string;
  organizationName: string;
  role: OrgRole;
}

export interface UserProfile {
  id: string;
  email: string;
  displayName: string;
  platformRole: PlatformRole;
  status: UserStatus;
  emailVerifiedAt: string | null;
  createdAt: string;
  memberships: MembershipSummary[];
}

export interface LoginResponse {
  accessToken: string;
  tokenType: string;
  expiresAt: string;
  user: UserProfile;
}

export interface OrganizationResponse {
  id: string;
  name: string;
  description: string | null;
  createdBy: string;
  currentUserRole: OrgRole;
  memberCount: number;
  createdAt: string;
  updatedAt: string;
}

export interface MemberResponse {
  userId: string;
  email: string;
  displayName: string;
  role: OrgRole;
  userStatus: UserStatus;
  joinedAt: string;
}

export interface OrganizationStatsResponse {
  organizationId: string;
  totalCampaigns: number;
  activeCampaigns: number;
  totalEntries: number;
  publishedEntries: number;
  totalVotes: number;
  computedAtUtc: string;
}

export interface PublicCategorySummary {
  id: string;
  name: string;
  description: string | null;
  displayOrder: number;
}

export interface PublicCampaignSummary {
  id: string;
  organizationId: string;
  organizationName: string;
  title: string;
  slug: string;
  description: string | null;
  startAt: string;
  endAt: string;
  storedStatus: CampaignStatus;
  effectiveStatus: CampaignStatus;
  resultVisibility: ResultVisibility;
}

export interface PublicCampaignDetail extends PublicCampaignSummary {
  categories: PublicCategorySummary[];
}

export interface PublicEntryResponse {
  id: string;
  campaignId: string;
  categoryId: string | null;
  categoryName: string | null;
  title: string;
  slug: string;
  description: string | null;
  mediaUrl: string | null;
  votedByCurrentUser: boolean;
  createdAt: string;
}

export interface VoteResponse {
  voteId: string;
  campaignId: string;
  entryId: string;
  votedAtUtc: string;
}

export interface LeaderboardItem {
  rank: number;
  entryId: string;
  title: string;
  slug: string;
  categoryId: string | null;
  categoryName: string | null;
  voteCount: number;
}

export interface LeaderboardResponse {
  campaignId: string;
  effectiveStatus: CampaignStatus;
  resultVisibility: ResultVisibility;
  snapshotAtUtc: string;
  items: LeaderboardItem[];
  page: number;
  size: number;
  totalItems: number;
  totalPages: number;
}

export interface CategoryResponse {
  id: string;
  campaignId: string;
  name: string;
  description: string | null;
  displayOrder: number;
  createdAt: string;
  updatedAt: string;
}

export interface EntryResponse {
  id: string;
  campaignId: string;
  categoryId: string | null;
  title: string;
  slug: string;
  description: string | null;
  mediaUrl: string | null;
  status: EntryStatus;
  createdAt: string;
  updatedAt: string;
}

export interface CampaignResponse {
  id: string;
  organizationId: string;
  title: string;
  slug: string;
  description: string | null;
  startAt: string;
  endAt: string;
  storedStatus: CampaignStatus;
  effectiveStatus: CampaignStatus;
  resultVisibility: ResultVisibility;
  createdAt: string;
  updatedAt: string;
}

export interface CampaignDetailResponse {
  campaign: CampaignResponse;
  categories: CategoryResponse[];
  entries: EntryResponse[];
}

export interface CampaignStatsResponse {
  campaignId: string;
  effectiveStatus: CampaignStatus;
  totalEntries: number;
  publishedEntries: number;
  totalVotes: number;
  uniqueVoters: number;
  computedAtUtc: string;
}

export interface AdminUserSummary {
  id: string;
  email: string;
  displayName: string;
  platformRole: PlatformRole;
  status: UserStatus;
  emailVerifiedAt: string | null;
  createdAt: string;
}

export interface AdminOrganizationSummary {
  id: string;
  name: string;
  description: string | null;
  createdBy: string;
  memberCount: number;
  createdAt: string;
}

export interface AdminCampaignSummary {
  id: string;
  organizationId: string;
  organizationName: string;
  title: string;
  slug: string;
  storedStatus: CampaignStatus;
  effectiveStatus: CampaignStatus;
  resultVisibility: ResultVisibility;
  startAt: string;
  endAt: string;
  createdAt: string;
}

export interface AuditLogResponse {
  id: string;
  actorUserId: string;
  action: string;
  targetType: string;
  targetId: string;
  outcome: string;
  reason: string | null;
  metadataJson: string | null;
  createdAt: string;
}
