package com.example.speardash;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SpearDashPlugin extends JavaPlugin implements Listener, TabExecutor {

    private NamespacedKey spearKey;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    private double cooldownSeconds = 10.0;
    private double dashPower = 1.8;

    @Override
    public void onEnable() {
        this.spearKey = new NamespacedKey(this, "dash_spear");
        getServer().getPluginManager().registerEvents(this, this);
        if (getCommand("speardash") != null) {
            getCommand("speardash").setExecutor(this);
            getCommand("speardash").setTabCompleter(this);
        }
    }

    private ItemStack createDashSpear() {
        Material spearMat = Material.matchMaterial("IRON_SPEAR");
        if (spearMat == null) {
            spearMat = Material.matchMaterial("SPEAR");
        }
        ItemStack item = new ItemStack(spearMat != null ? spearMat : Material.TRIDENT);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text("Spear of Swiftness", NamedTextColor.AQUA)
                    .decoration(TextDecoration.ITALIC, false));
            meta.lore(List.of(
                    Component.text("SHIFT + Right-Click to dash forward", NamedTextColor.GRAY)
                            .decoration(TextDecoration.ITALIC, false)
            ));
            meta.getPersistentDataContainer().set(spearKey, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    private boolean isDashSpear(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(spearKey, PersistentDataType.BYTE);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        if (!player.isSneaking()) return;

        ItemStack item = player.getInventory().getItemInMainHand();
        if (!isDashSpear(item)) return;

        event.setCancelled(true);

        long now = System.currentTimeMillis();
        long cooldownMillis = (long) (cooldownSeconds * 1000);
        if (cooldowns.containsKey(player.getUniqueId())) {
            long timeLeft = (cooldowns.get(player.getUniqueId()) + cooldownMillis) - now;
            if (timeLeft > 0) {
                double secondsLeft = Math.ceil(timeLeft / 100.0) / 10.0;
                player.sendActionBar(Component.text("Dash on cooldown: " + secondsLeft + "s", NamedTextColor.RED));
                return;
            }
        }

        cooldowns.put(player.getUniqueId(), now);

        Vector direction = player.getLocation().getDirection().normalize();
        Vector dashVelocity = direction.multiply(dashPower).setY(Math.max(direction.getY() * dashPower, 0.35));
        player.setVelocity(dashVelocity);

        player.getWorld().playSound(player.getLocation(), Sound.ITEM_TRIDENT_RIPTIDE_1, 1.0f, 1.2f);
        player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation().add(0, 1, 0), 15, 0.2, 0.2, 0.2, 0.05);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(Component.text("Usage: /speardash <give|cd|power> <value>", NamedTextColor.RED));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "give" -> {
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    sender.sendMessage(Component.text("Player not found.", NamedTextColor.RED));
                    return true;
                }
                target.getInventory().addItem(createDashSpear());
                sender.sendMessage(Component.text("Gave a Dash Spear to " + target.getName(), NamedTextColor.GREEN));
            }
            case "cd" -> {
                try {
                    cooldownSeconds = Double.parseDouble(args[1]);
                    sender.sendMessage(Component.text("Cooldown set to " + cooldownSeconds + "s", NamedTextColor.GREEN));
                } catch (NumberFormatException e) {
                    sender.sendMessage(Component.text("Invalid number.", NamedTextColor.RED));
                }
            }
            case "power" -> {
                try {
                    double raw = Double.parseDouble(args[1]);
                    dashPower = raw * 0.18;
                    sender.sendMessage(Component.text("Dash power set to " + args[1], NamedTextColor.GREEN));
                } catch (NumberFormatException e) {
                    sender.sendMessage(Component.text("Invalid number.", NamedTextColor.RED));
                }
            }
            default -> sender.sendMessage(Component.text("Unknown subcommand.", NamedTextColor.RED));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("give", "cd", "power");
        }
        return null;
    }
}
