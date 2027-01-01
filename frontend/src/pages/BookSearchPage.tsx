import { useSearchParams } from 'react-router'
import { SiteFooter } from '@/components/layout/SiteFooter'
import { SiteHeader } from '@/components/layout/SiteHeader'
import { SearchBox } from '@/features/catalog/SearchBox'
import { SearchResults } from '@/features/catalog/SearchResults'

// 카카오 도서 검색이 허용하는 마지막 페이지
const MAX_PAGE = 50

export function BookSearchPage() {
  const [params] = useSearchParams()
  const query = params.get('query')?.trim() ?? ''
  const page = Math.min(MAX_PAGE, Math.max(1, Math.trunc(Number(params.get('pageNo'))) || 1))

  return (
    <>
      <title>{query ? `${query} 검색 결과 - Readit` : '도서 검색 - Readit'}</title>
      <SiteHeader showSearch={false} />
      <main className="mx-auto min-h-[60svh] max-w-page px-5">
        <SearchBox defaultValue={query} />
        {query ? (
          <>
            <h1 className="mt-10 mb-5 text-xl md:mt-14 md:text-[1.375rem]">‘{query}’ 검색 결과</h1>
            <SearchResults query={query} page={page} />
          </>
        ) : (
          <>
            <h1 className="sr-only">도서 검색</h1>
            <p className="mt-10 text-center text-muted-foreground">찾고 싶은 책의 제목이나 저자를 입력해 주세요.</p>
          </>
        )}
      </main>
      <SiteFooter />
    </>
  )
}
