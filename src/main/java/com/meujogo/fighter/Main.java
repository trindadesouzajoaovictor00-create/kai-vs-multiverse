package com.meujogo.fighter;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class Main extends ApplicationAdapter {
    public static final float WORLD_W = 384, WORLD_H = 216;
    private static final float STEP = 1f / 60f;

    private OrthographicCamera camera;
    private FitViewport viewport;
    private ShapeRenderer shape;

    private Fighter p1, p2;
    private float accumulator;
    private float sceneTime;
    private final SceneRenderer scenes = new SceneRenderer();

    private enum Phase { INTRO, FIGHT, ROUND_END, MATCH_END }
    private static final int ROUND_FRAMES = 60 * 60; // 60 segundos
    private static final int ROUNDS_TO_WIN = 2;
    private Phase phase;
    private int timer, phaseTimer, wins1, wins2;
    private String message = "";
    private static final String[] ROSTER = {"kai", "rusty", "lyra", "volt", "xerr", "kaiame", "zenith", "sombrio2"};
    private int idx1 = 0, idx2 = 1;
    private FighterSprite spr1, spr2;
    private boolean debug = true; // F1 liga/desliga hitboxes
    private SpriteBatch batch;
    private BitmapFont font;
    private final GlyphLayout layout = new GlyphLayout();

    // inputs de "apertou agora", consumidos no passo fixo
    private boolean p1Punch, p1Kick, p1Jump, p2Punch, p2Kick, p2Jump;

    @Override
    public void create() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_W, WORLD_H, camera);
        shape = new ShapeRenderer();
        batch = new SpriteBatch();
        spr1 = new FighterSprite(ROSTER[idx1] + ".png");
        spr2 = new FighterSprite(ROSTER[idx2] + ".png");
        font = new BitmapFont();
        font.getData().setScale(0.6f);
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        resetMatch();
    }

    private void resetRound() {
        p1 = new Fighter(90, 1);
        p2 = new Fighter(270, -1);
        timer = ROUND_FRAMES;
        message = "";
        phase = Phase.FIGHT;
    }

    private void resetMatch() {
        wins1 = wins2 = 0;
        resetRound();
        phase = Phase.INTRO;
        phaseTimer = 240;
    }

    private void endRound() {
        if (p1.health > p2.health) { wins1++; message = "JOGADOR 1 VENCE O ROUND"; }
        else if (p2.health > p1.health) { wins2++; message = "JOGADOR 2 VENCE O ROUND"; }
        else { wins1++; wins2++; message = "EMPATE!"; }

        if (wins1 >= ROUNDS_TO_WIN || wins2 >= ROUNDS_TO_WIN) {
            if (wins1 >= ROUNDS_TO_WIN && wins2 >= ROUNDS_TO_WIN)
                message = "EMPATE: OS DOIS UNIVERSOS SAO DESTRUIDOS";
            else
                message = (wins1 > wins2 ? "JOGADOR 1" : "JOGADOR 2") + " VENCE A LUTA!";
            phase = Phase.MATCH_END;
        } else {
            phase = Phase.ROUND_END;
            phaseTimer = 120;
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render() {
        // captura inputs de um toque só
        if (Gdx.input.isKeyJustPressed(Keys.J)) p1Punch = true;
        if (Gdx.input.isKeyJustPressed(Keys.K)) p1Kick = true;
        if (Gdx.input.isKeyJustPressed(Keys.W)) p1Jump = true;
        if (Gdx.input.isKeyJustPressed(Keys.NUM_1)) p2Punch = true;
        if (Gdx.input.isKeyJustPressed(Keys.NUM_2)) p2Kick = true;
        if (Gdx.input.isKeyJustPressed(Keys.UP)) p2Jump = true;
        if (Gdx.input.isKeyJustPressed(Keys.R)) resetMatch();
        if (phase == Phase.INTRO && (Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.SPACE))) phase = Phase.FIGHT;
        if (Gdx.input.isKeyJustPressed(Keys.F1)) debug = !debug;
        if (Gdx.input.isKeyJustPressed(Keys.F2)) { // troca o lutador do P2
            idx2 = (idx2 + 1) % ROSTER.length;
            spr2.dispose();
            spr2 = new FighterSprite(ROSTER[idx2] + ".png");
        }
        if (Gdx.input.isKeyJustPressed(Keys.F3)) { // troca o lutador do P1
            idx1 = (idx1 + 1) % ROSTER.length;
            spr1.dispose();
            spr1 = new FighterSprite(ROSTER[idx1] + ".png");
        }

        sceneTime += Gdx.graphics.getDeltaTime();
        accumulator += Math.min(Gdx.graphics.getDeltaTime(), 0.25f);
        while (accumulator >= STEP) {
            step();
            accumulator -= STEP;
        }

        draw();
    }

    private final Fighter.Input in1 = new Fighter.Input();
    private final Fighter.Input in2 = new Fighter.Input();

    private void step() {
        spr1.update();
        spr2.update();
        in1.move = (Gdx.input.isKeyPressed(Keys.D) ? 1 : 0) - (Gdx.input.isKeyPressed(Keys.A) ? 1 : 0);
        in1.crouch = Gdx.input.isKeyPressed(Keys.S);
        in1.block = Gdx.input.isKeyPressed(Keys.H);
        in1.jump = p1Jump; in1.punch = p1Punch; in1.kick = p1Kick;

        in2.move = (Gdx.input.isKeyPressed(Keys.RIGHT) ? 1 : 0) - (Gdx.input.isKeyPressed(Keys.LEFT) ? 1 : 0);
        in2.crouch = Gdx.input.isKeyPressed(Keys.DOWN);
        in2.block = Gdx.input.isKeyPressed(Keys.NUM_3);
        in2.jump = p2Jump; in2.punch = p2Punch; in2.kick = p2Kick;

        if (phase == Phase.INTRO) {
            if (--phaseTimer <= 0) phase = Phase.FIGHT;
        } else if (phase == Phase.FIGHT) {
            p1.update(in1, p2.x);
            p2.update(in2, p1.x);
            checkHit(p1, p2);
            checkHit(p2, p1);
            timer--;
            if (!p1.isAlive() || !p2.isAlive() || timer <= 0) endRound();
        } else if (phase == Phase.ROUND_END) {
            if (--phaseTimer <= 0) resetRound();
        }
        p1Punch = p1Kick = p1Jump = p2Punch = p2Kick = p2Jump = false;
    }

    private void checkHit(Fighter attacker, Fighter target) {
        Rectangle hit = attacker.getHitbox();
        if (hit == null || attacker.hitConnected) return;
        if (hit.overlaps(target.getHurtbox())) {
            attacker.hitConnected = true;
            target.takeHit(attacker.getDamage(), attacker.facing);
        }
    }

    private void draw() {
        ScreenUtils.clear(0.1f, 0.1f, 0.18f, 1f);
        viewport.apply();
        shape.setProjectionMatrix(camera.combined);
        shape.begin(ShapeRenderer.ShapeType.Filled);

        // Cenário correspondente ao universo do adversário.
        scenes.draw(shape, idx2, sceneTime);


        // barras de vida
        drawHealthBar(10, p1.health, false);
        drawHealthBar(WORLD_W - 10, p2.health, true);

        shape.end();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        drawSprite(p1, spr1);
        drawSprite(p2, spr2);
        batch.end();

        // hitbox (debug) em contorno vermelho
        shape.begin(ShapeRenderer.ShapeType.Line);
        shape.setColor(Color.RED);
        Rectangle h1 = debug ? p1.getHitbox() : null;
        Rectangle h2 = debug ? p2.getHitbox() : null;
        if (h1 != null) shape.rect(h1.x, h1.y, h1.width, h1.height);
        if (h2 != null) shape.rect(h2.x, h2.y, h2.width, h2.height);
        shape.end();

        if (phase == Phase.INTRO) {
            shape.begin(ShapeRenderer.ShapeType.Filled);
            shape.setColor(0.035f, 0.025f, 0.07f, 1f);
            shape.rect(18, 52, WORLD_W - 36, 92);
            shape.end();
        }

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        centered(String.valueOf((timer + 59) / 60), WORLD_H - 8);
        font.draw(batch, "Rounds: " + wins1, 10, WORLD_H - 24);
        layout.setText(font, "Rounds: " + wins2);
        font.draw(batch, "Rounds: " + wins2, WORLD_W - 10 - layout.width, WORLD_H - 24);
        if (phase == Phase.INTRO) {
            drawCutsceneText();
        } else if (phase == Phase.ROUND_END) {
            centered(message, WORLD_H / 2 + 20);
            centered("Prepare-se para o proximo round", WORLD_H / 2);
        } else if (phase == Phase.MATCH_END) {
            centered(message, WORLD_H / 2 + 20);
            centered("Aperte R para jogar de novo", WORLD_H / 2);
        }
        batch.end();
    }

    private void drawCutsceneText() {
        String rival = sceneName(idx2);
        String line = sceneDialogue(idx2);
        centered("TORNEIO DO MULTIVERSO", WORLD_H / 2 + 37);
        centered("UNIVERSO: " + rival, WORLD_H / 2 + 17);
        centered(line, WORLD_H / 2 - 5);
        centered("ENTER ou ESPACO para pular", WORLD_H / 2 - 27);
    }

    private String sceneName(int index) {
        switch (index) {
            case 1: return "CINZAS";
            case 2: return "AELORIA";
            case 3: return "NEON-9";
            case 4: return "O VAZIO";
            case 5: return "AMETISTA";
            case 6: return "EIXO DO MULTIVERSO";
            default: return "TERRAS SOMBRIAS";
        }
    }

    private String sceneDialogue(int index) {
        switch (index) {
            case 1: return "RUSTY: Aqui, so os fortes sobrevivem.";
            case 2: return "LYRA: Que a luz revele seu verdadeiro poder.";
            case 3: return "VOLT: Vamos ver se voce acompanha minha velocidade!";
            case 4: return "XERR: Sua realidade termina neste lugar.";
            case 5: return "KAI-AME: Meu corpo pode se tornar qualquer arma.";
            case 6: return "ZENITH: Eu sou aquilo que voce poderia ter sido.";
            default: return "SOMBRIO: O multiverso vai cair diante de mim.";
        }
    }

    private void drawFighter(Fighter f, Color color) {
        Color c = color;
        if (f.state == Fighter.State.HIT) c = Color.WHITE;
        else if (f.state == Fighter.State.BLOCK) c = Color.ROYAL;
        shape.setColor(c);
        shape.rect(f.x, f.y, Fighter.W, f.getHeight());
    }

    private void drawHealthBar(float anchorX, int health, boolean rightSide) {
        float w = 140, h = 10, y = WORLD_H - 20;
        float x = rightSide ? anchorX - w : anchorX;
        shape.setColor(0.3f, 0f, 0f, 1f);
        shape.rect(x, y, w, h);
        shape.setColor(Color.GREEN);
        float fill = w * health / 100f;
        shape.rect(rightSide ? x + (w - fill) : x, y, fill, h);
    }

    private void drawSprite(Fighter f, FighterSprite s) {
        TextureRegion r = s.frame(f);
        float w = s.drawW(), h = s.drawH();
        float dx = f.x + Fighter.W / 2 - w / 2;
        if (f.facing == 1) batch.draw(r, dx, f.y, w, h);
        else batch.draw(r, dx + w, f.y, -w, h);
    }

    private void centered(String text, float y) {
        layout.setText(font, text);
        font.draw(batch, text, (WORLD_W - layout.width) / 2, y);
    }

    @Override
    public void dispose() {
        shape.dispose();
        batch.dispose();
        spr1.dispose();
        spr2.dispose();
        font.dispose();
    }
}