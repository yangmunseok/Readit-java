import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api } from '@/lib/api'

export type Comment = {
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
export type CommentInput = { content: string; score: number | null }

const commentsKey = (isbn13: string) => ['comments', isbn13]

export function useComments(isbn13: string) {
  return useQuery({
    queryKey: commentsKey(isbn13),
    queryFn: () => api.get<Comment[]>(`/api/comments?${new URLSearchParams({ isbn13 })}`),
  })
}

/** 리뷰를 바꾸고, 성공하면 목록을 다시 불러온다. */
function useCommentMutation<T>(isbn13: string, mutationFn: (variables: T) => Promise<unknown>) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: commentsKey(isbn13) }),
  })
}

export function useCreateComment(isbn13: string) {
  return useCommentMutation(isbn13, (input: CommentInput) => api.post('/api/comments', { isbn13, ...input }))
}

export function useUpdateComment({ id, isbn13 }: Comment) {
  return useCommentMutation(isbn13, (input: CommentInput) => api.patch(`/api/comments/${id}`, input))
}

export function useDeleteComment({ id, isbn13 }: Comment) {
  return useCommentMutation<void>(isbn13, () => api.delete(`/api/comments/${id}`))
}

export function useToggleLike({ id, isbn13 }: Comment) {
  return useCommentMutation<void>(isbn13, () => api.post(`/api/comments/${id}/like`))
}
