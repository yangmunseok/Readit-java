const KEY = 'returnPath'

/** 로그인하러 가기 전에 보던 화면을 기억한다. 소셜 로그인은 다른 사이트를 거쳐 오므로 주소가 아니라 탭에 저장한다. */
export function rememberPage() {
  const { pathname, search } = window.location
  sessionStorage.setItem(KEY, pathname + search)
}

/** 로그인한 뒤에 열 화면. 기억한 화면이 없으면 홈이다. */
export function returnPath() {
  return sessionStorage.getItem(KEY) ?? '/'
}
