package com.meujogo.fighter;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class Main extends ApplicationAdapter {
    public static final float WORLD_W = 384, WORLD_H = 216;
    private static final float STEP = 1f / 60f;
    private static final int ROUND_FRAMES = 60 * 60;
    private static final int ROUNDS_TO_WIN = 2;

    private OrthographicCamera camera;
    private FitViewport viewport;
    private ShapeRenderer shape;
    private SpriteBatch batch;
    private BitmapFont font;
    private final GlyphLayout layout = new GlyphLayout();
    private final SceneRenderer scenes = new SceneRenderer();

    private Fighter p1, p2;
    private FighterSprite spr1, spr2;
    private float accumulator, sceneTime;
    private int timer, wins1, wins2;
    private String message = "";
    private String storyTitle = "", storyText = "";
    private Texture titleTexture, storyTexture;
    private boolean debug = false, cpuMode = true;

    private enum Phase { TITLE, STORY, FIGHT, ROUND_END, MATCH_END, ENDING }
    private Phase phase = Phase.TITLE;
    private static final String[] ROSTER = {"kai", "rusty", "lyra", "volt", "xerr", "kaiame", "zenith", "sombrio2"};
    private int idx1 = 0, idx2 = 1;

    private boolean p1Punch, p1Kick, p1Jump, p2Punch, p2Kick, p2Jump;
    private final Fighter.Input in1 = new Fighter.Input();
    private final Fighter.Input in2 = new Fighter.Input();

    @Override
    public void create() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_W, WORLD_H, camera);
        shape = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(0.65f);
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        titleTexture = loadTexture("title.png");
        spr1 = new FighterSprite(ROSTER[idx1] + ".png");
        spr2 = new FighterSprite(ROSTER[idx2] + ".png");
        resetRound();
        phase = Phase.TITLE;
    }

    private Texture loadTexture(String name) {
        try {
            Texture t = new Texture(Gdx.files.internal(name));
            t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            return t;
        } catch (Exception e) {
            Gdx.app.error("KaiVsMultiverse", "Nao foi possivel carregar " + name, e);
            return null;
        }
    }

    private void setStory(String file, String title, String text, Phase after) {
        if (storyTexture != null) storyTexture.dispose();
        storyTexture = loadTexture(file);
        storyTitle = title;
        storyText = text;
        storyAfter = after;
        phase = Phase.STORY;
    }

    private Phase storyAfter = Phase.FIGHT;

    private void beginStory() {
        setStory("cut_abertura.png", "O EIXO DO MULTIVERSO",
            "Sete realidades foram reunidas em um torneio.\nKai precisa descobrir quem esta por tras do colapso.", Phase.FIGHT);
    }

    private void startFight() {
        resetRound();
        phase = Phase.FIGHT;
    }

    private void resetRound() {
        p1 = new Fighter(90, 1, idx1);
        p2 = new Fighter(270, -1, idx2);
        timer = ROUND_FRAMES;
        message = "";
    }

    private void resetStory() {
        wins1 = wins2 = 0;
        idx1 = 0;
        idx2 = 1;
        replaceSprites();
        if (storyTexture != null) { storyTexture.dispose(); storyTexture = null; }
        phase = Phase.TITLE;
        resetRound();
    }

    private void replaceSprites() {
        if (spr1 != null) spr1.dispose();
        if (spr2 != null) spr2.dispose();
        spr1 = new FighterSprite(ROSTER[idx1] + ".png");
        spr2 = new FighterSprite(ROSTER[idx2] + ".png");
    }

    private void endRound() {
        if (p1.health > p2.health) { wins1++; message = "KAI VENCEU O ROUND"; }
        else if (p2.health > p1.health) { wins2++; message = "O RIVAL VENCEU O ROUND"; }
        else { wins1++; wins2++; message = "EMPATE!"; }

        if (wins1 >= ROUNDS_TO_WIN || wins2 >= ROUNDS_TO_WIN) {
            message = wins1 > wins2 ? "KAI VENCEU " + sceneName(idx2) : "KAI FOI DERROTADO";
            phase = Phase.MATCH_END;
        } else {
            phase = Phase.ROUND_END;
        }
    }

    private void advanceStory() {
        if (wins1 <= wins2) {
            message = "A jornada de Kai foi interrompida.";
            return;
        }
        if (idx2 >= 6) {
            setStory("cut_final.png", "UM NOVO AMANHECER",
                "O multiverso foi restaurado. Mas ecos de outras realidades ainda chamam por Kai.", Phase.ENDING);
            return;
        }

        idx2++;
        replaceSprites();
        wins1 = wins2 = 0;

        if (idx2 == 6) {
            setStory("cut_revelacao.png", "O ROSTO POR TRAS DO DESTINO",
                "Kai encara alguem identico a si mesmo.\nZENITH: Eu sou a sua possibilidade perfeita.", Phase.FIGHT);
        } else if (idx2 == 7) {
            setStory("cut_destruicao.png", "O COLAPSO",
                "As realidades estao se partindo. O vazio consome tudo.\nKai: Entao esta luta decide o destino de todos.", Phase.FIGHT);
        } else {
            setStory("cut_abertura.png", "UNIVERSO: " + sceneName(idx2),
                storyDialogue(idx2), Phase.FIGHT);
        }
    }

    private String storyDialogue(int index) {
        switch (index) {
            case 2: return "LYRA: A luz de Aeloria nao vai cair diante de voce.\nKai: Vim descobrir por que os mundos estao sendo reunidos.";
            case 3: return "VOLT: Neon-9 nao para por ninguem!\nKai: Entao vou ter que acompanhar sua velocidade.";
            case 4: return "XERR: O Vazio apaga tudo o que toca.\nKai: Ainda existe escolha. Eu vou provar.";
            case 5: return "KAI-AME: Voce nao sabe o que existe dentro de voce.\nKai: Talvez seja hora de descobrir.";
            default: return "RUSTY: Aqui, so os fortes sobrevivem.\nKai: Nao vim lutar por gloria. Vim salvar os mundos.";
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render() {
        if (Gdx.input.isKeyJustPressed(Keys.F1)) debug = !debug;
        if (Gdx.input.isKeyJustPressed(Keys.R) && phase != Phase.FIGHT && phase != Phase.ROUND_END) {
            resetStory();
        }

        if (phase == Phase.TITLE && (Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.SPACE))) {
            beginStory();
        } else if (phase == Phase.STORY && (Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.SPACE))) {
            if (storyAfter == Phase.ENDING) {
                phase = Phase.ENDING;
            } else {
                if (storyTexture != null) { storyTexture.dispose(); storyTexture = null; }
                startFight();
            }
        } else if (phase == Phase.ENDING && (Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.SPACE))) {
            resetStory();
        }

        if (phase == Phase.FIGHT || phase == Phase.ROUND_END) {
            if (Gdx.input.isKeyJustPressed(Keys.J)) p1Punch = true;
            if (Gdx.input.isKeyJustPressed(Keys.K)) p1Kick = true;
            if (Gdx.input.isKeyJustPressed(Keys.W)) p1Jump = true;
            if (Gdx.input.isKeyJustPressed(Keys.NUM_1)) p2Punch = true;
            if (Gdx.input.isKeyJustPressed(Keys.NUM_2)) p2Kick = true;
            if (Gdx.input.isKeyJustPressed(Keys.UP)) p2Jump = true;
            if (Gdx.input.isKeyJustPressed(Keys.F2)) {
                idx2 = (idx2 + 1) % ROSTER.length;
                spr2.dispose(); spr2 = new FighterSprite(ROSTER[idx2] + ".png");
            }
            if (Gdx.input.isKeyJustPressed(Keys.F3)) {
                idx1 = (idx1 + 1) % ROSTER.length;
                spr1.dispose(); spr1 = new FighterSprite(ROSTER[idx1] + ".png");
            }
            if (Gdx.input.isKeyJustPressed(Keys.F4)) cpuMode = !cpuMode;
        }

        float delta = Math.min(Gdx.graphics.getDeltaTime(), 0.1f);
        sceneTime += delta;
        if (phase == Phase.FIGHT || phase == Phase.ROUND_END) {
            accumulator += delta;
            while (accumulator >= STEP) {
                step();
                accumulator -= STEP;
            }
        }
        draw();
    }

    private void step() {
        if (phase == Phase.ROUND_END) {
            // Pequena pausa entre rounds; ENTER antecipa.
            if (Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.SPACE)) startFight();
            p1Punch = p1Kick = p1Jump = p2Punch = p2Kick = p2Jump = false;
            return;
        }

        spr1.update();
        spr2.update();
        in1.move = (Gdx.input.isKeyPressed(Keys.D) ? 1 : 0) - (Gdx.input.isKeyPressed(Keys.A) ? 1 : 0);
        in1.crouch = Gdx.input.isKeyPressed(Keys.S);
        in1.block = Gdx.input.isKeyPressed(Keys.H);
        in1.jump = p1Jump; in1.punch = p1Punch; in1.kick = p1Kick;
        in1.special = Gdx.input.isKeyPressed(Keys.Q);

        if (cpuMode) {
            float distance = Math.abs(p1.x - p2.x);
            in2.move = distance > 38 ? (p2.x > p1.x ? -1 : 1) : 0;
            in2.crouch = false;
            in2.block = distance < 58 && p1.state == Fighter.State.ATTACK && timer % 3 == 0;
            in2.jump = timer % 257 == 0 && distance > 45;
            in2.special = distance < 82 && timer % 211 == 0;
            in2.punch = distance < 42 && timer % 48 == 0;
            in2.kick = distance < 48 && timer % 83 == 0;
        } else {
            in2.move = (Gdx.input.isKeyPressed(Keys.RIGHT) ? 1 : 0) - (Gdx.input.isKeyPressed(Keys.LEFT) ? 1 : 0);
            in2.crouch = Gdx.input.isKeyPressed(Keys.DOWN);
            in2.block = Gdx.input.isKeyPressed(Keys.NUM_3);
            in2.jump = p2Jump; in2.punch = p2Punch; in2.kick = p2Kick;
            in2.special = Gdx.input.isKeyPressed(Keys.NUM_0);
        }

        p1.update(in1, p2.x);
        p2.update(in2, p1.x);
        checkHit(p1, p2);
        checkHit(p2, p1);
        timer--;
        if (!p1.isAlive() || !p2.isAlive() || timer <= 0) endRound();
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
        ScreenUtils.clear(0.025f, 0.018f, 0.06f, 1f);
        viewport.apply();
        shape.setProjectionMatrix(camera.combined);

        if (phase == Phase.TITLE || phase == Phase.STORY || phase == Phase.ENDING) {
            drawStoryScreen();
            return;
        }

        shape.begin(ShapeRenderer.ShapeType.Filled);
        scenes.draw(shape, idx2, sceneTime);
        drawHealthBar(10, p1.health, false);
        drawHealthBar(WORLD_W - 10, p2.health, true);
        drawEnergyBar(10, p1.getEnergy(), false);
        drawEnergyBar(WORLD_W - 10, p2.getEnergy(), true);
        drawSpecialEffect(p1, idx1);
        drawSpecialEffect(p2, idx2);
        shape.end();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        drawSprite(p1, spr1);
        drawSprite(p2, spr2);
        centered("KAI", 204);
        layout.setText(font, sceneName(idx2).toUpperCase());
        font.draw(batch, sceneName(idx2).toUpperCase(), WORLD_W - layout.width - 10, 204);
        centered(String.valueOf(Math.max(0, (timer + 59) / 60)), 184);
        centered(cpuMode ? "MODO HISTORIA  |  F4: 2 JOGADORES" : "2 JOGADORES  |  F4: CPU", 8);
        font.draw(batch, "Q: " + p1.getSpecialName(), 10, 170);
        layout.setText(font, "ESPECIAL: NUM 0");
        font.draw(batch, "ESPECIAL: NUM 0", WORLD_W - layout.width - 10, 170);
        font.draw(batch, "VITORIAS: " + wins1, 10, 190);
        layout.setText(font, "VITORIAS: " + wins2);
        font.draw(batch, "VITORIAS: " + wins2, WORLD_W - layout.width - 10, 190);

        if (phase == Phase.ROUND_END) {
            centered(message, WORLD_H / 2 + 12);
            centered("ENTER para o proximo round", WORLD_H / 2 - 12);
        } else if (phase == Phase.MATCH_END) {
            centered(message, WORLD_H / 2 + 16);
            if (wins1 > wins2) centered("ENTER para continuar a historia", WORLD_H / 2 - 8);
            else centered("R para tentar novamente", WORLD_H / 2 - 8);
            if (Gdx.input.isKeyJustPressed(Keys.ENTER) && wins1 > wins2) advanceStory();
        }
        batch.end();
    }

    private void drawStoryScreen() {
        shape.begin(ShapeRenderer.ShapeType.Filled);
        if (phase == Phase.TITLE) {
            shape.setColor(.008f,.006f,.035f,1); shape.rect(0,0,WORLD_W,WORLD_H);
            shape.setColor(.18f,.10f,.36f,1); shape.circle(192,125,77);
            shape.setColor(.95f,.66f,.20f,1); shape.circle(192,125,69);
            shape.setColor(.008f,.006f,.035f,1); shape.circle(192,125,62);
            shape.setColor(.42f,.28f,.72f,1); shape.circle(192,125,54);
            shape.setColor(.008f,.006f,.035f,1); shape.circle(192,125,49);
            for(int i=0;i<48;i++){float x=(i*97+17)%384;float y=38+(i*53)%170;shape.setColor(.65f,.65f,1,1);shape.rect(x,y,1.5f,1.5f);}
            shape.setColor(.015f,.012f,.045f,.92f);shape.rect(0,0,384,63);
            shape.setColor(.95f,.68f,.22f,1);shape.rect(0,62,384,1);
        } else {
            if (storyTexture == null) scenes.draw(shape, idx2, sceneTime);
            else { shape.setColor(.008f,.006f,.025f,1); shape.rect(0,0,384,216); }
            shape.setColor(.008f,.006f,.025f,.92f);shape.rect(0,0,384,76);
            shape.setColor(.01f,.008f,.03f,1);shape.rect(0,194,384,22);
            shape.setColor(.88f,.58f,.19f,1);shape.rect(0,76,384,1);
            shape.setColor(.88f,.58f,.19f,1);shape.rect(0,193,384,1);
            shape.setColor(.12f,.08f,.20f,1);shape.rect(10,85,3,98);
            shape.setColor(.85f,.16f,.28f,1);shape.rect(10,85,3,Math.max(12,Math.min(98,storyText.length()*.7f)));
        }
        shape.end();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        if (phase != Phase.TITLE && storyTexture != null) batch.draw(storyTexture,0,0,WORLD_W,WORLD_H);
        font.setColor(Color.WHITE);
        if (phase == Phase.TITLE) {
            font.getData().setScale(1.35f);
            centered("KAI VS MULTIVERSE",158);
            font.getData().setScale(.65f);
            centered("O DESTINO DE SETE REALIDADES ESTA EM JOGO",132);
            centered("UMA JORNADA. MUITOS UNIVERSOS. UM SO KAI.",84);
            centered("ENTER / ESPACO  -  INICIAR CAMPANHA",48);
            centered("Q PODER ESPECIAL DURANTE A LUTA",29);
            centered("F4 ALTERNA CPU E VERSUS LOCAL",16);
        } else {
            font.getData().setScale(.95f);
            centered(storyTitle,178);
            font.getData().setScale(.72f);
            drawWrapped(storyText,25,151);
            font.getData().setScale(.65f);
            centered(phase == Phase.ENDING ? "ENTER PARA VOLTAR AO MENU" : "ENTER / ESPACO PARA CONTINUAR",18);
            centered("REGISTRO DE TRANSMISSAO  //  MULTIVERSE ARCHIVE",7);
        }
        batch.end();
        font.getData().setScale(.65f);
    }

    private void drawWrapped(String text, float x, float y) {
        String[] lines = text.split("\\n");
        for (int i = 0; i < lines.length; i++) {
            layout.setText(font, lines[i]);
            font.draw(batch, lines[i], x, y - i * 13);
        }
    }

    private String sceneName(int index) {
        switch (index) {
            case 1: return "CINZAS";
            case 2: return "AELORIA";
            case 3: return "NEON-9";
            case 4: return "O VAZIO";
            case 5: return "AMETISTA";
            case 6: return "ZENITH";
            case 7: return "TERRAS SOMBRIAS";
            default: return "EIXO DO MULTIVERSO";
        }
    }

    private void drawEnergyBar(float anchorX,float energy,boolean rightSide) {
        float w=140,h=4,y=WORLD_H-23,x=rightSide?anchorX-w:anchorX;
        shape.setColor(.025f,.02f,.08f,1);shape.rect(x,y,w,h);
        shape.setColor(.25f,.42f,.95f,1);
        float fill=w*energy/100f;shape.rect(rightSide?x+w-fill:x,y,fill,h);
    }
    private void drawSpecialEffect(Fighter fighter,int character) {
        if(!fighter.isSpecial()) return;
        float cx=fighter.x+Fighter.W/2,cy=fighter.y+24;
        float pulse=5+(float)Math.sin(sceneTime*28)*3;
        float[][] colors={{1,.72f,.18f},{.65f,.38f,.16f},{.95f,.9f,.48f},{.18f,.8f,1},{.62f,.28f,.95f},{.8f,.25f,1},{1,.78f,.3f},{.65f,.08f,.28f}};
        float[] col=colors[Math.max(0,Math.min(7,character))];
        shape.setColor(col[0],col[1],col[2],.8f);shape.circle(cx,cy,13+pulse);
        shape.setColor(1,1,1,.9f);float dir=fighter.facing;shape.rect(dir>0?cx+12:cx-(25+pulse),cy-2,25+pulse,4);
        for(int i=0;i<5;i++){float px=cx+dir*(18+i*7),py=cy+(float)Math.sin(sceneTime*18+i*2)*(8+i);shape.rect(px,py,3,3);}
    }

    private void drawHealthBar(float anchorX, int health, boolean rightSide) {
        float w = 140, h = 8, y = WORLD_H - 16;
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
        if (shape != null) shape.dispose();
        if (batch != null) batch.dispose();
        if (spr1 != null) spr1.dispose();
        if (spr2 != null) spr2.dispose();
        if (font != null) font.dispose();
        if (titleTexture != null) titleTexture.dispose();
        if (storyTexture != null) storyTexture.dispose();
    }
}
