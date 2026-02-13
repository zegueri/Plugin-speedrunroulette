package com.jounaid.speedrunrandom;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SpeedrunPlugin extends JavaPlugin implements Listener {

    private Material currentObjective;
    private boolean gameActive = false;
    private long startTime;
    private final Random random = new Random();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("BSpeedRunRandomPlus enabled! Use /speedrun start to begin.");
        // Timer Task for Scoreboard
        Bukkit.getScheduler().runTaskTimer(this, this::updateScoreboard, 20L, 20L); // 1 second update
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!label.equalsIgnoreCase("speedrun") && !label.equalsIgnoreCase("bspeedrun"))
            return false;

        if (args.length > 0 && (args[0].equalsIgnoreCase("start") || args[0].equalsIgnoreCase("reroll"))) {
            if (!sender.hasPermission("speedrun.admin")) {
                sender.sendMessage(ChatColor.RED + "You don't have permission.");
                return true;
            }
            startNewRound(sender);
            return true;
        }

        sender.sendMessage(ChatColor.YELLOW + "Usage: /speedrun start");
        return true;
    }

    private void startNewRound(CommandSender sender) {
        // 1. Generate Location (millions of blocks away)
        World world = Bukkit.getWorlds().get(0); // Assuming primary world
        if (sender instanceof Player) {
            world = ((Player) sender).getWorld();
        }

        int minDistance = 1000000; // 1 million
        int maxDistance = 20000000; // 20 million
        Location newSpawn = null;

        // Try up to 20 times to find a safe spot (not ocean/lava)
        for (int i = 0; i < 20; i++) {
            int x = (random.nextBoolean() ? 1 : -1) * (minDistance + random.nextInt(maxDistance - minDistance));
            int z = (random.nextBoolean() ? 1 : -1) * (minDistance + random.nextInt(maxDistance - minDistance));
            int y = world.getHighestBlockYAt(x, z);

            // Check if block below is liquid
            org.bukkit.block.Block block = world.getBlockAt(x, y - 1, z);
            // Also check if y is valid (not too low/high)
            if (!block.getType().name().contains("WATER") && !block.getType().name().contains("LAVA") && y > 30) {
                newSpawn = new Location(world, x + 0.5, y + 1, z + 0.5);
                break;
            }
        }

        // Fallback if safe spot not found
        if (newSpawn == null) {
            int x = (random.nextBoolean() ? 1 : -1) * (minDistance + random.nextInt(maxDistance - minDistance));
            int z = (random.nextBoolean() ? 1 : -1) * (minDistance + random.nextInt(maxDistance - minDistance));
            int y = world.getHighestBlockYAt(x, z);
            newSpawn = new Location(world, x + 0.5, y + 1, z + 0.5);
            sender.sendMessage(ChatColor.RED + "Could not find safe spot in 20 tries. Spawning anyway.");
        }

        final Location safeSpawn = newSpawn;
        world.setSpawnLocation(safeSpawn.getBlockX(), safeSpawn.getBlockY(), safeSpawn.getBlockZ());

        // 2. Select Objective
        List<Material> candidates = new ArrayList<>();
        for (Material m : Material.values()) {
            if (m.isItem() && !m.isAir()) {
                String name = m.name();
                // Filter out impossible/creative items
                if (name.contains("LEGACY") || name.contains("SPAWN_EGG") || name.contains("COMMAND_BLOCK")
                        || name.contains("BEDROCK") || name.contains("BARRIER") || name.contains("STRUCTURE_")
                        || name.contains("JIGSAW") || name.contains("LIGHT") || name.contains("DEBUG_STICK")
                        || name.contains("KNOWLEDGE_BOOK") || name.contains("END_PORTAL_FRAME")
                        || name.contains("BUDDING_AMETHYST") || name.contains("PETRIFIED_OAK_SLAB")
                        || name.contains("DIRT_PATH") || name.contains("FARMLAND") // Can be silktouched? No.
                        || name.contains("FROGSPAWN") // 1.19+ but good to filter if present
                        || name.contains("REINFORCED_DEEPSLATE")
                        || name.contains("SUSPICIOUS_") // Sand/Gravel cannot be obtained in item form easily? actually
                                                        // they can.
                        || name.contains("TRIAL_SPAWNER") || name.contains("VAULT") // 1.21 items that are unbreakable
                ) {
                    continue;
                }
                candidates.add(m);
            }
        }

        if (candidates.isEmpty()) {
            sender.sendMessage(ChatColor.RED + "No valid items found!");
            return;
        }
        currentObjective = candidates.get(random.nextInt(candidates.size()));

        // 3. Reset and Teleport Players
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.teleport(safeSpawn);
            p.getInventory().clear();
            p.setHealth(20);
            p.setFoodLevel(20);
            p.setSaturation(20);
            p.setExp(0);
            p.setLevel(0);
            for (PotionEffect effect : p.getActivePotionEffects()) {
                p.removePotionEffect(effect.getType());
            }
        }

        final World finalWorld = world;

        // 4. Animation
        new org.bukkit.scheduler.BukkitRunnable() {
            int ticks = 0;
            int spinSpeed = 1;

            @Override
            public void run() {
                if (ticks > 40) { // 2 seconds spin
                    // Final Reveal
                    gameActive = true;
                    startTime = System.currentTimeMillis();

                    ItemStack helperItem = new ItemStack(currentObjective);
                    org.bukkit.inventory.meta.ItemMeta meta = helperItem.getItemMeta();
                    meta.setDisplayName(ChatColor.RED + "Target Item (Display Only)");
                    List<String> lore = new ArrayList<>();
                    lore.add(ChatColor.GRAY + "This is just a visual helper.");
                    lore.add(ChatColor.GRAY + "You must find a NEW one.");
                    meta.setLore(lore);
                    helperItem.setItemMeta(meta);

                    for (Player p : Bukkit.getOnlinePlayers()) {
                        p.getInventory().setItem(9, helperItem); // Slot 9 (Top Left of Inventory)

                        p.sendTitle(ChatColor.GREEN + "GO!", ChatColor.YELLOW + "Find: " + formatName(currentObjective),
                                10, 100, 20);
                        p.playSound(p.getLocation(), org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
                        p.sendMessage(ChatColor.GOLD + "===================================");

                        // Localized Message
                        net.md_5.bungee.api.chat.TextComponent msg = new net.md_5.bungee.api.chat.TextComponent(
                                " Objective: ");
                        msg.setColor(net.md_5.bungee.api.ChatColor.GREEN);

                        // Translatable Component
                        net.md_5.bungee.api.chat.TranslatableComponent itemComp = new net.md_5.bungee.api.chat.TranslatableComponent(
                                (currentObjective.isBlock())
                                        ? "block.minecraft." + currentObjective.name().toLowerCase()
                                        : "item.minecraft." + currentObjective.name().toLowerCase());
                        itemComp.setColor(net.md_5.bungee.api.ChatColor.AQUA);
                        msg.addExtra(itemComp);

                        p.spigot().sendMessage(msg);

                        p.sendMessage(ChatColor.GRAY + " Location: " + safeSpawn.getBlockX() + ", "
                                + safeSpawn.getBlockY() + ", " + safeSpawn.getBlockZ());
                        p.sendMessage(ChatColor.GOLD + "===================================");
                    }
                    Bukkit.broadcastMessage(
                            ChatColor.GREEN + "Speedrun started! Range: +/- " + (minDistance / 1000000) + "M blocks.");
                    this.cancel(); // Cancel ONLY THIS animation task
                    return;
                }

                // Spin effect
                if (ticks % spinSpeed == 0) {
                    Material randomItem = candidates.get(random.nextInt(candidates.size()));
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        p.sendTitle(ChatColor.GOLD + "Rolling...", ChatColor.AQUA + formatName(randomItem), 0, 5, 0);
                        p.playSound(p.getLocation(), org.bukkit.Sound.BLOCK_NOTE_BLOCK_HAT, 1f, 2f);
                    }
                }
                ticks++;
            }
        }.runTaskTimer(this, 0L, 2L);
    }

    // Helper to check if item is the locked display item
    private boolean isLockedItem(ItemStack item) {
        return item != null && item.hasItemMeta() && item.getItemMeta().hasLore() &&
                item.getItemMeta().getLore().get(0).contains("visual helper");
    }

    @EventHandler
    public void onPickup(EntityPickupItemEvent event) {
        if (!gameActive || currentObjective == null)
            return;
        if (!(event.getEntity() instanceof Player))
            return;

        ItemStack item = event.getItem().getItemStack();
        if (item.getType() == currentObjective) {
            if (isLockedItem(item))
                return;
            triggerVictory((Player) event.getEntity());
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!gameActive && currentObjective == null)
            return; // Allow moving if game not active? Maybe clean up on end.

        // Prevent moving the locked item
        if (isLockedItem(event.getCurrentItem()) || isLockedItem(event.getCursor())) {
            event.setCancelled(true);
            return;
        }

        // Also check hotkey swapping
        if (event.getClick() == org.bukkit.event.inventory.ClickType.NUMBER_KEY) {
            ItemStack item = event.getWhoClicked().getInventory().getItem(event.getHotbarButton());
            if (isLockedItem(item)) {
                event.setCancelled(true);
                return;
            }
        }

        if (!(event.getWhoClicked() instanceof Player))
            return;

        ItemStack item = event.getCurrentItem();
        if (item != null && item.getType() == currentObjective) {
            if (isLockedItem(item))
                return;
            triggerVictory((Player) event.getWhoClicked());
        }
    }

    @EventHandler
    public void onDrop(org.bukkit.event.player.PlayerDropItemEvent event) {
        if (isLockedItem(event.getItemDrop().getItemStack())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockPlace(org.bukkit.event.block.BlockPlaceEvent event) {
        if (isLockedItem(event.getItemInHand())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(org.bukkit.event.player.PlayerInteractEvent event) {
        if (event.getItem() != null && isLockedItem(event.getItem())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDeath(org.bukkit.event.entity.PlayerDeathEvent event) {
        // Remove locked item from drops
        java.util.Iterator<ItemStack> it = event.getDrops().iterator();
        while (it.hasNext()) {
            if (isLockedItem(it.next())) {
                it.remove();
            }
        }
    }

    @EventHandler
    public void onRespawn(org.bukkit.event.player.PlayerRespawnEvent event) {
        if (!gameActive || currentObjective == null)
            return;

        // Give back the helper item on respawn
        Player p = event.getPlayer();
        Bukkit.getScheduler().runTaskLater(this, () -> {
            ItemStack helperItem = new ItemStack(currentObjective);
            org.bukkit.inventory.meta.ItemMeta meta = helperItem.getItemMeta();
            meta.setDisplayName(ChatColor.RED + "Target Item (Display Only)");
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.GRAY + "This is just a visual helper.");
            lore.add(ChatColor.GRAY + "You must find a NEW one.");
            meta.setLore(lore);
            helperItem.setItemMeta(meta);

            p.getInventory().setItem(9, helperItem);
        }, 5L); // Small delay to ensure inventory is ready
    }

    private void triggerVictory(Player winner) {
        gameActive = false;
        long time = System.currentTimeMillis() - startTime;
        String timeStr = String.format("%d:%02d", (time / 1000) / 60, (time / 1000) % 60);

        // Track Win
        winCounts.put(winner.getUniqueId(), winCounts.getOrDefault(winner.getUniqueId(), 0) + 1);

        Bukkit.broadcastMessage(ChatColor.GOLD + "===================================");
        Bukkit.broadcastMessage(ChatColor.GREEN + " VICTORY! ");

        net.md_5.bungee.api.chat.TextComponent msg = new net.md_5.bungee.api.chat.TextComponent(
                winner.getName() + " found ");
        msg.setColor(net.md_5.bungee.api.ChatColor.AQUA);
        net.md_5.bungee.api.chat.TranslatableComponent itemComp = new net.md_5.bungee.api.chat.TranslatableComponent(
                (currentObjective.isBlock()) ? "block.minecraft." + currentObjective.name().toLowerCase()
                        : "item.minecraft." + currentObjective.name().toLowerCase());
        itemComp.setColor(net.md_5.bungee.api.ChatColor.YELLOW);
        msg.addExtra(itemComp);
        Bukkit.spigot().broadcast(msg);

        Bukkit.broadcastMessage(ChatColor.GRAY + " Time: " + timeStr);
        Bukkit.broadcastMessage(ChatColor.GOLD + "===================================");

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.sendTitle(ChatColor.GOLD + "VICTORY!", ChatColor.YELLOW + winner.getName() + " won!", 10, 100, 20);
            p.teleport(winner);
            p.getInventory().clear(); // Clear helper item
        }

        // Instructions
        Bukkit.getScheduler().runTaskLater(this, () -> {
            Bukkit.broadcastMessage(ChatColor.RED + "Type /speedrun start to begin a new round!");
        }, 100L);
    }

    private String formatName(Material m) {
        return m.name().replace("_", " ").toLowerCase(); // Basic formatting
    }

    // ========== SCOREBOARD LOGIC ==========

    private final java.util.Map<java.util.UUID, Integer> winCounts = new java.util.HashMap<>();

    private void updateScoreboard() {
        if (!gameActive && currentObjective == null && winCounts.isEmpty())
            return;

        org.bukkit.scoreboard.ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager == null)
            return;

        for (Player p : Bukkit.getOnlinePlayers()) {
            org.bukkit.scoreboard.Scoreboard board = p.getScoreboard();
            if (board == null || board == manager.getMainScoreboard()) {
                board = manager.getNewScoreboard();
                p.setScoreboard(board);
            }

            org.bukkit.scoreboard.Objective obj = board.getObjective("speedrun");
            if (obj == null) {
                obj = board.registerNewObjective("speedrun", "dummy",
                        ChatColor.GOLD + "" + ChatColor.BOLD + "Speedrun Roulette");
                obj.setDisplaySlot(org.bukkit.scoreboard.DisplaySlot.SIDEBAR);
            }

            // Clean update (unregister old lines if needed, or just overwrite scores)
            // For simplicity in 1.16.5 without teams for lines, we just use scores.
            // But scores are ordered by value.
            // We need valid lines.

            // Actually, best way in simple Bukkit is to reset objective or use Team method
            // for no flicker.
            // For this quick plugin, let's use the simple wipe-and-recreate lines method
            // (might flicker slightly but works).

            // Clear old entries?
            for (String entry : board.getEntries()) {
                board.resetScores(entry);
            }

            int line = 15;

            obj.getScore(ChatColor.GRAY + "Objective:").setScore(line--);
            String objName = (currentObjective != null) ? ChatColor.AQUA + formatName(currentObjective)
                    : ChatColor.RED + "None";
            obj.getScore(objName).setScore(line--);

            obj.getScore(ChatColor.WHITE + "").setScore(line--); // Spacer

            obj.getScore(ChatColor.GRAY + "Time:").setScore(line--);
            long time = gameActive ? (System.currentTimeMillis() - startTime) : 0;
            String timeStr = String.format("%02d:%02d", (time / 1000) / 60, (time / 1000) % 60);
            obj.getScore(ChatColor.YELLOW + timeStr).setScore(line--);

            obj.getScore(ChatColor.RESET + "").setScore(line--); // Spacer 2

            obj.getScore(ChatColor.GRAY + "Wins:").setScore(line--);
            for (Player pl : Bukkit.getOnlinePlayers()) {
                int wins = winCounts.getOrDefault(pl.getUniqueId(), 0);
                String pName = pl.getName();
                // Truncate if too long for simple score
                if (pName.length() > 16)
                    pName = pName.substring(0, 16);
                String entry = ChatColor.GREEN + pName + ": " + ChatColor.WHITE + wins;
                obj.getScore(entry).setScore(line--);
            }
        }
    }
}
