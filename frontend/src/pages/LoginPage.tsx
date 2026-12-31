import type { FormEvent } from 'react'
import { useSearchParams } from 'react-router'
import { TextField } from '@/components/TextField'
import { Button } from '@/components/ui/button'
import { useLogin } from '@/features/user/api'
import { AuthLayout } from '@/features/user/AuthLayout'
import { SocialLogin } from '@/features/user/SocialLogin'

// 소셜 로그인에 실패하면 서버가 이유를 주소의 error에 넣어 보낸다. 코드는 CustomOidcUserService에 있다.
function socialLoginError(code: string | null) {
  switch (code) {
    case null:
      return undefined
    case 'email_in_use':
      return '이미 가입된 이메일이에요. 처음 가입한 방법으로 로그인해 주세요.'
    case 'email_required':
      return '이메일 제공에 동의해야 로그인할 수 있어요.'
    default:
      return '로그인하지 못했어요. 다시 시도해 주세요.'
  }
}

export function LoginPage() {
  const [params] = useSearchParams()
  const login = useLogin()
  // 이 화면에서 다시 로그인하면 전에 실패한 소셜 로그인 안내는 지운다.
  const error = login.isIdle ? socialLoginError(params.get('error')) : login.error?.message

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    login.mutate({ username: String(form.get('username')), password: String(form.get('password')) })
  }

  return (
    <AuthLayout title="로그인">
      <form method="post" onSubmit={submit} className="mt-6 space-y-5">
        <TextField label="사용자 이름" name="username" autoComplete="username" autoCapitalize="none" required />
        <TextField label="비밀번호" name="password" type="password" autoComplete="current-password" required />
        {error && (
          <p role="alert" className="text-sm text-destructive">
            {error}
          </p>
        )}
        <Button className="w-full" disabled={login.isPending || login.isSuccess}>
          로그인
        </Button>
      </form>
      <p className="mt-5 text-center text-sm text-muted-foreground">
        아직 계정이 없나요?{' '}
        <a href="/signup" className="font-bold text-foreground underline underline-offset-4 hover:text-primary">
          회원가입
        </a>
      </p>
      <div className="mt-8 border-t pt-8">
        <SocialLogin />
      </div>
    </AuthLayout>
  )
}
