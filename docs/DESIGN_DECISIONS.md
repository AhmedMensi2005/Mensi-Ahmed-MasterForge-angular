# MasterForge design options

**State: proposals only.** Typography, chart library, icon library, global
palette, and component patterns are not approved. Do not apply these options to
application screens until the student chooses them.

## Visual directions and global tokens

| Direction | Character | Proposed CSS variables |
| --- | --- | --- |
| Path Atlas | A learning map with a calm, outdoors-inspired sense of progression. | --color-ink: #20353B; --color-canvas: #F1F5F3; --color-primary: #53736A; --color-link: #4C7891; --color-achievement: #C6A65B |
| Graph Lab | A practical workshop for dependencies, practice, and feedback. | --color-ink: #293840; --color-canvas: #F4F7F8; --color-primary: #34738D; --color-accent: #B96543; --color-line: #B7C7CB |
| Learning Record | A clear academic record with emphasis on evidence and readability. | --color-ink: #28334A; --color-canvas: #FCFDFD; --color-primary: #5574A5; --color-success: #829276; --color-highlight: #D5D978 |

Use semantic roles for text, background, links, borders, success, warning,
error, focus, and disabled states. The swatches are starting proposals, not
contrast-verified production tokens. Check contrast before approval.

## Typography candidates

| Option | Heading / body | Best fit | Trade-off |
| --- | --- | --- | --- |
| A | IBM Plex Serif / IBM Plex Sans | Distinctive learning headings with a practical interface voice. | Two families to load and maintain. |
| B | Atkinson Hyperlegible / Atkinson Hyperlegible | Strong character distinction and consistent reading across the product. | Less editorial contrast between headings and body. |
| C | Newsreader / Source Sans 3 | Academic reading character paired with a neutral interface face. | Serif headings need size and line-height checks on small screens. |

Preview headings, paragraphs, labels, numbers, and statistics before choosing.
Use system fallbacks in application styles until then.

## Chart-library comparison

| Candidate | Strong points | Trade-offs |
| --- | --- | --- |
| Apache ECharts | Broad chart selection, interactive options, and modular imports. | Larger feature surface to learn and configure. |
| Chart.js | Familiar common charts and a focused API with a plugin system. | Canvas output needs accessible text alternatives. |
| ngx-charts | Angular component interface and SVG output, with D3-based scales. | Check Angular-version compatibility and current maintenance before adding it. |

Compare identical mock-data previews: score over time, performance by skill,
class completion, and competency profile. Do not install a chart package before
the student chooses.

References: [Apache ECharts feature overview](https://echarts.apache.org/en/feature.html),
[Chart.js documentation](https://www.chartjs.org/docs/),
[ngx-charts repository](https://github.com/swimlane/ngx-charts).

## Icon options

| Candidate | Notes |
| --- | --- |
| Lucide | Consistent outline set; confirm icon coverage and package before selection. |
| Material Symbols | Broad family with several styles; keep one style consistent. |
| Phosphor | Multiple weights that can distinguish navigation from status. |

No icon dependency is approved or installed.

## Reusable component proposals

These are review prompts, not approved UI patterns:

1. Skill-tree node: compact node with number, skill label, state, and a visible
   prerequisite line. Locked is disabled, available is keyboard-operable, and
   completed uses text as well as color.
2. Skill-list row: title and short prerequisite/status summary with one clear
   action; XP can sit in a secondary column.
3. Navigation shell: sidebar on wide screens and compact top navigation on
   small screens, with Skills, Classes, and Profile learner routes.
4. Form control: persistent label, visible focus state, inline validation text,
   and no placeholder-only labels.

Show a visual example and states for each pattern before applying it. Review
the current in-progress feature branch against the selected direction before
using it further.
