import { useCallback, useEffect, useRef, useState } from 'react'
import { Dashboard } from './components/dashboard/Dashboard'
import { IntroOverlay } from './components/intro/IntroOverlay'
import { usePrefersReducedMotion } from './hooks/usePrefersReducedMotion'

export type Route = 'home' | 'search' | 'availability' | 'booking' | 'pnr' | 'refund' | 'bookings' | 'help' | 'about'

export default function App() {
  const prefersReducedMotion = usePrefersReducedMotion()
  const [introPhase, setIntroPhase] = useState<'playing' | 'fading' | 'done'>(() =>
    prefersReducedMotion ? 'done' : 'playing',
  )
  const [route, setRoute] = useState<Route>('home')
  const hasPlayedRef = useRef(false)

  useEffect(() => {
    if (prefersReducedMotion && introPhase !== 'done') setIntroPhase('done')
  }, [prefersReducedMotion, introPhase])

  const handleIntroComplete = useCallback(() => {
    if (hasPlayedRef.current) return
    hasPlayedRef.current = true
    setIntroPhase('fading')
    window.setTimeout(() => setIntroPhase('done'), prefersReducedMotion ? 0 : 650)
  }, [prefersReducedMotion])

  const navigate = useCallback((next: Route) => {
    setRoute(next)
    window.scrollTo({ top: 0, behavior: prefersReducedMotion ? 'auto' : 'smooth' })
  }, [prefersReducedMotion])

  return (
    <div className="app">
      {introPhase !== 'done' && (
        <IntroOverlay
          fading={introPhase === 'fading'}
          reducedMotion={prefersReducedMotion}
          onComplete={handleIntroComplete}
        />
      )}
      <Dashboard
        route={route}
        onNavigate={navigate}
        reveal={introPhase !== 'playing'}
        reducedMotion={prefersReducedMotion}
      />
    </div>
  )
}
