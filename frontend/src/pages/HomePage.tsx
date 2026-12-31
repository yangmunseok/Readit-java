import { Section } from '@/components/layout/Section'
import { SiteFooter } from '@/components/layout/SiteFooter'
import { SiteHeader } from '@/components/layout/SiteHeader'
import { PopularBooks } from '@/features/book/PopularBooks'
import { RecommendedBooks } from '@/features/book/RecommendedBooks'
import { SearchBox } from '@/features/book/SearchBox'
import { useMe } from '@/features/user/api'

export function HomePage() {
  const { data: me } = useMe()

  return (
    <>
      <title>Readit</title>
      <SiteHeader showSearch={false} />
      <main className="mx-auto max-w-page px-5">
        <h1 className="sr-only">Readit 도서 검색</h1>
        <SearchBox />
        <Section title="도서 랭킹" more={{ href: '/books/popular', label: '랭킹 더보기' }}>
          <PopularBooks />
        </Section>
        <RecommendedBooks userName={me?.name} />
      </main>
      <SiteFooter />
    </>
  )
}
