import { useSearchParams } from 'react-router'
import { SiteFooter } from '@/components/layout/SiteFooter'
import { SiteHeader } from '@/components/layout/SiteHeader'
import { Button } from '@/components/ui/button'
import { useCategories, usePopularBooks } from '@/features/catalog/api'
import { BookLink } from '@/features/catalog/BookLink'
import { CategoryLinks } from '@/features/catalog/CategoryLinks'

export function PopularBooksPage() {
  const [params] = useSearchParams()
  const name = params.get('category')
  const categories = useCategories()
  // 주소에는 분야의 이름이 있어서, 요청할 코드는 분야 목록이 와야 알 수 있다. 모르는 이름이면 전체를 보여준다.
  const selected = categories.data?.find((category) => category.name === name)?.code
  const code = selected ?? (name && !categories.data ? null : 'TOTAL')
  const books = usePopularBooks(code)
  const error = categories.error ?? books.error

  function retry() {
    if (categories.error) categories.refetch()
    if (books.error) books.refetch()
  }

  return (
    <>
      <title>인기 도서 - Readit</title>
      <SiteHeader />
      <main className="mx-auto min-h-[60svh] max-w-page px-5 pt-8 md:pt-12">
        <h1 className="text-xl md:text-[1.375rem]">인기 도서</h1>
        <p className="mt-1 text-sm text-muted-foreground">도서관에서 많이 빌린 순서예요.</p>
        {categories.data && <CategoryLinks categories={categories.data} selected={code} />}

        {error && (
          <div className="mt-8 flex flex-col items-start gap-4">
            <p role="alert">{error.message}</p>
            <Button variant="outline" size="sm" disabled={categories.isFetching || books.isFetching} onClick={retry}>
              다시 불러오기
            </Button>
          </div>
        )}
        {!error && !books.data && (
          <p role="status" className="mt-8 text-muted-foreground">
            순위를 가져오는 중이에요.
          </p>
        )}
        {books.data && (
          <ol
            aria-label="인기 도서"
            className="mt-8 grid grid-cols-3 gap-x-3 gap-y-8 sm:grid-cols-4 sm:gap-x-4 lg:grid-cols-6"
          >
            {/* ISBN도 순위도 겹치는 책이 있어 순서를 key로 쓴다. */}
            {books.data.map((book, index) => (
              <li key={index}>
                <BookLink book={book} showRanking />
              </li>
            ))}
          </ol>
        )}
      </main>
      <SiteFooter />
    </>
  )
}
