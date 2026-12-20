package aesh.kai;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

import net.minecraft.util.FormattedCharSequence;
import com.mojang.blaze3d.platform.InputConstants;

public class UniposeFabric implements ModInitializer {

	@Override
	public void onInitialize() {

		Unipose.init();

		ScreenEvents.BEFORE_INIT.register(((_, screen, _, _) -> {

			// Checks if a key should be allowed to be pressed.
			// I.E. whether we want vanilla logic to dictate the key press
			ScreenKeyboardEvents.allowKeyPress(screen).register((s, keyEvent) -> {
				if(!isComposing) return !(isTrigger(keyEvent) && startComposing(s));
				return handleKeyEvent(keyEvent, s);
			});

			ScreenKeyboardEvents.allowCharType(screen).register((_, characterEvent) -> {
				if(!isComposing || target == null) return true;

				final int c = characterEvent.codepoint();
				final boolean isHexDigit = Character.digit(c, 16) != -1;
				final int hexDigits = target.getCursorPosition() - startPos - 1;

				if(isHexDigit && hexDigits < MAX_UNICODE_HEX_DIGITS)
					target.insertText(Character.toString(Character.toLowerCase(c)));

				return false;
			});

			ScreenMouseEvents.beforeMouseClick(screen).register((_, mouseButtonEvent) -> {
				if(!isComposing || target == null) return;

				if(
						mouseButtonEvent.button() == InputConstants.MOUSE_BUTTON_RIGHT ||
						mouseButtonEvent.button() == InputConstants.MOUSE_BUTTON_LEFT ||
						mouseButtonEvent.button() == InputConstants.MOUSE_BUTTON_MIDDLE) {
					reset(); // keep literal string
				}
			});
		}));
	}
}