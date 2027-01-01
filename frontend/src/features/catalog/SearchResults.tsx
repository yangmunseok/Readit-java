import { Pagination } from '@/components/Pagination'
import { Button } from '@/components/ui/button'
import { type Book, useSearchBooks } from './api'
import { BookCover } from './BookCover'

const searchHref = (query: string, page: number) =>
  `/books?${new URLSearchParams({ query, pageNo: String(page) })}`

export function SearchResults({ query, page }: { query: string; page: number }) {
  const { data, error, isFetching, refetch } = useSearchBooks(query, page)

  if (error) {
    return (
      <div className="flex flex-col items-start gap-4">
        <p role="alert">{error.message}</p>
        <Button variant="outline" size="sm" disabled={isFetching} onClick={() => refetch()}>
          다시 불러오기
        </Button>
      </div>
    )
  }
  if (!data) {
    return (
      <p role="status" className="text-muted-foreground">
        책을 찾는 중이에요.
      </p>
    )
  }
  if (data.books.length === 0) {
    return (
      <div className="flex flex-col items-start gap-4">
        <p>검색 결과가 없어요. 제목이나 저자 이름이 맞는지 확인하거나, 더 짧은 검색어로 찾아 보세요.</p>
        <Button asChild variant="outline" size="sm">
          <a href="/books/popular">인기 도서 둘러보기</a>
        </Button>
      </div>
    )
  }
  return (
    <>
      <ul aria-label="검색 결과" className="border-t">
        {/* 같은 ISBN의 책이 두 번 나올 수 있어 순서를 key로 쓴다. */}
        {data.books.map((book, index) => (
          <li key={index} className="border-b">
            <ResultRow book={book} />
          </li>
        ))}
      </ul>
      <Pagination page={page} totalPages={data.totalPages} hrefOf={(number) => searchHref(query, number)} />
    </>
  )
}

function ResultRow({ book }: { book: Book }) {
  const facts = [book.author, book.publisher, book.publicationYear].filter(Boolean)
  const content = (
    <>
      <BookCover book={book} className="aspect-2/3 w-20 shrink-0 self-start object-cover sm:w-26" />
      <div className="min-w-0">
        <h2 className="leading-snug group-hover:underline">{book.title}</h2>
        {book.subtitle && <p className="mt-1 text-sm">{book.subtitle}</p>}
        <p className="mt-1 text-sm text-muted-foreground">{facts.join(' · ')}</p>
        {book.description && (
          <p className="mt-3 line-clamp-2 max-w-[80ch] text-sm leading-relaxed text-muted-foreground sm:line-clamp-3">
            {book.description}
          </p>
        )}
      </div>
    </>
  )
  const row = 'flex gap-4 py-6 sm:gap-6'

  // 13자리 ISBN이 없는 옛날 책은 상세 정보를 불러올 수 없다.
  return /^\d{13}$/.test(book.isbn13) ? (
    <a href={`/books/${book.isbn13}`} className={`group ${row}`}>
      {content}
    </a>
  ) : (
    <div className={row}>{content}</div>
  )
}
