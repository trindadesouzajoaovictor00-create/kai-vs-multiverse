package com.meujogo.fighter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Conteudo das primeiras tres cutscenes da campanha. */
public final class CutsceneLibrary {
    private CutsceneLibrary() {}

    public static Cutscene prologue() {
        List<CutsceneActor> actors = Arrays.asList(
            new CutsceneActor("kai", "kai.png", "portrait_kai.png", 56, 62, 94, true),
            new CutsceneActor("ayla", "ayla.png", "portrait_ayla.png", 214, 62, 94, false)
        );
        List<CutsceneStep> steps = new ArrayList<CutsceneStep>();
        steps.add(CutsceneStep.background("school", 0));
        steps.add(CutsceneStep.fade(1f, 0f, 24));
        steps.add(CutsceneStep.show("kai"));
        steps.add(CutsceneStep.animate("kai", 3));
        steps.add(CutsceneStep.waitFrames(24));
        steps.add(CutsceneStep.dialogue("COLEGA", "De novo em ultimo, Kai Fracasso?", null));
        steps.add(CutsceneStep.dialogue("KAI", "Pelo menos sou consistente.", "portrait_kai.png"));
        steps.add(CutsceneStep.show("ayla"));
        steps.add(CutsceneStep.animate("ayla", 5));
        steps.add(CutsceneStep.glow("ayla", 34));
        steps.add(CutsceneStep.dialogue("AYLA", "Voce nao perde, Kai. Voce ainda esta aprendendo.", "portrait_ayla.png"));
        steps.add(CutsceneStep.animate("ayla", 6));
        steps.add(CutsceneStep.dialogue("AYLA", "Fica com meu lenco. Lembre do que eu disse.", "portrait_ayla.png"));
        steps.add(CutsceneStep.animate("kai", 0));
        steps.add(CutsceneStep.dialogue("KAI", "Um dia vou provar que voce tem razao.", "portrait_kai.png"));
        steps.add(CutsceneStep.fade(0f, 1f, 24));
        return new Cutscene("PROLOGUE", "O LENCO BRANCO", "school", 0, actors, steps);
    }

    public static Cutscene summoning() {
        List<CutsceneActor> actors = Arrays.asList(
            new CutsceneActor("kai", "kai.png", "portrait_kai.png", 54, 62, 96, true),
            new CutsceneActor("ayla", "ayla.png", "portrait_ayla.png", 216, 62, 96, false)
        );
        List<CutsceneStep> steps = new ArrayList<CutsceneStep>();
        steps.add(CutsceneStep.background("arena_eixo.png", 0));
        steps.add(CutsceneStep.fade(1f, 0f, 28));
        steps.add(CutsceneStep.show("kai"));
        steps.add(CutsceneStep.show("ayla"));
        steps.add(CutsceneStep.animate("kai", 0));
        steps.add(CutsceneStep.animate("ayla", 0));
        steps.add(CutsceneStep.glow("ayla", 36));
        steps.add(CutsceneStep.dialogue("NARRADOR", "Sete universos receberam uma convocacao.", null));
        steps.add(CutsceneStep.dialogue("VOZ", "O torneio decidira quais mundos sobrevivem.", null));
        steps.add(CutsceneStep.dialogue("KAI", "Nosso universo tambem esta na lista.", "portrait_kai.png"));
        steps.add(CutsceneStep.dialogue("AYLA", "Entao nao vamos deixar que decidam por nos.", "portrait_ayla.png"));
        steps.add(CutsceneStep.dialogue("AYLA", "Eu acredito em voce, Kai.", "portrait_ayla.png"));
        steps.add(CutsceneStep.fade(0f, 1f, 24));
        return new Cutscene("SUMMONING", "A CONVOCACAO", "arena_eixo.png", 0, actors, steps);
    }

