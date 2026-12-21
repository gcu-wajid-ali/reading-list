export type BookStatus = 'TO_READ' | 'READING' | 'FINISHED';

export interface Book {
  id: number;
  title: string;
  author: string;
  status: BookStatus;
  rating: number | null;
  notes: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface BookInput {
  title: string;
  author: string;
  status: BookStatus;
  rating: number | null;
  notes: string;
}

export interface BookStats {
  total: number;
  toRead: number;
  reading: number;
  finished: number;
  averageRating: number | null;
}

export const STATUS_LABELS: Record<BookStatus, string> = {
  TO_READ: 'To read',
  READING: 'Reading',
  FINISHED: 'Finished',
};

export const STATUSES: BookStatus[] = ['TO_READ', 'READING', 'FINISHED'];
