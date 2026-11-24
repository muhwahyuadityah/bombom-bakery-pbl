---
name: Warm Artisanal Operations
colors:
  surface: '#fff8f6'
  surface-dim: '#ffd0bc'
  surface-bright: '#fff8f6'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#fff1ec'
  surface-container: '#ffeae1'
  surface-container-high: '#ffe2d7'
  surface-container-highest: '#ffdbcc'
  on-surface: '#301305'
  on-surface-variant: '#554334'
  inverse-surface: '#492817'
  inverse-on-surface: '#ffede6'
  outline: '#887362'
  outline-variant: '#dbc2ae'
  surface-tint: '#8d4f00'
  primary: '#8d4f00'
  on-primary: '#ffffff'
  primary-container: '#f28c00'
  on-primary-container: '#5a3100'
  inverse-primary: '#ffb875'
  secondary: '#735c00'
  on-secondary: '#ffffff'
  secondary-container: '#fed346'
  on-secondary-container: '#725b00'
  tertiary: '#924c00'
  on-tertiary: '#ffffff'
  tertiary-container: '#f28b2b'
  on-tertiary-container: '#5d2e00'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#ffdcc0'
  primary-fixed-dim: '#ffb875'
  on-primary-fixed: '#2d1600'
  on-primary-fixed-variant: '#6b3b00'
  secondary-fixed: '#ffe087'
  secondary-fixed-dim: '#ecc236'
  on-secondary-fixed: '#231a00'
  on-secondary-fixed-variant: '#574500'
  tertiary-fixed: '#ffdcc4'
  tertiary-fixed-dim: '#ffb780'
  on-tertiary-fixed: '#2f1500'
  on-tertiary-fixed-variant: '#6f3800'
  background: '#fff8f6'
  on-background: '#301305'
  surface-variant: '#ffdbcc'
typography:
  display-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 40px
    letterSpacing: -0.02em
  display-lg-mobile:
    fontFamily: Plus Jakarta Sans
    fontSize: 26px
    fontWeight: '700'
    lineHeight: 32px
    letterSpacing: -0.01em
  headline-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 24px
    fontWeight: '700'
    lineHeight: 32px
    letterSpacing: -0.01em
  headline-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 20px
    fontWeight: '600'
    lineHeight: 28px
    letterSpacing: 0em
  headline-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 18px
    fontWeight: '600'
    lineHeight: 24px
    letterSpacing: 0em
  title-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 16px
    fontWeight: '600'
    lineHeight: 22px
    letterSpacing: 0.005em
  body-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
    letterSpacing: 0.01em
  body-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
    letterSpacing: 0.01em
  body-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 12px
    fontWeight: '400'
    lineHeight: 16px
    letterSpacing: 0.02em
  label-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 14px
    fontWeight: '600'
    lineHeight: 20px
    letterSpacing: 0.01em
  label-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 12px
    fontWeight: '600'
    lineHeight: 16px
    letterSpacing: 0.03em
  label-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 10px
    fontWeight: '700'
    lineHeight: 14px
    letterSpacing: 0.05em
  currency-display:
    fontFamily: Plus Jakarta Sans
    fontSize: 22px
    fontWeight: '700'
    lineHeight: 28px
    letterSpacing: -0.01em
  tabular-stat:
    fontFamily: Plus Jakarta Sans
    fontSize: 16px
    fontWeight: '600'
    lineHeight: 20px
    letterSpacing: 0em
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  gutter: 1rem
  gutter-compact: 0.75rem
  margin: 1rem
  margin-tablet: 1.5rem
  space-xs: 0.25rem
  space-sm: 0.5rem
  space-md: 1rem
  space-lg: 1.5rem
  space-xl: 2rem
---

## Brand & Style

This design system establishes a focused, tactile, and warm operational workspace built specifically for fast-paced bakery inventory, batch tracking, point-of-sale verification, and kitchen coordination. The aesthetic balances the warmth and craft of baking with the structural clarity of modern operational software. 

The visual language draws from modern Material 3 conventions tailored for high-volume retail environments:
- **Atmosphere:** Warm, reliable, grounded, and clean. It avoids the sterile coldness of standard ERP software while eliminating decorative clutter that hampers speed.
- **Audience:** Kitchen supervisors, floor staff, inventory runners, and store managers conducting rapid shift handovers, stock reconciliations, and recipe recalculations under harsh ambient lighting.
- **Tone:** Professional, encouraging, and highly legible. Operational stress is reduced through calm cream surfaces, clear hierarchy, and distinct actionable color anchors.
- **Physicality:** Large, touch-friendly tap targets (minimum 48dp) with tactile tap states, subtle depth through warm-tinted ambient shadows, and pill/rounded card contours that make one-handed mobile navigation intuitive and error-resistant.

