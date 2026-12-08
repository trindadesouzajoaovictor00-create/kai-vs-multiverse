package com.meujogo.fighter;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import java.util.LinkedHashMap;
import java.util.Map;

/** Executa cutscenes em 60 FPS, com dialogos, movimentos e efeitos. */
public final class CutscenePlayer {
    private static final float TYPEWRITER_SPEED = 38f;
    private static final float WORLD_W = Main.WORLD_W;
    private static final float WORLD_H = Main.WORLD_H;

    private static final class ActorRuntime {
        final CutsceneActor definition;
        FighterSprite sprite;
        float x, y, animationTime;
        int animationRow;
        boolean visible;
        ActorRuntime(CutsceneActor definition) {
            this.definition = definition;
            x = definition.x;
            y = definition.y;
        }
    }

    private Cutscene scene;
    private final Map<String, ActorRuntime> actors = new LinkedHashMap<String, ActorRuntime>();
    private Texture backgroundTexture;
    private Texture portraitTexture;
    private String activeBackground;
    private String activePortrait;
    private String speaker = "";
    private String dialogue = "";
    private int visibleCharacters;
    private int dialogueFrames;
    private float typewriterAccumulator;
    private int stepIndex;
    private CutsceneStep activeStep;
    private int stepFrame;
    private float frameAccumulator;
    private float fadeAlpha;
    private float shakeOffset;
    private int glowFrames;
    private String glowActor;
    private boolean completed;

    public void start(Cutscene next) {
        clear();
        scene = next;
        if (scene == null) {
            completed = true;
            return;
        }
        fadeAlpha = 1f;
        for (CutsceneActor definition : scene.getActors()) {
            ActorRuntime runtime = new ActorRuntime(definition);
            try {
                if (Gdx.files.internal(definition.spriteFile).exists()) {
                    runtime.sprite = new FighterSprite(definition.spriteFile);
                } else {
                    Gdx.app.error("KaiVsMultiverse", "Sprite ausente na cutscene: " + definition.spriteFile, null);
                }
            } catch (Exception e) {
                Gdx.app.error("KaiVsMultiverse", "Falha ao carregar ator " + definition.id, e);
            }
            actors.put(definition.id, runtime);
        }
        setBackground(scene.backgroundFile);
        stepIndex = 0;
        stepFrame = 0;
        frameAccumulator = 0f;
        completed = false;
        enterNextStep();
    }

    public boolean update(float delta, boolean advancePressed, boolean skipPressed) {
        if (scene == null || completed) return true;
        if (skipPressed) {
            completed = true;
            return true;
        }

        CutsceneStep current = currentStep();
        if (advancePressed && current != null && current.type == CutsceneStep.Type.DIALOGUE) {
            if (visibleCharacters < dialogue.length()) {
                visibleCharacters = dialogue.length();
            } else {
                enterNextStep();
            }
        }

        frameAccumulator += Math.max(0f, Math.min(delta, 0.1f)) * 60f;
        while (frameAccumulator >= 1f && !completed) {
            updateFrame();
            frameAccumulator -= 1f;
        }
        return completed;
    }

