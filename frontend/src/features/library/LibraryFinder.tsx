import { type ComponentProps, useState } from 'react'
import { ChevronDown } from 'lucide-react'
import { type Library, useLibraries } from './api'
import { REGIONS } from './regions'

export function LibraryFinder({ isbn13 }: { isbn13: string }) {
  const [region, setRegion] = useState('')
  const [district, setDistrict] = useState('')
  const libraries = useLibraries(isbn13, region, district)
  const districts = REGIONS.find(({ code }) => code === region)?.districts ?? []

  return (
    <div>
      <div className="flex gap-2">
        <Select
          aria-label="시·도"
          value={region}
          onChange={(event) => {
            setRegion(event.target.value)
            setDistrict('')
          }}
        >
          <option value="" disabled>
            시·도 선택
          </option>
          {REGIONS.map(({ code, name }) => (
            <option key={code} value={code}>
              {name}
            </option>
          ))}
        </Select>
        <Select
          aria-label="시·군·구"
          value={district}
          disabled={!region}
          onChange={(event) => setDistrict(event.target.value)}
        >
          <option value="" disabled>
            시·군·구 선택
          </option>
          {districts.map(({ code, name }) => (
            <option key={code} value={code}>
              {name}
            </option>
          ))}
        </Select>
      </div>

      <div aria-live="polite" className="mt-5">
        {!district && <p className="text-muted-foreground">지역을 고르면 이 책이 있는 도서관을 보여 드려요.</p>}
        {libraries.isLoading && <p className="text-muted-foreground">도서관을 찾는 중이에요.</p>}
        {libraries.error && <p className="text-destructive">{libraries.error.message}</p>}
        {libraries.data?.length === 0 && (
          <p>이 지역에는 이 책이 있는 도서관이 없어요. 가까운 다른 지역을 골라 보세요.</p>
        )}
        {libraries.data && libraries.data.length > 0 && (
          <>
            <p className="font-bold">도서관 {libraries.data.length}곳</p>
            <ul className="mt-3 border-t">
              {libraries.data.map((library) => (
                <LibraryRow key={`${library.libName} ${library.address}`} library={library} />
              ))}
            </ul>
          </>
        )}
      </div>
    </div>
  )
}

function LibraryRow({ library }: { library: Library }) {
  const { libName, address, tel, homepage, operationTime, closed } = library
  const isLink = homepage && /^https?:\/\//.test(homepage)

  return (
    <li className="grid gap-x-8 gap-y-2 border-b py-5 sm:grid-cols-2">
      <div>
        <h3>
          {isLink ? (
            <a
              href={homepage}
              target="_blank"
              rel="noreferrer"
              className="underline underline-offset-4 hover:text-primary"
            >
              {libName}
            </a>
          ) : (
            libName
          )}
        </h3>
        <p className="mt-1 text-sm">{address}</p>
        {tel && <p className="mt-1 text-sm text-muted-foreground">{tel}</p>}
      </div>
      <dl className="text-sm text-muted-foreground">
        {operationTime && (
          <div className="flex gap-3">
            <dt className="shrink-0 font-bold">운영 시간</dt>
            <dd>{operationTime}</dd>
          </div>
        )}
        {closed && (
          <div className="mt-1 flex gap-3">
            <dt className="shrink-0 font-bold">휴관일</dt>
            <dd>{closed}</dd>
          </div>
        )}
      </dl>
    </li>
  )
}

function Select(props: ComponentProps<'select'>) {
  return (
    <div className="relative flex-1 sm:max-w-52">
      <select
        className="h-12 w-full cursor-pointer appearance-none rounded-lg border border-input bg-background pr-10 pl-4 outline-none focus-visible:ring-3 focus-visible:ring-ring/40 disabled:cursor-default disabled:opacity-50"
        {...props}
      />
      <ChevronDown className="pointer-events-none absolute top-4 right-3.5 size-4" />
    </div>
  )
}
