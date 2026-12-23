const PALETTES = [
  ['#12343b', '#e8b04a', '#d9552b', '#f3ead7'],
  ['#1d2b53', '#7fc8c2', '#f26b5e', '#f7f3e9'],
  ['#2e4a2f', '#f2c14e', '#a7c957', '#fbf7ea'],
  ['#4a1c2c', '#f08a5d', '#f9d5a7', '#6fa3a8'],
  ['#0d3b66', '#f4d35e', '#ee964b', '#faf0ca'],
]
const GRID = 4
const TILE = 50

/** Small seeded random generator, so an NFT always gets the same picture. */
function randomFrom(seed) {
  let state = seed * 2654435761
  return () => {
    state = (state + 0x6d2b79f5) | 0
    let t = Math.imul(state ^ (state >>> 15), 1 | state)
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296
  }
}

const SHAPES = [
  `M0 0H${TILE}A${TILE} ${TILE} 0 0 1 0 ${TILE}Z`,
  `M0 0H${TILE}V${TILE}Z`,
  `M0 0A${TILE / 2} ${TILE / 2} 0 0 0 ${TILE} 0Z`,
  `M${TILE / 2} 0A${TILE / 2} ${TILE / 2} 0 0 1 ${TILE / 2} ${TILE}A${TILE / 2} ${TILE / 2} 0 0 1 ${TILE / 2} 0Z`,
]

/** Shows the NFT's own image, or draws a unique pattern when it has none. */
export default function Artwork({ nft }) {
  if (nft.imageUrl) {
    return <img className="art" src={nft.imageUrl} alt={nft.name} loading="lazy" referrerPolicy="no-referrer" />
  }

  const random = randomFrom(nft.id)
  const palette = PALETTES[Math.floor(random() * PALETTES.length)]
  const tiles = Array.from({ length: GRID * GRID }, (_, index) => {
    const x = (index % GRID) * TILE
    const y = Math.floor(index / GRID) * TILE
    const back = Math.floor(random() * palette.length)
    const front = (back + 1 + Math.floor(random() * (palette.length - 1))) % palette.length
    const shape = SHAPES[Math.floor(random() * SHAPES.length)]
    const turn = Math.floor(random() * 4) * 90
    return (
      <g key={index} transform={`translate(${x} ${y}) rotate(${turn} ${TILE / 2} ${TILE / 2})`}>
        <rect width={TILE} height={TILE} fill={palette[back]} />
        <path d={shape} fill={palette[front]} />
      </g>
    )
  })

  return (
    <svg className="art" viewBox={`0 0 ${GRID * TILE} ${GRID * TILE}`} role="img" aria-label={nft.name}>
      {tiles}
    </svg>
  )
}
