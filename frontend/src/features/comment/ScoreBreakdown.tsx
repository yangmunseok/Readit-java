import { useComments } from './api'
import { StarIcon } from './Stars'

/** 평균 별점과 점수별 리뷰 수. 리뷰가 없으면 아무것도 보여주지 않는다. */
export function ScoreBreakdown({ isbn13 }: { isbn13: string }) {
  const { data: comments } = useComments(isbn13)
  if (!comments?.length) {
    return null
  }
  const average = comments.reduce((sum, { score }) => sum + score, 0) / comments.length

  return (
    <div className="mt-6">
      <p className="flex items-center gap-3">
        <StarIcon filled className="size-11" />
        <span className="font-heading text-5xl">{average.toFixed(1)}</span>
      </p>
      <ul className="mt-5 space-y-2">
        {[5, 4, 3, 2, 1].map((score) => {
          const count = comments.filter((comment) => comment.score === score).length
          return (
            <li key={score} className="flex items-center gap-3 text-sm">
              <span className="w-7 shrink-0">{score}점</span>
              <span className="h-3 flex-1 overflow-hidden rounded-full bg-muted">
                <span
                  className="block h-full rounded-full bg-leaf"
                  style={{ width: `${(count / comments.length) * 100}%` }}
                />
              </span>
              <span className="w-9 shrink-0 text-right text-muted-foreground">{count}명</span>
            </li>
          )
        })}
      </ul>
    </div>
  )
}
