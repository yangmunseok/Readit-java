import type { ReactNode } from 'react'

/** 로그인하지 않은 사람이 보는 화면의 틀. 로고와 제목만 있고, 로그인해야 쓸 수 있는 머리글은 없다. */
export function AuthLayout({ title, children }: { title: string; children: ReactNode }) {
  return (
    <main className="mx-auto w-full max-w-sm px-5 py-12 sm:px-0 md:py-24">
      <title>{`${title} - Readit`}</title>
      <p className="text-center text-3xl font-bold tracking-tighter text-primary">Readit</p>
      <h1 className="mt-10 text-xl md:text-[1.375rem]">{title}</h1>
      {children}
    </main>
  )
}
