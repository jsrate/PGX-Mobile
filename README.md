<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-green?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Version-1.1.0-blue?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Language-Kotlin-orange?style=for-the-badge" />
  <img src="https://img.shields.io/badge/License-Proprietary-red?style=for-the-badge" />
</p>

<h1 align="center">PGX Arena</h1>

<p align="center">
  <b>Your Mobile Gateway to Competitive Gaming Tournaments</b><br>
  Join live tournaments, track match credentials, climb leaderboards — all from your phone.
</p>

---

## About

**PGX Arena** is a competitive gaming tournament companion app for Android. It connects players to real-time gaming tournaments managed through the PGX Arena web platform. Players can register, join tournaments with one tap, view match room credentials, and track their rankings — all in sync with the live database.

The app shares the same Firebase Realtime Database as the [PGX Arena Website](https://playchampion-13026.web.app), so tournament data, match IDs, and leaderboards are always up to date.

---

## Who Is This App For?

| User | What They Get |
|------|---------------|
| **Competitive Gamers** | Join organized tournaments, track stats, climb leaderboards |
| **Tournament Organizers** | Mobile companion for managing and monitoring events |
| **Community Members** | Follow player rankings, match schedules, and tournament results |
| **Team Players** | Register teams for Squad/Duo tournaments and manage team members |

---

## Features

### One-Tap Tournament Join
Hit the **Play** button and instantly get matched into the next live tournament. Your saved profile (in-game name, game ID) is used automatically — zero manual entry.

### Browse All Tournaments
View tournaments filtered by status:
- **Live** — Active tournaments happening now
- **Upcoming** — Scheduled tournaments you can register for
- **Completed** — Past tournaments with results

See game name, entry fee, prize pool, and participant count at a glance.

### Match Room IDs
When admin sets up match credentials on the website, they appear instantly in the app. View room IDs and passwords for your upcoming matches — no need to switch to a browser.

### Real-Time Leaderboards
Track top players ranked by:
- Total winnings
- Tournament wins
- Kill/death stats
- Win rate percentage

### Profile & Stats Dashboard
- Set display name, in-game name, and game ID
- Track **NC Coins** (NovaCred), **VS Points**, and **RD Gems**
- View complete tournament history and win/loss record
- Level progression with XP tracking
- Daily reward claims

### Social Features
- See friends' online status (In Game, In Queue, Online, Idle)
- Team formation for Squad/Duo tournaments
- Community leaderboard rankings

### Daily Rewards
Claim daily login rewards that increase each day for 7 days, resetting weekly.

### Missions System
Complete missions to earn NovaCred:
- Win matches
- Get eliminations
- Play games
- Deal damage
- Earn assists

---

## Currency System

| Currency | Symbol | How to Earn |
|----------|--------|-------------|
| **NovaCred (NC)** | Primary | Tournament wins, daily claims, missions, leveling up |
| **VS Points** | Secondary | Competitive play, special events |
| **RD Gems** | Premium | Tournament achievements, special rewards |

---

## How It Works

```
1. Register     → Create account with email/password
2. Set Profile  → Enter your in-game name & game ID
3. Browse       → Check out live and upcoming tournaments
4. Play         → Hit the middle Play button to auto-join
5. Compete      → Use the match room ID & password to join the game
6. Win          → Results updated by admin, your ranking climbs
```

---

## Screenshots

| Home | Tournaments | Profile |
|------|-------------|---------|
| Player stats, game modes, daily claims | Browse live/upcoming tournaments | Stats, missions, level progress |

---

## Admin Panel

Tournament administration is done through the **PGX Arena Admin Panel**:

- Create and manage tournaments
- Set match room IDs and passwords
- Update tournament results
- Manage leaderboards
- Monitor participant registrations

**Admin Panel:** [https://playchampion-13026.web.app/admin](https://playchampion-13026.web.app/admin)

---

## Technical Details

| | |
|---|---|
| **Platform** | Android 7.0+ (API 24) |
| **Language** | Kotlin |
| **Database** | Firebase Realtime Database |
| **Authentication** | Firebase Auth (Email/Password) |
| **Architecture** | Single-Activity with content frame navigation |
| **Build** | Gradle 8.2, Android SDK 34 |
| **Dependencies** | Material Design, ConstraintLayout, RecyclerView, ViewPager2, Gson |

---

## Data Flow

```
┌─────────────────────┐     ┌──────────────────────────┐     ┌──────────────────┐
│   Admin Panel       │────▶│  Firebase Realtime DB     │◀────│   PGX Arena App  │
│   (Web Browser)     │     │  (playchampion-13026)     │     │   (Android)      │
│                     │◀────│                          │────▶│                  │
│  - Create tours     │     │  - tournaments/           │     │  - Join tours    │
│  - Set match IDs    │     │  - matches/               │     │  - View match ID │
│  - Update results   │     │  - leaderboard/           │     │  - Leaderboard   │
│  - Manage users     │     │  - users/                 │     │  - Profile       │
└─────────────────────┘     └──────────────────────────┘     └──────────────────┘
```

---

## Download

### Latest Release: v1.1.0

Download the APK from the [Releases](../../releases) page.

**APK Size:** ~6 MB  
**Minimum Android:** 7.0 (API 24)  
**Target Android:** 14 (API 34)

> **Note:** You may need to enable "Install from unknown sources" in your device settings.

### Installation Steps

1. Download `PGX-Arena-v1.1.0.apk` from Releases
2. Open the APK file on your Android device
3. If prompted, enable "Install from unknown sources"
4. Tap "Install" and wait for installation to complete
5. Open **PGX Arena** and create your account

---

## Permissions

| Permission | Purpose |
|------------|---------|
| `INTERNET` | Required for Firebase database sync, authentication, and tournament data |

---

## What's New in v1.1.0

- Firebase authentication (Email/Password)
- One-tap tournament auto-join
- Match room ID viewer
- Real-time leaderboard
- Tournament browser with status filters
- Profile management with in-game name & game ID
- NovaCred currency system
- Daily rewards and missions
- Social friends list
- Team registration for Squad/Duo modes

---

## Support

- **Website:** [https://playchampion-13026.web.app](https://playchampion-13026.web.app)
- **Issues:** [GitHub Issues](../../issues)

---

## License

This project is **proprietary software**. All rights reserved.

Unauthorized reproduction, distribution, or modification of this software is strictly prohibited.
