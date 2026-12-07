---
version: 1
slug: "ava-com-markov-toolbox-home-homescreen-kt-345266e7"
primary_target: "app/src/main/java/com/markov/toolbox/home/HomeScreen.kt"
related_targets: []
---

## Scope and mode

Surface: the app's home board and the shared tool shell every tool screen inherits. Mode: Operate — the visitor came to get a small job done.

## Audience and job

Power users and tinkerers who carry one phone and want many small utilities in one place. Their job here: recognize the whole toolset at a glance and open the right tool in one or two taps.

## Constraints

Kotlin + Jetpack Compose, Material 3 structure, native controls, phone-first. Built only in GitHub Actions; the user verifies builds. Minimal, calm, no clutter. Dynamic Color is deliberately off so the committed palette survives.

## Direction contract

THESIS: A toolbox you already know how to use, held in a foam shadow board - every tool rests in its own cutout, so breadth reads as order instead of clutter. It refuses the generic equal-card Material grid.

OWN-WORLD: Charcoal closed-cell foam ground, light tool silhouettes, one safety-orange accent reserved for the active pocket and live state, a single soft top-light raking the board, and inset pocket shadows as the only depth system (no drop-shadow cards).

STORY: The visitor lands on the board, reads the whole toolset at a glance, taps a cutout to open a tool, and comes back to the same board; the last-used pocket keeps a faint warm trace.

FIRST VIEWPORT: A quiet top app bar carrying the app name and one search field; below it the foam board, an adaptive grid of inset tool pockets (three columns on a phone), each pocket a cutout with a silhouette icon and a short label. The signature move lives in the cutouts - the active pocket lifts and glows safety-orange, empty pockets read as shadow.

FORM: The Shadow Board, my grounded #1. seed:014074c791686021

FINISH: unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance

## Unresolved

The final tool order and the app name are provisional.
