package net.jackcooper.shapeShifterCurseAddon.client;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import com.zigythebird.playeranimcore.animation.layered.AnimationStack;
import com.zigythebird.playeranim.accessors.IAnimatedPlayer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.jackcooper.shapeShifterCurseAddon.anomaly.FrozenControl;
import net.jackcooper.shapeShifterCurseAddon.entity.OrcafisEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.model.GeoModel;

/** Pauses playback state as well as the rendered pose. No entity age is rewritten. */
public final class FrozenAnimationDrivers {
    private static final Map<LivingEntity, Timeline> CLOCKS = new WeakHashMap<>();
    private static final Set<LivingEntity> TICKING = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<AnimationStack, StackOwner> STACKS = new WeakHashMap<>();
    private static final Map<AnimatableManager<?>, Double> PLAYHEADS = new WeakHashMap<>();
    private static final Map<AnimationController<?>, WeakReference<LivingEntity>> GEO_OWNERS = new WeakHashMap<>();
    private static final Map<LivingEntity, Set<AnimationController<?>>> GEO_CONTROLLERS = new WeakHashMap<>();
    private static final Map<AnimationController<?>, Boolean> GEO_RESUME = new WeakHashMap<>();
    private FrozenAnimationDrivers() {}
    public static void init() {
        ClientEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof LivingEntity living) observeFreeze(living);
        });
        ClientEntityEvents.ENTITY_UNLOAD.register((entity, world) -> {
            if (entity instanceof LivingEntity living) {
                CLOCKS.remove(living);
                TICKING.remove(living);
            }
            if (entity instanceof IAnimatedPlayer player) STACKS.remove(player.playerAnimLib$getAnimManager());
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Freeze can start and end off screen. The final thaw sample preserves the cumulative offset.
            for (var it = TICKING.iterator(); it.hasNext();) {
                var living = it.next();
                if (living.getWorld() != client.world || living.isRemoved() || !living.isAlive() || living.deathTime > 0) {
                    CLOCKS.remove(living);
                    it.remove();
                    continue;
                }
                if (client.world.getEntityById(living.getId()) != living) {
                    it.remove(); // Render-only previews do not receive world ticks.
                    continue;
                }
                boolean frozen = paused(living);
                Timeline clock = frozen ? CLOCKS.computeIfAbsent(living, ignored -> new Timeline()) : CLOCKS.get(living);
                if (clock != null) sample(living, 0, clock, frozen);
                if (!frozen) it.remove(); // Keep the offset in CLOCKS until death or unload.
            }
        });
    }
    public static void clear() { TICKING.clear(); CLOCKS.clear(); STACKS.clear(); PLAYHEADS.clear(); GEO_OWNERS.clear(); GEO_CONTROLLERS.clear(); GEO_RESUME.clear(); FrozenVanillaAnimations.clear(); }
    public static void observeFreeze(LivingEntity living) {
        if (living.getWorld().isClient && (paused(living) || CLOCKS.containsKey(living))) TICKING.add(living);
    }
    public static boolean paused(LivingEntity entity) {
        // Orcafis drives both animation controllers from its own synchronized action clock.
        return entity != null && !(entity instanceof OrcafisEntity) && entity.deathTime == 0 && FrozenControl.blocked(entity);
    }
    public static void sample(Entity entity, float delta) {
        if (!(entity instanceof LivingEntity living)) return;
        if (!living.isAlive() || living.deathTime > 0) { CLOCKS.remove(living); return; }
        boolean frozen = paused(living);
        Timeline clock = frozen ? CLOCKS.computeIfAbsent(living, ignored -> new Timeline()) : CLOCKS.get(living);
        if (clock != null) sample(living, delta, clock, frozen);
    }
    private static void sample(LivingEntity living, float delta, Timeline clock, boolean frozen) {
        double time = clock.sample(living.age + (double)delta, frozen);
        if (!frozen) return;
        FrozenVanillaAnimations.sample(living, (float)time);
        var controllers = GEO_CONTROLLERS.get(living);
        if (controllers != null) for (var controller : controllers)
            if (controller.getCurrentAnimation() != null && !controller.hasAnimationFinished())
                GEO_RESUME.put(controller, true);
    }
    private static void bindController(LivingEntity living, AnimationController<?> controller) {
        var old = GEO_OWNERS.get(controller);
        LivingEntity previous = old == null ? null : old.get();
        if (previous == living) return;
        if (previous != null) {
            var priorControllers = GEO_CONTROLLERS.get(previous);
            if (priorControllers != null) priorControllers.remove(controller);
        }
        GEO_OWNERS.put(controller, new WeakReference<>(living));
        GEO_CONTROLLERS.computeIfAbsent(living, ignored -> Collections.newSetFromMap(new WeakHashMap<>())).add(controller);
    }
    public static double animationTime(double raw) {
        Entity entity = FrozenAnimationState.renderingEntity();
        Timeline clock = entity instanceof LivingEntity living ? CLOCKS.get(living) : null;
        return clock == null ? raw : raw - clock.offset();
    }
    public static double wallTime(double animationTime) {
        Entity entity=FrozenAnimationState.renderingEntity();
        Timeline clock=entity instanceof LivingEntity living?CLOCKS.get(living):null;
        return clock==null?animationTime:animationTime+clock.offset();
    }
    public static double geoTime(AnimatableManager<?> manager,double raw) {
        double time = animationTime(raw);
        PLAYHEADS.put(manager,time);
        if (FrozenAnimationState.renderingEntity() instanceof LivingEntity living)
            for (var controller : manager.getAnimationControllers().values())
                bindController(living, controller);
        return time;
    }
    /** Keep the old predicate selection until the resumed clip (or current loop cycle) completes. */
    public static boolean continueGeo(AnimationController<?> controller,double tick) {
        if (!GEO_RESUME.containsKey(controller)) return false;
        var owner = GEO_OWNERS.get(controller);
        LivingEntity entity = owner == null ? null : owner.get();
        var clip = controller.getCurrentAnimation();
        if (entity == null || !entity.isAlive() || entity.deathTime > 0 || clip == null || controller.hasAnimationFinished()
                || (clip.loopType() != Animation.LoopType.PLAY_ONCE && tick >= clip.animation().length())) {
            GEO_RESUME.remove(controller); return false;
        }
        return true;
    }
    /** SSC's own animation layer is priority 1; inspect its actual playhead, including speed modifiers. */
    public static com.zigythebird.playeranimcore.animation.AnimationController sscClip(LivingEntity entity) {
        if (!(entity instanceof IAnimatedPlayer player)) return null;
        var stack=player.playerAnimLib$getAnimManager();
        if (stack==null) return null;
        for (var layer : stack.getLayers()) {
            if (layer.left() != 1) continue;
            var animation = layer.right();
            // 穿透 ModifierLayer 修饰链：PAL 2 的控制器不再暴露 getAnimation()。
            while (!(animation instanceof com.zigythebird.playeranimcore.animation.AnimationController)
                    && animation instanceof com.zigythebird.playeranimcore.animation.layered.ModifierLayer<?> modifier) {
                animation = modifier.getAnimation();
            }
            if (animation instanceof com.zigythebird.playeranimcore.animation.AnimationController clip) return clip;
        }
        return null;
    }
    public static final class ResumedClip {
        private final com.zigythebird.playeranimcore.animation.AnimationController clip;
        private int lastTick;
        public ResumedClip(com.zigythebird.playeranimcore.animation.AnimationController clip) { this.clip = clip; lastTick = (int) clip.getAnimationTicks(); }
        public boolean unfinished() {
            int now = (int) clip.getAnimationTicks();
            var holder = clip.getCurrentAnimation();
            var animation = holder == null ? null : holder.animation();
            boolean infinite = animation != null
                    && animation.loopType() == com.zigythebird.playeranimcore.animation.Animation.LoopType.LOOP;
            float end = animation == null ? 0f : animation.length();
            boolean playing = clip.isActive() && now >= lastTick && (infinite || now < end);
            lastTick = now;
            return playing;
        }
    }
    public static float vanillaTime(LivingEntity entity,float raw) {
        Timeline clock = CLOCKS.get(entity);
        return clock == null ? raw : (float)(clock.paused ? clock.held : raw - clock.offset());
    }
    public static void bind(LivingEntity entity, AnimationStack stack) {
        if (stack != null) STACKS.computeIfAbsent(stack, ignored -> new StackOwner(entity));
    }
    public static boolean paused(AnimationStack stack) {
        StackOwner owner = STACKS.get(stack);
        return owner != null && paused(owner.entity.get());
    }
    public static float partial(AnimationStack stack,float delta) {
        StackOwner owner = STACKS.get(stack);
        if (owner == null) return delta;
        if (!paused(owner.entity.get())) owner.delta = delta;
        return owner.delta;
    }
    /** Restore this instance's last animated bones; other entities may share the same GeoModel. */
    public static <T extends GeoAnimatable> boolean holdGeo(GeoModel<T> model,T animatable,long id,AnimationState<T> state) {
        if (!(FrozenAnimationState.renderingEntity() instanceof LivingEntity living) || !paused(living)) return false;
        var manager = animatable.getAnimatableInstanceCache().getManagerForId(id);
        if (manager.isFirstTick()) return false; // Initialize an unseen model once, then pause its existing controller.
        for (var controller : manager.getAnimationControllers().values()) {
            bindController(living, controller);
            if (controller.getCurrentAnimation() != null && !controller.hasAnimationFinished()) GEO_RESUME.put(controller,true);
        }
        var snapshots = manager.getBoneSnapshotCollection();
        for (var bone : model.getAnimationProcessor().getRegisteredBones()) {
            var pose = snapshots.get(bone.getName());
            if (pose == null) continue;
            bone.setRotX(pose.getRotX()); bone.setRotY(pose.getRotY()); bone.setRotZ(pose.getRotZ());
            bone.setPosX(pose.getOffsetX()); bone.setPosY(pose.getOffsetY()); bone.setPosZ(pose.getOffsetZ());
            bone.setScaleX(pose.getScaleX()); bone.setScaleY(pose.getScaleY()); bone.setScaleZ(pose.getScaleZ());
        }
        state.animationTick = PLAYHEADS.getOrDefault(manager,manager.getLastUpdateTime());
        model.setCustomAnimations(animatable,id,state);
        return true;
    }
    private static final class StackOwner {
        final WeakReference<LivingEntity> entity; float delta;
        StackOwner(LivingEntity entity) { this.entity = new WeakReference<>(entity); }
    }
    /** Holds the playhead and subtracts paused wall time on resume, including repeated freezes. */
    public static final class Timeline {
        private boolean paused;
        private double start, total, raw, held;
        public double sample(double now,boolean freeze) {
            raw = now;
            if (freeze && !paused) { paused = true; start = now; held = now - total; }
            else if (!freeze && paused) { total += now - start; paused = false; }
            return paused ? held : now - total;
        }
        public double offset() { return paused ? raw - held : total; }
    }
}
