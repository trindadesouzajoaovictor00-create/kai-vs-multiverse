package com.meujogo.fighter;

/** Definicao de um ator usado em uma cutscene, independente do combate. */
public final class CutsceneActor {
    public final String id;
    public final String spriteFile;
    public final String portraitFile;
    public final float x;
    public final float y;
    public final float drawHeight;
    public final boolean facingRight;

    public CutsceneActor(String id, String spriteFile, String portraitFile,
                         float x, float y, float drawHeight, boolean facingRight) {
        if (id == null || spriteFile == null) throw new IllegalArgumentException("Ator sem identificador ou sprite");
        this.id = id;
        this.spriteFile = spriteFile;
        this.portraitFile = portraitFile;
        this.x = x;
        this.y = y;
        this.drawHeight = drawHeight;
        this.facingRight = facingRight;
    }
}
