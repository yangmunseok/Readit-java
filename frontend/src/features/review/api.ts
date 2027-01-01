import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api } from '@/lib/api'

export type Review = {
  id: number
  isbn13: string
  content: string
  score: number
  likes: number
  commenterName: string
  liked: boolean
  mine: boolean
}

/** 별점을 고르지 않았으면 score가 null이고, 서버가 오류 문구로 알려준다. */
export type ReviewInput = { content: string; score: number | null }

const reviewsKey = (isbn13: string) => ['comments', isbn13]

export function useReviews(isbn13: string) {
  return useQuery({
    queryKey: reviewsKey(isbn13),
    queryFn: () => api.get<Review[]>(`/api/comments?${new URLSearchParams({ isbn13 })}`),
  })
}

/** 리뷰를 바꾸고, 성공하면 목록을 다시 불러온다. */
function useReviewMutation<T>(isbn13: string, mutationFn: (variables: T) => Promise<unknown>) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: reviewsKey(isbn13) }),
  })
}

export function useCreateReview(isbn13: string) {
  return useReviewMutation(isbn13, (input: ReviewInput) => api.post('/api/comments', { isbn13, ...input }))
}

export function useUpdateReview({ id, isbn13 }: Review) {
  return useReviewMutation(isbn13, (input: ReviewInput) => api.patch(`/api/comments/${id}`, input))
}

export function useDeleteReview({ id, isbn13 }: Review) {
  return useReviewMutation<void>(isbn13, () => api.delete(`/api/comments/${id}`))
}

export function useToggleLike({ id, isbn13 }: Review) {
  return useReviewMutation<void>(isbn13, () => api.post(`/api/comments/${id}/like`))
}
