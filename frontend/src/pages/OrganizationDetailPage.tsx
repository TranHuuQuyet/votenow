import React, { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { campaignApi } from '../api/campaignApi';
import { ApiClientError } from '../api/client';
import { orgApi } from '../api/orgApi';
import type {
  CampaignDetailResponse,
  CampaignResponse,
  CampaignStatsResponse,
  LeaderboardResponse,
  MemberResponse,
  OrgRole,
  OrganizationResponse,
  OrganizationStatsResponse,
  ResultVisibility,
} from '../api/types';
import { AlertBanner } from '../components/AlertBanner';
import { StatusBadge } from '../components/StatusBadge';

export function OrganizationDetailPage() {
  const { orgId } = useParams<{ orgId: string }>();

  const [org, setOrg] = useState<OrganizationResponse | null>(null);
  const [orgStats, setOrgStats] = useState<OrganizationStatsResponse | null>(null);
  const [members, setMembers] = useState<MemberResponse[]>([]);
  const [campaigns, setCampaigns] = useState<CampaignResponse[]>([]);
  const [selectedCampaignId, setSelectedCampaignId] = useState<string>('');
  const [campaignDetail, setCampaignDetail] = useState<CampaignDetailResponse | null>(null);
  const [campaignStats, setCampaignStats] = useState<CampaignStatsResponse | null>(null);
  const [internalLeaderboard, setInternalLeaderboard] = useState<LeaderboardResponse | null>(null);

  const [tab, setTab] = useState<'campaigns' | 'members' | 'settings'>('campaigns');
  const [banner, setBanner] = useState<{ kind: 'success' | 'error'; text: string } | null>(null);
  const [error, setError] = useState<string | null>(null);

  // Settings form
  const [orgName, setOrgName] = useState('');
  const [orgDesc, setOrgDesc] = useState('');

  // Member add form
  const [memberEmail, setMemberEmail] = useState('');
  const [memberRole, setMemberRole] = useState<OrgRole>('ORGANIZER');

  // New campaign form
  const [campTitle, setCampTitle] = useState('');
  const [campSlug, setCampSlug] = useState('');
  const [campDesc, setCampDesc] = useState('');
  const [campStartAt, setCampStartAt] = useState(() => new Date(Date.now() + 3600_000).toISOString());
  const [campEndAt, setCampEndAt] = useState(() => new Date(Date.now() + 7 * 86400_000).toISOString());
  const [campVisibility, setCampVisibility] = useState<ResultVisibility>('LIVE');

  // New category & entry forms
  const [catName, setCatName] = useState('');
  const [catOrder, setCatOrder] = useState('1');
  const [entryTitle, setEntryTitle] = useState('');
  const [entrySlug, setEntrySlug] = useState('');
  const [entryDesc, setEntryDesc] = useState('');
  const [entryCategoryId, setEntryCategoryId] = useState('');

  const loadWorkspace = useCallback(async () => {
    if (!orgId) return;
    setError(null);
    try {
      const [orgData, statsData, memberList, campPage] = await Promise.all([
        orgApi.get(orgId),
        orgApi.stats(orgId),
        orgApi.listMembers(orgId),
        campaignApi.list(orgId, 1, 50),
      ]);
      setOrg(orgData);
      setOrgName(orgData.name);
      setOrgDesc(orgData.description || '');
      setOrgStats(statsData);
      setMembers(memberList);
      setCampaigns(campPage.items);
      setSelectedCampaignId((prev) => prev || campPage.items[0]?.id || '');
    } catch (err) {
      setError(err instanceof ApiClientError ? err.message : 'Unable to load organization workspace.');
    }
  }, [orgId]);

  const loadCampaignDetail = useCallback(
    async (cid: string) => {
      if (!orgId || !cid) {
        setCampaignDetail(null);
        setCampaignStats(null);
        setInternalLeaderboard(null);
        return;
      }
      try {
        const [detail, cStats, lb] = await Promise.all([
          campaignApi.get(orgId, cid),
          campaignApi.stats(orgId, cid),
          campaignApi.internalLeaderboard(orgId, cid),
        ]);
        setCampaignDetail(detail);
        setCampaignStats(cStats);
        setInternalLeaderboard(lb);
      } catch (err) {
        setBanner({ kind: 'error', text: err instanceof ApiClientError ? err.message : 'Failed to load campaign detail.' });
      }
    },
    [orgId]
  );

  useEffect(() => {
    void loadWorkspace();
  }, [loadWorkspace]);

  useEffect(() => {
    void loadCampaignDetail(selectedCampaignId);
  }, [loadCampaignDetail, selectedCampaignId]);

  if (error) {
    return (
      <div className="stack">
        <AlertBanner kind="error" message={error} />
        <Link to="/organizations" className="btn btn-sm">
          Back to Organizations
        </Link>
      </div>
    );
  }

  if (!org) return <p>Loading organization workspace...</p>;

  const isOwner = org.currentUserRole === 'OWNER';

  const runAction = async (fn: () => Promise<void>, successText: string) => {
    setBanner(null);
    try {
      await fn();
      setBanner({ kind: 'success', text: successText });
      await loadWorkspace();
      if (selectedCampaignId) {
        await loadCampaignDetail(selectedCampaignId);
      }
    } catch (err) {
      setBanner({ kind: 'error', text: err instanceof ApiClientError ? err.message : 'Action failed.' });
    }
  };

  const handleCreateCampaign = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!orgId) return;
    await runAction(async () => {
      const created = await campaignApi.create(orgId, {
        title: campTitle,
        slug: campSlug,
        description: campDesc.trim() ? campDesc : undefined,
        startAt: campStartAt,
        endAt: campEndAt,
        resultVisibility: campVisibility,
      });
      setCampTitle('');
      setCampSlug('');
      setCampDesc('');
      setSelectedCampaignId(created.id);
    }, 'Draft campaign created.');
  };

  const handleLifecycle = async (command: 'publish' | 'pause' | 'resume' | 'end' | 'archive') => {
    if (!orgId || !selectedCampaignId) return;
    await runAction(
      () => campaignApi.lifecycle(orgId, selectedCampaignId, command).then(() => undefined),
      `Executed lifecycle command: ${command}`
    );
  };

  const handleCreateCategory = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!orgId || !selectedCampaignId) return;
    await runAction(async () => {
      await campaignApi.createCategory(orgId, selectedCampaignId, {
        name: catName,
        displayOrder: Number(catOrder) || 0,
      });
      setCatName('');
    }, 'Category created.');
  };

  const handleCreateEntry = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!orgId || !selectedCampaignId) return;
    await runAction(async () => {
      await campaignApi.createEntry(orgId, selectedCampaignId, {
        title: entryTitle,
        slug: entrySlug,
        description: entryDesc.trim() ? entryDesc : undefined,
        categoryId: entryCategoryId || null,
      });
      setEntryTitle('');
      setEntrySlug('');
      setEntryDesc('');
    }, 'Draft entry created.');
  };

  return (
    <div className="stack">
      <Link to="/organizations" className="help-text">
        &larr; Back to My Organizations
      </Link>

      <div className="page-header">
        <div>
          <h1 className="page-title">{org.name}</h1>
          <p className="page-subtitle">{org.description || 'Organization workspace'}</p>
        </div>
        <StatusBadge value={org.currentUserRole} testId="org-current-role" />
      </div>

      {orgStats && (
        <section className="stats-grid" aria-label="Organization statistics" data-testid="org-stats">
          <div className="stat-card">
            <div className="stat-label">Campaigns</div>
            <div className="stat-value">{orgStats.totalCampaigns}</div>
          </div>
          <div className="stat-card">
            <div className="stat-label">Active Campaigns</div>
            <div className="stat-value">{orgStats.activeCampaigns}</div>
          </div>
          <div className="stat-card">
            <div className="stat-label">Published Entries</div>
            <div className="stat-value">
              {orgStats.publishedEntries} / {orgStats.totalEntries}
            </div>
          </div>
          <div className="stat-card">
            <div className="stat-label">Total Votes</div>
            <div className="stat-value">{orgStats.totalVotes}</div>
          </div>
        </section>
      )}

      {banner && <AlertBanner kind={banner.kind} message={banner.text} testId="org-action-banner" />}

      <div className="tabs" role="tablist">
        <button type="button" className={`tab-btn${tab === 'campaigns' ? ' active' : ''}`} onClick={() => setTab('campaigns')}>
          Campaigns &amp; Entries
        </button>
        <button type="button" className={`tab-btn${tab === 'members' ? ' active' : ''}`} onClick={() => setTab('members')}>
          Members ({members.length})
        </button>
        {isOwner && (
          <button type="button" className={`tab-btn${tab === 'settings' ? ' active' : ''}`} onClick={() => setTab('settings')}>
            Organization Settings
          </button>
        )}
      </div>

      {tab === 'campaigns' && (
        <div className="stack">
          <section className="card stack">
            <h2 style={{ margin: 0, fontSize: '1.15rem' }}>Create Draft Campaign</h2>
            <form className="grid grid-2" onSubmit={(e) => void handleCreateCampaign(e)}>
              <div className="form-field">
                <label htmlFor="camp-title">Title (3–120 chars)</label>
                <input id="camp-title" value={campTitle} onChange={(e) => setCampTitle(e.target.value)} data-testid="camp-title-input" required />
              </div>
              <div className="form-field">
                <label htmlFor="camp-slug">Slug (lowercase-with-hyphens)</label>
                <input id="camp-slug" value={campSlug} onChange={(e) => setCampSlug(e.target.value)} data-testid="camp-slug-input" required />
              </div>
              <div className="form-field">
                <label htmlFor="camp-start">StartAt (ISO 8601 UTC)</label>
                <input id="camp-start" value={campStartAt} onChange={(e) => setCampStartAt(e.target.value)} required />
              </div>
              <div className="form-field">
                <label htmlFor="camp-end">EndAt (ISO 8601 UTC)</label>
                <input id="camp-end" value={campEndAt} onChange={(e) => setCampEndAt(e.target.value)} required />
              </div>
              <div className="form-field">
                <label htmlFor="camp-vis">Result Visibility</label>
                <select id="camp-vis" value={campVisibility} onChange={(e) => setCampVisibility(e.target.value as ResultVisibility)}>
                  <option value="LIVE">LIVE</option>
                  <option value="AFTER_END">AFTER_END</option>
                  <option value="HIDDEN">HIDDEN</option>
                </select>
              </div>
              <div className="form-field">
                <label htmlFor="camp-desc">Description (optional)</label>
                <input id="camp-desc" value={campDesc} onChange={(e) => setCampDesc(e.target.value)} />
              </div>
              <div>
                <button type="submit" className="btn btn-primary" data-testid="camp-create-btn">
                  Create Draft Campaign
                </button>
              </div>
            </form>
          </section>

          <section className="card stack">
            <div className="row-between">
              <h2 style={{ margin: 0, fontSize: '1.15rem' }}>Manage Campaign</h2>
              <select
                aria-label="Select campaign to manage"
                value={selectedCampaignId}
                onChange={(e) => setSelectedCampaignId(e.target.value)}
                style={{ padding: '0.45rem 0.65rem', border: '1px solid var(--border-strong)', borderRadius: '6px' }}
                data-testid="select-org-campaign"
              >
                {campaigns.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.title} ({c.effectiveStatus})
                  </option>
                ))}
              </select>
            </div>

            {campaignDetail && (
              <div className="stack">
                <div className="row-between">
                  <div>
                    <strong>{campaignDetail.campaign.title}</strong> ({campaignDetail.campaign.slug})
                    <div className="help-text">
                      UTC: {campaignDetail.campaign.startAt} &rarr; {campaignDetail.campaign.endAt}
                    </div>
                  </div>
                  <div className="row">
                    <StatusBadge value={campaignDetail.campaign.effectiveStatus} testId="managed-campaign-status" />
                    <StatusBadge value={campaignDetail.campaign.resultVisibility} />
                  </div>
                </div>

                <div className="row" aria-label="Lifecycle controls">
                  <button type="button" className="btn btn-primary btn-sm" onClick={() => void handleLifecycle('publish')} data-testid="cmd-publish">
                    Publish
                  </button>
                  <button type="button" className="btn btn-sm" onClick={() => void handleLifecycle('pause')} data-testid="cmd-pause">
                    Pause
                  </button>
                  <button type="button" className="btn btn-sm" onClick={() => void handleLifecycle('resume')} data-testid="cmd-resume">
                    Resume
                  </button>
                  <button type="button" className="btn btn-sm" onClick={() => void handleLifecycle('end')} data-testid="cmd-end">
                    End
                  </button>
                  <button type="button" className="btn btn-danger btn-sm" onClick={() => void handleLifecycle('archive')} data-testid="cmd-archive">
                    Archive
                  </button>
                </div>

                {campaignStats && (
                  <div className="stats-grid">
                    <div className="stat-card">
                      <div className="stat-label">Entries</div>
                      <div className="stat-value">
                        {campaignStats.publishedEntries}/{campaignStats.totalEntries}
                      </div>
                    </div>
                    <div className="stat-card">
                      <div className="stat-label">Total Votes</div>
                      <div className="stat-value">{campaignStats.totalVotes}</div>
                    </div>
                    <div className="stat-card">
                      <div className="stat-label">Unique Voters</div>
                      <div className="stat-value">{campaignStats.uniqueVoters}</div>
                    </div>
                  </div>
                )}

                <div className="grid grid-2">
                  <div className="card stack">
                    <strong>Categories ({campaignDetail.categories.length})</strong>
                    <form className="row" onSubmit={(e) => void handleCreateCategory(e)}>
                      <input
                        aria-label="Category name"
                        placeholder="Category name"
                        value={catName}
                        onChange={(e) => setCatName(e.target.value)}
                        style={{ flex: 1, minWidth: 120, padding: '0.4rem', border: '1px solid var(--border-strong)', borderRadius: '6px' }}
                        required
                      />
                      <input
                        aria-label="Display order"
                        type="number"
                        min={0}
                        value={catOrder}
                        onChange={(e) => setCatOrder(e.target.value)}
                        style={{ width: 70, padding: '0.4rem', border: '1px solid var(--border-strong)', borderRadius: '6px' }}
                      />
                      <button type="submit" className="btn btn-sm">
                        Add
                      </button>
                    </form>
                    <ul>
                      {campaignDetail.categories.map((cat) => (
                        <li key={cat.id} className="row-between" style={{ marginBottom: '0.35rem' }}>
                          <span>
                            #{cat.displayOrder} {cat.name}
                          </span>
                          <button
                            type="button"
                            className="btn btn-danger btn-sm"
                            onClick={() => void runAction(() => campaignApi.deleteCategory(orgId!, selectedCampaignId, cat.id), 'Category deleted.')}
                          >
                            Delete
                          </button>
                        </li>
                      ))}
                    </ul>
                  </div>

                  <div className="card stack">
                    <strong>Add Draft Entry</strong>
                    <form className="stack" onSubmit={(e) => void handleCreateEntry(e)}>
                      <input
                        aria-label="Entry title"
                        placeholder="Entry title (3–150 chars)"
                        value={entryTitle}
                        onChange={(e) => setEntryTitle(e.target.value)}
                        style={{ padding: '0.45rem', border: '1px solid var(--border-strong)', borderRadius: '6px' }}
                        required
                      />
                      <input
                        aria-label="Entry slug"
                        placeholder="entry-slug"
                        value={entrySlug}
                        onChange={(e) => setEntrySlug(e.target.value)}
                        style={{ padding: '0.45rem', border: '1px solid var(--border-strong)', borderRadius: '6px' }}
                        required
                      />
                      <select
                        aria-label="Entry category"
                        value={entryCategoryId}
                        onChange={(e) => setEntryCategoryId(e.target.value)}
                        style={{ padding: '0.45rem', border: '1px solid var(--border-strong)', borderRadius: '6px' }}
                      >
                        <option value="">No Category</option>
                        {campaignDetail.categories.map((cat) => (
                          <option key={cat.id} value={cat.id}>
                            {cat.name}
                          </option>
                        ))}
                      </select>
                      <input
                        aria-label="Entry description"
                        placeholder="Short description (optional)"
                        value={entryDesc}
                        onChange={(e) => setEntryDesc(e.target.value)}
                        style={{ padding: '0.45rem', border: '1px solid var(--border-strong)', borderRadius: '6px' }}
                      />
                      <button type="submit" className="btn btn-primary btn-sm">
                        Create Draft Entry
                      </button>
                    </form>
                  </div>
                </div>

                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr>
                        <th>Entry</th>
                        <th>Slug</th>
                        <th>Status</th>
                        <th>Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      {campaignDetail.entries.map((entry) => (
                        <tr key={entry.id}>
                          <td>{entry.title}</td>
                          <td>{entry.slug}</td>
                          <td>
                            <StatusBadge value={entry.status} />
                          </td>
                          <td>
                            <div className="row">
                              {entry.status !== 'PUBLISHED' ? (
                                <button
                                  type="button"
                                  className="btn btn-primary btn-sm"
                                  onClick={() =>
                                    void runAction(
                                      () => campaignApi.publishEntry(orgId!, selectedCampaignId, entry.id).then(() => undefined),
                                      'Entry published.'
                                    )
                                  }
                                >
                                  Publish
                                </button>
                              ) : (
                                <button
                                  type="button"
                                  className="btn btn-sm"
                                  onClick={() =>
                                    void runAction(
                                      () => campaignApi.unpublishEntry(orgId!, selectedCampaignId, entry.id).then(() => undefined),
                                      'Entry unpublished (votes preserved).'
                                    )
                                  }
                                >
                                  Unpublish
                                </button>
                              )}
                              <button
                                type="button"
                                className="btn btn-danger btn-sm"
                                onClick={() =>
                                  void runAction(() => campaignApi.deleteEntry(orgId!, selectedCampaignId, entry.id), 'Entry deleted.')
                                }
                              >
                                Delete
                              </button>
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>

                {internalLeaderboard && (
                  <div className="card stack">
                    <div className="row-between">
                      <strong>Internal Leaderboard (Always Visible to Org Members)</strong>
                      <span className="help-text">Snapshot UTC: {internalLeaderboard.snapshotAtUtc}</span>
                    </div>
                    <div className="table-wrap">
                      <table>
                        <thead>
                          <tr>
                            <th>Rank</th>
                            <th>Entry</th>
                            <th>Votes</th>
                          </tr>
                        </thead>
                        <tbody>
                          {internalLeaderboard.items.map((item) => (
                            <tr key={item.entryId}>
                              <td>#{item.rank}</td>
                              <td>{item.title}</td>
                              <td>{item.voteCount}</td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  </div>
                )}
              </div>
            )}
          </section>
        </div>
      )}

      {tab === 'members' && (
        <section className="card stack">
          {isOwner && (
            <form
              className="row"
              onSubmit={(e) => {
                e.preventDefault();
                void runAction(async () => {
                  await orgApi.addMember(orgId!, { email: memberEmail, role: memberRole });
                  setMemberEmail('');
                }, 'Member added to organization.');
              }}
            >
              <input
                aria-label="Existing member email"
                type="email"
                placeholder="Existing active user email"
                value={memberEmail}
                onChange={(e) => setMemberEmail(e.target.value)}
                style={{ flex: 1, minWidth: 200, padding: '0.45rem 0.65rem', border: '1px solid var(--border-strong)', borderRadius: '6px' }}
                data-testid="add-member-email"
                required
              />
              <select
                aria-label="Member role"
                value={memberRole}
                onChange={(e) => setMemberRole(e.target.value as OrgRole)}
                style={{ padding: '0.45rem 0.65rem', border: '1px solid var(--border-strong)', borderRadius: '6px' }}
              >
                <option value="ORGANIZER">ORGANIZER</option>
                <option value="OWNER">OWNER</option>
              </select>
              <button type="submit" className="btn btn-primary btn-sm" data-testid="add-member-btn">
                Add Member
              </button>
            </form>
          )}

          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Display Name</th>
                  <th>Email</th>
                  <th>Role</th>
                  <th>Account Status</th>
                  {isOwner && <th>Actions</th>}
                </tr>
              </thead>
              <tbody>
                {members.map((m) => (
                  <tr key={m.userId}>
                    <td>{m.displayName}</td>
                    <td>{m.email}</td>
                    <td>
                      <StatusBadge value={m.role} />
                    </td>
                    <td>
                      <StatusBadge value={m.userStatus} />
                    </td>
                    {isOwner && (
                      <td>
                        <div className="row">
                          <button
                            type="button"
                            className="btn btn-sm"
                            onClick={() =>
                              void runAction(
                                () =>
                                  orgApi
                                    .updateMemberRole(orgId!, m.userId, m.role === 'OWNER' ? 'ORGANIZER' : 'OWNER')
                                    .then(() => undefined),
                                'Member role updated.'
                              )
                            }
                          >
                            Switch to {m.role === 'OWNER' ? 'ORGANIZER' : 'OWNER'}
                          </button>
                          <button
                            type="button"
                            className="btn btn-danger btn-sm"
                            onClick={() => void runAction(() => orgApi.removeMember(orgId!, m.userId), 'Member removed.')}
                          >
                            Remove
                          </button>
                        </div>
                      </td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      )}

      {tab === 'settings' && isOwner && (
        <section className="card stack">
          <h2 style={{ margin: 0, fontSize: '1.15rem' }}>Update Organization</h2>
          <form
            className="stack"
            onSubmit={(e) => {
              e.preventDefault();
              void runAction(
                () => orgApi.update(orgId!, { name: orgName, description: orgDesc }).then(() => undefined),
                'Organization details updated.'
              );
            }}
          >
            <div className="form-field">
              <label htmlFor="edit-org-name">Name</label>
              <input id="edit-org-name" value={orgName} onChange={(e) => setOrgName(e.target.value)} required />
            </div>
            <div className="form-field">
              <label htmlFor="edit-org-desc">Description</label>
              <textarea id="edit-org-desc" rows={3} value={orgDesc} onChange={(e) => setOrgDesc(e.target.value)} />
            </div>
            <div>
              <button type="submit" className="btn btn-primary">
                Save Changes
              </button>
            </div>
          </form>
        </section>
      )}
    </div>
  );
}
