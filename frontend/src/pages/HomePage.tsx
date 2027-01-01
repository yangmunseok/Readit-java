import { Prompt } from '@/components/Prompt'
import { Section } from '@/components/layout/Section'
import { SiteFooter } from '@/components/layout/SiteFooter'
import { SiteHeader } from '@/components/layout/SiteHeader'
import { PopularBooks } from '@/features/catalog/PopularBooks'
import { SearchBox } from '@/features/catalog/SearchBox'
import { RecommendedBooks } from '@/features/recommendation/RecommendedBooks'
import { useMe } from '@/features/user/api'
import { LoginLink } from '@/features/user/LoginLink'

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
        {me && <RecommendedBooks userName={me.name} />}
        {me === null && (
          <Section title="추천 도서">
            <Prompt action={<LoginLink>로그인</LoginLink>}>로그인하면 조회한 책을 바탕으로 책을 추천해 드려요.</Prompt>
          </Section>
        )}
      </main>
      <SiteFooter />
    </>
  )
}
