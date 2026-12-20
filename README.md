# Cold Storage (Forge 1.20.1) — cooler box + geladeira para o Spoiled

Mod addon para o **Spoiled (Mrbysco) 2.2.x**. Dois blocos que pausam o apodrecimento dos itens guardados dentro deles:

| Bloco | Como congela | Slots |
|---|---|---|
| **Cooler Box** (`coldstorage:cooler_box`) | 1 gelo no slot de gelo "derrete" num tanque de frio, consumido 1 tick por vez. Enquanto houver frio, a comida apodrece a **25% da velocidade** (eficiencia **75%**). | 1 gelo + 18 (2 linhas) |
| **Fridge** (`coldstorage:fridge`) | Consome Forge Energy (FE) a cada tick. Enquanto conseguir consumir, **congela por completo** (eficiencia **100%**). | 45 (5 linhas); ocupa 2 blocos de altura |

Sem gelo / sem energia, a comida volta a apodrecer de onde parou (o `SpoilTimer` fica no NBT do item).

**Eficiencia (%)** = quanto do apodrecimento e impedido: 0 = normal, 75 = apodrece a 25% da velocidade, 99 = a 1%, 100 = congela.
Valores padrao: Cooler Box **75%**, Geladeira **100%**, Adega com climatizador ligado **99%**. Todos na config (`efficiencyPercent` etc.).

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

## Adega (PROTOTIPO)
Sala selada com estantes e climatizadores. Tudo abaixo ainda e um rascunho para teste.

**Construcao** (receitas provisorias):
- Pedregulho revestido = 2 pedregulhos + 2 argilas em diagonal (2x2) -> **4** (**bloco colocavel, mas NAO sela**) -> **forno** -> **Bloco Selado** (parede).
- Porta revestida = porta de madeira cercada por 8 argilas (**colocavel, mas NAO sela**) -> **forno** -> **Porta Selada** (so sela quando FECHADA;
  **fecha sozinha 1 segundo depois de aberta**, configuravel em `sealedDoorAutoCloseTicks`).
- **Passagem de Energia** = coluna do meio: redstone / bloco selado / funil. **Passagem de Fluido** = balde vazio / bloco selado / funil.
  Ambas contam como parede e repassam energia/fluido para o bloco do lado OPOSTO (cabos/canos de outros mods ligam nelas).
  Elas tem **eixo**, como um tronco: ao colocar, o eixo e o da face clicada (clique numa parede e ela atravessa a parede). So a **frente e a
  tras** (faces do eixo) conectam e mostram a arte da passagem; as outras 4 faces usam a textura do bloco selado e NAO conectam.
- Escada, laje e muro selados: decoracao, **nao** selam a sala.

**Regras da sala:** a varredura parte da estante. Tudo que encosta no interior precisa ser parede selada
(bloco selado, porta fechada, passagens). Qualquer outro bloco cubico (pedra, terra, madeira...) conta como defeito
e a mensagem mostra a coordenada do vazamento. Isso inclui o pedregulho e a porta CRUOS (nao cozidos). Blocos nao-cubicos (tochas, escadas, lajes...) sao tratados como interior,
entao um buraco coberto por uma laje continua vazando. Limites na config (`maxVolume`, `maxSpan`).

**Estantes por madeira:** alem da estante generica (qualquer tabua), ha **uma estante para cada madeira do vanilla** (carvalho, pinheiro,
betula, selva, acacia, carvalho-escuro, mangue, cerejeira, bambu, carmesim, distorcido), com a textura das tabuas correspondentes.
Todas funcionam igual. Receita de cada uma: 6 tabuas daquela madeira + 2 argilas.

**Estante:** so pode ser colocada dentro de sala valida. 4 vaos (2 prateleiras x 2), meio bloco de profundidade, itens visiveis, aceita qualquer
comida (itens comestiveis + tag `coldstorage:shelf_food`). Clique na FRENTE: com comida na mao coloca no vao mirado;
de mao vazia pega a pilha (agachado = 1 item). Clique nas OUTRAS faces: mostra o estado da sala e a velocidade do apodrecimento.

**Climatizadores** (dentro da sala; clique com a mao vazia para abrir a interface):
- **Eletrico:** gasta FE por tick -> eficiencia da sala **99%** (config `energyClimatizerEfficiencyPercent`).
- **A agua:** tanque de 8000 mB (balde ou cano pela Passagem de Fluido) -> eficiencia da sala **99%** (config `waterClimatizerEfficiencyPercent`).
- **Interface do eletrico:** barra de energia, estado (ligado/desligado), consumo atual e **3 slots de Melhoria de Eficiencia**
  (cada uma reduz o consumo em 20%, configuravel; minimo 1 FE/tick).
- **Interface da agua:** nivel do tanque, estado (ligado/desligado), **slot de entrada** (balde de agua ou qualquer item com agua; esvazia no tanque
  quando couber) e **slot de saida** (balde vazio). Clicar no bloco com um balde na mao tambem enche direto.