    public static Cutscene rustyIntro() {
        List<CutsceneActor> actors = Arrays.asList(
            new CutsceneActor("kai", "kai.png", "portrait_kai.png", 42, 62, 94, true),
            new CutsceneActor("rusty", "rusty.png", "portrait_rusty.png", 246, 62, 94, false),
            new CutsceneActor("ayla", "ayla.png", "portrait_ayla.png", 153, 62, 86, true)
        );
        List<CutsceneStep> steps = new ArrayList<CutsceneStep>();
        steps.add(CutsceneStep.background("arena_cinzas.png", 1));
        steps.add(CutsceneStep.fade(1f, 0f, 24));
        steps.add(CutsceneStep.show("kai"));
        steps.add(CutsceneStep.show("rusty"));
        steps.add(CutsceneStep.animate("kai", 0));
        steps.add(CutsceneStep.animate("rusty", 0));
        steps.add(CutsceneStep.dialogue("RUSTY", "Aqui, so os fortes sobrevivem.", "portrait_rusty.png"));
        steps.add(CutsceneStep.dialogue("RUSTY", "Preciso levar agua e comida ao meu acampamento.", "portrait_rusty.png"));
        steps.add(CutsceneStep.dialogue("KAI", "Eu perco bastante. E ainda estou aqui.", "portrait_kai.png"));
        steps.add(CutsceneStep.show("ayla"));
        steps.add(CutsceneStep.animate("ayla", 0));
        steps.add(CutsceneStep.glow("ayla", 36));
        steps.add(CutsceneStep.dialogue("AYLA", "Continue tentando. Eu acredito em voce.", "portrait_ayla.png"));
        steps.add(CutsceneStep.hide("ayla"));
        steps.add(CutsceneStep.dialogue("RUSTY", "Voce ri demais para quem esta prestes a perder.", "portrait_rusty.png"));
        steps.add(CutsceneStep.fade(0f, 1f, 24));
        return new Cutscene("RUSTY_INTRO", "CINZAS", "arena_cinzas.png", 1, actors, steps);
    }
    /** Cena apos a primeira vitoria: Rusty respeita Kai e revela a torre do Eixo. */
    public static Cutscene rustyAfter(String learnedMoveName) {
        List<CutsceneActor> actors = Arrays.asList(
            new CutsceneActor("kai", "kai.png", "portrait_kai.png", 58, 62, 94, true),
            new CutsceneActor("rusty", "rusty.png", "portrait_rusty.png", 238, 62, 94, false)
        );
        List<CutsceneStep> steps = new ArrayList<CutsceneStep>();
        steps.add(CutsceneStep.background("arena_cinzas.png", 1));
        steps.add(CutsceneStep.fade(1f, 0f, 24));
        steps.add(CutsceneStep.show("kai"));
        steps.add(CutsceneStep.show("rusty"));
        steps.add(CutsceneStep.animate("kai", 0));
        steps.add(CutsceneStep.animate("rusty", 0));
        steps.add(CutsceneStep.waitFrames(18));
        steps.add(CutsceneStep.dialogue("RUSTY", "Voce venceu. Mas nao foi porque bateu mais forte.", "portrait_rusty.png"));
        steps.add(CutsceneStep.dialogue("KAI", "Acho que foi porque eu continuei tentando entender.", "portrait_kai.png"));
        steps.add(CutsceneStep.dialogue("RUSTY", "No meu mundo, eu luto para levar agua e comida ao meu acampamento.", "portrait_rusty.png"));
        steps.add(CutsceneStep.dialogue("RUSTY", "A Ayla de Cinzas lidera aquele lugar. Foi ela quem me convenceu a entrar no torneio.", "portrait_rusty.png"));
        steps.add(CutsceneStep.dialogue("RUSTY", "Eu a trato com rispidez porque tenho medo de me apegar e perder mais alguem.", "portrait_rusty.png"));
        steps.add(CutsceneStep.dialogue("KAI", "Entao voce tambem tem alguem por quem continuar.", "portrait_kai.png"));
        steps.add(CutsceneStep.dialogue("RUSTY", "Tenho. E voce me lembrou que proteger os outros nao exige abandonar a esperanca.", "portrait_rusty.png"));
        if (learnedMoveName != null && !learnedMoveName.trim().isEmpty()) {
            steps.add(CutsceneStep.dialogue("KAI", "Tambem aprendi " + learnedMoveName + " com o que aconteceu nesta luta.", "portrait_kai.png"));
        }
        steps.add(CutsceneStep.dialogue("RUSTY", "Mas escute: quem organiza isso quer algo maior do que um campeao.", "portrait_rusty.png"));
        steps.add(CutsceneStep.dialogue("KAI", "O que voce descobriu?", "portrait_kai.png"));
        steps.add(CutsceneStep.dialogue("RUSTY", "O sinal que abriu o torneio veio de uma torre no Eixo. Vi alguem observando de la.", "portrait_rusty.png"));
        steps.add(CutsceneStep.dialogue("RUSTY", "A figura tinha o seu rosto.", "portrait_rusty.png"));
        steps.add(CutsceneStep.dialogue("KAI", "Entao e la que vou encontrar as respostas. Obrigado, Rusty.", "portrait_kai.png"));
        steps.add(CutsceneStep.dialogue("RUSTY", "Nao agradeca ainda. Descubra o que querem fazer com nossos mundos.", "portrait_rusty.png"));
        steps.add(CutsceneStep.fade(0f, 1f, 24));
        return new Cutscene("RUSTY_AFTER", "O QUE RESTA DA ESPERANCA", "arena_cinzas.png", 1, actors, steps);
    }

}
