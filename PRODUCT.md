# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Stack

Native Android, Java + XML layouts, Material Components 1.14, minSdk 26, targetSdk 36. Firebase Auth, Cloud Firestore and Realtime Database; Glide for online images; WorkManager for reminders. No Kotlin, no Compose, no Room/ViewModel (the course labs did not cover them and every line must be explainable in a viva).

## Users

Amazon resellers (books, wholesale, online arbitrage) and the account-management agencies that run several resellers' stores. They receive intellectual-property complaints from rights owners again and again, and someone (often an agency VA) has to chase each one until the rights owner retracts it. They work from a phone between other tasks, many complaints and stores at once.

Secondary audience for this build: the course instructor evaluating the app at a live Demo Day and viva.

## Product Purpose

RetractIQ turns IP complaints into retractions on time. A user logs a complaint, sends a ready-made retraction request through their own email app in one tap, gets reminded to follow up on day 3, 7 and 14, moves the case through clear statuses until it is cleared, and sees how often each rights owner actually retracts. Success: no follow-up is forgotten, every open case and its age is visible at a glance, and the user knows which rights owners are worth chasing.

## Positioning

A tracker built only for the retraction workflow after a complaint arrives, plus an anonymous, crowd-built directory of rights-owner behaviour (retraction rate, average days to close). Existing tools either prevent complaints or are manual law-firm services; none pools rights-owner outcomes across users.

## Operating Context

Amazon Seller Central Account Health shows the complaint; the seller copies the complaint ID, ASINs and rights-owner contact into the app. Emails are sent from the user's Gmail (Intent, user presses Send). Amazon only accepts retractions sent directly by the rights owner stating the complaint was made in error. Cases live for days to weeks.

## Capabilities and Constraints

- Statuses: New, Request sent, Replied, Agreed, Retraction sent, Cleared; side exits Refused and No reply.
- Four email templates: First request, Follow-up, How to submit, Thank you.
- Shared directory stores only rights-owner public names and counts, never seller names, ASINs, complaint IDs or emails.
- Demo mode turns reminder days into minutes for live presentation.
- Course requirements: splash, sign up/login/logout, bottom navigation with 3+ fragments, RecyclerView + CardView, full CRUD, SharedPreferences settings, Intent data passing, Toasts/validation/confirm-before-delete, wave background on at least one screen, Glide online images, at least 8 screens, no crashes.
- Not legal advice; templates are polite and factual.

## Brand Commitments

Name: RetractIQ. Owner's stated feel: very smooth and premium, with the calm finish of iOS/macOS apps; unique rather than templated. In December 2026 the owner rejected the first dark "Return Receipt" look as generic and chose the "Shelf Edge" world (retail shelf-edge labels and markdown stickers) from three sketched directions. Light theme only, by the owner's choice. Label yellow is reserved for what is due now. See DESIGN.md and docs/UI_REBUILD.md.

## Evidence on Hand

Proposal research (Seller Labs, Amazon Seller Forums, Riverbend Consulting, Amazon Sellers Lawyer). No real customers, testimonials, prices or usage numbers exist; the rights-owner numbers shown in the demo are sample data and must be labelled as such.

## Product Principles

1. The next action is always obvious: every case shows what to do next and when.
2. Time is the enemy: case age and due follow-ups are first-class information.
3. Private by default: only anonymous counts are ever shared.
4. Explainable engineering: simple, lab-level code over clever architecture.
