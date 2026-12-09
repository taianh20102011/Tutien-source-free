package com.tutien.gui;

import com.tutien.TuTienPlugin;
import com.tutien.data.ClassType;
import com.tutien.data.CultivationStage;
import com.tutien.data.DaoPath;
import com.tutien.data.PlayerData;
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
 * Menu tổng hợp trực quan trong game (/tutien hoặc /tutien menu),
 * giúp người chơi thao tác toàn bộ tính năng mà không cần nhớ lệnh.
 */
public final class TuTienMainMenuGUI implements Listener {

    private final TuTienPlugin plugin;

    public TuTienMainMenuGUI(TuTienPlugin plugin) {
        this.plugin = plugin;
    }

    public static final class MainHolder implements InventoryHolder {
        private final UUID viewer;
        private final Map<Integer, Runnable> actions = new HashMap<>();
        private Inventory inventory;

        public MainHolder(UUID viewer) {
            this.viewer = viewer;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    public void open(Player player) {
        PlayerData data = plugin.getDataManager().get(player);
        if (data == null) return;

        MainHolder holder = new MainHolder(player.getUniqueId());
        Inventory inv = Bukkit.createInventory(holder, 54, "§0✦ MENU TU TIÊN TỔNG HỢP ✦");
        holder.inventory = inv;
        fillBorder(inv);

        // Slot 4: Hồ sơ đạo hữu
        inv.setItem(4, buildProfileItem(player, data));

        // Row 2 (10-16): Tu luyện & Đột phá & Tông môn & Động phủ
        boolean meditating = data.isMeditating();
        inv.setItem(10, makeItem(meditating ? Material.BEACON : Material.SOUL_CAMPFIRE,
                (meditating ? "§a✦ Thiền Định: ĐANG NGỒI" : "§9✦ Thiền Định Tĩnh Tọa"),
                List.of(
                        "§7Tốc độ tu luyện hiện tại: §a×" + String.format("%.2f", data.calculateCultivationSpeedMultiplier()),
                        "§7Tư chất: " + data.getTuChatColored(),
                        "",
                        meditating ? "§c▶ Click để đứng dậy" : "§e▶ Click để bắt đầu Thiền Định"
                )));
        holder.actions.put(10, () -> { player.closeInventory(); player.performCommand("thiendinh"); });

        long missingLk = Math.max(0L, data.getMaxLinhKhi() - data.getLinhKhi());
        String btTitle = data.isPendingDotPha()
                ? "§e⚡ GỌI THIÊN KIẾP ĐỘT PHÁ!"
                : (missingLk == 0 ? "§d☯ VƯỢT TÂM MA / ĐỘT PHÁ" : "§7☯ Đột Phá Cảnh Giới");
        inv.setItem(11, makeItem(missingLk == 0 ? Material.NETHER_STAR : Material.AMETHYST_SHARD, btTitle, List.of(
                "§7Cảnh giới: " + data.getStage().getFullDisplay(data.getRank()),
                missingLk == 0 ? "§a✔ Linh Khí đã đầy 100%!" : "§7Còn thiếu: §e" + fmt(missingLk) + " LK",
                "",
                data.isPendingDotPha() ? "§e▶ Click để Độ Kiếp (/dotpha)" : "§e▶ Click để Vượt Tâm Ma (/vuottamma)"
        )));
        holder.actions.put(11, () -> {
            player.closeInventory();
            player.performCommand(data.isPendingDotPha() ? "dotpha" : "vuottamma");
        });

        inv.setItem(12, makeItem(Material.BOOK, "§e📜 Nhiệm Vụ Đột Phá & Hàng Ngày",
                List.of("§7Theo dõi tiến trình nhiệm vụ cảnh giới.", "", "§e▶ Click để mở GUI Nhiệm Vụ")));
        holder.actions.put(12, () -> { player.closeInventory(); player.performCommand("quest gui"); });

        inv.setItem(13, makeItem(Material.CHEST, "§6🎒 Túi Trữ Vật Tu Tiên",
                List.of("§7Kho đồ bảo lưu an toàn vĩnh viễn.", "", "§e▶ Click để mở Túi Trữ Vật")));
        holder.actions.put(13, () -> { player.closeInventory(); player.performCommand("tuitutien"); });

        inv.setItem(14, makeItem(Material.BONE, "§d🐾 Linh Thú Đồng Hành",
                List.of("§7Triệu hồi, bồi dưỡng & ra lệnh chiến đấu.", "", "§e▶ Click để mở GUI Linh Thú")));
        holder.actions.put(14, () -> { player.closeInventory(); player.performCommand("trieuthu"); });

        inv.setItem(15, makeItem(Material.WHITE_BANNER, "§e🏯 Tông Môn & Lãnh Địa",
                List.of("§7Xem thông tin Tông Môn, kho quỹ,", "§7đánh dấu phạm vi Claim & liên minh.", "", "§e▶ Click để mở GUI Tông Môn")));
        holder.actions.put(15, () -> { player.closeInventory(); player.performCommand("tongmon gui"); });

        inv.setItem(16, makeItem(Material.FLOWER_POT, "§a⛰ Động Phủ Tiên Gia",
                List.of("§7Dịch chuyển vào Động Thiên Phúc Địa", "§7trồng tiên dược & tu luyện x1.8.", "", "§e▶ Click để vào Động Phủ")));
        holder.actions.put(16, () -> { player.closeInventory(); player.performCommand("dongphu vao"); });

        // Row 3 (19-25): Môn phái, Đạo, Công pháp, Kỹ năng, Hào quang
        inv.setItem(19, makeItem(Material.DIAMOND_SWORD,
                data.hasClass() ? "§c⚔ Môn Phái: " + data.getClassType().getColoredName() : "§a⚔ Chọn Môn Phái (Class)",
                List.of(
                        data.hasClass() ? "§7Click để nhận lại vũ khí kỹ năng & xem chiêu." : "§7Chọn 1 trong 8 Đại Môn Phái để bắt đầu!",
                        "",
                        data.hasClass() ? "§e▶ Click để nhận Vũ Khí Kỹ Năng" : "§e▶ Click để mở Bảng Chọn Môn Phái"
                )));
        holder.actions.put(19, () -> {
            if (!data.hasClass()) openClassMenu(player);
            else { player.closeInventory(); player.performCommand("tutien items"); }
        });

        inv.setItem(20, makeItem(Material.ENCHANTED_BOOK,
                data.hasDaoPath() ? "§b☯ Đạo Hướng: " + data.getDaoPath().getColoredName() : "§b☯ Chọn Đạo Hướng",
                List.of(
                        data.hasDaoPath() ? "§7" + data.getDaoPath().getDescription() : "§7Chọn con đường tu hành (Chính / Ma / ...).",
                        "",
                        data.hasDaoPath() ? "§8Đã định Đạo Hướng" : "§e▶ Click để chọn Đạo Hướng"
                )));
        holder.actions.put(20, () -> openDaoMenu(player));

        inv.setItem(21, makeItem(Material.BOOKSHELF, "§d📖 Công Pháp Tu Tiên",
                List.of("§7Học, trang bị và xem các bộ Công Pháp.", "", "§e▶ Click để xem danh sách Công Pháp")));
        holder.actions.put(21, () -> { player.closeInventory(); player.performCommand("congphap list"); });

        inv.setItem(22, makeItem(Material.NETHERITE_SCRAP, "§b⚙ Tùy Chỉnh Kỹ Năng & Nội Tại",
                List.of("§7Bật/tắt các hệ thống kỹ năng & xem bị động.", "", "§e▶ Click để mở Bảng Kỹ Năng")));
        holder.actions.put(22, () -> { player.closeInventory(); player.performCommand("kinang"); });

        inv.setItem(23, makeItem(Material.GLOWSTONE_DUST, "§e✨ Vòng Tu Vi (Aura) & Uy Áp",
                List.of(
                        "§7Aura hiện tại: " + (data.isAuraEnabled() ? "§aBẬT" : "§cTẮT"),
                        "§7Chuột trái: Bật/Tắt Vòng Tu Vi",
                        "§7Chuột phải: Bật/Tắt Uy Áp Cảnh Giới"
                )));
        holder.actions.put(23, () -> { player.closeInventory(); player.performCommand("aura"); });

        inv.setItem(24, makeItem(Material.FEATHER, "§b🗡 Ngự Kiếm Phi Hành",
                List.of("§7Đạp kiếm bay lượn trên không trung (Bán Thánh+).", "", "§e▶ Click để Bật / Tắt Ngự Kiếm")));
        holder.actions.put(24, () -> { player.closeInventory(); player.performCommand("ngukiem"); });

        inv.setItem(25, makeItem(Material.BLAZE_POWDER, "§6🔥 Dị Hỏa & ⚡ Thần Lôi",
                List.of("§7Kiểm tra Dị Hỏa & Thần Lôi bản mệnh.", "", "§e▶ Click để kiểm tra Dị Hỏa")));
        holder.actions.put(25, () -> { player.closeInventory(); player.performCommand("dihoa status"); });

        // Row 4 (28-34): Luyện Đan & Chế Tác Pháp Bảo
        inv.setItem(28, makeItem(Material.BREWING_STAND, "§a⚗ Luyện Đan Dược",
                List.of("§7Chế tạo 32 loại Tiên Đan từ thảo dược.", "", "§e▶ Click để mở Lò Luyện Đan")));
        holder.actions.put(28, () -> { player.closeInventory(); player.performCommand("luyen"); });

        inv.setItem(29, makeItem(Material.ANVIL, "§6🔨 Rèn Đúc Pháp Bảo",
                List.of("§7Cầm Pháp Bảo trên tay & rèn lên bậc cao hơn.", "", "§e▶ Click để Rèn Đúc (/renduc)")));
        holder.actions.put(29, () -> { player.closeInventory(); player.performCommand("renduc"); });

        inv.setItem(30, makeItem(Material.SMITHING_TABLE, "§d✧ Cường Hóa Pháp Bảo (+1~+10)",
                List.of("§7Tăng chỉ số & sức mạnh Pháp Bảo đang cầm.", "", "§e▶ Click để mở GUI Cường Hóa")));
        holder.actions.put(30, () -> { player.closeInventory(); player.performCommand("cuonghoa"); });

        inv.setItem(31, makeItem(Material.EMERALD, "§b💎 Khảm Nạm Ngọc Pháp Bảo",
                List.of("§7Khảm ngọc Hỏa, Băng, Lôi vào Pháp Bảo.", "", "§e▶ Click để mở GUI Khảm Nạm")));
        holder.actions.put(31, () -> { player.closeInventory(); player.performCommand("khamnam"); });

        inv.setItem(32, makeItem(Material.END_CRYSTAL, "§5✦ Dung Hợp Pháp Bảo",
                List.of("§7Ghép 2 Pháp Bảo cùng loại để thăng phẩm.", "", "§e▶ Click để mở GUI Dung Hợp")));
        holder.actions.put(32, () -> { player.closeInventory(); player.performCommand("dunghop"); });

        inv.setItem(33, makeItem(Material.AMETHYST_CLUSTER, "§d🔮 Linh Thức Pháp Bảo",
                List.of("§7Khắc ấn kỹ năng hộ thể / phản kích tự động.", "", "§e▶ Click để mở GUI Linh Thức")));
        holder.actions.put(33, () -> { player.closeInventory(); player.performCommand("linhthuc"); });

        inv.setItem(34, makeItem(Material.HEART_OF_THE_SEA, "§b👻 Khí Linh Pháp Bảo",
                List.of("§7Cho Khí Linh ăn vật phẩm thừa để tiến hóa.", "", "§e▶ Click để mở GUI Khí Linh")));
        holder.actions.put(34, () -> { player.closeInventory(); player.performCommand("khilinh"); });

        // Row 5 (37-43): Bách Nghệ, Cơ Duyên, Vườn Thảo Dược, BXH, Cẩm Nang
        inv.setItem(37, makeItem(Material.CRAFTING_TABLE, "§6🌾 Bách Nghệ Tu Tiên",
                List.of("§76 nghề phụ hỗ trợ luyện đan, rèn khí, trồng trọt.", "", "§e▶ Click để mở Bách Nghệ")));
        holder.actions.put(37, () -> { player.closeInventory(); player.performCommand("bachnghe"); });

        inv.setItem(38, makeItem(Material.ENCHANTED_GOLDEN_APPLE, "§e✧ Cơ Duyên & Kim Thủ Chỉ",
                List.of("§7Nhận điểm Hệ Thống & phúc lợi đặc biệt.", "", "§e▶ Click để xem Cơ Duyên")));
        holder.actions.put(38, () -> { player.closeInventory(); player.performCommand("coduyen status"); });

        inv.setItem(39, makeItem(Material.SWEET_BERRIES, "§a✿ Vườn Tiên Thảo",
                List.of("§7Xem danh sách thảo dược & tỉ lệ thu hoạch.", "", "§e▶ Click để xem Thảo Dược (/thao)")));
        holder.actions.put(39, () -> { player.closeInventory(); player.performCommand("thao"); });

        inv.setItem(40, makeItem(Material.GOLD_INGOT, "§6🏆 Bảng Xếp Hạng Tu Vi",
                List.of("§7Xem top cao thủ mạnh nhất máy chủ.", "", "§e▶ Click để xem Top (/tutien top)")));
        holder.actions.put(40, () -> { player.closeInventory(); player.performCommand("tutien top"); });

        inv.setItem(41, makeItem(Material.WRITABLE_BOOK, "§a📖 Cẩm Nang & Tra Cứu Lệnh",
                List.of("§7Đọc hướng dẫn chi tiết & danh sách toàn bộ lệnh.", "", "§e▶ Click để mở Cẩm Nang (/guide)")));
        holder.actions.put(41, () -> {
            player.closeInventory();
            if (plugin.getGuideGUI() != null) plugin.getGuideGUI().open(player);
        });

        inv.setItem(42, makeItem(Material.TOTEM_OF_UNDYING, "§d🧬 Chủng Tộc & Tẩy Luyện",
                List.of("§7Tộc hiện tại: " + (data.hasToc() ? data.getToc().getColoredName() : "§8Chưa có"),
                        "§7Xem thông tin Tộc & Linh Căn.", "", "§e▶ Click để xem /toc")));
        holder.actions.put(42, () -> { player.closeInventory(); player.performCommand("toc"); });

        inv.setItem(43, makeItem(Material.EXPERIENCE_BOTTLE, "§b⟳ Tẩy Luyện Linh Căn & Tư Chất",
                List.of(
                        "§7Chi phí: §e" + plugin.getTienManager().rerollLinhCanCost() + " LT",
                        "§7Cơ hội nhận Thiên Linh Căn & Tư Chất cao hơn!",
                        "",
                        "§e▶ Click để Quay Lại Linh Căn (/tutien reroll)"
                )));
        holder.actions.put(43, () -> { player.closeInventory(); player.performCommand("tutien reroll"); });

        if (player.hasPermission("tutien.admin") || player.isOp()) {
            inv.setItem(45, makeItem(Material.COMMAND_BLOCK, "§c§l⚙ BẢNG QUẢN TRỊ ADMIN",
                    List.of("§7Mở giao diện điều khiển nhanh cho Admin.", "", "§e▶ Click để mở /ttadmin")));
            holder.actions.put(45, () -> {
                player.closeInventory();
                if (plugin.getAdminGUI() != null) plugin.getAdminGUI().open(player);
            });
        }

        inv.setItem(49, makeItem(Material.BARRIER, "§c✖ Đóng Menu", List.of()));
        holder.actions.put(49, player::closeInventory);

        player.openInventory(inv);
        player.playSound(player.getLocation(), Sound.BLOCK_ENDER_CHEST_OPEN, 0.7f, 1.2f);
    }

    public void openClassMenu(Player player) {
        MainHolder holder = new MainHolder(player.getUniqueId());
        Inventory inv = Bukkit.createInventory(holder, 27, "§0⚔ CHỌN MÔN PHÁI TU TIÊN ⚔");
        holder.inventory = inv;
        fillBorder(inv);

        int[] slots = {10, 11, 12, 13, 14, 15, 16, 22};
        ClassType[] classes = ClassType.values();
        Material[] mats = {
                Material.DIAMOND_SWORD, Material.BLAZE_ROD, Material.GOLDEN_APPLE, Material.SPIDER_EYE,
                Material.SHIELD, Material.PHANTOM_MEMBRANE, Material.FEATHER, Material.FIRE_CHARGE
        };
        for (int i = 0; i < classes.length && i < slots.length; i++) {
            ClassType ct = classes[i];
            int slot = slots[i];
            inv.setItem(slot, makeItem(mats[i % mats.length],
                    ct.getColor() + ct.getIcon() + " " + ct.getDisplayName(),
                    List.of(
                            "§7Đặc trưng: §f" + ct.getDescription(),
                            "",
                            "§e▶ Click để bái nhập " + ct.getDisplayName() + "!"
                    )));
            holder.actions.put(slot, () -> {
                player.closeInventory();
                player.performCommand("tutien chon " + ct.name().toLowerCase(Locale.ROOT));
            });
        }
        inv.setItem(18, makeItem(Material.ARROW, "§a◀ Quay Lại Menu", List.of()));
        holder.actions.put(18, () -> open(player));

        player.openInventory(inv);
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.2f);
    }

