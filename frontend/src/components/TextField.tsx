import { type ComponentProps, useId } from 'react'

/** 이름표가 위에 있는 한 줄 입력칸. */
export function TextField({ label, ...props }: { label: string } & Omit<ComponentProps<'input'>, 'id' | 'className'>) {
  const id = useId()
  return (
    <div>
      <label htmlFor={id} className="text-sm font-bold">
        {label}
      </label>
      <input
        id={id}
        className="mt-2 block h-12 w-full rounded-lg border border-input bg-background px-4 outline-none focus-visible:border-primary focus-visible:ring-3 focus-visible:ring-ring/40"
        {...props}
      />
    </div>
  )
}
