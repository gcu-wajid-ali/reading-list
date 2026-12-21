import type { BookStats } from '@/lib/types';

export function StatsBar({ stats }: { stats: BookStats | null }) {
  if (!stats) return null;

  const items = [
    { label: 'Books', value: stats.total },
    { label: 'To read', value: stats.toRead },
    { label: 'Reading', value: stats.reading },
    { label: 'Finished', value: stats.finished },
    { label: 'Avg. rating', value: stats.averageRating === null ? '–' : `${stats.averageRating.toFixed(1)} ★` },
  ];

  return (
    <dl className="stats" aria-label="Shelf summary">
      {items.map((item) => (
        <div key={item.label} className="stat">
          <dt>{item.label}</dt>
          <dd>{item.value}</dd>
        </div>
      ))}
    </dl>
  );
}
