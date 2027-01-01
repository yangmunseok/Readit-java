import { Search } from 'lucide-react'

/** 홈과 검색 화면 맨 위의 큰 검색창. 서비스 설명은 랜딩 페이지에 둘 예정이라 여기에는 넣지 않는다. */
export function SearchBox({ defaultValue }: { defaultValue?: string }) {
  return (
    <form action="/books" role="search" className="mx-auto mt-8 max-w-2xl md:mt-12">
      <label className="flex h-14 items-center gap-3 rounded-lg border border-primary px-4 focus-within:ring-3 focus-within:ring-ring/25">
        <input
          name="query"
          required
          defaultValue={defaultValue}
          aria-label="도서 검색"
          placeholder="원하시는 도서를 검색해주세요"
          className="min-w-0 flex-1 bg-transparent outline-none placeholder:text-muted-foreground"
        />
        <button
          aria-label="검색"
          className="-mr-2 flex size-10 shrink-0 cursor-pointer items-center justify-center rounded-md text-primary outline-none hover:bg-muted focus-visible:ring-2 focus-visible:ring-ring"
        >
          <Search className="size-5.5" />
        </button>
      </label>
    </form>
  )
}
