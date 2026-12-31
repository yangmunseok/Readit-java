import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { beforeEach, expect, test, vi } from 'vitest'
import { PopularBooksPage } from './PopularBooksPage'

const categories = [
  { code: 'TOTAL', name: '전체' },
  { code: 'LITERATURE', name: '문학' },
]
const books = [
  { isbn13: '9780000000001', title: '마법천자문 1', author: '저자', imageUrl: null, ranking: 1 },
  { isbn13: '9780000000002', title: '마법천자문 2', author: '저자', imageUrl: null, ranking: 2 },
]

let requests: string[]
let failing: string | undefined

function renderPage(address: string) {
  render(
    <QueryClientProvider client={new QueryClient({ defaultOptions: { queries: { retry: false } } })}>
      <MemoryRouter initialEntries={[address]}>
        <PopularBooksPage />
      </MemoryRouter>
    </QueryClientProvider>,
  )
}

beforeEach(() => {
  requests = []
  failing = undefined
  vi.stubGlobal('fetch', async (url: string) => {
    if (url === '/api/me') return new Response(null, { status: 204 })
    requests.push(url)
    if (failing && url.startsWith(failing)) {
      return Response.json({ detail: '도서 정보를 불러오지 못했습니다.' }, { status: 502 })
    }
    return Response.json(url === '/api/books/categories' ? categories : books)
  })
})

test('분야가 없으면 전체 순위를 보여주고 책을 상세 화면으로 연결한다', async () => {
  renderPage('/books/popular')

  const links = within(await screen.findByRole('list', { name: '인기 도서' })).getAllByRole('link')
  expect(links).toHaveLength(2)
  expect(links[1]).toHaveTextContent('2위마법천자문 2')
  expect(links[1]).toHaveAttribute('href', '/books/9780000000002')
  expect(await screen.findByRole('link', { name: '전체', current: 'page' })).toBeInTheDocument()
  expect(screen.getByRole('link', { name: '문학' })).toHaveAttribute(
    'href',
    `/books/popular?category=${encodeURIComponent('문학')}`,
  )
})

test('주소의 분야 이름으로 그 분야의 순위만 요청한다', async () => {
  renderPage('/books/popular?category=문학')

  await screen.findByRole('list', { name: '인기 도서' })
  expect(requests).toEqual(['/api/books/categories', '/api/books/popular?category=LITERATURE'])
  expect(screen.getByRole('link', { name: '문학', current: 'page' })).toBeInTheDocument()
})

test('ISBN과 순위가 같은 책도 모두 보여준다', async () => {
  const consoleError = vi.spyOn(console, 'error')
  vi.stubGlobal('fetch', async (url: string) =>
    Response.json(url === '/api/books/categories' ? categories : [books[0], books[0], books[1]]),
  )
  renderPage('/books/popular')

  expect(within(await screen.findByRole('list', { name: '인기 도서' })).getAllByRole('listitem')).toHaveLength(3)
  expect(consoleError).not.toHaveBeenCalled()
})

test('모르는 분야면 전체 순위를 보여준다', async () => {
  renderPage('/books/popular?category=없는분야')

  await screen.findByRole('list', { name: '인기 도서' })
  expect(requests).toContain('/api/books/popular?category=TOTAL')
  expect(screen.getByRole('link', { name: '전체', current: 'page' })).toBeInTheDocument()
})

test.each(['/api/books/categories', '/api/books/popular'])('%s 요청이 실패하면 다시 불러올 수 있다', async (path) => {
  failing = path
  renderPage('/books/popular?category=문학')
  expect(await screen.findByRole('alert')).toHaveTextContent('도서 정보를 불러오지 못했습니다.')

  failing = undefined
  await userEvent.click(screen.getByRole('button', { name: '다시 불러오기' }))
  expect(await screen.findByRole('list', { name: '인기 도서' })).toBeInTheDocument()
  expect(screen.queryByRole('alert')).not.toBeInTheDocument()
})
