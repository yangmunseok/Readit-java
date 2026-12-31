import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import type { ReactNode } from 'react'
import { MemoryRouter } from 'react-router'
import { afterEach, beforeEach, expect, test, vi } from 'vitest'
import { LoginPage } from './LoginPage'
import { SignupPage } from './SignupPage'

const fetchMock = vi.fn<typeof fetch>()
const assign = vi.fn()
let reply: () => Response

function renderPage(page: ReactNode, address = '/') {
  render(
    <QueryClientProvider client={new QueryClient()}>
      <MemoryRouter initialEntries={[address]}>{page}</MemoryRouter>
    </QueryClientProvider>,
  )
}

function sentTo(path: string) {
  return fetchMock.mock.calls.find(([url]) => url === path)?.[1]?.body
}

beforeEach(() => {
  sessionStorage.clear()
  reply = () => new Response(null, { status: 204 })
  assign.mockReset()
  fetchMock.mockReset()
  fetchMock.mockImplementation(async (url) =>
    url === '/api/csrf' ? Response.json({ headerName: 'X-CSRF-TOKEN', token: 't' }) : reply(),
  )
  vi.stubGlobal('fetch', fetchMock)
  // jsdom은 화면 이동을 지원하지 않는다.
  vi.stubGlobal('location', { assign })
})

afterEach(() => vi.unstubAllGlobals())

test('로그인하면 홈을 연다', async () => {
  renderPage(<LoginPage />)
  await userEvent.type(screen.getByLabelText('사용자 이름'), '독자')
  await userEvent.type(screen.getByLabelText('비밀번호'), 'p&ss')
  await userEvent.click(screen.getByRole('button', { name: '로그인' }))

  await waitFor(() => expect(assign).toHaveBeenCalledExactlyOnceWith('/'))
  expect(Object.fromEntries(sentTo('/api/login') as URLSearchParams)).toEqual({ username: '독자', password: 'p&ss' })
})

test('보던 화면이 있으면 로그인한 뒤 그 화면으로 돌아간다', async () => {
  sessionStorage.setItem('returnPath', '/books/9788936434267')
  renderPage(<LoginPage />)
  await userEvent.type(screen.getByLabelText('사용자 이름'), '독자')
  await userEvent.type(screen.getByLabelText('비밀번호'), 'pass')
  await userEvent.click(screen.getByRole('button', { name: '로그인' }))

  await waitFor(() => expect(assign).toHaveBeenCalledExactlyOnceWith('/books/9788936434267'))
})

test('로그인에 실패하면 이유를 보여주고 입력한 이름을 남긴다', async () => {
  reply = () => Response.json({ detail: '사용자 이름이나 비밀번호가 맞지 않습니다.' }, { status: 401 })
  renderPage(<LoginPage />, '/login?error=email_in_use')
  await userEvent.type(screen.getByLabelText('사용자 이름'), '독자')
  await userEvent.type(screen.getByLabelText('비밀번호'), 'wrong')
  await userEvent.click(screen.getByRole('button', { name: '로그인' }))

  await waitFor(() => expect(screen.getByRole('alert')).toHaveTextContent('비밀번호가 맞지 않습니다.'))
  expect(screen.getByLabelText('사용자 이름')).toHaveValue('독자')
  expect(screen.getByRole('button', { name: '로그인' })).toBeEnabled()
  expect(assign).not.toHaveBeenCalled()
})

test.each([
  ['email_in_use', '이미 가입된 이메일이에요'],
  ['email_required', '이메일 제공에 동의해야'],
  ['authorization_request_not_found', '로그인하지 못했어요'],
])('소셜 로그인이 %s로 실패하면 이유를 안내한다', (code, message) => {
  renderPage(<LoginPage />, `/login?error=${code}`)
  expect(screen.getByRole('alert')).toHaveTextContent(message)
})

test('카카오와 구글 로그인으로 연결한다', () => {
  renderPage(<LoginPage />)
  expect(screen.queryByRole('alert')).not.toBeInTheDocument()
  expect(screen.getByRole('link', { name: '카카오 로그인' })).toHaveAttribute('href', '/oauth2/authorization/kakao')
  expect(screen.getByRole('link', { name: 'Google로 로그인' })).toHaveAttribute('href', '/oauth2/authorization/google')
})

test('가입에 실패하면 이유를 보여주고, 고쳐서 가입하면 홈을 연다', async () => {
  reply = () => Response.json({ detail: '이미 가입된 이메일입니다.' }, { status: 409 })
  renderPage(<SignupPage />)
  await userEvent.type(screen.getByLabelText('이메일'), 'a@mail.com')
  await userEvent.type(screen.getByLabelText('사용자 이름'), '독자')
  await userEvent.type(screen.getByLabelText('비밀번호'), 'pass')
  await userEvent.click(screen.getByRole('button', { name: '회원가입' }))
  expect(await screen.findByRole('alert')).toHaveTextContent('이미 가입된 이메일입니다.')

  reply = () => new Response(null, { status: 204 })
  await userEvent.click(screen.getByRole('button', { name: '회원가입' }))
  await waitFor(() => expect(assign).toHaveBeenCalledExactlyOnceWith('/'))
  expect(JSON.parse(sentTo('/api/signup') as string)).toEqual({ email: 'a@mail.com', name: '독자', password: 'pass' })
})
