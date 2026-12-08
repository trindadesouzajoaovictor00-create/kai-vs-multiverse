package com.meujogo.fighter;

/** Acao orientada a dados dentro de uma cutscene. */
public final class CutsceneStep {
    public enum Type {
        BACKGROUND, SHOW_ACTOR, HIDE_ACTOR, ANIMATE, MOVE,
        DIALOGUE, WAIT, SHAKE, FADE, GLOW
    }

    public final Type type;
    public final int durationFrames;
    public final String actorId;
    public final String speaker;
    public final String text;
    public final String portraitFile;
    public final String backgroundFile;
    public final int fallbackScene;
    public final int animationRow;
    public final float x;
    public final float y;
    public final float fromAlpha;
    public final float toAlpha;

    private CutsceneStep(Type type, int durationFrames, String actorId,
                         String speaker, String text, String portraitFile,
                         String backgroundFile, int fallbackScene, int animationRow,
                         float x, float y, float fromAlpha, float toAlpha) {
        this.type = type;
        this.durationFrames = Math.max(1, durationFrames);
        this.actorId = actorId;
        this.speaker = speaker;
        this.text = text;
        this.portraitFile = portraitFile;
        this.backgroundFile = backgroundFile;
        this.fallbackScene = fallbackScene;
        this.animationRow = animationRow;
        this.x = x;
        this.y = y;
        this.fromAlpha = fromAlpha;
        this.toAlpha = toAlpha;
    }

    public static CutsceneStep background(String file, int fallbackScene) {
        return new CutsceneStep(Type.BACKGROUND, 1, null, null, null, null, file,
            fallbackScene, 0, 0, 0, 0, 0);
    }
    public static CutsceneStep show(String actorId) {
        return new CutsceneStep(Type.SHOW_ACTOR, 1, actorId, null, null, null, null,
            0, 0, 0, 0, 0, 0);
    }
    public static CutsceneStep hide(String actorId) {
        return new CutsceneStep(Type.HIDE_ACTOR, 1, actorId, null, null, null, null,
            0, 0, 0, 0, 0, 0);
    }
    public static CutsceneStep animate(String actorId, int row) {
        return new CutsceneStep(Type.ANIMATE, 1, actorId, null, null, null, null,
            0, row, 0, 0, 0, 0);
    }
    public static CutsceneStep move(String actorId, float x, float y, int frames) {
        return new CutsceneStep(Type.MOVE, frames, actorId, null, null, null, null,
            0, 0, x, y, 0, 0);
    }
    public static CutsceneStep dialogue(String speaker, String text, String portraitFile) {
        return new CutsceneStep(Type.DIALOGUE, 240, null, speaker, text, portraitFile, null,
            0, 0, 0, 0, 0, 0);
    }
    public static CutsceneStep waitFrames(int frames) {
        return new CutsceneStep(Type.WAIT, frames, null, null, null, null, null,
            0, 0, 0, 0, 0, 0);
    }
    public static CutsceneStep shake(int frames) {
        return new CutsceneStep(Type.SHAKE, frames, null, null, null, null, null,
            0, 0, 0, 0, 0, 0);
    }
    public static CutsceneStep fade(float from, float to, int frames) {
        return new CutsceneStep(Type.FADE, frames, null, null, null, null, null,
            0, 0, 0, 0, from, to);
    }
    public static CutsceneStep glow(String actorId, int frames) {
        return new CutsceneStep(Type.GLOW, frames, actorId, null, null, null, null,
            0, 0, 0, 0, 0, 0);
    }
}
