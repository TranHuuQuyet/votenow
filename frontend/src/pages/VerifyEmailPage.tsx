import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { authApi } from '../api/authApi';
import { ApiClientError } from '../api/client';
import { AlertBanner } from '../components/AlertBanner';

export function VerifyEmailPage() {
  const [searchParams] = useSearchParams();
  const token = searchParams.get('token') || '';
  const [status, setStatus] = useState<'loading' | 'success' | 'error'>('loading');
  const [message, setMessage] = useState('Verifying your email...');

  useEffect(() => {
    if (!token) {
      setStatus('error');
      setMessage('Missing verification token in URL.');
      return;
    }
    let cancelled = false;
    authApi
      .verifyEmail(token)
      .then((res) => {
        if (!cancelled) {
          setStatus('success');
          setMessage(res.message);
        }
      })
      .catch((err) => {
        if (!cancelled) {
          setStatus('error');
          setMessage(err instanceof ApiClientError ? err.message : 'Email verification failed.');
        }
      });
    return () => {
      cancelled = true;
    };
  }, [token]);

  return (
    <div className="auth-box card stack">
      <h1 className="page-title">Email Verification</h1>
      {status === 'loading' && <AlertBanner kind="info" message={message} />}
      {status === 'success' && <AlertBanner kind="success" message={message} testId="verify-success" />}
      {status === 'error' && <AlertBanner kind="error" message={message} testId="verify-error" />}
      <div className="row">
        <Link to="/login" className="btn btn-primary btn-sm">
          Go to Sign In
        </Link>
        <Link to="/register" className="btn btn-sm">
          Request New Link
        </Link>
      </div>
    </div>
  );
}
