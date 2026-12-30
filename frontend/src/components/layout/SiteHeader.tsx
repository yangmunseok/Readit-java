import { useMutation } from '@tanstack/react-query'
import { LogOut, Search } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { api } from '@/lib/api'

export function SiteHeader() {
  // 실패해도 홈을 새로 열어 실제 로그인 상태를 보여준다. 로그아웃됐으면 로그인 화면으로 넘어간다.
  const logout = useMutation({
    mutationFn: () => api.post<void>('/logout'),
    onSettled: () => window.location.assign('/'),
  })

  return (
    <header className="sticky top-0 z-20 bg-background shadow-header">
      <div className="mx-auto flex h-18 max-w-6xl items-center gap-4 px-5 sm:gap-8 md:h-22">
        <a href="/" className="font-heading text-2xl md:text-3xl">
          Readit
        </a>
        <nav>
          <a href="/books/popular" className="font-heading text-lg hover:text-primary md:text-xl">
            인기 도서
          </a>
        </nav>
        <form action="/books" role="search" className="ml-auto hidden md:block">
          <div className="flex h-12 w-72 items-center rounded-full border-2 border-ink pr-1 pl-5 focus-within:ring-3 focus-within:ring-ring/40">
            <input
              name="query"
              required
              aria-label="도서 검색"
              placeholder="어떤 책을 찾으세요?"
              className="min-w-0 flex-1 bg-transparent outline-none placeholder:text-muted-foreground"
            />
            <Button size="icon" className="size-9" aria-label="검색">
              <Search />
            </Button>
          </div>
        </form>
        <Button asChild size="icon" className="ml-auto md:hidden">
          <a href="/" aria-label="도서 검색">
            <Search />
          </a>
        </Button>
        <Button
          variant="outline"
          size="icon"
          aria-label="로그아웃"
          title="로그아웃"
          disabled={logout.isPending}
          onClick={() => logout.mutate()}
        >
          <LogOut />
        </Button>
      </div>
    </header>
  )
}
