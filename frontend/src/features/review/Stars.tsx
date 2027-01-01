import { useId } from 'react'
import { Star } from 'lucide-react'
import { cn } from '@/lib/utils'

const SCORES = [1, 2, 3, 4, 5]

export function StarIcon({ filled, className }: { filled: boolean; className: string }) {
  return (
    <Star
      aria-hidden="true"
      className={cn('shrink-0 stroke-none', filled ? 'fill-star' : 'fill-input', className)}
    />
  )
}

/** 4.3점처럼 소수면 마지막 별을 그만큼만 채운다. */
export function Stars({ score, className = 'size-4' }: { score: number; className?: string }) {
  const row = (filled: boolean) => SCORES.map((value) => <StarIcon key={value} filled={filled} className={className} />)
  return (
    <span role="img" aria-label={`별점 5점 만점에 ${score}점`} className="relative inline-flex">
      {row(false)}
      <span className="absolute inset-y-0 left-0 flex overflow-hidden" style={{ width: `${(score / 5) * 100}%` }}>
        {row(true)}
      </span>
    </span>
  )
}

export function StarInput({ value, onChange }: { value: number | null; onChange: (score: number) => void }) {
  const name = useId()
  return (
    <fieldset className="-ml-1 flex">
      <legend className="sr-only">별점</legend>
      {SCORES.map((score) => (
        <label
          key={score}
          className="cursor-pointer rounded-md p-0.5 has-focus-visible:ring-2 has-focus-visible:ring-ring"
        >
          <input
            type="radio"
            name={name}
            checked={value === score}
            onChange={() => onChange(score)}
            className="sr-only"
          />
          <span className="sr-only">{score}점</span>
          <StarIcon filled={score <= (value ?? 0)} className="size-9" />
        </label>
      ))}
    </fieldset>
  )
}
