import type { ReactNode } from 'react'
import { useParams } from 'react-router'
import { BookStack, ReadingCat } from '@/components/illustrations'
import { Band } from '@/components/layout/Band'
import { SiteFooter } from '@/components/layout/SiteFooter'
import { SiteHeader } from '@/components/layout/SiteHeader'
import { Button } from '@/components/ui/button'
import { useBook } from '@/features/book/api'
import { BookHero } from '@/features/book/BookHero'
import { LibraryFinder } from '@/features/book/LibraryFinder'
import { CommentSection } from '@/features/comment/CommentSection'
import { ScoreBreakdown } from '@/features/comment/ScoreBreakdown'
import { ScoreSummary } from '@/features/comment/ScoreSummary'

export function BookDetailPage() {
  const { isbn13 = '' } = useParams()
  const { data: book, error } = useBook(isbn13)

  if (error) {
    return (
      <Notice>
        <p role="alert" className="font-heading text-2xl">
          {error.message}
        </p>
        <Button asChild>
          <a href="/">홈에서 다른 책 찾기</a>
        </Button>
      </Notice>
    )
  }
  if (!book) {
    return (
      <Notice>
        <p role="status" className="font-heading text-2xl">
          책을 가져오는 중이에요
        </p>
      </Notice>
    )
  }

  return (
    <>
      <title>{`${book.title} - Readit`}</title>
      <SiteHeader />
      <main>
        <BookHero book={book}>
          <ScoreSummary isbn13={isbn13} />
          <div className="mt-7 flex flex-wrap gap-3">
            <Button asChild>
              <a href="#libraries">소장 도서관 찾기</a>
            </Button>
            <Button asChild variant="outline">
              <a href="#reviews">리뷰 쓰기</a>
            </Button>
          </div>
        </BookHero>
        {book.description && (
          <Band>
            <div className="grid gap-6 md:grid-cols-[17rem_1fr] md:gap-16">
              <div className="flex items-end gap-4 self-start md:flex-col md:items-start">
                <BookStack className="w-24 md:w-36" />
                <h2 className="text-3xl md:text-4xl">책 소개</h2>
              </div>
              <p className="max-w-[70ch] text-lg leading-loose whitespace-pre-line">{book.description}</p>
            </div>
          </Band>
        )}
        <Band id="libraries" tone="sky">
          <h2 className="text-center text-4xl md:text-5xl">어느 도서관에 있을까요?</h2>
          <LibraryFinder isbn13={isbn13} />
        </Band>
        <Band id="reviews">
          <div className="grid gap-10 md:grid-cols-[17rem_1fr] md:gap-16">
            <div className="self-start md:sticky md:top-32">
              <h2 className="text-3xl md:text-4xl">이 책 어떠셨어요?</h2>
              <ScoreBreakdown isbn13={isbn13} />
            </div>
            <CommentSection isbn13={isbn13} />
          </div>
        </Band>
      </main>
      <SiteFooter />
    </>
  )
}

function Notice({ children }: { children: ReactNode }) {
  return (
    <>
      <SiteHeader />
      <main className="flex min-h-[calc(100svh-4.5rem)] flex-col items-center gap-6 bg-linear-to-b from-sky to-cream px-5 py-28 text-center md:min-h-[calc(100svh-5.5rem)]">
        <ReadingCat className="w-44" />
        {children}
      </main>
    </>
  )
}
