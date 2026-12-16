import React, { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ApiClientError } from '../api/client';
import { publicApi } from '../api/publicApi';
import type { LeaderboardResponse, PublicCampaignDetail, PublicEntryResponse } from '../api/types';
import { AlertBanner } from '../components/AlertBanner';
import { StatusBadge } from '../components/StatusBadge';
import { useAuth } from '../context/AuthContext';

export function CampaignDetailPage() {
  const { campaignId } = useParams<{ campaignId: string }>();
  const { user } = useAuth();

  const [campaign, setCampaign] = useState<PublicCampaignDetail | null>(null);
  const [entries, setEntries] = useState<PublicEntryResponse[]>([]);
  const [leaderboard, setLeaderboard] = useState<LeaderboardResponse | null>(null);
  const [leaderboardNotice, setLeaderboardNotice] = useState<string | null>(null);

  const [categoryId, setCategoryId] = useState('');
  const [search, setSearch] = useState('');
  const [feedback, setFeedback] = useState<{ kind: 'success' | 'error'; text: string } | null>(null);
  const [votingEntryId, setVotingEntryId] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const loadAll = useCallback(
    async (catId: string, q: string) => {
      if (!campaignId) return;
      setError(null);
      try {
        const [camp, entryPage] = await Promise.all([
          publicApi.getCampaign(campaignId),
          publicApi.listEntries(campaignId, { categoryId: catId || undefined, q: q || undefined, page: 1, size: 50 }),
        ]);
        setCampaign(camp);
        setEntries(entryPage.items);

        try {
          const lb = await publicApi.getLeaderboard(campaignId, { categoryId: catId || undefined, page: 1, size: 50 });
          setLeaderboard(lb);
          setLeaderboardNotice(null);
        } catch (lbErr) {
          setLeaderboard(null);
          setLeaderboardNotice(lbErr instanceof ApiClientError ? lbErr.message : 'Leaderboard is not available.');
        }
      } catch (err) {
        setError(err instanceof ApiClientError ? err.message : 'Unable to load campaign.');
      }
    },
    [campaignId]
  );

  useEffect(() => {
    void loadAll(categoryId, search);
  }, [loadAll, categoryId]);

  const handleVote = async (entryId: string) => {
    setFeedback(null);
    setVotingEntryId(entryId);
    try {
      await publicApi.castVote(entryId);
      setFeedback({ kind: 'success', text: 'Vote recorded successfully! Votes are immutable in MVP.' });
      await loadAll(categoryId, search);
    } catch (err) {
      setFeedback({
        kind: 'error',
        text: err instanceof ApiClientError ? err.message : 'Could not cast vote.',
      });
    } finally {
      setVotingEntryId(null);
    }
  };

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    void loadAll(categoryId, search);
  };

  if (error) {
    return (
      <div className="stack">
        <AlertBanner kind="error" message={error} />
        <Link to="/" className="btn btn-sm">
          Back to Explore
        </Link>
      </div>
    );
  }

  if (!campaign) {
    return <p>Loading campaign...</p>;
  }

  const canVoteNow = campaign.effectiveStatus === 'ACTIVE';

  return (
    <div className="stack">
      <Link to="/" className="help-text">
        &larr; Back to all campaigns
      </Link>

      <section className="card stack">
        <div className="row-between">
          <span className="help-text">{campaign.organizationName}</span>
          <div className="row">
            <StatusBadge value={campaign.effectiveStatus} testId="campaign-effective-status" />
            <StatusBadge value={campaign.resultVisibility} testId="campaign-visibility" />
          </div>
        </div>
        <h1 className="page-title">{campaign.title}</h1>
        {campaign.description && <p style={{ margin: 0 }}>{campaign.description}</p>}
        <p className="help-text" style={{ margin: 0 }}>
          Voting Window (UTC): <strong>{campaign.startAt}</strong> to <strong>{campaign.endAt}</strong>
        </p>
      </section>

      {feedback && <AlertBanner kind={feedback.kind} message={feedback.text} testId="vote-feedback" />}

      <section className="card stack">
        <div className="row-between">
          <h2 style={{ margin: 0, fontSize: '1.2rem' }}>Published Entries</h2>
          <form className="row" onSubmit={handleSearchSubmit}>
            <select
              aria-label="Filter entries by category"
              value={categoryId}
              onChange={(e) => setCategoryId(e.target.value)}
              style={{ padding: '0.45rem 0.65rem', border: '1px solid var(--border-strong)', borderRadius: '6px' }}
              data-testid="entry-category-filter"
            >
              <option value="">All Categories</option>
              {campaign.categories.map((cat) => (
                <option key={cat.id} value={cat.id}>
                  {cat.name}
                </option>
              ))}
            </select>
            <input
              aria-label="Search entries"
              placeholder="Search entries..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              style={{ padding: '0.45rem 0.65rem', border: '1px solid var(--border-strong)', borderRadius: '6px' }}
              data-testid="entry-search-input"
            />
            <button type="submit" className="btn btn-sm">
              Filter
            </button>
          </form>
        </div>

        {entries.length === 0 ? (
          <p className="help-text">No published entries found for this filter.</p>
        ) : (
          <div className="grid grid-3">
            {entries.map((entry) => (
              <article key={entry.id} className="card stack" data-testid={`entry-card-${entry.slug}`}>
                <div className="row-between">
                  <strong>{entry.title}</strong>
                  {entry.categoryName && <span className="badge badge-info">{entry.categoryName}</span>}
                </div>
                {entry.description && <p style={{ margin: 0, color: 'var(--text-secondary)' }}>{entry.description}</p>}
                {entry.mediaUrl && (
                  <a href={entry.mediaUrl} target="_blank" rel="noreferrer" className="help-text">
                    View Attachment (HTTPS)
                  </a>
                )}
                <div style={{ marginTop: 'auto' }}>
                  {!user ? (
                    <Link to="/login" className="btn btn-sm">
                      Sign in to Vote
                    </Link>
                  ) : entry.votedByCurrentUser ? (
                    <span className="badge badge-success" data-testid={`voted-badge-${entry.slug}`}>
                      Voted
                    </span>
                  ) : (
                    <button
                      type="button"
                      className="btn btn-primary btn-sm"
                      disabled={!canVoteNow || votingEntryId === entry.id}
                      onClick={() => void handleVote(entry.id)}
                      data-testid={`vote-btn-${entry.slug}`}
                    >
                      {votingEntryId === entry.id ? 'Submitting...' : canVoteNow ? 'Vote' : `Voting ${campaign.effectiveStatus}`}
                    </button>
                  )}
                </div>
              </article>
            ))}
          </div>
        )}
      </section>

      <section className="card stack" data-testid="leaderboard-section">
        <div className="row-between">
          <h2 style={{ margin: 0, fontSize: '1.2rem' }}>Leaderboard</h2>
          {leaderboard && <span className="help-text">Snapshot (UTC): {leaderboard.snapshotAtUtc}</span>}
        </div>

        {leaderboardNotice ? (
          <AlertBanner kind="info" message={leaderboardNotice} testId="leaderboard-notice" />
        ) : !leaderboard || leaderboard.items.length === 0 ? (
          <p className="help-text">No ranked entries yet.</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Rank</th>
                  <th>Entry</th>
                  <th>Category</th>
                  <th>Votes</th>
                </tr>
              </thead>
              <tbody>
                {leaderboard.items.map((row) => (
                  <tr key={row.entryId} data-testid={`leaderboard-row-${row.slug}`}>
                    <td>#{row.rank}</td>
                    <td>{row.title}</td>
                    <td>{row.categoryName || '—'}</td>
                    <td>
                      <strong>{row.voteCount}</strong>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}
