package com.prsigns;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

/** Guide sign editor: drag signs and text around the panel. */
public class GuiGuide extends GuiScreen {
    private static final ResourceLocation BACKGROUND = new ResourceLocation("prsigns", "textures/gui/editor.png");
    private static final int CELL = 26;

    private final TileGuide tile; // null = editing the held item
    private final GuideData data = new GuideData();
    private GuideData.Entry selected;
    private GuiTextField text, exit;
    private boolean picking, adding, dragging, style;
    private float scale, originX, originY;

    public GuiGuide(TileGuide tile, GuideData source) {
        this.tile = tile;
        data.read(source.write());
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        int x = (width - 320) / 2, y = height - 90;
        add(0, x, y, 70, "+ Text");
        add(1, x + 74, y, 80, "+ Add...");
        add(2, x + 158, y, 58, "Delete");
        add(3, x + 220, y, 48, "Size -");
        add(4, x + 272, y, 48, "Size +");
        add(5, x, y + 22, 20, "<");
        add(6, x + 138, y + 22, 20, ">");
        add(7, x + 162, y + 22, 20, "<");
        add(8, x + 300, y + 22, 20, ">");
        add(15, x + 272, y + 44, 48, "Side");
        String[] sizes = {"W-", "W+", "H-", "H+", "D-", "D+"};
        for (int i = 0; i < 6; i++) add(9 + i, x + i * 38, y + 66, 36, sizes[i]);
        add(16, x + 236, y + 66, 84, "Done");
        add(17, x + 220, y - 22, 100, "Style / Exit...");
        add(33, x + 46, y - 22, 70, "");
        add(34, x + 118, y - 22, 100, "Price Tag Editor");
        String[] more = {"Width -", "Width +", "Weight -", "Weight +", "Space -", "Space +",
                "Tab W -", "Tab W +", "Tab H -", "Tab H +"};
        for (int i = 0; i < 4; i++) add(20 + i, x + i * 81, y, 77, more[i]);
        for (int i = 4; i < 6; i++) add(20 + i, x + (i - 4) * 81, y + 22, 77, more[i]);
        for (int i = 6; i < 10; i++) add(20 + i, x + (i - 6) * 81, y + 44, 77, more[i]);
        add(31, x, y + 66, 112, "< Variant");
        add(32, x + 116, y + 66, 112, "Variant >");
        add(25 + 10, x + 162, y + 22, 154, "Logo 1 / 2");
        showPage();
        text = new GuiTextField(fontRendererObj, x + 30, y + 45, 140, 18);
        text.setMaxStringLength(GuideData.MAX_TEXT);
        exit = new GuiTextField(fontRendererObj, x + 200, y + 45, 68, 18);
        exit.setMaxStringLength(12);
        exit.setText(data.exit);
        select(selected);
    }

    /** Buttons 17 and 16 are on both pages; 20 and up are the style page. */
    private void showPage() {
        for (Object o : buttonList) {
            GuiButton b = (GuiButton) o;
            if (b.id != 16 && b.id != 17 && b.id != 33 && b.id != 34) b.visible = (b.id >= 20) == style;
            if (b.id == 17) b.displayString = style ? "< Back" : "Style / Exit...";
        }
    }

    @SuppressWarnings("unchecked")
    private void add(int id, int x, int y, int w, String label) {
        buttonList.add(new GuiButton(id, x, y, w, 20, label));
    }

    private void select(GuideData.Entry e) {
        selected = e;
        text.setText(e == null ? "" : e.text);
    }

    private GuideData.Entry addEntry(int kind, String sign) {
        if (data.entries.size() >= GuideData.MAX_ITEMS) return null;
        GuideData.Entry e = new GuideData.Entry();
        e.kind = kind;
        e.sign = sign;
        e.x = data.width * GuideData.PX / 2;
        e.y = data.height * GuideData.PX / 2;
        if (kind == GuideData.SIGN) e.size = 56;
        if (kind == GuideData.ARROW) e.size = 36;
        if (kind == GuideData.ICON) e.size = 28;
        if (kind == GuideData.TEXT) e.text = "Ponce";
        if (kind == GuideData.PRICE) e.text = "$1.75";
        if (kind == GuideData.BANNER) {
            e.text = Banners.TEXT[0];
            e.y = -14;
        }
        data.entries.add(e);
        select(e);
        return e;
    }

    private void variant(int step) {
        GuideData.Entry e = selected;
        if (e == null) return;
        int count = GuideData.variants(e.kind);
        e.variant = (e.variant + step + count) % count;
        if (e.kind == GuideData.BANNER) {
            e.text = Banners.TEXT[e.variant];
            e.color = -1;
            e.stretch = 100;
            select(e);
        }
    }

    private void background() {
        int old = data.ink();
        data.background = (data.background + 1) % GuideData.BACKGROUNDS.length;
        // flip white and black lettering so it stays readable
        for (GuideData.Entry e : data.entries) {
            if ((e.kind == GuideData.TEXT || e.kind == GuideData.ARROW) && e.color == old) e.color = data.ink();
        }
    }