- Com os dois ligados vale o melhor. As eficiencias e os consumos estao em `config/coldstorage-common.toml` (secao `cellar`).
- **Sala sem climatizador funcionando:** NAO muda a velocidade (`roomOnlyEfficiencyPercent = 0`) e o termometro fica **vermelho**.

**Termometro de Adega:** item de PAREDE (so em faces laterais; coloque por DENTRO da sala). A cor muda sozinha:
**azul/frio = sala selada COM climatizador funcionando**, **vermelho/quente = sala nao selada OU sem climatizador ligado**. Clique direito mostra na tela: se esta selada (ou a coordenada do vazamento),
a velocidade do apodrecimento e por quanto tempo o climatizador ainda aguenta (o tempo restante so aparece no termometro). A estante nao mostra mais aviso ao tentar colocar fora da sala.

**Como o efeito funciona:** a estante calcula o fator da sala e, quando o Spoiled a consulta, se "esconde" em parte das
varreduras (proporcao 1 - fator). O Spoiled consulta a estante DUAS vezes por varredura; por isso a decisao e tomada
uma vez por tick (senao o fator viraria fator^2). So blocos deste mod ganham o bonus: bau/barril do vanilla nao.

**Roteiro de teste da adega:**
1. Monte uma sala pequena (ex.: 3x3x3 por dentro) toda de blocos selados, com porta selada.
2. Segure uma estante e tente coloca-la FORA da sala (deve recusar) e DENTRO (deve aceitar).
3. Pendure um Termometro de Adega na parede por dentro: sem climatizador ligado ele fica **vermelho** (mesmo com a sala selada); clique nele para ver a mensagem. Com um climatizador funcionando ele fica azul. Troque um bloco por pedra: volta a ficar vermelho.
4. Coloque o Climatizador Eletrico dentro, ligue energia (gerador/cabo de outro mod) e abra a interface (barra de energia, tempo restante). Teste as Melhorias de Eficiencia: o consumo cai. O termometro fica azul e mostra 1% e o tempo de resfriamento.
5. Climatizador a Agua: ponha um balde de agua no slot de entrada (o balde vazio sai no slot ao lado); o termometro mostra 1% (mesma eficiencia do eletrico, por padrao).
6. Abra a porta, troque uma parede por pedra, ou ponha uma laje no lugar de um bloco: a sala deve ficar invalida (100%).
7. Passagem de Energia numa parede: cabo por fora, climatizador encostado por dentro (ou cabo dentro).
8. Compare a comida (tooltip do Spoiled) na estante com a do bau no mesmo tempo.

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
2. `./gradlew build` -> o jar sai em `build/libs/coldstorage-1.1.0.jar`
3. Para IntelliJ/Eclipse: importe como projeto Gradle e rode `genIntellijRuns` / `genEclipseRuns`.

## Testar (jeito mais confiavel)
Copie `coldstorage-1.1.0.jar` e o jar do Spoiled para a pasta `mods` de uma instancia Forge 1.20.1.
(O `runClient` com o Spoiled dentro e experimental por causa dos Mixins dele: ha um trecho comentado no `build.gradle`.)

Roteiro:
1. `/give @s coldstorage:cooler_box` e `/give @s coldstorage:fridge`.
2. No config do Spoiled, reduza `spoilRate` / `defaultSpoilTime` para o teste andar rapido.
3. Guarde a mesma comida num bau comum e no cooler **sem gelo**: as duas devem progredir (tooltip "Spoiling progress").
4. Ponha gelo no slot do cooler: a barra azul enche, a frente do bloco acende e o progresso da comida fica **4x mais lento** (75%). Tire/gaste o gelo: volta ao normal.
5. Geladeira: ligue uma fonte de FE (qualquer gerador/celula criativa de outro mod). Com energia, **congela** (100%); sem, apodrece.
6. Teste no **Overworld** (pelo bytecode, o Spoiled so processa containers de la; no Nether/End nada apodreceria de qualquer forma).
7. Hopper encostado no cooler gelado deve continuar extraindo/inserindo.
8. Para uma "caixa isolante" mesmo sem gelo, adicione ao `containerModifier` do Spoiled: `"coldstorage:cooler_box,0.5"` (metade da velocidade).

## Estrutura
- `registry/ModRegistry` — blocos, itens, block entities, menus, aba criativa
- `blockentity/AbstractColdBlockEntity` — inventario, estado gelado e **o truque da capability**
- `blockentity/CoolerBoxBlockEntity` / `FridgeBlockEntity` — logica de gelo / energia
- `menu/*` e `client/*` — GUIs (desenhadas por codigo, sem textura de GUI)
- `room/RoomScanner` — varredura da sala; `blockentity/ShelfBlockEntity` — efeito no Spoiled; `client/ShelfRenderer` — itens visiveis
- `tools/gen_resources.py` + `tools/gen_adega.py` — regeneram texturas 16x16, modelos, lang, receitas, loot e tags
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
