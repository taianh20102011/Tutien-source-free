package com.tutien.gui;

import com.tutien.TuTienPlugin;
import com.tutien.data.CultivationStage;
import com.tutien.data.PlayerData;
import com.tutien.lingcan.LinhCanElement;
import com.tutien.lingcan.LinhCanGrade;
import com.tutien.phabao.PhaBaoTier;
import com.tutien.phabao.PhaBaoType;
import com.tutien.toc.TocType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

/**
 * Bảng Điều Khiển Quản Trị Admin trực quan (/ttadmin hoặc /ttadmin gui):
 * giúp Admin quản lý người chơi, tạo vườn, tạo linh mạch, phát Pháp Bảo/Token/Đan
 * chỉ bằng click chuột mà không cần phải nhớ hàng chục câu lệnh phức tạp.
 */
public final class AdminGUI implements Listener {

    private final TuTienPlugin plugin;

    public AdminGUI(TuTienPlugin plugin) {
        this.plugin = plugin;
    }

    public static final class AdminHolder implements InventoryHolder {
        private final UUID viewer;
        private final Map<Integer, Runnable> actions = new HashMap<>();
        private Inventory inventory;

        public AdminHolder(UUID viewer) {
            this.viewer = viewer;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    public void open(Player admin) {
        if (!admin.hasPermission("tutien.admin") && !admin.isOp()) {
            admin.sendMessage(plugin.msg("auto_ad98635907"));
            return;
        }
        AdminHolder holder = new AdminHolder(admin.getUniqueId());
        Inventory inv = Bukkit.createInventory(holder, 54, "§c§l⚙ BẢNG QUẢN TRỊ TUTIEN v7.7.5 ⚙");
        holder.inventory = inv;
        fillBorder(inv);

        // Row 2 (10-16): Công cụ Server & Sự kiện
        inv.setItem(10, makeItem(Material.FLOWER_POT, "§a✿ Tạo Vườn Tiên Thảo (25m)",
                List.of("§7Tạo ngay 1 Vườn Tiên Thảo bán kính 25m tại chỗ đứng.",
                        "§7Số vườn hiện có: §e" + plugin.getHerbManager().getGardenNames().size(),
                        "", "§e▶ Click để tạo vườn ngay!")));
        holder.actions.put(10, () -> {
            String name = "vuon_" + (plugin.getHerbManager().getGardenNames().size() + 1);
            plugin.getHerbManager().createGarden(name, admin, 25);
            admin.sendMessage(plugin.prefix() + "§aĐã tạo nhanh Vườn Tiên Thảo §e" + name + " §abán kính 25m!");
            open(admin);
        });

        inv.setItem(11, makeItem(Material.BEACON, "§b⛩ Tạo Vùng Linh Mạch (25m)",
                List.of("§7Tạo vùng Linh Mạch tăng tốc độ thiền định x2.", "", "§e▶ Click để tạo Linh Mạch ngay!")));
        holder.actions.put(11, () -> {
            String name = "linhmach_" + System.currentTimeMillis() % 10000;
            plugin.getMeditationSystem().addZone(admin.getLocation(), 25.0, name);
            admin.sendMessage(plugin.prefix() + "§aĐã tạo Linh Mạch §e" + name + " §abán kính 25m tại vị trí của bạn!");
            open(admin);
        });

        boolean bm = plugin.getBloodMoonManager().isActive();
        inv.setItem(12, makeItem(bm ? Material.REDSTONE_BLOCK : Material.CLOCK,
                "§4🌙 Huyết Nguyệt: " + (bm ? "§cĐANG DIỄN RA" : "§7ĐANG TẮT"),
                List.of("§7Bật hoặc tắt ngay sự kiện Huyết Nguyệt.", "", "§e▶ Click để Bật / Tắt")));
        holder.actions.put(12, () -> {
            if (bm) plugin.getBloodMoonManager().stopBloodMoon();
            else plugin.getBloodMoonManager().startBloodMoon();
            open(admin);
        });

        inv.setItem(13, makeItem(Material.DRAGON_HEAD, "§5☠ Boss Thế Giới (WorldBoss)",
                List.of("§7Triệu hồi Boss Tối Thượng ngay tại server.",
                        "§7Hoặc xem trạng thái Boss.", "", "§e▶ Click để Spawn Boss!")));
        holder.actions.put(13, () -> {
            admin.closeInventory();
            plugin.getWorldBossManager().forceSpawn();
            admin.sendMessage(plugin.prefix() + "§aĐã gửi lệnh triệu hồi Boss Thế Giới!");
        });

        inv.setItem(14, makeItem(Material.EXPERIENCE_BOTTLE, "§e⚡ Max Linh Khí Toàn Server",
                List.of("§7Làm đầy 100% thanh Linh Khí cho mọi player online.", "", "§e▶ Click để thực hiện")));
        holder.actions.put(14, () -> { admin.performCommand("ttadmin maxlk_all"); open(admin); });

        inv.setItem(15, makeItem(Material.GOLDEN_APPLE, "§a❤ Hồi Đầy Máu Toàn Server",
                List.of("§7Hồi 100% HP cho toàn bộ người chơi online.", "", "§e▶ Click để hồi máu")));
        holder.actions.put(15, () -> { admin.performCommand("ttadmin heal all"); open(admin); });

        inv.setItem(16, makeItem(Material.REDSTONE_TORCH, "§b⟳ Reload Config & Plugin",
                List.of("§7Nạp lại toàn bộ file YAML cấu hình.", "", "§e▶ Click để Reload")));
        holder.actions.put(16, () -> { admin.performCommand("ttadmin reload"); open(admin); });

        // Rows 3-5 (19-25, 28-34, 37-43): Danh sách Người Chơi Online
        int[] playerSlots = {
                19,20,21,22,23,24,25,
                28,29,30,31,32,33,34,
                37,38,39,40,41,42,43
        };
        int idx = 0;
        for (Player target : Bukkit.getOnlinePlayers()) {
            if (idx >= playerSlots.length) break;
            int slot = playerSlots[idx++];
            PlayerData pd = plugin.getDataManager().get(target);
            List<String> lore = new ArrayList<>();
            if (pd != null) {
                lore.add("§7Cảnh Giới: " + pd.getStage().getFullDisplay(pd.getRank()));
                lore.add("§7Môn Phái: " + (pd.hasClass() ? pd.getClassType().getColoredName() : "§cChưa chọn"));
                lore.add("§7Tư Chất: " + pd.getTuChatColored());
                lore.add("§7Linh Khí: §e" + pd.getLinhKhi() + "§7/§e" + pd.getMaxLinhKhi());
                lore.add("§7Linh Thạch: §6" + pd.getTien());
            }
            lore.add("");
            lore.add("§e▶ Click để mở Bảng Chỉnh Sửa Nhanh!");
            inv.setItem(slot, makeItem(Material.PLAYER_HEAD, "§e👤 " + target.getName(), lore));
            holder.actions.put(slot, () -> openPlayerControl(admin, target));
        }

        inv.setItem(48, makeItem(Material.BOOK, "§e📖 Xem Bảng Lệnh Admin (/ttadmin help)",
                List.of("§7Xem danh sách lệnh chat cho Console/Admin.")));
        holder.actions.put(48, () -> { admin.closeInventory(); admin.performCommand("ttadmin help"); });

        inv.setItem(49, makeItem(Material.BARRIER, "§c✖ Đóng Menu", List.of()));
        holder.actions.put(49, admin::closeInventory);

        admin.openInventory(inv);
        admin.playSound(admin.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.2f);
    }

    public void openPlayerControl(Player admin, Player target) {
        if (!target.isOnline()) {
            admin.sendMessage(plugin.prefix() + "§cNgười chơi đã thoát game.");
            open(admin);
            return;
        }
        PlayerData data = plugin.getDataManager().get(target);
        if (data == null) return;

        AdminHolder holder = new AdminHolder(admin.getUniqueId());
        Inventory inv = Bukkit.createInventory(holder, 54, "§c⚙ QUẢN LÝ: §f" + target.getName());
        holder.inventory = inv;
        fillBorder(inv);

        inv.setItem(4, makeItem(Material.PLAYER_HEAD, "§6§l👤 " + target.getName(), List.of(
                "§7Cảnh giới: " + data.getStage().getFullDisplay(data.getRank()),
                "§7Môn phái: " + (data.hasClass() ? data.getClassType().getColoredName() : "§cChưa chọn"),
                "§7Tư chất: " + data.getTuChatColored() + " §8| §a×" + String.format("%.2f", data.calculateCultivationSpeedMultiplier()),
                "§7Linh Căn: " + (data.hasLinhCan() ? LinhCanGrade.fromCount(data.getLinhCan().size()).getColoredName() : "§7Chưa"),
                "§7Chủng Tộc: " + (data.hasToc() ? data.getToc().getColoredName() : "§7Chưa"),
                "§7Linh Khí: §e" + data.getLinhKhi() + "§7/§e" + data.getMaxLinhKhi(),
                "§7Linh Thạch: §6" + data.getTien()
        )));

        // Row 2: Cảnh giới & Tài nguyên
        inv.setItem(10, makeItem(Material.EXPERIENCE_BOTTLE, "§a⚡ Max Linh Khí Ngay",
                List.of("§7Đầy 100% LK & sẵn sàng đột phá.")));
        holder.actions.put(10, () -> { admin.performCommand("ttadmin maxlk " + target.getName()); openPlayerControl(admin, target); });

        inv.setItem(11, makeItem(Material.LIGHTNING_ROD, "§e⚡ Ép Đột Phá Thành Công",
                List.of("§7Thăng ngay 1 tầng/cảnh giới cho người chơi.")));
        holder.actions.put(11, () -> { admin.performCommand("ttadmin dotpha " + target.getName()); openPlayerControl(admin, target); });

        inv.setItem(12, makeItem(Material.NETHER_STAR, "§b↑ Lên 1 Đại Cảnh Giới",
                List.of("§7Nhảy thẳng lên đại cảnh giới kế tiếp.")));
        holder.actions.put(12, () -> {
            CultivationStage next = data.getStage().nextStage();
            if (next != null) {
                data.setStage(next);
                data.setRank(1);
                data.setLinhKhi(0);
                plugin.getCombatListener().updatePlayerStats(target, data);
                plugin.getFlightListener().updateFlight(target, data);
                plugin.getSkillItemManager().refreshMergedWeapon(target, data);
                admin.sendMessage(plugin.prefix() + "§aĐã nâng " + target.getName() + " lên " + next.getFullDisplay(1));
            }
            openPlayerControl(admin, target);
        });

        inv.setItem(13, makeItem(Material.GOLDEN_APPLE, "§a❤ Hồi Phục Đầy Máu",
                List.of("§7Hồi 100% HP ngay lập tức.")));
        holder.actions.put(13, () -> { admin.performCommand("ttadmin heal " + target.getName()); openPlayerControl(admin, target); });

        inv.setItem(14, makeItem(Material.GOLD_INGOT, "§6+100,000 Linh Thạch",
                List.of("§7Tặng 100,000 Linh Thạch.")));
        holder.actions.put(14, () -> { admin.performCommand("ttadmin give tien " + target.getName() + " 100000"); openPlayerControl(admin, target); });

        inv.setItem(15, makeItem(Material.NAME_TAG, "§d✦ Phát Đột Phá Lệnh",
                List.of("§7Phát Token Đột Phá theo cảnh giới hiện tại.")));
        holder.actions.put(15, () -> { admin.performCommand("ttadmin dotpha_token " + target.getName()); openPlayerControl(admin, target); });

        inv.setItem(16, makeItem(Material.AMETHYST_SHARD, "§d✦ Phát Đá Bảo Hộ Cường Hóa",
                List.of("§7Phát 5x Đá Bảo Hộ chống vỡ đồ khi cường hóa.")));
        holder.actions.put(16, () -> {
            for (int i = 0; i < 5; i++) target.getInventory().addItem(plugin.getPhaBaoEnhanceManager().createProtectionStone());
            admin.sendMessage(plugin.prefix() + "§aĐã phát 5x Đá Bảo Hộ cho " + target.getName());
            openPlayerControl(admin, target);
        });

        // Row 3: Tư chất, Linh Căn, Tộc, Thảo Dược
        inv.setItem(19, makeItem(Material.DIAMOND, "§6★ Set Tư Chất Vạn Cổ (100/100)",
                List.of("§7Đặt Tư Chất tối đa 100/100 (x2.1 tốc tu).")));
        holder.actions.put(19, () -> {
            data.setTuChat(100);
            admin.sendMessage(plugin.prefix() + "§aĐã đặt Tư Chất của " + target.getName() + " = §e100/100§a.");
            openPlayerControl(admin, target);
        });

        inv.setItem(20, makeItem(Material.AMETHYST_CLUSTER, "§6✦ Set Thiên Linh Căn (1 Căn)",
                List.of("§7Đặt phẩm chất Linh Căn cao nhất cho player.")));
        holder.actions.put(20, () -> { admin.performCommand("ttadmin set linhcan " + target.getName() + " thien"); openPlayerControl(admin, target); });

        inv.setItem(21, makeItem(Material.DRAGON_BREATH, "§6🐉 Set Chủng Tộc: Long Tộc",
                List.of("§7Chuyển tộc sang Long Tộc siêu hiếm.")));
        holder.actions.put(21, () -> {
            data.setToc(TocType.LONG_TOC);
            data.setTocRevealed(true);
            plugin.getTocManager().revealToc(target, data);
            admin.sendMessage(plugin.prefix() + "§aĐã đặt tộc Long Tộc cho " + target.getName());
            openPlayerControl(admin, target);
        });

        inv.setItem(22, makeItem(Material.WHEAT_SEEDS, "§a☘ Phát Bộ Hạt Giống Linh Thảo",
                List.of("§7Phát 5x hạt giống các loại cây trồng được.")));
        holder.actions.put(22, () -> {
            for (var h : plugin.getHerbManager().getHerbs()) {
                if (h.plantable()) {
                    var seed = plugin.getHerbManager().createSeed(h, 5);
                    if (seed != null) target.getInventory().addItem(seed);
                }
            }
            admin.sendMessage(plugin.prefix() + "§aĐã phát bộ hạt giống Linh Chủng cho " + target.getName());
            openPlayerControl(admin, target);
        });

        // Row 4 (28-33): Phát Pháp Bảo theo từng bậc thật sự!
        PhaBaoTier[] tiers = PhaBaoTier.values();
        Material[] pbIcons = {
                Material.STONE_SWORD, Material.IRON_SWORD, Material.DIAMOND_SWORD,
                Material.GOLDEN_AXE, Material.NETHERITE_SWORD, Material.NETHER_STAR
        };
        for (int i = 0; i < tiers.length; i++) {
            PhaBaoTier t = tiers[i];
            int slot = 28 + i;
            inv.setItem(slot, makeItem(pbIcons[i], t.getColoredName() + " §7(Phát Pháp Bảo)", List.of(
                    "§7Phẩm giai: " + t.getColoredName(),
                    "§7ATK: §cx" + String.format("%.2f", t.getAtkMult()) + " §8| §7Uy lực: §ex" + String.format("%.2f", t.getAbilityPowerMult()),
                    "",
                    "§e▶ Click để phát 1 Pháp Bảo bậc này!"
            )));
            holder.actions.put(slot, () -> {
                List<PhaBaoType> pool = Arrays.stream(PhaBaoType.values())
                        .filter(tp -> tp.getMinTier().ordinal() <= t.ordinal()).toList();
                PhaBaoType chosen = pool.get(new Random().nextInt(pool.size()));
                ItemStack pb = plugin.getPhaBaoManager().createPhaBao(chosen, t);
                target.getInventory().addItem(pb);
                admin.sendMessage(plugin.prefix() + "§aĐã phát " + t.getColoredName() + " §f" + chosen.getDisplayName() + " §acho " + target.getName());
                openPlayerControl(admin, target);
            });
        }

        inv.setItem(45, makeItem(Material.ARROW, "§a◀ Quay Lại Danh Sách", List.of()));
        holder.actions.put(45, () -> open(admin));

        inv.setItem(49, makeItem(Material.BARRIER, "§c✖ Đóng Menu", List.of()));
        holder.actions.put(49, admin::closeInventory);

        inv.setItem(53, makeItem(Material.LAVA_BUCKET, "§c☠ Reset Nhân Vật Này",
                List.of("§cXóa sạch dữ liệu tu luyện của " + target.getName() + "!")));
        holder.actions.put(53, () -> { admin.performCommand("ttadmin reset " + target.getName() + " confirm"); open(admin); });

        admin.openInventory(inv);
        admin.playSound(admin.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.2f);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof AdminHolder holder)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player admin) || !holder.viewer.equals(admin.getUniqueId())) return;
        Runnable action = holder.actions.get(event.getRawSlot());
        if (action != null) action.run();
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof AdminHolder) event.setCancelled(true);
    }

    private void fillBorder(Inventory inv) {
        ItemStack pane = makeItem(Material.GRAY_STAINED_GLASS_PANE, "§0", List.of());
        for (int i = 0; i < inv.getSize(); i++) {
            if (i < 9 || i >= inv.getSize() - 9 || i % 9 == 0 || i % 9 == 8) inv.setItem(i, pane);
        }
    }

    private ItemStack makeItem(Material mat, String name, List<String> lore) {
        ItemStack stack = new ItemStack(mat);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (lore != null && !lore.isEmpty()) meta.setLore(lore);
            meta.addItemFlags(ItemFlag.values());
            stack.setItemMeta(meta);
        }
        return stack;
    }
}
