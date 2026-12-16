---
name: RetractIQ
description: Shelf Edge, a light Android system where every IP complaint case is a shelf-edge label with its age set like a price
colors:
  shelf: "#ECEDE8"
  shelf-deep: "#E2E3DC"
  label: "#FFFFFF"
  label-field: "#F8F8F5"
  rule: "#E1E2DB"
  rule-strong: "#C4C6BD"
  ink: "#141513"
  ink-2: "#55574F"
  ink-3: "#6E7068"
  ink-disabled: "#A9ABA2"
  ink-pressed: "#2C2E2A"
  signal: "#FFD23F"
  signal-pressed: "#F0C22C"
  markdown: "#C8341D"
  markdown-wash: "#FBE9E4"
  status-new: "#141513"
  status-sent: "#2D5B8C"
  status-replied: "#8A5A00"
  status-agreed: "#8A5A00"
  status-submitted: "#2F6B4F"
  status-cleared: "#2F6B4F"
  status-refused: "#C8341D"
  status-noreply: "#6E7068"
typography:
  display:
    fontFamily: "Archivo, sans-serif"
    fontSize: "30sp"
    fontWeight: 800
    lineHeight: 1.04
    letterSpacing: "-0.025em"
  headline:
    fontFamily: "Archivo, sans-serif"
    fontSize: "26sp"
    fontWeight: 800
    letterSpacing: "-0.02em"
  title:
    fontFamily: "Archivo, sans-serif"
    fontSize: "21sp"
    fontWeight: 700
    letterSpacing: "-0.015em"
  title-small:
    fontFamily: "Archivo, sans-serif"
    fontSize: "16sp"
    fontWeight: 600
    letterSpacing: "-0.005em"
  section:
    fontFamily: "Archivo, sans-serif"
    fontSize: "16sp"
    fontWeight: 700
    letterSpacing: "-0.005em"
  body:
    fontFamily: "Archivo, sans-serif"
    fontSize: "15sp"
    fontWeight: 400
    lineHeight: "19sp"
    letterSpacing: "0em"
  meta:
    fontFamily: "Archivo, sans-serif"
    fontSize: "13.5sp"
    fontWeight: 400
    lineHeight: "15.5sp"
  label:
    fontFamily: "Archivo, sans-serif"
    fontSize: "13.5sp"
    fontWeight: 600
    letterSpacing: "0em"
  button:
    fontFamily: "Archivo, sans-serif"
    fontSize: "15sp"
    fontWeight: 600
    letterSpacing: "0em"
  tag:
    fontFamily: "Archivo, sans-serif"
    fontSize: "10.5sp"
    fontWeight: 700
    letterSpacing: "0.06em"
  nav-label:
    fontFamily: "Archivo, sans-serif"
    fontSize: "12sp"
    fontWeight: 500
  mono:
    fontFamily: "Red Hat Mono, monospace"
    fontSize: "13sp"
    fontWeight: 400
    letterSpacing: "0.01em"
  mono-strong:
    fontFamily: "Red Hat Mono, monospace"
    fontSize: "13sp"
    fontWeight: 500
    letterSpacing: "0.01em"
  price-row:
    fontFamily: "Archivo Condensed, sans-serif"
    fontSize: "30sp"
    fontWeight: 800
    lineHeight: 1
    letterSpacing: "-0.01em"
    fontFeature: "tnum"
  price-detail:
    fontFamily: "Archivo Condensed, sans-serif"
    fontSize: "56sp"
    fontWeight: 800
    lineHeight: 1
    letterSpacing: "-0.01em"
    fontFeature: "tnum"
  price-hero:
    fontFamily: "Archivo Condensed, sans-serif"
    fontSize: "68sp"
    fontWeight: 800
    lineHeight: 1
    letterSpacing: "-0.01em"
    fontFeature: "tnum"
rounded:
  tag: "2dp"
  control: "4dp"
  sheet: "8dp"
