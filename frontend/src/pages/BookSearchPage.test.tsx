import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { beforeEach, expect, test, vi } from 'vitest'
import type { Book } from '@/features/catalog/api'
import { BookSearchPage } from './BookSearchPage'

const almond = { isbn13: '9788936434267', title: '아몬드', author: '손원평', publisher: '창비', publicationYear: '2017' } as Book

let requests: string[]
let respond: () => Response

function renderPage(address: string) {
  render(
    <QueryClientProvider client={new QueryClient({ defaultOptions: { queries: { retry: false } } })}>
      <MemoryRouter initialEntries={[address]}>
        <BookSearchPage />
      </MemoryRouter>
    </QueryClientProvider>,
  )
}

beforeEach(() => {
  requests = []
  respond = () => Response.json({ books: [almond], totalPages: 1 })
  vi.stubGlobal('fetch', async (url: string) => {
    if (url === '/api/me') return new Response(null, { status: 204 })
    requests.push(url)
    return respond()
  })
})

test('검색어로 찾은 책을 상세 화면으로 연결하고, 검색창에 검색어를 남긴다', async () => {
  renderPage('/books?query=아몬드')

  const results = await screen.findByRole('list', { name: '검색 결과' })
  expect(within(results).getByRole('link', { name: /아몬드/ })).toHaveAttribute('href', '/books/9788936434267')
  expect(within(results).getByText('손원평 · 창비 · 2017')).toBeInTheDocument()
  expect(screen.getByRole('textbox', { name: '도서 검색' })).toHaveValue('아몬드')
  expect(screen.queryByRole('navigation', { name: '페이지' })).not.toBeInTheDocument()
})

test('페이지 번호를 눌러도 특수문자가 든 검색어가 유지된다', async () => {
  respond = () => Response.json({ books: [almond], totalPages: 50 })
  renderPage('/books?query=C%26C%2B%2B&pageNo=10')

  const pages = within(await screen.findByRole('navigation', { name: '페이지' }))
  expect(requests).toEqual(['/api/books?query=C%26C%2B%2B&page=10'])
  expect(pages.getAllByRole('link').map((link) => link.textContent)).toEqual(['', '8', '9', '10', '11', '12', ''])
  expect(pages.getByRole('link', { current: 'page' })).toHaveTextContent('10')
  expect(pages.getByRole('link', { name: '다음 페이지' })).toHaveAttribute('href', '/books?query=C%26C%2B%2B&pageNo=11')
})

test.each([
  ['1', ['1', '2', '3', '']],
  ['3', ['', '1', '2', '3']],
  ['abc', ['1', '2', '3', '']],
  ['-1', ['1', '2', '3', '']],
])('pageNo가 %s일 때 있는 페이지만 보여준다', async (pageNo, expected) => {
  respond = () => Response.json({ books: [almond], totalPages: 3 })
  renderPage(`/books?query=a&pageNo=${pageNo}`)

  const pages = within(await screen.findByRole('navigation', { name: '페이지' }))
  expect(pages.getAllByRole('link').map((link) => link.textContent)).toEqual(expected)
})

test('13자리 ISBN이 없는 책은 상세 화면으로 연결하지 않는다', async () => {
  respond = () => Response.json({ books: [{ ...almond, isbn13: '8936434268' }], totalPages: 1 })
  renderPage('/books?query=아몬드')

  const results = await screen.findByRole('list', { name: '검색 결과' })
  expect(within(results).getByRole('heading', { name: '아몬드' })).toBeInTheDocument()
  expect(within(results).queryByRole('link')).not.toBeInTheDocument()
})

test('결과가 없으면 다음에 할 일을 알려준다', async () => {
  respond = () => Response.json({ books: [], totalPages: 0 })
  renderPage('/books?query=없는책')

  expect(await screen.findByText(/검색 결과가 없어요/)).toBeInTheDocument()
  expect(screen.getByRole('link', { name: '인기 도서 둘러보기' })).toBeInTheDocument()
})

test('검색어가 없으면 요청하지 않고 입력을 안내한다', () => {
  renderPage('/books?query=%20')

  expect(screen.getByText(/제목이나 저자를 입력해 주세요/)).toBeInTheDocument()
  expect(requests).toEqual([])
})

test('실패하면 다시 불러올 수 있다', async () => {
  respond = () => Response.json({ detail: '도서 정보를 불러오지 못했습니다.' }, { status: 502 })
  renderPage('/books?query=아몬드')
  expect(await screen.findByRole('alert')).toHaveTextContent('도서 정보를 불러오지 못했습니다.')

  respond = () => Response.json({ books: [almond], totalPages: 1 })
  await userEvent.click(screen.getByRole('button', { name: '다시 불러오기' }))
  expect(await screen.findByRole('list', { name: '검색 결과' })).toBeInTheDocument()
})
