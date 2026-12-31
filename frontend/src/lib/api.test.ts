import { beforeEach, expect, test, vi } from 'vitest'

const fetchMock = vi.fn<typeof fetch>()

function json(body: unknown, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { 'Content-Type': 'application/json' },
  })
}

// 토큰을 모듈 안에 보관하므로 테스트마다 새로 불러온다.
async function loadApi() {
  vi.resetModules()
  return import('./api')
}

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
})

test('서버가 보낸 오류 문구를 그대로 전달한다', async () => {
  const { api } = await loadApi()
  fetchMock.mockResolvedValueOnce(json({ detail: 'ISBN은 숫자 13자리여야 합니다.' }, 400))

  await expect(api.get('/api/books/abc')).rejects.toMatchObject({
    status: 400,
    message: 'ISBN은 숫자 13자리여야 합니다.',
  })
})

test('로그인해야 하는 요청이면 보던 화면을 기억하고 로그인 화면으로 이동한다', async () => {
  const { api } = await loadApi()
  const assign = vi.fn()
  vi.stubGlobal('window', { location: { assign, pathname: '/books', search: '?query=a' } })
  fetchMock.mockResolvedValueOnce(new Response(null, { status: 401 }))

  await expect(api.get('/api/me')).rejects.toMatchObject({ status: 401 })
  expect(assign).toHaveBeenCalledWith('/login')
  expect(sessionStorage.getItem('returnPath')).toBe('/books?query=a')
  vi.unstubAllGlobals()
})

test('로그인에 실패하면 이동하지 않고 이유를 전달한다', async () => {
  const { api } = await loadApi()
  const assign = vi.fn()
  vi.stubGlobal('window', { location: { assign } })
  fetchMock
    .mockResolvedValueOnce(json({ headerName: 'X-CSRF-TOKEN', token: 't1' }))
    .mockResolvedValueOnce(json({ detail: '비밀번호가 맞지 않습니다.' }, 401))
  const form = new URLSearchParams({ username: '독자' })

  await expect(api.post('/api/login', form)).rejects.toMatchObject({ message: '비밀번호가 맞지 않습니다.' })
  expect(assign).not.toHaveBeenCalled()
  expect(fetchMock.mock.calls[1][1]?.body).toBe(form)
  expect(fetchMock.mock.calls[1][1]?.headers).not.toHaveProperty('Content-Type')
  vi.unstubAllGlobals()
})

test('데이터를 바꾸는 요청에는 CSRF 토큰을 붙이고, 토큰은 한 번만 받는다', async () => {
  const { api } = await loadApi()
  fetchMock
    .mockResolvedValueOnce(json({ headerName: 'X-CSRF-TOKEN', token: 't1' }))
    .mockResolvedValueOnce(json({ id: 1 }, 201))
    .mockResolvedValueOnce(new Response(null, { status: 204 }))

  await api.post('/api/comments', { content: '재밌네요' })
  await expect(api.delete('/api/comments/1')).resolves.toBeUndefined()

  expect(fetchMock.mock.calls.map(([path]) => path)).toEqual([
    '/api/csrf',
    '/api/comments',
    '/api/comments/1',
  ])
  expect(fetchMock.mock.calls[2][1]?.headers).toMatchObject({ 'X-CSRF-TOKEN': 't1' })
})

test('CSRF 토큰이 만료됐으면 새로 받아 한 번 다시 보낸다', async () => {
  const { api } = await loadApi()
  fetchMock
    .mockResolvedValueOnce(json({ headerName: 'X-CSRF-TOKEN', token: 'old' }))
    .mockResolvedValueOnce(new Response(null, { status: 403 }))
    .mockResolvedValueOnce(json({ headerName: 'X-CSRF-TOKEN', token: 'new' }))
    .mockResolvedValueOnce(json({ likes: 1 }))

  await expect(api.post('/api/comments/1/like')).resolves.toEqual({ likes: 1 })
  expect(fetchMock.mock.calls[3][1]?.headers).toMatchObject({ 'X-CSRF-TOKEN': 'new' })
})

test('권한이 없어서 받은 403은 다시 보내지 않는다', async () => {
  const { api } = await loadApi()
  fetchMock
    .mockResolvedValueOnce(json({ headerName: 'X-CSRF-TOKEN', token: 't1' }))
    .mockResolvedValueOnce(json({ detail: '다른 사람의 댓글을 삭제할 수 없습니다.' }, 403))

  await expect(api.delete('/api/comments/1')).rejects.toMatchObject({ status: 403 })
  expect(fetchMock).toHaveBeenCalledTimes(2)
})
