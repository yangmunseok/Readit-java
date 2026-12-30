import type { ComponentProps } from 'react'

/*
 * 화면을 꾸미는 손그림. 먹선(ink)에 팔레트 색을 채워 그린다.
 * 뜻이 없는 장식이므로 화면 낭독기에서는 숨긴다. 크기는 className으로 정한다.
 */
type Props = ComponentProps<'svg'>

const line = {
  stroke: 'var(--ink)',
  strokeWidth: 2.5,
  strokeLinecap: 'round',
  strokeLinejoin: 'round',
} as const

export function PineTree({ color = 'var(--leaf)', ...props }: Props) {
  return (
    <svg viewBox="0 0 100 160" fill="none" aria-hidden="true" {...props}>
      <path d="M44 128 L43 156 L57 156 L56 128 Z" fill="#b07a45" {...line} />
      <path
        d="M51 5 C44 21 37 32 28 43 L37 42 C31 56 23 67 14 78 L26 76 C20 93 12 108 4 122 C20 131 34 129 49 133 C66 129 81 132 96 122 C87 109 80 94 75 77 L86 78 C77 67 70 55 64 42 L73 43 C64 32 57 20 51 5 Z"
        fill={color}
        {...line}
      />
      <path
        d="M45 40 L51 45 L57 39 M33 74 L40 80 L47 74 M57 78 L63 83 L69 77 M27 110 L34 116 L41 109 M58 113 L65 119 L73 112"
        {...line}
        strokeWidth={2}
      />
    </svg>
  )
}

export function RoundTree({ color = 'var(--teal)', ...props }: Props) {
  return (
    <svg viewBox="0 0 110 140" fill="none" aria-hidden="true" {...props}>
      <path d="M49 90 L47 136 L63 136 L61 90 Z" fill="#b07a45" {...line} />
      <path
        d="M54 6 C70 3 84 12 87 26 C101 32 107 48 100 62 C103 79 91 93 76 92 C66 102 47 103 38 94 C22 96 8 84 11 67 C2 53 7 36 21 30 C24 15 38 5 54 6 Z"
        fill={color}
        {...line}
      />
      <path
        d="M37 36 C41 32 46 32 49 36 M66 48 C70 44 75 44 78 48 M29 62 C33 58 38 58 41 62 M58 72 C62 68 67 68 70 72"
        {...line}
        strokeWidth={2}
      />
    </svg>
  )
}

export function Cloud(props: Props) {
  return (
    <svg viewBox="0 0 220 70" fill="#fff" aria-hidden="true" {...props}>
      <path d="M4 50 C16 42 30 44 40 38 C46 20 68 16 82 24 C96 6 128 4 140 22 C156 16 172 22 178 34 C192 32 208 36 216 46 C200 56 180 50 164 57 C142 66 122 56 104 61 C82 68 66 58 48 60 C32 62 16 60 4 50 Z" />
    </svg>
  )
}

export function Bird({ color = 'var(--tangerine)', ...props }: Props) {
  return (
    <svg viewBox="0 0 90 70" fill="none" aria-hidden="true" {...props}>
      <path d="M22 40 L4 32 L8 44 L3 54 L23 49 Z" fill={color} {...line} />
      <path d="M20 44 C30 28 54 26 70 34 C78 38 78 50 68 54 C50 61 28 58 20 44 Z" fill={color} {...line} />
      <path d="M36 36 C34 20 42 8 54 4 C60 16 60 28 54 38 Z" fill={color} {...line} />
      <path d="M43 26 L54 24 M46 17 L55 15" {...line} strokeWidth={2} />
      <path d="M75 41 L87 45 L74 49 Z" fill="var(--lemon)" {...line} />
      <circle cx="65" cy="42" r="2.4" fill="var(--ink)" />
    </svg>
  )
}

export function ReadingCat(props: Props) {
  return (
    <svg viewBox="0 0 170 160" fill="none" aria-hidden="true" {...props}>
      <path d="M118 142 C146 146 160 128 150 112 C146 105 137 108 139 116 C143 128 130 132 116 126 Z" fill="#fff" {...line} />
      <path d="M46 152 C36 112 50 84 82 84 C114 84 128 112 118 152 C96 157 68 157 46 152 Z" fill="#fff" {...line} />
      <path
        d="M46 55 C44 41 45 27 48 15 C56 19 63 25 68 31 C77 28 87 28 96 31 C101 25 108 19 116 15 C119 27 120 41 118 55 C120 78 103 91 82 91 C61 91 44 78 46 55 Z"
        fill="#fff"
        {...line}
      />
      <path d="M96 31 C101 25 108 19 116 15 C119 27 120 38 118 50 C107 50 97 43 96 31 Z" fill="var(--tangerine)" {...line} />
      <path d="M61 59 C64 63 70 63 73 59 M91 59 C94 63 100 63 103 59" {...line} />
      <path d="M79 67 L85 67 L82 71 Z" fill="var(--coral)" {...line} strokeWidth={2} />
      <path d="M82 71 C81 76 76 77 73 74 M82 71 C83 76 88 77 91 74 M52 66 L34 63 M53 72 L36 75 M112 66 L130 63 M111 72 L128 75" {...line} strokeWidth={2} />
      <path d="M82 110 C70 101 54 100 40 103 L40 142 C54 139 70 141 82 149 C94 141 110 139 124 142 L124 103 C110 100 94 101 82 110 Z" fill="var(--coral)" {...line} />
      <path d="M82 110 L82 149" {...line} />
      <path d="M52 114 L70 118 M52 122 L64 124" stroke="#fff" strokeWidth="3" strokeLinecap="round" />
      <path d="M36 118 C36 111 49 111 49 119 C49 127 36 127 36 118 Z M115 119 C115 111 128 111 128 118 C128 127 115 127 115 119 Z" fill="#fff" {...line} />
    </svg>
  )
}

