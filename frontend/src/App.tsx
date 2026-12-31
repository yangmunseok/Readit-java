import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router'
import { ErrorBoundary } from '@/components/ErrorBoundary'
import { ApiError } from '@/lib/api'
import { returnPath } from '@/lib/returnPath'
import { BookDetailPage } from '@/pages/BookDetailPage'
import { BookSearchPage } from '@/pages/BookSearchPage'
import { ErrorPage } from '@/pages/ErrorPage'
import { HomePage } from '@/pages/HomePage'
import { LoginPage } from '@/pages/LoginPage'
import { PopularBooksPage } from '@/pages/PopularBooksPage'
import { SignupPage } from '@/pages/SignupPage'

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      // 4xx는 다시 보내도 결과가 같으므로 재시도하지 않는다.
      retry: (count, error) => !(error instanceof ApiError && error.status < 500) && count < 2,
    },
  },
})

/** 서버가 오류로 답했을 때 SpaErrorViewResolver가 넣은 상태 코드. 정상이면 undefined다. */
function serverErrorStatus() {
  const content = document.querySelector<HTMLMetaElement>('meta[name="error-status"]')?.content
  return content === undefined ? undefined : Number(content)
}

// 화면을 추가하면 Spring의 SpaController에도 같은 주소를 추가한다.
export function App() {
  const errorStatus = serverErrorStatus()

  return (
    <QueryClientProvider client={queryClient}>
      <ErrorBoundary fallback={<ErrorPage status={500} />}>
        {errorStatus !== undefined ? (
          <ErrorPage status={errorStatus} />
        ) : (
          <BrowserRouter>
            <Routes>
              <Route path="/" element={<HomePage />} />
              <Route path="/books" element={<BookSearchPage />} />
              <Route path="/books/popular" element={<PopularBooksPage />} />
              <Route path="/books/:isbn13" element={<BookDetailPage />} />
              <Route path="/login" element={<LoginPage />} />
              {/* 소셜 로그인에 성공하면 서버가 여기로 보낸다. */}
              <Route path="/login/success" element={<Navigate to={returnPath()} replace />} />
              <Route path="/signup" element={<SignupPage />} />
              <Route path="*" element={<ErrorPage status={404} />} />
            </Routes>
          </BrowserRouter>
        )}
      </ErrorBoundary>
    </QueryClientProvider>
  )
}
