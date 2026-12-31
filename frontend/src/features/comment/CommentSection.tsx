import { useState } from 'react'
import { Prompt } from '@/components/Prompt'
import { useMe } from '@/features/user/api'
import { LoginLink } from '@/features/user/LoginLink'
import { useComments, useCreateComment } from './api'
import { CommentForm } from './CommentForm'
import { CommentItem } from './CommentItem'

export function CommentSection({ isbn13 }: { isbn13: string }) {
  const { data: me } = useMe()
  const comments = useComments(isbn13)
  const create = useCreateComment(isbn13)
  // 등록에 성공하면 key를 바꿔 빈 입력칸으로 되돌린다.
  const [formKey, setFormKey] = useState(0)

  return (
    <div>
      {me && (
        <CommentForm
          key={formKey}
          label="리뷰 내용"
          submitLabel="리뷰 등록"
          pending={create.isPending}
          error={create.error}
          onSubmit={(input) => create.mutate(input, { onSuccess: () => setFormKey((key) => key + 1) })}
        />
      )}
      {me === null && (
        <Prompt action={<LoginLink>로그인</LoginLink>}>리뷰를 쓰려면 로그인해 주세요.</Prompt>
      )}

      {comments.isPending && <p className="mt-8 text-muted-foreground">리뷰를 불러오는 중이에요.</p>}
      {comments.error && (
        <p role="alert" className="mt-8 text-destructive">
          {comments.error.message}
        </p>
      )}
      {comments.data?.length === 0 && <p className="mt-8">아직 리뷰가 없어요. 첫 리뷰를 남겨 보세요.</p>}
      {comments.data && comments.data.length > 0 && (
        <ul className="mt-6">
          {comments.data.map((comment) => (
            <CommentItem key={comment.id} comment={comment} />
          ))}
        </ul>
      )}
    </div>
  )
}
