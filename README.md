# Narutoto Hiraishin Expansion

Addon para **Narutoto 0.4.1** — Minecraft **1.20.1**, **Forge 47**, **Java 17**.
ModId: `narutoto_hiraishin` · pacote Java: `com.narutotoaddon.hiraishin`

> **Status honesto:** este projeto foi escrito e revisado à mão, **mas NÃO foi compilado nem testado no jogo** (o ambiente de criação não tinha Gradle/JDK/rede). A primeira execução do GitHub Actions é o primeiro teste real; se houver erro de compilação, cole o log para corrigirmos.

## O que o addon faz
| Recurso | Descrição |
|---|---|
| Hiraishin Nível 1 | Teleporte para **kunais fincadas** e **blocos marcados** (sem limite de distância, 100 chakra, recarga 3 s) |
| Hiraishin Nível 2 | Teleporte rápido (sem limite de distância, 60 chakra, recarga 0,5 s), pode **marcar inimigos** e teleportar até eles chegando **atrás** do alvo com um golpe de kunai (6 de dano) |
| Marcação | Mire e aperte a tecla: marca bloco (Nv.1) ou criatura (Nv.2). Kunais fincadas se marcam sozinhas. Até 8 marcas |
| Hiraishin: Dorai | Barreira espaço-temporal esférica (raio 5, 8 s, 500 chakra, recarga 30 s): expulsa hostis, reflete projéteis, anula dano vindo de fora. Dono/aliados/pets passam |
| Visual/som | Clarão e rastro amarelos, partículas; reaproveita o som `narutoto:hiraishin` e a partícula `narutoto:flash` do Narutoto quando existem |
| Aprendizado | **Qualquer ninja, qualquer clã**: Pergaminho de Hiraishin (craftável) → Nv.1; Nv.2 e Dorai por prática (30 / 80 teleportes). Quem já aprendeu o Hiraishin original (advancement `narutoto:learn_hiraishin`) é reconhecido como Nv.1 |
| Manual de Testes | Item na aba Criativo "Narutoto: Hiraishin": desbloquear tudo, receber kunais/itens, consultar habilidades |
| Comandos (op nível 2) | `/hiraishin give @p all` · `/hiraishin unlock @p all` (também `level1`/`level2`/`dorai`) · `/hiraishin reset @p` |

Valores de balanceamento: `config/narutoto_hiraishin-common.toml`.

## Teclas (rebindáveis em Controles → "Narutoto: Hiraishin")
`G` marcar · `H` teleportar · `]` / `[` próxima/anterior marca · `J` Dorai · `\` remover marca
(escolhidas para não colidir com as teclas do Narutoto)

## Compatibilidade
* **Não modifica** o JAR do Narutoto e **não sobrescreve** nenhum sistema dele: o Hiraishin original (5 marcas, tecla Z, item Hiraishin, kunai que teleporta no impacto, Minato) continua igual.
* Integra por **reflexão** (mesma técnica do addon de clãs) apenas com `chakra`, `chakra_maximum` e `ninja` de `NarutotoModVariables.PlayerVariables` — por isso **não precisa do JAR do Narutoto para compilar**.
* Compatível com o addon de clãs (o clã Namikaze continua dando o Hiraishin original; aqui ninguém precisa dele) e com o Mangekyou Addon (modIds, canal de rede e capability próprios).
* Se a reflexão falhar, o addon continua funcionando **sem custo de chakra** e registra um aviso no log.

## Instalar (jogo)
Coloque o JAR gerado em `mods/` junto com **Narutoto 0.4.1** (e as dependências dele), em cliente **e** servidor.

## Compilar pelo GitHub
1. Crie um repositório no GitHub e envie **todo o conteúdo desta pasta** (incluindo `.github/`, `gradle/`, `gradlew`).
2. O workflow `Build Narutoto Hiraishin Expansion` roda sozinho a cada push (ou em **Actions → Build… → Run workflow**).
3. Ao terminar, abra a execução → **Artifacts → `narutoto-hiraishin-expansion`** → baixe o `.jar`.

**Sobre o Gradle Wrapper:** `gradlew`, `gradlew.bat` e `gradle-wrapper.properties` estão incluídos, mas o binário `gradle-wrapper.jar` não pôde ser gerado onde o projeto foi criado. O workflow o **gera automaticamente** (Gradle 8.1.1) se estiver ausente. Se quiser versioná-lo, rode `gradle wrapper --gradle-version 8.1.1` localmente e faça commit.

## Estrutura
```
.github/workflows/build.yml     CI (Java 17, setup Forge, ./gradlew build, artifact, push + manual)
build.gradle settings.gradle gradle.properties gradlew gradlew.bat gradle/wrapper/
src/main/java/com/narutotoaddon/hiraishin/
  HiraishinMod, HiraishinConfig
  data/    HiraishinData (progressão+marcas, NBT), HiraishinCaps (capability)
  logic/   HiraishinAbilities (marcar/teleportar/aprender/kit), DoraiBarrier, SafeTeleport, Fx, NarutotoBridge
  entity/  HiraishinKunaiEntity      item/ HiraishinKunaiItem, HiraishinScrollItem, TestManualItem
  net/     ModNetwork, ActionPacket (C→S), SyncPacket (S→C)
  events/  CommonEvents, ModBusEvents   command/ HiraishinCommand
  registry/ ModItems, ModEntities, ModTabs
  client/  Keys, ClientEvents, ClientModEvents, HiraishinHud, ManualScreen, ManualClient, KunaiRenderer, ClientData
src/main/resources/  mods.toml, pack.mcmeta, lang (pt_br/en_us), modelos, texturas, receitas
```

## Segurança / anti-exploit
* Toda a lógica é **server-side**; o cliente só envia pedidos (com limitação de pacotes) e recebe estado.
* Destino sempre validado: chunk carregado, chão sólido, sem lava/fogo/cacto/líquido/teia, espaço livre, dentro da borda do mundo. Sem espaço seguro = não teleporta e **não gasta chakra**.
* Marcar outros jogadores vem **desativado** (evita teleporte não consentido). Outra dimensão liberada por padrão (`allowCrossDimension`).
* Botões do Manual só funcionam com o Manual na mão **e** (por padrão) em Criativo/op; o kit **completa** até a quantidade-alvo e nunca dropa itens (sem duplicação por spam).
* Progressão salva no NBT do jogador e copiada na morte; sincronizada ao logar/respawnar/trocar de dimensão.

## Limitações conhecidas
* Não compilado/testado (ver topo). Visual da kunai em voo (sprite cruzado) e texturas 16x16 são simples/geradas por script.
* Sons: reaproveita os do Narutoto/vanilla; não há áudio novo.
* Sem integração com plugins de proteção de terreno (claims) — eles não veem estes teleportes como `/tp`.
* Marcas em chunks descarregados mostram "fora de alcance"; a kunai some após 15 min (configurável).
