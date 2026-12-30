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
