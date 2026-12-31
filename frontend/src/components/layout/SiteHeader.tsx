import { useMutation } from '@tanstack/react-query'
import { Search } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useMe } from '@/features/user/api'
import { LoginLink } from '@/features/user/LoginLink'
import { api } from '@/lib/api'

/** 화면에 큰 검색창이 따로 있으면 showSearch를 끈다. */
export function SiteHeader({ showSearch = true }: { showSearch?: boolean }) {
  const { data: me } = useMe()
  // 실패해도 홈을 새로 열어 실제 로그인 상태를 보여준다.
  const logout = useMutation({
    mutationFn: () => api.post<void>('/logout'),
    onSettled: () => window.location.assign('/'),
  })

  return (
    <header className="sticky top-0 z-20 border-b bg-background">
      <div className="mx-auto flex h-16 max-w-page items-center gap-4 px-5 sm:gap-8">
        <a href="/" className="text-2xl font-bold tracking-tighter text-primary">
          Readit
        </a>
        <nav>
          <a href="/books/popular" className="font-bold hover:text-primary">
            인기 도서
          </a>
        </nav>
        <div className="ml-auto flex items-center gap-1 sm:gap-3">
          {showSearch && (
            <>
              <form action="/books" role="search" className="hidden md:block">
                <label className="flex h-10 w-72 items-center gap-2.5 rounded-lg bg-muted px-3.5 focus-within:ring-2 focus-within:ring-ring">
                  <Search className="size-4.5 shrink-0 text-muted-foreground" />
                  <input
                    name="query"
                    required
                    aria-label="도서 검색"
                    placeholder="어떤 책을 찾으세요?"
                    className="min-w-0 flex-1 bg-transparent text-sm outline-none placeholder:text-muted-foreground"
                  />
                </label>
              </form>
              <Button asChild variant="ghost" size="icon" className="md:hidden">
                <a href="/" aria-label="도서 검색">
                  <Search />
                </a>
              </Button>
            </>
          )}
          {me && (
            <Button
              variant="ghost"
              size="sm"
              className="-mr-3 text-muted-foreground"
              disabled={logout.isPending}
              onClick={() => logout.mutate()}
            >
              로그아웃
            </Button>
          )}
          {me === null && (
            <Button asChild variant="ghost" size="sm" className="-mr-3">
              <LoginLink>로그인</LoginLink>
            </Button>
          )}
        </div>
      </div>
    </header>
  )
}
