import { useState } from 'react'
import { cn } from '@/lib/utils'
import type { Book } from './api'

/** 표지가 없거나 열리지 않으면 어느 화면에서나 같은 대체 표지를 보여준다. */
export function BookCover({ book, className }: { book: Book; className?: string }) {
  const [missing, setMissing] = useState(false)
  // 흰 표지가 배경에 묻히지 않게 옅은 테두리를 두른다.
  const frame = cn('rounded-sm border border-black/10 bg-muted', className)

  if (!book.imageUrl || missing) {
    return <NoCover title={book.title} className={frame} />
  }
  return (
    <img
      loading="lazy"
      src={book.imageUrl}
      alt={`${book.title} 표지`}
      onError={() => setMissing(true)}
      className={cn(frame, 'h-auto')}
    />
  )
}

function NoCover({ title, className }: { title: string; className: string }) {
  return (
    <svg viewBox="0 0 120 180" role="img" aria-label={`${title} 표지 없음`} className={cn(className, 'h-auto')}>
      <path
        d="M60 76c-7-5-16-7-26-7v36c10 0 19 2 26 7 7-5 16-7 26-7V69c-10 0-19 2-26 7Zm0 0v36"
        fill="none"
        stroke="var(--input)"
        strokeWidth="4"
        strokeLinejoin="round"
      />
    </svg>
  )
}
