import { useState } from 'react'
import { Section } from '@/components/layout/Section'
import { Prompt } from '@/components/Prompt'
import { Button } from '@/components/ui/button'
import type { Book } from '@/features/catalog/api'
import { BookLink } from '@/features/catalog/BookLink'
import { cn } from '@/lib/utils'
import { useRecommendedBooks } from './api'

/** 최근에 본 책을 바탕으로 한 추천 도서. 추천할 책이 없으면 추천받는 방법을 알려준다. 로그인한 사용자에게만 쓴다. */
export function RecommendedBooks({ userName }: { userName?: string }) {
  const { data: books, error } = useRecommendedBooks()
  const reader = userName ? `${userName}님` : '회원님'

  return (
    <Section
      title={`${reader}, 이런 책은 어떠세요?`}
      description={books?.length ? '최근 책 조회 기록을 바탕으로 골랐어요.' : undefined}
    >
      {error && <p role="alert">{error.message}</p>}
      {!books && !error && (
        <p role="status" className="text-muted-foreground">
          추천할 책을 고르는 중이에요.
        </p>
      )}
      {books?.length === 0 && (
        <Prompt action={<a href="/books/popular">인기 도서 둘러보기</a>}>
          책의 정보를 조회하면 {reader}에게 맞는 책을 추천해 드려요.
        </Prompt>
      )}
      {books && books.length > 0 && <BookGrid books={books} />}
    </Section>
  )
}

/** 처음에는 12권(휴대폰에서는 6권)만 보여주고, 나머지는 버튼으로 펼친다. */
function BookGrid({ books }: { books: Book[] }) {
  const [expanded, setExpanded] = useState(false)
  const shown = expanded ? books : books.slice(0, 12)

  return (
    <>
      <ul className="grid grid-cols-3 gap-x-3 gap-y-7 sm:grid-cols-4 sm:gap-x-4 lg:grid-cols-6">
        {shown.map((book, index) => (
          <li key={book.isbn13} className={cn(!expanded && index >= 6 && 'max-sm:hidden')}>
            <BookLink book={book} />
          </li>
        ))}
      </ul>
      {!expanded && books.length > 6 && (
        <Button
          variant="outline"
          className={cn('mt-8 w-full', books.length <= 12 && 'sm:hidden')}
          onClick={() => setExpanded(true)}
        >
          추천 도서 더보기
        </Button>
      )}
    </>
  )
}
