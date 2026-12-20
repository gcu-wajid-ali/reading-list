import type { Book, BookInput, BookStatus } from './types';

export class ApiError extends Error {
  constructor(
    message: string,
    readonly fieldErrors: Record<string, string> = {},
  ) {
    super(message);
  }
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  let response: Response;
  try {
    response = await fetch(path, {
      ...init,
      headers: { 'Content-Type': 'application/json', ...init?.headers },
      cache: 'no-store',
    });
  } catch {
    throw new ApiError('Could not reach the API. Is the Spring Boot service running on port 8080?');
  }

  if (response.status === 204) {
    return undefined as T;
  }

  const body = await response.json().catch(() => null);
  if (!response.ok) {
    throw new ApiError(body?.message ?? `Request failed (${response.status})`, body?.errors ?? {});
  }
  return body as T;
}

export function listBooks(status?: BookStatus): Promise<Book[]> {
  const query = status ? `?status=${status}` : '';
  return request<Book[]>(`/api/books${query}`);
}

export function createBook(input: BookInput): Promise<Book> {
  return request<Book>('/api/books', { method: 'POST', body: JSON.stringify(input) });
}

export function updateBook(id: number, input: BookInput): Promise<Book> {
  return request<Book>(`/api/books/${id}`, { method: 'PUT', body: JSON.stringify(input) });
}

export function deleteBook(id: number): Promise<void> {
  return request<void>(`/api/books/${id}`, { method: 'DELETE' });
}
