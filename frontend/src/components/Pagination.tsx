import { ChevronLeft, ChevronRight } from 'lucide-react'
import { cn } from '@/lib/utils'

const VISIBLE = 5

type Props = { page: number; totalPages: number; hrefOf: (page: number) => string }

/** 현재 페이지를 가운데 둔 번호 5개와 앞뒤 화살표. 한 페이지뿐이면 보여주지 않는다. */
export function Pagination({ page, totalPages, hrefOf }: Props) {
  if (totalPages <= 1) {
    return null
  }
  const first = Math.max(1, Math.min(page - Math.floor(VISIBLE / 2), totalPages - VISIBLE + 1))
  const pages = Array.from({ length: Math.min(VISIBLE, totalPages) }, (_, i) => first + i)
  const item = 'flex size-10 items-center justify-center rounded-lg hover:bg-muted'

  return (
    <nav aria-label="페이지" className="mt-10 flex justify-center gap-1 text-muted-foreground">
      {page > 1 && (
        <a href={hrefOf(page - 1)} aria-label="이전 페이지" className={item}>
          <ChevronLeft className="size-5" />
        </a>
      )}
      {pages.map((number) => (
        <a
          key={number}
          href={hrefOf(number)}
          aria-current={number === page ? 'page' : undefined}
          className={cn(item, number === page && 'bg-muted font-bold text-foreground')}
        >
          {number}
        </a>
      ))}
      {page < totalPages && (
        <a href={hrefOf(page + 1)} aria-label="다음 페이지" className={item}>
          <ChevronRight className="size-5" />
        </a>
      )}
    </nav>
  )
}
