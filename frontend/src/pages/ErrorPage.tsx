import { Notice } from '@/components/layout/Notice'
import { Button } from '@/components/ui/button'

/** 없는 주소이거나 서버가 화면을 열지 못했을 때 보여준다. */
export function ErrorPage({ status }: { status: number }) {
  const notFound = status === 404
  const title = notFound ? '페이지를 찾을 수 없어요' : '화면을 열지 못했어요'

  return (
    <Notice>
      <title>{`${title} - Readit`}</title>
      <div>
        <h1 className="text-xl md:text-[1.375rem]">{title}</h1>
        <p className="mt-2 text-muted-foreground">
          {notFound ? '주소가 바뀌었거나 없는 페이지예요.' : '잠시 후 다시 시도해 주세요.'}
        </p>
      </div>
      <Button asChild>
        <a href="/">홈으로 가기</a>
      </Button>
    </Notice>
  )
}
