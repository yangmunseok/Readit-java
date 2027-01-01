import { Button } from '@/components/ui/button'
import { cn } from '@/lib/utils'
import { usePopularBooks } from './api'
import { BookCover } from './BookCover'

/** 대출 순위 상위 9권(휴대폰에서는 5권). 순위는 위에서 아래로 읽고 다음 열로 넘어간다. */
export function PopularBooks() {
  const { data: books, error, isFetching, refetch } = usePopularBooks()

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
  if (!books) {
    return (
      <p role="status" className="text-muted-foreground">
        순위를 가져오는 중이에요.
      </p>
    )
  }
  return (
    <ol
      aria-label="도서 랭킹"
      className="grid gap-x-6 gap-y-5 md:grid-flow-col lg:gap-x-8 lg:gap-y-6 md:grid-cols-3 md:grid-rows-3"
    >
      {books.slice(0, 9).map((book, index) => (
        <li key={book.isbn13} className={cn(index >= 5 && 'max-md:hidden')}>
          <a href={`/books/${book.isbn13}`} className="group flex items-center gap-3 lg:gap-4">
            <BookCover book={book} className="aspect-2/3 w-20 shrink-0 lg:w-26 object-cover" />
            <span className="w-5 shrink-0 text-center text-lg font-bold">
              {book.ranking}
              <span className="sr-only">위</span>
            </span>
            <span className="min-w-0">
              <span className="line-clamp-2 text-[0.9375rem] leading-snug group-hover:underline">{book.title}</span>
              {book.author && (
                <span className="mt-1 block truncate text-sm text-muted-foreground">{book.author}</span>
              )}
            </span>
          </a>
        </li>
      ))}
    </ol>
  )
}
