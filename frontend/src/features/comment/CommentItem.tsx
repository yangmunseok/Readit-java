import { useState } from 'react'
import { ThumbsUp } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { cn } from '@/lib/utils'
import { type Comment, useDeleteComment, useToggleLike, useUpdateComment } from './api'
import { CommentForm } from './CommentForm'
import { Stars } from './Stars'

export function CommentItem({ comment }: { comment: Comment }) {
  const [mode, setMode] = useState<'view' | 'edit' | 'delete'>('view')
  const update = useUpdateComment(comment)
  const remove = useDeleteComment(comment)
  const like = useToggleLike(comment)
  const error = remove.error ?? like.error

  if (mode === 'edit') {
    return (
      <li className="border-b py-7">
        <CommentForm
          label="리뷰 수정"
          submitLabel="저장"
          initial={comment}
          pending={update.isPending}
          error={update.error}
          onSubmit={({ content, score }) =>
            update.mutate({ content, score }, { onSuccess: () => setMode('view') })
          }
          onCancel={() => {
            update.reset()
            setMode('view')
          }}
        />
      </li>
    )
  }

  return (
    <li className="border-b py-7">
      <div className="flex flex-wrap items-center gap-x-4 gap-y-1">
        <span className="font-bold">{comment.commenterName}</span>
        <Stars score={comment.score} />
      </div>
      <p className="mt-3 max-w-[70ch] leading-relaxed whitespace-pre-line">{comment.content}</p>
      <div className="mt-4 flex flex-wrap items-center gap-2">
        <Button
          variant="outline"
          size="sm"
          aria-label={`좋아요 ${comment.likes}개`}
          aria-pressed={comment.liked}
          disabled={like.isPending}
          onClick={() => like.mutate()}
          className={cn(comment.liked && 'border-primary bg-accent text-primary')}
        >
          <ThumbsUp className={cn('size-4', comment.liked && 'fill-leaf')} />
          {comment.likes}
        </Button>
        {comment.mine && mode === 'view' && (
          <>
            <Button variant="ghost" size="sm" className="ml-auto" onClick={() => setMode('edit')}>
              수정
            </Button>
            <Button variant="ghost" size="sm" onClick={() => setMode('delete')}>
              삭제
            </Button>
          </>
        )}
        {mode === 'delete' && (
          <div className="flex w-full flex-wrap items-center gap-2 sm:ml-auto sm:w-auto">
            <span className="text-sm">이 리뷰를 삭제할까요?</span>
            <Button variant="destructive" size="sm" disabled={remove.isPending} onClick={() => remove.mutate()}>
              삭제하기
            </Button>
            <Button variant="outline" size="sm" onClick={() => setMode('view')}>
              취소
            </Button>
          </div>
        )}
      </div>
      {error && (
        <p role="alert" className="mt-2 text-destructive">
          {error.message}
        </p>
      )}
    </li>
  )
}
