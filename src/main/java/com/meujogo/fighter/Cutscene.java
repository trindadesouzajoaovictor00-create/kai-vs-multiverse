package com.meujogo.fighter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Dados de uma cena: fundo, elenco e sequencia de acoes. */
public final class Cutscene {
    public final String id;
    public final String title;
    public final String backgroundFile;
    public final int fallbackScene;
    private final List<CutsceneActor> actors;
    private final List<CutsceneStep> steps;

    public Cutscene(String id, String title, String backgroundFile, int fallbackScene,
                    List<CutsceneActor> actors, List<CutsceneStep> steps) {
        if (id == null || title == null) throw new IllegalArgumentException("Cutscene sem id ou titulo");
        this.id = id;
        this.title = title;
        this.backgroundFile = backgroundFile;
        this.fallbackScene = fallbackScene;
        this.actors = new ArrayList<CutsceneActor>(actors == null
            ? Collections.<CutsceneActor>emptyList() : actors);
        this.steps = new ArrayList<CutsceneStep>(steps == null
            ? Collections.<CutsceneStep>emptyList() : steps);
    }

    public List<CutsceneActor> getActors() { return Collections.unmodifiableList(actors); }
    public List<CutsceneStep> getSteps() { return Collections.unmodifiableList(steps); }
}
