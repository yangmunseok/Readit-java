import { useId } from 'react'
import { Star } from 'lucide-react'
import { cn } from '@/lib/utils'

const SCORES = [1, 2, 3, 4, 5]

export function StarIcon({ filled, className }: { filled: boolean; className: string }) {
  return <Star aria-hidden="true" className={cn('text-ink', filled ? 'fill-lemon' : 'fill-white opacity-40', className)} />
}

export function Stars({ score }: { score: number }) {
  return (
    <span role="img" aria-label={`별점 5점 만점에 ${score}점`} className="inline-flex gap-0.5">
      {SCORES.map((value) => (
        <StarIcon key={value} filled={value <= score} className="size-5" />
      ))}
    </span>
  )
}

export function StarInput({ value, onChange }: { value: number | null; onChange: (score: number) => void }) {
  const name = useId()
  return (
    <fieldset className="flex">
      <legend className="sr-only">별점</legend>
      {SCORES.map((score) => (
        <label
          key={score}
          className="cursor-pointer rounded-full p-1 has-focus-visible:ring-3 has-focus-visible:ring-ring/40"
        >
          <input
            type="radio"
            name={name}
            checked={value === score}
            onChange={() => onChange(score)}
            className="sr-only"
          />
          <span className="sr-only">{score}점</span>
          <StarIcon filled={score <= (value ?? 0)} className="size-8" />
        </label>
      ))}
    </fieldset>
  )
}
