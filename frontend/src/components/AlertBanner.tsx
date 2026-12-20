interface AlertBannerProps {
  kind: 'success' | 'error' | 'info';
  message: string;
  testId?: string;
}

export function AlertBanner({ kind, message, testId }: AlertBannerProps) {
  return (
    <div
      className={`alert alert-${kind}`}
      role={kind === 'error' ? 'alert' : 'status'}
      data-testid={testId}
    >
      {message}
    </div>
  );
}
