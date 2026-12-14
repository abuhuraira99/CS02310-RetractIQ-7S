---
name: RetractIQ
description: Return Receipt, a dark certified-mail system for tracking Amazon IP complaints until they are retracted
colors:
  receipt-green: "#3DDC97"
  receipt-green-pressed: "#2BB57A"
  receipt-green-deep: "#1F8A5C"
  on-receipt-green: "#04150D"
  stock-ground: "#0B110E"
  stock-card: "#121A16"
  stock-raised: "#18221D"
  stock-field: "#141D18"
  hairline: "#22302A"
  perforation: "#3B5045"
  nav-indicator: "#1C2822"
  ink: "#E9EFE9"
  ink-muted: "#9AAEA3"
  ink-faint: "#6F8479"
  ink-disabled: "#4A5A51"
  status-new: "#FF6B57"
  status-sent: "#FFB347"
  status-replied: "#5ED3F3"
  status-agreed: "#7FB2FF"
  status-submitted: "#B69CFF"
  status-cleared: "#3DDC97"
  status-refused: "#8E9A94"
  status-noreply: "#E0925A"
  error: "#FF7A66"
typography:
  display:
    fontFamily: "Overpass ExtraBold, sans-serif"
    fontSize: "31sp"
    fontWeight: 800
    letterSpacing: "-0.02em"
  headline:
    fontFamily: "Overpass ExtraBold, sans-serif"
    fontSize: "25sp"
    fontWeight: 800
    letterSpacing: "-0.015em"
  title:
    fontFamily: "Overpass Bold, sans-serif"
    fontSize: "20sp"
    fontWeight: 700
    letterSpacing: "-0.01em"
  title-small:
    fontFamily: "Overpass Bold, sans-serif"
    fontSize: "16sp"
    fontWeight: 700
  body:
    fontFamily: "Overpass, sans-serif"
    fontSize: "15sp"
    fontWeight: 400
  meta:
    fontFamily: "Overpass, sans-serif"
    fontSize: "13sp"
    fontWeight: 400
  label:
    fontFamily: "Overpass SemiBold, sans-serif"
    fontSize: "13sp"
    fontWeight: 600
  section:
    fontFamily: "Overpass Bold, sans-serif"
    fontSize: "12sp"
    fontWeight: 700
    letterSpacing: "0.12em"
  mono:
    fontFamily: "Overpass Mono, monospace"
    fontSize: "13sp"
    fontWeight: 400
    letterSpacing: "0.02em"
  button:
    fontFamily: "Overpass Bold, sans-serif"
    fontSize: "15sp"
    fontWeight: 700
    letterSpacing: "0.01em"
rounded:
  control: "14dp"
  card: "22dp"
  sheet: "26dp"
  pill: "999dp"
spacing:
  grid: "4dp"
  gutter: "20dp"
  xl: "24dp"
components:
  button-primary:
    backgroundColor: "{colors.receipt-green}"
    textColor: "{colors.on-receipt-green}"
    typography: "{typography.button}"
    rounded: "{rounded.control}"
    padding: "0 20dp"
    height: "54dp"
  button-primary-pressed:
    backgroundColor: "{colors.receipt-green-pressed}"
  button-primary-disabled:
    backgroundColor: "{colors.stock-raised}"
  button-outline:
    textColor: "{colors.ink}"
    typography: "{typography.button}"
    rounded: "{rounded.control}"
    height: "54dp"
  text-field:
    backgroundColor: "{colors.stock-field}"
    textColor: "{colors.ink}"
    rounded: "{rounded.control}"
  chip-filter:
    textColor: "{colors.ink-muted}"
    typography: "{typography.label}"
    rounded: "{rounded.pill}"
    height: "36dp"
  chip-filter-selected:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.stock-ground}"
  card-receipt:
    backgroundColor: "{colors.stock-card}"
    rounded: "{rounded.card}"
  nav-indicator:
    backgroundColor: "{colors.nav-indicator}"
    width: "56dp"
    height: "32dp"
---

# Design System: RetractIQ

## Overview

**Creative North Star: "Return Receipt"**

Every retraction request is treated as a piece of certified mail handled at night. Screens are dark card stock, text is off-white ink, and one receipt green marks the thing you can do next. A case is a receipt: it carries a dated postmark showing its status, it is split by a perforated tear line, and the wavy cancellation lines a post office prints beside a stamp run behind the entry screens.

