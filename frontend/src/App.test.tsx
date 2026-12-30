import { render, screen } from '@testing-library/react'
import { expect, test, vi } from 'vitest'
import { App } from './App'

test('/app에서 로그인한 사용자의 이름을 보여준다', async () => {
  vi.stubGlobal(
    'fetch',
    vi.fn(async () => Response.json({ id: 1, name: '독자' })),
  )
  window.history.pushState({}, '', '/app')

  render(<App />)

  expect(await screen.findByText('독자님, React 화면이 준비됐습니다.')).toBeInTheDocument()
})
