import { skipToken, useQuery } from '@tanstack/react-query'
import { api } from '@/lib/api'

export type Book = {
  isbn13: string
  title: string
  subtitle: string | null
  author: string | null
  publisher: string | null
  publicationYear: string | null
  description: string | null
  imageUrl: string | null
  ranking: number | null
}

export type Library = {
  libName: string
  address: string | null
  tel: string | null
  homepage: string | null
  operationTime: string | null
  closed: string | null
}

export function useBook(isbn13: string) {
  return useQuery({
    queryKey: ['books', isbn13],
    queryFn: () => api.get<Book>(`/api/books/${encodeURIComponent(isbn13)}`),
    staleTime: Infinity,
  })
}

export type SearchResult = { books: Book[]; totalPages: number }

export function useSearchBooks(query: string, page: number) {
  return useQuery({
    queryKey: ['books', 'search', query, page],
    queryFn: () => api.get<SearchResult>(`/api/books?${new URLSearchParams({ query, page: String(page) })}`),
    staleTime: Infinity,
  })
}

/** 대출이 많은 순서로 100권. 순위는 하루에 한 번 바뀐다. 분야를 아직 모르면 null을 넘겨 요청을 미룬다. */
export function usePopularBooks(category: string | null = 'TOTAL') {
  return useQuery({
    queryKey: ['books', 'popular', category],
    queryFn: category
      ? () => api.get<Book[]>(`/api/books/popular?${new URLSearchParams({ category })}`)
      : skipToken,
    staleTime: Infinity,
  })
}

export type Category = { code: string; name: string }

export function useCategories() {
  return useQuery({
    queryKey: ['books', 'categories'],
    queryFn: () => api.get<Category[]>('/api/books/categories'),
    staleTime: Infinity,
  })
}

/** 책을 조회할 때마다 달라지므로 화면을 열 때마다 다시 불러온다. */
export function useRecommendedBooks() {
  return useQuery({
    queryKey: ['recommendations'],
    queryFn: () => api.get<Book[]>('/api/recommendations'),
  })
}

/** 시·군·구를 고르기 전에는 요청하지 않는다. */
export function useLibraries(isbn13: string, region: string, district: string) {
  return useQuery({
    queryKey: ['books', isbn13, 'libraries', district],
    queryFn: district
      ? () =>
          api.get<Library[]>(
            `/api/books/${isbn13}/libraries?${new URLSearchParams({ region, dtlRegion: district })}`,
          )
      : skipToken,
    staleTime: Infinity,
  })
}