    @Override
    protected void actionPerformed(GuiButton b) {
        GuideData.Entry e = selected;
        int fonts = Fonts.NAMES.length, colors = SignColors.RGB.length;
        switch (b.id) {
            case 0: addEntry(GuideData.TEXT, ""); break;
            case 1: adding = true; break;
            case 35: if (e != null) e.logo = 1 - e.logo; break;
            case 31: variant(-1); break;
            case 32: variant(1); break;
            case 33: background(); break;
            case 34:
                // edit the selected price tag, or make a new one
                if (e == null || e.kind != GuideData.PRICE) addEntry(GuideData.PRICE, "");
                style = false;
                showPage();
                text.setFocused(true);
                break;
            case 2: data.entries.remove(e); select(null); break;
            case 3: if (e != null) e.size = Math.max(8, e.size - 4); break;
            case 4: if (e != null) e.size = Math.min(256, e.size + 4); break;
            case 5: if (e != null) e.font = (e.font + fonts - 1) % fonts; break;
            case 6: if (e != null) e.font = (e.font + 1) % fonts; break;
            case 7: if (e != null) e.color = e.color <= 0 ? colors - 1 : e.color - 1; break;
            case 8: if (e != null) e.color = (e.color + 1) % colors; break;
            case 9: resize(-1, 0, 0); break;
            case 10: resize(1, 0, 0); break;
            case 11: resize(0, -1, 0); break;
            case 12: resize(0, 1, 0); break;
            case 13: resize(0, 0, -1); break;
            case 14: resize(0, 0, 1); break;
            case 15: data.exitLeft = !data.exitLeft; break;
            case 17: style = !style; showPage(); break;
            case 20: if (e != null) e.stretch = Math.max(50, e.stretch - 10); break;
            case 21: if (e != null) e.stretch = Math.min(200, e.stretch + 10); break;
            case 22: if (e != null) e.weight = Math.max(0, e.weight - 1); break;
            case 23: if (e != null) e.weight = Math.min(4, e.weight + 1); break;
            case 24: if (e != null) e.spacing = Math.max(0, e.spacing - 20); break;
            case 25: if (e != null) e.spacing = Math.min(300, e.spacing + 20); break;
            case 26: data.tabExtra = Math.max(0, data.tabExtra - 16); break;
            case 27: data.tabExtra = Math.min(256, data.tabExtra + 16); break;
            case 28: data.tabHeight = Math.max(26, data.tabHeight - 4); break;
            case 29: data.tabHeight = Math.min(70, data.tabHeight + 4); break;
            case 16:
                PRSigns.network.sendToServer(new GuideMessage(tile, data));
                mc.displayGuiScreen(null);
                break;
        }
    }

    private void resize(int w, int h, int d) {
        data.width += w;
        data.height += h;
        data.depth += d;
        // reading it back clamps the sizes and keeps every entry on the panel
        int index = data.entries.indexOf(selected);
        data.read(data.write());
        select(index < 0 ? null : data.entries.get(index));
    }

    @Override
    protected void keyTyped(char c, int key) {
        if (key == Keyboard.KEY_ESCAPE) {
            if (picking || adding) picking = adding = false;
            else mc.displayGuiScreen(null);
            return;
        }
        if (picking || adding) return;
        if (style) return;
        if (text.textboxKeyTyped(c, key) && selected != null) selected.text = text.getText();
        if (exit.textboxKeyTyped(c, key)) data.exit = exit.getText();
    }

    private int columns() {
        return (width - 20) / CELL;
    }

    private static final String[] MENU = {"Route sign / mod sign", "Arrow", "Banner", "Price tag", "Logo / symbol"};

    @Override
    protected void mouseClicked(int mx, int my, int button) {
        if (adding) {
            int i = (my - 40) / 24;
            if (my >= 40 && i < MENU.length && Math.abs(mx - width / 2) <= 90) {
                adding = false;
                if (i == 0) picking = true;
                else addEntry(i + 1, "");
            }
            return;
        }
        if (picking) {
            int col = (mx - 10) / CELL, row = (my - 24) / CELL, i = row * columns() + col;
            if (mx >= 10 && my >= 24 && col < columns() && i < SignList.NAMES.length) {
                picking = false;
                addEntry(GuideData.SIGN, SignList.NAMES[i]);
            }
            return;
        }
        // fields first, so a button can still give one the focus
        if (!style) {
            text.mouseClicked(mx, my, button);
            exit.mouseClicked(mx, my, button);
        }
        super.mouseClicked(mx, my, button);
        if (picking || adding) return;
        if (my >= height - 114) return;

        float px = (mx - originX) / scale, py = (my - originY) / scale;
        for (int i = data.entries.size() - 1; i >= 0; i--) {
            GuideData.Entry e = data.entries.get(i);
            float[] size = GuideDraw.bounds(data, e);
            if (Math.abs(px - e.x) <= Math.max(size[0], 16) / 2 && Math.abs(py - e.y) <= size[1] / 2 + 2) {
                select(e);
                dragging = true;
                return;
            }
        }
        select(null);
    }

