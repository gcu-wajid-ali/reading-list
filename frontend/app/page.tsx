import { BookShelf } from '@/components/BookShelf';

export default function Home() {
  return (
    <main className="page">
      <header className="masthead">
        <p className="eyebrow">Spring Boot · Next.js</p>
        <h1>Reading List</h1>
        <p className="lede">Keep track of what you want to read, what you are reading, and what you thought.</p>
      </header>
      <BookShelf />
    </main>
  );
}
