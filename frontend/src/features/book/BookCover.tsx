import { useState } from 'react'
import { cn } from '@/lib/utils'
import type { Book } from './api'

/** 표지 이미지가 없거나 열리지 않으면 제목으로 표지를 대신한다. */
export function BookCover({ book, className }: { book: Book; className?: string }) {
  const [failed, setFailed] = useState(false)
  // 흰 표지가 배경에 묻히지 않게 옅은 테두리를 두른다.
  const frame = cn('rounded-sm border border-black/10', className)

  if (!book.imageUrl || failed) {
    return (
      <div className={cn(frame, '@container flex aspect-2/3 overflow-hidden bg-muted text-muted-foreground')}>
        <span className="m-1.5 line-clamp-5 text-[0.625rem] leading-snug font-bold @min-[6rem]:m-4 @min-[6rem]:text-base">
          {book.title}
        </span>
      </div>
    )
  }
  return (
    <img
      src={book.imageUrl}
      alt={`${book.title} 표지`}
      onError={() => setFailed(true)}
      className={cn(frame, 'h-auto bg-muted')}
    />
  )
}
