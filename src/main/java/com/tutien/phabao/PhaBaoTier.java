package com.tutien.phabao;

import com.tutien.data.CultivationStage;

/**
 * Cấp độ Pháp Bảo - 6 bậc rõ ràng với uy lực, thời gian hiệu lực, phạm vi & cảnh giới tương thích thật sự:
 *   DIA_PHAM < HA_PHAM < TRUNG_PHAM < THUONG_PHAM < DE_PHAM < TIEN_PHAM
 */
public enum PhaBaoTier {

    DIA_PHAM   ("Địa Phẩm",    "§8", "○",
                1.05, 1.02, 1.02, 55_000L, 1,
                1.00, 0.85, 0.65, 0.0, 0),

    HA_PHAM    ("Hạ Phẩm",     "§7", "◎",
                1.15, 1.08, 1.08, 42_000L, 1,
                1.30, 1.00, 0.85, 0.5, 1),

    TRUNG_PHAM ("Trung Phẩm",  "§a", "◈",
                1.35, 1.20, 1.20, 30_000L, 2,
                1.75, 1.25, 1.05, 1.5, 2),

    THUONG_PHAM("Thượng Phẩm", "§6", "◉",
                1.65, 1.40, 1.40, 20_000L, 3,
                2.35, 1.55, 1.35, 2.5, 4),

    DE_PHAM    ("Đế Phẩm",     "§c", "☆",
                2.10, 1.65, 1.65, 12_000L, 4,
                3.20, 1.95, 1.70, 4.0, 5),

    TIEN_PHAM  ("Tiên Phẩm",   "§b§l", "★",
                2.70, 2.00, 2.00, 7_000L,  5,
                4.50, 2.50, 2.20, 5.5, 15);

    private final String displayName;
    private final String color;
    private final String icon;
    private final double atkMult;
    private final double defMult;
    private final double hpMult;
    private final long   abilityCooldown;
    private final int    glowRings;
    private final double abilityPowerMult;
    private final double durationMult;
    private final double utilityMult;
    private final double radiusBonus;
    private final int    minStageOrdinal;

    PhaBaoTier(String dn, String c, String icon, double atk, double def, double hp, long cd, int rings,
               double powerMult, double durMult, double utilMult, double rBonus, int minStage) {
        this.displayName = dn; this.color = c; this.icon = icon;
        this.atkMult = atk; this.defMult = def; this.hpMult = hp;
        this.abilityCooldown = cd; this.glowRings = rings;
        this.abilityPowerMult = powerMult;
        this.durationMult = durMult;
        this.utilityMult = utilMult;
        this.radiusBonus = rBonus;
        this.minStageOrdinal = minStage;
    }

    public String getColoredName()      { return color + icon + " " + displayName; }
    public String getDisplayName()      { return displayName; }
    public String getColor()            { return color; }
    public String getIcon()             { return icon; }
    public double getAtkMult()          { return atkMult; }
    public double getDefMult()          { return defMult; }
    public double getHpMult()           { return hpMult; }
    public long   getAbilityCooldown()  { return abilityCooldown; }
    public int    getGlowRings()        { return glowRings; }
    public double getAbilityPowerMult() { return abilityPowerMult; }
    public double getDurationMult()     { return durationMult; }
    public double getUtilityMult()      { return utilityMult; }
    public double getRadiusBonus()      { return radiusBonus; }
    public int    getMinStageOrdinal()  { return minStageOrdinal; }

    public CultivationStage getMinStage() {
        CultivationStage[] all = CultivationStage.values();
        return all[Math.max(0, Math.min(minStageOrdinal, all.length - 1))];
    }
}
