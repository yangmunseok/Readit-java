import type { ReactNode } from 'react'
import { Cloud, Hills, PineTree, RoundTree } from '@/components/illustrations'
import { cn } from '@/lib/utils'

type Props = { id?: string; tone?: 'white' | 'sky'; children: ReactNode }

/**
 * 화면 폭 전체를 쓰는 영역. 성격이 다른 내용은 다른 Band에 담고, white와 sky를 번갈아 써서 구분한다.
 */
export function Band({ id, tone = 'white', children }: Props) {
  const sky = tone === 'sky'
  return (
    <section
      id={id}
      className={cn('relative overflow-clip', sky ? 'bg-linear-to-b from-sky via-cream to-cream' : 'bg-background')}
    >
      {sky && (
        <>
          <Cloud className="absolute top-10 left-[3%] w-40 md:w-56" />
          <Cloud className="absolute top-28 left-[24%] hidden w-32 md:block" />
          <Cloud className="absolute top-8 right-[22%] hidden w-40 md:block" />
          <Cloud className="absolute top-24 right-[2%] w-36 md:w-60" />
          <Hills className="absolute -bottom-px h-24 w-full md:h-32" />
          <RoundTree className="absolute bottom-10 left-[4%] w-14 md:w-18" />
          <PineTree className="absolute bottom-6 left-[9%] w-14 md:w-18" />
          <PineTree className="absolute right-[4%] bottom-8 w-14 md:w-20" color="var(--teal)" />
          <RoundTree className="absolute right-[10%] bottom-5 hidden w-16 md:block" color="#a5d27c" />
        </>
      )}
      <div
        className={cn(
          'relative mx-auto max-w-6xl px-5',
          sky ? 'pt-20 pb-48 md:pt-24 md:pb-60' : 'py-16 md:py-24',
        )}
      >
        {children}
      </div>
    </section>
  )
}
