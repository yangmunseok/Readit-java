import type { ComponentProps } from 'react'
import { rememberPage } from '@/lib/returnPath'

/** 로그인 화면으로 가는 링크. 로그인하면 지금 화면으로 돌아온다. */
export function LoginLink(props: Omit<ComponentProps<'a'>, 'href' | 'onClick'>) {
  return <a {...props} href="/login" onClick={rememberPage} />
}
