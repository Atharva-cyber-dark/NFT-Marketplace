import { useEffect, useState } from 'react'
import NftCard from './NftCard.jsx'

const PAGE_SIZE = 12

export default function Market({ call, username, say, complain, onBought, onSignIn }) {
  const [items, setItems] = useState(null)
  const [hasMore, setHasMore] = useState(false)
  const [failed, setFailed] = useState(false)
  const [reload, setReload] = useState(0)
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    let stale = false
    call('/nfts')
      .then((page) => {
        if (stale) return
        setItems(page)
        setHasMore(page.length === PAGE_SIZE)
        setFailed(false)
      })
      .catch(() => !stale && setFailed(true))
    return () => {
      stale = true
    }
  }, [call, reload])

  async function loadMore() {
    setBusy(true)
    try {
      const page = await call(`/nfts?before=${items.at(-1).id}`)
      setItems([...items, ...page])
      setHasMore(page.length === PAGE_SIZE)
    } catch (error) {
      complain(error)
    } finally {
      setBusy(false)
    }
  }

  async function buy(nft) {
    if (!username) return onSignIn()
    setBusy(true)
    try {
      await call(`/nfts/${nft.id}/buy`, { method: 'POST', body: { price: nft.price } })
      setItems((current) => current.filter((item) => item.id !== nft.id))
      say(`You bought ${nft.name}. Find it in My NFTs.`)
      onBought()
    } catch (error) {
      complain(error)
      // The NFT may have been sold or repriced, so show the latest list.
      if (error.status === 409) setReload((count) => count + 1)
    } finally {
      setBusy(false)
    }
  }

  return (
    <>
      <h1>Discover and collect NFTs and this is the change to check builds</h1>
      {failed ? (
        <div className="empty">
          <p>The NFTs could not be loaded.</p>
          <button onClick={() => setReload(reload + 1)}>Try again</button>
        </div>
      ) : !items ? (
        <p className="muted">Loading…</p>
      ) : items.length === 0 && !hasMore ? (
        <p className="empty">Nothing is for sale right now. Create an NFT to be the first.</p>
      ) : (
        <ul className="grid">
          {items.map((nft) => (
            <NftCard key={nft.id} nft={nft}>
              {nft.owner === username ? (
                <p className="muted">You are selling this</p>
              ) : (
                <button className="primary" disabled={busy} aria-label={`Buy ${nft.name}`} onClick={() => buy(nft)}>
                  Buy
                </button>
              )}
            </NftCard>
          ))}
        </ul>
      )}
      {!failed && items?.length > 0 && hasMore && (
        <button className="more" disabled={busy} onClick={loadMore}>
          Show more
        </button>
      )}
    </>
  )
}
