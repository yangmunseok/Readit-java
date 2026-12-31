import type { FormEvent } from 'react'
import { TextField } from '@/components/TextField'
import { Button } from '@/components/ui/button'
import { useSignup } from '@/features/user/api'
import { AuthLayout } from '@/features/user/AuthLayout'

export function SignupPage() {
  const signup = useSignup()

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    signup.mutate({
      email: String(form.get('email')),
      name: String(form.get('name')),
      password: String(form.get('password')),
    })
  }

  return (
    <AuthLayout title="회원가입">
      <form method="post" onSubmit={submit} className="mt-6 space-y-5">
        <TextField label="이메일" name="email" type="email" autoComplete="email" required />
        <TextField label="사용자 이름" name="name" autoComplete="username" autoCapitalize="none" required />
        <TextField label="비밀번호" name="password" type="password" autoComplete="new-password" required />
        {signup.error && (
          <p role="alert" className="text-sm text-destructive">
            {signup.error.message}
          </p>
        )}
        <Button className="w-full" disabled={signup.isPending || signup.isSuccess}>
          회원가입
        </Button>
      </form>
      <p className="mt-5 text-center text-sm text-muted-foreground">
        이미 계정이 있나요?{' '}
        <a href="/login" className="font-bold text-foreground underline underline-offset-4 hover:text-primary">
          로그인
        </a>
      </p>
    </AuthLayout>
  )
}