## Colors

The palette relies on a balanced ratio: 70% soft warm neutrals, 20% dark espresso structural type and borders, and 10% purposeful energetic accents. Screens must never be flooded with solid orange surfaces; orange is strictly an operational affordance indicator.

### Core Canvas & Surfaces
- **Page Background (`#FFF9EB`):** A soft, buttery cream reducing glare during long shifts under flour dust and fluorescent lamps.
- **Card / Primary Surface (`#FFFEFA`):** An illuminated warm off-white delivering separation over the page background.
- **Surface Alt / Input Fields (`#FDF4E3`):** Recessed, low-strain cream used for data inputs, read-only field containers, and nested module trays.
- **Borders & Dividers (`#E9D8B7`):** Warm structural divider tone delivering clear boundaries without high visual friction.

### Primary Accents & States
- **Primary Brand / Action (`#F28C00`):** Reserved strictly for primary call-to-actions, active bottom navigation states, batch confirmations, and positive state toggles.
- **Primary Pressed / Active (`#C96B00`):** Deep caramel orange for tactile press states and focal progress bars.
- **Secondary Accent (`#FFD447`):** Golden yellow for secondary highlights, badge indicators, and high-priority shift reminders.
- **Secondary Subdued (`#FFF1C2`):** Soft cream highlight used behind secondary badges, active chips, and selected list card fills.

### Typography & Content
- **Text Primary (`#402010`):** Dark roasted espresso. Supplies maximum contrast against `#FFF9EB` and `#FFFEFA` while remaining warmer and softer than harsh pure black (`#000000`).
- **Text Secondary / Muted (`#76543A`):** Medium brown for metadata, timestamps, input helper text, and column headers.

### Semantic & Operational Alerts
- **Success (`#38865B` / Container `#E6F4EA`):** Bake complete, stock verified, batch passed inspection.
- **Warning (`#D88A16` / Container `#FEF7E0`):** Low flour/butter threshold, pending expiry, unverified batch.
- **Error / Danger (`#C94C43` / Container `#FCE8E6`):** Stock shortage, failed QA check, cancelled production order.
- **Info (`#1B73E8` / Container `#E8F0FE`):** System sync, audit trail note, central kitchen memo.

## Typography

The typography is optimized for quick scanning and numeric precision in mobile Android views. **Plus Jakarta Sans** provides open letter counters, geometric geometric balance, and tall x-heights suited for operational lists.

### Numeric & Currency Rules
- All numeric displays (stock counts, baking weights, batch numbers, IDR currency formatting like `Rp 450.000`) must activate OpenType tabular figures (`font-variant-numeric: tabular-nums`). This guarantees columnar alignment across tables and list views.
- Indonesian currency prefix (`Rp`) should be displayed in medium weight with a non-breaking space before the amount (e.g., `Rp 125.000`), keeping the symbol attached to the integer value.

### Hierarchy & Language Guidelines
- All system text is authored in clear, professional **Bahasa Indonesia**. Microcopy must be direct and action-oriented (e.g., *Simpan Batch*, *Tambah Stok*, *Riwayat Produksi*, *Stok Menipis*).
- Never use all-caps for body or headline text; restrict uppercase strictly to micro badges (`label-sm`), such as batch status indicators (`SELESAI`, `PROSES`, `DITOLAK`).

## Layout & Spacing

The layout is built around a vertical fluid mobile framework strictly designed for thumb-reach operations and single-hand holding.

### Grid Architecture
- **Mobile Handheld (320dp - 599dp):** Single-column fluid view with `16px` (`margin`) outer horizontal safe padding. 4-column sub-grid for metric cards and quick action tiles with `12px` or `16px` gutters.
- **Tablet / Kitchen Display (600dp - 840dp+):** Dual-pane master-detail layout with `24px` (`margin-tablet`) margins and `16px` gutters, allowing simultaneous viewing of the recipe queue and batch status.

### Operational Touch Geometry
- Every interactive element (buttons, chip pills, stepper controls, calendar pickers) must enforce an absolute minimum touch zone of **48dp × 48dp**. Visual indicators may be smaller, but bounding hit targets expand using standard padding.
- Key submission actions are anchored within the bottom 30% of the viewport (the primary thumb zone) to reduce wrist fatigue during continuous data entry.

## Elevation & Depth

Visual hierarchy leverages Material 3 tonal separation supplemented with warm-tinted ambient shadows. Avoid cold charcoal or neutral grey dropshadows, which clash with the bakery palette.

