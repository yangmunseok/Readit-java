export function SiteFooter() {
  return (
    <footer className="mt-20 border-t md:mt-28">
      <div className="mx-auto flex max-w-page flex-col gap-4 px-5 py-10 text-sm md:flex-row md:justify-between">
        <nav className="flex gap-6 font-bold">
          <a href="/" className="hover:underline">
            홈
          </a>
          <a href="/books/popular" className="hover:underline">
            인기 도서
          </a>
        </nav>
        <p className="text-muted-foreground">도서와 도서관 정보는 도서관 정보나루와 카카오에서 제공합니다.</p>
      </div>
    </footer>
  )
}
