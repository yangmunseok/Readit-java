import { useComments } from './api'
import { Stars } from './Stars'

/** 평균 별점과 점수별 리뷰 수. 리뷰가 없으면 아무것도 보여주지 않는다. */
export function ScoreBreakdown({ isbn13 }: { isbn13: string }) {
  const { data: comments } = useComments(isbn13)
  if (!comments?.length) {
    return null
  }
  const average = (comments.reduce((sum, { score }) => sum + score, 0) / comments.length).toFixed(1)

  return (
    <div className="mb-8 flex flex-col gap-6 border-b pb-8 sm:flex-row sm:items-center sm:justify-between">
      <div className="flex items-center gap-4">
        <span className="text-5xl font-bold tracking-tight">{average}</span>
        <div>
          <Stars score={Number(average)} className="size-5" />
          <p className="text-sm text-muted-foreground">{comments.length}명 평가</p>
        </div>
      </div>
      <ul className="space-y-1 text-sm text-muted-foreground sm:w-72">
        {[5, 4, 3, 2, 1].map((score) => {
          const count = comments.filter((comment) => comment.score === score).length
          return (
            <li key={score} className="flex items-center gap-3">
              <span className="w-7 shrink-0">{score}점</span>
              <span className="h-1.5 flex-1 overflow-hidden rounded-full bg-muted">
                <span className="block h-full bg-star" style={{ width: `${(count / comments.length) * 100}%` }} />
              </span>
              <span className="w-9 shrink-0 text-right">{count}명</span>
            </li>
          )
        })}
      </ul>
    </div>
  )
}
