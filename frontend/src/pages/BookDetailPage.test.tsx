import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { beforeEach, expect, test, vi } from 'vitest'
import type { Comment } from '@/features/comment/api'
import { BookDetailPage } from './BookDetailPage'

const ISBN = '9788936434267'
const mine: Comment = {
  id: 1,
  isbn13: ISBN,
  content: '내가 쓴 리뷰',
  score: 4,
  likes: 0,
  commenterName: '나',
  liked: false,
  mine: true,
}
const others: Comment = { ...mine, id: 2, content: '남이 쓴 리뷰', score: 5, commenterName: '남', mine: false }

let comments: Comment[]
let loggedIn: boolean
let requests: { method: string; url: string; body: unknown }[]

/** 리뷰를 메모리에 저장하는 가짜 서버. */
function fakeServer(url: string, init: RequestInit = {}): Response {
  const { method = 'GET' } = init
  const body = init.body ? JSON.parse(init.body as string) : undefined
  requests.push({ method, url, body })
  const id = Number(url.split('/')[3])

  if (url === '/api/me') {
    return loggedIn ? Response.json({ id: 1, name: '나' }) : new Response(null, { status: 204 })
  }
  if (url === '/api/csrf') return Response.json({ headerName: 'X-CSRF-TOKEN', token: 't' })
  if (url.startsWith(`/api/books/${ISBN}/libraries`)) {
    return Response.json(
      url.endsWith('dtlRegion=11010')
        ? [{ libName: '종로도서관', address: '종로구', tel: '02', homepage: 'javascript:alert(1)' }]
        : [],
    )
  }
  if (url === `/api/books/${ISBN}`) {
    return Response.json({ isbn13: ISBN, title: '아몬드', subtitle: '손원평 장편소설', author: '손원평', description: '한 소년의 이야기' })
  }
  if (url.startsWith('/api/books/')) return Response.json({ detail: '책을 찾을 수 없습니다.' }, { status: 404 })
  if (url.endsWith('/like')) {
    comments = comments.map((c) => (c.id === id ? { ...c, liked: true, likes: c.likes + 1 } : c))
    return Response.json({})
  }
  if (method === 'POST') {
    if (!body.score) return Response.json({ detail: '별점을 선택해 주세요.' }, { status: 400 })
    comments = [...comments, { ...mine, ...body, id: 3 }]
    return Response.json({}, { status: 201 })
  }
  if (method === 'PATCH') {
    comments = comments.map((c) => (c.id === id ? { ...c, ...body } : c))
    return Response.json({})
  }
  if (method === 'DELETE') {
    comments = comments.filter((c) => c.id !== id)
    return new Response(null, { status: 204 })
  }
  return Response.json(comments)
}

function renderPage(isbn13 = ISBN) {
  render(
    <QueryClientProvider client={new QueryClient({ defaultOptions: { queries: { retry: false } } })}>
      <MemoryRouter initialEntries={[`/books/${isbn13}`]}>
        <Routes>
          <Route path="/books/:isbn13" element={<BookDetailPage />} />
        </Routes>
      </MemoryRouter>
    </QueryClientProvider>,
  )
  return userEvent.setup()
}

async function review(content: string) {
  return within((await screen.findByText(content)).closest('li')!)
}

beforeEach(() => {
  loggedIn = true
  comments = [mine, others]
  requests = []
  vi.stubGlobal('fetch', async (url: string, init?: RequestInit) => fakeServer(url, init))
})

test('책 정보와 평균 별점을 보여준다', async () => {
  renderPage()

  expect(await screen.findByRole('heading', { level: 1, name: '아몬드' })).toBeInTheDocument()
  expect(screen.getByText('손원평 장편소설')).toBeInTheDocument()
  expect(screen.getByText('한 소년의 이야기')).toBeInTheDocument()
  expect(await screen.findAllByText('4.5')).toHaveLength(2)
  expect(screen.getByText('리뷰 2개')).toBeInTheDocument()
})

