import { useState } from 'react'
import { cn } from '@/lib/utils'
import type { Book } from './api'

/** 표지 이미지가 없거나 열리지 않으면 제목으로 표지를 대신한다. */
export function BookCover({ book, className }: { book: Book; className?: string }) {
  const [failed, setFailed] = useState(false)
  const frame = cn('rounded-md border-2 border-ink shadow-sticker', className)

  if (!book.imageUrl || failed) {
    return (
      <div className={cn(frame, 'flex aspect-2/3 items-center bg-lemon p-5')}>
        <span className="line-clamp-6 font-heading text-2xl">{book.title}</span>
      </div>
    )
  }
  return (
    <img
      src={book.imageUrl}
      alt={`${book.title} 표지`}
      onError={() => setFailed(true)}
      className={cn(frame, 'h-auto bg-white')}
    />
  )
}
