import path from 'node:path'
import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

const backend = { target: 'http://localhost:8080', changeOrigin: false }

export default defineConfig(({ command }) => ({
  plugins: [react(), tailwindcss()],
  resolve: { alias: { '@': path.resolve(import.meta.dirname, 'src') } },
  // 빌드 결과는 Spring Boot가 /app/ 아래에서 제공한다. 화면 주소는 /app/을 쓰지 않는다.
  base: command === 'build' ? '/app/' : '/',
  build: {
    outDir: '../src/main/resources/static/app',
    emptyOutDir: true,
  },
  server: {
    // API와 아직 React로 옮기지 않은 화면은 로컬에서 실행 중인 Spring Boot로 보낸다. ^로 시작하면 정규식이다.
    proxy: Object.fromEntries(
      [
        '^/$',
        '^/books(\\?|$)',
        '^/books/popular',
        '/api',
        '/login',
        '/logout',
        '/signup',
        '/register',
        '/oauth2',
        '/images',
        '/fonts',
        '/js',
        '/app.css',
      ].map((path) => [path, backend]),
    ),
  },
  test: { environment: 'jsdom', globals: true, setupFiles: './src/test-setup.ts' },
}))