test('없는 책이면 서버가 보낸 문구를 보여준다', async () => {
  renderPage('9780000000000')

  expect(await screen.findByRole('alert')).toHaveTextContent('책을 찾을 수 없습니다.')
})

test('시·군·구를 골라야 도서관을 찾고, 시·도를 바꾸면 다시 고르게 한다', async () => {
  const user = renderPage()
  const district = await screen.findByLabelText('시·군·구')
  expect(district).toBeDisabled()

  await user.selectOptions(screen.getByLabelText('시·도'), '서울특별시')
  expect(requests.some(({ url }) => url.includes('libraries'))).toBe(false)
  await user.selectOptions(district, '종로구')
  expect(await screen.findByText('종로도서관')).toBeInTheDocument()
  // http(s) 주소가 아니면 링크로 만들지 않는다.
  expect(screen.queryByRole('link', { name: '종로도서관' })).not.toBeInTheDocument()

  await user.selectOptions(screen.getByLabelText('시·도'), '부산광역시')
  expect(district).toHaveValue('')
  expect(screen.queryByText('종로도서관')).not.toBeInTheDocument()
  await user.selectOptions(district, '중구')
  expect(await screen.findByText(/이 책이 있는 도서관이 없어요/)).toBeInTheDocument()
  expect(requests.at(-1)?.url).toContain('region=21&dtlRegion=21010')
})

test('리뷰를 등록하면 목록에 나오고 입력칸이 비워진다', async () => {
  const user = renderPage()
  await user.type(await screen.findByLabelText('리뷰 내용'), '새 리뷰')

  await user.click(screen.getByRole('button', { name: '리뷰 등록' }))
  expect(await screen.findByRole('alert')).toHaveTextContent('별점을 선택해 주세요.')
  expect(screen.getByLabelText('리뷰 내용')).toHaveValue('새 리뷰')

  await user.click(screen.getByRole('radio', { name: '3점' }))
  await user.click(screen.getByRole('button', { name: '리뷰 등록' }))
  await review('새 리뷰')
  expect(screen.getByLabelText('리뷰 내용')).toHaveValue('')
  expect(requests.findLast(({ method }) => method === 'POST')?.body).toEqual({
    isbn13: ISBN,
    content: '새 리뷰',
    score: 3,
  })
})

test('내 리뷰만 고치거나 지울 수 있다', async () => {
  const user = renderPage()
  expect((await review('남이 쓴 리뷰')).queryByRole('button', { name: '수정' })).not.toBeInTheDocument()

  await user.click((await review('내가 쓴 리뷰')).getByRole('button', { name: '수정' }))
  const input = screen.getByLabelText('리뷰 수정')
  await user.clear(input)
  await user.type(input, '고친 리뷰')
  await user.click(screen.getByRole('button', { name: '저장' }))

  await user.click((await review('고친 리뷰')).getByRole('button', { name: '삭제' }))
  expect(requests.some(({ method }) => method === 'DELETE')).toBe(false)
  await user.click(screen.getByRole('button', { name: '삭제하기' }))
  await vi.waitFor(() => expect(screen.queryByText('고친 리뷰')).not.toBeInTheDocument())
  expect(screen.getByText('남이 쓴 리뷰')).toBeInTheDocument()
})

test('좋아요를 누르면 눌린 상태와 개수가 바뀐다', async () => {
  const user = renderPage()

  await user.click((await review('남이 쓴 리뷰')).getByRole('button', { name: '좋아요 0개' }))

  expect(await screen.findByRole('button', { name: '좋아요 1개' })).toHaveAttribute('aria-pressed', 'true')
})

test('로그인하지 않았으면 리뷰는 읽을 수 있지만, 쓰는 칸 대신 로그인을 안내한다', async () => {
  loggedIn = false
  comments = [others]
  renderPage()

  expect(await screen.findByText('남이 쓴 리뷰')).toBeInTheDocument()
  expect(await screen.findByText('리뷰를 쓰려면 로그인해 주세요.')).toBeInTheDocument()
  expect(screen.queryByRole('textbox', { name: '리뷰 내용' })).not.toBeInTheDocument()
})
