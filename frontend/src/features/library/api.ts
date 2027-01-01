import { skipToken, useQuery } from '@tanstack/react-query'
import { api } from '@/lib/api'

export type Library = {
  libName: string
  address: string | null
  tel: string | null
  homepage: string | null
  operationTime: string | null
  closed: string | null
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
