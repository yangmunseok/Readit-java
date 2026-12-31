import { useMutation, useQuery } from '@tanstack/react-query'
import { api } from '@/lib/api'
import { returnPath } from '@/lib/returnPath'

export type User = { id: number; name: string }

/** 로그인한 사용자. 로그인하지 않았으면 null이고, 확인하는 중이면 undefined다. */
export function useMe() {
  return useQuery({
    queryKey: ['me'],
    queryFn: async () => (await api.get<User | undefined>('/api/me')) ?? null,
    staleTime: Infinity,
  })
}

export type LoginInput = { username: string; password: string }
export type SignupInput = { email: string; name: string; password: string }

// 로그인하면 세션과 CSRF 토큰이 바뀌므로 화면을 새로 연다.
const openReturnPage = () => window.location.assign(returnPath())

export function useLogin() {
  return useMutation({
    // Spring Security의 폼 로그인은 JSON이 아니라 폼 형식을 받는다.
    mutationFn: (input: LoginInput) => api.post<void>('/api/login', new URLSearchParams(input)),
    onSuccess: openReturnPage,
  })
}

/** 가입하면 서버가 바로 로그인까지 한다. */
export function useSignup() {
  return useMutation({
    mutationFn: (input: SignupInput) => api.post<void>('/api/signup', input),
    onSuccess: openReturnPage,
  })
}
