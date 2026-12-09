# Cold Storage (Forge 1.20.1) — cooler box + geladeira para o Spoiled

Mod addon para o **Spoiled (Mrbysco) 2.2.x**. Dois blocos que pausam o apodrecimento dos itens guardados dentro deles:

| Bloco | Como congela | Slots |
|---|---|---|
| **Cooler Box** (`coldstorage:cooler_box`) | 1 gelo no slot de gelo "derrete" num tanque de frio, consumido 1 tick por vez. Enquanto houver frio, congela. | 1 gelo + 18 (2 linhas) |
| **Fridge** (`coldstorage:fridge`) | Consome Forge Energy (FE) a cada tick. Enquanto conseguir consumir, congela. | 45 (5 linhas); ocupa 2 blocos de altura |

Sem gelo / sem energia, a comida volta a apodrecer de onde parou (o `SpoilTimer` fica congelado no NBT do item).

## Como a integracao funciona (sem mixin)
Lendo o bytecode do Spoiled 2.2.2: ele so varre block entities que respondem a
`getCapability(ITEM_HANDLER)` **sem lado**. Enquanto gelado, nosso block entity responde `LazyOptional.empty()`
para `side == null` (ver `AbstractColdBlockEntity.getCapability`). Hoppers/pipes usam um lado e continuam normais.

## Tempos padrao (config/coldstorage-common.toml, em ticks; 20 ticks = 1 s)
- Gelo: 144000 = **2 h** · Gelo compactado: 432000 = 6 h · Gelo azul: 864000 = 12 h
- Geladeira: 10 FE/tick, buffer 20000 FE, aceita ate 500 FE por insercao
- Itens aceitos no slot de gelo: tag `coldstorage:coolants` (datapack pode adicionar mais; sem valor proprio valem como gelo comum)

## Receitas
- **Cooler Box:** 3 barras de ferro (linha de cima); balde de agua, bau, balde de agua (meio); 3 blocos de ferro (embaixo).
  Os baldes voltam vazios (resto de crafting do balde de agua do vanilla).
- **Geladeira:** coluna do meio = 2 cooler boxes + bloco de redstone embaixo; barras de ferro nas duas colunas laterais.

## Compilar pelo GitHub (sem instalar nada)
O projeto ja traz `.github/workflows/build.yml` (JDK 17 + Gradle 8.1.1, sem precisar do gradlew).
1. Crie um repositorio no GitHub e envie esta pasta:
   `git init && git add . && git commit -m "primeira versao" && git branch -M main`
   `git remote add origin https://github.com/SEU_USUARIO/coldstorage.git && git push -u origin main`
2. Aba **Actions** > run mais recente. Ao terminar, baixe o artefato **coldstorage-jar** (o .jar do mod).
3. Se falhar, baixe o artefato **build-log** (ou copie o erro da tela) e mande para o Claude.
Tambem da para rodar manualmente: Actions > "Build mod" > Run workflow.

## Compilar na sua maquina
1. Copie `gradlew`, `gradlew.bat` e a pasta `gradle/` (jar do wrapper) do **MDK oficial Forge 1.20.1-47.3.0** para esta pasta
   (o `gradle-wrapper.properties` ja esta aqui, Gradle 8.1.1). Precisa de JDK 17.
2. `./gradlew build` -> o jar sai em `build/libs/coldstorage-0.1.0.jar`
3. Para IntelliJ/Eclipse: importe como projeto Gradle e rode `genIntellijRuns` / `genEclipseRuns`.

## Testar (jeito mais confiavel)
Copie `coldstorage-0.1.0.jar` e o jar do Spoiled para a pasta `mods` de uma instancia Forge 1.20.1.
(O `runClient` com o Spoiled dentro e experimental por causa dos Mixins dele: ha um trecho comentado no `build.gradle`.)

Roteiro:
1. `/give @s coldstorage:cooler_box` e `/give @s coldstorage:fridge`.
2. No config do Spoiled, reduza `spoilRate` / `defaultSpoilTime` para o teste andar rapido.
3. Guarde a mesma comida num bau comum e no cooler **sem gelo**: as duas devem progredir (tooltip "Spoiling progress").
4. Ponha gelo no slot do cooler: a barra azul enche, a frente do bloco acende e o progresso da comida **para**. Tire/gaste o gelo: volta a andar.
5. Geladeira: ligue uma fonte de FE (qualquer gerador/celula criativa de outro mod). Com energia, congela; sem, apodrece.
6. Teste no **Overworld** (pelo bytecode, o Spoiled so processa containers de la; no Nether/End nada apodreceria de qualquer forma).
7. Hopper encostado no cooler gelado deve continuar extraindo/inserindo.
8. Para uma "caixa isolante" mesmo sem gelo, adicione ao `containerModifier` do Spoiled: `"coldstorage:cooler_box,0.5"` (metade da velocidade).

## Estrutura
- `registry/ModRegistry` — blocos, itens, block entities, menus, aba criativa
- `blockentity/AbstractColdBlockEntity` — inventario, estado gelado e **o truque da capability**
- `blockentity/CoolerBoxBlockEntity` / `FridgeBlockEntity` — logica de gelo / energia
- `menu/*` e `client/*` — GUIs (desenhadas por codigo, sem textura de GUI)
- `tools/gen_resources.py` — regenera texturas 16x16, modelos, lang, receitas, loot e tags
  (**cuidado:** sobrescreve as texturas; nao rode se voce ja editou as suas)
- `block/FridgeBlock` + `blockentity/FridgePartBlockEntity` — geladeira de 2 blocos (metade de cima repassa energia/itens para a de baixo)

## Atualizando de versoes antigas
- Cooler box e geladeira antigos (28 / 27 slots) sao ajustados ao carregar; itens que nao cabem no tamanho novo caem no chao.
- Geladeiras da versao de 1 bloco nao tem a metade de cima: serao quebradas na primeira atualizacao de vizinhanca e dropam o conteudo. Recoloque.

## Limitacoes conhecidas
- Outro mod que chame `getCapability(ITEM_HANDLER)` sem lado vera o bloco vazio enquanto gelado.
- Depende de detalhe interno do Spoiled 2.2.2; reteste ao atualizar o Spoiled.
- A GUI mostra no maximo ~18 h de frio restante (limite do valor sincronizado), mesmo que o tanque tenha mais.
- Texturas sao placeholders gerados por script.
