const DEFAULT_MESSAGE = '요청을 처리하지 못했습니다. 잠시 후 다시 시도해 주세요.'

/** 서버가 오류로 응답했을 때 던진다. message는 화면에 그대로 보여줄 수 있다. */
export class ApiError extends Error {
  readonly status: number

  constructor(status: number, message: string) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

type Csrf = { headerName: string; token: string }
let csrf: Promise<Csrf> | undefined

function getCsrf() {
  csrf ??= request<Csrf>('GET', '/api/csrf').catch((error) => {
    csrf = undefined
    throw error
  })
  return csrf
}

function isJson(response: Response) {
  return response.headers.get('Content-Type')?.includes('json') ?? false
}

async function send(method: string, path: string, body: unknown) {
  const headers: Record<string, string> = { Accept: 'application/json' }
  if (body !== undefined) {
    headers['Content-Type'] = 'application/json'
  }
  if (method !== 'GET') {
    const { headerName, token } = await getCsrf()
    headers[headerName] = token
  }
  return fetch(path, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) })
}

async function request<T>(method: string, path: string, body?: unknown): Promise<T> {
  let response = await send(method, path, body)

  // 본문 없는 403은 CSRF 토큰이 만료된 경우다. 새 토큰으로 한 번만 다시 보낸다.
  if (response.status === 403 && method !== 'GET' && !isJson(response)) {
    csrf = undefined
    response = await send(method, path, body)
  }
  if (response.status === 401) {
    window.location.assign('/login')
  }
  if (!response.ok) {
    const problem = isJson(response) ? await response.json() : undefined
    throw new ApiError(response.status, problem?.detail ?? DEFAULT_MESSAGE)
  }
  return (response.status === 204 ? undefined : await response.json()) as T
}

export const api = {
  get: <T>(path: string) => request<T>('GET', path),
  post: <T>(path: string, body?: unknown) => request<T>('POST', path, body),
  patch: <T>(path: string, body: unknown) => request<T>('PATCH', path, body),
  delete: (path: string) => request<void>('DELETE', path),
}
