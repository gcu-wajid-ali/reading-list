'use client';

import { useCallback, useEffect, useRef, useState } from 'react';
import { ApiError, createBook, deleteBook, getStats, listBooks, updateBook } from '@/lib/api';
import { STATUSES, STATUS_LABELS, type Book, type BookInput, type BookStats, type BookStatus } from '@/lib/types';
import { BookForm } from './BookForm';
import { StatsBar } from './StatsBar';

type Filter = 'ALL' | BookStatus;

const SEARCH_DEBOUNCE_MS = 250;

function toInput(book: Book, status: BookStatus): BookInput {
  return {
    title: book.title,
    author: book.author,
    status,
    rating: status === 'FINISHED' ? book.rating : null,
    notes: book.notes ?? '',
  };
}

export function BookShelf() {
  const [books, setBooks] = useState<Book[]>([]);
  const [stats, setStats] = useState<BookStats | null>(null);
  const [filter, setFilter] = useState<Filter>('ALL');
  const [search, setSearch] = useState('');
  const [debouncedSearch, setDebouncedSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [editing, setEditing] = useState<Book | null>(null);
  // Ignore responses from requests that have been superseded by a newer one.
  const latestRequest = useRef(0);

  useEffect(() => {
    const timer = setTimeout(() => setDebouncedSearch(search), SEARCH_DEBOUNCE_MS);
    return () => clearTimeout(timer);
  }, [search]);

  const load = useCallback(async () => {
    const requestId = ++latestRequest.current;
    try {
      const [list, summary] = await Promise.all([
        listBooks(filter === 'ALL' ? undefined : filter, debouncedSearch),
        getStats(),
      ]);
      if (requestId !== latestRequest.current) return;
      setBooks(list);
      setStats(summary);
      setError(null);
    } catch (e) {
      if (requestId !== latestRequest.current) return;
      setError(e instanceof ApiError ? e.message : 'Could not load books.');
    } finally {
      if (requestId === latestRequest.current) setLoading(false);
    }
  }, [filter, debouncedSearch]);

  useEffect(() => {
    setLoading(true);
    void load();
  }, [load]);

  async function save(input: BookInput) {
    if (editing) {
      await updateBook(editing.id, input);
      setEditing(null);
    } else {
      await createBook(input);
    }
    await load();
  }

  async function changeStatus(book: Book, status: BookStatus) {
    try {
      await updateBook(book.id, toInput(book, status));
      await load();
    } catch (e) {
      setError(e instanceof ApiError ? e.message : 'Could not update the book.');
    }
  }

  async function remove(book: Book) {
    if (!window.confirm(`Remove “${book.title}” from your list?`)) return;
    try {
      await deleteBook(book.id);
      if (editing?.id === book.id) setEditing(null);
      await load();
    } catch (e) {
      setError(e instanceof ApiError ? e.message : 'Could not delete the book.');
    }
  }

  const isFiltering = filter !== 'ALL' || debouncedSearch.trim() !== '';

  return (
    <div className="layout">
      <section aria-label="Books">
        <StatsBar stats={stats} />

        <div className="toolbar">
          <div className="filters" role="tablist" aria-label="Filter by status">
            {(['ALL', ...STATUSES] as Filter[]).map((value) => (
              <button
                key={value}
                role="tab"
                aria-selected={filter === value}
                className={filter === value ? 'chip active' : 'chip'}
                onClick={() => setFilter(value)}
              >
                {value === 'ALL' ? 'All' : STATUS_LABELS[value]}
              </button>
            ))}
          </div>
          <input
            type="search"
            className="search"
            placeholder="Search title or author"
            aria-label="Search books"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
        </div>

        {error && (
          <p className="banner" role="alert">
            {error}
          </p>
        )}

        {loading ? (
          <p className="muted">Loading your shelf…</p>
        ) : books.length === 0 && !error ? (
          <div className="card empty">
            {isFiltering ? (
              <>
                <p>No books match.</p>
                <p className="muted">Try a different search or status.</p>
              </>
            ) : (
              <>
                <p>Nothing here yet.</p>
                <p className="muted">Add a book using the form to start your list.</p>
              </>
            )}
          </div>
        ) : (
          <ul className="books">
            {books.map((book) => (
              <li key={book.id} className="card book">
                <div className="book-head">
                  <div>
                    <h3>{book.title}</h3>
                    <p className="author">{book.author}</p>
                  </div>
                  <span className={`badge ${book.status.toLowerCase()}`}>{STATUS_LABELS[book.status]}</span>
                </div>

                {book.rating && (
                  <p className="stars" aria-label={`Rated ${book.rating} out of 5`}>
                    {'★'.repeat(book.rating)}
                    <span>{'★'.repeat(5 - book.rating)}</span>
                  </p>
                )}
                {book.notes && <p className="notes">{book.notes}</p>}

                <div className="book-actions">
                  <label className="inline">
                    <span className="sr-only">Change status</span>
                    <select value={book.status} onChange={(e) => void changeStatus(book, e.target.value as BookStatus)}>
                      {STATUSES.map((status) => (
                        <option key={status} value={status}>
                          {STATUS_LABELS[status]}
                        </option>
                      ))}
                    </select>
                  </label>
                  <button className="ghost" onClick={() => setEditing(book)}>
                    Edit
                  </button>
                  <button className="danger" onClick={() => void remove(book)}>
                    Delete
                  </button>
                </div>
              </li>
            ))}
          </ul>
        )}
      </section>

      <aside>
        <BookForm
          key={editing?.id ?? 'new'}
          editing={editing}
          onSubmit={save}
          onCancel={() => setEditing(null)}
        />
      </aside>
    </div>
  );
}
