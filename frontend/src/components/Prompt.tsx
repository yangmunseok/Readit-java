import type { ReactNode } from 'react'
import { Button } from '@/components/ui/button'

/** 옅은 바탕의 한 줄 안내와, 다음에 할 일로 가는 링크(action). */
export function Prompt({ action, children }: { action: ReactNode; children: ReactNode }) {
  return (
    <div className="flex flex-col items-start gap-4 rounded-lg bg-muted px-6 py-6 sm:flex-row sm:items-center sm:justify-between">
      <p>{children}</p>
      <Button asChild variant="outline" size="sm">
        {action}
      </Button>
    </div>
  )
}
