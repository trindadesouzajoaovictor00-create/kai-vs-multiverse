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
    private String[] storyLines = new String[0];
    private int storyLineIndex, visibleCharacters;
    private float typewriterTimer;
    private static final float TYPEWRITER_SPEED = 38f;
    private String storyAction = "START_FIGHT";
    private Texture titleTexture, storyTexture, storyBackground, portraitTexture;
    private String currentPortrait = "";
    private boolean debug = false, cpuMode = true;

    private enum Phase { TITLE, STORY, FIGHT, ROUND_END, MATCH_END, ENDING }
    private Phase phase = Phase.TITLE;
    private static final String[] ROSTER = {"kai", "rusty", "lyra", "volt", "xerr", "kaiame", "zenith", "sombrio2"};
    private int idx1 = 0, idx2 = 1;

    private boolean p1Punch, p1Kick, p1Jump, p2Punch, p2Kick, p2Jump;
    private final Fighter.Input in1 = new Fighter.Input();
    private final Fighter.Input in2 = new Fighter.Input();
    private final KaiAdaptation kaiAdaptation = new KaiAdaptation();
    private String pendingAdaptedMoveId;

    @Override
    public void create() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_W, WORLD_H, camera);
        shape = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(0.65f);
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        kaiAdaptation.loadPermanentMoves(Gdx.app.getPreferences("KaiVsMultiverse").getString("kai.permanentMoves", ""));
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

    private Phase storyAfter = Phase.FIGHT;

    private void setStory(String cutFile, String arenaFile, String title, String text, Phase after, String action) {
        disposeStoryTextures();
        storyTexture = loadOptionalTexture(cutFile);
        storyBackground = storyTexture == null ? loadOptionalTexture(arenaFile) : null;
        storyTitle = title;
        storyText = text;
        storyLines = text.split("\\n");
        storyLineIndex = 0;
        visibleCharacters = 0;
        typewriterTimer = 0f;
        storyAfter = after;
        storyAction = action;
        updateSpeakerPortrait();
        phase = Phase.STORY;
    }

    private Texture loadOptionalTexture(String name) {
        return name != null && Gdx.files.internal(name).exists() ? loadTexture(name) : null;
    }

    private void disposeStoryTextures() {
        if (storyTexture != null) { storyTexture.dispose(); storyTexture = null; }
        if (storyBackground != null) { storyBackground.dispose(); storyBackground = null; }
        if (portraitTexture != null) { portraitTexture.dispose(); portraitTexture = null; }
        currentPortrait = "";
    }

    private String currentLine() {
        return storyLineIndex < storyLines.length ? storyLines[storyLineIndex] : "";
    }

    private String currentSpeaker() {
        String line = currentLine();
        int colon = line.indexOf(':');
        return colon > 0 ? line.substring(0, colon).trim() : "NARRADOR";
    }

    private String currentDialogue() {
        String line = currentLine();
        int colon = line.indexOf(':');
        return colon >= 0 ? line.substring(colon + 1).trim() : line;
    }

    private void updateSpeakerPortrait() {
        String portrait;
        switch (currentSpeaker().toLowerCase()) {
            case "kai": portrait = "portrait_kai.png"; break;
            case "rusty": portrait = "portrait_rusty.png"; break;
            case "lyra": portrait = "portrait_lyra.png"; break;
            case "volt": portrait = "portrait_volt.png"; break;
            case "xerr": portrait = "portrait_xerr.png"; break;
            case "kai-ame": portrait = "portrait_kaiame.png"; break;
            case "zenith": portrait = "portrait_zenith.png"; break;
            default: portrait = ""; break;
        }
        if (portrait.equals(currentPortrait)) return;
        if (portraitTexture != null) { portraitTexture.dispose(); portraitTexture = null; }
        currentPortrait = portrait;
        if (!portrait.isEmpty()) portraitTexture = loadOptionalTexture(portrait);
    }

    private void beginStory() {
        setStory("cut_abertura.png", "arena_eixo.png", "O EIXO DO MULTIVERSO",
            "NARRADOR: Sete universos foram convocados para um torneio que ninguem pode recusar.\n" +
            "NARRADOR: Quem perder tera sua realidade apagada. Se houver empate, os dois universos serao destruidos.\n" +
            "KAI: Tenho dezesseis anos e sou a variante mais fraca do personagem ancora.\n" +
            "KAI: Meu unico poder e me adaptar. Posso aprender com quem me enfrentar.",
            Phase.STORY, "PRE_RUSTY");
    }

    private void finishStory() {
        disposeStoryTextures();
        switch (storyAction) {
            case "PRE_RUSTY": showRivalIntro(1); break;
            case "NEXT_RIVAL":
                idx2++; replaceSprites(); wins1 = wins2 = 0; showRivalIntro(idx2); break;
            case "ALLIANCE":
                setStory("cut_revelacao.png", "arena_eixo.png", "UMA ALIANCA IMPROVAVEL",
                    "KAI-AME: Eu perdi. Mas agora entendi: Zenith quer apagar ate nossas escolhas.\n" +
                    "KAI-AME: Minha forma pode mudar. Eu abro caminho; voce termina a luta.\n" +
                    "KAI: Nao confio em voce.\nKAI-AME: Otimo. Assim nenhum de nos precisa fingir.",
                    Phase.STORY, "REVEAL_ZENITH"); break;
            case "REVEAL_ZENITH":
                idx2 = 6; replaceSprites(); wins1 = wins2 = 0; kaiAdaptation.beginMatch();
                setStory("cut_revelacao.png", "arena_eixo.png", "O ROSTO POR TRAS DO TORNEIO",
                    "ZENITH: Sou Kai Prime, a sua versao perfeita. Adaptei todos os poderes e nunca perdi.\n" +
                    "KAI: Entao voce e quem organizou o torneio.\n" +
                    "ZENITH: Vou fundir todos os universos em um so. Sem perdas, sem incerteza.\n" +
                    "KAI: Isso nao e salvar mundos. E tirar deles o direito de existir.",
                    Phase.STORY, "START_FIGHT"); break;
            case "GOOD_ENDING":
                setStory("cut_final.png", "arena_eixo.png", "UM NOVO AMANHECER",
                    "NARRADOR: Zenith foi derrotado. O mecanismo do torneio se desfez.\n" +
                    "KAI-AME: As fronteiras estao voltando ao lugar.\n" +
                    "KAI: Cada universo continua sendo seu proprio mundo. Ninguem sera fundido.\n" +
                    "NARRADOR: As realidades foram restauradas. E Kai nao esta mais sozinho.",
                    Phase.ENDING, "END"); break;
            case "BAD_ENDING":
                setStory("cut_destruicao.png", "arena_eixo.png", "O FIM DAS REALIDADES",
                    "NARRADOR: Kai foi derrotado ou a luta terminou empatada.\n" +
                    "NARRADOR: Pela regra do torneio, os universos envolvidos foram destruidos.\n" +
                    "ZENITH: Uma possibilidade a menos. O ciclo continua.",
                    Phase.ENDING, "END"); break;
            case "END": phase = Phase.ENDING; break;
            default: startFight(); break;
        }
    }

    private void showRivalIntro(int rival) {
        kaiAdaptation.beginMatch();
        String text;
        switch (rival) {
            case 1:
                text = "RUSTY: Bem-vindo a Cinzas. Aqui ate o vento tenta roubar o que sobrou.\n" +
                    "RUSTY: Meu mundo virou sucata depois de uma guerra entre dimensoes. Eu sobrevivi.\n" +
                    "KAI: Nao vim tomar nada. Quero saber quem nos colocou neste torneio.\n" +
                    "RUSTY: Entao aguenta firme. Perguntas nao param golpes."; break;
            case 2:
                text = "LYRA: Sou Lyra, guardia de Aeloria. Minha luz protege o que resta deste reino.\n" +
                    "LYRA: O torneio promete salvar meu povo, mas exige que outro mundo desapareca.\n" +
                    "KAI: Nao existe salvacao se ela depende de condenar inocentes.\n" +
                    "LYRA: Prove que sua esperanca e mais forte que minha magia."; break;
            case 3:
                text = "VOLT: Volt, direto de Neon-9. Aqui tudo corre mais rapido, inclusive os problemas.\n" +
                    "VOLT: Disseram que a vitoria garante energia infinita para minha cidade.\n" +
                    "KAI: Alguem esta usando o desespero de voces para controlar o torneio.\n" +
                    "VOLT: Conversa depois. Tenta acompanhar minha velocidade!"; break;
            case 4:
                text = "XERR: Eu sou Xerr. O Vazio nao tem ceu, chao ou memoria.\n" +
                    "XERR: Vi uma presenca observando cada luta, sempre atras do portal.\n" +
                    "KAI: Voce sabe quem organiza tudo isso?\n" +
                    "XERR: Sei apenas que essa presenca tem o seu rosto."; break;
            case 5:
                text = "KAI-AME: Sou Kai-Ame, de Ametista. Meu corpo e uma arma que nunca para de mudar.\n" +
                    "KAI-AME: Voce e uma versao incompleta. Eu tambem ja tentei provar que era suficiente.\n" +
                    "KAI: Nao preciso ser perfeito. Preciso impedir que os universos sejam apagados.\n" +
                    "KAI-AME: Entao mostre que sua adaptacao vale mais que minha forma."; break;
            default:
                text = "ZENITH: Voce chegou ao fim da trilha. Aqui todas as possibilidades convergem.\n" +
                    "KAI: Nao vou deixar voce decidir o destino de todos.\n" +
                    "ZENITH: Venha descobrir por que eu nunca precisei perder.\n" +
                    "KAI: Nao preciso vencer como voce. So preciso vencer voce."; break;
        }
        String arena = rival == 1 ? "arena_cinzas.png" : rival == 2 ? "arena_aeloria.png" :
            rival == 3 ? "arena_neon9.png" : rival == 4 ? "arena_vazio.png" :
            rival == 5 ? "arena_ametista.png" : "arena_eixo.png";
        setStory(null, arena, "UNIVERSO: " + sceneName(rival), text, Phase.STORY, "START_FIGHT");
    }

    private void advanceStory() {
        if (wins1 <= wins2) {
            setStory("cut_destruicao.png", "arena_eixo.png", "O FIM DAS REALIDADES",
                "NARRADOR: A derrota ou o empate acionou a regra final do torneio.\n" +
                "NARRADOR: Os universos envolvidos foram destruidos.",
                Phase.ENDING, "END");
            return;
        }
        if (idx2 == 6) { finishStoryWithAction("GOOD_ENDING"); return; }
        String learnedMoveId = kaiAdaptation.learnMostUsedMove();
        if (learnedMoveId != null) {
            Gdx.app.getPreferences("KaiVsMultiverse").putString("kai.permanentMoves", kaiAdaptation.serializePermanentMoves()).flush();
        }
        String learnedLine = learnedMoveId == null ? "" : "KAI: Aprendi " + Fighter.getAdaptedMoveName(learnedMoveId) + ".\n";
        String post = "";
        switch (idx2) {
            case 1: post += "RUSTY: Voce luta como alguem que ainda acredita nas pessoas.\nKAI: Aprendi a transformar sua resistencia em movimento.\nRUSTY: O sinal que abriu o torneio veio de uma torre no Eixo.\nRUSTY: Havia alguem observando... alguem com o seu rosto."; break;
            case 2: post += "LYRA: Sua adaptacao encontrou um caminho atraves da minha luz.\nKAI: Aprendi que poder tambem pode proteger.\nLYRA: A voz que anuncia as lutas vem de um lugar chamado Eixo.\nLYRA: Ela sabe o resultado antes mesmo do combate."; break;
            case 3: post += "VOLT: Voce conseguiu acompanhar meus movimentos. Irritantemente bom.\nKAI: Aprendi a ler o ritmo antes de supera-lo.\nVOLT: A transmissao do torneio conhece todos os seus movimentos.\nVOLT: Parece programada por alguem que conhece voce."; break;
            case 4: post += "XERR: Voce encontrou equilibrio no vazio.\nKAI: Aprendi que ate o nada deixa rastros.\nXERR: A figura por tras do torneio luta como voce, mas nunca erra.\nXERR: Ela espera no Eixo."; break;
            default: post += "KAI-AME: Voce aprendeu a mudar sem abandonar quem e.\nKAI: Adaptacao nao e copiar uma forma. E escolher o que fazer com ela.\nKAI-AME: O organizador e uma versao sua. Ele espera no Eixo.\nKAI-AME: Eu vou com voce. Nao deixaremos outro universo cair."; break;
        }
        post = learnedLine + post;
        setStory(null, arenaFile(idx2), "DEPOIS DA BATALHA: " + sceneName(idx2),
            post, Phase.STORY, idx2 == 5 ? "ALLIANCE" : "NEXT_RIVAL");
    }

    private String arenaFile(int index) {
        switch (index) {
            case 1: return "arena_cinzas.png";
            case 2: return "arena_aeloria.png";
            case 3: return "arena_neon9.png";
            case 4: return "arena_vazio.png";
            case 5: return "arena_ametista.png";
            default: return "arena_eixo.png";
        }
    }

    private void finishStoryWithAction(String action) {
        storyAction = action;
        finishStory();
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
        disposeStoryTextures();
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
        } else if (phase == Phase.STORY) {
            typewriterTimer += Math.min(Gdx.graphics.getDeltaTime(), 0.1f) * TYPEWRITER_SPEED;
            visibleCharacters = Math.min(currentDialogue().length(), Math.max(visibleCharacters, (int) typewriterTimer));
            if (Gdx.input.isKeyJustPressed(Keys.TAB)) finishStory();
            else if (Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.SPACE)) {
                if (visibleCharacters < currentDialogue().length()) visibleCharacters = currentDialogue().length();
                else if (storyLineIndex < storyLines.length - 1) {
                    storyLineIndex++; visibleCharacters = 0; typewriterTimer = 0f; updateSpeakerPortrait();
                } else finishStory();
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
            if (phase == Phase.FIGHT && idx1 == 0) {
                if (Gdx.input.isKeyJustPressed(Keys.P)) pendingAdaptedMoveId = kaiAdaptation.getTemporaryMoveId();
                if (Gdx.input.isKeyJustPressed(Keys.U)) pendingAdaptedMoveId = kaiAdaptation.getPermanentMoveId(0);
                if (Gdx.input.isKeyJustPressed(Keys.I)) pendingAdaptedMoveId = kaiAdaptation.getPermanentMoveId(1);
                if (Gdx.input.isKeyJustPressed(Keys.O)) pendingAdaptedMoveId = kaiAdaptation.getPermanentMoveId(2);
            }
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
        in1.adaptedMoveId = idx1 == 0 ? pendingAdaptedMoveId : null;
        pendingAdaptedMoveId = null;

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
        String usedAdaptedMove = p1.consumeStartedAdaptedMoveId();
        if (usedAdaptedMove != null) kaiAdaptation.recordUse(usedAdaptedMove);
        p2.update(in2, p1.x);
        kaiAdaptation.update();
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
            if (target == p1 && idx1 == 0) {
                String copiedMoveId = attacker.getCopyableMoveId();
                if (copiedMoveId != null) kaiAdaptation.registerTemporaryMove(copiedMoveId, Fighter.getAdaptedMoveName(copiedMoveId));
            }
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
        if (kaiAdaptation.isCopyFlashActive()) {
            shape.setColor(1f, .78f, .16f, .82f);
            shape.circle(p1.x + Fighter.W / 2f, p1.y + 24f, 19f);
        }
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
        if (kaiAdaptation.hasTemporaryMove()) {
            int seconds = (kaiAdaptation.getTemporaryFrames() + 59) / 60;
            font.draw(batch, "P: " + kaiAdaptation.getTemporaryMoveName() + "  " + seconds + "s", 10, 158);
        } else font.draw(batch, "P: COPIAR GOLPE", 10, 158);
        String learned = "U/I/O:";
        for (int slot = 0; slot < 3; slot++) {
            String moveId = kaiAdaptation.getPermanentMoveId(slot);
            learned += " " + (slot == 0 ? "U" : slot == 1 ? "I" : "O") + "=" + (moveId == null ? "-" : Fighter.getAdaptedMoveName(moveId));
        }
        font.draw(batch, learned, 10, 146);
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
            if (wins1 > wins2) centered("ENTER PARA CONTINUAR A HISTORIA", WORLD_H / 2 - 8);
            else centered("ENTER: VER FINAL  |  R: TENTAR NOVAMENTE", WORLD_H / 2 - 8);
            if (Gdx.input.isKeyJustPressed(Keys.ENTER)) advanceStory();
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
            if (storyTexture == null && storyBackground == null) scenes.draw(shape, idx2, sceneTime);
            else { shape.setColor(.008f,.006f,.025f,1); shape.rect(0,0,384,216); }
            shape.setColor(.008f,.006f,.025f,.94f);shape.rect(0,0,384,76);
            shape.setColor(.01f,.008f,.03f,1);shape.rect(0,194,384,22);
            shape.setColor(.88f,.58f,.19f,1);shape.rect(0,76,384,1);shape.rect(0,193,384,1);
            shape.setColor(.04f,.025f,.09f,1);shape.rect(17,84,66,66);
            shape.setColor(.88f,.58f,.19f,1);shape.rect(17,84,66,1);shape.rect(17,149,66,1);
        }
        shape.end();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        if (phase != Phase.TITLE) {
            if (storyTexture != null) batch.draw(storyTexture,0,0,WORLD_W,WORLD_H);
            else if (storyBackground != null) batch.draw(storyBackground,0,0,WORLD_W,WORLD_H);
        }
        font.setColor(Color.WHITE);
        if (phase == Phase.TITLE) {
            font.getData().setScale(1.35f); centered("KAI VS MULTIVERSE",158);
            font.getData().setScale(.65f);
            centered("O DESTINO DE SETE REALIDADES ESTA EM JOGO",132);
            centered("UMA JORNADA. MUITOS UNIVERSOS. UM SO KAI.",84);
            centered("ENTER / ESPACO  -  INICIAR CAMPANHA",48);
            centered("Q PODER ESPECIAL DURANTE A LUTA",29);
            centered("F4 ALTERNA CPU E VERSUS LOCAL",16);
        } else {
            font.getData().setScale(.95f); centered(storyTitle,178);
            font.getData().setScale(.62f); centered(currentSpeaker(),166);
            if (portraitTexture != null) batch.draw(portraitTexture,20,87,60,60);
            font.getData().setScale(.72f);
            String shown=currentDialogue().substring(0,Math.min(visibleCharacters,currentDialogue().length()));
            drawWrapped(shown,96,139);
            font.getData().setScale(.65f);
            centered("ENTER / ESPACO: AVANCAR     TAB: PULAR CENA",18);
            centered("REGISTRO DE TRANSMISSAO  //  MULTIVERSE ARCHIVE",7);
        }
        batch.end();
        font.getData().setScale(.65f);
    }

    private void drawWrapped(String text, float x, float y) {
        if (text.isEmpty()) return;
        String[] words=text.split(" ");
        String line=""; int row=0;
        for(String word:words) {
            String candidate=line.isEmpty()?word:line+" "+word;
            layout.setText(font,candidate);
            if(layout.width>270&&!line.isEmpty()) {
                font.draw(batch,line,x,y-row*13); row++; line=word;
            } else line=candidate;
        }
        if(!line.isEmpty()&&row<3) font.draw(batch,line,x,y-row*13);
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
        if (storyBackground != null) storyBackground.dispose();
        if (portraitTexture != null) portraitTexture.dispose();
    }
}
