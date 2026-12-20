interface StatusBadgeProps {
  value: string;
  testId?: string;
}

const STYLE_MAP: Record<string, { cls: string; label: string }> = {
  ACTIVE: { cls: 'badge-success', label: 'Active' },
  UP: { cls: 'badge-success', label: 'Healthy (UP)' },
  PUBLISHED: { cls: 'badge-success', label: 'Published' },
  LIVE: { cls: 'badge-info', label: 'Live Results' },
  SCHEDULED: { cls: 'badge-info', label: 'Scheduled' },
  AFTER_END: { cls: 'badge-warning', label: 'Results After End' },
  PAUSED: { cls: 'badge-warning', label: 'Paused' },
  PENDING_VERIFICATION: { cls: 'badge-warning', label: 'Pending Verification' },
  DRAFT: { cls: 'badge-neutral', label: 'Draft' },
  UNPUBLISHED: { cls: 'badge-neutral', label: 'Unpublished' },
  ENDED: { cls: 'badge-neutral', label: 'Ended' },
  ARCHIVED: { cls: 'badge-neutral', label: 'Archived' },
  HIDDEN: { cls: 'badge-neutral', label: 'Hidden Results' },
  SUSPENDED: { cls: 'badge-danger', label: 'Suspended' },
  DEGRADED: { cls: 'badge-danger', label: 'Degraded' },
  DOWN: { cls: 'badge-danger', label: 'Down' },
  ADMIN: { cls: 'badge-danger', label: 'Platform Admin' },
  OWNER: { cls: 'badge-info', label: 'Owner' },
  ORGANIZER: { cls: 'badge-warning', label: 'Organizer' },
  USER: { cls: 'badge-neutral', label: 'Voter' },
};

export function StatusBadge({ value, testId }: StatusBadgeProps) {
  const entry = STYLE_MAP[value] || { cls: 'badge-neutral', label: value };
  return (
    <span className={`badge ${entry.cls}`} data-testid={testId}>
      {entry.label}
    </span>
  );
}
