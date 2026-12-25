package com.prsigns;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/** A highway guide sign. Sizes are in REM (1 REM = 1 block, 64 px on the sign). */
public class GuideData {
    public static final int PX = 64, TAB = 38, MAX_ITEMS = 32, MAX_TEXT = 40;
    public static final int TEXT = 0, SIGN = 1, ARROW = 2, BANNER = 3, PRICE = 4, ICON = 5;
    /** How far above and below the panel things may be dragged. */
    public static final int ABOVE = 64, BELOW = 48;
    public static final String[] BACKGROUNDS = {"Green", "White", "Yellow", "Blue", "Red", "LED Black"};

    public static class Entry {
        public int kind, variant; // variant: arrow direction, banner type, price box or icon
        public String sign = "", text = "";
        public int x, y, size = 24, font = 3, color = -1;
        public int stretch = 100, spacing = 100, weight, logo;
    }

    public int width = 4, height = 2, depth = 1, background;
    public String exit = "";
    public boolean exitLeft;
    public int tabExtra, tabHeight = TAB;
    public final List<Entry> entries = new ArrayList<Entry>();

    /** White or black, whichever reads on this background. */
    public int ink() {
        return background == 1 || background == 2 ? 0 : 1;
    }

    static int variants(int kind) {
        return kind == ARROW ? 12 : kind == BANNER ? Banners.TEXT.length : kind == PRICE ? 3 : kind == ICON ? 2 : 1;
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(v, hi));
    }

    private static String cut(String s) {
        return s.substring(0, Math.min(s.length(), MAX_TEXT));
    }

    public NBTTagCompound write() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("w", width);
        tag.setInteger("h", height);
        tag.setInteger("d", depth);
        tag.setInteger("bg", background);
        tag.setString("exit", exit);
        tag.setBoolean("exitLeft", exitLeft);
        tag.setInteger("tabExtra", tabExtra);
        tag.setInteger("tabHeight", tabHeight);
        NBTTagList list = new NBTTagList();
        for (Entry e : entries) {
            NBTTagCompound t = new NBTTagCompound();
            t.setInteger("kind", e.kind);
            t.setInteger("variant", e.variant);
            t.setString("sign", e.sign);
            t.setString("text", e.text);
            t.setInteger("x", e.x);
            t.setInteger("y", e.y);
            t.setInteger("size", e.size);
            t.setInteger("font", e.font);
            t.setInteger("color", e.color);
            t.setInteger("stretch", e.stretch);
            t.setInteger("spacing", e.spacing);
            t.setInteger("weight", e.weight);
            t.setInteger("logo", e.logo);
            list.appendTag(t);
        }
        tag.setTag("entries", list);
        return tag;
    }

    /** Reads and clamps, so data from a client cannot go out of range. */
    public void read(NBTTagCompound tag) {
        entries.clear();
        if (tag == null || !tag.hasKey("w")) return;
        width = clamp(tag.getInteger("w"), 2, 12);
        height = clamp(tag.getInteger("h"), 1, 6);
        depth = clamp(tag.getInteger("d"), 1, 4);
        background = clamp(tag.getInteger("bg"), 0, BACKGROUNDS.length - 1);
        exit = cut(tag.getString("exit"));
        exitLeft = tag.getBoolean("exitLeft");
        tabExtra = clamp(tag.getInteger("tabExtra"), 0, 256);
        tabHeight = tag.hasKey("tabHeight") ? clamp(tag.getInteger("tabHeight"), 26, 70) : TAB;
        NBTTagList list = tag.getTagList("entries", 10);
        for (int i = 0; i < Math.min(list.tagCount(), MAX_ITEMS); i++) {
            NBTTagCompound t = list.getCompoundTagAt(i);
            Entry e = new Entry();
            String sign = t.getString("sign");
            e.sign = Arrays.asList(SignList.NAMES).contains(sign) ? sign : "";
            e.kind = t.hasKey("kind") ? clamp(t.getInteger("kind"), 0, ICON) : e.sign.isEmpty() ? TEXT : SIGN;
            if (e.kind == SIGN && e.sign.isEmpty()) continue;
            e.variant = clamp(t.getInteger("variant"), 0, variants(e.kind) - 1);
            e.text = cut(t.getString("text"));
            e.x = clamp(t.getInteger("x"), 0, width * PX);
            e.y = clamp(t.getInteger("y"), -ABOVE, height * PX + BELOW);
            e.size = clamp(t.getInteger("size"), 8, 256);
            e.font = clamp(t.getInteger("font"), 0, Fonts.NAMES.length - 1);
            e.color = clamp(t.getInteger("color"), -1, SignColors.RGB.length - 1);
            e.stretch = t.hasKey("stretch") ? clamp(t.getInteger("stretch"), 50, 200) : 100;
            e.spacing = t.hasKey("spacing") ? clamp(t.getInteger("spacing"), 0, 300) : 100;
            e.weight = clamp(t.getInteger("weight"), 0, 4);
            e.logo = clamp(t.getInteger("logo"), 0, 1);
            entries.add(e);
        }
    }
}