spacing:
  row-inset: "16dp"
  gutter: "20dp"
  xl: "24dp"
  section-top: "28dp"
  list-bottom: "120dp"
components:
  button-primary:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.label}"
    typography: "{typography.button}"
    rounded: "{rounded.control}"
    padding: "0 20dp"
    height: "52dp"
  button-primary-pressed:
    backgroundColor: "{colors.ink-pressed}"
    textColor: "{colors.label}"
  button-primary-disabled:
    backgroundColor: "{colors.shelf-deep}"
    textColor: "{colors.ink-disabled}"
  button-signal:
    backgroundColor: "{colors.signal}"
    textColor: "{colors.ink}"
    typography: "{typography.button}"
    rounded: "{rounded.control}"
    padding: "0 20dp"
    height: "52dp"
  button-signal-pressed:
    backgroundColor: "{colors.signal-pressed}"
    textColor: "{colors.ink}"
  button-outline:
    backgroundColor: "{colors.label}"
    textColor: "{colors.ink}"
    typography: "{typography.button}"
    rounded: "{rounded.control}"
    height: "52dp"
  chip-filter:
    backgroundColor: "{colors.label}"
    textColor: "{colors.ink}"
    typography: "{typography.label}"
    rounded: "{rounded.control}"
    padding: "0 10dp"
    height: "36dp"
  chip-filter-selected:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.label}"
  text-field:
    backgroundColor: "{colors.label}"
    textColor: "{colors.ink}"
    typography: "{typography.body}"
    rounded: "{rounded.control}"
  status-tag:
    backgroundColor: "{colors.label}"
    textColor: "{colors.status-sent}"
    typography: "{typography.tag}"
    rounded: "{rounded.tag}"
    padding: "10dp 12dp 4dp 6dp"
  status-tag-cleared:
    backgroundColor: "{colors.status-cleared}"
    textColor: "{colors.label}"
  case-row:
    backgroundColor: "{colors.label}"
    textColor: "{colors.ink}"
    padding: "12dp 20dp"
    height: "76dp"
  due-sticker:
    backgroundColor: "{colors.signal}"
    textColor: "{colors.ink}"
    typography: "{typography.price-row}"
    rounded: "{rounded.tag}"
    padding: "2dp 4dp"
  due-label:
    backgroundColor: "{colors.signal}"
    textColor: "{colors.ink}"
    rounded: "{rounded.control}"
    padding: "16dp"
  settings-row:
    backgroundColor: "{colors.label}"
    textColor: "{colors.ink}"
    typography: "{typography.body}"
    padding: "0 20dp"
    height: "56dp"
  bottom-nav:
    backgroundColor: "{colors.label}"
    textColor: "{colors.ink-3}"
    typography: "{typography.nav-label}"
  bottom-nav-active:
    backgroundColor: "{colors.shelf-deep}"
    textColor: "{colors.ink}"
    rounded: "{rounded.control}"
    width: "60dp"
    height: "32dp"
  dialog:
    backgroundColor: "{colors.label}"
    textColor: "{colors.ink}"
    rounded: "{rounded.sheet}"
---

# Design System: RetractIQ

## Overview

**Creative North Star: "Shelf Edge"**

RetractIQ borrows its look from the shelf-edge labels and markdown stickers in the store aisles where resellers source stock. Each complaint case is a white label on a pale grey shelf. Its age is printed like a price, and its status is a small square tag stuck over the tags it had before, so a case that has moved further carries a thicker stack. The app is a working tool used on a phone between other jobs, so the screens are dense lists of rows rather than dashboards of tiles.

The ground is light and almost colourless. Ink black carries nearly everything: text, the primary button, the selected filter, the active switch. One yellow, the colour of a price sticker, means "this is due now" and appears nowhere else apart from the brand mark. A markdown red marks errors and destructive actions. Status colours exist only on status tags and the small square markers that echo them. Surfaces are flat, corners are nearly square, and motion is limited to things settling into place when their state changes.

