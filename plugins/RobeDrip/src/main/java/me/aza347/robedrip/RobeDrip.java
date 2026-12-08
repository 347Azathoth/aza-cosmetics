package me.aza347.robedrip;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Color;
import org.bukkit.FluidCollisionMode;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public final class RobeDrip extends JavaPlugin {

    private static final String PERMISSION_USE = "robedrip.use";
    private static final String PERMISSION_ADMIN = "robedrip.admin";
    private static final Vector DOWN = new Vector(0, -1, 0);
    private static final int MAX_DROPS = 2000;

    /** One falling drop, simulated on the server and drawn as a dust particle each tick. */
    private static final class Drop {
        final World world;
        final double x;
        final double z;
        final double floorY;
        final boolean hitsGround;
        double y;
        double velocity;

        Drop(World world, double x, double y, double z, double floorY, boolean hitsGround) {
            this.world = world;
            this.x = x;
            this.y = y;
            this.z = z;
            this.floorY = floorY;
            this.hitsGround = hitsGround;
        }
    }

    private final List<Drop> drops = new ArrayList<>();
    private final Set<UUID> switchedOff = new HashSet<>();
    private final Set<String> owners = new HashSet<>();
    private BukkitTask task;

    private boolean enabled;
    private double dropsPerTick;
    private double radius;
    private double startHeight;
    private double gravity;
    private double maxFall;
    private boolean hideWhenInvisible;
    private int splashCount;
    private int puddleCount;
    private double puddleRadius;
    private Particle.DustOptions dropDust;
    private Particle.DustOptions puddleDust;
    private BlockData splashBlock;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadSettings();
        task = getServer().getScheduler().runTaskTimer(this, this::tick, 1L, 1L);
    }

    @Override
    public void onDisable() {
        if (task != null) {
            task.cancel();
        }
        drops.clear();
    }

    private void loadSettings() {
        reloadConfig();
        enabled = getConfig().getBoolean("enabled", true);
        dropsPerTick = Math.max(0.0, getConfig().getDouble("drops-per-tick", 0.6));
        radius = Math.max(0.0, getConfig().getDouble("radius", 1.2));
        startHeight = getConfig().getDouble("start-height", 0.9);
        gravity = Math.max(0.001, getConfig().getDouble("gravity", 0.03));
        maxFall = Math.max(1.0, getConfig().getDouble("max-fall", 24.0));
        hideWhenInvisible = getConfig().getBoolean("hide-when-invisible", true);
        splashCount = Math.max(0, getConfig().getInt("splash.particles", 6));
        puddleCount = Math.max(0, getConfig().getInt("puddle.particles", 3));
        puddleRadius = Math.max(0.0, getConfig().getDouble("puddle.radius", 0.25));

        Color color = parseColor(getConfig().getString("color"), Color.fromRGB(0x7A0C12));
        float size = (float) Math.max(0.2, Math.min(4.0, getConfig().getDouble("drop-size", 1.3)));
        dropDust = new Particle.DustOptions(color, size);
        puddleDust = new Particle.DustOptions(color, size * 1.4f);

        Material material = Material.matchMaterial(getConfig().getString("splash.block", "REDSTONE_BLOCK"));
        if (material == null || !material.isBlock()) {
            getLogger().warning("splash.block is not a block, using REDSTONE_BLOCK");
            material = Material.REDSTONE_BLOCK;
        }
        splashBlock = material.createBlockData();

        owners.clear();
        for (String name : getConfig().getStringList("owners")) {
            owners.add(name.toLowerCase(Locale.ROOT));
        }
    }

    private Color parseColor(String raw, Color fallback) {
        if (raw == null) {
            return fallback;
        }
        try {
            return Color.fromRGB(Integer.parseInt(raw.trim().replace("#", ""), 16));
        } catch (IllegalArgumentException e) {
            getLogger().warning("Invalid color '" + raw + "', using the default");
            return fallback;
        }
    }

    private boolean isActive(Player player) {
        if (switchedOff.contains(player.getUniqueId()) || player.isDead()) {
            return false;
        }
        if (player.getGameMode() == GameMode.SPECTATOR) {
            return false;
        }
        if (hideWhenInvisible && player.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
            return false;
        }
        return owners.contains(player.getName().toLowerCase(Locale.ROOT)) || player.hasPermission(PERMISSION_USE);
    }

    private void tick() {
        if (enabled) {
            for (Player player : getServer().getOnlinePlayers()) {
                if (isActive(player)) {
                    spawnDrops(player);
                }
            }
        }
        moveDrops();
    }

    private void spawnDrops(Player player) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int count = (int) dropsPerTick;
        if (random.nextDouble() < dropsPerTick - count) {
            count++;
        }
        Location base = player.getLocation();
        World world = base.getWorld();
        for (int i = 0; i < count && drops.size() < MAX_DROPS; i++) {
            double angle = random.nextDouble(Math.PI * 2);
            double distance = Math.sqrt(random.nextDouble()) * radius;
            double x = base.getX() + Math.cos(angle) * distance;
            double z = base.getZ() + Math.sin(angle) * distance;
            double y = base.getY() + startHeight;

            RayTraceResult hit = world.rayTraceBlocks(new Location(world, x, y, z), DOWN, maxFall,
                    FluidCollisionMode.ALWAYS, true);
            if (hit != null) {
                drops.add(new Drop(world, x, y, z, hit.getHitPosition().getY(), true));
            } else {
                drops.add(new Drop(world, x, y, z, y - maxFall, false));
            }
        }
    }

    private void moveDrops() {
        Iterator<Drop> iterator = drops.iterator();
        while (iterator.hasNext()) {
            Drop drop = iterator.next();
            drop.velocity += gravity;
            drop.y -= drop.velocity;
            if (drop.y <= drop.floorY) {
                if (drop.hitsGround) {
                    splash(drop);
                }
                iterator.remove();
                continue;
            }
            drop.world.spawnParticle(Particle.DUST, drop.x, drop.y, drop.z, 1, 0, 0, 0, 0, dropDust);
        }
    }

    private void splash(Drop drop) {
        double y = drop.floorY + 0.05;
        if (splashCount > 0) {
            drop.world.spawnParticle(Particle.BLOCK, drop.x, y, drop.z, splashCount, 0.08, 0.02, 0.08, 0, splashBlock);
        }
        if (puddleCount > 0) {
            drop.world.spawnParticle(Particle.DUST, drop.x, y, drop.z, puddleCount, puddleRadius, 0, puddleRadius, 0,
                    puddleDust);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String action = args.length == 0 ? "toggle" : args[0].toLowerCase(Locale.ROOT);
        if (action.equals("reload")) {
            if (!sender.hasPermission(PERMISSION_ADMIN)) {
                sender.sendMessage(Component.text("Brak uprawnien.", NamedTextColor.RED));
                return true;
            }
            loadSettings();
            sender.sendMessage(Component.text("RobeDrip: przeladowano config.yml.", NamedTextColor.GREEN));
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Ta komenda jest dla graczy (z konsoli dziala tylko reload)."));
            return true;
        }
        boolean allowed = owners.contains(player.getName().toLowerCase(Locale.ROOT))
                || player.hasPermission(PERMISSION_USE);
        if (!allowed) {
            player.sendMessage(Component.text("Ten efekt nie jest dla ciebie.", NamedTextColor.RED));
            return true;
        }
        UUID id = player.getUniqueId();
        boolean on;
        switch (action) {
            case "on" -> on = true;
            case "off" -> on = false;
            case "toggle" -> on = switchedOff.contains(id);
            case "status" -> {
                boolean active = !switchedOff.contains(id);
                player.sendMessage(Component.text("RobeDrip: " + (active ? "wlaczony" : "wylaczony"),
                        active ? NamedTextColor.GREEN : NamedTextColor.GRAY));
                return true;
            }
            default -> {
                player.sendMessage(Component.text("/" + label + " <on|off|toggle|status|reload>", NamedTextColor.GRAY));
                return true;
            }
        }
        if (on) {
            switchedOff.remove(id);
        } else {
            switchedOff.add(id);
        }
        player.sendMessage(Component.text("RobeDrip: " + (on ? "wlaczony" : "wylaczony"),
                on ? NamedTextColor.GREEN : NamedTextColor.GRAY));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }
        List<String> matches = new ArrayList<>();
        for (String option : List.of("on", "off", "toggle", "status", "reload")) {
            if (option.startsWith(args[0].toLowerCase(Locale.ROOT))) {
                matches.add(option);
            }
        }
        return matches;
    }
}
