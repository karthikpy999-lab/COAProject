type Props = { reducedMotion: boolean }

export function LocomotiveHero({ reducedMotion }: Props) {
  return (
    <div className={`loco-hero ${reducedMotion ? 'loco-hero--static' : ''}`} role="img" aria-label="Indian diesel locomotive standing at a railway platform, illustrated hero visual">
      <div className="loco-hero__sky" />
      <div className="loco-hero__glow" />
      <svg className="loco-hero__svg" viewBox="0 0 860 360" xmlns="http://www.w3.org/2000/svg">
        <defs>
          <linearGradient id="skyG" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stopColor="#EAF1FA" />
            <stop offset="100%" stopColor="#DCE7F3" />
          </linearGradient>
          <linearGradient id="platformG" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stopColor="#D8DFE8" />
            <stop offset="100%" stopColor="#BFC9D5" />
          </linearGradient>
          <linearGradient id="locoBody" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stopColor="#4D79B8" />
            <stop offset="55%" stopColor="#2F5F9E" />
            <stop offset="100%" stopColor="#244E87" />
          </linearGradient>
          <linearGradient id="locoRoof" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stopColor="#E8EDF4" />
            <stop offset="100%" stopColor="#C9D5E3" />
          </linearGradient>
          <linearGradient id="windowG" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stopColor="#A9C6E8" />
            <stop offset="100%" stopColor="#5F86B5" />
          </linearGradient>
          <filter id="softGlow"><feGaussianBlur stdDeviation="3" result="blur"/><feMerge><feMergeNode in="blur"/><feMergeNode in="SourceGraphic"/></feMerge></filter>
        </defs>

        {/* background structures */}
        <rect x="0" y="0" width="860" height="250" fill="url(#skyG)" />
        <g opacity="0.55" fill="#AEBCCC">
          <rect x="520" y="82" width="280" height="110" rx="2" />
          <rect x="560" y="68" width="70" height="20" />
          <rect x="700" y="60" width="60" height="28" />
          <rect x="610" y="100" width="22" height="34" fill="#D7E2EE" />
          <rect x="650" y="100" width="22" height="34" fill="#D7E2EE" />
          <rect x="690" y="100" width="22" height="34" fill="#D7E2EE" />
          <rect x="730" y="100" width="22" height="34" fill="#D7E2EE" />
        </g>

        {/* platform canopy */}
        <g>
          <rect x="0" y="118" width="860" height="14" fill="#8E9AAA" />
          <rect x="0" y="132" width="860" height="6" fill="#7D8A9A" opacity="0.8" />
          {Array.from({ length: 12 }).map((_, i) => (
            <g key={i} transform={`translate(${i * 78},0)`}>
              <rect x="34" y="132" width="10" height="108" fill="#9AA7B7" />
              <rect x="18" y="186" width="42" height="8" fill="#AAB5C3" />
              <path d="M10 132 L80 132 L70 152 L20 152 Z" fill="#B7C3D1" opacity="0.75" />
            </g>
          ))}
          {/* platform lights */}
          <g className="loco-hero__platform-lights">
            <circle cx="120" cy="160" r="5" fill="#F4D98A" />
            <circle cx="276" cy="160" r="5" fill="#F4D98A" />
            <circle cx="432" cy="160" r="5" fill="#F4D98A" />
            <circle cx="588" cy="160" r="5" fill="#F4D98A" />
            <circle cx="744" cy="160" r="5" fill="#F4D98A" />
          </g>
        </g>

        {/* platform */}
        <rect x="0" y="236" width="860" height="44" fill="url(#platformG)" />
        <rect x="0" y="236" width="860" height="5" fill="#E7EBF0" />
        <g stroke="#AAB5C2" strokeWidth="1">
          {Array.from({ length: 22 }).map((_, i) => <line key={i} x1={i * 42} y1="241" x2={i * 42} y2="280" />)}
        </g>
        <rect x="0" y="274" width="860" height="10" fill="#A8B3C0" />

        {/* tracks */}
        <g>
          <rect x="0" y="304" width="860" height="56" fill="#C7B7A1" opacity="0.55" />
          {Array.from({ length: 30 }).map((_, i) => (
            <rect key={i} x={i * 32 - 10} y="304" width="20" height="10" rx="1" fill="#8A7668" opacity="0.55" />
          ))}
          <rect x="0" y="314" width="860" height="7" rx="2" fill="#7A8088" />
          <rect x="0" y="332" width="860" height="7" rx="2" fill="#7A8088" />
          <rect x="0" y="314" width="860" height="2" fill="#B8BEC6" opacity="0.8" />
          <rect x="0" y="332" width="860" height="2" fill="#B8BEC6" opacity="0.8" />
        </g>

        {/* locomotive (stationary) */}
        <g transform="translate(120 120)">
          {/* underframe */}
          <rect x="40" y="150" width="520" height="24" rx="6" fill="#2D3440" />
          <rect x="60" y="166" width="480" height="10" rx="3" fill="#1F252D" />
          {/* wheels/bogies */}
          {[120, 170, 220, 380, 430, 480].map((cx) => (
            <g key={cx}>
              <circle cx={cx} cy="184" r="22" fill="#2A2F38" />
              <circle cx={cx} cy="184" r="14" fill="#707985" />
              <circle cx={cx} cy="184" r="5" fill="#D7DEE8" />
              <circle cx={cx} cy="184" r="2" fill="#8A93A0" />
            </g>
          ))}
          {/* main body */}
          <path d="M70 70 L470 70 L545 95 L565 140 L565 150 L70 150 Q55 150 55 134 L55 86 Q55 70 70 70 Z" fill="url(#locoBody)" stroke="#24466F" strokeWidth="2" />
          {/* roof */}
          <path d="M85 58 L445 58 L500 72 L85 72 Z" fill="url(#locoRoof)" stroke="#B8C6D6" />
          <rect x="140" y="46" width="90" height="14" rx="3" fill="#C9D5E2" />
          <rect x="300" y="46" width="90" height="14" rx="3" fill="#C9D5E2" />
          {/* livery stripe */}
          <path d="M55 122 L565 122 L565 136 L55 136 Z" fill="#E7EDF3" opacity="0.92" />
          <path d="M55 136 L565 136 L565 142 L55 142 Z" fill="#D5A54A" opacity="0.95" />
          {/* front nose */}
          <path d="M470 70 L545 95 L565 140 L470 140 Z" fill="#3A6AA8" stroke="#24466F" />
          <path d="M500 86 L535 104 L548 140 L500 140 Z" fill="url(#windowG)" stroke="#90AFCF" />
          <path d="M500 86 L535 104 L548 140 L500 140 Z" fill="#FFFFFF" opacity="0.10" />
          {/* side windows */}
          {[110, 165, 220, 275, 330, 385].map((x, idx) => (
            <g key={x}>
              <rect x={x} y="86" width={idx === 5 ? 52 : 42} height="34" rx="5" fill="url(#windowG)" stroke="#8EABC9" />
              <rect x={x + 3} y="89" width={idx === 5 ? 18 : 14} height="28" rx="3" fill="#FFFFFF" opacity="0.12" />
            </g>
          ))}
          {/* side grills */}
          <g fill="#1F3F66" opacity="0.35">
            {[130, 145, 160, 300, 315, 330].map((x) => <rect key={x} x={x} y="96" width="4" height="54" rx="1" />)}
          </g>
          {/* headlight */}
          <g className="loco-hero__headlight">
            <rect x="548" y="112" width="12" height="16" rx="3" fill="#F6D978" />
            <path d="M560 114 L620 100 L620 144 L560 132 Z" fill="#F6D978" opacity="0.18" filter="url(#softGlow)" />
          </g>
          {/* marker light */}
          <rect x="548" y="96" width="8" height="8" rx="2" fill="#F0C96A" />
          {/* number board */}
          <rect x="430" y="98" width="52" height="18" rx="4" fill="#EEF3F8" stroke="#C8D5E3" />
          <text x="456" y="111" textAnchor="middle" fontSize="10" fontFamily="IBM Plex Mono, monospace" fill="#29486F">WDP-4</text>
          {/* front bumper / coupling */}
          <rect x="560" y="146" width="28" height="16" rx="3" fill="#3A404A" />
          <rect x="35" y="146" width="24" height="16" rx="3" fill="#3A404A" />
          {/* chassis details */}
          <rect x="90" y="146" width="420" height="4" rx="2" fill="#1B2230" opacity="0.35" />
        </g>

        {/* subtle exhaust */}
        {!reducedMotion && (
          <g className="loco-hero__exhaust" fill="#AEB8C5">
            <circle cx="430" cy="150" r="5" opacity="0.22" />
            <circle cx="442" cy="138" r="7" opacity="0.16" />
            <circle cx="458" cy="122" r="9" opacity="0.10" />
          </g>
        )}
      </svg>
      <div className="loco-hero__caption">
        <span className="loco-hero__label">Platform view</span>
        <span className="loco-hero__sub">Illustrative Indian diesel locomotive visual (stationary)</span>
      </div>
    </div>
  )
}
