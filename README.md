# Kai vs Multiverse

## Atualização de implementação — 06/12/2026

Foi adicionada uma primeira camada funcional de habilidades especiais no combate:
- Cada personagem recebe um perfil de especial com nome, dano, alcance, área vertical e tempo próprios.
- A barra de energia começa parcialmente carregada, recupera lentamente e é consumida ao usar o especial.
- O jogador 1 ativa com **Q**; o jogador 2 com **Num 0**; a CPU também pode usar especiais.
- A HUD mostra energia e o nome do especial; há um efeito visual de ativação.
- As arenas procedurais foram redesenhadas com mais camadas e elementos ambientais. O Eixo agora tem o anel cósmico, fragmentos de realidades e plataformas; Terras Sombrias tem lua vermelha, espigões e névoa.
- A tela inicial e a apresentação das cenas foram redesenhadas com composição cinematográfica. Quando os PNGs de cutscene existem em assets, o jogo os utiliza; caso contrário, apresenta o cenário procedural.
- A campanha agora termina após a vitória sobre Zenith. Sombrio2 permanece no elenco técnico, sem ser uma luta extra depois do chefe final.

**Validação pendente:** estas alterações foram gravadas no código, mas ainda precisam de gradle clean build e teste jogável no Codespace. Os especiais ainda são uma primeira implementação: não possuem animações exclusivas desenhadas por personagem, áudio, projéteis independentes ou balanceamento validado. As imagens de cutscene que não estiverem versionadas em src/main/assets não aparecerão em outra máquina.

---


Jogo de luta 2D em Java com libGDX, estética de pixel art/anime chibi e narrativa de torneio entre universos.

> **Estado atual:** protótipo jogável em desenvolvimento. Já existem movimentação básica, golpes, vida, rounds, spritesheets, arenas procedurais e uma introdução simples antes da luta. O jogo ainda **não está finalizado**. Este README é também o plano de conclusão e a especificação para quem assumir o desenvolvimento.

- Repositório: https://github.com/trindadesouzajoaovictor00-create/kai-vs-multiverse
- Branch principal: `main`
- Código: Java + libGDX
- Backend desktop: LWJGL3
- Build: Gradle

## 1. Regras obrigatórias para contribuir

1. Antes de alterar qualquer coisa, leia o código e faça uma auditoria do estado real do projeto.
2. Preserve os sprites, a identidade visual, os personagens, a história e as mecânicas já existentes.
3. **Não remova, substitua ou simplifique funcionalidades existentes** para facilitar a implementação.
4. Não faça alterações de aparência ou em sistemas que não sejam necessários para a tarefa.
5. Não use imagens genéricas no lugar dos sprites fornecidos.
6. Faça mudanças pequenas, organizadas e compatíveis com a arquitetura existente.
7. Não declare uma tarefa concluída sem compilar e testar. Informe claramente o que foi testado e o que não foi possível testar.
8. Atualize este README e os checklists conforme as funcionalidades forem realmente concluídas.
9. Não deixe código fictício, botões sem ação, telas falsas ou TODOs apresentados como recursos prontos.
10. Antes de cada grande etapa, crie um commit ou checkpoint. Não faça force-push nem apague histórico.
11. Se encontrar um erro anterior, corrija-o sem quebrar os sistemas que já funcionam.
12. Priorize uma versão completa e estável; não tente implementar tudo em uma única alteração gigantesca.

## 2. Estrutura conhecida

```text
.
├── build.gradle
├── settings.gradle
├── README.md
└── src
    ├── lwjgl3/java/com/meujogo/lwjgl3/
    │   └── Lwjgl3Launcher.java
    └── main
        ├── assets/
        │   ├── kai.png
        │   ├── rusty.png
        │   ├── lyra.png
        │   ├── volt.png
        │   ├── xerr.png
        │   ├── kaiame.png
        │   ├── zenith.png
        │   └── sombrio2.png
        └── java/com/meujogo/fighter/
            ├── Main.java
            ├── Fighter.java
            ├── FighterSprite.java
            └── SceneRenderer.java
```