    private void updateFrame() {
        CutsceneStep step = currentStep();
        if (step == null) {
            completed = true;
            return;
        }

        for (ActorRuntime actor : actors.values()) actor.animationTime += 1f / 60f;

        if (step.type == CutsceneStep.Type.DIALOGUE) {
            dialogueFrames++;
            typewriterAccumulator += TYPEWRITER_SPEED / 60f;
            int reveal = (int) typewriterAccumulator;
            if (reveal > visibleCharacters) visibleCharacters = Math.min(dialogue.length(), reveal);
            int readableFrames = (int) Math.ceil(dialogue.length() * 60f / TYPEWRITER_SPEED) + 30;
            if (dialogueFrames >= Math.max(step.durationFrames, readableFrames)) enterNextStep();
            return;
        }

        stepFrame++;
        if (step.type == CutsceneStep.Type.MOVE) {
            ActorRuntime actor = actors.get(step.actorId);
            if (actor != null) {
                float t = Math.min(1f, (float) stepFrame / step.durationFrames);
                actor.x = actorMoveFromX + (step.x - actorMoveFromX) * t;
                actor.y = actorMoveFromY + (step.y - actorMoveFromY) * t;
            }
        } else if (step.type == CutsceneStep.Type.FADE) {
            float t = Math.min(1f, (float) stepFrame / step.durationFrames);
            fadeAlpha = step.fromAlpha + (step.toAlpha - step.fromAlpha) * t;
        } else if (step.type == CutsceneStep.Type.SHAKE) {
            shakeOffset = (float) Math.sin(stepFrame * 2.35f) * 2.6f;
        } else if (step.type == CutsceneStep.Type.GLOW) {
            glowFrames = Math.max(0, step.durationFrames - stepFrame);
        }

        if (stepFrame >= step.durationFrames) {
            if (step.type == CutsceneStep.Type.SHAKE) shakeOffset = 0f;
            if (step.type == CutsceneStep.Type.GLOW) { glowFrames = 0; glowActor = null; }
            enterNextStep();
        }
    }

    private float actorMoveFromX, actorMoveFromY;

    private CutsceneStep currentStep() {
        return activeStep;
    }

    /** Executa acoes instantaneas ate encontrar uma acao com duracao ou dialogo. */
    private void enterNextStep() {
        while (scene != null && stepIndex < scene.getSteps().size()) {
            CutsceneStep step = scene.getSteps().get(stepIndex++);
            activeStep = step;
            stepFrame = 0;
            switch (step.type) {
                case BACKGROUND:
                    setBackground(step.backgroundFile);
                    break;
                case SHOW_ACTOR: {
                    ActorRuntime actor = actors.get(step.actorId);
                    if (actor != null) actor.visible = true;
                    break;
                }
                case HIDE_ACTOR: {
                    ActorRuntime actor = actors.get(step.actorId);
                    if (actor != null) actor.visible = false;
                    break;
                }
                case ANIMATE: {
                    ActorRuntime actor = actors.get(step.actorId);
                    if (actor != null) {
                        actor.animationRow = Math.max(0, Math.min(7, step.animationRow));
                        actor.animationTime = 0f;
                    }
                    break;
                }
                case DIALOGUE:
                    speaker = step.speaker == null ? "NARRADOR" : step.speaker;
                    dialogue = step.text == null ? "" : step.text;
                    visibleCharacters = 0;
                    dialogueFrames = 0;
                    typewriterAccumulator = 0f;
                    setPortrait(step.portraitFile);
                    return;
                case MOVE: {
                    ActorRuntime actor = actors.get(step.actorId);
                    if (actor != null) {
                        actorMoveFromX = actor.x;
                        actorMoveFromY = actor.y;
                        return;
                    }
                    break;
                }
                case WAIT:
                    return;
                case SHAKE:
                    shakeOffset = 0f;
                    return;
                case FADE:
                    fadeAlpha = step.fromAlpha;
                    return;
                case GLOW:
                    glowActor = step.actorId;
                    glowFrames = step.durationFrames;
                    return;
                default:
                    break;
            }
        }
        activeStep = null;
        completed = true;
    }

    private void setBackground(String file) {
        if (file == null || file.equals(activeBackground)) return;
        if (backgroundTexture != null) {
            backgroundTexture.dispose();
            backgroundTexture = null;
        }
        activeBackground = file;
        if (!"school".equals(file) && Gdx.files.internal(file).exists()) {
            try {
                backgroundTexture = new Texture(Gdx.files.internal(file));
                backgroundTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            } catch (Exception e) {
                Gdx.app.error("KaiVsMultiverse", "Falha ao carregar fundo " + file, e);
            }
        }
    }

