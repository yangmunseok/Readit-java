import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { BrowserRouter, Route, Routes } from 'react-router'
import { ApiError } from '@/lib/api'
import { BookDetailPage } from '@/pages/BookDetailPage'
import { BookSearchPage } from '@/pages/BookSearchPage'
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

// 화면을 추가하면 Spring의 SpaController에도 같은 주소를 추가한다.
export function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/books" element={<BookSearchPage />} />
          <Route path="/books/popular" element={<PopularBooksPage />} />
          <Route path="/books/:isbn13" element={<BookDetailPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/signup" element={<SignupPage />} />
        </Routes>
      </BrowserRouter>
    </QueryClientProvider>
  )
}