Os oito PNGs listados já estão versionados em `src/main/assets/`. Não os considere ausentes. Confira dimensões, transparência e organização dos frames antes de modificar o carregamento. O `FighterSprite` atual pressupõe spritesheet em grade de 6 colunas por 8 linhas; valide essa suposição para cada arquivo e corrija o carregador de forma configurável se as folhas forem diferentes, sem deformar os desenhos.

## 3. O que já existe no código (validar antes de confiar)

### Combate e personagens
- Mundo lógico de 384 × 216.
- Atualização com passo fixo de 60 FPS.
- Dois lutadores locais.
- Movimentação horizontal, pulo, agachamento, defesa, soco e chute.
- Hitboxes e hurtboxes retangulares.
- Dano, recuo, hitstun e barra de vida.
- Ataques básicos com startup, frames ativos e recuperação.
- Melhor de três rounds, com 60 segundos por round.
- Spritesheets animados por estado.
- F1 alterna visualização de hitboxes.
- F2 troca o personagem do jogador 2; F3 troca o personagem do jogador 1.
- R reinicia a partida.

### Arenas e introdução
- `SceneRenderer.java` desenha arenas procedurais para Cinzas, Aeloria, Neon-9, Vazio, Ametista, o eixo/universo de Zenith e Terras Sombrias.
- `Main.java` contém uma fase INTRO, diálogos simples por rival e opção de pular com Enter/Espaço.
- A introdução atual dura 240 frames (aproximadamente quatro segundos a 60 FPS).

Esses recursos são uma primeira implementação, não uma versão final. Faça auditoria de bugs, apresentação, transições, balanceamento e integração com a campanha.

## 4. História e universo

A história gira em torno de um torneio entre universos. Cada lutador representa seu próprio universo. A derrota pode levar à destruição do universo derrotado; em caso de empate, os dois universos podem ser destruídos. O tom deve ser sério, com momentos pontuais de humor e personalidade.

### Protagonista: Kai
- Começa como um dos lutadores mais fracos.
- Seu poder é a **adaptação**: durante a luta, consegue copiar temporariamente movimentos do adversário.
- Ao vencer, o movimento copiado que mais utilizou pode ser aprendido permanentemente e entrar em seu repertório.
- A progressão deve fazer o jogador sentir que Kai evolui a cada confronto, sem tornar o combate injusto ou quebrar o balanceamento.

### Antagonista principal: Zenith / Kai Prime
- É uma versão perfeita de Kai.
- Adaptou tudo e nunca perdeu.
- Seu objetivo é fundir os universos.
- A revelação de sua identidade e sua motivação precisam ser construídas ao longo da campanha, com pistas e uma cutscene de revelação.
- É o chefe final e deve oferecer o maior desafio, com padrões e fases próprios.

### Ordem planejada da campanha

| Ordem | Rival | Universo | Identidade |
|---|---|---|---|
| 1 | Rusty | Cinzas | Sobrevivência em um mundo pós-apocalíptico |
| 2 | Lyra | Aeloria | Fantasia medieval, magia e luz |
| 3 | Volt | Neon-9 | Cidade cyberpunk, tecnologia e velocidade |
| 4 | Xerr | Vazio | Ambiente alienígena e distorção da realidade |
| 5 | Kai-Ame | Ametista | Mundo rochoso/cristalino, corpo mutável |
| 6 | Zenith / Kai Prime | Eixo do Multiverso | Arena cósmica e confronto final |

O personagem `sombrio2.png` também existe no elenco técnico atual. Não o remova: descubra sua função planejada no código/projeto e mantenha-o acessível até que seu papel seja definido.

### Golpes copiados planejados

| Rival | Golpes |
|---|---|
| Rusty | Cano Quebrado; Poeira nos Olhos |
| Lyra | Corte de Luz; Passo Arcano |
| Volt | Sequência Relâmpago; Pulso EMP |
| Xerr | Gravidade Zero; Tentáculo Estelar |
| Kai-Ame | Lâmina Roxa; Estilhaço |

