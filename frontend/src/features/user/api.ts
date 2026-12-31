import { useMutation, useQuery } from '@tanstack/react-query'
import { api } from '@/lib/api'

export type User = { id: number; name: string }

/** 로그인한 사용자. */
export function useMe() {
  return useQuery({ queryKey: ['me'], queryFn: () => api.get<User>('/api/me'), staleTime: Infinity })
}

export type LoginInput = { username: string; password: string }
export type SignupInput = { email: string; name: string; password: string }

// 로그인하면 세션과 CSRF 토큰이 바뀌므로 홈을 새로 연다.
const openHome = () => window.location.assign('/')

export function useLogin() {
  return useMutation({
    // Spring Security의 폼 로그인은 JSON이 아니라 폼 형식을 받는다.
    mutationFn: (input: LoginInput) => api.post<void>('/api/login', new URLSearchParams(input)),
    onSuccess: openHome,
  })
}

/** 가입하면 서버가 바로 로그인까지 한다. */
export function useSignup() {
  return useMutation({
    mutationFn: (input: SignupInput) => api.post<void>('/api/signup', input),
    onSuccess: openHome,
  })
}