    public void openDaoMenu(Player player) {
        MainHolder holder = new MainHolder(player.getUniqueId());
        Inventory inv = Bukkit.createInventory(holder, 27, "§0☯ CHỌN ĐẠO HƯỚNG TU CHÂN ☯");
        holder.inventory = inv;
        fillBorder(inv);

        int slot = 10;
        for (DaoPath dao : DaoPath.values()) {
            if (slot == 17) slot = 19;
            if (slot >= 26) break;
            inv.setItem(slot, makeItem(Material.ENCHANTED_BOOK, dao.getColoredName(), List.of(
                    "§7" + dao.getDescription(),
                    "",
                    "§e▶ Click để chọn " + dao.getDisplayName()
            )));
            holder.actions.put(slot, () -> {
                player.closeInventory();
                player.performCommand("tutien dao " + dao.name().toLowerCase(Locale.ROOT));
            });
            slot++;
        }
        inv.setItem(18, makeItem(Material.ARROW, "§a◀ Quay Lại Menu", List.of()));
        holder.actions.put(18, () -> open(player));

        player.openInventory(inv);
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.2f);
    }

    private ItemStack buildProfileItem(Player player, PlayerData data) {
        List<String> lore = new ArrayList<>();
        lore.add("§8─────────────────────────");
        lore.add("§7Cảnh Giới: " + data.getStage().getFullDisplay(data.getRank()));
        lore.add("§7Môn Phái: " + (data.hasClass() ? data.getClassType().getColoredName() : "§cChưa chọn"));
        lore.add("§7Đạo Hướng: " + (data.hasDaoPath() ? data.getDaoPath().getColoredName() : "§8Chưa chọn"));
        lore.add("§7Tư Chất: " + data.getTuChatColored());
        lore.add("§7Tốc Độ Tu Luyện: §a×" + String.format("%.2f", data.calculateCultivationSpeedMultiplier()));
        lore.add("§7Chủng Tộc: " + (data.hasToc() ? data.getToc().getColoredName() : "§8Chưa mở"));
        lore.add("§7Linh Khí: §e" + fmt(data.getLinhKhi()) + " §7/ §e" + fmt(data.getMaxLinhKhi()));
        lore.add("§7Linh Thạch: §6" + fmt(data.getTien()));
        lore.add("§8─────────────────────────");
        lore.add("§e⚔ ATK: §cx" + String.format("%.2f", data.calculateDamageMultiplier())
                + "  §b🛡 DEF: §bx" + String.format("%.2f", data.calculateDefenseMultiplier())
                + "  §a❤ HP: §a" + String.format("%.0f", data.calculateMaxHealth()));
        return makeItem(Material.PLAYER_HEAD, "§6§l✦ HỒ SƠ: §f§l" + player.getName(), lore);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof MainHolder holder)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player) || !holder.viewer.equals(player.getUniqueId())) return;
        Runnable action = holder.actions.get(event.getRawSlot());
        if (action != null) action.run();
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof MainHolder) event.setCancelled(true);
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

    private static String fmt(long num) {
        if (num >= 1_000_000_000_000L) return String.format("%.2fT", num / 1_000_000_000_000.0);
        if (num >= 1_000_000_000L) return String.format("%.2fB", num / 1_000_000_000.0);
        if (num >= 1_000_000L) return String.format("%.2fM", num / 1_000_000.0);
        if (num >= 1_000L) return String.format("%.1fK", num / 1_000.0);
        return String.valueOf(num);
    }
}
