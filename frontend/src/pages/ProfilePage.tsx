import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { authApi } from '../api/authApi';
import { ApiClientError } from '../api/client';
import { AlertBanner } from '../components/AlertBanner';
import { StatusBadge } from '../components/StatusBadge';
import { useAuth } from '../context/AuthContext';

export function ProfilePage() {
  const { user, refreshUser } = useAuth();
  const [displayName, setDisplayName] = useState(user?.displayName || '');
  const [profileMsg, setProfileMsg] = useState<string | null>(null);
  const [profileErr, setProfileErr] = useState<string | null>(null);
  const [profileFieldErrors, setProfileFieldErrors] = useState<Record<string, string>>({});

  const [currentPassword, setCurrentPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [pwdMsg, setPwdMsg] = useState<string | null>(null);
  const [pwdErr, setPwdErr] = useState<string | null>(null);
  const [pwdFieldErrors, setPwdFieldErrors] = useState<Record<string, string>>({});

  if (!user) return null;

  const handleUpdateProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    setProfileMsg(null);
    setProfileErr(null);
    setProfileFieldErrors({});
    try {
      await authApi.updateProfile(displayName);
      await refreshUser();
      setProfileMsg('Display name updated successfully.');
    } catch (err) {
      if (err instanceof ApiClientError) {
        setProfileErr(err.message);
        setProfileFieldErrors(err.fieldErrors);
      } else {
        setProfileErr('Failed to update profile.');
      }
    }
  };

  const handleChangePassword = async (e: React.FormEvent) => {
    e.preventDefault();
    setPwdMsg(null);
    setPwdErr(null);
    setPwdFieldErrors({});
    try {
      const res = await authApi.changePassword({ currentPassword, newPassword });
      setPwdMsg(res.message);
      setCurrentPassword('');
      setNewPassword('');
    } catch (err) {
      if (err instanceof ApiClientError) {
        setPwdErr(err.message);
        setPwdFieldErrors(err.fieldErrors);
      } else {
        setPwdErr('Failed to change password.');
      }
    }
  };

  return (
    <div className="stack">
      <div className="page-header">
        <div>
          <h1 className="page-title">My Profile</h1>
          <p className="page-subtitle">Manage your display name, password, and organization roles.</p>
        </div>
      </div>

      <section className="card stack">
        <div className="row-between">
          <div>
            <strong>{user.displayName}</strong>
            <div className="help-text" data-testid="profile-email">
              {user.email}
            </div>
          </div>
          <div className="row">
            <StatusBadge value={user.platformRole} testId="profile-role" />
            <StatusBadge value={user.status} testId="profile-status" />
          </div>
        </div>

        <div>
          <strong>Organization Memberships</strong>
          {user.memberships.length === 0 ? (
            <p className="help-text">
              Not a member of any organization yet. <Link to="/organizations">Create an organization</Link>.
            </p>
          ) : (
            <ul>
              {user.memberships.map((m) => (
                <li key={m.organizationId}>
                  <Link to={`/organizations/${m.organizationId}`}>{m.organizationName}</Link> —{' '}
                  <StatusBadge value={m.role} />
                </li>
              ))}
            </ul>
          )}
        </div>
      </section>

      <div className="grid grid-2">
        <section className="card stack">
          <h2 style={{ margin: 0, fontSize: '1.15rem' }}>Update Display Name</h2>
          {profileMsg && <AlertBanner kind="success" message={profileMsg} testId="profile-update-success" />}
          {profileErr && <AlertBanner kind="error" message={profileErr} testId="profile-update-error" />}
          <form className="stack" onSubmit={(e) => void handleUpdateProfile(e)}>
            <div className="form-field">
              <label htmlFor="profile-display-name">Display Name (2–100 chars)</label>
              <input
                id="profile-display-name"
                value={displayName}
                onChange={(e) => setDisplayName(e.target.value)}
                data-testid="profile-displayname-input"
              />
              {profileFieldErrors.displayName && <span className="field-error">{profileFieldErrors.displayName}</span>}
            </div>
            <button type="submit" className="btn btn-primary" data-testid="profile-save-btn">
              Save Display Name
            </button>
          </form>
        </section>

        <section className="card stack">
          <h2 style={{ margin: 0, fontSize: '1.15rem' }}>Change Password</h2>
          {pwdMsg && <AlertBanner kind="success" message={pwdMsg} testId="password-change-success" />}
          {pwdErr && <AlertBanner kind="error" message={pwdErr} testId="password-change-error" />}
          <form className="stack" onSubmit={(e) => void handleChangePassword(e)}>
            <div className="form-field">
              <label htmlFor="current-password">Current Password</label>
              <input
                id="current-password"
                type="password"
                value={currentPassword}
                onChange={(e) => setCurrentPassword(e.target.value)}
                data-testid="current-password-input"
              />
              {pwdFieldErrors.currentPassword && <span className="field-error">{pwdFieldErrors.currentPassword}</span>}
            </div>
            <div className="form-field">
              <label htmlFor="new-password">New Password (8–64 chars, must differ from current)</label>
              <input
                id="new-password"
                type="password"
                value={newPassword}
                onChange={(e) => setNewPassword(e.target.value)}
                data-testid="new-password-input"
              />
              {pwdFieldErrors.newPassword && <span className="field-error">{pwdFieldErrors.newPassword}</span>}
            </div>
            <button type="submit" className="btn btn-primary" data-testid="password-change-btn">
              Update Password
            </button>
          </form>
        </section>
      </div>
    </div>
  );
}
