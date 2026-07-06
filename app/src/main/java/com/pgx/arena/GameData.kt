package com.pgx.arena

data class GameData(
    var player: Player = Player(),
    var champions: List<Champion> = defaultChampions(),
    var shop: List<ShopItem> = defaultShop(),
    var missions: MutableList<Mission> = defaultMissions(),
    var inventory: MutableList<InventoryItem> = defaultInventory(),
    var matches: MutableList<MatchHistory> = mutableListOf(),
    val dailyRewards: List<Int> = listOf(100, 150, 200, 300, 500, 750, 1000)
)

data class Player(
    var name: String = "ShadowStrike",
    var tag: String = "#PGX0042",
    var level: Int = 47,
    var xp: Int = 7200,
    var xpMax: Int = 10000,
    var rank: String = "Diamond",
    var rankDiv: Int = 2,
    var lp: Int = 76,
    var nc: Int = 3450,
    var vs: Int = 120,
    var rd: Int = 890,
    var totalGames: Int = 1247,
    var wins: Int = 723,
    var kills: Int = 8942,
    var deaths: Int = 3120,
    var assists: Int = 4560,
    var streak: Int = 12,
    var dailyDay: Int = 3,
    var dailyClaimed: Boolean = false
)

data class Champion(
    val id: Int,
    val name: String,
    val role: String,
    val cost: Int,
    val emoji: String,
    var owned: Boolean = false,
    var wins: Int = 0,
    var losses: Int = 0
)

data class ShopItem(
    val id: Int,
    val name: String,
    val emoji: String,
    val price: Int,
    val currency: String,
    val discount: Int = 0,
    val type: String
)

data class Mission(
    val id: Int,
    val name: String,
    var progress: Int,
    val total: Int,
    val reward: Int,
    val emoji: String
)

data class InventoryItem(
    val id: Int,
    val name: String,
    val emoji: String,
    val rarity: String
)

data class MatchHistory(
    val mode: String,
    val won: Boolean,
    val k: Int,
    val d: Int,
    val a: Int,
    val nc: Int,
    val time: String
)

data class Friend(
    val name: String,
    val status: String,
    val emoji: String,
    val online: Boolean
)

data class NewsItem(
    val id: Int,
    val title: String,
    val description: String,
    val tag: String,
    val time: String,
    val author: String,
    val emoji: String
)

fun defaultNews(): List<NewsItem> = listOf(
    NewsItem(1, "Season 5 Ranked Now Live!", "The new competitive season has begun. Climb the ranks and earn exclusive rewards. Top players will receive the legendary Phoenix Armor set.", "UPDATE", "2h ago", "PGX Arena", "🏆"),
    NewsItem(2, "New Champion: Void Walker Available", "The highly anticipated Void Walker champion is now available in the store. Master the art of shadow manipulation and dominate the arena.", "NEW", "5h ago", "PGX Arena", "⚔️"),
    NewsItem(3, "Weekend Tournament: ₹10,000 Prize Pool", "Join this weekend's special tournament with a massive prize pool. Registration opens Friday. Limited slots available!", "EVENT", "1d ago", "PGX Arena", "🎮"),
    NewsItem(4, "Patch Notes v2.3.1", "Balance changes to Phoenix Lord and Frost Guardian. Bug fixes for match matchmaking. Performance improvements across all devices.", "PATCH", "2d ago", "PGX Arena", "📋"),
    NewsItem(5, "Community Cup Results", "Congratulations to NovaStar team for winning the Community Cup! They dominated with 15 kills in the final match.", "RESULTS", "3d ago", "PGX Arena", "🥇"),
    NewsItem(6, "Maintenance Notice: Server Update", "Scheduled maintenance on July 8th from 2:00 AM to 6:00 AM IST. All ranked matches will be paused during this time.", "NOTICE", "4d ago", "PGX Arena", "🔧")
)

