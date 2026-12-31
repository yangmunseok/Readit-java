import type { ReactNode } from 'react'
import { ChevronRight } from 'lucide-react'

type Props = {
  id?: string
  title: string
  description?: string
  /** 제목 오른쪽의 "더보기" 링크. */
  more?: { href: string; label: string }
  children: ReactNode
}

/** 제목이 있는 영역. 배경이나 상자 대신 제목과 여백으로 영역을 나눈다. */
export function Section({ id, title, description, more, children }: Props) {
  return (
    <section id={id} className="mt-14 md:mt-18">
      <div className="flex items-baseline justify-between gap-4">
        <div>
          <h2 className="text-xl md:text-[1.375rem]">{title}</h2>
          {description && <p className="mt-1 text-sm text-muted-foreground">{description}</p>}
        </div>
        {more && (
          <a
            href={more.href}
            className="-mr-1.5 flex shrink-0 items-center gap-0.5 text-sm text-muted-foreground hover:text-foreground"
          >
            {more.label}
            <ChevronRight className="size-4" />
          </a>
        )}
      </div>
      <div className="mt-5">{children}</div>
    </section>
  )
}
