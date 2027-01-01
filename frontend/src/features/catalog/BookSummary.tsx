import type { ReactNode } from 'react'
import type { Book } from './api'
import { BookCover } from './BookCover'

/** 상세 화면 맨 위의 표지, 제목, 책 정보. rating은 제목 아래, actions는 저자 아래에 놓인다. */
export function BookSummary({ book, rating, actions }: { book: Book; rating: ReactNode; actions: ReactNode }) {
  const facts = [
    ['출판사', book.publisher],
    ['출판 연도', book.publicationYear],
    ['ISBN', book.isbn13],
  ].filter(([, value]) => value)

  return (
    <section>
      <div className="flex flex-col gap-6 sm:flex-row sm:gap-8">
        <BookCover book={book} className="w-36 shrink-0 self-start sm:w-50" />
        <div className="flex min-w-0 flex-1 flex-col">
          <h1 className="text-2xl leading-snug md:text-[1.875rem] md:leading-snug">{book.title}</h1>
          {book.subtitle && <p className="mt-1 text-muted-foreground">{book.subtitle}</p>}
          {rating}
          {book.author && <p className="mt-2">{book.author}</p>}
          <div className="mt-6 flex gap-2 sm:mt-auto sm:pt-6">{actions}</div>
        </div>
      </div>
      <dl className="mt-8 grid gap-x-8 gap-y-3 rounded-lg bg-muted px-5 py-5 text-sm sm:grid-cols-2 sm:px-6">
        {facts.map(([name, value]) => (
          <div key={name} className="flex">
            <dt className="w-24 shrink-0 font-bold">{name}</dt>
            <dd className="text-muted-foreground">{value}</dd>
          </div>
        ))}
      </dl>
    </section>
  )
}
