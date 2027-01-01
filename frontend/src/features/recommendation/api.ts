import { useQuery } from '@tanstack/react-query'
import type { Book } from '@/features/catalog/api'
import { api } from '@/lib/api'

/** 책을 조회할 때마다 달라지므로 화면을 열 때마다 다시 불러온다. */
export function useRecommendedBooks() {
  return useQuery({
    queryKey: ['recommendations'],
    queryFn: () => api.get<Book[]>('/api/recommendations'),
  })
}
