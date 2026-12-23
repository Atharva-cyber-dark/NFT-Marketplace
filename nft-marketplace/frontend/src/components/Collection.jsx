import { useEffect, useState } from 'react'
import NftCard from './NftCard.jsx'

function SellForm({ nft, disabled, onSell }) {
  return (
    <form
      className="sell"
      onSubmit={(event) => {
        event.preventDefault()
        onSell(Number(new FormData(event.currentTarget).get('price')))
      }}
    >
      <label>
        Price in coins
        <input name="price" type="number" min="0.01" max="1000000" step="0.01" defaultValue={nft.price} required />
      </label>
      <button className="primary" disabled={disabled}>
        Sell
      </button>
    </form>
  )
}

export default function Collection({ call, say, complain, onBrowse }) {
  const [items, setItems] = useState(null)
  const [failed, setFailed] = useState(false)
  const [reload, setReload] = useState(0)
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    let stale = false
    call('/nfts/mine')
      .then((mine) => {
        if (stale) return
        setItems(mine)
        setFailed(false)
      })
      .catch(() => !stale && setFailed(true))
    return () => {
      stale = true
    }
  }, [call, reload])

  async function change(nft, action, body, message) {
    setBusy(true)
    try {
      const updated = await call(`/nfts/${nft.id}/${action}`, { method: 'POST', body })
      setItems((current) => current.map((item) => (item.id === updated.id ? updated : item)))
      say(message)
    } catch (error) {
      complain(error)
      setReload((count) => count + 1)
    } finally {
      setBusy(false)
    }
  }

  return (
    <>
      <h1>My NFTs</h1>
      {failed ? (
        <div className="empty">
          <p>Your NFTs could not be loaded.</p>
          <button onClick={() => setReload(reload + 1)}>Try again</button>
        </div>
      ) : !items ? (
        <p className="muted">Loading…</p>
      ) : items.length === 0 ? (
        <div className="empty">
          <p>You do not own any NFTs yet.</p>
          <button className="primary" onClick={onBrowse}>
            Browse the market
          </button>
        </div>
      ) : (
        <ul className="grid">
          {items.map((nft) => (
            <NftCard key={nft.id} nft={nft}>
              {nft.listed ? (
                <button disabled={busy} onClick={() => change(nft, 'unlist', undefined, `${nft.name} is off the market.`)}>
                  Remove from sale
                </button>
              ) : (
                <SellForm
                  nft={nft}
                  disabled={busy}
                  onSell={(price) => change(nft, 'list', { price }, `${nft.name} is now for sale.`)}
                />
              )}
            </NftCard>
          ))}
        </ul>
      )}
    </>
  )
}
