package net.jackcooper.shapeShifterCurseAddon.client;

import com.zigythebird.playeranimcore.animation.Animation;
import com.zigythebird.playeranimcore.animation.AnimationController;

/**
 * PAL 2 的剪辑句柄：把 zigythebird 类型收在这里，避免主驱动类与 GeckoLib 的同名 Animation/AnimationController 冲突。
 */
public final class SscClip {
    private final AnimationController clip;
    private int lastTick;

    private SscClip(AnimationController clip) {
        this.clip = clip;
        this.lastTick = (int) clip.getAnimationTicks();
    }

    public static SscClip of(Object animation) {
        return animation instanceof AnimationController controller ? new SscClip(controller) : null;
    }

    public boolean unfinished() {
        int now = (int) clip.getAnimationTicks();
        var holder = clip.getCurrentAnimation();
        var animation = holder == null ? null : holder.animation();
        boolean infinite = animation != null && animation.loopType() == Animation.LoopType.LOOP;
        float end = animation == null ? 0f : animation.length();
        boolean playing = clip.isActive() && now >= lastTick && (infinite || now < end);
        lastTick = now;
        return playing;
    }
}
