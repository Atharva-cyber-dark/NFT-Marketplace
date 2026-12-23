import { useEffect, useState } from 'react'
import { coins } from '../api.js'

const dateFormat = new Intl.DateTimeFormat('en', { dateStyle: 'medium', timeStyle: 'short' })

export default function Activity({ call }) {
  const [sales, setSales] = useState(null)
  const [failed, setFailed] = useState(false)

  useEffect(() => {
    let stale = false
    call('/sales')
      .then((latest) => !stale && setSales(latest))
      .catch(() => !stale && setFailed(true))
    return () => {
      stale = true
    }
  }, [call])

  return (
    <>
      <h1>Recent sales</h1>
      {failed ? (
        <p className="empty">Recent sales could not be loaded. Open this page again to retry.</p>
      ) : !sales ? (
        <p className="muted">Loading…</p>
      ) : sales.length === 0 ? (
        <p className="empty">No sales yet.</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>NFT</th>
                <th>Seller</th>
                <th>Buyer</th>
                <th className="number">Price</th>
                <th>Sold</th>
              </tr>
            </thead>
            <tbody>
              {sales.map((sale) => (
                <tr key={sale.id}>
                  <td>{sale.nftName}</td>
                  <td>{sale.seller}</td>
                  <td>{sale.buyer}</td>
                  <td className="number">{coins(sale.price)}</td>
                  <td>{dateFormat.format(new Date(sale.soldAt))}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  )
}
