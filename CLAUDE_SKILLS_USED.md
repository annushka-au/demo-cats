# Did I use a Claude Code Skill for the UI work?

No. For the login page icons, the notification panel styling, and the
accessibility fixes, I didn't load or run any Claude Code Skill. I want to
say that plainly rather than dress it up.

The Skills available to me that sound UI-related — `dataviz`,
`artifact-design`, `artifact-diagramming`, `artifact-capabilities` — are
all built for a different thing: Claude Artifacts, the standalone pages
published and viewed inside claude.ai. This project isn't that. It's a
real Spring Boot and React application, built with Maven and Vite, that
lives in this git repo. Editing `LoginPage.tsx` or `login.html` isn't what
those Skills are for, so I didn't reach for them.

What I actually did instead:

- Matched the colors, spacing, and corner-radius values already defined in
  `index.css` and `site.css`, rather than inventing a new look.
- Calculated exact color contrast ratios by hand (small one-off scripts
  using the WCAG formula) to find replacement colors that pass, instead of
  guessing.
- Ran `axe-core` — a well-known open source accessibility checker, the
  same engine behind Chrome's own DevTools Accessibility panel — against
  every page in both frontends to find real violations and confirm they
  were fixed.

So: ordinary reasoning about the existing codebase, some contrast math, and
one standard open-source testing tool. No packaged Skill was part of it.
