package io.github.orarange.selfmadefly;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.orarange.selfmadefly.FlightState.Action;
import org.junit.jupiter.api.Test;

class FlightStateTest {
    @Test
    void startsOffAndDoesNothing() {
        FlightState s = new FlightState();
        assertFalse(s.enabled());
        assertEquals(Action.NONE, s.tick(false, false));
        assertFalse(s.granted());
    }

    @Test
    void onGrantsInSurvivalThenOffRevokes() {
        FlightState s = new FlightState();
        assertTrue(s.toggle());
        assertEquals(Action.GRANT, s.tick(false, false));
        assertTrue(s.granted());
        // 付いたあとは何もしない
        assertEquals(Action.NONE, s.tick(false, true));

        assertFalse(s.toggle());
        assertEquals(Action.REVOKE, s.tick(false, true));
        assertFalse(s.granted());
        assertEquals(Action.NONE, s.tick(false, false));
    }

    @Test
    void regrantsWhenServerClearsMayFly() {
        FlightState s = new FlightState();
        s.toggle();
        s.tick(false, false);
        // サーバーが Player Abilities を送り直して、印が外れた
        assertEquals(Action.GRANT, s.tick(false, false));
    }

    @Test
    void neverTouchesCreativeOrSpectator() {
        FlightState s = new FlightState();
        s.toggle();
        assertEquals(Action.NONE, s.tick(true, true));
        assertFalse(s.granted());

        // サバイバルで付けてからクリエイティブになったら、印はサーバーのもの。オフにしても外さない
        assertEquals(Action.GRANT, s.tick(false, false));
        assertEquals(Action.NONE, s.tick(true, true));
        s.toggle();
        assertEquals(Action.NONE, s.tick(true, true));
    }

    @Test
    void doesNotRevokeMayFlyItDidNotGrant() {
        FlightState s = new FlightState();
        // サーバーが（プラグインなどで）はじめから飛んでよいにしている
        s.toggle();
        assertEquals(Action.NONE, s.tick(false, true));
        s.toggle();
        assertEquals(Action.NONE, s.tick(false, true));
    }

    @Test
    void resetForgetsGrant() {
        FlightState s = new FlightState();
        s.toggle();
        s.tick(false, false);
        s.reset();
        assertFalse(s.granted());
        assertTrue(s.enabled());
    }

    @Test
    void reportsOnGroundOnlyWhileFlyingWithModGrant() {
        FlightState s = new FlightState();
        // 印を付けていなければ、本当の値のまま
        assertFalse(s.reportedOnGround(false));
        assertTrue(s.reportedOnGround(true));

        s.toggle();
        s.tick(false, false);
        // オンのあいだは、飛んでいても落ちていても「地面にいる」（落ちている途中で飛び始めてもダメージを受けない）
        assertTrue(s.reportedOnGround(false));

        // オフにしたら、本当の値に戻る
        s.toggle();
        s.tick(false, true);
        assertFalse(s.reportedOnGround(false));

        // クリエイティブ（サーバーが飛んでいることを知っている）ではさわらない
        s.toggle();
        s.tick(true, true);
        assertFalse(s.reportedOnGround(false));
    }
}
