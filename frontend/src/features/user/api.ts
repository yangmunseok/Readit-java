import { useQuery } from '@tanstack/react-query'
import { api } from '@/lib/api'

export type User = { id: number; name: string }

export function useMe() {
  return useQuery({ queryKey: ['me'], queryFn: () => api.get<User>('/api/me') })
}