The system is light only. There is no dark theme, by the owner's choice.

**Key Characteristics:**
- Pale shelf-grey ground with full-width white label rows separated by 1dp rules.
- Ink does almost all the work; yellow is reserved for what is due now.
- Ages and counts are set like shelf prices in a condensed heavy face with a small raised unit.
- Status is a square tag with the edges of earlier tags peeking out behind it.
- Flat surfaces, 2dp and 4dp corners, a standard Material bottom bar.

## Colors

A near-neutral palette of greys and ink, with one yellow for urgency, one red for danger, and a set of muted status inks that only appear on tags.

### Primary
- **Shelf Ink** (`ink`): text, icons, the primary button, selected filter chips, the checked switch track, the passed segments of the step rule, and the active bottom-bar item. It is the app's real primary colour; the theme maps `colorPrimary` to it.
- **Pressed Ink** (`ink-pressed`): the pressed state of the ink button.

### Secondary
- **Price-Sticker Yellow** (`signal`): the "due now" colour. It fills the Home due label, the sticker behind a due case's age, the sticker behind the due count in the Home tally, and the main case-detail button while a follow-up is due. It is also the field of the logo mark, and appears nowhere else.
- **Pressed Yellow** (`signal-pressed`): pressed state of the yellow button, and the second label peeking out under the Home due label when more than one follow-up is due.

### Tertiary
- **Markdown Red** (`markdown`): field errors, error banners, the destructive button in confirm dialogs, and the Refused status tag.
- **Markdown Wash** (`markdown-wash`): the background of the inline error banner.

### Neutral
- **Shelf Grey** (`shelf`): the window background, status bar and toolbars. Section heads and screen titles sit directly on it.
- **Deep Shelf** (`shelf-deep`): avatar and monogram tiles, the active bottom-bar indicator, the unchecked switch track, the lower band of the wave, and disabled button fills.
- **Label White** (`label`): list rows, grouped settings, the case header, fields, dialogs, bottom sheets and the bottom bar.
- **Field White** (`label-field`): the faint fill of ASIN chips on the case detail.
- **Rule** (`rule`): the 1dp lines between rows, the empty segments of the step rule, and the top edge of the bottom bar.
- **Strong Rule** (`rule-strong`): outlines of fields, search bars, outline buttons, unselected chips, popups, and the peeking edges of earlier status tags.
- **Ink 2** (`ink-2`): body copy, meta lines, row values, row icons and mono IDs.
- **Ink 3** (`ink-3`): hints, inactive nav items, unchecked boxes and ASINs under an age.
- **Disabled Ink** (`ink-disabled`): text on disabled buttons.

### Status inks
Each status has an ink used for its tag outline and word. New is plain ink. Request sent is a dull blue (`status-sent`). Replied and Agreed share an ochre (`status-replied`, `status-agreed`) because both mean the user has to act. Submitted and Cleared share a green (`status-submitted`, `status-cleared`); Cleared is the only filled tag. Refused uses markdown red. No reply uses `status-noreply` grey with a dashed outline, so it reads as stopped without relying on colour.

### Named Rules
**The Due-Now Rule.** Yellow means one thing: an action is due today. If nothing is due, nothing on the screen is yellow except the logo mark. The Home due label turns white when the queue is empty, and the case-detail button falls back to ink.

**The Tags-Only Rule.** Status inks appear only on status tags, tag-shaped square markers (timeline, the "move to" status buttons, the owner hint) and the current segment of the step rule. Colour on a row therefore always means "this is a status".

**The Ink-Does-the-Work Rule.** Every primary action, selection and active state is ink on white or white on ink. Do not introduce a brand accent for them.

## Typography

**Display Font:** Archivo (sans-serif fallback), weights 400 to 800
**Price Font:** Archivo condensed, heavy (800), with tabular figures
**Label/Mono Font:** Red Hat Mono, regular and medium

