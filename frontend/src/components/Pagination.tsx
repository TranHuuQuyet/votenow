interface PaginationProps {
  page: number;
  totalPages: number;
  totalItems: number;
  onPageChange: (next: number) => void;
}

export function Pagination({ page, totalPages, totalItems, onPageChange }: PaginationProps) {
  if (totalPages <= 1) {
    return <p className="help-text">Showing {totalItems} total item(s)</p>;
  }
  return (
    <nav className="row-between" aria-label="Pagination">
      <span className="help-text">
        Page {page} of {totalPages} ({totalItems} total)
      </span>
      <div className="row">
        <button
          type="button"
          className="btn btn-sm"
          disabled={page <= 1}
          onClick={() => onPageChange(page - 1)}
        >
          Previous
        </button>
        <button
          type="button"
          className="btn btn-sm"
          disabled={page >= totalPages}
          onClick={() => onPageChange(page + 1)}
        >
          Next
        </button>
      </div>
    </nav>
  );
}
