import type { ReactNode } from 'react'
import {
  Bird,
  BookStack,
  Cloud,
  Meadow,
  PineTree,
  ReadingCat,
  RoundTree,
  Treeline,
} from '@/components/illustrations'
import type { Book } from './api'
import { BookCover } from './BookCover'

/** 책 표지가 숲속에 서 있는 첫 장면. children은 저자 아래에 놓인다. */
export function BookHero({ book, children }: { book: Book; children: ReactNode }) {
  const facts = [
    ['출판사', book.publisher],
    ['출판 연도', book.publicationYear],
    ['ISBN', book.isbn13],
  ].filter(([, value]) => value)

  return (
    <section className="relative overflow-hidden bg-linear-to-b from-sky to-cream">
      <Cloud className="absolute top-10 left-[4%] w-48" />
      <Cloud className="absolute top-24 right-[5%] w-64" />
      <Cloud className="absolute top-6 left-[52%] hidden w-36 md:block" />
      <Bird className="absolute top-5 right-[30%] hidden w-14 lg:block" />

      <Treeline className="absolute bottom-24 h-32 w-full md:bottom-27 md:h-40" />
      <Meadow className="absolute bottom-0 h-46 w-full md:h-54" />
      <PineTree className="absolute bottom-24 left-[1%] hidden w-28 lg:block" color="var(--teal)" />
      <RoundTree className="absolute bottom-20 left-[7%] hidden w-22 lg:block" color="var(--lemon)" />
      <BookStack className="absolute right-[38%] bottom-12 hidden w-24 md:block" />
      <ReadingCat className="absolute right-[26%] bottom-12 w-28 md:right-[24%] md:w-40" />
      <PineTree className="absolute right-[9%] bottom-20 hidden w-28 md:block" />
      <RoundTree className="absolute right-[2%] bottom-24 w-20 md:w-28" />
      <svg
        viewBox="0 0 1200 60"
        preserveAspectRatio="none"
        aria-hidden="true"
        className="absolute -bottom-px h-10 w-full fill-background md:h-14"
      >
        <path d="M0 0 Q600 112 1200 0 V60 H0 Z" />
      </svg>

      <div className="relative mx-auto flex max-w-6xl flex-col gap-8 px-5 pt-14 pb-68 md:flex-row md:gap-16 md:pt-16 md:pb-24">
        <BookCover book={book} className="w-48 shrink-0 self-start md:w-80" />
        <div className="md:pt-4 md:pb-52">
          <h1 className="text-4xl leading-tight md:text-6xl md:leading-tight">{book.title}</h1>
          {book.subtitle && <p className="mt-2 font-heading text-xl md:text-2xl">{book.subtitle}</p>}
          {book.author && <p className="mt-4 text-lg md:text-xl">{book.author}</p>}
          {children}
          <dl className="mt-8 flex flex-wrap gap-x-10 gap-y-3">
            {facts.map(([name, value]) => (
              <div key={name}>
                <dt className="text-sm text-muted-foreground">{name}</dt>
                <dd className="font-bold">{value}</dd>
              </div>
            ))}
          </dl>
        </div>
      </div>
    </section>
  )
}
