import type { ReactNode } from 'react'
import { SiteHeader } from './SiteHeader'

/** 보여줄 내용이 없을 때 쓰는 화면. 가운데에 안내와 버튼만 둔다. */
export function Notice({ children }: { children: ReactNode }) {
  return (
    <>
      <SiteHeader />
      <main className="flex flex-col items-center gap-5 px-5 py-40 text-center">{children}</main>
    </>
  )
}
