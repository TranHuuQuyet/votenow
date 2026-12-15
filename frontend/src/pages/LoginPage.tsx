import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { authApi } from '../api/authApi';
import { ApiClientError } from '../api/client';
import { AlertBanner } from '../components/AlertBanner';
import { useAuth } from '../context/AuthContext';

const DEMO_ACCOUNTS = [
  { label: 'Admin', email: 'admin@votenow.local', password: 'Admin@123456', note: 'Platform Admin' },
  { label: 'Owner', email: 'owner@votenow.local', password: 'Owner@123456', note: 'CT Tech Club Owner' },
  { label: 'Organizer', email: 'organizer@votenow.local', password: 'Organizer@123456', note: 'CT Tech Club Organizer' },
  { label: 'Voter', email: 'voter@votenow.local', password: 'Voter@123456', note: 'Public Voter' },
] as const;

export function LoginPage() {
  const { loginWithToken } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setFieldErrors({});
    setSubmitting(true);
    try {
      const res = await authApi.login({ email, password });
      loginWithToken(res.accessToken, res.user);
      if (res.user.platformRole === 'ADMIN') {
        navigate('/admin');
      } else if (res.user.memberships.length > 0) {
        navigate('/organizations');
      } else {
        navigate('/');
      }
    } catch (err) {
      if (err instanceof ApiClientError) {
        setError(err.message);
        setFieldErrors(err.fieldErrors);
      } else {
        setError('Unable to sign in right now.');
      }
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-box stack">
      <section className="card stack">
        <div>
          <h1 className="page-title">Sign In to VoteNow</h1>
          <p className="page-subtitle">Authenticate to vote, manage organizations, or moderate the platform.</p>
        </div>

        {error && <AlertBanner kind="error" message={error} testId="login-error" />}

        <form className="stack" onSubmit={(e) => void handleSubmit(e)} noValidate>
          <div className="form-field">
            <label htmlFor="login-email">Email</label>
            <input
              id="login-email"
              type="email"
              autoComplete="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              data-testid="login-email-input"
              required
            />
            {fieldErrors.email && <span className="field-error">{fieldErrors.email}</span>}
          </div>

          <div className="form-field">
            <label htmlFor="login-password">Password</label>
            <input
              id="login-password"
              type="password"
              autoComplete="current-password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              data-testid="login-password-input"
              required
            />
            {fieldErrors.password && <span className="field-error">{fieldErrors.password}</span>}
          </div>

          <button type="submit" className="btn btn-primary" disabled={submitting} data-testid="login-submit-btn">
            {submitting ? 'Signing in...' : 'Sign In'}
          </button>
        </form>

        <p className="help-text">
          New to VoteNow? <Link to="/register">Create an account</Link>
        </p>
      </section>

      <section className="card stack" aria-label="Local demo accounts">
        <strong>Quick-Fill Local Demo Accounts (Dev Only)</strong>
        <p className="help-text">Click a role below to fill credentials seeded automatically on local startup:</p>
        <div className="grid grid-2">
          {DEMO_ACCOUNTS.map((acc) => (
            <button
              key={acc.label}
              type="button"
              className="btn btn-sm"
              onClick={() => {
                setEmail(acc.email);
                setPassword(acc.password);
                setError(null);
              }}
              data-testid={`demo-fill-${acc.label.toLowerCase()}`}
            >
              {acc.label} ({acc.note})
            </button>
          ))}
        </div>
      </section>
    </div>
  );
}
