# UI work: what was actually used

The login icons, notification panel styling, and accessibility fixes came
from three things:

- This project's own existing colors, spacing, and corner-radius values in
  `index.css` / `site.css` — new UI matched those instead of inventing a
  new look.
- Contrast ratios calculated by hand with the WCAG formula, to find
  replacement colors that actually pass, rather than guessing.
- `axe-core`, a well-known open source accessibility checker (the same
  engine behind Chrome DevTools' Accessibility panel), run against every
  page in both frontends to find and confirm fixes for real violations.

No Claude Code Skill was part of this. The UI-sounding ones available
(`dataviz`, `artifact-design`, and friends) are built for Claude Artifacts
— standalone pages published inside claude.ai — not for editing a real
Spring Boot/React app that lives in a git repo.