/** 화면 너비에 맞춰 늘어나는 풀밭. */
export function Meadow(props: Props) {
  return (
    <svg viewBox="0 0 1200 140" preserveAspectRatio="none" aria-hidden="true" {...props}>
      <path d="M0 62 C180 10 380 20 600 48 C820 76 1010 20 1200 40 L1200 140 L0 140 Z" fill="#a5d27c" />
      <path d="M0 96 C220 60 430 92 640 80 C860 68 1020 88 1200 74 L1200 140 L0 140 Z" fill="var(--leaf)" />
    </svg>
  )
}

export function BookStack(props: Props) {
  return (
    <svg viewBox="0 0 130 100" fill="none" aria-hidden="true" {...props}>
      <path d="M14 74 L112 72 C117 78 117 88 112 94 L14 95 C8 89 8 80 14 74 Z" fill="var(--teal)" {...line} />
      <path d="M112 72 L98 73 C94 80 94 88 98 94 L112 94 Z" fill="#fff" {...line} />
      <path d="M24 52 L106 50 C111 56 111 66 106 72 L24 74 C18 67 18 59 24 52 Z" fill="var(--lemon)" {...line} />
      <path d="M24 52 L38 52 C42 58 42 67 38 73 L24 74 C18 67 18 59 24 52 Z" fill="#fff" {...line} />
      <path d="M20 31 L98 28 C103 34 103 44 99 50 L20 52 C14 46 14 37 20 31 Z" fill="var(--coral)" {...line} />
      <path d="M98 28 L84 29 C80 36 80 44 85 50 L99 50 Z" fill="#fff" {...line} />
      <path d="M34 82 L80 81 M52 60 L92 59 M32 39 L64 38" {...line} strokeWidth={2} />
      <path d="M58 28 C55 20 57 12 64 6 C71 11 72 21 67 28 Z" fill="var(--leaf)" {...line} />
      <path d="M63 28 L64 14" {...line} strokeWidth={2} />
    </svg>
  )
}

export function LibraryBuilding(props: Props) {
  return (
    <svg viewBox="0 0 190 150" fill="none" aria-hidden="true" {...props}>
      <path d="M24 62 L166 61 L167 132 L23 133 Z" fill="#fff" {...line} />
      <path d="M12 60 C40 45 68 30 95 14 C122 30 150 44 178 59 C176 64 175 65 173 66 L17 67 Z" fill="var(--coral)" {...line} />
      <path d="M78 52 C84 48 91 48 95 52 C99 48 106 48 112 52 L112 40 C106 36 99 37 95 41 C91 37 84 36 78 40 Z" fill="#fff" {...line} strokeWidth={2} />
      <path d="M80 133 L80 92 C82 78 108 78 110 92 L110 133 Z" fill="var(--teal)" {...line} />
      <path d="M95 82 L95 133 M89 110 L89 114 M101 110 L101 114" {...line} strokeWidth={2} />
      <path d="M34 68 L48 68 L47 132 L35 132 Z M142 68 L156 68 L155 132 L143 132 Z" fill="#f3ecd2" {...line} />
      <path d="M56 84 L72 84 L72 106 L56 106 Z M118 84 L134 84 L134 106 L118 106 Z" fill="var(--lemon)" {...line} />
      <path d="M64 84 L64 106 M126 84 L126 106" {...line} strokeWidth={2} />
      <path d="M10 133 L180 132 L183 148 L7 148 Z" fill="#e4dcbc" {...line} />
      <path d="M95 14 L95 2 L112 6 L95 11" fill="var(--tangerine)" {...line} />
    </svg>
  )
}

const TREE_COLORS = ['#78b84a', '#8fcfa4', '#3f9c93', '#a5d27c', '#5c9f4c', '#f7e06a', '#8fcfa4', '#5c9f4c', '#3f9c93']
const TREELINE_WIDTH = 2600

/** 나무를 두 줄로 겹쳐 세운 숲. 높이만 정하면 화면 너비를 채운다. */
export function Treeline(props: Props) {
  const rows = [
    { step: 50, base: 128, size: 104, offset: 0 },
    { step: 58, base: 150, size: 92, offset: 26 },
  ]
  return (
    <svg
      viewBox={`0 0 ${TREELINE_WIDTH} 150`}
      preserveAspectRatio="xMidYMax slice"
      aria-hidden="true"
      {...props}
    >
      {rows.map(({ step, base, size, offset }, row) =>
        Array.from({ length: Math.ceil(TREELINE_WIDTH / step) + 1 }, (_, i) => {
          const Tree = (i * 5 + row) % 3 === 0 ? RoundTree : PineTree
          const height = size - ((i * 17 + row * 11) % 5) * 7
          return (
            <Tree
              key={`${row}-${i}`}
              x={i * step - offset - 30}
              y={base - height}
              width={76}
              height={height}
              color={TREE_COLORS[(i * 4 + row * 5) % TREE_COLORS.length]}
            />
          )
        }),
      )}
    </svg>
  )
}

/** 영역 아래쪽을 다음 흰 영역과 잇는 낮은 언덕. */
export function Hills(props: Props) {
  return (
    <svg viewBox="0 0 1200 120" preserveAspectRatio="none" aria-hidden="true" {...props}>
      <path d="M0 70 C160 10 330 16 520 62 C700 104 900 20 1200 52 L1200 120 L0 120 Z" fill="#d3ebbd" />
      <path d="M0 98 C240 64 470 108 700 88 C900 70 1040 96 1200 84 L1200 120 L0 120 Z" fill="#a5d27c" />
    </svg>
  )
}
