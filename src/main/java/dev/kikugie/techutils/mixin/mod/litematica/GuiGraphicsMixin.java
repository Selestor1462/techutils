package dev.kikugie.techutils.mixin.mod.litematica;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphics.class)
public class GuiGraphicsMixin {
	private static final Identifier DISABLED_SLOT = Identifier.fromNamespaceAndPath("minecraft", "container/crafter/disabled_slot");
	
	@Inject(method = "renderItem(Lnet/minecraft/world/item/ItemStack;II)V", at = @At("HEAD"), cancellable = true)
	private void hideCrafterDummyItem(ItemStack stack, int x, int y, CallbackInfo ci) {
		if (!stack.isEmpty() && stack.is(net.minecraft.world.item.Items.GRAY_STAINED_GLASS_PANE)) {
			Component name = stack.get(DataComponents.CUSTOM_NAME);
			if (name != null) {
				String nameStr = name.getString();
				if (nameStr.contains("Locked Slot Dummy")) {
					((GuiGraphics) (Object) this).blitSprite(RenderPipelines.GUI_TEXTURED, DISABLED_SLOT, x - 1, y - 1, 18, 18);
					ci.cancel();
				} else if (nameStr.contains("Orange Slot Dummy") || nameStr.contains("Purple Slot Dummy")) {
					// Hides the dummy visually so the slot appears completely empty (Air),
					// while Litematica evaluates the state for the highlight color.
					ci.cancel();
				}
			}
		}
	}

	@Inject(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", at = @At("HEAD"), cancellable = true)
	private void hideCrafterDummyCount(Font font, ItemStack stack, int x, int y, String text, CallbackInfo ci) {
		if (!stack.isEmpty()) {
			Component name = stack.get(DataComponents.CUSTOM_NAME);
			if (name != null && name.getString().contains("Dummy")) {
				ci.cancel();
			}
		}
	}
}