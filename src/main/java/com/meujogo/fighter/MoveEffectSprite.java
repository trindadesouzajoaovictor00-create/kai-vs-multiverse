package com.meujogo.fighter;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Base64Coder;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * Animacoes de efeitos especiais. Cada linha da folha tem seis quadros de 64x64.
 * Os sprites sao efeitos complementares; os sprites originais dos lutadores nao sao alterados.
 */
public final class MoveEffectSprite {
    private static final int COLUMNS = 6;
    private static final int ROWS = 12;
    private final Texture texture;
    private final TextureRegion[][] frames;

    public MoveEffectSprite() {
        Texture loaded = null;
        TextureRegion[][] split = null;
        try {
            String encoded = Gdx.files.internal("move_effects.png.base64").readString("UTF-8").trim();
            byte[] pngBytes = Base64Coder.decode(encoded);
            Pixmap pixmap = new Pixmap(pngBytes, 0, pngBytes.length);
            try {
                loaded = new Texture(pixmap);
            } finally {
                pixmap.dispose();
            }
            loaded.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            if (loaded.getWidth() % COLUMNS != 0 || loaded.getHeight() % ROWS != 0) {
                throw new IllegalArgumentException("A folha de efeitos deve ter 6 colunas e 12 linhas.");
            }
            split = TextureRegion.split(loaded, loaded.getWidth() / COLUMNS, loaded.getHeight() / ROWS);
        } catch (RuntimeException error) {
            if (loaded != null) loaded.dispose();
            Gdx.app.error("KaiVsMultiverse", "Folha de efeitos especiais indisponivel; usando os efeitos do ShapeRenderer.", error);
        }
        texture = loaded;
        frames = split;
    }

    public void draw(SpriteBatch batch, Fighter fighter) {
        if (frames == null || fighter == null || !fighter.isSpecial()) return;
        int row = rowFor(fighter.getCurrentMoveId());
        if (row < 0) return;

        int total = Math.max(1, fighter.getAttackTotalFrames());
        int frame = Math.min(COLUMNS - 1, fighter.getAttackFrame() * COLUMNS / total);
        TextureRegion region = frames[row][frame];
        float width = 64f;
        float height = 64f;
        float drawX = fighter.facing >= 0 ? fighter.x + Fighter.W - 8f : fighter.x - width + 8f;
        float drawY = fighter.y + 1f;

        if (fighter.facing >= 0) batch.draw(region, drawX, drawY, width, height);
        else batch.draw(region, drawX + width, drawY, -width, height);
    }

    private int rowFor(String moveId) {
        if (moveId == null) return -1;
        switch (moveId) {
            case "rival:1": return 0;
            case "rival:1:alt": return 1;
            case "rival:2": return 2;
            case "rival:2:alt": return 3;
            case "rival:3": return 4;
            case "rival:3:alt": return 5;
            case "rival:4": return 6;
            case "rival:4:alt": return 7;
            case "rival:5": return 8;
            case "rival:5:alt": return 9;
            case "boss:zenith": return 10;
            case "boss:zenith:alt": return 11;
            default: return -1;
        }
    }

    public void dispose() {
        if (texture != null) texture.dispose();
    }
}
