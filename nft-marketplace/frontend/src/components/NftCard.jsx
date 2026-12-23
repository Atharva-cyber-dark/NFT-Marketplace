import { coins } from '../api.js'
import Artwork from './Artwork.jsx'

export default function NftCard({ nft, children }) {
  return (
    <li className="card">
      <Artwork nft={nft} />
      <div className="card-body">
        <h2>{nft.name}</h2>
        <p className="muted">by {nft.creator}</p>
        <p className="description">{nft.description}</p>
        <p className="price">{nft.listed ? coins(nft.price) : 'Not for sale'}</p>
        {children}
      </div>
    </li>
  )
}
