import { useState } from 'react'

export default function CreateForm({ call, onCreated }) {
  const [error, setError] = useState(null)
  const [busy, setBusy] = useState(false)

  async function submit(event) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const body = {
      name: form.get('name').trim(),
      description: form.get('description').trim(),
      imageUrl: form.get('imageUrl').trim() || null,
      price: Number(form.get('price')),
    }
    setBusy(true)
    setError(null)
    try {
      onCreated(await call('/nfts', { method: 'POST', body }))
    } catch (problem) {
      setError(problem.message)
      setBusy(false)
    }
  }

  return (
    <form className="panel" onSubmit={submit}>
      <h1>Create an NFT</h1>
      <label>
        Name
        <input name="name" maxLength={80} required />
      </label>
      <label>
        Description
        <textarea name="description" rows={3} maxLength={500} />
      </label>
      <label>
        Image link (optional)
        <input name="imageUrl" type="url" pattern="https://.*" title="Start with https://" maxLength={500} />
        <small>Leave empty and we will draw a unique pattern for it.</small>
      </label>
      <label>
        Price in coins
        <input name="price" type="number" min="0.01" max="1000000" step="0.01" required />
      </label>
      {error && (
        <p className="notice bad" role="alert">
          {error}
        </p>
      )}
      <button className="primary" disabled={busy}>
        Create and sell
      </button>
    </form>
  )
}