    @Override
    protected void mouseClickMove(int mx, int my, int button, long time) {
        if (!dragging || selected == null) return;
        selected.x = Math.max(0, Math.min((int) ((mx - originX) / scale), data.width * GuideData.PX));
        selected.y = Math.max(-GuideData.ABOVE,
                Math.min((int) ((my - originY) / scale), data.height * GuideData.PX + GuideData.BELOW));
    }

    @Override
    protected void mouseMovedOrUp(int mx, int my, int button) {
        super.mouseMovedOrUp(mx, my, button);
        if (button >= 0) dragging = false;
    }

    @Override
    public void updateScreen() {
        text.updateCursorCounter();
        exit.updateCursorCounter();
    }

    @Override
    public void drawScreen(int mx, int my, float partialTicks) {
        drawDefaultBackground();
        GL11.glColor4f(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(BACKGROUND);
        // the dark body of the menu texture, stretched over the screen
        func_152125_a(0, 0, 12, 130, 230, 80, width, height, 256, 256);

        if (picking) {
            drawCenteredString(fontRendererObj, "Pick a sign (Esc to go back)", width / 2, 8, 0xFFFFFF);
            for (int i = 0; i < SignList.NAMES.length; i++) {
                GL11.glColor4f(1, 1, 1, 1);
                GL11.glEnable(GL11.GL_BLEND);
                mc.getTextureManager().bindTexture(
                        new ResourceLocation("prsigns", "textures/blocks/" + SignList.NAMES[i] + ".png"));
                func_146110_a(10 + i % columns() * CELL, 24 + i / columns() * CELL, 0, 0, 24, 24, 24, 24);
            }
            return;
        }

        if (adding) {
            drawCenteredString(fontRendererObj, "Add to the sign (Esc to go back)", width / 2, 20, 0xFFFFFF);
            for (int i = 0; i < MENU.length; i++) {
                drawRect(width / 2 - 90, 40 + i * 24, width / 2 + 90, 60 + i * 24, 0xFF555555);
                drawCenteredString(fontRendererObj, MENU[i], width / 2, 46 + i * 24, 0xFFFFFF);
            }
            return;
        }

        int w = data.width * GuideData.PX, h = data.height * GuideData.PX + GuideData.ABOVE + GuideData.BELOW;
        int room = height - 130;
        scale = Math.min((width - 20F) / w, room / (float) h);
        originX = (width - w * scale) / 2;
        originY = 16 + (room - h * scale) / 2 + GuideData.ABOVE * scale;
        GL11.glPushMatrix();
        GL11.glTranslatef(originX, originY, 0);
        GL11.glScalef(scale, scale, 1);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GuideDraw.draw(data);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
        GL11.glColor4f(1, 1, 1, 1);

        int x = (width - 320) / 2, y = height - 90;
        drawCenteredString(fontRendererObj, "Guide Sign: width " + data.width + ", height " + data.height
                + ", depth " + data.depth + " REM", width / 2, 4, 0xFFFFFF);
        GuideData.Entry e = selected;
        if (e != null) {
            drawString(fontRendererObj, "Size " + e.size, x, y - 20, 0xFFFF55);
        }
        if (style) {
            String info = e == null ? "Select text or a sign to style it"
                    : "Width " + e.stretch + "%  Weight " + e.weight + "  Space " + e.spacing + "%";
            drawString(fontRendererObj, info, x, y - 10, 0xFFFFFF);
        } else {
        String font = e == null ? "Font" : Fonts.NAMES[e.font];
        String color = e == null ? "Color" : e.color < 0 ? "Default" : SignColors.NAMES[e.color];
        if (e != null && e.kind == GuideData.PRICE) color = GuideDraw.LED_NAMES[e.color < 0 || e.color > 3 ? 0 : e.color];
        drawCenteredString(fontRendererObj, font, x + 79, y + 28, 0xFFFFFF);
        drawCenteredString(fontRendererObj, color, x + 241, y + 28, 0xFFFFFF);
        drawString(fontRendererObj, e != null && e.kind == GuideData.SIGN ? "No." : e != null && e.kind == GuideData.PRICE ? "Price" : "Text", x, y + 50, 0xAAAAAA);
        drawString(fontRendererObj, "Exit", x + 176, y + 50, 0xAAAAAA);
        text.drawTextBox();
            exit.drawTextBox();
        }
        ((GuiButton) buttonById(33)).displayString = GuideData.BACKGROUNDS[data.background];
        ((GuiButton) buttonById(35)).displayString = "Logo " + (e == null ? 1 : e.logo + 1);
        super.drawScreen(mx, my, partialTicks);
    }

    private Object buttonById(int id) {
        for (Object o : buttonList) {
            if (((GuiButton) o).id == id) return o;
        }
        return null;
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