**Character:** Archivo is a grotesque with a slightly industrial feel that suits labels and tickets. Its condensed heavy cut sets ages and counts the way supermarket prices are printed, and Red Hat Mono marks anything a user copies or compares, such as complaint IDs, ASINs and dates. All three are SIL Open Font License files bundled in `res/font`.

### Hierarchy
- **Display** (800, 30sp, line height 1.04, -0.025em): the two-line Home headline and the big screen titles (Cases, Rights owners, Welcome back).
- **Headline** (800, 26sp, -0.02em): large screen headings below display size.
- **Title** (700, 21sp, -0.015em): the owner name on the due label and case header, dialog titles, the Home wordmark at 18sp.
- **Title small** (600, 16sp): row titles (owner names in case rows), toolbar titles.
- **Section** (700, 16sp): sentence-case section heads such as "Recent cases" and "Update the status", with 28dp above and 10dp below.
- **Body** (400, 15sp, 4sp extra line spacing): secondary copy in `ink-2`; a body-ink variant in `ink` is the default for plain text views and settings row labels.
- **Meta** (400, 13.5sp): store names, "Day 3 follow-up due", fact labels at 12.5sp.
- **Label** (600, 13.5sp): chip text.
- **Button** (600, 15sp, no tracking): every button, in sentence case.
- **Tag** (700, 10.5sp, 0.06em, uppercase): the word printed on a status tag. This is the only uppercase, tracked text in the app.
- **Mono** (Red Hat Mono 400, 13sp): complaint IDs, ASINs, dates and the profile email. Mono strong (500) for the complaint ID in the case header. Fact values under the case header are words, so they use Archivo semibold at 14.5sp, not mono.
- **Price** (Archivo condensed 800, tabular, font padding removed): ages and rates. It comes in three sizes: 30sp in list rows, 56sp in the case header, 68sp on the Home due label.

### Named Rules
**The Price Rule.** A number the user judges at a glance (case age, retraction rate) is set as a price: condensed heavy digits with the unit (`d`, `%`) at 42% size, raised so its top lines up with the top of the digits. Use only the three price sizes, always right-aligned in their own column.

**The One Caps Rule.** Uppercase with tracking belongs to the status tag word only. Section heads, buttons and labels stay in sentence case.

## Layout

The app is a single column on a 20dp gutter. Screen titles, section heads, tallies and search bars sit on the shelf grey; lists sit below them as full-bleed white blocks running edge to edge, so the shelf and the labels read as two planes without any card borders.

Rows are full width with 20dp side padding. A case row is at least 76dp tall with the owner name on top, the tag stack and store or due note beneath, and a fixed right-hand column (at least 64dp wide) holding the age price with the first ASIN in small mono under it. Settings and owner-stat rows are 56dp minimum with a 22dp icon, a 16dp gap, a flexible label and a right-aligned value. Rules between rows start under the text (58dp in for icon rows, 20dp for case rows) and run off the right edge.

The Home screen stacks a 60dp top row (24dp mark, wordmark, 48dp avatar), the display headline, a date line, the yellow due label inset 12dp from each edge, a one-sentence tally that wraps without separating a number from its words, and the Recent cases list. The case detail puts a white header block (owner, price, tag stack, complaint ID, ASIN chips, four fact columns that add what the header does not show: filed, request sent, next follow-up and listing count, then the step rule) above shelf-grey sections for the main action, status buttons, rights owner, notes and timeline.

Lists end with 120dp of bottom padding so the last row clears the bottom bar and the Cases screen's "New case" button. Touch targets are at least 48dp; chips enforce the minimum touch size even at 36dp visual height.

## Elevation & Depth

The system is flat. Cards, buttons, the extended "New case" button and the bottom bar all have zero elevation, and Material's elevation overlay is turned off in the theme and in dialogs. Depth comes from two planes of colour (shelf grey under label white), 1dp rules, and physical layering: earlier status tags peek out from behind the current one, and a second yellow label peeks out under the Home due label when more than one follow-up is due.