fun defaultChampions(): List<Champion> = listOf(
    Champion(1, "Phoenix Lord", "Assassin", 2000, "\uD83D\uDD25", true, 87, 53),
    Champion(2, "Frost Guardian", "Tank", 2000, "❄\uFE0F", true, 72, 52),
    Champion(3, "Storm Weaver", "Mage", 2000, "\uD83C\uDF0A", true, 65, 53),
    Champion(4, "Shadow Blade", "Fighter", 2000, "\uD83D\uDEE1\uFE0F", true, 81, 52),
    Champion(5, "Light Archer", "Marksman", 2000, "\uD83C\uDFF9", true, 58, 52),
    Champion(6, "Void Walker", "Assassin", 2000, "\uD83D\uDC64", false),
    Champion(7, "Dragon Knight", "Tank", 2500, "\uD83D\uDC09", false),
    Champion(8, "Neon Saber", "Fighter", 2500, "⚔\uFE0F", false),
    Champion(9, "Crystal Sage", "Mage", 2000, "\uD83D\uDD2E", false),
    Champion(10, "Thunder Hawk", "Marksman", 2000, "\uD83E\uDD85", false)
)

fun defaultShop(): List<ShopItem> = listOf(
    ShopItem(1, "Neon Saber Skin", "⚔\uFE0F", 1350, "nc", 30, "skin"),
    ShopItem(2, "Crystal Wings", "\uD83E\uDD85", 2450, "nc", 0, "skin"),
    ShopItem(3, "Void Armor Set", "\uD83D\uDC64", 1800, "nc", 0, "skin"),
    ShopItem(4, "Solar Flare", "☀\uFE0F", 750, "nc", 50, "skin"),
    ShopItem(5, "Dragon Scale", "\uD83D\uDC09", 500, "nc", 0, "skin"),
    ShopItem(6, "Thunder Strike", "⚡", 350, "nc", 0, "skin"),
    ShopItem(7, "Phoenix Lord", "\uD83D\uDD25", 2000, "nc", 0, "champion"),
    ShopItem(8, "Void Walker", "\uD83D\uDC64", 2000, "nc", 0, "champion"),
    ShopItem(9, "Legendary Bundle", "\uD83D\uDC8E", 890, "vs", 20, "bundle"),
    ShopItem(10, "Starter Pack", "\uD83D\uDCE6", 290, "vs", 0, "bundle")
)

fun defaultMissions(): MutableList<Mission> = mutableListOf(
    Mission(1, "Win 5 Ranked Games", 3, 5, 250, "⚔\uFE0F"),
    Mission(2, "Get 50 Eliminations", 38, 50, 150, "\uD83C\uDFAF"),
    Mission(3, "Play 10 Games Any Mode", 7, 10, 200, "\uD83C\uDFC6"),
    Mission(4, "Deal 10,000 Damage", 7200, 10000, 180, "\uD83D\uDCA5"),
    Mission(5, "Get 20 Assists", 14, 20, 120, "\uD83E\uDD1D")
)

fun defaultInventory(): MutableList<InventoryItem> = mutableListOf(
    InventoryItem(1, "Neon Saber", "⚔\uFE0F", "epic"),
    InventoryItem(2, "Dragon Wings", "\uD83D\uDC09", "legendary"),
    InventoryItem(3, "Thunder Effect", "⚡", "rare"),
    InventoryItem(4, "Basic Shield", "\uD83D\uDEE1\uFE0F", "common"),
    InventoryItem(5, "Frost Aura", "❄\uFE0F", "rare"),
    InventoryItem(6, "Void Cloak", "\uD83D\uDC64", "epic"),
    InventoryItem(7, "Victory Dance", "\uD83D\uDC83", "common"),
    InventoryItem(8, "Solar Flare", "☀\uFE0F", "legendary"),
    InventoryItem(9, "Crystal Staff", "\uD83D\uDD2E", "rare")
)
