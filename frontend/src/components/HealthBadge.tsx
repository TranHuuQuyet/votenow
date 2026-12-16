import { useCallback, useEffect, useState } from 'react';
import { healthApi } from '../api/healthApi';
import type { HealthResponse } from '../api/types';
import { StatusBadge } from './StatusBadge';

export function HealthBadge() {
  const [health, setHealth] = useState<HealthResponse | null>(null);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async () => {
    try {
      const res = await healthApi.check();
      setHealth(res);
      setError(null);
    } catch {
      setHealth(null);
      setError('Backend unreachable');
    }
  }, []);

  useEffect(() => {
    void load();
  }, [load]);

  return (
    <div className="row" data-testid="health-badge">
      {health ? (
        <>
          <StatusBadge value={health.status} testId="health-status" />
          <span className="help-text">
            DB: <strong>{health.database}</strong>
          </span>
        </>
      ) : (
        <StatusBadge value={error ? 'DOWN' : 'DEGRADED'} testId="health-status" />
      )}
      <button type="button" className="btn btn-sm" onClick={() => void load()} data-testid="health-refresh-btn">
        Refresh Health
      </button>
    </div>
  );
}
