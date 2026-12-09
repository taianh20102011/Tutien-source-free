package com.tutien.tongmon;

import com.tutien.TuTienPlugin;
import com.tutien.data.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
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
 * Giao diện Tông Môn tổng hợp (/tongmon hoặc /tongmon gui):
 * - Chưa có Tông Môn: xem các tông môn đang chiêu mộ (click xin gia nhập), hướng dẫn tạo.
 * - Đã có Tông Môn: xem thông số, kho Linh Thạch (+nạp nhanh), địa bàn (chiếm nhanh, bật/tắt viền, thuê/gia hạn),
 *   liên minh, đơn xin gia nhập, danh sách thành viên.
 */
public final class TongMonGUI implements Listener {

    private final TuTienPlugin plugin;

    public TongMonGUI(TuTienPlugin plugin) {
        this.plugin = plugin;
    }

    public static final class SectHolder implements InventoryHolder {
        private final UUID viewer;
        private final Map<Integer, Runnable> actions = new HashMap<>();
        private Inventory inventory;

        public SectHolder(UUID viewer) {
            this.viewer = viewer;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    public void open(Player player) {
        TongMonManager tmm = plugin.getTongMonManager();
        TongMon tm = tmm.getTongMon(player.getUniqueId());
        if (tm == null) {
            openBrowseMenu(player, tmm);
        } else {
            openSectDashboard(player, tmm, tm);
        }
    }

    private void openBrowseMenu(Player player, TongMonManager tmm) {
        SectHolder holder = new SectHolder(player.getUniqueId());
        Inventory inv = Bukkit.createInventory(holder, 54, "§0✦ TÔNG MÔN GIỚI — CHIÊU MỘ ✦");
        holder.inventory = inv;
        fillBorder(inv);

        long cost = plugin.getConfig().getLong("economy.tong-mon-create-cost", 1000L);
        inv.setItem(4, makeItem(Material.BEACON, "§6§l⛩ KHAI TÔNG LẬP PHÁI", List.of(
                "§7Bạn hiện chưa gia nhập Tông Môn nào.",
                "§7Để lập Tông Môn riêng cần: §e" + cost + " " + plugin.getTienManager().tenTien(),
                "",
                "§eCú pháp: §f/tongmon tao <Tên> <TAG>",
                "§8(Ví dụ: /tongmon tao ThanhVan TV)"
        )));

        List<TongMon> list = new ArrayList<>(tmm.getAllTongMons());
        list.sort((a, b) -> Integer.compare(b.getLevel(), a.getLevel()));

        int[] slots = {
                10,11,12,13,14,15,16,
                19,20,21,22,23,24,25,
                28,29,30,31,32,33,34,
                37,38,39,40,41,42,43
        };
        int idx = 0;
        for (TongMon s : list) {
            if (idx >= slots.length) break;
            int slot = slots[idx++];
            boolean openRecruit = s.isRecruiting();
            OfflinePlayer owner = Bukkit.getOfflinePlayer(s.getOwner());
            String ownerName = owner.getName() != null ? owner.getName() : "Chưa rõ";
            inv.setItem(slot, makeItem(
                    openRecruit ? Material.LIME_BANNER : Material.GRAY_BANNER,
                    s.getColor() + "⛩ [" + s.getTag() + "] " + s.getName() + " §e[Lv." + s.getLevel() + "]",
                    List.of(
                            "§7Môn Chủ: §f" + ownerName,
                            "§7Thành viên: §e" + s.getMemberCount(),
                            "§7Bonus: §a+" + (int)(s.getLkBonus()*100) + "% LK §c+" + (int)(s.getAtkBonus()*100) + "% ATK §b+" + (int)(s.getDefBonus()*100) + "% DEF",
                            "§7Chiêu mộ: " + (openRecruit ? "§aĐANG MỞ" : "§cĐang đóng"),
                            "",
                            openRecruit ? "§e▶ Click để gửi đơn gia nhập!" : "§8Cần lời mời từ Trưởng Lão"
                    )
            ));
            if (openRecruit) {
                holder.actions.put(slot, () -> {
                    player.closeInventory();
                    tmm.applyForRecruitment(player, s.getId());
                });
            }
        }

        if (list.isEmpty()) {
            inv.setItem(22, makeItem(Material.BARRIER, "§7Chưa có Tông Môn nào trên server", List.of("§eHãy trở thành người đầu tiên khai tông lập phái!")));
        }

        inv.setItem(48, makeItem(Material.BOOK, "§e📖 Danh Sách Lệnh Tông Môn", List.of("§7Click để xem hướng dẫn lệnh chat")));
        holder.actions.put(48, () -> { player.closeInventory(); player.performCommand("tongmon help"); });

        inv.setItem(49, makeItem(Material.BARRIER, "§c✖ Đóng Menu", List.of()));
        holder.actions.put(49, player::closeInventory);

        player.openInventory(inv);
        player.playSound(player.getLocation(), Sound.BLOCK_ENDER_CHEST_OPEN, 0.7f, 1.2f);
    }

    private void openSectDashboard(Player player, TongMonManager tmm, TongMon tm) {
        SectHolder holder = new SectHolder(player.getUniqueId());
        Inventory inv = Bukkit.createInventory(holder, 54, "§0⛩ " + tm.getTag() + " — " + tm.getName());
        holder.inventory = inv;
        fillBorder(inv);

        OfflinePlayer owner = Bukkit.getOfflinePlayer(tm.getOwner());
        String ownerName = owner.getName() != null ? owner.getName() : "Chưa rõ";
        TongMon.Rank myRank = tm.getRank(player.getUniqueId());
        var lm = plugin.getTongMonLandManager();
        var land = lm != null ? lm.getLand(tm.getId()) : null;
        boolean showingBorder = lm != null && lm.isShowingBorders(player.getUniqueId());

        // Slot 4: Thông tin Tông Môn
        inv.setItem(4, makeItem(Material.BEACON, tm.getColoredName() + " §e[" + tm.getTag() + "] Lv." + tm.getLevel(), List.of(
                "§7Môn Chủ: §6" + ownerName,
                "§7Chức vụ của bạn: " + myRank.getColored(),
                "§7Thành viên: §e" + tm.getMemberCount() + " người",
                "§7EXP Tông Môn: §b" + tm.getTotalExp(),
                "§7Kho Tông Môn: §e" + tm.getTienKho() + " LT",
                "§8────────────────────────",
                "§a+ " + (int)(tm.getLkBonus()*100) + "% Tốc độ Tu Luyện",
                "§c+ " + (int)(tm.getAtkBonus()*100) + "% Công  §b+" + (int)(tm.getDefBonus()*100) + "% Thủ",
                "§8────────────────────────",
                "§7Thông báo: §f" + (tm.getAnnouncement().isBlank() ? "(Chưa có)" : tm.getAnnouncement())
        )));

        // Row 2: Địa Bàn (Claim) & Bảo Vệ Lãnh Địa
        inv.setItem(19, makeItem(showingBorder ? Material.LIME_STAINED_GLASS : Material.SPYGLASS,
                "§a✦ Đánh Dấu & Xem Viền Phạm Vi: " + (showingBorder ? "§aĐANG BẬT" : "§7ĐANG TẮT"),
                List.of(
                        "§7Hiển thị cột sáng & đường viền hạt xung quanh",
                        "§7vùng bạn đang chọn hoặc Lãnh Địa Tông Môn.",
                        "",
                        "§e▶ Click để bật / tắt viền phạm vi"
                )));
        holder.actions.put(19, () -> {
            if (lm != null) lm.toggleBorderView(player);
            open(player);
        });

        inv.setItem(20, makeItem(Material.GOLDEN_SHOVEL, "§e✦ Đánh Dấu Nhanh Quanh Đây (31×31)",
                List.of(
                        "§7Tự động đặt Pos1 & Pos2 thành hình vuông 31×31",
                        "§7ngay tại vị trí bạn đang đứng và bật viền xem trước.",
                        "",
                        "§e▶ Click để đánh dấu & xem trước viền"
                )));
        holder.actions.put(20, () -> {
            player.closeInventory();
            if (lm != null) lm.selectRadius(player, 15);
        });

        String landDesc = (land == null)
                ? "§cChưa thuê địa bàn"
                : "§aĐã thuê: §e" + land.width() + "×" + land.depth() + " §7(Còn §e"
                    + Math.max(0, (land.expiresAt - System.currentTimeMillis() + 86_399_999L) / 86_400_000L) + " ngày§7)";
        inv.setItem(21, makeItem(Material.GRASS_BLOCK,
                land == null ? "§a✦ Thuê Địa Bàn Tông Môn" : "§6✦ Gia Hạn / Xem Địa Bàn",
                List.of(
                        landDesc,
                        "§7Bảo vệ block, rương & chặn người ngoài xâm nhập.",
                        "",
                        land == null ? "§e▶ Click để Thuê vùng đã đánh dấu" : "§e▶ Click để Gia Hạn địa bàn"
                )));
        holder.actions.put(21, () -> {
            player.closeInventory();
            if (lm == null) return;
            if (land == null) lm.rent(player);
            else lm.renew(player);
        });

        // Row 2 Right: Kho Tông Môn & Liên Minh
        inv.setItem(23, makeItem(Material.GOLD_INGOT, "§6✦ Nạp 1,000 LT vào Kho",
                List.of("§7Kho hiện có: §e" + tm.getTienKho() + " LT", "", "§e▶ Click để nạp 1,000 LT")));
        holder.actions.put(23, () -> {
            tmm.depositKho(player, 1000L);
            open(player);
        });

        inv.setItem(24, makeItem(Material.EMERALD_BLOCK, "§6✦ Nạp 10,000 LT vào Kho",
                List.of("§7Kho hiện có: §e" + tm.getTienKho() + " LT", "", "§e▶ Click để nạp 10,000 LT")));
        holder.actions.put(24, () -> {
            tmm.depositKho(player, 10000L);
            open(player);
        });

        inv.setItem(25, makeItem(Material.SHIELD, "§b✦ Liên Minh & Ngoại Giao",
                List.of("§7Mở giao diện quản lý Tông Môn liên minh,", "§7bật/tắt PvP đồng thuận và quyền qua lại.", "", "§e▶ Click để mở GUI Liên Minh")));
        holder.actions.put(25, () -> {
            player.closeInventory();
            if (plugin.getTongMonAllianceManager() != null) plugin.getTongMonAllianceManager().openGui(player);
        });

        // Row 4: Quản lý chiêu mộ & thành viên
        if (tm.isOwner(player.getUniqueId())) {
            inv.setItem(29, makeItem(tm.isRecruiting() ? Material.LIME_DYE : Material.GRAY_DYE,
                    "§e✦ Chiêu Mộ Công Khai: " + (tm.isRecruiting() ? "§aĐANG MỞ" : "§cĐANG ĐÓNG"),
                    List.of("§7Bật để thông báo toàn server cho người chơi ứng tuyển.", "", "§e▶ Click để Bật / Tắt")));
            holder.actions.put(29, () -> {
                tmm.toggleRecruitment(player);
                open(player);
            });
        }

        if (tm.canManage(player.getUniqueId())) {
            inv.setItem(30, makeItem(Material.PAPER, "§e✦ Xem Đơn Ứng Tuyển",
                    List.of("§7Xem danh sách người chơi xin gia nhập tông môn.", "", "§e▶ Click để kiểm tra đơn")));
            holder.actions.put(30, () -> {
                player.closeInventory();
                tmm.showApplications(player);
            });
        }

        inv.setItem(31, makeItem(Material.PLAYER_HEAD, "§a✦ Danh Sách Thành Viên",
                List.of("§7Xem toàn bộ thành viên & chức vụ trong tông môn.", "", "§e▶ Click để xem chi tiết")));
        holder.actions.put(31, () -> {
            player.closeInventory();
            tmm.showInfo(player);
        });

        inv.setItem(33, makeItem(Material.WRITABLE_BOOK, "§7📖 Trợ Giúp Lệnh Tông Môn",
                List.of("§7Xem tất cả câu lệnh chat của hệ thống Tông Môn.")));
        holder.actions.put(33, () -> {
            player.closeInventory();
            player.performCommand("tongmon help");
        });

        inv.setItem(48, makeItem(Material.NETHER_STAR, "§b◀ Về Menu Tu Tiên", List.of("§7Mở Menu Tổng Hợp /tutien")));
        holder.actions.put(48, () -> {
            player.closeInventory();
            if (plugin.getMainMenuGUI() != null) plugin.getMainMenuGUI().open(player);
        });

        inv.setItem(49, makeItem(Material.BARRIER, "§c✖ Đóng Menu", List.of()));
        holder.actions.put(49, player::closeInventory);

        player.openInventory(inv);
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.2f);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof SectHolder holder)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player) || !holder.viewer.equals(player.getUniqueId())) return;
        Runnable act = holder.actions.get(event.getRawSlot());
        if (act != null) act.run();
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof SectHolder) event.setCancelled(true);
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
