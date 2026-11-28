package io.github.orarange.selfmadefly;

/**
 * 飛行のオン・オフと、「飛んでよい」の印（mayfly）をこの mod が付けたかどうかを覚えておく。
 * Minecraft のクラスは使わない（テストしやすいように、決めることだけをここに書く）。
 */
public final class FlightState {
    /** 毎 tick、ゲームの「飛んでよい」の印をどうするか */
    public enum Action {
        /** 何もしない */
        NONE,
        /** 印を付ける（サバイバルでもスペース2回で飛べるようになる） */
        GRANT,
        /** 印を外して、飛ぶのをやめる */
        REVOKE
    }

    /** キーで切り替える。はじめはオフ（ゲームを閉じると忘れる） */
    private boolean enabled;
    /** 今ついている「飛んでよい」の印が、この mod の付けたものか */
    private boolean granted;

    public boolean enabled() {
        return enabled;
    }

    public boolean granted() {
        return granted;
    }

    /** オン・オフを切り替えて、切り替えたあとの値を返す */
    public boolean toggle() {
        enabled = !enabled;
        return enabled;
    }

    /** ワールドから出たとき。プレイヤーが作り直されるので、付けた印のことは忘れる */
    public void reset() {
        granted = false;
    }

    /**
     * 毎 tick 呼ぶ。
     *
     * @param creativeOrSpectator クリエイティブかスペクテイターか（そのときはサーバーが印を決めるので、さわらない）
     * @param mayFly              今「飛んでよい」の印がついているか
     */
    public Action tick(boolean creativeOrSpectator, boolean mayFly) {
        if (creativeOrSpectator) {
            granted = false;
            return Action.NONE;
        }
        if (enabled) {
            // サーバーが印を外して送り直してきたとき（ゲームモードの切り替えなど）も、付け直す
            if (!mayFly) {
                granted = true;
                return Action.GRANT;
            }
            return Action.NONE;
        }
        if (granted) {
            granted = false;
            return Action.REVOKE;
        }
        return Action.NONE;
    }

    /**
     * サーバーに送る「地面にいる」の値。
     * 飛行がオン（この mod が「飛んでよい」の印を付けている）のあいだは、空中でもずっと「地面にいる」にする。
     * サーバーは飛んでいることを知らないので、空中にいたぶんを「落ちた高さ」として数え、
     * 次に「地面にいる」を受け取ったときに落下のダメージにする。飛んでいるあいだだけ「地面にいる」にすると、
     * 落ちている途中で飛び始めたとき（スペース2回）に、それまで落ちた高さのダメージを受けてしまうため、
     * オンのあいだは落ちている途中も含めて数えさせない。オフのときは、本当の値をそのまま送る。
     */
    public boolean reportedOnGround(boolean actualOnGround) {
        return actualOnGround || granted;
    }
}
