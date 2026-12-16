import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { authApi } from '../api/authApi';
import { ApiClientError, MAILPIT_URL } from '../api/client';
import { AlertBanner } from '../components/AlertBanner';

export function RegisterPage() {
  const [email, setEmail] = useState('');
  const [displayName, setDisplayName] = useState('');
  const [password, setPassword] = useState('');
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [submitting, setSubmitting] = useState(false);

  const [resendEmail, setResendEmail] = useState('');
  const [resendMessage, setResendMessage] = useState<string | null>(null);

  const handleRegister = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setMessage(null);
    setFieldErrors({});
    setSubmitting(true);
    try {
      const res = await authApi.register({
        email,
        password,
        displayName: displayName.trim() ? displayName : undefined,
      });
      setMessage(res.message);
      setResendEmail(email);
    } catch (err) {
      if (err instanceof ApiClientError) {
        setError(err.message);
        setFieldErrors(err.fieldErrors);
      } else {
        setError('Registration failed.');
      }
    } finally {
      setSubmitting(false);
    }
  };

  const handleResend = async (e: React.FormEvent) => {
    e.preventDefault();
    setResendMessage(null);
    setError(null);
    try {
      const res = await authApi.resendVerification(resendEmail);
      setResendMessage(res.message);
    } catch (err) {
      if (err instanceof ApiClientError) {
        setError(err.message);
      }
    }
  };

  return (
    <div className="auth-box stack">
      <section className="card stack">
        <div>
          <h1 className="page-title">Create Account</h1>
          <p className="page-subtitle">Register with any email address and verify via local Mailpit inbox.</p>
        </div>

        {error && <AlertBanner kind="error" message={error} testId="register-error" />}
        {message && (
          <div className="stack">
            <AlertBanner kind="success" message={message} testId="register-success" />
            <p className="help-text">
              Local Dev Inbox:{' '}
              <a href={MAILPIT_URL} target="_blank" rel="noreferrer">
                Open Mailpit ({MAILPIT_URL})
              </a>{' '}
              to view your verification link.
            </p>
          </div>
        )}

        <form className="stack" onSubmit={(e) => void handleRegister(e)} noValidate>
          <div className="form-field">
            <label htmlFor="reg-email">Email</label>
            <input
              id="reg-email"
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              data-testid="register-email-input"
              required
            />
            {fieldErrors.email && <span className="field-error">{fieldErrors.email}</span>}
          </div>

          <div className="form-field">
            <label htmlFor="reg-display-name">Display Name (optional, 2–100 chars)</label>
            <input
              id="reg-display-name"
              type="text"
              value={displayName}
              onChange={(e) => setDisplayName(e.target.value)}
              data-testid="register-displayname-input"
            />
            {fieldErrors.displayName && <span className="field-error">{fieldErrors.displayName}</span>}
          </div>

          <div className="form-field">
            <label htmlFor="reg-password">Password (8–64 characters)</label>
            <input
              id="reg-password"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              data-testid="register-password-input"
              required
            />
            {fieldErrors.password && <span className="field-error">{fieldErrors.password}</span>}
          </div>

          <button type="submit" className="btn btn-primary" disabled={submitting} data-testid="register-submit-btn">
            {submitting ? 'Submitting...' : 'Register'}
          </button>
        </form>

        <p className="help-text">
          Already verified? <Link to="/login">Sign in</Link>
        </p>
      </section>

      <section className="card stack">
        <strong>Resend Verification Email</strong>
        {resendMessage && <AlertBanner kind="info" message={resendMessage} testId="resend-success" />}
        <form className="row" onSubmit={(e) => void handleResend(e)}>
          <input
            aria-label="Email for verification resend"
            type="email"
            placeholder="you@example.com"
            value={resendEmail}
            onChange={(e) => setResendEmail(e.target.value)}
            style={{ flex: 1, minWidth: 180, padding: '0.45rem 0.65rem', border: '1px solid var(--border-strong)', borderRadius: '6px' }}
            data-testid="resend-email-input"
            required
          />
          <button type="submit" className="btn btn-sm" data-testid="resend-submit-btn">
            Resend Link
          </button>
        </form>
      </section>
    </div>
  );
}
