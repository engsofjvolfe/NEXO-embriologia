# 0060 — Ociosidade vencida leva à mesma tela de Sessão pausada do botão de pausar

Resumo em linguagem simples: pausar pelo botão leva à tela de "Sessão pausada",
com "Retomar" e "Sair da sessão". Ficar tempo demais sem tentativa também pausa a
partida — a regra diz que é o mesmo efeito —, mas a tela de jogo continua igual, e
a pessoa não fica sabendo que a partida parou. Esta ADR decide que a ociosidade
leva à mesma tela de "Sessão pausada", pelo mesmo caminho do botão: a tela passa a
seguir o estado da partida — pausada ou não —, qualquer que seja o motivo da pausa.

Convenção dos códigos citados abaixo:
- `RF-PAU` — [`2 - requisitos-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/2 - requisitos-conceito-geral.md>), seção 6.12.
- `EI-PAU` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.12.
- `EI-NAV` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.15.
- `DA-RET` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.6.

**Status:** aceito — substitui, em
[decisions/0022](0022-conteudo-do-estado-exposto-pelo-viewmodel.md), o ponto 1 (o
estado exposto pelo `SessionViewModel` deixa de ser um par), e, em
[decisions/0040](0040-mecanismo-de-navegacao-entre-telas-do-motor.md), a decisão 2
só na troca da tela de jogo pra Sessão pausada (passa a seguir o estado da sessão,
fora do botão de pausar); o restante das duas continua valendo.

**Contexto:**

Achado completo:
[findings.md#2026-12-28-a-ociosidade-marca-a-sessao-como-pausada-sem-mudar-a-tela-de-jogo](<../docs/findings.md#2026-12-28-a-ociosidade-marca-a-sessao-como-pausada-sem-mudar-a-tela-de-jogo>).

O que os documentos aprovados já fixam:

- RF-PAU-01: ociosidade e pausa têm o mesmo efeito — o estado é guardado e
  retomado exatamente de onde parou; a diferença entre as duas é só o que dispara
  cada uma.
- EI-PAU-01: nos dois casos, o motor marca a sessão como pausada.
- DA-RET-01: a tela de Sessão pausada mostra só a opção de retomar a sessão ou
  sair dela; EI-NAV-01: nenhuma sessão nova começa antes dessa escolha.
- O botão de pausar já leva a essa tela — tabela de encadeamento de
  [architecture.md, Ponto de entrada real (MotorApp)](<../docs/architecture.md#ponto-de-entrada-real-motorapp>).

Ficam duas escolhas: o que a tela mostra quando a ociosidade vence, e como
`MotorApp()` fica sabendo disso — o relógio mora no `SessionViewModel`
([decisions/0024](0024-mecanismo-do-gatilho-de-ociosidade.md)), e quem troca de
tela é sempre `MotorApp()`
([decisions/0040](0040-mecanismo-de-navegacao-entre-telas-do-motor.md), decisão 2).

O que a tela mostra — três formas consideradas:

1. **A mesma tela de Sessão pausada do botão de pausar** (`AppScreen.Paused`):
   pausa e ociosidade com o mesmo efeito também na tela (RF-PAU-01), numa tela que
   já existe, com as duas opções que DA-RET-01 exige.
2. **Um aviso dentro da própria tela de jogo, com um controle pra retomar.** Pausa
   e ociosidade mostrariam coisas diferentes, contra RF-PAU-01, e o aviso seria um
   elemento novo, fora da tabela DA-RET (que não lista tela de ociosidade à parte)
   e de [wireframe.md](../design/wireframe.md).
3. **Nada na tela, com a peça lida seguinte retomando a sessão sozinha.** A pausa
   pelo botão exige "Retomar"; a ociosidade passaria a ter efeito diferente
   (RF-PAU-01), sem a pessoa nunca escolher entre retomar e sair (DA-RET-01). E a
   peça lida com a sessão pausada é ignorada
   ([decisions/0059](0059-sessao-pausada-ignora-a-peca-lida.md), decisão 1) — não
   retoma nada.

Como `MotorApp()` fica sabendo — três formas consideradas:

- **(a) Um campo novo no estado que o `SessionViewModel` já expõe**
  (`SessionUiState`,
  [decisions/0022](0022-conteudo-do-estado-exposto-pelo-viewmodel.md)),
  verdadeiro com a sessão pausada, por qualquer gatilho. `MotorApp()` já lê esse
  estado pra desenhar a tela de jogo.
- **(b) Uma função entregue ao construtor do `SessionViewModel`, chamada quando a
  ociosidade vence.** O `SessionViewModel` passaria a guardar uma função que mexe
  na tela — contra o limite de
  [decisions/0020](0020-ligacao-entre-leitura-de-peca-e-a-tela.md) (o `ViewModel`
  nunca guarda referência à tela).
- **(c) Um segundo fluxo de estado, ao lado de `SessionUiState`.** Dois objetos de
  estado pra coisas relacionadas entre si — contra a orientação oficial já citada
  em
  [decisions/0026](0026-forma-de-sessionstate-tipos-de-content-e-construtor-do-viewmodel.md)
  (um único objeto de estado de interface pra estados relacionados).

A forma 1, com a forma (a), é a única combinação que segue documento aprovado e
ADR já aceita sem inventar elemento de tela novo. Sem fonte externa nova: a
orientação oficial citada na forma (c) já está lida e referenciada em
decisions/0026.

**Decisão:**

1. **A ociosidade vencida leva à tela de Sessão pausada (`AppScreen.Paused`)**, a
   mesma do botão de pausar.
2. **`SessionUiState` passa a ter três campos**: `screen` e
   `exitConfirmationRequested` (decisions/0022), mais `paused` — verdadeiro com a
   sessão pausada (`SessionState.paused`), pelo botão ou pela ociosidade; volta a
   falso quando a sessão é retomada
   ([decisions/0059](0059-sessao-pausada-ignora-a-peca-lida.md), decisão 2).
3. **`MotorApp()` troca pra `AppScreen.Paused` quando `paused`, no estado da sessão
   em curso, fica verdadeiro** — um caminho só pros dois gatilhos. O botão de
   pausar só pede a pausa ao `SessionViewModel` (`onPauseRequested`), sem trocar de
   tela ele mesmo.
4. **Pausar não muda a situação da tela de jogo guardada (`screen`) nem um pedido
   de saída ainda sem resposta (`exitConfirmationRequested`)** — "Retomar" volta
   exatamente a eles (RF-PAU-01, "retomado exatamente de onde parou").

**Consequências:**

- Pausa e ociosidade passam a mostrar a mesma tela, com as mesmas duas opções. O
  leiaute da tela de Sessão pausada não muda
  ([wireframe.md](../design/wireframe.md)).
- A ociosidade pode vencer com qualquer situação da tela de jogo à mostra — fim de
  evento incluído —, já que o relógio só recomeça com tentativa ou retomada
  ([decisions/0059](0059-sessao-pausada-ignora-a-peca-lida.md), decisão 3);
  "Retomar" volta à mesma situação.
- `architecture.md`, seções "Ligação com o núcleo do motor" e "Ponto de entrada
  real (MotorApp)", ajustada na mesma tarefa desta ADR; decisions/0022,
  decisions/0024 e decisions/0040 ganham nota de acompanhamento apontando pra cá.
- O protótipo navegável não tem o caminho da ociosidade, e o "Retomar" dele não
  volta à situação guardada — achado em
  [findings.md#2026-12-28-prototipo-navegavel-sem-o-caminho-da-ociosidade](<../docs/findings.md#2026-12-28-prototipo-navegavel-sem-o-caminho-da-ociosidade>),
  parte da pendência sobre o protótipo em `tasks.md`.
- Fica de fora: "Sair da sessão", na tela de Sessão pausada, sem confirmação nem
  relatório (pendência própria em `tasks.md`) — agora alcançável também depois da
  ociosidade, inclusive com o resumo do último evento à mostra.
