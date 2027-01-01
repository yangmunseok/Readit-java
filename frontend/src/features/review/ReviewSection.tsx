import { useState } from 'react'
import { Prompt } from '@/components/Prompt'
import { useMe } from '@/features/user/api'
import { LoginLink } from '@/features/user/LoginLink'
import { useReviews, useCreateReview } from './api'
import { ReviewForm } from './ReviewForm'
import { ReviewItem } from './ReviewItem'

export function ReviewSection({ isbn13 }: { isbn13: string }) {
  const { data: me } = useMe()
  const reviews = useReviews(isbn13)
  const create = useCreateReview(isbn13)
  // 등록에 성공하면 key를 바꿔 빈 입력칸으로 되돌린다.
  const [formKey, setFormKey] = useState(0)

  return (
    <div>
      {me && (
        <ReviewForm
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

      {reviews.isPending && <p className="mt-8 text-muted-foreground">리뷰를 불러오는 중이에요.</p>}
      {reviews.error && (
        <p role="alert" className="mt-8 text-destructive">
          {reviews.error.message}
        </p>
      )}
      {reviews.data?.length === 0 && <p className="mt-8">아직 리뷰가 없어요. 첫 리뷰를 남겨 보세요.</p>}
      {reviews.data && reviews.data.length > 0 && (
        <ul className="mt-6">
          {reviews.data.map((review) => (
            <ReviewItem key={review.id} review={review} />
          ))}
        </ul>
      )}
    </div>
  )
}