### Elevation Hierarchy
- **Level 0 (Canvas Base):** `#FFF9EB` page background. Completely flat without shadow.
- **Level 1 (Card & Module Surface):** `#FFFEFA` with a subtle `1px` border in `#E9D8B7`. Complemented by a warm ambient shadow: `box-shadow: 0px 2px 8px rgba(64, 32, 16, 0.04)`.
- **Level 2 (Active Touch / Floating Quick Filters):** Used for elevated cards, active search fields, and secondary app bars. `box-shadow: 0px 4px 12px rgba(64, 32, 16, 0.08)`.
- **Level 3 (Modals, Bottom Sheets & Sticky Actions):** Bottom navigation bars, batch adjustment sheets, and barcode scanner overlays. `box-shadow: 0px -4px 20px rgba(64, 32, 16, 0.12)`.
- **Level 4 (Toasts & Floating Action Buttons):** Floating confirmation snackbars and action triggers. `box-shadow: 0px 8px 24px rgba(242, 140, 0, 0.25)`.

## Shapes

The design system enforces a soft, modern geometric profile with corner radii concentrated between **12px (`0.75rem`) and 16px (`1rem`)**. This structure reflects both modern Android Material design and the organic nature of bread and pastry forms without compromising density.

### Shape Classifications
- **Base Cards & Modules:** `rounded-lg` (16px / `1rem`) corner radius. Applies to inventory cards, metric summaries, and modal containers.
- **Inputs & Dropdowns:** `rounded-md` (12px / `0.75rem`) corner radius. Balances structure with soft ergonomics.
- **Chips, Badges & Action Buttons:** Full pill format (`9999px` / `rounded-full`) for status chips and filter tags. Standard CTAs use 12px or 16px corners to preserve internal alignment with field inputs.
- **Micro Badges & Numeric Avatars:** `rounded-sm` (6px) or circular for order step numbers.

## Components

### 1. Buttons
- **Primary Button (CTA):** Solid warm orange `#F28C00` background, pure white text (`#FFFFFF`) or espresso `#402010`, font weight 600 (`label-lg`). Height 48dp minimum, `rounded-md` (12px). Pressed state shifts to `#C96B00`. Example: *Konfirmasi Batch*, *Simpan Transaksi*.
- **Secondary Button:** Outlined with `1.5px` border in `#E9D8B7`, warm cream `#FFFEFA` background, `#402010` label. Pressed state shifts background to `#FDF4E3`. Example: *Batal*, *Cetak Label*.
- **Tonal / Ghost Button:** Transparent background, `#76543A` label. Hover/press shows `#FFF1C2`. Used for tertiary actions such as *Lihat Detail*.

### 2. Input Fields & Steppers
- **Text Inputs:** Background `#FDF4E3`, border `1px solid #E9D8B7`, text `#402010`, placeholder `#76543A`. Height 52dp. Active focus state elevates border to `2px solid #F28C00`.
- **Quantity Steppers (Numeric Stock Counter):** A three-part inline control composed of a minus button (`-`), high-contrast center display (`tabular-stat`), and plus button (`+`). Touch targets for buttons are exactly 48dp × 48dp to eliminate mistaps when flour or liquids are present.

### 3. Cards & List Items
- **Inventory & Batch Item Card:** Background `#FFFEFA`, border `1px solid #E9D8B7`, corner radius 16px. Padding `16px`. Title in `title-md`, secondary brown metrics (`Stok: 24 pcs`, `Expired: 14:00`). Contains trailing chevron or quick-action icon.
- **Active / Selected Card:** Subtle border change to `2px solid #F28C00` with background retaining `#FFFEFA`.

### 4. Chips & Status Badges
- **Status Badges (Pill):** Height 26dp, pill shape. 
  - *Selesai / Cukup:* Background `#E6F4EA`, text `#38865B`.
  - *Perlu Dibuat / Hampir Habis:* Background `#FEF7E0`, text `#D88A16`.
  - *Kritis / Ditolak:* Background `#FCE8E6`, text `#C94C43`.
- **Filter Chips:** Unselected has `#FFFEFA` background, `#E9D8B7` border, `#76543A` text. Selected has `#FFF1C2` background, `#F28C00` border, `#402010` bold text.

### 5. Checkboxes & Radio Controls
- Minimum hit target 48dp with visual box size 22dp × 22dp.
- Unchecked: `#E9D8B7` border with `#FFFEFA` fill.
- Checked: `#F28C00` solid fill with white checkmark glyph.

### 6. Operational Domain Components
- **Baking Schedule Progress Card:** Displays recipe name (*Roti Sisir Mentega*), current stage tag (*Proofing*, *Oven*, *Cooling*), and remaining countdown timer in large tabular text.
- **Low-Stock Alert Bar:** A high-visibility banner fixed at the top of the inventory screen using container `#FEF7E0` and border `#D88A16` to flag items requiring immediate kitchen replenishment.