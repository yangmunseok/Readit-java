import type { Book } from './api'
import { BookCover } from './BookCover'

/** 표지 아래에 제목과 저자가 있는 책 한 권. 누르면 상세 화면으로 간다. 순위 목록에서는 showRanking을 켠다. */
export function BookLink({ book, showRanking = false }: { book: Book; showRanking?: boolean }) {
  return (
    <a href={`/books/${book.isbn13}`} className="group block">
      <BookCover book={book} className="aspect-2/3 w-full object-cover" />
      {showRanking && (
        <p className="mt-2.5 -mb-1.5 text-lg font-bold">
          {book.ranking}
          <span className="sr-only">위</span>
        </p>
      )}
      <p className="mt-2.5 line-clamp-3 text-[0.9375rem] leading-snug group-hover:underline">{book.title}</p>
      {book.author && <p className="mt-1 truncate text-sm text-muted-foreground">{book.author}</p>}
    </a>
  )
}
