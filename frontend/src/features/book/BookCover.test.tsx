import { fireEvent, render, screen } from '@testing-library/react'
import { expect, test } from 'vitest'
import type { Book } from './api'
import { BookCover } from './BookCover'

const cover = (imageUrl: string | null) => render(<BookCover book={{ title: '아몬드', imageUrl } as Book} />)

test.each([null, ''])('표지 주소가 %j이면 대체 표지를 보여준다', (imageUrl) => {
  cover(imageUrl)
  expect(screen.getByRole('img', { name: '아몬드 표지 없음' })).toBeInTheDocument()
})

test('표지가 열리지 않으면 대체 표지로 바꾼다', () => {
  cover('https://example.com/none.jpg')
  fireEvent.error(screen.getByRole('img', { name: '아몬드 표지' }))
  expect(screen.getByRole('img', { name: '아몬드 표지 없음' })).toBeInTheDocument()
})
