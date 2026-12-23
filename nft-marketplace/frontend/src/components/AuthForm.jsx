import { useState } from 'react'
import { request } from '../api.js'

export default function AuthForm({ onDone }) {
  const [isNew, setIsNew] = useState(false)
  const [error, setError] = useState(null)
  const [busy, setBusy] = useState(false)

  async function submit(event) {
    event.preventDefault()
    const body = Object.fromEntries(new FormData(event.currentTarget))
    setBusy(true)
    setError(null)
    try {
      onDone(await request(isNew ? '/auth/register' : '/auth/login', { method: 'POST', body }))
    } catch (problem) {
      setError(problem.message)
      setBusy(false)
    }
  }

  return (
    <form className="panel" onSubmit={submit}>
      <h1>{isNew ? 'Create your account' : 'Sign in'}</h1>
      {isNew && <p className="muted">New accounts start with 100 demo coins.</p>}
      <label>
        Username
        <input name="username" autoComplete="username" minLength={3} maxLength={20} required />
      </label>
      <label>
        Password
        <input
          name="password"
          type="password"
          autoComplete={isNew ? 'new-password' : 'current-password'}
          minLength={8}
          maxLength={72}
          required
        />
      </label>
      {error && (
        <p className="notice bad" role="alert">
          {error}
        </p>
      )}
      <button className="primary" disabled={busy}>
        {isNew ? 'Create account' : 'Sign in'}
      </button>
      <button
        type="button"
        className="quiet"
        onClick={() => {
          setIsNew(!isNew)
          setError(null)
        }}
      >
        {isNew ? 'I already have an account' : 'Create a new account'}
      </button>
    </form>
  )
}
