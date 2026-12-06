package com.meujogo.fighter;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Arenas procedurais do torneio. Cada rival leva a luta para seu universo.
 * Desenhado com formas sólidas para preservar o estilo pixel-art do projeto.
 */
public class SceneRenderer {
    public void draw(ShapeRenderer s, int rival, float time) {
        switch (rival) {
            case 1: ashWasteland(s, time); break;
            case 2: aeloria(s, time); break;
            case 3: neon9(s, time); break;
            case 4: voidWorld(s, time); break;
            case 5: amethyst(s, time); break;
            case 6: zenith(s, time); break;
            default: shadowWorld(s, time); break;
        }
    }

    private void sky(ShapeRenderer s, float r, float g, float b) {
        s.setColor(r, g, b, 1f);
        s.rect(0, 0, Main.WORLD_W, Main.WORLD_H);
    }

    private void floor(ShapeRenderer s, float r, float g, float b) {
        s.setColor(r, g, b, 1f);
        s.rect(0, 0, Main.WORLD_W, Fighter.GROUND);
        s.setColor(r * .65f, g * .65f, b * .65f, 1f);
        s.rect(0, Fighter.GROUND, Main.WORLD_W, 2);
        for (int x = 8; x < Main.WORLD_W; x += 32) {
            s.rect(x, 8, 14, 1);
            s.rect(x + 8, 18, 8, 1);
        }
    }

    private void ashWasteland(ShapeRenderer s, float t) {
        sky(s, .25f, .16f, .16f);
        s.setColor(.48f, .25f, .19f, 1); s.circle(300, 157, 23);
        s.setColor(.18f, .15f, .16f, 1);
        s.triangle(0, 30, 85, 142, 170, 30);
        s.triangle(115, 30, 220, 118, 330, 30);
        s.setColor(.10f, .10f, .12f, 1);
        for (int x = 12; x < 384; x += 48) s.rect(x, 30, 18, 45 + (x % 4) * 9);
        floor(s, .20f, .16f, .15f);
        s.setColor(.62f, .31f, .19f, 1);
        for (int x = 20; x < 384; x += 75) s.rect(x, 32, 3, 2);
    }

    private void aeloria(ShapeRenderer s, float t) {
        sky(s, .20f, .34f, .43f);
        s.setColor(.85f, .77f, .52f, 1); s.circle(300, 165, 18);
        s.setColor(.13f, .28f, .24f, 1);
        for (int x = 8; x < 384; x += 42) {
            s.rect(x + 12, 30, 7, 75);
            s.circle(x + 15, 111, 22);
        }
        s.setColor(.48f, .48f, .43f, 1);
        s.rect(245, 30, 95, 65); s.triangle(235, 95, 292, 145, 350, 95);
        s.setColor(.22f, .19f, .29f, 1); s.rect(282, 30, 20, 40);
        floor(s, .17f, .28f, .20f);
    }

    private void neon9(ShapeRenderer s, float t) {
        sky(s, .035f, .045f, .15f);
        s.setColor(.12f, .08f, .25f, 1);
        for (int x = 0; x < 384; x += 34) s.rect(x, 30, 25, 70 + (x % 5) * 13);
        s.setColor(.1f, .75f, .95f, 1);
        for (int x = 8; x < 384; x += 68) s.rect(x, 55, 2, 38);
        s.setColor(.95f, .12f, .58f, 1);
        for (int x = 35; x < 384; x += 82) s.rect(x, 85, 18, 3);
        floor(s, .07f, .08f, .16f);
        s.setColor(.05f, .7f, .9f, 1); s.rect(0, 31, 384, 1);
    }

    private void voidWorld(ShapeRenderer s, float t) {
        sky(s, .025f, .018f, .09f);
        s.setColor(.35f, .12f, .55f, 1); s.circle(192, 145, 48);
        s.setColor(.08f, .04f, .20f, 1); s.circle(192, 145, 39);
        s.setColor(.72f, .58f, .95f, 1);
        for (int i = 0; i < 34; i++) {
            int x = (i * 83 + 17) % 384, y = 48 + (i * 47) % 150;
            s.rect(x, y, 2, 2);
        }
        s.setColor(.18f, .08f, .32f, 1);
        s.triangle(0, 30, 70, 80, 145, 30);
        s.triangle(220, 30, 310, 95, 384, 30);
        floor(s, .10f, .055f, .18f);
    }

    private void amethyst(ShapeRenderer s, float t) {
        sky(s, .16f, .07f, .25f);
        s.setColor(.48f, .18f, .68f, 1);
        s.triangle(35, 30, 70, 145, 105, 30);
        s.triangle(245, 30, 285, 175, 325, 30);
        s.setColor(.72f, .42f, .9f, 1);
        s.triangle(57, 30, 70, 112, 83, 30);
        s.triangle(270, 30, 285, 135, 300, 30);
        s.setColor(.28f, .12f, .42f, 1); s.circle(190, 130, 30);
        floor(s, .19f, .09f, .28f);
    }

    private void zenith(ShapeRenderer s, float t) {
        sky(s, .035f, .035f, .10f);
        s.setColor(.9f, .78f, .42f, 1); s.circle(192, 145, 58);
        s.setColor(.10f, .08f, .20f, 1); s.circle(192, 145, 45);
        s.setColor(.55f, .45f, .85f, 1);
        s.rect(0, 110, 384, 2); s.rect(0, 75, 384, 1);
        s.setColor(.18f, .15f, .28f, 1);
        s.triangle(0, 30, 95, 95, 190, 30);
        s.triangle(190, 30, 290, 95, 384, 30);
        floor(s, .12f, .10f, .20f);
    }

    private void shadowWorld(ShapeRenderer s, float t) {
        sky(s, .035f, .025f, .055f);
        s.setColor(.22f, .08f, .12f, 1); s.circle(300, 155, 35);
        s.setColor(.07f, .045f, .09f, 1);
        for (int x = 0; x < 384; x += 38) s.triangle(x, 30, x + 19, 100, x + 38, 30);
        floor(s, .10f, .07f, .11f);
    }
}
