import type { ReactNode } from 'react'
import { useParams } from 'react-router'
import { Section } from '@/components/layout/Section'
import { SiteFooter } from '@/components/layout/SiteFooter'
import { SiteHeader } from '@/components/layout/SiteHeader'
import { Button } from '@/components/ui/button'
import { useBook } from '@/features/book/api'
import { BookSummary } from '@/features/book/BookSummary'
import { LibraryFinder } from '@/features/book/LibraryFinder'
import { PopularSidebar } from '@/features/book/PopularSidebar'
import { CommentSection } from '@/features/comment/CommentSection'
import { ScoreBreakdown } from '@/features/comment/ScoreBreakdown'
import { ScoreSummary } from '@/features/comment/ScoreSummary'

export function BookDetailPage() {
  const { isbn13 = '' } = useParams()
  const { data: book, error } = useBook(isbn13)

  if (error) {
    return (
      <Notice>
        <p role="alert" className="text-lg font-bold">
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
        <p role="status" className="text-muted-foreground">
          책을 가져오는 중이에요.
        </p>
      </Notice>
    )
  }

  return (
    <>
      <title>{`${book.title} - Readit`}</title>
      <SiteHeader />
      <div className="mx-auto max-w-page px-5 lg:grid lg:grid-cols-[1fr_13.5rem] lg:gap-10">
        <main className="min-w-0 pt-8 md:pt-10">
          <BookSummary
            book={book}
            rating={<ScoreSummary isbn13={isbn13} />}
            actions={
              <>
                <Button asChild className="flex-1 sm:max-w-56">
                  <a href="#libraries">소장 도서관 찾기</a>
                </Button>
                <Button asChild variant="outline" className="flex-1 sm:max-w-36">
                  <a href="#reviews">리뷰 쓰기</a>
                </Button>
              </>
            }
          />
          {book.description && (
            <Section title="책 소개">
              <p className="max-w-[70ch] leading-[1.8] whitespace-pre-line">{book.description}</p>
            </Section>
          )}
          <Section id="libraries" title="소장 도서관">
            <LibraryFinder isbn13={isbn13} />
          </Section>
          <Section id="reviews" title="리뷰">
            <ScoreBreakdown isbn13={isbn13} />
            <CommentSection isbn13={isbn13} />
          </Section>
        </main>
        {/* 바닥글까지 선이 이어지도록 바닥글의 위 여백만큼 늘린다. */}
        <aside className="hidden border-l pt-10 pl-8 lg:-mb-28 lg:block">
          <PopularSidebar />
        </aside>
      </div>
      <SiteFooter />
    </>
  )
}

function Notice({ children }: { children: ReactNode }) {
  return (
    <>
      <SiteHeader />
      <main className="flex flex-col items-center gap-5 px-5 py-40 text-center">{children}</main>
    </>
  )
}
