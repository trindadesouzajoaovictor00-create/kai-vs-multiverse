# Kai vs Multiverse

Jogo de luta 2D em Java com libGDX.

## Estrutura
- `src/main/java/com/meujogo/fighter/`: lógica do jogo e personagens.
- `src/lwjgl3/java/com/meujogo/lwjgl3/`: inicializador desktop.
- `src/main/assets/`: sprites dos personagens.

## Requisitos
- JDK 17 ou superior
- Gradle 8+

## Executar
Na raiz do repositório:

```bash
gradle run
```

## Sprites pendentes
Adicione estes PNGs em `src/main/assets/`:
`kai.png`, `rusty.png`, `lyra.png`, `volt.png`, `xerr.png`, `kaiame.png`, `zenith.png` e `sombrio2.png`.

Sem os PNGs, o projeto pode compilar, mas não inicia corretamente porque o jogo não encontra as imagens.
