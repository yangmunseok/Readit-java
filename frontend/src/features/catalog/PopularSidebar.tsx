import { ChevronRight } from 'lucide-react'
import { usePopularBooks } from './api'

/** 상세 화면 옆의 인기 도서 10권. 곁들이는 내용이라 불러오지 못하면 아무것도 보여주지 않는다. */
export function PopularSidebar() {
  const { data: books } = usePopularBooks()
  if (!books) {
    return null
  }
  return (
    <>
      <h2 className="text-[0.9375rem]">
        <a href="/books/popular" className="inline-flex items-center gap-0.5 hover:underline">
          인기 도서
          <ChevronRight className="size-4" />
        </a>
      </h2>
      <ol className="mt-3 space-y-2 text-sm">
        {books.slice(0, 10).map((book) => (
          <li key={book.isbn13}>
            <a href={`/books/${book.isbn13}`} className="flex gap-2 text-muted-foreground hover:text-foreground">
              <span className="w-5 shrink-0 font-bold text-primary">{book.ranking}</span>
              <span className="truncate">{book.title}</span>
            </a>
          </li>
        ))}
      </ol>
    </>
  )
}