### Named Rules
**The No-Shadow Rule.** Nothing casts a shadow. To lift something, put it on white over grey or stack an offset edge behind it.

## Shapes

Corners are nearly square and chosen by role. Status tags, due stickers and the peeking tag edges use 2dp. Buttons, fields, chips, search bars, the due label, case cards, popups, monogram tiles and the nav indicator use 4dp. Dialogs and the top corners of bottom sheets use 8dp. The step-rule segments are 6dp bars with 1dp corners and 3dp gaps. The only circles are the profile avatar and the small live dot on Rights owners.

Outlines are always 1dp: `rule-strong` for neutral edges, the status ink for a tag, ink for a focused field (which thickens to 2dp). The wave backgrounds are the one curved form: the die-cut edge of a roll of shelf stickers, drawn as a band with a wavy edge and thin wave rules beside it. `wave_shelf` (grey) hangs from the top of Login and Sign up and sits at the bottom of Splash and Welcome. It is always grey, so yellow keeps its single meaning.

## Components

### Buttons
Solid, nearly square, and pressed by shrinking.
- **Shape:** 4dp corners, 52dp tall (48dp on the due label), 20dp side padding.
- **Primary:** ink fill, white text. Pressed turns `ink-pressed`; disabled is `shelf-deep` with `ink-disabled` text.
- **Due now:** the yellow variant with ink text, used only for the action that is due (the case-detail "Send day 3 follow-up" button). On the Home due label the send button is reversed instead: ink fill with yellow text and a yellow send icon, so it reads against the yellow label.
- **Outline:** white fill, 1dp `rule-strong` outline, ink text. On the yellow label its outline turns ink.
- **Text:** ink text, no container, for links such as "All cases" and "Forgot password?".
- **Press:** buttons scale to 97% in 100ms and settle back over 360ms; rows and cards scale to 98.5% and back.

### Chips
- **Style:** square filter tags at 36dp, 4dp corners, 1dp `rule-strong` outline on white, label type in ink, 10dp side padding, no check icon.
- **State:** selected flips to an ink fill with an ink outline and white text. Counts sit inside the chip ("Due 1", "Waiting 3").
- **Status buttons:** "Owner replied", "No reply" and the other move-to actions are outline buttons with a 10dp square marker in the target status ink before the text.

### Cards / Containers
- **Corner Style:** 4dp where a container stands alone (the due label); list rows and groups are full-bleed with square corners.
- **Background:** label white on shelf grey; the due label is yellow.
- **Shadow Strategy:** none (see Elevation & Depth).
- **Border:** none on containers; rows are separated by 1dp `rule` lines.
- **Internal Padding:** 16dp inside the due label, 12dp by 20dp inside case rows.

### Inputs / Fields
- **Style:** Material outlined box on white, 1dp `rule-strong` outline, 4dp corners, 16sp Archivo input text, `ink-3` hint, leading icon in `ink-3`.
- **Focus:** the outline turns ink and thickens to 2dp; the floating label and leading icon turn ink. The text cursor is ink and the selection highlight is translucent yellow.
- **Error / Disabled:** outline, error text and error icon in markdown red, and the field shakes sideways once. Form-level errors use a 4dp markdown-wash banner.
- **Search:** a white 4dp strip with a 1dp `rule-strong` outline and a leading search icon.

### Navigation
The standard full-width Material 3 bottom bar on white with a 1dp `rule` along its top edge and no elevation. Four labelled items: Home, Cases, Owners, Profile. Inactive items are `ink-3` in 12sp Archivo medium; the active item is ink, bold, with a 60 by 32dp `shelf-deep` indicator at 4dp corners. Toolbars sit on shelf grey with an ink back arrow and a title-small heading.

### Dialogs and sheets
White, 8dp corners, title in title type, body in `ink-2`. The confirming button is bold ink text, the dismissing button is semibold `ink-2`, and in destructive dialogs (delete, log out) the confirming button is markdown red. Bottom sheets are white with 8dp top corners.

