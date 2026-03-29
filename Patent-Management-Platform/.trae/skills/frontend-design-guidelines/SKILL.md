---
name: "frontend-design-guidelines"
description: "Provides comprehensive guidelines for modern, accessible, and high-performance frontend design. Invoke when creating UI components, pages, or styling applications."
---

# Frontend Design Guidelines

Use these guidelines to create distinctive, production-grade frontend interfaces with high design quality.

## Core Principles
1. **Accessibility First**: Semantic HTML, ARIA labels, sufficient contrast (WCAG AA/AAA).
2. **Performance**: Optimized assets, code splitting, lazy loading.
3. **Consistency**: Unified design system (typography, spacing, colors).
4. **Responsiveness**: Mobile-first approach, fluid layouts.

## Typography
- **Font Stack**: Use modern system fonts or high-quality variable fonts (e.g., Inter, Geist, Manrope) unless specific brand fonts are required.
- **Scale**: Use a modular scale (e.g., 1.25) for font sizes.
  - H1: 2.5rem (40px)
  - H2: 2rem (32px)
  - H3: 1.75rem (28px)
  - Body: 1rem (16px)
  - Small: 0.875rem (14px)
- **Line Height**: Tighter for headings (1.1-1.2), looser for body text (1.5-1.6).

## Color System
- **Palette**: Use OKLCH or HSL for perceptually uniform colors.
- **Semantic Tokens**:
  - `primary`: Main brand color.
  - `secondary`: Supporting actions.
  - `accent`: Highlights.
  - `destructive`: Error states.
  - `muted`: De-emphasized text/backgrounds.
- **Dark Mode**: Use semantic tokens to support automatic dark mode switching.

## Layout & Spacing
- **Grid System**: Use CSS Grid for page layouts (12-column recommended).
- **Flexbox**: Use Flexbox for component alignment.
- **Spacing Scale**: 4px baseline grid (4, 8, 12, 16, 24, 32, 48, 64px).
- **Breakpoints**:
  - Mobile: < 640px
  - Tablet: 640px - 1024px
  - Desktop: > 1024px

## Components (Shadcn/UI Style)
- **Buttons**: Clear hierarchy (primary, secondary, ghost). Consistent padding and border radius.
- **Inputs**: Clear focus states (ring offset), error messages, and labels.
- **Cards**: Subtle shadows, rounded corners (md/lg), consistent padding.
- **Modals/Dialogs**: Centered, backdrop blur, focus trap.

## Motion & Interaction
- **Duration**: Fast (100-200ms) for micro-interactions, medium (300-500ms) for larger transitions.
- **Easing**: Use custom bezier curves (e.g., `cubic-bezier(0.4, 0, 0.2, 1)`) for natural feel.
- **Feedback**: Immediate visual feedback for all interactions (hover, active, focus).

## Accessibility Checklist
- [ ] All images have `alt` text.
- [ ] Interactive elements are keyboard accessible.
- [ ] Color contrast meets WCAG 2.1 AA standards.
- [ ] Form fields have associated labels.
- [ ] Dynamic content updates are announced to screen readers (ARIA live regions).
