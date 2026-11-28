package de.pr77pr77.clickguard.client.screens;

import com.mojang.blaze3d.platform.NativeImage;
import de.pr77pr77.clickguard.client.ClickGuardClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ItemFilterSelectScreen extends AbstractContainerScreen<ItemFilterMenu> {
    private static final Identifier INVENTORY_BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");

    Screen parent;
    int backgroundColor = getPixelColor(INVENTORY_BACKGROUND, 169, 18);

    public ItemFilterSelectScreen(Player player, List<ItemStack> items, Screen parent) {
        super(new ItemFilterMenu(items, player.getInventory()), player.getInventory(), Component.translatable("clickguard.filter.item.selection"),
                176, Math.min(items.size() / 9 + 1, 6) * 18 + 17 + 96);
        this.parent = parent;

    }

    @Override
    public void onClose() {
        ClickGuardClient.configManager.save();
        minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    @Override
    protected void slotClicked(@Nullable SlotWidget slotWidget, int slotId, int buttonNum, @NonNull ContainerInput containerInput) {
        if (minecraft.player != null) {
            menu.clicked(slotId, buttonNum, containerInput, minecraft.player);
        }
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int x = (width - imageWidth) / 2;
        int yTop = (height - imageHeight) / 2;
        graphics.blit(GuiPipeline.TEXTURED, INVENTORY_BACKGROUND, x, yTop, 0.0F, 0.0F, imageWidth, menu.getRows() * 18 + 17, 256, 256);
        graphics.fill(x + menu.lastSlot.x + 17, yTop + (menu.getRows() - 1) * 18 + 17,
                x + 169, yTop + menu.getRows() * 18 + 17, backgroundColor);
        graphics.blit(GuiPipeline.TEXTURED, INVENTORY_BACKGROUND, x, yTop + menu.getRows() * 18 + 17, 0.0F, 126.0F, imageWidth, 96, 256, 256);
    }


    @Override
    protected void updateSlotWidgets() {
        List<SlotWidget> widgets = new ArrayList<>();

        for (Slot slot : this.menu.slots) {
            widgets.add(new SlotWidget(slot, minecraft, imageWidth, leftPos, topPos, new TooltipProvider(minecraft)));
        }

        this.setSlotWidgets(widgets);
    }

    protected static class TooltipProvider extends SlotWidget.TooltipProvider.WithDefaultFilledSlot {
        private final Minecraft minecraft;

        protected TooltipProvider(Minecraft minecraft) {
            super(minecraft);
            this.minecraft = minecraft;
        }

        @Override
        public @NonNull Tooltip forFilledSlot(@NonNull Slot slot, @NonNull ItemStack itemStack) {
            if (!(slot instanceof ItemFilterMenu.ItemFilterSlot)) {
                return super.forFilledSlot(slot, itemStack);
            }
            List<Component> tooltip = Screen.getTooltipFromItem(minecraft, itemStack);
            tooltip.add((itemStack.getComponentsPatch().split().added().isEmpty() && itemStack.getMaxStackSize() <= 1) ?
                    Component.translatable("clickguard.filter.item.clickDelete") :
                    Component.translatable("clickguard.filter.item.clickActions"));
            return Tooltip.createForItem(tooltip, itemStack);
        }

        @Override
        public @Nullable Tooltip forEmptySlot(@NonNull Slot slot) {
            if (slot instanceof ItemFilterMenu.ItemFilterSlot) {
                return Tooltip.create(Component.translatable("clickguard.filter.item.putHere"));
            }
            return super.forEmptySlot(slot);
        }

        @Override
        public @Nullable Tooltip forSlot(@NonNull Slot slot) {
            return super.forSlot(slot);
        }
    }

    public int getPixelColor(Identifier textureLocation, int x, int y) {
        Optional<Resource> texture = minecraft.getResourceManager().getResource(textureLocation);

        if (texture.isPresent()) {
            try (InputStream stream = texture.get().open();
                 NativeImage image = NativeImage.read(stream)) {

                return image.getPixel(x, y);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return 0x00000000; // Fallback: transparent
    }
}
