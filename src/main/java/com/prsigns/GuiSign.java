package com.prsigns;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GuiSign extends GuiScreen {
    private static final ResourceLocation BACKGROUND =
            new ResourceLocation(PRSigns.MODID, "textures/gui/editor.png");

    private final TileSign sign;
    private final BlockSign block;
    private GuiTextField field;
    private String text;
    private int font, color, logo, left, top;

    public GuiSign(TileSign sign) {
        this.sign = sign;
        this.block = (BlockSign) sign.getBlockType();
        text = sign.text;
        font = sign.font;
        color = sign.color >= 0 ? sign.color : block.area != null ? block.area[4] : 0;
        logo = sign.logo;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        left = (width - 256) / 2;
        top = (height - 220) / 2;
        buttonList.clear();
        buttonList.add(new GuiButton(1, left + 10, top + 40, 20, 20, "<"));
        buttonList.add(new GuiButton(2, left + 130, top + 40, 20, 20, ">"));
        buttonList.add(new GuiButton(3, left + 10, top + 74, 20, 20, "<"));
        buttonList.add(new GuiButton(4, left + 130, top + 74, 20, 20, ">"));
        buttonList.add(new GuiButton(0, left + 58, top + 180, 140, 20, "Done"));
        if (Editable.logo(block.getSignName()) != null) {
            buttonList.add(new GuiButton(5, left + 58, top + 110, 140, 20, "Change logo"));
        }
        field = new GuiTextField(fontRendererObj, left + 58, top + 146, 140, 20);
        field.setMaxStringLength(TileSign.MAX_LENGTH);
        field.setText(text);
        field.setFocused(true);
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        int fonts = Fonts.NAMES.length, colors = SignColors.RGB.length;
        if (button.id == 1) font = (font + fonts - 1) % fonts;
        if (button.id == 2) font = (font + 1) % fonts;
        if (button.id == 3) color = (color + colors - 1) % colors;
        if (button.id == 4) color = (color + 1) % colors;
        if (button.id == 5) logo = 1 - logo;
        if (button.id == 0) {
            PRSigns.network.sendToServer(
                    new EditMessage(sign.xCoord, sign.yCoord, sign.zCoord, field.getText(), font, color, logo));
            mc.displayGuiScreen(null);
        }
    }

    @Override
    protected void keyTyped(char c, int key) {
        if (key == Keyboard.KEY_ESCAPE) mc.displayGuiScreen(null); // cancel
        else if (key == Keyboard.KEY_RETURN) actionPerformed((GuiButton) buttonList.get(4));
        else field.textboxKeyTyped(c, key);
    }

    @Override
    protected void mouseClicked(int x, int y, int button) {
        super.mouseClicked(x, y, button);
        field.mouseClicked(x, y, button);
    }

    @Override
    public void updateScreen() {
        field.updateCursorCounter();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        GL11.glColor4f(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(BACKGROUND);
        drawTexturedModalRect(left, top, 0, 0, 256, 256);

        // live preview in the black window
        GL11.glPushMatrix();
        GL11.glTranslatef(left + 166, top + 36, 0);
        GL11.glScalef(67 / 256F, 67 / 256F, 1);
        mc.getTextureManager().bindTexture(
                new ResourceLocation(PRSigns.MODID, "textures/blocks/" + block.getSignName() + ".png"));
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        func_146110_a(0, 0, 0, 0, 256, 256, 256, 256);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GuideDraw.signLogo(block.getSignName(), logo);
        Editable.draw(block.getSignName(), field.getText(), font, color, 1, 1, 0);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
        GL11.glColor4f(1, 1, 1, 1);

        drawCenteredString(fontRendererObj, "Sign Editor", left + 128, top + 12, 0xFFFFFF);
        drawCenteredString(fontRendererObj, Fonts.NAMES[font], left + 80, top + 46, 0xFFFFFF);
        drawCenteredString(fontRendererObj, SignColors.NAMES[color], left + 80, top + 80, 0xFFFFFF);
        drawCenteredString(fontRendererObj, "Number / text", left + 128, top + 132, 0xAAAAAA);
        field.drawTextBox();
        super.drawScreen(mouseX, mouseY, partialTicks);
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
