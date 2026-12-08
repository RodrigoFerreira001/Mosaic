# Decisions log

Decisions taken during the unattended run, each with the option chosen and why; review on return.

- Single change for B.3, B.4 and B.5 (developer's request). Scaffold, dialogs, sheets and `SecureTextField` are not built; items live inside their tile; drawers become tiles (developer's answers).
- `HorizontalCenteredHeroCarousel` is the only carousel added: the Compose sources in use have no vertical carousel and the existing `Carousel` tile covers multi-browse and uncontained.
