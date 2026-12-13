type TrainProps = { className?: string }

export function Train({ className }: TrainProps) {
  return (
    <svg
      className={className}
      viewBox="0 0 860 210"
      role="img"
      aria-label="Modern passenger train illustration"
      xmlns="http://www.w3.org/2000/svg"
    >
      <defs>
        <linearGradient id="bodyGrad" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stopColor="#FBFCFE" />
          <stop offset="100%" stopColor="#E8EDF4" />
        </linearGradient>
        <linearGradient id="noseGrad" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0%" stopColor="#F4F7FB" />
          <stop offset="100%" stopColor="#DCE5F0" />
        </linearGradient>
        <linearGradient id="windowGrad" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stopColor="#5A93D8" />
          <stop offset="100%" stopColor="#2F5F9E" />
        </linearGradient>
        <linearGradient id="glassSheen" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0%" stopColor="#FFFFFF" stopOpacity="0.55" />
          <stop offset="100%" stopColor="#FFFFFF" stopOpacity="0" />
        </linearGradient>
      </defs>

      {/* undercarriage */}
      <rect x="120" y="150" width="620" height="18" rx="6" fill="#2A2F38" />
      <rect x="120" y="162" width="620" height="6" rx="3" fill="#1C1F26" opacity="0.9" />

      {/* wheels */}
      {[
        185, 245, 385, 445, 585, 645,
      ].map((cx) => (
        <g key={cx}>
          <circle cx={cx} cy="176" r="20" fill="#1F232B" />
          <circle cx={cx} cy="176" r="13" fill="#6B7280" />
          <circle cx={cx} cy="176" r="5" fill="#DCE2EA" />
        </g>
      ))}

      {/* rear car */}
      <g>
        <path d="M120 58 H420 V150 H120 Q108 150 108 136 V72 Q108 58 120 58 Z" fill="url(#bodyGrad)" stroke="#C9D5E3" strokeWidth="2" />
        <rect x="128" y="76" width="58" height="40" rx="6" fill="url(#windowGrad)" />
        <rect x="128" y="76" width="58" height="40" rx="6" fill="url(#glassSheen)" />
        <rect x="198" y="76" width="58" height="40" rx="6" fill="url(#windowGrad)" />
        <rect x="198" y="76" width="58" height="40" rx="6" fill="url(#glassSheen)" />
        <rect x="268" y="76" width="58" height="40" rx="6" fill="url(#windowGrad)" />
        <rect x="268" y="76" width="58" height="40" rx="6" fill="url(#glassSheen)" />
        <rect x="338" y="76" width="58" height="40" rx="6" fill="url(#windowGrad)" />
        <rect x="338" y="76" width="58" height="40" rx="6" fill="url(#glassSheen)" />
        <rect x="236" y="128" width="44" height="22" rx="4" fill="#D7DEE8" stroke="#BFC9D6" />
        <rect x="150" y="128" width="70" height="4" rx="2" fill="#2F6FED" opacity="0.85" />
      </g>

      {/* connector */}
      <rect x="418" y="96" width="18" height="36" rx="3" fill="#BFC9D6" />

      {/* front car / nose */}
      <g>
        <path d="M436 58 H700 Q760 60 800 95 Q830 120 832 150 H436 Z" fill="url(#noseGrad)" stroke="#C9D5E3" strokeWidth="2" />
        {/* windshield */}
        <path d="M690 72 H740 Q772 82 796 112 L742 122 Q720 100 690 96 Z" fill="url(#windowGrad)" stroke="#8FA9C8" strokeWidth="1.5" />
        <path d="M690 72 H740 Q772 82 796 112 L742 122 Q720 100 690 96 Z" fill="url(#glassSheen)" />
        {/* side windows */}
        <rect x="456" y="76" width="58" height="40" rx="6" fill="url(#windowGrad)" />
        <rect x="456" y="76" width="58" height="40" rx="6" fill="url(#glassSheen)" />
        <rect x="526" y="76" width="58" height="40" rx="6" fill="url(#windowGrad)" />
        <rect x="526" y="76" width="58" height="40" rx="6" fill="url(#glassSheen)" />
        <rect x="596" y="76" width="58" height="40" rx="6" fill="url(#windowGrad)" />
        <rect x="596" y="76" width="58" height="40" rx="6" fill="url(#glassSheen)" />
        {/* door */}
        <rect x="664" y="84" width="28" height="66" rx="4" fill="#D7DEE8" stroke="#BFC9D6" />
        <line x1="678" y1="88" x2="678" y2="146" stroke="#BFC9D6" />
        {/* accent stripe */}
        <path d="M436 132 H792 Q805 132 818 138 L818 144 H436 Z" fill="#2F6FED" opacity="0.9" />
        <path d="M120 132 H420 V144 H120 Z" fill="#2F6FED" opacity="0.9" />
        {/* headlight */}
        <path d="M815 122 Q828 128 832 142 L814 146 Q808 136 800 130 Z" fill="#F7D774" stroke="#E7C85A" />
        <path d="M822 146 L840 150 L822 154 Z" fill="#F7D774" opacity="0.55" />
        {/* front bumper detail */}
        <path d="M790 150 H832 V158 Q820 166 800 166 H790 Z" fill="#3A404A" />
      </g>

      {/* roof line */}
      <path d="M130 58 H700 Q752 60 786 86" fill="none" stroke="#F3F5F7" strokeWidth="3" strokeLinecap="round" />
      {/* top antenna */}
      <rect x="360" y="46" width="40" height="6" rx="2" fill="#9AA3AE" />
      <rect x="377" y="36" width="6" height="10" rx="2" fill="#9AA3AE" />
    </svg>
  )
}