Implemente os golpes como habilidades distintas, com efeitos, custos, tempos de recuperação e contrajogo. Não basta apenas trocar o nome ou a animação de um soco.

## 5. Sistemas que ainda precisam ser concluídos

Os itens abaixo são **metas pendentes até que o código e os testes comprovem sua conclusão**.

### 5.1 Auditoria e estabilidade
- [ ] Fazer build limpa e corrigir erros de compilação.
- [ ] Inspecionar todos os estados do combate e transições de round/partida.
- [ ] Corrigir possíveis golpes que acertem mais de uma vez indevidamente, travamentos, estados presos, colisões e limites da arena.
- [ ] Validar o carregamento e a divisão de cada spritesheet.
- [ ] Garantir descarte correto de Textures, fontes, batches, sons e renderizadores.
- [ ] Separar lógica, renderização, entrada, campanha e interface em classes responsáveis, sem reescrever tudo sem necessidade.
- [ ] Adicionar tratamento de erro para assets ausentes ou inválidos.
- [ ] Garantir que a velocidade do jogo não dependa da taxa de atualização do monitor.

### 5.2 Menu e fluxo de jogo
- [ ] Tela inicial com título e opções funcionais.
- [ ] Modos: História/Campanha, versus local, treino e opções.
- [ ] Seleção de personagem funcional, com retrato/nome e confirmação.
- [ ] Seleção de dificuldade quando houver adversário controlado pelo computador.
- [ ] Pausa, retomar, reiniciar luta e voltar ao menu.
- [ ] Tela de vitória/derrota, resultado do round e resultado final.
- [ ] Opções de volume, tela cheia/janela e controles, se suportadas.
- [ ] Navegação completa por teclado; controles não podem depender de mouse.
- [ ] Persistência local de progresso da campanha e configurações.

### 5.3 Combate completo
- [ ] Revisar movimentação, pulo, agachamento, defesa, ataques, hitstun, recuo e colisões.
- [ ] Implementar estados/animações corretos para todos os movimentos realmente disponíveis nos spritesheets.
- [ ] Criar sistema de combos e janelas de cancelamento de forma balanceada.
- [ ] Adicionar habilidades especiais únicas para cada personagem.
- [ ] Adicionar energia/recursos quando exigidos pelas habilidades.
- [ ] Criar efeitos visuais de impacto, bloqueio, habilidade, poeira e transições, respeitando o estilo pixel art.
- [ ] Implementar invulnerabilidade/armadura apenas quando fizer sentido e deixar regras claras.
- [ ] Evitar repetição de dano por um mesmo golpe, salvo quando a habilidade for explicitamente multi-hit.
- [ ] Garantir que defesa, agachamento e ataques aéreos tenham regras coerentes.
- [ ] Balancear dano, alcance, startup, duração ativa e recuperação.
- [ ] Criar treino com boneco/parâmetros configuráveis e indicação de comandos, se viável.

### 5.4 Adversário controlado pelo computador
- [ ] Criar uma IA de luta para o modo História e para partidas solo.
- [ ] A IA deve aproximar-se, manter distância, defender, pular e atacar de acordo com o personagem.
- [ ] Criar níveis de dificuldade sem trapacear ou ler entradas futuras do jogador.
- [ ] Cada rival deve ter estilo e prioridades diferentes.
- [ ] O chefe Zenith deve ter padrões e fases próprios, com sinais visuais que permitam ao jogador reagir.
- [ ] Manter o modo versus local para dois jogadores.

### 5.5 Campanha, progressão e adaptação de Kai
- [ ] Construir sequência de confrontos na ordem definida.
- [ ] Desbloquear o próximo confronto somente após a vitória, quando apropriado.
- [ ] Exibir cenas antes e depois de cada luta.
- [ ] Salvar os golpes permanentes aprendidos por Kai.
- [ ] Registrar quais golpes copiados foram usados e quantas vezes.
- [ ] Ao vencer, oferecer/aplicar a evolução conforme a regra do golpe mais utilizado.
- [ ] Exibir um resumo de evolução entre lutas.
- [ ] Integrar a campanha com finais, derrota, reinício e salvamento.
- [ ] Não permitir que um empate ou uma derrota avance incorretamente a história.