### Status tag stack (signature)
The mark that carries a case's status everywhere: case rows, the case header and the due label. The current tag is a small white rectangle with 2dp corners and a 1dp outline in its status ink, carrying the status word in tag type (Sent, Replied, Agreed, Submitted, Cleared, Refused, No reply). Cleared is filled green with white text; No reply has a dashed outline. Behind it, up to two earlier tags (white with a `rule-strong` outline) are offset 3dp and 6dp up and to the right, so their edges show. A new case has no edges; a case past its first step has one; a case further along, or one that has closed as refused or unanswered, has two. The whole stack is one layered background on a single text view, so it always fits its word.

When a status changes, or a screen first shows a tag, the new tag drops onto the stack: it starts 16dp higher, turned -6 degrees and transparent, and settles square over 440ms after a 180ms delay.

### Age price
An age or rate set like a shelf price: condensed heavy digits with a small raised unit. Row size (30sp) sits in the right column of case and owner rows; detail size (56sp) sits alone in the case header, and in ink on the owner detail header for the retraction rate (the rate is never set in a status ink); hero size (68sp) sits on the Home due label. When a case's follow-up is due, its row age gets a yellow 2dp sticker behind it with 4dp by 2dp padding. Each number is shown once: owner rows give the rate as a price and "14 of 19" in mono, with no extra bar.

### Step rule
Six square segments in a row on the case detail, 6dp tall with 3dp gaps, like the divisions of a shelf ruler. Passed steps are ink, the current step is its status ink, future steps are `rule`. A cleared case fills all six in green; a refused or unanswered case stops where it ended. Filled segments draw in from the left one after another (260ms each, 70ms apart). A meta caption sits under it, such as "Step 2 of 6 · Request sent".

### Due label (Home)
The one yellow surface on Home: a 4dp yellow card inset 12dp from the screen edges, with the owner name in title type, the follow-up day and type and store in ink meta text, the age price at hero size on the right, the complaint ID and first ASIN in mono, then an outline "Open case" button beside a wider ink send button. When there are no cases at all, the card turns white and drops the price and the ID line, keeping only "All clear", one line of text and an ink "Log a case" button.

### Tally line
One sentence of tabular bold numbers and plain words ("3 open, 1 due, oldest 10d, 67% of closed cases retracted"). The due count gets the yellow sticker when follow-ups are waiting. Numbers count up from zero on first load. The tally is hidden when there are no cases, so the screen never lists a row of zeros.

### Empty states
A small vector drawing of a blank shelf label (white, `rule-strong` outline, grey placeholder bars), with a short line of body text under it.

## Do's and Don'ts

### Do:
- **Do** put lists on full-bleed white rows separated by 1dp `rule` lines, with section heads and titles on the shelf grey above them.
- **Do** use yellow only for an action or item that is due now, and remove it when nothing is due.
- **Do** set ages and rates as prices at 30, 56 or 68sp with the raised unit, in a right-aligned column.
- **Do** show status with the tag stack, and drop a new tag with `Motion.dropTag` when the status changes.
- **Do** put complaint IDs, ASINs and dates in Red Hat Mono.
- **Do** keep primary actions ink on white or white on ink, with 4dp corners and a 52dp height.
- **Do** use markdown red for errors and for the confirming button of a destructive dialog.

### Don't:
- **Don't** add shadows or elevation to any surface, including the bottom bar and floating buttons.
- **Don't** wrap blocks in bordered, rounded cards or build rows of stat tiles; use rows and the one-line tally.
- **Don't** use pill shapes for chips, buttons or tags; corners stay at 2dp, 4dp or 8dp.
- **Don't** use status inks outside tags, tag-shaped markers and the step rule.
- **Don't** use uppercase or letter-spaced text outside the status tag word.
- **Don't** add a dark theme or a dark variant of a screen.
- **Don't** replace the standard bottom bar with a floating or capsule navigation bar.
