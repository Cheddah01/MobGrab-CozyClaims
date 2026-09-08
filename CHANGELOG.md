# Changelog

## 2.1.3-cozyclaims.1

- Add required public CozyClaims integration for owner-only mob pickup at both
  player and mob locations, including cross-boundary attempts.
- Deny pickup when the claim API is unavailable or a lookup fails.
- Respect cancelled interactions and run pickup at highest event priority.
- Keep CozyClaims ownership checks outside the general protection bypass.
- Disable upstream self-update so it cannot erase this fork's protection.
- Preserve upstream 2.1.3 mob support, item formats, placement, and configuration.
