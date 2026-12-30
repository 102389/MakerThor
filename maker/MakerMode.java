// SPDX-License-Identifier: GPL-3.0-or-later
package org.yuzu.yuzu_emu.activities;

final class MakerMode {
    enum Mode { FULL, EDIT, TEST }
    static final String TITLE = "01009B90006DC000";
    static final float LEFT = .157f, TOP = .185f, SIZE = .66f;
    static final int HOLD_MS = 650;

    static Mode next(Mode mode, boolean reset) {
        if (reset) return Mode.FULL;
        return mode == Mode.EDIT ? Mode.TEST : Mode.EDIT;
    }

    static boolean play(float x, float y) {
        return x >= .025f && x <= .112f && y >= .875f && y <= .985f;
    }

    static boolean eligible(String title, int gameDisplay, int panelDisplay) {
        return TITLE.equalsIgnoreCase(title) && gameDisplay > 0 && panelDisplay == 0;
    }

    // One instance per screen. Losing a second finger must never turn a pinch into a tap.
    static final class Tap {
        private float x, y, limit;
        private boolean active;

        void begin(float x, float y, int slop) {
            this.x = x;
            this.y = y;
            limit = (float) slop * slop;
            active = true;
        }

        boolean active() { return active; }
        void cancel() { active = false; }

        boolean update(float px, float py, int count) {
            float dx = px - x, dy = py - y;
            active = active && count == 1 && dx * dx + dy * dy <= limit;
            return active;
        }
    }
}
