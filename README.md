# RetractIQ

Turn Amazon IP complaints into retractions, on time.

![Android](https://img.shields.io/badge/Android-Java%2011-141513?logo=android&logoColor=white)
![minSdk](https://img.shields.io/badge/minSdk-26-141513)
![targetSdk](https://img.shields.io/badge/targetSdk-36-141513)
![Firebase](https://img.shields.io/badge/Firebase-Auth%20%7C%20Firestore%20%7C%20Realtime%20DB-FFCA28?logo=firebase&logoColor=black)
![Material 3](https://img.shields.io/badge/Material%20Components-1.14-141513?logo=materialdesign&logoColor=white)
![Tests](https://img.shields.io/badge/unit%20tests-25%20passing-2F6B4F)
![Lint](https://img.shields.io/badge/lint-0%20errors-2F6B4F)

RetractIQ is a native Android app for Amazon resellers and the agencies that run their stores. When a rights owner files an intellectual-property complaint, the listing can be blocked and the account put at risk. The way out is a retraction, and getting one means writing to the rights owner, following up for days, and making sure they send it to Amazon the way Amazon accepts. Most sellers track this in their inbox and their memory.

The app gives each complaint its own case. You log it, send the request from your own Gmail with one tap, get a reminder on day 3, 7 and 14, and move the case through clear statuses until it is cleared. Every closed case adds anonymous numbers to a shared directory, so the next seller can see how often a rights owner actually retracts.

<p>
  <img src="docs/screenshots/02_welcome.png" width="150" alt="Welcome">
  <img src="docs/screenshots/10_home.png" width="150" alt="Home">
  <img src="docs/screenshots/11_cases.png" width="150" alt="Cases">
  <img src="docs/screenshots/13_case_detail.png" width="150" alt="Case detail">
  <img src="docs/screenshots/15_email_templates.png" width="150" alt="Email templates">
  <img src="docs/screenshots/19_owners.png" width="150" alt="Owners">
</p>

## Course and team

Semester project for Mobile Application Development (CS02310), BS Software Engineering, 7th semester, Fall 2026, Section S, The University of Lahore. Instructor: Muhammad Arslan.

| Name | SAP ID | GitHub |
|---|---|---|
| Abu Huraira | 70145777 | [abuhuraira99](https://github.com/abuhuraira99) |
| Sania Shafiq | 70146868 | [sania-shafiq](https://github.com/sania-shafiq) |

Repository: https://github.com/abuhuraira99/CS02310-RetractIQ-7S

The full project document (aim, objectives, scope, use cases, architecture, testing and screenshots) is in [`docs/report/RetractIQ_Project_Document.pdf`](docs/report/RetractIQ_Project_Document.pdf).

## Contents

- [Features](#features)
- [Screens](#screens)
- [Lab coverage](#lab-coverage-lab-1-to-lab-12)
- [Tech stack and database](#tech-stack-and-database)
- [Architecture](#architecture)
- [Data design](#data-design)
- [Case status flow](#case-status-flow)
- [Project structure](#project-structure)
- [Running the app](#running-the-app)
- [Testing](#testing)
- [Design](#design)
- [Screenshots](#screenshots)

## Features

- Sign up, log in and log out with Firebase Authentication. The splash screen checks the auth state and skips straight to Home for a signed-in user.
- Full create, read, update and delete on cases in Cloud Firestore. A case holds the complaint ID, ASINs, complaint type, rights owner, owner email, store, notes, status and four timestamps.
- A Home dashboard that names how many follow-ups are due today, puts the single most urgent case on a yellow "due now" label, and sums up open cases, due follow-ups, the oldest open case and the retraction rate in one sentence.
- A Cases list with search by owner, ASIN or complaint ID, status filters with live counts, and three sort orders that are remembered between launches.
- A status flow with eight states. The app only offers the moves that make sense from the current state, so a case cannot jump from New to Cleared.
- Four polite email templates (first request, follow-up, how to submit, thank you). The chosen template is filled with the case details and opened in the user's own email app.
- Follow-up reminders on day 3, 7 and 14 with WorkManager. They stop as soon as the owner answers. Demo mode turns days into minutes so the reminder can fire during a presentation.
- A per-case timeline stored in the Firebase Realtime Database. The gap between two events grows with the days that passed between them.
- A shared rights-owner directory that updates live on every phone. Closing a case adds one to the owner's case count and, if it was cleared, to its retraction count.
- A profile screen with editable name, store and account type, an email signature, reminder and demo switches, logout and account deletion.

## Screens

The app has 14 screens: 10 activities and 4 fragments.

| Screen | Type | What it does |
|---|---|---|
| Splash | Activity | Drops the logo in, then routes to Home, Welcome or Login |
| Welcome | Activity | First launch only; shows what the app does |
| Login | Activity | Email and password sign in, remember email, password reset |
| Sign up | Activity | Validated registration and the Firestore profile |
| Main | Activity | Hosts the bottom navigation and the four tabs |
| Home | Fragment | What is due today, the yellow due-now label, a one-line tally, recent cases |
| Cases | Fragment | Search, filter, sort, list and the new case button |
| Owners | Fragment | The live shared directory |
| Profile | Fragment | Profile, settings, logout and delete account |
| Case form | Activity | Add a case or edit one (pre-filled) |
| Case detail | Activity | Status tag, age, six-step progress rule, allowed moves, timeline, delete |
| Template picker | Activity | Choose an email, preview it, open Gmail |
| Owner detail | Activity | Shared numbers and your own cases with that owner |
| Edit profile | Activity | Update the Firestore profile |

## Lab coverage (Lab 1 to Lab 12)

| Lab | Topic | Where it is used in RetractIQ |
|---|---|---|
| 1 and 2 | Java concepts | Model classes with constructors, getters and setters (`model/`); an enum with fields (`CaseStatus`); `HashMap` of allowed moves in `StatusRules`; `ArrayList` in every adapter and filter; `try`/`catch` around Firestore parsing, the email Intent and notifications |
| 3 | First Android app | XML layouts with `TextView`, `EditText` and `Button`; `findViewById` and `setOnClickListener` in every screen; Toast after each action |
| 4 | ImageView, Intent, lifecycle, wave UI | Local vector images (logo, icons) and online avatars loaded with Glide; explicit Intents with back navigation; `onResume` refreshes Home, Case detail and Profile; the sticker-roll wave background (`wave_shelf.xml`) on Splash, Welcome, Login and Sign up |
| 5 | Splash, icon, Intent data, sign up and sign in | Animated splash (`AnimationUtils` and `Handler.postDelayed`); custom adaptive launcher icon; validated Sign up and Login; Sign up sends the email to Login with `putExtra` and Login reads it with `getStringExtra` |
| 6 | Bottom navigation and fragments | `BottomNavigationView` with four vector icons and four fragments loaded by `getSupportFragmentManager().beginTransaction().replace()` |
| 7 | RecyclerView, ListView, ScrollView | Four RecyclerViews with model, Adapter and ViewHolder (`CaseAdapter`, `OwnerAdapter`, `TimelineAdapter`, `TemplateAdapter`); `MaterialCardView` items with click and long-click; ScrollView on the forms and the detail screens |
| 8 | Intent data passing and SharedPreferences | The selected case ID goes to the detail screen and every field goes to the edit screen through the Intent; `SessionPrefs` stores remember-email, signature, sort order, reminder and demo switches |
| 9 | Realtime Database | Gradle setup, `google-services.json` and the INTERNET permission; the case timeline lives at `timeline/{uid}/{caseId}` with `push()` and a `ValueEventListener` |
| 10 | Firestore setup and data | Form fields saved to Firestore and read back; live updates with `addSnapshotListener` on Home, Cases, Owners and Owner detail |
| 11 | Firebase Authentication | Register and log in with email and password, auth-state check on the splash, logout, the user profile stored at `users/{uid}` |
| 12 | Firestore CRUD | Create, read, update and delete on cases and on the profile; an AlertDialog before every delete; queries with `orderBy`, `limit` and `whereEqualTo`, plus in-app search, filter and sort |

Recommended topics that are also covered: notifications with WorkManager, the `POST_NOTIFICATIONS` runtime permission on Android 13 and later, an implicit Intent to another app (Gmail), and a signed release APK.

## Tech stack and database

| Item | Choice |
|---|---|
| Language | Java 11, XML layouts |
| Build | Android Gradle Plugin 9.2.1, Gradle 9.4.1, version catalog |
| SDK | compileSdk 36.1, targetSdk 36, minSdk 26 |
| UI | Material Components 1.14 (Material 3 theme), ConstraintLayout, CoordinatorLayout, RecyclerView |
| Fonts | Archivo and Red Hat Mono, SIL Open Font License, bundled in `res/font` as static weights |
| Authentication | Firebase Authentication (email and password) |
| Main database | Cloud Firestore (cases, profiles, shared directory) |
| Activity log | Firebase Realtime Database (case timelines) |
| Local settings | SharedPreferences |
| Images | Glide 4.16 |
| Background work | WorkManager 2.11 |
| Tests | JUnit 4.13 |

Firestore keeps an offline copy of the user's data, so cases are still there after the app is closed and opened again.

## Architecture

![Architecture diagram](docs/diagrams/02_architecture_diagram.png)

The app has four layers and each one only calls the layer below it.

1. Activities and fragments draw the screens and react to taps. They never talk to Firebase directly except for sign in and sign up.
2. Adapters turn lists of models into RecyclerView rows. Small helpers (`Tags`, `Stepper`, `Motion`) keep the visual code out of the screens.
3. Plain Java logic decides what is allowed and what comes next: `StatusRules`, `CaseActions`, `NextAction`, `FollowUpMath`, `TemplateFiller` and `InputRules`. None of it imports Android UI classes, which is why it can be unit tested on a computer.
4. Data classes wrap one store each: `CaseRepository` and `UserRepository` for Firestore, `OwnerDirectory` for the shared collection, `TimelineLog` for the Realtime Database, `SessionPrefs` for SharedPreferences and `FollowUpScheduler` for WorkManager.

When a case changes status, `CaseActions` does everything in one place: it checks the move, updates Firestore, adds a timeline event, plans or cancels reminders, and records the outcome in the shared directory if the case closed.

![Screen flow](docs/diagrams/03_screen_flow_diagram.png)

## Data design

![Data design](docs/diagrams/04_database_design.png)

| Store | Path | Holds |
|---|---|---|
| Firestore | `users/{uid}` | fullName, email, company, role, createdAt |
| Firestore | `users/{uid}/cases/{caseId}` | complaintId, asins, type, ownerName, ownerEmail, storeName, notes, status, createdAt, updatedAt, requestSentAt, closedAt |
| Firestore | `owners/{ownerKey}` | displayName, cases, retracted, replyDaysTotal, updatedAt |
| Realtime Database | `timeline/{uid}/{caseId}/{pushId}` | status, title, note, timestamp |
| SharedPreferences | `retractiq_prefs` | last email, remember flag, user name, signature, reminder and demo switches, sort order |

Security rules let a user read and write only their own `users/{uid}` tree and `timeline/{uid}` branch. The `owners` collection is readable and writable by any signed-in user, and it only ever receives a public owner name and counts. Seller names, ASINs, complaint IDs and email addresses stay in the private tree.

## Case status flow

![Status state machine](docs/diagrams/05_case_status_state_machine.png)

| From | Allowed next |
|---|---|
| New | Request sent |
| Request sent | Replied, Agreed, No reply |
| Replied | Agreed, Refused |
| Agreed | Retraction sent |
| Retraction sent | Cleared, back to Agreed if Amazon did not log it |
| No reply | Replied |
| Cleared, Refused | none (final) |

More diagrams are in [`docs/diagrams`](docs/diagrams): the use case diagram, the sequence for closing a case, the class diagram and the low-fidelity wireframes. Every diagram is an editable draw.io file with a PNG beside it.

## Project structure

```
RetractIQ/
├── app/
│   ├── google-services.json          Firebase project config
│   ├── build.gradle.kts              app module: SDK levels, dependencies, release signing
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml   activities, permissions, launcher
│       │   ├── java/com/retractiq/app/
│       │   │   ├── RetractIQApp.java       creates the notification channel at start-up
│       │   │   ├── model/                  CaseRecord, CaseStatus, RightsOwner, TimelineEvent,
│       │   │   │                           UserProfile, EmailTemplate
│       │   │   ├── logic/                  StatusRules, CaseActions, NextAction, FollowUpMath,
│       │   │   │                           TemplateLibrary, TemplateFiller, InputRules,
│       │   │   │                           OwnerKey, EmailLauncher
│       │   │   ├── data/                   CaseRepository, UserRepository, OwnerDirectory,
│       │   │   │                           TimelineLog, SessionPrefs, DemoData
│       │   │   ├── reminders/              FollowUpScheduler, FollowUpWorker, NotificationHelper
│       │   │   └── ui/
│       │   │       ├── auth/               Splash, Welcome, Login, SignUp
│       │   │       ├── main/               MainActivity (bottom navigation)
│       │   │       ├── home/               HomeFragment
│       │   │       ├── cases/              CasesFragment, CaseAdapter, CaseFormActivity,
│       │   │       │                       CaseDetailActivity, TimelineAdapter,
│       │   │       │                       TemplatePickerActivity, TemplateAdapter
│       │   │       ├── owners/             OwnersFragment, OwnerAdapter, OwnerDetailActivity
│       │   │       ├── profile/            ProfileFragment, EditProfileActivity
│       │   │       └── common/             Tags, Stepper, Motion, DateText
│       │   └── res/                  layouts, drawables, fonts, colours, themes, animations
│       └── test/java/com/retractiq/app/    JUnit tests for the logic layer
├── docs/
│   ├── diagrams/                     draw.io sources and PNG exports
│   ├── report/                       the project document (PDF)
│   ├── screenshots/                  emulator screenshots of every screen
│   └── UI_REBUILD.md                 why and how the interface was rebuilt, and what it affects
├── gradle/libs.versions.toml         library versions in one place
├── DESIGN.md                         design system: colours, type, shapes, components
└── PRODUCT.md                        product brief: users, purpose, constraints
```

## Running the app

You need a current Android Studio that supports Android Gradle Plugin 9.2, the Android 16 (API 36) SDK, and an emulator or phone running Android 8.0 or newer.

1. Clone the repository: `git clone https://github.com/abuhuraira99/CS02310-RetractIQ-7S.git`
2. In Android Studio choose File, Open, and select the cloned `CS02310-RetractIQ-7S` folder.
3. Wait for the Gradle sync. The first sync needs internet to download Gradle and the libraries.
4. Pick an emulator or a phone and press Run.
5. On the Welcome screen choose Create account and register with any email and a password of six or more characters with a number.
6. To see the app full of data, open Profile and tap Add sample cases. Six example cases with past dates appear, two of them with a follow-up due.
7. To watch a reminder fire, turn on Demo mode in Profile, open a New case and mark the request as sent. The day 3 notification arrives after about three minutes.

The project already contains `google-services.json` for its Firebase project, so no Firebase setup is needed to run it. A prebuilt APK is attached to the [latest release](https://github.com/abuhuraira99/CS02310-RetractIQ-7S/releases/latest).

## Testing

```
./gradlew testDebugUnitTest     # 25 JUnit tests
./gradlew lintDebug             # 0 errors
```

The unit tests cover the parts of the app that hold rules:

| Test class | What it checks |
|---|---|
| `StatusRulesTest` | allowed and blocked moves, final states, unknown status text |
| `FollowUpTest` | the day 3, 7 and 14 plan, due detection, dashboard stats, the next-action choice |
| `TemplateAndKeyTest` | every placeholder is filled, missing values, suggested template, owner-name normalisation |
| `ModelAndInputTest` | case age, ASIN parsing, retraction rate, email, password, ASIN and complaint ID validation |

Every screen was also tested by hand on a Pixel 9 emulator (Android 16): sign up and login validation, create, edit and delete a case, every status move, the email Intent, a demo-mode reminder notification that opens its case, the live directory update after a case is cleared, logout, and a cold restart with the data still in place.

## Design

The visual design is called Shelf Edge. It borrows from the shelf-edge labels and markdown stickers in the store aisles where resellers source their stock. Each case is a white label on a light grey shelf. Its age is printed like a price, a big condensed number with a small raised "d", in a fixed column on the right. Its status is a small square tag, and the edges of up to two earlier tags peek out behind it, so a case that has moved further carries a thicker stack. When a case changes status, the new tag drops onto the stack and settles.

Colour is kept for meaning. Label yellow marks only what is due now: the Home "due now" label, the sticker behind a due age, and the follow-up button on a due case. Markdown red is for errors and destructive actions. Each status has its own ink (blue for sent, ochre for replied and agreed, green for submitted and cleared, red for refused, grey dashed for no reply), and the tag always carries the status word as well, so colour is never the only signal. Everything else is ink on white or grey. Type is Archivo for the interface, a condensed heavy cut of Archivo for ages and counts, and Red Hat Mono for complaint IDs, ASINs and dates. The course's wave background is the wavy die-cut edge of a sticker roll.

The interface was rebuilt in December 2026. The first version used a dark "Return Receipt" theme, and on review it looked generic and templated rather than designed. The rebuild followed a round of research into well-made reference apps, published checklists of patterns that make an interface look templated, and how ticket trackers and follow-up tools present due work. [`docs/UI_REBUILD.md`](docs/UI_REBUILD.md) explains the reasons, the research, every changed file, and how the change was tested.

The full set of colours, type styles, shapes and component rules is in [`DESIGN.md`](DESIGN.md).

## Screenshots

| | | | |
|---|---|---|---|
| ![Splash](docs/screenshots/01_splash.png) Splash | ![Welcome](docs/screenshots/02_welcome.png) Welcome | ![Login](docs/screenshots/03_login.png) Login | ![Sign up errors](docs/screenshots/06_signup_validation.png) Sign up validation |
| ![Home](docs/screenshots/10_home.png) Home | ![Home empty](docs/screenshots/09_home_empty.png) Home, first day | ![Cases](docs/screenshots/11_cases.png) Cases | ![Due filter](docs/screenshots/12b_cases_filter_due.png) Due filter |
| ![Detail](docs/screenshots/13_case_detail.png) Case detail | ![Timeline](docs/screenshots/14_case_timeline.png) Timeline | ![Templates](docs/screenshots/15_email_templates.png) Email templates | ![New case](docs/screenshots/18_new_case_owner_hint.png) New case with owner hint |
| ![Edit](docs/screenshots/18b_edit_case_prefilled.png) Edit case | ![Delete](docs/screenshots/18c_delete_confirm.png) Delete confirmation | ![Owners](docs/screenshots/19_owners.png) Owners | ![Owner detail](docs/screenshots/20_owner_detail.png) Owner detail |
| ![Profile](docs/screenshots/22_profile.png) Profile | ![Edit profile](docs/screenshots/24_edit_profile.png) Edit profile | ![Empty cases](docs/screenshots/12_cases_empty.png) Empty list | ![Reminder](docs/screenshots/26_followup_notification.png) Follow-up reminder |

## Notes

RetractIQ is a tracker. It does not give legal advice, and its email templates are polite, factual requests that the user reviews and sends themselves. The rights-owner numbers that a new directory starts with are sample data and are labelled as such in the app.
