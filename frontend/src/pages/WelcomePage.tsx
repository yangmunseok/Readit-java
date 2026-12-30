import { Button } from '@/components/ui/button'
import { useMe } from '@/features/user/api'

/** React 설정을 확인하는 임시 화면. 홈 화면을 React로 옮기면 지운다. */
export function WelcomePage() {
  const { data: me, error, isPending } = useMe()

  return (
    <main className="mx-auto flex min-h-screen max-w-xl flex-col items-center justify-center gap-6 p-6 text-center">
      <h1 className="text-4xl font-black">Readit</h1>
      {isPending && <p className="text-muted-foreground">불러오는 중...</p>}
      {error && <p role="alert">{error.message}</p>}
      {me && <p className="text-lg">{me.name}님, React 화면이 준비됐습니다.</p>}
      <Button asChild>
        <a href="/">홈으로</a>
      </Button>
    </main>
  )
}
