import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, expect, test, vi } from 'vitest'
import type { Book } from '@/features/book/api'
import { HomePage } from './HomePage'

const books = Array.from({ length: 12 }, (_, i) => ({
  isbn13: String(9780000000000 + i),
  title: `책 ${i + 1}`,
  author: '지은이',
  imageUrl: null,
  ranking: i + 1,
})) as Book[]

let recommended: Book[]
let popularFails: boolean

function fakeServer(url: string): Response {
  if (url === '/api/me') return Response.json({ id: 1, name: '독자' })
  if (url === '/api/recommendations') return Response.json(recommended)
  if (url === '/api/books/popular?category=TOTAL') {
    return popularFails
      ? Response.json({ detail: '도서 정보를 불러오지 못했습니다.' }, { status: 502 })
      : Response.json(books)
  }
  throw new Error(`준비하지 않은 요청: ${url}`)
}

function renderPage() {
  render(
    <QueryClientProvider client={new QueryClient({ defaultOptions: { queries: { retry: false } } })}>
      <HomePage />
    </QueryClientProvider>,
  )
}

beforeEach(() => {
  recommended = [{ ...books[0], isbn13: '9790000000001', title: '추천 책' }]
  popularFails = false
  vi.stubGlobal('fetch', async (url: string) => fakeServer(url))
})

test('순위가 높은 9권을 상세 화면으로 연결한다', async () => {
  renderPage()

  const ranking = await screen.findByRole('list', { name: '도서 랭킹' })
  const links = within(ranking).getAllByRole('link')
  expect(links).toHaveLength(9)
  expect(links[0]).toHaveAttribute('href', '/books/9780000000000')
  expect(links[0]).toHaveTextContent('1위')
  expect(screen.getByRole('link', { name: '랭킹 더보기' })).toHaveAttribute('href', '/books/popular')
})

test('검색어를 검색 화면으로 보낸다', () => {
  renderPage()

  const input = screen.getByRole('textbox', { name: '도서 검색' })
  expect(input).toHaveAttribute('name', 'query')
  expect(input.closest('form')).toHaveAttribute('action', '/books')
})

test('사용자의 이름과 함께 추천 도서를 보여준다', async () => {
  renderPage()

  expect(await screen.findByText(/독자님, 이런 책은 어떠세요/)).toBeInTheDocument()
  expect(screen.getByRole('link', { name: /추천 책/ })).toHaveAttribute('href', '/books/9790000000001')
})

test('추천 도서가 많으면 12권만 보여주고 버튼으로 모두 펼친다', async () => {
  recommended = Array.from({ length: 15 }, (_, i) => ({ ...books[0], isbn13: `979000000000${i}`, title: `추천 ${i + 1}` }))
  renderPage()

  await screen.findByRole('link', { name: /추천 12/ })
  expect(screen.queryByRole('link', { name: /추천 13/ })).not.toBeInTheDocument()

  await userEvent.click(screen.getByRole('button', { name: '추천 도서 더보기' }))
  expect(screen.getByRole('link', { name: /추천 15/ })).toBeInTheDocument()
})

test('추천할 책이 없으면 추천받는 방법을 알려준다', async () => {
  recommended = []
  renderPage()

  expect(await screen.findByText(/독자님에게 맞는 책을 추천해 드려요/)).toBeInTheDocument()
})

test('순위를 못 불러와도 나머지는 보이고, 다시 불러올 수 있다', async () => {
  popularFails = true
  renderPage()

  expect(await screen.findByRole('alert')).toHaveTextContent('도서 정보를 불러오지 못했습니다.')
  expect(await screen.findByRole('link', { name: /추천 책/ })).toBeInTheDocument()

  popularFails = false
  await userEvent.click(screen.getByRole('button', { name: '다시 불러오기' }))
  expect(await screen.findByRole('list', { name: '도서 랭킹' })).toBeInTheDocument()
})
