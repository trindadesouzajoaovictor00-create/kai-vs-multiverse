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


    /** Introducao de Lyra: a prodigio que confundiu perfeicao com ausencia de medo. */
    public static Cutscene lyraIntro() {
        return characterScene("LYRA_INTRO", "A LUZ QUE NAO PODE FALHAR",
            "arena_aeloria.png", 2, "lyra", "lyra.png", "portrait_lyra.png",
            new String[][] {
                {"LYRA", "Aeloria permanece de pe porque seus guardioes nunca recuam."},
                {"LYRA", "Treinei desde crianca. Nunca perdi um duelo, nunca deixei a luz falhar."},
                {"KAI", "E o que acontece quando voce erra pela primeira vez?"},
                {"LYRA", "Ayla, minha companheira de armas, diz que tenho medo de falhar. Ela confunde cautela com fraqueza."},
                {"KAI", "Talvez ela so queira que voce nao precise ser perfeita o tempo todo."},
                {"LYRA", "Chega. Que a luz revele se sua esperanca resiste a minha magia."}
            }, true);
    }

    /** Pos-vitoria de Lyra: sua primeira derrota abre espaco para ouvir Ayla. */
    public static Cutscene lyraAfter(String learnedMoveName) {
        return characterScene("LYRA_AFTER", "A PRIMEIRA QUEDA",
            "arena_aeloria.png", 2, "lyra", "lyra.png", "portrait_lyra.png",
            withLearnedMove(new String[][] {
                {"LYRA", "Eu perdi... Passei a vida inteira sem conhecer essa sensacao."},
                {"KAI", "Voce caiu, mas levantou. Isso nao apaga o que voce sabe fazer."},
                {"LYRA", "Ayla tentou me dizer isso tantas vezes. Eu chamava os conselhos dela de fraqueza."},
                {"KAI", "Errar nao torna voce menos capaz. So mostra onde ainda pode aprender."},
                {"LYRA", "Quando voltar a Aeloria, vou ouvi-la. Nao preciso transformar cada duvida em vergonha."},
                {"LYRA", "A voz do torneio vinha do Eixo. Ela conhecia meus medos antes mesmo de eu falar deles."}
            }, learnedMoveName), false);
    }

    /** Introducao de Volt: a busca por poder acabou escondendo sua identidade. */
    public static Cutscene voltIntro() {
        return characterScene("VOLT_INTRO", "O RITMO DE NEON-9",
            "arena_neon9.png", 3, "volt", "volt.png", "portrait_volt.png",
            new String[][] {
                {"VOLT", "Volt na area! Neon-9 nao dorme, nao espera e muito menos pega leve."},
                {"VOLT", "Eu era o mais lento da equipe. Entao troquei pecas, comprei implantes e virei outra coisa."},
                {"KAI", "E voce gosta dessa outra coisa?"},
                {"VOLT", "Minha amiga Ayla, hacker da cidade, dizia que eu estava deixando de ser eu mesmo."},
                {"VOLT", "Afastei ela. Nao queria que ninguem visse que eu ainda tinha medo de ser fraco."},
                {"KAI", "Talvez ela quisesse ver voce, nao o equipamento."},
                {"VOLT", "Depois da luta voce pode dar sua palestra. Tenta acompanhar!"}
            }, true);
    }

    /** Pos-vitoria de Volt: ele escolhe recuperar a propria voz. */
    public static Cutscene voltAfter(String learnedMoveName) {
        return characterScene("VOLT_AFTER", "ALEM DAS PECAS",
            "arena_neon9.png", 3, "volt", "volt.png", "portrait_volt.png",
            withLearnedMove(new String[][] {
                {"VOLT", "Voce leu meu ritmo em vez de tentar correr mais que ele. Isso foi irritante... e bom."},
                {"KAI", "Eu precisava entender o movimento, nao copiar a velocidade."},
                {"VOLT", "Passei tanto tempo tentando parecer invencivel que esqueci por que comecei a lutar."},
                {"VOLT", "Ayla ainda deve estar tentando invadir meus canais. Acho que vou atender da proxima vez."},
                {"KAI", "Ela provavelmente so quer saber se voce esta bem."},
                {"VOLT", "A transmissao do torneio tinha dados de todos os meus golpes, ate dos que nunca mostrei."},
                {"VOLT", "Alguem esta estudando voce tambem. A proxima pista aponta para o Eixo."}
            }, learnedMoveName), false);
    }

    /** Introducao de Xerr: um observador que nunca conheceu uma Ayla. */
    public static Cutscene xerrIntro() {
        return characterScene("XERR_INTRO", "A CURIOSIDADE DO VAZIO",
            "arena_vazio.png", 4, "xerr", "xerr.png", "portrait_xerr.png",
            new String[][] {
                {"XERR", "Eu sou Xerr. Aqui, distancia e direcao sao apenas sugestoes."},
                {"KAI", "Por que entrou no torneio? O que quer salvar?"},
                {"XERR", "Salvar? No meu universo nunca existiu alguem como sua Ayla. Nao conheco esse tipo de vinculo."},
                {"XERR", "Observei voces. Quando falam de alguem importante, suas decisoes mudam."},
                {"KAI", "Ter alguem por quem lutar nao significa que voce precise ter todas as respostas."},
                {"XERR", "Entao lutarei para descobrir. A presenca atras dos portais tambem desperta minha curiosidade."}
            }, true);
    }

    /** Pos-vitoria de Xerr: nasce uma motivacao que antes nao existia. */
    public static Cutscene xerrAfter(String learnedMoveName) {
        return characterScene("XERR_AFTER", "ALGO ALEM DO VAZIO",
            "arena_vazio.png", 4, "xerr", "xerr.png", "portrait_xerr.png",
            withLearnedMove(new String[][] {
                {"XERR", "Interessante. Eu esperava encontrar forca, mas encontrei uma escolha repetida."},
                {"KAI", "Eu continuo porque ainda posso fazer algo, mesmo sem saber se vou vencer."},
                {"XERR", "Entao talvez motivacao nao seja uma coisa que se nasce tendo. Talvez possa ser descoberta."},
                {"KAI", "Voce nao precisa copiar o que sente. Pode encontrar sua propria razao."},
                {"XERR", "Vi a figura do Eixo dobrar o espaco ao redor de si. Ela nunca erra, mas parece evitar olhar para algo."},
                {"XERR", "Agora quero descobrir por que alguem que nunca erra tem tanto medo."}
            }, learnedMoveName), false);
    }

    /** Introducao de Kai-Ame: a versao que deixou a dor definir seu corpo. */
    public static Cutscene kaiAmeIntro() {
        return characterScene("KAIAME_INTRO", "A PEDRA E A FERIDA",
            "arena_ametista.png", 5, "kaiame", "kaiame.png", "portrait_kaiame.png",
            new String[][] {
                {"KAI-AME", "Olhe bem para mim. Eu sou o que voce poderia ter se deixasse de perder."},
                {"KAI", "Voce tem o meu rosto, mas nao parece estar em paz."},
                {"KAI-AME", "Eu perdi minha Ayla. Depois encontrei a pedra de Ametista. Ela transformou meu corpo em arma."},
                {"KAI-AME", "Cada forma me deu mais poder. Cada transformacao levou um pouco de quem eu era."},
                {"KAI", "Voce quer trazer Ayla de volta?"},
                {"KAI-AME", "Quero. Zenith prometeu que o torneio pode corrigir qualquer perda."},
                {"KAI", "Apagar outros mundos nao vai devolver o seu. Eu nao vou deixar isso acontecer."},
                {"KAI-AME", "Entao prove que sua esperanca aguenta olhar para o que voce pode se tornar."}
            }, true);
    }

    /** Pos-vitoria de Kai-Ame: a rivalidade vira alianca, sem apagar a perda. */
    public static Cutscene kaiAmeAfter(String learnedMoveName) {
        return characterScene("KAIAME_AFTER", "O QUE A PEDRA NAO PODE DEVOLVER",
            "arena_ametista.png", 5, "kaiame", "kaiame.png", "portrait_kaiame.png",
            withLearnedMove(new String[][] {
                {"KAI-AME", "Eu perdi... e voce ainda escolheu continuar sem se tornar igual a mim."},
                {"KAI", "Eu nao sei como consertar o que aconteceu com voce. Mas nao precisa enfrentar isso sozinho."},
                {"KAI-AME", "A pedra me deu formas para lutar, mas nao trouxe Ayla de volta. Eu esqueci quem eu era antes dela."},
                {"KAI-AME", "Ainda quero encontra-la. Mas destruir outros universos nao vai fazer isso acontecer."},
                {"KAI", "Entao vamos impedir Zenith e encontrar outro caminho."},
                {"KAI-AME", "Eu vou com voce. Minha pedra pode abrir passagem, mas voce decide o que fazer depois."},
                {"KAI-AME", "Zenith deixou uma copia sombria sua vigiando o corredor do Eixo. Ela registra cada movimento dos candidatos."},
                {"KAI", "Entao vamos passar por essa sombra juntos."}
            }, learnedMoveName), true);
    }

    /** A sombra e um teste criado por Zenith, nao um universo em disputa. */
    public static Cutscene sombrio2Intro() {
        return characterScene("SOMBRIO2_INTRO", "O ESPELHO DO EIXO",
            "arena_sombrias.png", 7, "sombrio2", "sombrio2.png", "portrait_sombrio2.png",
            new String[][] {
                {"NARRADOR", "No corredor entre as arenas, uma sombra se desprende da torre."},
                {"SOMBRIO2", "Nao sou um universo. Sou o registro que Zenith construiu observando voce."},
                {"KAI", "Entao voce e uma copia minha."},
                {"SOMBRIO2", "Sou o que ele aprendeu: seus golpes, suas falhas e cada tentativa de se adaptar."},
                {"KAI", "Conhecer meus movimentos nao significa entender por que continuo."},
                {"SOMBRIO2", "Vamos testar essa diferenca."}
            }, true);
    }

    /** Pos-vitoria do espelho: a sombra entrega a ultima pista sobre Zenith. */
    public static Cutscene sombrio2After(String learnedMoveName) {
        return characterScene("SOMBRIO2_AFTER", "UM REGISTRO INCOMPLETO",
            "arena_sombrias.png", 7, "sombrio2", "sombrio2.png", "portrait_sombrio2.png",
            withLearnedMove(new String[][] {
                {"SOMBRIO2", "Inconsistencia. Seus padroes mudam durante o combate."},
                {"KAI", "Eu aprendo. Nao sou uma lista de movimentos que pode ser arquivada."},
                {"SOMBRIO2", "Zenith possui todos os meus registros. Conhece cada golpe que voce mostrou."},
                {"KAI", "Entao ele conhece meus golpes. Ainda nao sabe o que vou escolher fazer."},
                {"SOMBRIO2", "Acesso ao centro do Eixo liberado. Registro final: persistencia nao prevista."}
            }, learnedMoveName), false);
    }

    /** Revelacao de Zenith e abertura da luta final de tres fases. */
    public static Cutscene zenithIntro() {
        return characterScene("ZENITH_INTRO", "KAI PRIME",
            "arena_eixo.png", 6, "zenith", "zenith.png", "portrait_zenith.png",
            new String[][] {
                {"ZENITH", "Kai. Voce chegou ate mim porque transformou cada derrota em aprendizado."},
                {"KAI", "Voce organizou o torneio. Fez mundos inteiros lutarem uns contra os outros."},
                {"ZENITH", "Sou Kai Prime. Adaptei todos os poderes e nunca perdi uma luta."},
                {"ZENITH", "Minha Ayla se foi por algo que nenhum combate poderia impedir. Eu nao consegui aceitar."},
                {"ZENITH", "Vou fundir os universos em um so. Sem separacoes, sem incerteza, sem novas perdas."},
                {"KAI", "Voce chama isso de salvacao, mas esta tirando de todos o direito de existir."},
                {"ZENITH", "Eu me tornei perfeito para nunca mais sentir aquela impotencia."},
                {"KAI", "Eu perco bastante. E ainda estou aqui. Nao preciso ser perfeito para continuar."},
                {"ZENITH", "Entao mostre se essa escolha resiste ao poder de todas as suas possibilidades."}
            }, true);
    }

    /** Pos-vitoria de Zenith; o epilogo existente continua responsavel pelo final feliz. */
    public static Cutscene zenithAfter() {
        return characterScene("ZENITH_AFTER", "A ULTIMA ESCOLHA",
            "arena_eixo.png", 6, "zenith", "zenith.png", "portrait_zenith.png",
            new String[][] {
                {"ZENITH", "Voce venceu... mesmo aceitando que poderia perder."},
                {"KAI", "Eu aceitei que uma derrota nao precisa ser o fim. Isso nao me impede de tentar."},
                {"ZENITH", "Eu queria construir um mundo onde ninguem sentisse o que eu senti."},
                {"KAI", "Mas para isso voce tirou de todos a chance de escolher e continuar."},
                {"ZENITH", "Ainda nao sei como viver com uma perda que nao posso corrigir."},
                {"KAI", "Talvez comece deixando cada mundo viver a propria historia."},
                {"ZENITH", "Entao... que a escolha deles seja devolvida."}
            }, false);
    }

    private static Cutscene characterScene(String id, String title, String backgroundFile,
                                           int fallbackScene, String rivalId, String rivalSprite,
                                           String rivalPortrait, String[][] dialogue, boolean dramatic) {
        List<CutsceneActor> actors = Arrays.asList(
            new CutsceneActor("kai", "kai.png", "portrait_kai.png", 28, 62, 94, true),
            new CutsceneActor(rivalId, rivalSprite, rivalPortrait, 286, 62, 94, false)
        );
        List<CutsceneStep> steps = new ArrayList<CutsceneStep>();
        steps.add(CutsceneStep.background(backgroundFile, fallbackScene));
        steps.add(CutsceneStep.fade(1f, 0f, 24));
        steps.add(CutsceneStep.show("kai"));
        steps.add(CutsceneStep.show(rivalId));
        steps.add(CutsceneStep.animate("kai", 0));
        steps.add(CutsceneStep.animate(rivalId, 0));
        steps.add(CutsceneStep.move("kai", 54, 62, 20));
        steps.add(CutsceneStep.move(rivalId, 232, 62, 20));
        steps.add(dramatic ? CutsceneStep.glow(rivalId, 32) : CutsceneStep.waitFrames(18));
        for (String[] line : dialogue) {
            if ("!SHAKE".equals(line[0])) {
                steps.add(CutsceneStep.shake(8));
                continue;
            }
            if ("!GLOW".equals(line[0])) {
                steps.add(CutsceneStep.glow(rivalId, 28));
                continue;
            }
            String speaker = line[0];
            String portrait = "KAI".equals(speaker) ? "portrait_kai.png"
                : "NARRADOR".equals(speaker) ? null : rivalPortrait;
            steps.add(CutsceneStep.dialogue(speaker, line[1], portrait));
        }
        steps.add(CutsceneStep.fade(0f, 1f, 24));
        return new Cutscene(id, title, backgroundFile, fallbackScene, actors, steps);
    }

    private static String[][] withLearnedMove(String[][] dialogue, String learnedMoveName) {
        if (learnedMoveName == null || learnedMoveName.trim().isEmpty()) return dialogue;
        String[][] extended = Arrays.copyOf(dialogue, dialogue.length + 1);
        extended[dialogue.length] = new String[] {
            "KAI", "Tambem aprendi " + learnedMoveName + " com o que aconteceu nesta luta."
        };
        return extended;
    }

}
