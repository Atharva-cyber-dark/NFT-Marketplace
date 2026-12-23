import { useCallback, useEffect, useState } from 'react'
import { coins, request } from './api.js'
import Activity from './components/Activity.jsx'
import AuthForm from './components/AuthForm.jsx'
import Collection from './components/Collection.jsx'
import CreateForm from './components/CreateForm.jsx'
import Market from './components/Market.jsx'

const STORAGE_KEY = 'nft-session'
const VIEWS = { market: 'Market', collection: 'My NFTs', create: 'Create', activity: 'Activity' }

function savedSession() {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY))
  } catch {
    return null
  }
}

export default function App() {
  const [session, setSession] = useState(savedSession)
  const [balance, setBalance] = useState(null)
  const [view, setView] = useState('market')
  const [notice, setNotice] = useState(null)

  const signIn = useCallback((newSession) => {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(newSession))
    setSession(newSession)
    setNotice(null)
  }, [])

  const signOut = useCallback(() => {
    localStorage.removeItem(STORAGE_KEY)
    setSession(null)
    setBalance(null)
  }, [])

  const token = session?.token
  const call = useCallback(
    async (path, options) => {
      try {
        return await request(path, { ...options, token })
      } catch (error) {
        if (error.status === 401 && token) {
          signOut()
          setNotice({ text: 'Your session ended. Please sign in again.', bad: true })
        }
        throw error
      }
    },
    [token, signOut],
  )

  const refreshBalance = useCallback(() => {
    if (!token) return
    call('/me')
      .then((me) => setBalance(me.balance))
      .catch(() => setBalance(null))
  }, [call, token])

  useEffect(refreshBalance, [refreshBalance])

  function open(nextView) {
    setNotice(null)
    setView(nextView)
  }

  const say = useCallback((text) => setNotice({ text }), [])
  const complain = useCallback((error) => {
    // An expired session already shows its own message.
    if (error.status !== 401) setNotice({ text: error.message, bad: true })
  }, [])

  const needsSignIn = !session && (view === 'collection' || view === 'create' || view === 'signin')

  return (
    <>
      <header className="topbar">
        <button className="brand" onClick={() => open('market')}>
          Artblock
        </button>
        <nav aria-label="Main">
          {Object.entries(VIEWS).map(([key, label]) => (
            <button key={key} aria-current={view === key ? 'page' : undefined} onClick={() => open(key)}>
              {label}
            </button>
          ))}
        </nav>
        <div className="account">
          {session ? (
            <>
              <span className="who">{session.username}</span>
              {balance !== null && <strong>{coins(balance)}</strong>}
              <button className="quiet" onClick={signOut}>
                Sign out
              </button>
            </>
          ) : (
            <button className="primary" onClick={() => open('signin')}>
              Sign in
            </button>
          )}
        </div>
      </header>

      <main>
        <div role="status">{notice && <p className={notice.bad ? 'notice bad' : 'notice'}>{notice.text}</p>}</div>

        {needsSignIn ? (
          <AuthForm
            onDone={(newSession) => {
              signIn(newSession)
              if (view === 'signin') setView('market')
            }}
          />
        ) : view === 'collection' ? (
          <Collection call={call} say={say} complain={complain} onBrowse={() => open('market')} />
        ) : view === 'create' ? (
          <CreateForm
            call={call}
            onCreated={(nft) => {
              setView('collection')
              say(`${nft.name} is now for sale.`)
            }}
          />
        ) : view === 'activity' ? (
          <Activity call={call} />
        ) : (
          <Market
            call={call}
            username={session?.username}
            say={say}
            complain={complain}
            onBought={refreshBalance}
            onSignIn={() => open('signin')}
          />
        )}
      </main>
    </>
  )
}
