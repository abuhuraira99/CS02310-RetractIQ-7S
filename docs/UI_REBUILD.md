# UI rebuild: from Return Receipt to Shelf Edge

December 2026. This note records why the interface was rebuilt, what the design research found, what changed in the code and resources, and which other documents and files the change touches. Use the last section as a checklist when updating anything that shows or describes the app.

The app's behaviour did not change. Firebase, the data layer, status rules, email templates, reminders and every screen's purpose are the same as before. Only the visual layer was replaced, plus a few Java lines that draw status, ages and colours.

## 1. Why the interface was rebuilt

The first version used a dark theme called Return Receipt: a near-black green background, one mint green accent (#3DDC97), a 22dp rounded card with a hairline border around every block, pill-shaped chips, a floating capsule navigation bar, circular status postmarks and uppercase, letter-spaced section labels. On review it read as a generic, templated app rather than one made with intent. An audit against published checklists of templated-interface patterns confirmed this: the old design matched eight of the most common ones.

| Pattern found in the old UI | How Shelf Edge handles it |
|---|---|
| Near-black ground with a single neon or mint accent | Light shelf-grey ground; colour only where it means something |
| Every block wrapped in the same bordered, rounded card | Full-width white rows separated by 1px rules; 4dp corners |
| Four equal stat tiles on Home | One plain tally sentence with tabular numbers |
| Pill chips everywhere, selected chip filled white | Square filter tags; selected tag filled ink |
| Floating capsule bottom navigation | Standard full-width Material bottom bar |
| Uppercase, tracked section labels | Sentence-case bold section heads |
| Coloured dots on action chips | A small square in the status ink the case will move to |
| A decorative metaphor on every screen (postmarks, perforations) | One signature mark, the tag stack, used only where it carries status |

## 2. Research behind the redesign

Four research passes ran before any design work:

1. Crafted reference apps (Things 3, Linear, Flighty, Mercury, Todoist, Gmail with Material 3 Expressive, Nothing OS, Teenage Engineering, Monzo, Bear, HEY). Common traits: lists as rows rather than cards, roughly 95% neutral colour with accents reserved for meaning, tabular numbers in their own column, two type families with clear jobs, radius chosen per role, and motion only on state changes.
2. Templated-interface patterns, from designer write-ups and Material guidance. This produced the audit table above, plus Android specifics: the Material type scale, 48dp touch targets, 56/72/88dp list rows, and dividers instead of cards for uniform lists.
3. Domain conventions: how Amazon Seller Central reports IP complaints, how ticket trackers show ageing and SLA dues (Zendesk, Help Scout, Linear), how follow-up tools surface due items (Superhuman, Boomerang, HubSpot), and colour-blind-safe status palettes built on Okabe-Ito hues, with shape and text as well as colour.
4. A contract map of the Java code: every view ID, cast type, colour, drawable and style the screens rely on, so the rebuild could not break behaviour.

Seven possible visual worlds were drawn from the users' own surroundings: FBA carton labels, departure boards, legal dockets, library due-date cards, carbon-copy forms, retail shelf-edge labels and sticky notes. One was picked at random from that list, so the choice would not default to the most obvious idea. Three Home-screen sketches (Shelf Edge, Carton Label and a plain Material standard) were rendered as phone mockups, and the owner chose Shelf Edge. The sketches are kept with the local design working files.

## 3. The new system in one page

Full tokens and rules are in [DESIGN.md](../DESIGN.md). In short:

- **World.** The shelf-edge labels and markdown stickers in the store aisles where resellers source stock. Each case is a label: its age is set like a price, and its status is a square tag stuck over the earlier ones.
- **Colour.** Shelf grey `#ECEDE8` ground, white `#FFFFFF` labels, ink `#141513`. Label yellow `#FFD23F` means "due now" and nothing else (plus the brand mark). Markdown red `#C8341D` is for errors and destructive actions. Status inks: blue `#2D5B8C` sent, ochre `#8A5A00` replied and agreed, green `#2F6B4F` submitted and cleared (cleared is filled), red refused, grey dashed no reply.
- **Type.** Archivo for the interface, a condensed heavy cut of Archivo for ages and counts, Red Hat Mono for complaint IDs, ASINs and dates. Both families are SIL Open Font License and bundled in `res/font`.
- **Signature move.** When a case changes status, the new tag drops onto the stack and settles (`Motion.dropTag`). The edges of up to two earlier tags show behind it, so a thicker stack means a case that has moved further.
- **Wave background (course requirement).** The wavy die-cut edge of a sticker roll, `wave_shelf.xml`, in grey on Splash, Welcome, Login and Sign up. It stays grey so that yellow keeps its one meaning.
- **Theme.** Light only, by the owner's choice.

## 4. What changed in the code

### Resources

| Area | Change |
|---|---|
| `values/colors.xml` | Rewritten. Old names (`stock_*`, `receipt_*`, `hairline`, `perforation`, `ink_muted`, `ink_faint`, `due_amber`, `error`, `teal_500`) are gone. New names: `shelf`, `shelf_deep`, `label`, `label_field`, `rule`, `rule_strong`, `ink`, `ink_2`, `ink_3`, `ink_disabled`, `signal`, `signal_pressed`, `markdown`, status inks |
| `values/themes.xml` | Parent changed to `Theme.Material3.Light.NoActionBar`. All styles renamed from `*.Receipt.*` to `*.Shelf.*`. The theme-wide `fontFamily` was removed (it overrode every text appearance's own font) |
| `values/styles_parts.xml` | Rewritten with `Shelf.Group`, `Shelf.Row`, `Shelf.Rule`, `Shelf.SectionHead`, `Shelf.Fact*`, `Shelf.Tally*` |
| `values/dimens.xml` | 4dp controls, 2dp tags, 8dp sheets; three price sizes (30, 56, 68sp) |
| `values-v31/themes.xml` | System splash on shelf grey with a yellow icon background |
| `font/` | Overpass removed. Added `archivo_regular`, `_medium`, `_semibold`, `_bold`, `_heavy`, `archivo_condensed_heavy`, `redhat_mono_regular`, `redhat_mono_medium` |
| `color/` | New state lists for the ink and yellow buttons, square chips, segmented role picker, switch, checkbox, nav items, field outlines |
| `drawable/` | Removed postmark, ring, notch, perforation, glow and fade drawables and `wave_receipt.xml`. Added `wave_shelf`, `bg_label*`, `bg_signal_label`, `bg_due_sticker`, `bg_tag_edge`, `bg_rule_top`, `bg_monogram`, `mark_square`, `empty_label`, `cursor_ink`. New logo, launcher icon and notification icon (a yellow square tag with a return arrow) |
| `anim/` | `logo_stamp.xml` replaced by `logo_drop.xml`; list rows rise 12dp instead of 24dp |
| `layout/` | Every layout rebuilt. New includes: `view_tag_stack.xml`, `view_price.xml`, `view_demo_label.xml`. Removed `view_postmark.xml`, `view_perforation.xml`, `view_demo_receipt.xml`. All view IDs used by Java were kept |

### Java

| File | Change |
|---|---|
| `ui/common/Tags.java` (new) | Replaces `Postmark.java`. Draws status tags, tag stacks (one `LayerDrawable`), square markers, and "price" text with a small raised unit |
| `ui/common/Postmark.java`, `PerforationView.java` | Deleted |
| `ui/common/Stepper.java` | Six square segments (a shelf ruler) instead of rings and lines |
| `ui/common/Motion.java` | `stamp()` replaced by `dropTag()`; gentler rise and press |
| `ui/common/DateText.java` | Added `shortDate()` ("11 Dec") |
| `ui/main/MainActivity.java` | Edge-to-edge insets for the full-width bottom bar |
| `ui/home/HomeFragment.java` | Yellow due label (white when nothing is due), price-style age, due sticker on the tally, label hidden until data loads |
| `ui/cases/CaseAdapter.java` | Tag stack and price age; yellow sticker behind a due age |
| `ui/cases/CaseDetailActivity.java` | Tag stack with drop animation, price block, yellow main button only while a follow-up is due, square-marked status buttons, sentence-case owner stats |
| `ui/owners/OwnerAdapter.java`, `OwnerDetailActivity.java` | Price-style rate with "x of y" (the rate bar is hidden), square monograms, rate on owner detail in ink |
| `ui/auth/WelcomeActivity.java` | Three sample shelf labels; the endless drift animation was removed |
| `ui/auth/SplashActivity.java` | `logo_drop` animation |
| `ui/cases/TimelineAdapter.java`, `TemplateAdapter.java`, `TemplatePickerActivity.java`, `CaseFormActivity.java`, `CasesFragment.java`, `auth/SignUpActivity.java`, `profile/ProfileFragment.java`, `reminders/NotificationHelper.java` | Colour, font and style references moved to the new names |

`model/CaseStatus.java` keeps its `R.color.status_*` references; only the colour values changed.

## 5. How it was tested

- All four unit test classes pass (`./gradlew testDebugUnitTest`).
- On a Pixel 9 emulator (Android 17), every screen was opened from a fresh install and checked: splash, welcome, login and its validation, sign up with validation and password mismatch, home with data and empty, cases with filters and search, case detail, timeline, the email picker, the new case form with validation and the live owner hint, edit, delete, status change, owners with search and no-match, owner detail, profile and all four dialogs, edit profile, and the demo-mode follow-up notification.
- A full create, update and delete cycle ran on a test case, which was then removed.
- Layouts were checked at 1.3x font size. Two problems found there were fixed: the tally line now wraps a number with its word, and the Home due label stays hidden until data arrives.
- An independent design review compared the build with the chosen direction. Its findings were fixed in one round: the Home tally became one sentence, the case header facts no longer repeat what the header already shows, the empty Home no longer lists a row of zeros, yellow left the splash screen, the floating button lost its shadow, and owner rows show each number once.
- No crash appeared in logcat during any of these runs.

## 6. Affected areas and what to update

| Area | Status | What changed or what to do |
|---|---|---|
| `docs/screenshots/*.png` | Updated | All screenshots retaken with the same file names, so every link still works |
| `docs/diagrams/02_architecture_diagram` | Updated | Helper list reads "Tags · Stepper · Motion · DateText" |
| `docs/diagrams/06_sequence_close_case` | Updated | "new status tag drops onto the stack" replaces "postmark lands" |
| `docs/diagrams/07_class_diagram` | Updated | `Postmark` and `PerforationView` replaced by `Tags` |
| `docs/diagrams/08_wireframes` | Updated | Redrawn for the Shelf Edge layout |
| `README.md` | Updated | Design section, fonts, helper names, screenshots |
| `DESIGN.md` | Rewritten | Shelf Edge tokens, components and rules |
| `PRODUCT.md` | Updated | Brand commitments: light theme, Shelf Edge |
| Project document (`docs/report/RetractIQ_Project_Document.pdf` and the Deliverables copy) | Updated | Design text, helper names, captions, use case 5 step 5, test case 13; reformatted as an academic paper |
| Slides brief (Deliverables) | Updated | Screenshot colours and captions, logo description, helper names |
| Viva guide (Deliverables, private) | Updated | Design answers, helper names, wave file name, demo script wording |
| Project ZIP (Deliverables) | Rebuilt | From the updated repository, secrets excluded |

If anything else quotes the old look, these replacements keep it consistent:

| Old wording | New wording |
|---|---|
| Return Receipt, certified mail at night | Shelf Edge, shelf-edge labels and markdown stickers |
| dark green-black background, receipt green | light shelf grey, white labels, ink; label yellow for what is due |
| postmark is stamped | the new status tag drops onto the stack |
| ring mark beside each row | square status tag with earlier tag edges behind it |
| perforated tear line, receipt stub | full-width white label separated by a 1px rule |
| floating capsule navigation | full-width Material bottom bar |
| Overpass, Overpass Mono | Archivo, Archivo condensed (ages), Red Hat Mono (IDs) |
| `Postmark`, `PerforationView` | `Tags` |
| `wave_receipt.xml` (cancellation lines) | `wave_shelf.xml` (sticker-roll edge) |
| six-step ring progress line | six-segment progress rule |
