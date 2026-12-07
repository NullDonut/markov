# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Stack

Kotlin + Jetpack Compose (Material 3), Gradle build system. Greenfield. The stack was offered and the user chose Kotlin + Compose.

Hard workflow constraint from the brief: every Gradle/Java compile happens in GitHub Actions. No local builds; the user manually verifies each build artifact.

## Users

Power users and tinkerers on Android. They carry one phone and would rather keep many small utilities in one calm app than juggle a dozen single-purpose apps. They explore a toolset, grasp each tool's purpose quickly, and value fast access and an uncluttered surface over hand-holding.

## Product Purpose

An all-in-one Android "Swiss knife" toolbox: one minimal app gathering the small day-to-day utilities a power user reaches for. Success means the right tool is one or two taps away and the app still feels calm and uncluttered despite its breadth.

## Positioning

Breadth without weight. Most toolbox apps read as a pile of unrelated mini-apps; this one organizes many utilities behind a single restrained, coherent interface so the collection feels like one considered product, not a drawer of odds and ends.

## Operating Context

- Single native Android app, phone-first.
- Built and compiled only in GitHub Actions (Gradle + Kotlin); the user pushes changes and manually verifies each build artifact. No local Gradle/Java runs.

## Capabilities and Constraints

Confirmed tool groups:

- **Measure & orient:** ruler, bubble level, compass, protractor, magnifier.
- **Scan & convert:** QR/barcode scanner and generator, unit converter, calculator, color picker.
- **Text & files:** notes, clipboard tools, text utilities, file utilities.
- **Recommended additions (to be finalized):** flashlight/torch, sound meter, and device/sensor/system readouts — chosen to round out a credible Swiss knife without bloating it.

Open decisions: the exact final tool list and the app name are not yet fixed; the design pass proposes them for approval.

## Brand Commitments

Aim: minimalist. Voice: calm, precise, unhurried. No name or logo chosen yet.

## Evidence on Hand

None. No logo, copy, screenshots, or data exist. Future work must not fabricate testimonials, benchmarks, or press.

## Product Principles

1. Minimalism is how breadth is organized, not how little is included — surface many tools, present them calmly.
2. The needed tool is one or two taps away; recency and favourites do the work menus otherwise would.
3. Each tool does one thing well and gets out of the way.
4. Be a first-class Android app (Material 3), never an iOS port in Android's clothes.
5. No accounts, no telemetry, no clutter.

## Accessibility & Inclusion

Follow platform defaults as requirements: Material 3 type scale in sp, 48×48 dp minimum touch targets, dark theme as a first-class scheme, Dynamic Color with a static fallback, and system Back honored.
