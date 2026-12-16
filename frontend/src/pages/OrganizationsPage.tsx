import React, { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ApiClientError } from '../api/client';
import { orgApi } from '../api/orgApi';
import type { OrganizationResponse } from '../api/types';
import { AlertBanner } from '../components/AlertBanner';
import { StatusBadge } from '../components/StatusBadge';
import { useAuth } from '../context/AuthContext';

export function OrganizationsPage() {
  const { refreshUser } = useAuth();
  const [orgs, setOrgs] = useState<OrganizationResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [createErr, setCreateErr] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [creating, setCreating] = useState(false);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const list = await orgApi.listMy();
      setOrgs(list);
    } catch (err) {
      setError(err instanceof ApiClientError ? err.message : 'Unable to load organizations.');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void load();
  }, [load]);

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    setCreateErr(null);
    setFieldErrors({});
    setCreating(true);
    try {
      await orgApi.create({ name, description: description.trim() ? description : undefined });
      setName('');
      setDescription('');
      await Promise.all([load(), refreshUser()]);
    } catch (err) {
      if (err instanceof ApiClientError) {
        setCreateErr(err.message);
        setFieldErrors(err.fieldErrors);
      } else {
        setCreateErr('Could not create organization.');
      }
    } finally {
      setCreating(false);
    }
  };

  return (
    <div className="stack">
      <div className="page-header">
        <div>
          <h1 className="page-title">My Organizations</h1>
          <p className="page-subtitle">Manage your organizations, team roles, and voting campaigns.</p>
        </div>
      </div>

      {error && <AlertBanner kind="error" message={error} />}

      <section className="card stack">
        <h2 style={{ margin: 0, fontSize: '1.15rem' }}>Create New Organization</h2>
        {createErr && <AlertBanner kind="error" message={createErr} testId="org-create-error" />}
        <form className="grid grid-2" onSubmit={(e) => void handleCreate(e)}>
          <div className="form-field">
            <label htmlFor="org-name">Organization Name (2–100 chars)</label>
            <input
              id="org-name"
              value={name}
              onChange={(e) => setName(e.target.value)}
              data-testid="org-name-input"
              required
            />
            {fieldErrors.name && <span className="field-error">{fieldErrors.name}</span>}
          </div>
          <div className="form-field">
            <label htmlFor="org-desc">Description (optional, max 1000 chars)</label>
            <input
              id="org-desc"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              data-testid="org-desc-input"
            />
            {fieldErrors.description && <span className="field-error">{fieldErrors.description}</span>}
          </div>
          <div>
            <button type="submit" className="btn btn-primary" disabled={creating} data-testid="org-create-btn">
              {creating ? 'Creating...' : 'Create Organization (Become Owner)'}
            </button>
          </div>
        </form>
      </section>

      {loading ? (
        <p>Loading organizations...</p>
      ) : orgs.length === 0 ? (
        <section className="card">
          <p className="help-text">You do not belong to any organization yet. Create one above to get started.</p>
        </section>
      ) : (
        <div className="grid grid-2">
          {orgs.map((org) => (
            <article key={org.id} className="card stack" data-testid={`org-card-${org.id}`}>
              <div className="row-between">
                <h2 style={{ margin: 0, fontSize: '1.2rem' }}>{org.name}</h2>
                <StatusBadge value={org.currentUserRole} />
              </div>
              {org.description && <p style={{ margin: 0, color: 'var(--text-secondary)' }}>{org.description}</p>}
              <div className="row-between">
                <span className="help-text">{org.memberCount} member(s)</span>
                <Link to={`/organizations/${org.id}`} className="btn btn-primary btn-sm" data-testid={`open-org-${org.id}`}>
                  Open Workspace
                </Link>
              </div>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