### 5.6 Sistema especial de Kai-Ame
Kai-Ame pode transformar o próprio corpo em armas e formas diferentes.

Especificação planejada:
- [ ] Criador de formas com grade 16 × 16.
- [ ] Cada forma tem orçamento de 10 pontos.
- [ ] Cada pixel preenchido custa 0,1 ponto.
- [ ] Permitir desenhar/apagar pixels e pré-visualizar a forma.
- [ ] Distribuir os pontos entre dano, velocidade, alcance e efeitos.
- [ ] Três espaços de transformação, acionados por U, I e O durante a luta.
- [ ] Transformação livre entre as formas configuradas durante a luta.
- [ ] Transição vulnerável de 12 frames.
- [ ] Recarga de 1 segundo.
- [ ] Barra de energia roxa carrega ao causar e receber dano e drena enquanto transformado.
- [ ] Quando a energia acabar, voltar à forma normal.
- [ ] Golpes copiados por Kai continuam disponíveis conforme as regras de progressão.
- [ ] Validar limites de orçamento e impedir formas inválidas ou custo negativo.
- [ ] Salvar as três formas localmente.

As formas precisam afetar de verdade o combate e a apresentação visual. Não implemente somente uma tela de desenho sem integração com o lutador.

### 5.7 Cenários e apresentação visual
- [ ] Aprimorar as sete arenas já iniciadas, mantendo identidade visual própria.
- [ ] Usar planos de fundo em camadas, profundidade, elementos animados e detalhes ambientais com parcimônia.
- [ ] Criar elementos de cenário que não atrapalhem a leitura dos lutadores.
- [ ] Fazer transições suaves entre menu, cutscene, luta e resultado.
- [ ] Manter resolução lógica e pixel art nítida, sem blur/anti-aliasing indesejado.
- [ ] Usar os sprites originais e conferir escala, orientação, pivô e alinhamento com o chão.
- [ ] Adicionar efeitos climáticos/ambientais específicos quando apropriado.
- [ ] Verificar legibilidade de textos e barras em diferentes tamanhos de janela.

### 5.8 Cutscenes e narrativa
- [ ] Transformar a introdução atual em sistema reutilizável de cenas.
- [ ] Criar cutscene de abertura que explique o torneio e o risco para os universos.
- [ ] Criar apresentação individual de cada rival antes da luta.
- [ ] Criar cenas de vitória/derrota e consequência para o universo.
- [ ] Mostrar a evolução de Kai após cada vitória.
- [ ] Plantar pistas sobre Zenith/Kai Prime antes da revelação.
- [ ] Criar revelação e confronto final com cenas próprias.
- [ ] Criar encerramento/final da campanha.
- [ ] Permitir pular cenas e garantir que pular não quebre variáveis, salvamento ou fluxo.
- [ ] Usar diálogos curtos, naturais e distintos para cada personagem.
- [ ] Se não houver dublagem, apresentar texto com tempo de leitura adequado.
- [ ] Não bloquear o jogador em uma cutscene sem opção de pular, salvo decisão narrativa explícita.

### 5.9 Áudio
- [ ] Música de menu, arenas e chefe final.
- [ ] Efeitos sonoros de golpes, bloqueios, saltos, dano e habilidades.
- [ ] Transições e alertas sonoros de interface.
- [ ] Controle independente de música e efeitos.
- [ ] Não usar arquivos de áudio inexistentes: documentar assets necessários e deixar fallback silencioso.

