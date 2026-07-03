# PGX Arena - App Blueprint & Architecture

## Currency System
### Primary Currency: **NovaCred (NC)**
- Earned by: Winning matches, daily login, completing missions, ranked play
- Used for: Buying champions, skins, battle pass, cosmetics
- **NovaCred Icon:** ◆ (diamond shape)

### Secondary Currency: **VoidStar (VS)**
- Premium currency, purchased with real money
- Used for: Exclusive skins, bundles, battle pass premium track, instant unlock
- **VoidStar Icon:** ★

### Free Currency: **RiftDust (RD)**
- Earned passively, from duplicates, recycling items
- Used for: Crafting items, upgrading cosmetics, small emotes

---

## App Feature Matrix

| Feature | Status | Currency |
|---------|--------|----------|
| Ranked Mode | Core | NC reward |
| Draft Mode | Core | NC reward |
| Turbo Mode | Core | NC reward |
| Shop | Core | NC/VS/RD |
| Champions (20+) | Core | NC to unlock |
| Battle Pass | Seasonal | VS premium |
| Missions | Weekly | NC reward |
| Inventory | Core | - |
| Friends/Party | Social | - |
| Leaderboard | Competitive | - |
| Crafting | Advanced | RD |
| Daily Login | Retention | NC/VS |

---

## Core Game Loop

```
Login → Daily Rewards → Check Missions → Queue for Match
    → Champion Select → Match (5-15 min) → Results
    → Earn NC + XP → Level Up → Unlock Rewards
    → Shop / Upgrade / Craft → Repeat
```

---

## Player Progression

### Ranks (Iron → Challenger)
1. Iron IV-I
2. Bronze IV-I
3. Silver IV-I
4. Gold IV-I
5. Platinum IV-I
6. Emerald IV-I
7. Diamond IV-I
8. Master
9. Grandmaster
10. Challenger

### Player Level
- XP earned from every match
- Level 1-100 per season
- Each level = small reward (NC, dust, cosmetic)

---

## Champions System
- 20+ champions at launch
- 5 classes: Assassin, Tank, Mage, Fighter, Marksman
- Each costs 2,000 NC or 750 VS
- Free rotation: 5 champions weekly

---

## GitHub Repository Structure

```
pgx-arena/
├── index.html          # Main app
├── README.md           # Project description
├── BLUEPRINT.md        # This file
├── CHANGELOG.md        # Version history
├── LICENSE             # MIT License
├── assets/
│   └── icons/          # App icons
├── docs/
│   └── architecture.md # Technical docs
└── .github/
    └── workflows/
        └── release.yml # Auto release on tag
```

---

## Version History
- v1.0.0 - Initial release, core UI
- v1.1.0 - Full game logic, currency, missions
- v1.2.0 - Crafting system, battle pass
