import { type ComponentProps, useState } from 'react'
import { ChevronDown } from 'lucide-react'
import { LibraryBuilding, PineTree, RoundTree } from '@/components/illustrations'
import { type Library, useLibraries } from './api'
import { REGIONS } from './regions'

export function LibraryFinder({ isbn13 }: { isbn13: string }) {
  const [region, setRegion] = useState('')
  const [district, setDistrict] = useState('')
  const libraries = useLibraries(isbn13, region, district)
  const districts = REGIONS.find(({ code }) => code === region)?.districts ?? []

  return (
    <div className="relative mt-40 md:mt-44">
      <LibraryBuilding className="absolute bottom-full left-6 w-36 translate-y-1.5 md:left-12 md:w-44" />
      <RoundTree className="absolute bottom-full left-58 hidden w-16 translate-y-1 md:block" color="#a5d27c" />
      <PineTree className="absolute right-22 bottom-full w-16 translate-y-1 md:right-28 md:w-20" />
      <RoundTree className="absolute right-8 bottom-full w-14 translate-y-1 md:right-10 md:w-16" />
      <div className="rounded-frame border-4 border-leaf bg-background px-5 py-8 sm:px-10 sm:py-10">
        <div className="flex flex-col gap-3 sm:flex-row">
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

        <div aria-live="polite" className="mt-6">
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
    </div>
  )
}

function LibraryRow({ library }: { library: Library }) {
  const { libName, address, tel, homepage, operationTime, closed } = library
  const isLink = homepage && /^https?:\/\//.test(homepage)

  return (
    <li className="grid gap-x-8 gap-y-2 border-b py-6 md:grid-cols-[1fr_1fr]">
      <div>
        <h3 className="text-xl">
          {isLink ? (
            <a
              href={homepage}
              target="_blank"
              rel="noreferrer"
              className="underline decoration-leaf decoration-2 underline-offset-4 hover:text-primary"
            >
              {libName}
            </a>
          ) : (
            libName
          )}
        </h3>
        <p className="mt-1">{address}</p>
        {tel && <p className="mt-1 text-muted-foreground">{tel}</p>}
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
    <div className="relative sm:w-60">
      <select
        className="h-12 w-full cursor-pointer appearance-none rounded-full border border-input bg-background pr-12 pl-5 outline-none focus-visible:ring-3 focus-visible:ring-ring/40 disabled:cursor-default disabled:opacity-50"
        {...props}
      />
      <ChevronDown className="pointer-events-none absolute top-3.5 right-4 size-5 text-primary" />
    </div>
  )
}