    private void setPortrait(String file) {
        String resolved = file;
        if (resolved == null || resolved.isEmpty()) {
            if ("AYLA".equalsIgnoreCase(speaker)) resolved = "portrait_ayla.png";
            else if ("KAI".equalsIgnoreCase(speaker)) resolved = "portrait_kai.png";
            else resolved = "";
        }
        if (resolved.equals(activePortrait)) return;
        if (portraitTexture != null) {
            portraitTexture.dispose();
            portraitTexture = null;
        }
        activePortrait = resolved;
        if (!resolved.isEmpty() && Gdx.files.internal(resolved).exists()) {
            try {
                portraitTexture = new Texture(Gdx.files.internal(resolved));
                portraitTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            } catch (Exception e) {
                Gdx.app.error("KaiVsMultiverse", "Falha ao carregar retrato " + resolved, e);
            }
        }
    }

    public void render(ShapeRenderer shape, SpriteBatch batch, BitmapFont font,
                       GlyphLayout layout, SceneRenderer scenes, float sceneTime) {
        if (scene == null) return;
        float offsetX = shakeOffset;

        // Fundo procedural quando a imagem opcional nao existe.
        shape.begin(ShapeRenderer.ShapeType.Filled);
        if (backgroundTexture == null) {
            if ("school".equals(activeBackground)) drawSchoolBackground(shape, sceneTime);
            else scenes.draw(shape, scene.fallbackScene, sceneTime);
        } else {
            shape.setColor(.015f, .012f, .035f, 1f);
            shape.rect(0, 0, WORLD_W, WORLD_H);
        }
        shape.end();

        batch.begin();
        if (backgroundTexture != null) batch.draw(backgroundTexture, offsetX, 0, WORLD_W, WORLD_H);
        batch.end();

        shape.begin(ShapeRenderer.ShapeType.Filled);
        for (ActorRuntime actor : actors.values()) {
            if (!actor.visible) continue;
            if (actor.definition.id.equals(glowActor) && glowFrames > 0) {
                shape.setColor(.98f, .66f, .34f, .25f);
                shape.circle(actor.x + 26f + offsetX, actor.y + actor.definition.drawHeight * .53f,
                    28f + (float) Math.sin(sceneTime * 9f) * 3f);
                shape.setColor(.98f, .80f, .52f, .28f);
                shape.circle(actor.x + 26f + offsetX, actor.y + actor.definition.drawHeight * .53f, 17f);
            }
            if (actor.sprite == null) drawActorPlaceholder(shape, actor, offsetX);
        }
        // Caixa de dialogo.
        shape.setColor(.012f, .010f, .035f, .91f);
        shape.rect(0, 0, WORLD_W, 62);
        shape.setColor(.91f, .64f, .25f, 1f);
        shape.rect(0, 62, WORLD_W, 1.2f);
        shape.end();

        batch.begin();
        for (ActorRuntime actor : actors.values()) {
            if (!actor.visible || actor.sprite == null) continue;
            TextureRegion frame = actor.sprite.frameForAnimation(actor.animationRow, actor.animationTime);
            float h = actor.definition.drawHeight;
            float w = h * actor.sprite.aspectRatio();
            float x = actor.x + offsetX;
            if (actor.definition.facingRight) batch.draw(frame, x, actor.y, w, h);
            else batch.draw(frame, x + w, actor.y, -w, h);
        }
        if (portraitTexture != null) batch.draw(portraitTexture, 14, 8, 46, 46);
        font.setColor(Color.WHITE);
        font.getData().setScale(.68f);
        font.draw(batch, scene.title.toUpperCase(), 12, WORLD_H - 9);
        font.getData().setScale(.72f);
        font.draw(batch, speaker, 72, 48);
        drawWrapped(batch, font, layout,
            dialogue.substring(0, Math.min(visibleCharacters, dialogue.length())), 72, 31, 294, 12.5f);
        font.getData().setScale(.55f);
        font.draw(batch, "ENTER/ESPACO: AVANCAR     TAB: PULAR", 72, 8);
        font.getData().setScale(.65f);
        batch.end();

        if (fadeAlpha > 0f) {
            shape.begin(ShapeRenderer.ShapeType.Filled);
            shape.setColor(0f, 0f, 0f, Math.max(0f, Math.min(1f, fadeAlpha)));
            shape.rect(0, 0, WORLD_W, WORLD_H);
            shape.end();
        }
    }

