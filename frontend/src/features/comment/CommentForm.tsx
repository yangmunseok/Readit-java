import { type FormEvent, useState } from 'react'
import { Button } from '@/components/ui/button'
import type { CommentInput } from './api'
import { StarInput } from './Stars'

const MAX_LENGTH = 255

type Props = {
  label: string
  submitLabel: string
  initial?: CommentInput
  pending: boolean
  error: Error | null
  onSubmit: (input: CommentInput) => void
  onCancel?: () => void
}

export function CommentForm({ label, submitLabel, initial, pending, error, onSubmit, onCancel }: Props) {
  const [score, setScore] = useState(initial?.score ?? null)
  const [content, setContent] = useState(initial?.content ?? '')

  function submit(event: FormEvent) {
    event.preventDefault()
    onSubmit({ content, score })
  }

  return (
    <form onSubmit={submit}>
      <StarInput value={score} onChange={setScore} />
      <div className="mt-3 rounded-lg border border-input focus-within:border-primary">
        <textarea
          aria-label={label}
          placeholder="기억에 남는 장면이나 추천하고 싶은 사람을 적어 보세요."
          value={content}
          maxLength={MAX_LENGTH}
          rows={3}
          onChange={(event) => setContent(event.target.value)}
          className="block w-full resize-none bg-transparent px-4 pt-4 leading-relaxed outline-none placeholder:text-muted-foreground"
        />
        <div className="flex items-center justify-end gap-2 p-3 pl-4">
          <span className="mr-auto text-sm text-muted-foreground">
            {content.length}/{MAX_LENGTH}
          </span>
          {onCancel && (
            <Button type="button" variant="outline" size="sm" onClick={onCancel}>
              취소
            </Button>
          )}
          <Button size="sm" disabled={pending}>{submitLabel}</Button>
        </div>
      </div>
      {error && (
        <p role="alert" className="mt-3 text-destructive">
          {error.message}
        </p>
      )}
    </form>
  )
}
