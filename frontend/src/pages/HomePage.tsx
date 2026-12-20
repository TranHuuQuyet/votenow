import React, { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ApiClientError } from '../api/client';
import { publicApi } from '../api/publicApi';
import type { CampaignStatus, PageResponse, PublicCampaignSummary } from '../api/types';
import { AlertBanner } from '../components/AlertBanner';
import { HealthBadge } from '../components/HealthBadge';
import { Pagination } from '../components/Pagination';
import { StatusBadge } from '../components/StatusBadge';

export function HomePage() {
  const [query, setQuery] = useState('');
  const [status, setStatus] = useState<CampaignStatus | ''>('');
  const [page, setPage] = useState(1);
  const [data, setData] = useState<PageResponse<PublicCampaignSummary> | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  const loadCampaigns = useCallback(async (qVal: string, statusVal: CampaignStatus | '', pageVal: number) => {
    setLoading(true);
    setError(null);
    try {
      const res = await publicApi.listCampaigns({ q: qVal, status: statusVal, page: pageVal, size: 12 });
      setData(res);
    } catch (err) {
      setError(err instanceof ApiClientError ? err.message : 'Unable to load campaigns.');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadCampaigns(query, status, page);
  }, [loadCampaigns, status, page]);

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    setPage(1);
    void loadCampaigns(query, status, 1);
  };

  return (
    <div className="stack">
      <div className="page-header">
        <div>
          <h1 className="page-title">Explore VoteNow Contests</h1>
          <p className="page-subtitle">Create. Compete. Vote. — Discover active and upcoming campaigns.</p>
        </div>
        <HealthBadge />
      </div>

      <section className="card">
        <form className="row" onSubmit={handleSearch}>
          <input
            aria-label="Search campaigns"
            placeholder="Search by campaign title or organization..."
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            style={{ flex: 1, minWidth: 200, padding: '0.5rem 0.7rem', border: '1px solid var(--border-strong)', borderRadius: '6px' }}
            data-testid="explore-search-input"
          />
          <select
            aria-label="Filter by campaign status"
            value={status}
            onChange={(e) => {
              setStatus(e.target.value as CampaignStatus | '');
              setPage(1);
            }}
            style={{ padding: '0.5rem 0.7rem', border: '1px solid var(--border-strong)', borderRadius: '6px' }}
            data-testid="explore-status-filter"
          >
            <option value="">All Public Statuses</option>
            <option value="ACTIVE">Active</option>
            <option value="SCHEDULED">Scheduled</option>
            <option value="PAUSED">Paused</option>
            <option value="ENDED">Ended</option>
            <option value="ARCHIVED">Archived</option>
          </select>
          <button type="submit" className="btn btn-primary" data-testid="explore-search-btn">
            Search
          </button>
        </form>
      </section>

      {error && <AlertBanner kind="error" message={error} />}

      {loading ? (
        <p>Loading campaigns...</p>
      ) : !data || data.items.length === 0 ? (
        <section className="card">
          <p className="help-text">No public campaigns match your filter right now.</p>
        </section>
      ) : (
        <>
          <div className="grid grid-2" data-testid="campaign-grid">
            {data.items.map((c) => (
              <article key={c.id} className="card stack" data-testid={`campaign-card-${c.slug}`}>
                <div className="row-between">
                  <span className="help-text">{c.organizationName}</span>
                  <div className="row">
                    <StatusBadge value={c.effectiveStatus} />
                    <StatusBadge value={c.resultVisibility} />
                  </div>
                </div>
                <h2 style={{ margin: 0, fontSize: '1.2rem' }}>{c.title}</h2>
                {c.description && <p style={{ margin: 0, color: 'var(--text-secondary)' }}>{c.description}</p>}
                <div className="help-text">
                  Window (UTC): {new Date(c.startAt).toISOString()} &rarr; {new Date(c.endAt).toISOString()}
                </div>
                <div>
                  <Link to={`/campaigns/${c.id}`} className="btn btn-primary btn-sm" data-testid={`open-campaign-${c.slug}`}>
                    View Entries &amp; Vote
                  </Link>
                </div>
              </article>
            ))}
          </div>
          <Pagination page={data.page} totalPages={data.totalPages} totalItems={data.totalItems} onPageChange={setPage} />
        </>
      )}
    </div>
  );
}
