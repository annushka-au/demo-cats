# Which Claude Code skills were used for UI work here?

Honest answer: **none**. No Claude Code `Skill` was invoked for any of the UI
work in this project (the login icons, the notification panel styling, or
the accessibility audit/fixes). This file explains why, and what was
actually used instead.

## Why no skill applied here

The skills available in this environment that sound UI-adjacent are:

- `dataviz` — guidance for charts/graphs/dashboards. This project has none.
- `artifact-design` / `artifact-diagramming` / `artifact-capabilities` —
  these are specifically for **Claude Artifacts**: standalone pages
  published and rendered inside claude.ai, with their own publishing
  pipeline, runtime capabilities, and design conventions. This project is a
  real Spring Boot + React application living in a git repo, built by
  Maven/Vite, served by Tomcat/nginx - a completely different surface. None
  of the Artifact skills' guidance (or their tooling, like the `Artifact`
  publish call) applies to editing `LoginPage.tsx` or `login.html`.

So the honest answer isn't "I used skill X instead of skill Y" - it's that
the UI work here was done the same way the rest of this codebase has been
built all session: direct reasoning over the existing code, informed by
what was already in the repo, plus one external tool for verification.

## What was actually used

1. **This project's own existing design tokens** (`index.css` /
   `site.css`'s `:root` custom properties - colors, spacing, radii already
   defined before any of this session's work). New UI (the login icons,
   notification panel's fed/not-fed styling) was built to match these,
   not invented fresh.

2. **Plain WCAG math**, run as small one-off Node scripts - the relative
   luminance/contrast ratio formula from the WCAG 2 spec itself, to compute
   exact contrast ratios and find compliant replacement colors (documented
   inline as code comments wherever a color was changed for this reason,
   e.g. `index.css`'s `--color-text-muted`).

3. **`axe-core`** (`frontend/node_modules/axe-core`, the same open-source
   rule engine Chrome DevTools' own Accessibility panel is built on),
   driven via Playwright against the real running pages (all 10: both
   frontends × 5 pages each) to find every WCAG violation mechanically,
   and to verify zero violations remain after fixing them. This is a
   regular npm package, not a Claude skill.

## Where this shows up in the actual commits

Search the git log for "accessibility" / "WCAG" / "contrast" to find the
specific commits - each one's message and inline code comments explain
the *why* (exact failing ratio, exact fix) at the point of change, rather
than this file trying to restate it.
