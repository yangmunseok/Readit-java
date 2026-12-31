import { useComments } from './api'
import { StarIcon } from './Stars'

/** 리뷰의 평균 별점. 리뷰가 없으면 아무것도 보여주지 않는다. */
export function ScoreSummary({ isbn13 }: { isbn13: string }) {
  const { data: comments } = useComments(isbn13)
  if (!comments?.length) {
    return null
  }
  const average = comments.reduce((sum, { score }) => sum + score, 0) / comments.length
  const score = Number(average.toFixed(1))

  return (
    <p className="mt-3 flex items-center gap-1 text-sm">
      <StarIcon filled className="size-4" />
      <span className="sr-only">평균 별점</span>
      <span className="font-bold text-star">{score}</span>
      <span className="ml-1 text-muted-foreground">리뷰 {comments.length}개</span>
    </p>
  )
}
