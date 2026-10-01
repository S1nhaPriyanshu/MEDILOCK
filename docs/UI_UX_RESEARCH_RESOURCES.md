# MEDLOCK Android App — UI/UX Design Resources & Guidelines

## Source References\
- Android Developer Docs: Material 3, Notification Channels, Accessibility\
- WCAG 2.2 (Web Content Accessibility Guidelines) — applies to mobile UI\
- NIH/NIA elderly health app design guidance\

---

## ELDERLY-FOCUSED UI/UX SPECIFICATIONS FOR MEDLOCK

### 1. Touch Targets
- Minimum: 48dp x 48dp (Android Material spec)\
- Recommended for elderly: 64dp x 64dp or larger (easier for shaky hands)\
- Spacing between targets: minimum 8dp

### 2. Typography / Text
- Font size: minimum 18sp body, 24sp headings (elderly-friendly)\
- Font family: sans-serif (Roboto / Open Sans) — high readability\
- Line height: 1.5x minimum\
- Contrast ratio: 7:1 or higher (WCAG AAA) — use dark text (#222222) on light background (#FFFFFF)\

### 3. Color / Contrast
- High-contrast palette: navy (#0A2540), white (#FFFFFF), teal accent (#00A896)\
- Avoid pure red/green pairs (color blindness) — use icons + text together\
- Background: white or very light gray (#F5F5F0) — reduces glare\
- Button colors: solid filled, not outline — easier to see\

### 4. Layout / Navigation
- Single-column layout — no horizontal scrolling\
- Bottom navigation (3 max items) — thumb-reachable\
- Large back/home buttons — never hide critical actions in menus\
- 2-step max to complete any action (dose acknowledgment, set reminder)\

### 5. Notifications (Critical for Reminders)
- Notification channel: IMPORTANCE_HIGH (heads-up, sound, vibration)\
- Tone: loud, distinct — not same as regular phone notifications\
- Content: show EXACT pill name + compartment + dosage ("Take Lisinopril 10mg — Compartment 3")\
- Lock screen visibility: show full content so caregiver can see

### 6. Buttons / Components
- Large rounded-rectangle buttons (corner radius 12-16dp)\
- Icons alongside all text labels (pill icon, clock icon, check mark)\
- Primary action (acknowledge dose): full-width, 72dp height, teal fill\
- Secondary (dismiss/remind later): outline style, gray\

### 7. Accessibility Features
- TalkBack labels on every button and image\
- Content descriptions for pill images\
- Focus indication: high-visibility ring on focused element\
- Screen-reader friendly: logical reading order (top-to-bottom, left-to-right)\
- Dynamic text support: resizes properly up to 200%\

### 8. Weekly Report Design
- Card-based layout: one card per medicine\
- Visual progress bars (not just numbers) — green for taken, orange for missed\
- Large percentage numbers (48sp+) — easy to see at a glance\
- Simple table: Medicine | Dose Time | Taken | Missed — 3 columns max\

### 9. Secure / Auth UI
- Login screen: large email/password fields (48dp height)\
- Biometric prompt: fingerprint icon + text explanation\
- PIN entry: large numeric keypad (not keyboard) — easier for elderly\
- Role selection visual: Patient vs Caregiver cards with icons\

---

## KEY DESIGN REFERENCES (Citation Style)
- [Material 3 Design System](https://m3.material.io/) — components, typography, spacing
- [Android Accessibility Overview](https://developer.android.com/guide/topics/ui/accessibility) — TalkBack, focus
- [Notification Channels](https://developer.android.com/develop/ui/views/notifications/channels) — importance levels
- [WCAG 2.2 Guidelines](https://www.w3.org/WAI/WCAG22/Understanding/) — contrast, text sizing
- [NIH/NIA Elderly Tech Design](https://www.nia.nih.gov/) — aging, vision, motor considerations

---

## MEDLOCK-SPECIFIC COLOR PALETTE (Proposed)
- Background: #F9F7F2 (warm off-white — reduces glare)
- Primary text: #1E293B (dark navy)
- Secondary: #475569 (slate gray)
- Primary action: #0D9488 (teal — calm, medical feel)
- Success: #16A34A (green — dose acknowledged)
- Alert/warning: #EAB308 (amber — missed dose, not red — less alarming)
- Card surface: #FFFFFF with 2dp shadow