    private void drawActorPlaceholder(ShapeRenderer shape, ActorRuntime actor, float offsetX) {
        float x = actor.x + offsetX;
        shape.setColor(.18f, .15f, .27f, 1f);
        shape.rect(x + 10, actor.y + 10, 30, 38);
        shape.setColor(.92f, .70f, .58f, 1f);
        shape.circle(x + 25, actor.y + 57, 15);
        shape.setColor(.20f, .12f, .12f, 1f);
        shape.rect(x + 11, actor.y + 66, 28, 5);
    }

    private void drawSchoolBackground(ShapeRenderer shape, float time) {
        shape.setColor(.40f, .62f, .75f, 1f);
        shape.rect(0, 0, WORLD_W, WORLD_H);
        shape.setColor(.72f, .80f, .83f, 1f);
        shape.rect(0, 84, WORLD_W, 92);
        shape.setColor(.22f, .30f, .37f, 1f);
        shape.rect(0, 72, WORLD_W, 14);
        shape.setColor(.85f, .88f, .86f, 1f);
        for (int x = 24; x < 370; x += 58) shape.rect(x, 112, 28, 30);
        shape.setColor(.30f, .44f, .55f, 1f);
        for (int x = 24; x < 370; x += 58) shape.rect(x + 3, 115, 22, 24);
        shape.setColor(.72f, .50f, .31f, 1f);
        shape.rect(0, 0, WORLD_W, 72);
        shape.setColor(.93f, .83f, .64f, 1f);
        shape.rect(0, 70, WORLD_W, 2);
        shape.rect(192, 0, 1.5f, 70);
        shape.circle(192, 36, 16);
        shape.setColor(.86f, .76f, .58f, 1f);
        shape.circle(192, 36, 13);
        shape.setColor(.95f, .91f, .78f, 1f);
        shape.rect(14, 16, 66, 2);
        shape.rect(304, 16, 66, 2);
        for (int i = 0; i < 7; i++) {
            float x = (i * 61 + (time * 7f) % 61f);
            shape.setColor(.88f, .88f, .80f, .45f);
            shape.rect(x, 74 + (i % 2) * 3, 18, 1);
        }
    }

    private void drawWrapped(SpriteBatch batch, BitmapFont font, GlyphLayout layout,
                             String text, float x, float y, float maxWidth, float lineHeight) {
        if (text == null || text.isEmpty()) return;
        String[] words = text.split(" ");
        String line = "";
        int row = 0;
        for (String word : words) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            layout.setText(font, candidate);
            if (layout.width > maxWidth && !line.isEmpty()) {
                font.draw(batch, line, x, y - row * lineHeight);
                row++;
                line = word;
                if (row >= 2) break;
            } else {
                line = candidate;
            }
        }
        if (!line.isEmpty() && row < 2) font.draw(batch, line, x, y - row * lineHeight);
    }

    public boolean isCompleted() { return completed; }
    public String getSceneId() { return scene == null ? "" : scene.id; }

    public void clear() {
        for (ActorRuntime actor : actors.values()) if (actor.sprite != null) actor.sprite.dispose();
        actors.clear();
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (portraitTexture != null) portraitTexture.dispose();
        backgroundTexture = null;
        portraitTexture = null;
        activeBackground = null;
        activePortrait = null;
        scene = null;
        activeStep = null;
        completed = false;
    }

    public void dispose() { clear(); }
}
