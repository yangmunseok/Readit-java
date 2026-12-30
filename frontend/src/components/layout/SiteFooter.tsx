import { Bird, Cloud, Treeline } from '@/components/illustrations'

export function SiteFooter() {
  return (
    <footer>
      <div className="relative h-64 overflow-hidden border-b-4 border-leaf-deep bg-linear-to-b from-background to-sky md:h-72">
        <Cloud className="absolute top-16 left-[8%] w-44" />
        <Cloud className="absolute top-24 left-[46%] w-36" />
        <Cloud className="absolute top-12 right-[6%] w-52" />
        <Bird className="absolute top-32 left-[30%] w-11" />
        <Bird className="absolute top-24 right-[28%] hidden w-12 md:block" color="var(--lemon)" />
        <Treeline className="absolute bottom-0 h-28 w-full md:h-32" />
      </div>
      <div className="mx-auto flex max-w-6xl flex-col gap-4 px-5 py-12 md:flex-row md:items-start md:gap-16">
        <a href="/" className="font-heading text-3xl">
          Readit
        </a>
        <div>
          <nav className="flex gap-6 font-bold">
            <a href="/" className="hover:text-primary">
              홈
            </a>
            <a href="/books/popular" className="hover:text-primary">
              인기 도서
            </a>
          </nav>
          <p className="mt-4 text-sm text-muted-foreground">
            도서와 도서관 정보는 도서관 정보나루와 카카오에서 제공합니다.
          </p>
        </div>
      </div>
    </footer>
  )
}
