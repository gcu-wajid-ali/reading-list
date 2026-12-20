'use client';

import { useState, type FormEvent } from 'react';
import { ApiError } from '@/lib/api';
import { STATUSES, STATUS_LABELS, type Book, type BookInput, type BookStatus } from '@/lib/types';

interface Props {
  editing: Book | null;
  onSubmit: (input: BookInput) => Promise<void>;
  onCancel: () => void;
}

function initial(book: Book | null): BookInput {
  return {
    title: book?.title ?? '',
    author: book?.author ?? '',
    status: book?.status ?? 'TO_READ',
    rating: book?.rating ?? null,
    notes: book?.notes ?? '',
  };
}

export function BookForm({ editing, onSubmit, onCancel }: Props) {
  const [form, setForm] = useState<BookInput>(() => initial(editing));
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});

  function setStatus(status: BookStatus) {
    // A rating only makes sense once the book is finished.
    setForm((current) => ({ ...current, status, rating: status === 'FINISHED' ? current.rating : null }));
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    setMessage(null);
    setFieldErrors({});
    try {
      await onSubmit(form);
      if (!editing) setForm(initial(null));
    } catch (error) {
      if (error instanceof ApiError) {
        setMessage(error.message);
        setFieldErrors(error.fieldErrors);
      } else {
        setMessage('Something went wrong. Please try again.');
      }
    } finally {
      setBusy(false);
    }
  }

  return (
    <form className="card form" onSubmit={handleSubmit} aria-label={editing ? 'Edit book' : 'Add a book'}>
      <h2>{editing ? 'Edit book' : 'Add a book'}</h2>

      <label>
        Title
        <input
          value={form.title}
          onChange={(e) => setForm({ ...form, title: e.target.value })}
          placeholder="e.g. Refactoring"
          aria-invalid={Boolean(fieldErrors.title)}
        />
        {fieldErrors.title && <span className="field-error">{fieldErrors.title}</span>}
      </label>

      <label>
        Author
        <input
          value={form.author}
          onChange={(e) => setForm({ ...form, author: e.target.value })}
          placeholder="e.g. Martin Fowler"
          aria-invalid={Boolean(fieldErrors.author)}
        />
        {fieldErrors.author && <span className="field-error">{fieldErrors.author}</span>}
      </label>

      <div className="row">
        <label>
          Status
          <select value={form.status} onChange={(e) => setStatus(e.target.value as BookStatus)}>
            {STATUSES.map((status) => (
              <option key={status} value={status}>
                {STATUS_LABELS[status]}
              </option>
            ))}
          </select>
        </label>

        <label>
          Rating
          <select
            value={form.rating ?? ''}
            disabled={form.status !== 'FINISHED'}
            onChange={(e) => setForm({ ...form, rating: e.target.value ? Number(e.target.value) : null })}
          >
            <option value="">{form.status === 'FINISHED' ? 'Not rated' : 'Finish it first'}</option>
            {[1, 2, 3, 4, 5].map((n) => (
              <option key={n} value={n}>
                {'★'.repeat(n)}
              </option>
            ))}
          </select>
          {fieldErrors.rating && <span className="field-error">{fieldErrors.rating}</span>}
        </label>
      </div>

      <label>
        Notes
        <textarea
          rows={3}
          value={form.notes}
          onChange={(e) => setForm({ ...form, notes: e.target.value })}
          placeholder="Anything worth remembering"
        />
        {fieldErrors.notes && <span className="field-error">{fieldErrors.notes}</span>}
      </label>

      {message && (
        <p className="form-error" role="alert">
          {message}
        </p>
      )}

      <div className="actions">
        <button type="submit" className="primary" disabled={busy}>
          {busy ? 'Saving…' : editing ? 'Save changes' : 'Add book'}
        </button>
        {editing && (
          <button type="button" className="ghost" onClick={onCancel}>
            Cancel
          </button>
        )}
      </div>
    </form>
  );
}
