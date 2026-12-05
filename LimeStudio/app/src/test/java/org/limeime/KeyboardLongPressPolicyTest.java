package org.limeime;

import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.limeime.keyboard.KeyboardLongPressPolicy;

public class KeyboardLongPressPolicyTest {

    @Test
    public void keyboardIconLongPressOpensSystemImePicker() {
        assertEquals(KeyboardLongPressPolicy.ACTION_SYSTEM_IME_PICKER,
                KeyboardLongPressPolicy.actionFor(KeyboardLongPressPolicy.KEY_DONE_LONGPRESS));
    }

    @Test
    public void spaceLongPressOpensLimeMenu() {
        assertEquals(KeyboardLongPressPolicy.ACTION_LIME_MENU,
                KeyboardLongPressPolicy.actionFor(KeyboardLongPressPolicy.KEY_SPACE_LONGPRESS));
    }

    @Test
    public void otherKeysAreNotHandled() {
        assertEquals(KeyboardLongPressPolicy.ACTION_NONE, KeyboardLongPressPolicy.actionFor(32));
        assertEquals(KeyboardLongPressPolicy.ACTION_NONE, KeyboardLongPressPolicy.actionFor(-3));
    }

    @Test
    public void longPressCodesMatchKeyboardView() {
        assertEquals(-100, KeyboardLongPressPolicy.KEY_DONE_LONGPRESS);
        assertEquals(-102, KeyboardLongPressPolicy.KEY_SPACE_LONGPRESS);
    }
}
