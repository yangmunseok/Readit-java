import { render, screen } from '@testing-library/react'
import { afterEach, expect, test, vi } from 'vitest'
import { App } from './App'

vi.mock('@/pages/HomePage', () => ({
  HomePage: () => {
    throw new Error('화면을 그리지 못함')
  },
}))

afterEach(() => {
  // <title>은 React가 직접 지우므로 건드리지 않는다.
  document.querySelector('meta[name="error-status"]')?.remove()
  window.history.replaceState(null, '', '/')
  sessionStorage.clear()
  vi.unstubAllGlobals()
})

function open(address: string) {
  vi.stubGlobal('fetch', async () => new Response(null, { status: 204 }))
  window.history.replaceState(null, '', address)
  render(<App />)
}

test('없는 주소면 홈으로 가는 버튼과 함께 안내한다', () => {
  open('/none')
  expect(screen.getByRole('heading', { name: '페이지를 찾을 수 없어요' })).toBeInTheDocument()
  expect(screen.getByRole('link', { name: '홈으로 가기' })).toHaveAttribute('href', '/')
})

test.each([
  ['404', '페이지를 찾을 수 없어요'],
  ['500', '화면을 열지 못했어요'],
])('서버가 %s로 답했으면 원래 화면 대신 오류 화면을 보여준다', (status, title) => {
  const meta = document.createElement('meta')
  meta.name = 'error-status'
  meta.content = status
  document.head.append(meta)

  open('/login')
  expect(screen.getByRole('heading', { name: title })).toBeInTheDocument()
  expect(screen.queryByLabelText('비밀번호')).not.toBeInTheDocument()
})

test('소셜 로그인에 성공하면 로그인하기 전에 보던 화면으로 돌아간다', () => {
  sessionStorage.setItem('returnPath', '/none?query=a')
  open('/login/success')
  expect(window.location.pathname + window.location.search).toBe('/none?query=a')
})

test('화면을 그리다 오류가 나면 빈 화면 대신 안내한다', () => {
  vi.spyOn(console, 'error').mockImplementation(() => {})
  open('/')
  expect(screen.getByRole('heading', { name: '화면을 열지 못했어요' })).toBeInTheDocument()
})
