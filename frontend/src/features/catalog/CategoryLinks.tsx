import { Button } from '@/components/ui/button'
import type { Category } from './api'

/** 인기 도서의 분야. selected는 고른 분야의 코드다. */
export function CategoryLinks({ categories, selected }: { categories: Category[]; selected: string | null }) {
  return (
    <nav aria-label="분야" className="mt-5 flex flex-wrap gap-2">
      {categories.map(({ code, name }) => (
        <Button key={code} asChild size="sm" variant={code === selected ? 'default' : 'outline'}>
          <a
            href={`/books/popular?${new URLSearchParams({ category: name })}`}
            aria-current={code === selected ? 'page' : undefined}
          >
            {name}
          </a>
        </Button>
      ))}
    </nav>
  )
}