The app is an operating tool, so the world shows itself in a few exact details and leaves everything else calm. Lists are dense and scannable, numbers sit in a monospaced face so columns line up, and colour is rationed: green for actions, status inks only inside postmarks and ring marks. Motion is short and settles quickly, with one moment of character when a postmark is stamped onto a case.

**Key Characteristics:**
- Dark neutral-green card stock with tonal layers instead of shadows
- One brand ink (receipt green) for primary actions, focus and links
- Status colour lives only in the postmark and the small ring beside a list row
- Perforated tear lines with half-circle notches divide a receipt card
- Overpass for interface text, Overpass Mono for IDs, ASINs, dates and counts
- Short motion on one shared settle curve; the postmark stamp is the signature moment

## Colors

A near-black green ground with stepped card tones, bone-coloured ink, one bright receipt green, and eight postmark inks that only ever mean a case status.

### Primary
- **Receipt Green** (`receipt-green`): filled primary buttons, focused field outlines, floating hint labels, text buttons, the live dot and the cleared status. It appears once or twice per screen.
- **Pressed Receipt Green** (`receipt-green-pressed`): the pressed state of a primary button.
- **Deep Receipt Green** (`receipt-green-deep`): darker green for strokes and tints that sit on card stock.
- **On Green** (`on-receipt-green`): text and icons on a receipt-green fill.

### Neutral
- **Night Ground** (`stock-ground`): the window background behind everything.
- **Card Stock** (`stock-card`): receipt cards, list rows, dialogs.
- **Raised Stock** (`stock-raised`): controls sitting on a card, disabled primary buttons, the floating navigation capsule.
- **Field Stock** (`stock-field`): the fill of text fields.
- **Hairline** (`hairline`): 1dp card strokes, dividers and resting field outlines.
- **Perforation** (`perforation`): the dashed tear line and outline buttons.
- **Nav Indicator** (`nav-indicator`): the pill behind the active bottom-navigation icon.
- **Ink** (`ink`): primary text and icons, and the fill of a selected chip.
- **Muted Ink** (`ink-muted`): secondary text, unselected chip labels.
- **Faint Ink** (`ink-faint`): hints, helper text, metadata.
- **Disabled Ink** (`ink-disabled`): disabled text.

### Status inks
- **New** (`status-new`), **Request sent** (`status-sent`), **Replied** (`status-replied`), **Agreed** (`status-agreed`), **Retraction sent** (`status-submitted`), **Cleared** (`status-cleared`), **Refused** (`status-refused`), **No reply** (`status-noreply`).
- **Error** (`error`): field errors and destructive dialog buttons only.

### Named Rules
**The Postmark Ink Rule.** Status colours appear only inside the circular postmark and the small ring mark beside a row. A coloured element anywhere else must not look like a status.

**The One Green Rule.** Receipt green is the only brand colour. It marks the next action, focus and the cleared state; it is never used as a background wash behind content.

## Typography

**Display Font:** Overpass ExtraBold (bundled, SIL Open Font License)
**Body Font:** Overpass Regular and SemiBold
**Label/Mono Font:** Overpass Mono Regular and SemiBold

**Character:** Overpass has the plain, slightly technical feel of a government form, which suits a receipt. The mono cut handles everything that is copied, compared or counted.

### Hierarchy
- **Display** (800, 31sp, -0.02em): the greeting and the main count on Home ("One follow-up is due today").
- **Headline** (800, 25sp, -0.015em): screen titles such as "Open your account" and "New case".
- **Title** (700, 20sp, -0.01em): the owner name on a case detail and card headings.
- **Title Small** (700, 16sp): row titles in lists.
- **Body** (400, 15sp): paragraphs, dialog text, email preview.
- **Meta** (400, 13sp): the second line of a row, timestamps in words.
- **Label** (600, 13sp): chips, small buttons.
- **Section** (700, 12sp, 0.12em, uppercase): section heads inside forms and detail screens ("COMPLAINT", "RIGHTS OWNER").
- **Mono** (400 or 600, 13sp, 0.02em): complaint IDs, ASINs, dates, ages, counts in the tally.
- **Button** (700, 15sp, 0.01em): button text.

