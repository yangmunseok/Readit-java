import type { Book } from './api'
import { BookCover } from './BookCover'

/** 표지 아래에 제목과 저자가 있는 책 한 권. 누르면 상세 화면으로 간다. */
export function BookLink({ book }: { book: Book }) {
  return (
    <a href={`/books/${book.isbn13}`} className="group block">
      <BookCover book={book} className="aspect-2/3 w-full object-cover" />
      <p className="mt-2.5 line-clamp-2 text-[0.9375rem] leading-snug group-hover:underline">{book.title}</p>
      {book.author && <p className="mt-1 truncate text-sm text-muted-foreground">{book.author}</p>}
    </a>
  )
}
