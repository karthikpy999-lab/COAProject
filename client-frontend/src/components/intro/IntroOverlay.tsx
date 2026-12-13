import { useEffect, useRef } from 'react'
import { Train } from './Train'
import './IntroOverlay.css'

type Props = {
  fading: boolean
  reducedMotion: boolean
  onComplete: () => void
}

export function IntroOverlay({ fading, reducedMotion, onComplete }: Props) {
  const doneRef = useRef(false)

  useEffect(() => {
    if (reducedMotion) {
      // Simple, immediate reveal for reduced-motion users.
      const t = window.setTimeout(() => {
        if (doneRef.current) return
        doneRef.current = true
        onComplete()
      }, 250)
      return () => window.clearTimeout(t)
    }

    // Safety fallback: ensure dashboard is never blocked even if animation events fail.
    const fallback = window.setTimeout(() => {
      if (doneRef.current) return
      doneRef.current = true
      onComplete()
    }, 5200)
    return () => window.clearTimeout(fallback)
  }, [onComplete, reducedMotion])

  const handleTrainEnd = (e: React.AnimationEvent<HTMLDivElement>) => {
    if (e.animationName !== 'train-pass') return
    if (doneRef.current) return
    doneRef.current = true
    onComplete()
  }

  return (
    <div
      className={`intro ${fading ? 'intro--fading' : ''} ${reducedMotion ? 'intro--reduced' : ''}`}
      aria-hidden="true"
    >
      <div className="intro__bg">
        <div className="intro__grid" />
        <div className="intro__glow" />
      </div>

      <div className="intro__content">
        <div className="intro__brand">
          <div className="intro__index mono">01 / CLIENT</div>
          <div className="intro__wordmark display">
            <span className="intro__wordmark-main">RAILCORE</span>
            <span className="intro__wordmark-dot" />
          </div>
          <p className="intro__tagline">The journey begins.</p>
          <div className="intro__meta mono">COA SIMULATION PLATFORM</div>
        </div>

        <div className="intro__track-area">
          <div className="intro__track-line" />
          <div className="intro__track-line intro__track-line--lower" />
          <div className="intro__sleepers" />
          {!reducedMotion && (
            <div className="intro__train-wrap" onAnimationEnd={handleTrainEnd}>
              <Train className="intro__train" />
              <div className="intro__speed-lines">
                <span />
                <span />
                <span />
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