### 5.10 Testes e entrega
- [ ] Testar cada personagem e cada arena.
- [ ] Testar teclado de dois jogadores.
- [ ] Testar modo História do início ao final.
- [ ] Testar progressão e salvamento após fechar/reabrir o jogo.
- [ ] Testar vitória, derrota, empate, reinício e retorno ao menu.
- [ ] Testar Kai-Ame com orçamento mínimo, máximo e inválido.
- [ ] Testar diferentes tamanhos de janela e tela cheia.
- [ ] Rodar build limpa e corrigir warnings relevantes.
- [ ] Criar instruções atualizadas de execução.
- [ ] Preparar distribuição desktop (JAR ou pacote nativo) e documentar requisitos.
- [ ] Registrar limitações conhecidas e checklist de release.

## 6. Controles atuais encontrados no código

| Jogador 1 | Ação | Jogador 2 | Ação |
|---|---|---|---|
| A / D | Mover | ← / → | Mover |
| W | Pular | ↑ | Pular |
| S | Agachar | ↓ | Agachar |
| H | Defender | Num 3 | Defender |
| J | Soco | Num 1 | Soco |
| K | Chute | Num 2 | Chute |
| Q | Poder especial (gasta energia) | Num 0 | Poder especial (gasta energia) |
| R | Reiniciar partida | — | — |
| F1 | Mostrar/ocultar hitboxes | — | — |
| F2 | Trocar personagem do P2 | F3 | Trocar personagem do P1 |

Estes são os controles observados no código atual. Ao criar menus e novos modos, implemente remapeamento ou tela de controles sem quebrar esses padrões sem necessidade. U/I/O estão reservados para as três transformações de Kai-Ame.

## 7. Compilar e executar

Requisitos:
- JDK compatível com a toolchain configurada no `build.gradle`.
- Gradle instalado.
- Acesso ao Maven Central na primeira compilação.

Comandos na raiz:

```bash
gradle clean build
gradle run
```

O `build.gradle` atualmente configura Java 17 e libGDX 1.13.1. Não altere a versão de Java apenas para eliminar um problema local; primeiro identifique a versão realmente disponível e a compatibilidade do ambiente.

### GitHub Codespaces (ambiente sem monitor)

Em Codespaces, `gradle run` pode falhar por falta de display gráfico. A sessão de visualização que foi configurada anteriormente usou Xvfb + x11vnc + noVNC. Para executar o jogo em display virtual, pode ser necessário:

```bash
xvfb-run -a gradle run
```

O VNC/noVNC é apenas uma solução de visualização do ambiente de desenvolvimento, não faz parte do jogo nem é requisito para distribuição. Os displays e caminhos de autorização do Xvfb são temporários e mudam a cada execução; não reutilize cegamente caminhos antigos de `/tmp/xvfb-run.*/Xauthority`. Não exponha VNC sem proteção em rede pública.

## 8. Definição de pronto

O jogo só deve ser considerado concluído quando:
- [ ] Build limpa funciona em ambiente documentado.
- [ ] Menu e todos os modos anunciados funcionam de verdade.
- [ ] Combate é estável e jogável.
- [ ] Todos os confrontos da campanha têm IA, arena, cutscene e resultado corretos.
- [ ] Progressão e adaptação de Kai funcionam e são salvas.
- [ ] Sistema de Kai-Ame está integrado ao combate.
- [ ] Zenith tem batalha final e encerramento.
- [ ] Áudio, opções e controles não têm botões falsos.
- [ ] Não há bloqueadores conhecidos; limitações restantes estão documentadas.
- [ ] Testes de regressão foram executados e registrados.

## 9. Próximo passo recomendado

Comece pela auditoria técnica do estado atual e pela correção dos bloqueadores. Depois implemente em etapas: (1) estabilidade e arquitetura, (2) fluxo/menu, (3) combate e IA, (4) campanha/adaptação, (5) Kai-Ame, (6) cenários/cutscenes, (7) áudio, testes e distribuição. Atualize os checklists somente após implementar e testar cada item.

**Prompt completo para orientar um agente de desenvolvimento:** consulte também [PROMPT_CLAUDE.md](PROMPT_CLAUDE.md).
