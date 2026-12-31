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
      <li className="border-b py-6">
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
    <li className="border-b py-6">
      <Stars score={comment.score} />
      <p className="mt-2 max-w-[70ch] leading-relaxed whitespace-pre-line">{comment.content}</p>
      <div className="mt-3 flex flex-wrap items-center gap-1">
        <span className="mr-auto text-sm text-muted-foreground">{comment.commenterName}</span>
        {comment.mine && mode === 'view' && (
          <>
            <Button variant="ghost" size="sm" className="text-muted-foreground" onClick={() => setMode('edit')}>
              수정
            </Button>
            <Button variant="ghost" size="sm" className="text-muted-foreground" onClick={() => setMode('delete')}>
              삭제
            </Button>
          </>
        )}
        <Button
          variant="outline"
          size="sm"
          aria-label={`좋아요 ${comment.likes}개`}
          aria-pressed={comment.liked}
          disabled={like.isPending}
          onClick={() => like.mutate()}
          className={cn(comment.liked && 'border-primary text-primary')}
        >
          <ThumbsUp className={cn('size-4', comment.liked && 'fill-primary/20')} />
          {comment.likes}
        </Button>
        {mode === 'delete' && (
          <div className="mt-2 flex w-full flex-wrap items-center justify-end gap-2">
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