### Named Rules
**The Counted Things Rule.** Anything a user might copy or compare (complaint IDs, ASINs, dates, day counts, percentages) is set in Overpass Mono so digits line up.

## Layout

Single-column phone layouts on a 4dp grid with a 20dp side gutter and 24dp between major blocks. Forms and detail screens scroll vertically inside ScrollView or NestedScrollView; lists are RecyclerViews with 120dp of empty space at the end so the last row clears the floating navigation. The bottom navigation is a floating capsule that hides while a list scrolls down and returns on the way up. Touch targets are at least 48dp; primary buttons are 54dp tall and full width.

## Elevation & Depth

The system is flat. Depth comes from tonal layering: ground, then card stock, then raised stock, each separated by a 1dp hairline stroke. Cards and the navigation have zero elevation, and Material's elevation overlay is switched off so dialogs keep the exact card tone.

### Named Rules
**The Stacked Paper Rule.** Show depth by stepping to the next stock tone and adding a hairline, never with a drop shadow.

## Shapes

Gently rounded controls (14dp) for buttons and fields, softer cards (22dp), large rounded tops on sheets and dialogs (26dp), and full pills for chips and the navigation indicator. Receipt cards carry two half-circle notches cut into their sides where the dashed perforation line crosses, so a card reads as a tearable stub. Postmarks are circles with a thin inner ring, in three sizes: the 26dp row mark, the list ring, and the 96dp hero postmark on a case.

## Components

### Buttons
- **Shape:** gently rounded (14dp), 54dp tall, 20dp side padding.
- **Primary:** receipt-green fill with on-green bold text; pressed turns to pressed green; disabled uses raised stock.
- **Press:** a scale to 0.97 over 100ms, back over 360ms (`press_scale` state animator).
- **Outline:** 1dp perforation-colour stroke with ink text, for secondary actions like "I already have an account".
- **Text:** receipt-green text with no container, for links such as "Forgot password?".

### Chips
- **Style:** pill (999dp), 36dp tall, 1dp hairline stroke, muted ink label, no check icon.
- **State:** selected chips flip to an ink fill with night-ground text, so the active filter reads like a stamped tab. Filter chips show their count ("Due 3").

### Cards / Containers
- **Corner Style:** 22dp.
- **Background:** card stock.
- **Shadow Strategy:** none; see Elevation & Depth.
- **Border:** 1dp hairline.
- **Internal Padding:** 16 to 20dp.

### Inputs / Fields
- **Style:** filled field stock, 14dp corners, 1dp hairline outline, leading icon in faint ink.
- **Focus:** the outline turns receipt green at 2dp and the floating label turns green.
- **Error:** outline, icon and message in the error colour; the field shakes once (four short steps, about 240ms) and the first wrong field takes focus.

### Navigation
- **Style:** a floating capsule in raised stock above the gesture bar with four labelled tabs (Home, Cases, Owners, Profile), 12sp semibold labels.
- **States:** active tab in full ink with a 56 by 32dp nav-indicator pill; inactive tabs in ink at 45% opacity; no ripple.

### Postmark (signature component)
A circular stamp with an outer ring and a thin inner ring drawn in the status ink, holding the status abbreviation and the day count in mono. When a case changes status, a new postmark lands with a scale from large and a small turn over about 420ms. The same ring, shrunk to 26dp, sits beside each list row.

### Perforation
A dashed line in perforation colour drawn by a small custom view, with half-circle notches in the card edge at each end. It separates the "stub" of a receipt (IDs and dates) from the body.

## Do's and Don'ts

### Do:
- **Do** use receipt green (#3DDC97) for exactly one primary action per screen.
- **Do** put status colour only in postmarks and ring marks.
- **Do** set IDs, ASINs, dates and counts in Overpass Mono.
- **Do** separate layers with the next stock tone plus a 1dp hairline.
- **Do** use the shared settle curve (`PathInterpolator(0.05, 0.7, 0.1, 1)`) for entrances and returns.
- **Do** give every action feedback: a Toast after it completes, an inline error when it cannot.

### Don't:
- **Don't** add drop shadows or elevation to cards, buttons or the navigation.
- **Don't** fill large areas with receipt green or with a status colour.
- **Don't** introduce a second brand accent.
- **Don't** use the status inks for decoration, charts or icons outside a postmark.
