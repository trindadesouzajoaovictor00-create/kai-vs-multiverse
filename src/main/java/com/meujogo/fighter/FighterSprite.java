package com.meujogo.fighter;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * Spritesheet em grade de 6 colunas x 8 linhas (tamanho da célula é calculado
 * pela imagem, então funciona com 64x64 ou 192x128, por exemplo).
 * Linhas: IDLE(4), WALK(6), JUMP, CROUCH, BLOCK, PUNCH(3), KICK(3), HIT.
 */
public class FighterSprite {
    /** Altura de desenho no mundo do jogo (a largura segue a proporção da célula). */
    public static final float WORLD_HEIGHT = 64;

    private final Texture texture;
    private final TextureRegion[][] grid;
    private final float drawW;
    private float time;

    public FighterSprite(String file) {
        texture = new Texture(file);
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        int cw = texture.getWidth() / 6;
        int ch = texture.getHeight() / 8;
        grid = TextureRegion.split(texture, cw, ch);
        drawW = WORLD_HEIGHT * cw / ch;
    }

    public float drawW() { return drawW; }
    public float drawH() { return WORLD_HEIGHT; }

    public void update() {
        time += 1f / 60f;
    }

    public TextureRegion frame(Fighter f) {
        int row, col = 0;
        switch (f.state) {
            case WALK:   row = 1; col = (int) (time * 10) % 6; break;
            case JUMP:   row = 2; break;
            case CROUCH: row = 3; break;
            case BLOCK:  row = 4; break;
            case ATTACK: row = f.isKick() ? 6 : 5; col = f.getAttackPhase(); break;
            case HIT:    row = 7; break;
            default:     row = 0; col = (int) (time * 6) % 4; break;
        }
        return grid[row][col];
    }

    public void dispose() {
        texture.dispose();
    }
}