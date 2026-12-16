package aesh.kai;

import aesh.kai.mixin.SignAccessor;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

import net.minecraft.util.FormattedCharSequence;
import com.mojang.blaze3d.platform.InputConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Unipose implements ModInitializer {
	public static final String MOD_ID = "unipose";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// 8 for parity, even though 0x10FFFF is the biggest value
	public static final int MAX_UNICODE_HEX_DIGITS = 8;

	private static boolean isComposing = false;
	private static EditBox target = null;
	private static int startPos = -1;

	@Override
	public void onInitialize() {

		ScreenEvents.BEFORE_INIT.register(((_, screen, _, _) -> {
			reset();

			if(screen instanceof AbstractSignEditScreen) {
				registerSign(screen);
				return;
			}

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

		LOGGER.info("Unipose [ Unicode Composition ] init");
	}

	private static boolean handleKeyEvent(KeyEvent keyEvent, Screen s) {
		if(keyEvent.isEscape() || (keyEvent.hasControlDown() && keyEvent.key() == InputConstants.KEY_BACKSPACE)) {
			stopComposing();
			return false;
		}

		// confirmation = enter
		if(keyEvent.isConfirmation() || keyEvent.key() == InputConstants.KEY_SPACE) {
			if(target != null) commitHexValue();
			return false;
		}

		if(isTrigger(keyEvent)) {
			if(target != null) commitHexValue();
			startComposing(s);
			return false;
		}

		if(keyEvent.key() == InputConstants.KEY_BACKSPACE) {
			if(target != null)
				deleteChar();
			return false;
		}

		if(keyEvent.isRight()) {
			reset();
			return false;
		}

		if(isNavigationKey(keyEvent)) {
			reset();
			return true;
		}

		if(keyEvent.isCut()) {
			if(target != null) {
				String hex = target.getValue().substring(startPos + 1, target.getCursorPosition());
				Minecraft.getInstance().keyboardHandler.setClipboard(parseForSign(hex));
				// Not sign, but parseForSign is more inclusive to illegal values.
			}
			stopComposing();
			return false;
		}

		if(keyEvent.isCopy()) {
			if(target != null) {
				String hex = target.getValue().substring(startPos + 1, target.getCursorPosition());
				Minecraft.getInstance().keyboardHandler.setClipboard(parseForSign(hex));
			}
			return false;
		}

		if(keyEvent.isPaste()) {
			if(target != null) commitHexValue();
			return true;
		}

		if(keyEvent.isSelectAll()) {
			reset();
			return true;
		}

		return false;
	}

	private static boolean startComposing(Screen screen) {
		if(!(screen.getFocused() instanceof EditBox editBox)) return false;

		target = editBox;
		isComposing = true;
		editBox.insertText("u");
		startPos = editBox.getCursorPosition() - 1;

		editBox.addFormatter((s, firstChar) -> {
			if(!isComposing) return FormattedCharSequence.forward(s, Style.EMPTY);

			final int start = Math.clamp(startPos - firstChar, 0, s.length());
			final int end = Math.clamp(target.getCursorPosition() - firstChar, 0, s.length());

			final String textBefore = s.substring(0, start);
			final String hexCode = s.substring(start, end);
			final String textAfter = s.substring(end);

			return Component.literal(textBefore)
					.append(Component.literal(hexCode).withStyle(ChatFormatting.UNDERLINE))
					.append(Component.literal(textAfter))
					.getVisualOrderText();
		});

		return true;
	}

	private static void stopComposing() {
		if(target != null) target.deleteCharsToPos(startPos);
		reset();
	}

	private static void commitHexValue() {
		if(target == null) {
			reset();
			return;
		}

		final String out = parse(target.getValue().substring(startPos + 1, target.getCursorPosition()));
		target.deleteCharsToPos(startPos);
		target.insertText(out);
		reset();
	}

	private static boolean isValidHex(int c) {
		return c > 0x1F && c != 0x7F && c != 0xA7;
	}

	private static String parse(String hex) {
		try {
			final int codepoint = Integer.parseInt(hex, 16);

			if(Character.isValidCodePoint(codepoint) && isValidHex(codepoint))
				return new String(Character.toChars(codepoint));
		} catch(NumberFormatException _) {}
		return "�"; // U+FFFD, or REPLACEMENT CHARACTER
	}

	private static String parseForSign(String hex) {
		try {
			final int codepoint = Integer.parseInt(hex, 16);

			if(Character.isValidCodePoint(codepoint))
				return new String(Character.toChars(codepoint));
		} catch(NumberFormatException _) {}
		return "�"; // U+FFFD, or REPLACEMENT CHARACTER
	}

	private static void deleteChar() {
		if(target.getCursorPosition() == startPos + 1) {
			stopComposing();
			return;
		}

		target.deleteCharsToPos(target.getCursorPosition() - 1);
	}

	private static boolean isTrigger(KeyEvent keyEvent) {
		return keyEvent.key() == InputConstants.KEY_U
				&& keyEvent.hasControlDown()
				&& keyEvent.hasShiftDown();
	}

	private static void reset() {
		isComposing = false;
		target = null;
		startPos = -1;
	}

	/* SIGN STUFFS */

	private static boolean isSignComposing = false;
	private static final StringBuilder signBuffer = new StringBuilder();
	private static int signStart = -1;

	private static void registerSign(Screen screen) {
		ScreenKeyboardEvents.allowKeyPress(screen).register(Unipose::handleSignKeyEvent);

		ScreenMouseEvents.beforeMouseClick(screen).register((s, mouseButtonEvent) -> {
			if(!isSignComposing) return;

			if(
					mouseButtonEvent.button() == InputConstants.MOUSE_BUTTON_RIGHT ||
					mouseButtonEvent.button() == InputConstants.MOUSE_BUTTON_LEFT ||
					mouseButtonEvent.button() == InputConstants.MOUSE_BUTTON_MIDDLE) {
				commitSignHexLiteral(((SignAccessor) s).aesh$getSignField());
				resetSignState();
			}
		});

		ScreenKeyboardEvents.allowCharType(screen).register((s, characterEvent) -> {
			if(!isSignComposing) return true;

			final boolean isHexDigit = Character.digit(characterEvent.codepoint(), 16) != -1;
			if(isHexDigit && signBuffer.length() < MAX_UNICODE_HEX_DIGITS) signBuffer.append(Character.toString(Character.toLowerCase(characterEvent.codepoint())));
			setSignPreview(((SignAccessor) s).aesh$getSignField(), previewText());

			LOGGER.info(signBuffer.toString());

			return false;
		});

		ScreenEvents.afterForeground(screen).register((s, dc, _, _, _) -> {
			if(!isSignComposing) return;
			final Font font = Minecraft.getInstance().font;
			final int x = s.width / 2 - font.width(s.getTitle()) / 2;
			final String text = "u" + signBuffer.toString().toLowerCase();
			dc.text(font, text, x, 50, 0xFF_FFFFFF);
		});
	}

	private static boolean handleSignKeyEvent(Screen s, KeyEvent keyEvent) {
		final TextFieldHelper field = ((SignAccessor) s).aesh$getSignField();

		if(!isSignComposing) {
			if(!isTrigger(keyEvent)) return true;
			startSignComposing(field);
			return false;
		}

		if(isTrigger(keyEvent)) {
			resetSignState();
			startSignComposing(field);
			return false;
		}

		if(keyEvent.isEscape() || (keyEvent.hasControlDown() && keyEvent.key() == InputConstants.KEY_BACKSPACE)) {
			setSignPreview(field, "");
			resetSignState();
			return false;
		}

		if(keyEvent.isConfirmation() || keyEvent.key() == InputConstants.KEY_SPACE) {
			resetSignState();
			return false;
		}

		if(keyEvent.key() == InputConstants.KEY_BACKSPACE) {
			if(signBuffer.isEmpty()) {
				setSignPreview(field, "");
				resetSignState();
				return false;
			}
			signBuffer.setLength(signBuffer.length() - 1);
			setSignPreview(field, previewText());
			return false;
		}

		if(keyEvent.isRight()) {
			resetSignState();
			return false;
		}

		if(isNavigationKey(keyEvent)) {
			resetSignState();
			return true;
		}

		if(keyEvent.isCut()) {
			Minecraft.getInstance().keyboardHandler.setClipboard(parseForSign(signBuffer.toString()));
			setSignPreview(field, "");
			resetSignState();
			return false;
		}

		if(keyEvent.isCopy()) {
			Minecraft.getInstance().keyboardHandler.setClipboard(parseForSign(signBuffer.toString()));
			return false;
		}

		if(keyEvent.isPaste() || keyEvent.isSelectAll()) {
			resetSignState();
			return true;
		}

		return false;
	}

	private static void startSignComposing(TextFieldHelper field) {
		resetSignState();

		signStart = field.getCursorPos();
		field.insertText("u");
		if(field.getCursorPos() == signStart) return; // Can't insert new character

		isSignComposing = true;
	}

	private static boolean isNavigationKey(KeyEvent keyEvent) {
		return switch(keyEvent.key()) {
			case InputConstants.KEY_LEFT,
					InputConstants.KEY_UP,
					InputConstants.KEY_DOWN,
					InputConstants.KEY_DELETE,
					InputConstants.KEY_HOME,
					InputConstants.KEY_END -> true;
			default -> false;
		};
	}

	private static void resetSignState() {
		isSignComposing = false;
		signBuffer.setLength(0);
	}

	private static void setSignPreview(TextFieldHelper field, String shown) {
		try {
			if(field.getCursorPos() > signStart) {
				field.setSelectionRange(signStart, field.getCursorPos());
			}
			field.insertText(shown);
		} catch(Exception _) {}
	}

	private static void commitSignHexLiteral(TextFieldHelper field) {
		setSignPreview(field, "u" + signBuffer);
		resetSignState();
	}

	private static String previewText() {
		return signBuffer.isEmpty() ? "u" : parseForSign(signBuffer.toString());
	}

	@SuppressWarnings("unused")
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}