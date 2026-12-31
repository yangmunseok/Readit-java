import { useQuery } from '@tanstack/react-query'
import { api } from '@/lib/api'

export type User = { id: number; name: string }

/** 로그인한 사용자. */
export function useMe() {
  return useQuery({ queryKey: ['me'], queryFn: () => api.get<User>('/api/me'), staleTime: Infinity })
}
