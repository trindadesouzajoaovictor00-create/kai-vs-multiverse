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
    private final CutscenePlayer cutscenePlayer = new CutscenePlayer();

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

    private enum Phase { TITLE, STORY, CUTSCENE, FIGHT, ROUND_END, MATCH_END, ENDING, AMETISTA_EDITOR }
    private Phase phase = Phase.TITLE;
    private static final String[] ROSTER = {"kai", "rusty", "lyra", "volt", "xerr", "kaiame", "zenith", "sombrio2"};
    private int idx1 = 0, idx2 = 1;

    private boolean p1Punch, p1Kick, p1Jump, p2Punch, p2Kick, p2Jump;
    private final Fighter.Input in1 = new Fighter.Input();
    private final Fighter.Input in2 = new Fighter.Input();
    private final KaiAdaptation kaiAdaptation = new KaiAdaptation();
    private AmetistaFormRepository ametistaRepository;
    private AmetistaFormEditor ametistaEditor;
    private final AmetistaTransformation ametistaTransformation = new AmetistaTransformation();
    private String pendingAdaptedMoveId;
    private MoveEffectSprite moveEffects;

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
        ametistaRepository = new AmetistaFormRepository();
        moveEffects = new MoveEffectSprite();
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
        startCutscene(CutsceneLibrary.prologue());
    }

    private void startCutscene(Cutscene cutscene) {
        cutscenePlayer.start(cutscene);
        phase = Phase.CUTSCENE;
    }

    private void finishCutscene() {
        String finishedId = cutscenePlayer.getSceneId();
        cutscenePlayer.clear();
        if ("PROLOGUE".equals(finishedId)) {
            startCutscene(CutsceneLibrary.summoning());
        } else if ("SUMMONING".equals(finishedId)) {
            startCutscene(CutsceneLibrary.rustyIntro());
        } else if ("RUSTY_INTRO".equals(finishedId)) {
            kaiAdaptation.beginMatch();
            startFight();
        } else if ("RUSTY_AFTER".equals(finishedId)
            || "LYRA_AFTER".equals(finishedId)
            || "VOLT_AFTER".equals(finishedId)
            || "XERR_AFTER".equals(finishedId)) {
            idx2++;
            replaceSprites();
            wins1 = wins2 = 0;
            showRivalIntro(idx2);
        } else if ("LYRA_INTRO".equals(finishedId)
            || "VOLT_INTRO".equals(finishedId)
            || "XERR_INTRO".equals(finishedId)
            || "KAIAME_INTRO".equals(finishedId)
            || "ZENITH_INTRO".equals(finishedId)
            || "SOMBRIO2_INTRO".equals(finishedId)
            || "RUSTY_INTRO".equals(finishedId)) {
            kaiAdaptation.beginMatch();
            startFight();
        } else if ("KAIAME_AFTER".equals(finishedId)) {
            idx2 = 7;
            replaceSprites();
            wins1 = wins2 = 0;
            startCutscene(CutsceneLibrary.sombrio2Intro());
        } else if ("SOMBRIO2_AFTER".equals(finishedId)) {
            idx2 = 6;
            replaceSprites();
            wins1 = wins2 = 0;
            startCutscene(CutsceneLibrary.zenithIntro());
        } else if ("ZENITH_AFTER".equals(finishedId)) {
            finishStoryWithAction("GOOD_ENDING");
        } else {
            startFight();
        }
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
            case "RETRY_SHADOW":
                wins1 = wins2 = 0;
                kaiAdaptation.beginMatch();
                startFight();
                break;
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
        switch (rival) {
            case 2: startCutscene(CutsceneLibrary.lyraIntro()); return;
            case 3: startCutscene(CutsceneLibrary.voltIntro()); return;
            case 4: startCutscene(CutsceneLibrary.xerrIntro()); return;
            case 5: startCutscene(CutsceneLibrary.kaiAmeIntro()); return;
            case 6: startCutscene(CutsceneLibrary.zenithIntro()); return;
            case 7: startCutscene(CutsceneLibrary.sombrio2Intro()); return;
            default: break;
        }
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
        // Sombrio2 e apenas um teste construido por Zenith, nao um universo em disputa.
        // Se Kai perder, pode tentar novamente sem acionar o final de destruicao.
        if (idx2 == 7 && wins1 <= wins2) {
            setStory(null, "arena_sombrias.png", "O ESPELHO AINDA ESTA DE PE",
                "SOMBRIO2: Seus dados ainda nao foram suficientes. Tente outra vez.\n" +
                "KAI: Eu ainda posso aprender. Vamos de novo.",
                Phase.STORY, "RETRY_SHADOW");
            return;
        }
        if (wins1 <= wins2) {
            setStory("cut_destruicao.png", "arena_eixo.png", "O FIM DAS REALIDADES",
                "NARRADOR: A derrota ou o empate acionou a regra final do torneio.\n" +
                "NARRADOR: Os universos envolvidos foram destruidos.",
                Phase.ENDING, "END");
            return;
        }
        if (idx2 == 6) {
            startCutscene(CutsceneLibrary.zenithAfter());
            return;
        }
        // Sombrio2 e uma copia de vigilancia, nao uma fonte de golpes permanentes.
        if (idx2 == 7) {
            startCutscene(CutsceneLibrary.sombrio2After(null));
            return;
        }
        if (idx2 == 5 && !ametistaRepository.isUnlocked()) ametistaRepository.unlock();

        String learnedMoveId = kaiAdaptation.learnMostUsedMove();
        if (learnedMoveId != null) {
            Gdx.app.getPreferences("KaiVsMultiverse")
                .putString("kai.permanentMoves", kaiAdaptation.serializePermanentMoves()).flush();
        }
        String learnedMoveName = learnedMoveId == null ? null : Fighter.getAdaptedMoveName(learnedMoveId);

        if (idx2 == 1) {
            startCutscene(CutsceneLibrary.rustyAfter(learnedMoveName));
            return;
        }
        switch (idx2) {
            case 2: startCutscene(CutsceneLibrary.lyraAfter(learnedMoveName)); return;
            case 3: startCutscene(CutsceneLibrary.voltAfter(learnedMoveName)); return;
            case 4: startCutscene(CutsceneLibrary.xerrAfter(learnedMoveName)); return;
            case 5: startCutscene(CutsceneLibrary.kaiAmeAfter(learnedMoveName)); return;
            default:
                setStory(null, arenaFile(idx2), "DEPOIS DA BATALHA: " + sceneName(idx2),
                    "KAI: A cada luta, entendo melhor o que significa continuar.\n" +
                    "NARRADOR: Uma nova passagem se abriu no Eixo.",
                    Phase.STORY, "NEXT_RIVAL");
                return;
        }
    }

    private String arenaFile(int index) {
        switch (index) {
            case 1: return "arena_cinzas.png";
            case 2: return "arena_aeloria.png";
            case 3: return "arena_neon9.png";
            case 4: return "arena_vazio.png";
            case 5: return "arena_ametista.png";
            case 7: return "arena_sombrias.png";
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
        if (Gdx.input.isKeyJustPressed(Keys.R) && phase != Phase.CUTSCENE && phase != Phase.FIGHT && phase != Phase.ROUND_END) {
            resetStory();
        }

        if (phase == Phase.TITLE && ametistaRepository.isUnlocked() && Gdx.input.isKeyJustPressed(Keys.C)) {
            ametistaEditor = new AmetistaFormEditor(ametistaRepository);
            phase = Phase.AMETISTA_EDITOR;
        } else if (phase == Phase.AMETISTA_EDITOR) {
            if (Gdx.input.isKeyJustPressed(Keys.ENTER)) { ametistaEditor.save(); ametistaEditor = null; phase = Phase.TITLE; }
            else if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) { ametistaEditor = null; phase = Phase.TITLE; }
            else ametistaEditor.update(viewport, camera);
        } else if (phase == Phase.TITLE && (Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.SPACE))) {
            beginStory();
        } else if (phase == Phase.CUTSCENE) {
            boolean finished = cutscenePlayer.update(Gdx.graphics.getDeltaTime(),
                Gdx.input.isKeyJustPressed(Keys.ENTER) || Gdx.input.isKeyJustPressed(Keys.SPACE),
                Gdx.input.isKeyJustPressed(Keys.TAB));
            if (finished) finishCutscene();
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
                boolean shift=Gdx.input.isKeyPressed(Keys.SHIFT_LEFT)||Gdx.input.isKeyPressed(Keys.SHIFT_RIGHT);
                if (shift && Gdx.input.isKeyJustPressed(Keys.U)) pendingAdaptedMoveId = kaiAdaptation.getPermanentMoveId(0);
                if (shift && Gdx.input.isKeyJustPressed(Keys.I)) pendingAdaptedMoveId = kaiAdaptation.getPermanentMoveId(1);
                if (shift && Gdx.input.isKeyJustPressed(Keys.O)) pendingAdaptedMoveId = kaiAdaptation.getPermanentMoveId(2);
                if (!shift && ametistaRepository.isUnlocked()) {
                    if (Gdx.input.isKeyJustPressed(Keys.U)) ametistaTransformation.request(0);
                    if (Gdx.input.isKeyJustPressed(Keys.I)) ametistaTransformation.request(1);
                    if (Gdx.input.isKeyJustPressed(Keys.O)) ametistaTransformation.request(2);
                }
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
        in1.alternateSpecial = in1.special && Gdx.input.isKeyPressed(Keys.S);
        in1.adaptedMoveId = idx1 == 0 ? pendingAdaptedMoveId : null;
        ametistaTransformation.update();
        int activeFormSlot=(idx1==0 && ametistaRepository.isUnlocked())?ametistaTransformation.getActiveSlot():-1;
        in1.ametistaForm=activeFormSlot>=0?ametistaRepository.getForm(activeFormSlot):null;
        in1.ametistaTransformed=activeFormSlot>=0;
        pendingAdaptedMoveId = null;

        if (cpuMode) {
            float distance = Math.abs(p1.x - p2.x);
            in2.move = distance > 38 ? (p2.x > p1.x ? -1 : 1) : 0;
            in2.crouch = false;
            in2.block = distance < 58 && p1.state == Fighter.State.ATTACK && timer % 3 == 0;
            in2.jump = timer % 257 == 0 && distance > 45;
            in2.alternateSpecial = p2.shouldUseAlternateSpecial(distance,p1.state);
            in2.special = distance < p2.getSpecialMaxReach(in2.alternateSpecial) && timer % 211 == 0;
            in2.punch = distance < 42 && timer % 48 == 0;
            in2.kick = distance < 48 && timer % 83 == 0;
        } else {
            in2.move = (Gdx.input.isKeyPressed(Keys.RIGHT) ? 1 : 0) - (Gdx.input.isKeyPressed(Keys.LEFT) ? 1 : 0);
            in2.crouch = Gdx.input.isKeyPressed(Keys.DOWN);
            in2.block = Gdx.input.isKeyPressed(Keys.NUM_3);
            in2.jump = p2Jump; in2.punch = p2Punch; in2.kick = p2Kick;
            in2.special = Gdx.input.isKeyPressed(Keys.NUM_0);
            in2.alternateSpecial = in2.special && Gdx.input.isKeyPressed(Keys.DOWN);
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
        if (hit == null || !attacker.canConnectHit()) return;
        if (hit.overlaps(target.getHurtbox())) {
            attacker.registerHit();
            target.takeHit(attacker.getDamage(), attacker.getImpactDirection(),
                attacker.getCurrentHitstun(), attacker.getCurrentKnockback(), attacker.getCurrentEffect());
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

        if (phase == Phase.CUTSCENE) {
            cutscenePlayer.render(shape,batch,font,layout,scenes,sceneTime);
            return;
        }
        if (phase == Phase.AMETISTA_EDITOR) {
            if (ametistaEditor != null) ametistaEditor.draw(shape,batch,font,viewport,camera);
            return;
        }
        if (phase == Phase.TITLE || phase == Phase.STORY || phase == Phase.ENDING) {
            drawStoryScreen();
            return;
        }

        shape.begin(ShapeRenderer.ShapeType.Filled);
        scenes.draw(shape, idx2, sceneTime);
        drawHealthBar(10, p1.health, false);
        drawHealthBar(WORLD_W - 10, p2.health, true);
        drawEnergyBar(10, p1.getEnergy(), false);
        if(idx1==0 && ametistaRepository.isUnlocked()) drawAmetistaEnergyBar();
        drawEnergyBar(WORLD_W - 10, p2.getEnergy(), true);
        drawSpecialEffect(p1, idx1);
        if(in1.ametistaTransformed && in1.ametistaForm!=null) drawAmetistaForm(in1.ametistaForm,p1);
        drawSpecialEffect(p2, idx2);
        drawHitEffect(p1);
        drawHitEffect(p2);
        if (kaiAdaptation.isCopyFlashActive()) {
            shape.setColor(1f, .78f, .16f, .82f);
            shape.circle(p1.x + Fighter.W / 2f, p1.y + 24f, 19f);
        }
        shape.end();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        if (moveEffects != null) {
            moveEffects.draw(batch,p1);
            moveEffects.draw(batch,p2);
        }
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
        if(idx1==0 && ametistaRepository.isUnlocked()) {
            String formStatus=ametistaTransformation.isTransitioning()?"TRANSFORMANDO "+ametistaTransformation.getTransitionFrames()+"f":ametistaTransformation.isTransformed()?"FORMA "+(ametistaTransformation.getActiveSlot()+1):"U/I/O: FORMAS | SHIFT+U/I/O: GOLPES";
            font.draw(batch,formStatus,10,122);
        }
        if(idx1!=0) font.draw(batch, "Q+S: " + Fighter.getAlternateSpecialName(idx1), 10, 134);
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
            if(ametistaRepository.isUnlocked()) centered("C: EDITOR DE FORMAS AMETISTA",5);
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
    private void drawAmetistaEnergyBar() {
        float x=10,y=WORLD_H-30,w=140,h=4;
        shape.setColor(.035f,.015f,.08f,1);shape.rect(x,y,w,h);
        shape.setColor(.68f,.25f,.95f,1);
        shape.rect(x,y,w*ametistaTransformation.getEnergy()/100f,h);
    }

    private void drawAmetistaForm(AmetistaForm form,Fighter fighter) {
        float cell=1.35f;
        float startX=fighter.facing>0?fighter.x+Fighter.W:fighter.x-16*cell;
        float startY=fighter.y+12f;
        shape.setColor(.76f,.42f,1f,.95f);
        for(int gy=0;gy<16;gy++)for(int gx=0;gx<16;gx++)if(form.isPainted(gx,gy)) {
            float px=fighter.facing>0?startX+gx*cell:startX+(15-gx)*cell;
            shape.rect(px,startY+gy*cell,cell,cell);
        }
    }

    private void drawSpecialEffect(Fighter fighter,int character) {
        if(!fighter.isSpecial()) return;
        float cx=fighter.x+Fighter.W/2f,cy=fighter.y+24f,dir=fighter.facing;
        float pulse=5+(float)Math.sin(sceneTime*28f)*3f;
        float[][] colors={{1f,.72f,.18f},{.65f,.38f,.16f},{.95f,.9f,.48f},{.18f,.8f,1f},{.62f,.28f,.95f},{.8f,.25f,1f},{1f,.78f,.3f},{.65f,.08f,.28f}};
        float[] col=colors[Math.max(0,Math.min(7,character))];
        shape.setColor(col[0],col[1],col[2],.82f);
        switch(fighter.getCurrentEffect()) {
            case SOLAR_RIFT:
                shape.circle(cx+dir*24,cy+2,15+pulse*.35f);
                shape.circle(cx+dir*24,cy+2,7+pulse*.2f);
                for(int i=0;i<4;i++) {
                    float rayY=cy-12+i*8;
                    shape.triangle(cx+dir*35,rayY+3,cx+dir*(47+pulse*.3f),rayY,cx+dir*35,rayY-3);
                }
                break;
            case PIPE_SWING:
                shape.triangle(cx+dir*7,cy+16,cx+dir*(31+pulse),cy+3,cx+dir*24,cy-14);
                shape.rect(dir>0?cx+19:cx-38,cy+1,19,3);
                shape.circle(cx+dir*26,cy+3,3);
                break;
            case LIGHT_SLASH:
                shape.triangle(cx+dir*8,cy+18,cx+dir*(35+pulse),cy+3,cx+dir*21,cy-12);
                shape.rect(dir>0?cx+24:cx-43,cy+2,19,2);
                shape.circle(cx+dir*34,cy+5,2);
                break;
            case AMETHYST_BLADE:
                shape.triangle(cx+dir*9,cy+17,cx+dir*(32+pulse),cy+9,cx+dir*19,cy-15);
                shape.triangle(cx+dir*16,cy+12,cx+dir*24,cy+7,cx+dir*18,cy+1);
                break;
            case DUST_BURST:
                shape.circle(cx+dir*25,cy+4,7+pulse);
                shape.circle(cx+dir*38,cy-3,5+pulse*.45f);
                shape.circle(cx+dir*19,cy-8,4+pulse*.4f);
                break;
            case ARCANE_STEP:
                shape.circle(cx,cy-13,8+pulse);
                shape.circle(cx+dir*24,cy-5,5+pulse*.4f);
                shape.triangle(cx+dir*12,cy-13,cx+dir*34,cy-8,cx+dir*25,cy+4);
                break;
            case LIGHTNING_COMBO:
                for(int i=0;i<3;i++) {
                    float ox=dir*(15+i*9);
                    shape.triangle(cx+ox,cy+12-i*5,cx+ox+dir*9,cy+1-i*5,cx+ox+dir*4,cy-8-i*5);
                }
                break;
            case EMP_PULSE:
                shape.circle(cx+dir*22,cy,17+pulse);
                shape.circle(cx+dir*22,cy,9+pulse*.35f);
                break;
            case GRAVITY_PULL:
                shape.circle(cx+dir*38,cy+4,18+pulse);
                shape.circle(cx+dir*38,cy+4,7+pulse*.35f);
                break;
            case STAR_TENTACLE:
                for(int i=0;i<5;i++) shape.rect(dir>0?cx+16+i*7:cx-23-i*7,cy+((i%2)*5)-2,7,3);
                shape.triangle(cx+dir*47,cy+2,cx+dir*58,cy+8,cx+dir*52,cy-7);
                break;
            case CRYSTAL_SHARDS:
                for(int i=0;i<4;i++) {
                    float ox=dir*(18+i*9),oy=(i%2==0?1:-1)*(5+i*3);
                    shape.triangle(cx+ox,cy+oy+7,cx+ox+dir*5,cy+oy-5,cx+ox+dir*9,cy+oy+7);
                }
                break;
            case SHADOW_TIDE:
                shape.circle(cx+dir*28,cy+3,17+pulse);
                shape.circle(cx+dir*42,cy-5,9+pulse*.45f);
                shape.triangle(cx+dir*15,cy+7,cx+dir*54,cy+2,cx+dir*16,cy-8);
                break;
            case SINGULARITY:
                shape.circle(cx+dir*38,cy+3,20+pulse);
                shape.circle(cx+dir*38,cy+3,11+pulse*.35f);
                break;
            case CONVERGENCE_WAVE:
                shape.triangle(cx+dir*8,cy+18,cx+dir*61,cy+4,cx+dir*8,cy-12);
                shape.triangle(cx+dir*20,cy+10,cx+dir*54,cy+4,cx+dir*20,cy-4);
                break;
            default:
                shape.circle(cx,cy,13+pulse);
                shape.rect(dir>0?cx+12:cx-(25+pulse),cy-2,25+pulse,4);
                break;
        }
        shape.setColor(1f,1f,1f,.9f);
        shape.circle(cx+dir*(18+pulse),cy+7,2.2f);
    }

    private void drawHitEffect(Fighter fighter) {
        int frames=fighter.getHitEffectFrames();
        if(frames<=0) return;
        float alpha=frames/8f;
        float cx=fighter.x+Fighter.W/2f,cy=fighter.y+22f;
        float radius=4f+(8-frames)*1.8f;
        Fighter.EffectType effect=fighter.getLastHitEffect();
        switch(effect) {
            case PIPE_SWING:
                shape.setColor(.96f,.66f,.30f,alpha); shape.circle(cx,cy,radius+2f);
                shape.setColor(.42f,.27f,.16f,alpha); shape.rect(cx-7,cy-2,14,4);
                break;
            case DUST_BURST:
                shape.setColor(.78f,.59f,.38f,alpha);
                shape.circle(cx-5,cy-3,radius); shape.circle(cx+5,cy+1,radius*.8f);
                shape.circle(cx,cy+7,radius*.6f); break;
            case LIGHT_SLASH:
            case SOLAR_RIFT:
            case AMETHYST_BLADE:
                shape.setColor(effect==Fighter.EffectType.AMETHYST_BLADE?.78f:1f,
                    effect==Fighter.EffectType.AMETHYST_BLADE?.45f:.9f,1f,alpha);
                shape.triangle(cx-2,cy+radius+4,cx+radius+6,cy+1,cx+3,cy-radius-4);
                shape.setColor(1f,1f,1f,alpha); shape.rect(cx-1,cy-1,12,2);
                break;
            case ARCANE_STEP:
                shape.setColor(.38f,.85f,1f,alpha);
                shape.circle(cx,cy,radius+3); shape.circle(cx,cy,Math.max(1,radius-2)); break;
            case LIGHTNING_COMBO:
            case EMP_PULSE:
                shape.setColor(.34f,.9f,1f,alpha);
                shape.circle(cx,cy,radius+4); shape.circle(cx,cy,Math.max(1,radius-1));
                shape.triangle(cx-3,cy+radius+5,cx+5,cy+2,cx+1,cy-4); break;
            case GRAVITY_PULL:
            case STAR_TENTACLE:
                shape.setColor(.69f,.42f,.97f,alpha);
                shape.circle(cx,cy,radius+4);
                shape.triangle(cx-6,cy+7,cx+1,cy+radius+6,cx+7,cy+5); break;
            case CRYSTAL_SHARDS:
                shape.setColor(.77f,.61f,1f,alpha);
                for(int i=0;i<4;i++) {
                    float x=cx-9+i*6;
                    shape.triangle(x,cy+radius+4,x+3,cy-5,x+6,cy+radius+2);
                }
                break;
            case SINGULARITY:
            case CONVERGENCE_WAVE:
                shape.setColor(1f,.79f,.34f,alpha);
                shape.circle(cx,cy,radius+5); shape.circle(cx,cy,Math.max(1,radius-2));
                shape.triangle(cx-7,cy+5,cx,cy+radius+7,cx+7,cy+5); break;
            case SHADOW_TIDE:
                shape.setColor(.78f,.18f,.42f,alpha);
                shape.circle(cx,cy,radius+3); shape.rect(cx-8,cy-2,16,4); break;
            default:
                shape.setColor(1f,.92f,.7f,alpha);
                shape.circle(cx,cy,radius);
                shape.setColor(1f,1f,1f,alpha);
                shape.triangle(cx-5,cy+7,cx+1,cy+17,cx+6,cy+5);
        }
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
        if (moveEffects != null) moveEffects.dispose();
        if (cutscenePlayer != null) cutscenePlayer.dispose();
    }
}
