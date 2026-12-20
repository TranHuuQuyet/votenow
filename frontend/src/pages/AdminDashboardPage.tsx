import React, { useCallback, useEffect, useState } from 'react';
import { adminApi } from '../api/adminApi';
import { ApiClientError } from '../api/client';
import type {
  AdminCampaignSummary,
  AdminOrganizationSummary,
  AdminUserSummary,
  AuditLogResponse,
  PageResponse,
  UserStatus,
} from '../api/types';
import { AlertBanner } from '../components/AlertBanner';
import { Pagination } from '../components/Pagination';
import { StatusBadge } from '../components/StatusBadge';

export function AdminDashboardPage() {
  const [tab, setTab] = useState<'users' | 'organizations' | 'campaigns' | 'audit'>('users');
  const [query, setQuery] = useState('');
  const [userStatusFilter, setUserStatusFilter] = useState<UserStatus | ''>('');
  const [page, setPage] = useState(1);

  const [usersPage, setUsersPage] = useState<PageResponse<AdminUserSummary> | null>(null);
  const [orgsPage, setOrgsPage] = useState<PageResponse<AdminOrganizationSummary> | null>(null);
  const [campsPage, setCampsPage] = useState<PageResponse<AdminCampaignSummary> | null>(null);
  const [auditPage, setAuditPage] = useState<PageResponse<AuditLogResponse> | null>(null);

  const [banner, setBanner] = useState<{ kind: 'success' | 'error'; text: string } | null>(null);
  const [modalTarget, setModalTarget] = useState<{ user: AdminUserSummary; targetStatus: 'ACTIVE' | 'SUSPENDED' } | null>(null);
  const [reason, setReason] = useState('');
  const [modalError, setModalError] = useState<string | null>(null);

  const loadTab = useCallback(
    async (activeTab: typeof tab, qVal: string, statusVal: UserStatus | '', pageVal: number) => {
      setBanner(null);
      try {
        if (activeTab === 'users') {
          setUsersPage(await adminApi.listUsers({ q: qVal, status: statusVal, page: pageVal, size: 15 }));
        } else if (activeTab === 'organizations') {
          setOrgsPage(await adminApi.listOrganizations({ q: qVal, page: pageVal, size: 15 }));
        } else if (activeTab === 'campaigns') {
          setCampsPage(await adminApi.listCampaigns({ q: qVal, page: pageVal, size: 15 }));
        } else {
          setAuditPage(await adminApi.listAuditLogs({ action: qVal || undefined, page: pageVal, size: 15 }));
        }
      } catch (err) {
        setBanner({ kind: 'error', text: err instanceof ApiClientError ? err.message : 'Failed to load admin data.' });
      }
    },
    []
  );

  useEffect(() => {
    void loadTab(tab, query, userStatusFilter, page);
  }, [loadTab, tab, userStatusFilter, page]);

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    setPage(1);
    void loadTab(tab, query, userStatusFilter, 1);
  };

  const handleConfirmStatusChange = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!modalTarget) return;
    setModalError(null);
    try {
      const res = await adminApi.updateUserStatus(modalTarget.user.id, modalTarget.targetStatus, reason);
      setModalTarget(null);
      setReason('');
      setBanner({ kind: 'success', text: res.message });
      await loadTab(tab, query, userStatusFilter, page);
    } catch (err) {
      setModalError(err instanceof ApiClientError ? err.message : 'Status update failed.');
    }
  };

  return (
    <div className="stack">
      <div className="page-header">
        <div>
          <h1 className="page-title">Platform Administration</h1>
          <p className="page-subtitle">Inspect users, organizations, campaigns, and immutable UTC audit logs.</p>
        </div>
      </div>

      {banner && <AlertBanner kind={banner.kind} message={banner.text} testId="admin-banner" />}

      <div className="tabs" role="tablist">
        {(['users', 'organizations', 'campaigns', 'audit'] as const).map((t) => (
          <button
            key={t}
            type="button"
            className={`tab-btn${tab === t ? ' active' : ''}`}
            onClick={() => {
              setTab(t);
              setPage(1);
              setQuery('');
            }}
            data-testid={`admin-tab-${t}`}
          >
            {t === 'users' ? 'Users' : t === 'organizations' ? 'Organizations' : t === 'campaigns' ? 'Campaigns' : 'Audit Logs'}
          </button>
        ))}
      </div>

      <section className="card">
        <form className="row" onSubmit={handleSearch}>
          <input
            aria-label="Admin search filter"
            placeholder={tab === 'audit' ? 'Filter by action (e.g. USER_SUSPEND)...' : 'Search keyword (max 100 chars)...'}
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            style={{ flex: 1, minWidth: 200, padding: '0.45rem 0.65rem', border: '1px solid var(--border-strong)', borderRadius: '6px' }}
            data-testid="admin-search-input"
          />
          {tab === 'users' && (
            <select
              aria-label="Filter users by status"
              value={userStatusFilter}
              onChange={(e) => {
                setUserStatusFilter(e.target.value as UserStatus | '');
                setPage(1);
              }}
              style={{ padding: '0.45rem 0.65rem', border: '1px solid var(--border-strong)', borderRadius: '6px' }}
            >
              <option value="">All Statuses</option>
              <option value="ACTIVE">Active</option>
              <option value="PENDING_VERIFICATION">Pending Verification</option>
              <option value="SUSPENDED">Suspended</option>
            </select>
          )}
          <button type="submit" className="btn btn-primary btn-sm">
            Apply Filter
          </button>
        </form>
      </section>

      {tab === 'users' && usersPage && (
        <section className="card stack">
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Display Name</th>
                  <th>Email</th>
                  <th>Role</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {usersPage.items.map((u) => (
                  <tr key={u.id} data-testid={`admin-user-${u.email}`}>
                    <td>{u.displayName}</td>
                    <td>{u.email}</td>
                    <td>
                      <StatusBadge value={u.platformRole} />
                    </td>
                    <td>
                      <StatusBadge value={u.status} />
                    </td>
                    <td>
                      {u.status === 'SUSPENDED' ? (
                        <button
                          type="button"
                          className="btn btn-primary btn-sm"
                          onClick={() => {
                            setModalTarget({ user: u, targetStatus: 'ACTIVE' });
                            setReason('');
                            setModalError(null);
                          }}
                        >
                          Reactivate
                        </button>
                      ) : (
                        <button
                          type="button"
                          className="btn btn-danger btn-sm"
                          onClick={() => {
                            setModalTarget({ user: u, targetStatus: 'SUSPENDED' });
                            setReason('');
                            setModalError(null);
                          }}
                        >
                          Suspend
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <Pagination page={usersPage.page} totalPages={usersPage.totalPages} totalItems={usersPage.totalItems} onPageChange={setPage} />
        </section>
      )}

      {tab === 'organizations' && orgsPage && (
        <section className="card stack">
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Organization</th>
                  <th>Description</th>
                  <th>Members</th>
                  <th>Created (UTC)</th>
                </tr>
              </thead>
              <tbody>
                {orgsPage.items.map((o) => (
                  <tr key={o.id}>
                    <td>{o.name}</td>
                    <td>{o.description || '—'}</td>
                    <td>{o.memberCount}</td>
                    <td>{o.createdAt}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <Pagination page={orgsPage.page} totalPages={orgsPage.totalPages} totalItems={orgsPage.totalItems} onPageChange={setPage} />
        </section>
      )}

      {tab === 'campaigns' && campsPage && (
        <section className="card stack">
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Campaign</th>
                  <th>Organization</th>
                  <th>Effective Status</th>
                  <th>Visibility</th>
                  <th>Window (UTC)</th>
                </tr>
              </thead>
              <tbody>
                {campsPage.items.map((c) => (
                  <tr key={c.id}>
                    <td>{c.title}</td>
                    <td>{c.organizationName}</td>
                    <td>
                      <StatusBadge value={c.effectiveStatus} />
                    </td>
                    <td>
                      <StatusBadge value={c.resultVisibility} />
                    </td>
                    <td>
                      {c.startAt} &rarr; {c.endAt}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <Pagination page={campsPage.page} totalPages={campsPage.totalPages} totalItems={campsPage.totalItems} onPageChange={setPage} />
        </section>
      )}

      {tab === 'audit' && auditPage && (
        <section className="card stack">
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Timestamp (UTC)</th>
                  <th>Action</th>
                  <th>Target</th>
                  <th>Outcome</th>
                  <th>Reason</th>
                </tr>
              </thead>
              <tbody>
                {auditPage.items.map((log) => (
                  <tr key={log.id}>
                    <td>{log.createdAt}</td>
                    <td>
                      <strong>{log.action}</strong>
                    </td>
                    <td>
                      {log.targetType} ({log.targetId.slice(0, 8)}...)
                    </td>
                    <td>{log.outcome}</td>
                    <td>{log.reason || '—'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <Pagination page={auditPage.page} totalPages={auditPage.totalPages} totalItems={auditPage.totalItems} onPageChange={setPage} />
        </section>
      )}

      {modalTarget && (
        <div className="modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="status-modal-title">
          <div className="modal-card stack">
            <h2 id="status-modal-title" style={{ margin: 0, fontSize: '1.2rem' }}>
              {modalTarget.targetStatus === 'SUSPENDED' ? 'Suspend Account' : 'Reactivate Account'}
            </h2>
            <p className="help-text" style={{ margin: 0 }}>
              Target: <strong>{modalTarget.user.email}</strong>
            </p>
            {modalError && <AlertBanner kind="error" message={modalError} testId="admin-modal-error" />}
            <form className="stack" onSubmit={(e) => void handleConfirmStatusChange(e)}>
              <div className="form-field">
                <label htmlFor="admin-reason">Mandatory Reason (10–500 characters)</label>
                <textarea
                  id="admin-reason"
                  rows={3}
                  value={reason}
                  onChange={(e) => setReason(e.target.value)}
                  data-testid="admin-reason-input"
                  required
                />
              </div>
              <div className="row">
                <button type="submit" className="btn btn-primary btn-sm" data-testid="admin-confirm-status-btn">
                  Confirm {modalTarget.targetStatus}
                </button>
                <button type="button" className="btn btn-sm" onClick={() => setModalTarget(null)}>
                  Cancel
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
