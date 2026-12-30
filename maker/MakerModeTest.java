// SPDX-License-Identifier: GPL-3.0-or-later
package org.yuzu.yuzu_emu.activities;
import static org.yuzu.yuzu_emu.activities.MakerMode.Mode.*;
public class MakerModeTest {
    public static void main(String[] args) {
        String id = "01009B90006DC000";
        assert MakerMode.eligible(id,2,0);
        assert !MakerMode.eligible(id,0,1);
        assert !MakerMode.eligible(id,0,0);
        assert !MakerMode.eligible(null,1,0);
        assert !MakerMode.eligible("01009B90006DC001",1,0);
        assert MakerMode.play(.067f,.93f);
        assert !MakerMode.play(.5f,.5f);
        assert !MakerMode.play(.06f,.79f);
        assert !MakerMode.play(.995f,.92f);
        assert MakerMode.next(FULL,false)==EDIT;
        assert MakerMode.next(EDIT,false)==TEST;
        assert MakerMode.next(TEST,false)==EDIT;
        for (MakerMode.Mode m : MakerMode.Mode.values()) assert MakerMode.next(m,true)==FULL;
        MakerMode.Tap tap = new MakerMode.Tap();
        assert !tap.active();
        tap.begin(40, 60, 5);
        assert tap.update(43, 64, 1);
        assert !tap.update(44, 64, 1);
        assert !tap.update(40, 60, 1);
        tap.begin(0, 0, 8);
        assert !tap.update(0, 0, 2);
        assert !tap.update(0, 0, 1);
        tap.begin(0, 0, 8);
        tap.cancel();
        assert !tap.active();
        assert MakerMode.play(.025f, .875f);
        assert MakerMode.play(.112f, .985f);
        assert !MakerMode.play(.113f, .9f);
        assert !MakerMode.play(.05f, .99f);
        assert MakerMode.LEFT + MakerMode.SIZE < 1;
        assert MakerMode.TOP + MakerMode.SIZE < 1;
        assert MakerMode.SIZE > 0;
        System.out.println("Display and gesture checks passed");
    }
}
