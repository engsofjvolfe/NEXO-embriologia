# Findings — Motor

<!-- module-doc-type: findings -->

| Campo | Valor |
|---|---|
| Módulo | Motor |
| Documento | Findings |
| Versão | 0.28.0 |
| Data | 30-12-2026 |

> Achados confirmados (por leitura de código, teste ao vivo, ou os dois)
> sobre este módulo — cada entrada datada.
>
> Checa se o código já existente bate com o requisito que `concept.md`
> já descreve -- nunca o contrário: um achado aqui não muda o que
> `concept.md` diz que deveria existir, só revela onde o código diverge
> disso (a divergência vira pendência em `tasks.md`). Pode acontecer a
> qualquer momento: antes de `architecture.md` existir, ou depois,
> quando a implementação revela algo não previsto no desenho.
>
> Um achado, uma vez escrito, não é apagado nem reescrito se deixar de
> valer depois (mudança real de código, por exemplo) — ganha uma entrada
> nova, datada, dizendo o que mudou. Igual ADR: acrescenta, não
> reescreve por cima.
>
> Cada entrada segue [a regra de escrita geral](../../README.md#como-escrever):
> âncora explícita, campo `Confirmado por` com valor fixo, resumo
> simples, depois detalhe técnico.

## Índice
- [Achados](#achados)
- [Controle de versão](#controle-de-versão)

## Achados

### <a id="2026-08-14-posicao-com-buraco-nao-detectada"></a>2026-08-14 — Posição de tema/evento com buraco ou duplicada não é detectada

**Confirmado por:** leitura de código

*Resumo simples:* o pacote `hierarchy` já existente checa nome
repetido dentro de um grupo, mas nunca checa se as posições dos itens
"com ordem" desse mesmo grupo fazem sentido — dois eventos podendo
declarar a mesma posição, ou um cadastro pulando um número (posições
1 e 3, sem o 2), passam sem nenhum aviso. Isso diverge do que o
próprio Documento de Conceito já exigia desde a aprovação da cascata.

*Detalhe técnico:*
- [`1 - documento-de-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/1 - documento-de-conceito-geral.md>),
  seção 2: "Dentro de um tema, os eventos podem ter ordem entre si
  (**um evento é continuação lógica do anterior**) ou podem ser
  avulsos." Um item "com ordem" é definido como continuação do
  **anterior** — não existe "anterior" pra um item cuja posição
  imediatamente inferior não foi cadastrada por ninguém, o que torna
  buraco de posição incompatível com a própria definição de "ter
  ordem", não só "improvável".
- [`HierarchyValidation.kt`](<../core/src/main/kotlin/org/nexo/motor/core/hierarchy/HierarchyValidation.kt>)
  (antes desta correção) só implementava `duplicateNames` — nenhuma
  função olhava pro campo `position` de `Ordering.Ordered`.
- Descoberto durante o desenho do pacote `session`
  ([decisions/0009](<../decisions/0009-calculo-do-recorte-continuo-de-sessao.md>)):
  o cálculo de recorte contíguo de uma sessão precisa presumir que a
  numeração de um grupo "com ordem" já chega correta — sem essa
  garantia vindo de `hierarchy`, `session` teria que reimplementar a
  mesma checagem por conta própria, ou (erro pior) simplesmente
  aceitar dado incorreto como se fosse uma sequência válida.
- Resolvido corrigindo `HierarchyValidation.kt`: para cada grupo "com
  ordem" (temas de uma instância, eventos de um tema), as posições
  declaradas precisam formar exatamente `1, 2, ..., N` (N = quantidade
  de itens "com ordem" do grupo) — sem pular número, sem repetir.
  Qualquer outro conjunto de posições vira uma violação nova
  (`NonContiguousThemePositions`, `NonContiguousEventPositions`),
  seguindo o mesmo formato de lista completa já usado desde
  [decisions/0007](<../decisions/0007-desenho-do-pacote-hierarchy.md>).

### <a id="2026-08-14-violacao-de-hierarquia-nao-impedia-pacote-de-ficar-disponivel"></a>2026-08-14 — Violação de hierarquia era relatada, mas o pacote inteiro ainda ficava disponível pra jogo

**Confirmado por:** leitura de código

*Resumo simples:* a primeira versão do pacote `content` chamava a
checagem de hierarquia (nome repetido, posição com buraco) sobre os
temas/eventos de um pacote de conteúdo, mas só acrescentava o problema
numa lista de avisos, sem efeito nenhum sobre o resultado — o
programa nunca chegava a apagar nem alterar nada do arquivo original
(isso nunca foi o problema), mas também não recusava o pacote: a
instância inteira, incluindo o pedaço com a violação, era devolvida
como se estivesse pronta pra jogo. Isso divergia de DA-CFG-02 ("não
existe estado de conteúdo 'incompleto, mas disponível para jogo', em
nenhum nível"), já decidido antes desta tarefa.

*Detalhe técnico:*
- `ContentImport.kt` (antes desta correção): depois de montar
  `cleanedInstance` e chamar `validateHierarchy(...)`, o resultado da
  validação só virava `ContentViolation.Hierarchy` acrescentado à
  lista — a função sempre devolvia `cleanedInstance` inteiro como
  `ContentImportResult.instance`, mesmo quando essa lista não estava
  vazia.
- Exemplo concreto que expôs o problema: um tema com eventos
  declarados nas posições 1 e 3 (sem o 2, "com ordem") era aceito e
  devolvido como pronto pra jogo, com a violação presente só como nota
  informativa, sem efeito nenhum sobre o resultado.
- Descoberto em conversa direta durante a revisão da tarefa, ao
  perguntar sobre esse cenário específico (posições 1, 3) antes de dar
  a tarefa como concluída — não em teste automatizado (nenhum teste
  cobria esse caminho até então).
- Resolvido não com uma exclusão seletiva do pedaço problemático, mas
  com uma reformulação maior do desenho de validação do pacote
  `content`: qualquer violação, em qualquer lugar, agora recusa o
  pacote inteiro — ver
  [decisions/0013](<../decisions/0013-desenho-do-pacote-content.md>),
  decisão 1.

### <a id="2026-08-15-registro-de-sessao-incompleto-frente-a-ei-reg-01"></a>2026-08-15 — Registro interno de `session` incompleto frente a EI-REG-01

**Confirmado por:** leitura de código

*Resumo simples:* o registro que `session` mantém de tudo que acontece
numa partida (usado depois pelo relatório final) não guardava três
coisas que a Especificação já exige desde antes deste código existir:
o horário de cada acontecimento, o momento em que a sugestão de
estudo aparece na tela, e a distinção entre pausa explícita e
ociosidade.

*Detalhe técnico:*
- Raciocínio completo — o texto normativo (EI-REG-01, Conceito §12,
  RF-PAU-01, RF-REG-01) comparado item a item contra o código, incluindo
  a correção de uma conclusão errada no meio do caminho — em
  [analysis.md#2026-08-15-revisao-do-registro-de-sessao-contra-ei-reg-01](<analysis.md#2026-08-15-revisao-do-registro-de-sessao-contra-ei-reg-01>);
  não repetido aqui.
- Em código: `SessionEvent` (`SessionState.kt`, antes desta correção)
  não tinha campo de horário em nenhuma variante; `studySuggestionAvailable`
  (`SessionTransitions.kt`) calculava só um booleano, sem gravar no
  registro que a sugestão *de fato* apareceu; existia um único tipo de
  evento (`Paused`) pras duas situações de interrupção, sem guardar
  qual gatilho ocorreu.
- Resolvido acrescentando: campo `timestamp: Long` em toda variante de
  `SessionEvent`, recebido como parâmetro explícito por cada função de
  transição (mesmo padrão já usado pra `tagId`/`expectedTagId`); tipo
  novo `SessionEvent.StudySuggestionShown` e função
  `showStudySuggestion`, espelhando `HintUsed`/`useHint`; tipo novo
  `SessionEvent.WentIdle` e função `goIdle`, ao lado do `Paused`/`pause`
  já existente. Nota de acompanhamento acrescentada em
  [decisions/0008](<../decisions/0008-representacao-do-estado-da-sessao.md>),
  que afirmava cobrir "exatamente os fatos que EI-REG-01 já exige" —
  afirmação incompleta até esta correção.

### <a id="2026-08-15-mecanismo-de-pdf-incompativel-com-core"></a>2026-08-15 — Mecanismo de PDF de `decisions/0019` incompatível com o módulo `core`

**Confirmado por:** leitura de código e teste ao vivo

*Resumo simples:* a decisão que escolheu `android.graphics.pdf.PdfDocument`
pra gerar o PDF do relatório também afirma que o pacote `report` fica
inteiro "sem depender de nenhuma classe do Android" — as duas coisas
não podem ser verdade ao mesmo tempo, porque `PdfDocument` é uma
classe exclusiva do Android, e o pacote `report` mora dentro de `core`,
que é montado sem nada de Android.

*Detalhe técnico:*
- Raciocínio completo — leitura de `core/build.gradle.kts`, por que
  `android.graphics.pdf.PdfDocument`/`Canvas` não compilam num módulo
  Kotlin puro, e o precedente já existente no módulo pro mesmo tipo de
  problema (`connectivity`, decisions/0015) — em
  [analysis.md#2026-08-15-pdfdocument-incompativel-com-modulo-core-kotlin-puro](<analysis.md#2026-08-15-pdfdocument-incompativel-com-modulo-core-kotlin-puro>);
  não repetido aqui.
- Resolvido dividindo `report` do mesmo jeito que `connectivity` já
  divide: `core/report/` monta só dado (texto do CSV, lista de linhas
  do conteúdo do PDF), sem nenhuma classe do Android; `app/report/`
  desenha o PDF de verdade (`PdfDocument`/`Canvas`), escreve os dois
  arquivos no aparelho e monta o atalho de compartilhar. Testado por
  compilação real: `gradlew :app:assembleDebug`, `BUILD SUCCESSFUL`.
  Nota de acompanhamento acrescentada em
  [decisions/0019](<../decisions/0019-mecanismo-de-geracao-guarda-e-compartilhamento-do-relatorio.md>) —
  a ferramenta escolhida (`PdfDocument`) não muda, só onde o código que
  a usa mora.

### <a id="2026-08-17-caminho-antigo-de-reportfilewriter-nao-testavel-com-robolectric"></a>2026-08-17 — Caminho antigo de `ReportFileWriter.kt` não testável com Robolectric

**Confirmado por:** leitura de código

*Resumo simples:* `decisions/0025` escolheu Robolectric pra testar
`ReportFileWriter.kt`/`ReportShareIntent.kt` inteiros — mas dos dois
caminhos que `decisions/0019` já fixou (um por versão do Android), só
o mais novo (Android 10 em diante) dá pra testar assim. O mais antigo
(Android 7 a 9) depende de um retorno do Android que o Robolectric
nunca dispara.

*Detalhe técnico:*
- Raciocínio completo, com as três fontes que confirmam isso — em
  [analysis.md#2026-08-17-investigacao-de-teste-de-reportfilewriter-e-reportshareintent](<analysis.md#2026-08-17-investigacao-de-teste-de-reportfilewriter-e-reportshareintent>);
  não repetido aqui.
- Nota de acompanhamento acrescentada em
  [decisions/0025](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>) —
  a ferramenta escolhida (Robolectric) não muda pro caminho novo, só o
  alcance da decisão original, que presumia cobrir os dois caminhos.

### <a id="2026-08-18-sessionviewmodel-sem-acao-de-pausar-manual"></a>2026-08-18 — `SessionViewModel.kt` não tem ação de pausar por toque da pessoa

**Confirmado por:** leitura de código

*Resumo simples:* o Documento de Conceito, seção 12, exige dois
gatilhos distintos pro mesmo efeito de interrupção — um período sem
interação (ociosidade) e "uma ação explícita de pausar", acionada por
um controle que a pessoa aperta quando quiser. `SessionViewModel.kt`
já implementa o primeiro (`scheduleIdleTimeout`, automático, por
tempo), mas não expõe nenhum método equivalente pro segundo.

*Detalhe técnico:* `app/ui/SessionViewModel.kt` expõe `onSkipRequested`,
`onScreenAcknowledged`, `onContinueRequested`, `onExitRequested`,
`onExitCancelled`, `onExitConfirmed` — nenhum deles tem o efeito de
pausa manual (guardar o estado, sem apagar nada, sem confirmação,
diferente de `onExitConfirmed`). O único caminho que leva a `goIdle` +
`saveSessionState` hoje é `scheduleIdleTimeout`, disparado sozinho
depois de `configuration.idleThresholdMillis` sem tentativa nova —
nunca por um pedido direto da pessoa. Raciocínio completo de como essa
lacuna foi encontrada (releitura do Documento de Conceito contra os
documentos derivados) em
[analysis.md#2026-08-18-arquitetura-de-informacao-das-telas-do-motor](<analysis.md#2026-08-18-arquitetura-de-informacao-das-telas-do-motor>).

### <a id="2026-08-27-sessionviewmodel-ganha-onpauserequested"></a>2026-08-27 — `SessionViewModel.kt` ganha a ação de pausar por toque da pessoa

**Confirmado por:** leitura de código e teste ao vivo

*Resumo simples:* a lacuna registrada em
[2026-08-18](<#2026-08-18-sessionviewmodel-sem-acao-de-pausar-manual>)
está fechada — `SessionViewModel.kt` agora expõe `onPauseRequested()`,
que guarda o estado da sessão em disco na hora, sem apagar nada e sem
pedir confirmação, do mesmo jeito que a ociosidade automática já fazia.

*Detalhe técnico:* mecanismo completo (o que `onPauseRequested()`
chama, o que cancela, onde grava) descrito em
[architecture.md, Ligação com o núcleo do motor](<architecture.md#ligação-com-o-núcleo-do-motor>)
— não repetido aqui. Nenhuma decisão nova entre alternativas: é o
mesmo padrão já decidido em
[decisions/0024](<../decisions/0024-mecanismo-do-gatilho-de-ociosidade.md>),
aplicado a um gatilho manual em vez de automático, por isso não gerou
ADR própria. Dois testes escritos antes do código
(`SessionViewModelTest.kt`), confirmando comportamento observável
(estado gravado em disco, tipo de evento registrado, relógio de
ociosidade cancelado) sem depender de detalhe interno de implementação.
Testado ao vivo: `gradlew :app:testDebugUnitTest --tests
"org.nexo.motor.app.ui.SessionViewModelTest"`, `BUILD SUCCESSFUL`;
suíte completa (`:core:test :app:testDebugUnitTest`) rodada de novo,
sem quebra.

### <a id="2026-09-03-skipmessagecontent-nunca-mostra-a-sintese-de-cadeia"></a>2026-09-03 — `SkipMessageContent` nunca mostra a síntese de cadeia, mesmo quando ela existe

**Confirmado por:** leitura de código

*Resumo simples:* ao final de uma cadeia de eventos com pulo, a tela deveria mostrar um total
resumido de tudo que aconteceu na cadeia inteira — mas essa tela nunca chega a exibir esse total,
mesmo o dado já chegando pronto até ela.

*Detalhe técnico:*
- Raciocínio completo — comparação com `EventSummaryContent`, que já faz isso corretamente, e a
  regra exata do documento — em
  [analysis.md#2026-09-03-fundamentacao-em-documento-dos-quatro-pontos-do-revisor-testes](<analysis.md#2026-09-03-fundamentacao-em-documento-dos-quatro-pontos-do-revisor-testes>);
  não repetido aqui.
- `DA-RET-13` (documento 4, Projeto Arquitetônico): a síntese de cadeia aparece mesmo quando a
  cadeia termina com pulo, reduzida ao total consolidado.
- `SessionScreen.SkipMessageShown` (`SessionUiState.kt`) já carrega o campo `chainSynthesis`.
- `SkipMessageContent` (`SessionGameScreen.kt`) nunca lê esse campo em nenhum ramo.

Resolvido espelhando `EventSummaryContent`, que já fazia certo — ver
[tasks.md, Resolvidas](<tasks.md#resolvidas>).

### <a id="2026-09-03-leiaute-compacto-da-configuracao-nunca-mostra-o-nome-do-evento"></a>2026-09-03 — Leiaute compacto da tela de Configuração da sessão nunca mostra o nome do evento

**Confirmado por:** leitura de código

*Resumo simples:* numa sessão que cobre mais de um evento, a versão da tela de Configuração pra
celular mostra os controles de cada evento um embaixo do outro, mas sem nenhum nome identificando
qual bloco pertence a qual evento.

*Detalhe técnico:*
- Raciocínio completo — comparação com o requisito do wireframe e com o teste que já existia — em
  [analysis.md#2026-09-03-fundamentacao-em-documento-da-segunda-rodada-de-revisao-de-pr](<analysis.md#2026-09-03-fundamentacao-em-documento-da-segunda-rodada-de-revisao-de-pr>);
  não repetido aqui.
- `wireframe.md`, seção "Ponto de início / Configuração da sessão (DA-RET-03/04)", item 2 do
  leiaute celular: cada bloco leva "nome do evento, alternador 'Pular disponível', campo 'limiar
  de erro — dica', campo 'limiar de erro — sugestão de estudo'".
- `SessionConfigurationScreen.kt`, funções `CompactLayout`/`EventConfigBlock`: nenhuma das duas
  desenha `event.eventName` em texto — só o leiaute de tablet mostra o nome, na lista separada à
  esquerda.

### <a id="2026-09-03-mensagem-de-pulo-trata-posicoes-sem-resposta-como-intervalo-mesmo-quando-nao-sao"></a>2026-09-03 — Mensagem de pulo trata posições sem resposta como um intervalo contínuo, mesmo quando não são

**Confirmado por:** leitura de código

*Resumo simples:* se uma pessoa pular uma posição, responder a seguinte normalmente e pular outra
depois, a tela mostraria as duas posições puladas como se fosse um intervalo contínuo entre elas —
sugerindo, por engano, que a posição respondida no meio também ficou sem resposta.

*Detalhe técnico:*
- Raciocínio completo — comparação entre EI-PUL-05, EI-VAL-01/EI-PUL-04 e `buildSkipMessage` — em
  [analysis.md#2026-09-03-fundamentacao-em-documento-da-segunda-rodada-de-revisao-de-pr](<analysis.md#2026-09-03-fundamentacao-em-documento-da-segunda-rodada-de-revisao-de-pr>);
  não repetido aqui.
- `EI-PUL-05` (documento 3, seção 6.6) e `EI-VAL-01`/`EI-PUL-04` (mesmo documento, seções
  6.4/6.6): nada exige que pular uma posição force pular todo o resto do evento.
- `buildSkipMessage` (`core/summary/Summary.kt`): monta `unansweredPositions` percorrendo a lista
  de resultados posição a posição, sem checar contiguidade.
- `SkipMessageContent` (`SessionGameScreen.kt`): monta o texto unindo só a primeira e a última
  posição sem resposta por um traço, presumindo que elas são sempre contíguas.

Resolvido agrupando as posições sem resposta em blocos vizinhos, em vez de um único intervalo — ver
[tasks.md, Resolvidas](<tasks.md#resolvidas>).

### <a id="2026-09-03-conteudo-de-exemplo-nao-varia-disponibilidade-de-pular-entre-eventos"></a>2026-09-03 — Conteúdo de exemplo não varia a disponibilidade de pular entre eventos, como a ADR já exige

**Confirmado por:** leitura de código

*Resumo simples:* a decisão que criou o conteúdo de exemplo pedia, explicitamente, que a
disponibilidade de pular variasse entre os dois eventos de exemplo — mas os dois eventos foram
escritos com o mesmo valor.

*Detalhe técnico:*
- [decisions/0042](<../decisions/0042-conteudo-de-teste-visual-isolado-por-tipo-de-build.md>),
  Decisão, item 4: conteúdo de exemplo com "disponibilidade de pular variando entre eventos".
- `ConteudoInicial.kt` (`app/src/debug/`), antes desta correção: `skipAvailable = true` em
  "Evento 1" e em "Evento 2" — sem variação nenhuma.
- Achado na revisão final de PR (revisor-visao-de-conjunto).

Resolvido mudando `skipAvailable` de "Evento 2" para `false` — ver
[tasks.md, Resolvidas](<tasks.md#resolvidas>).

### <a id="2026-09-03-valores-de-preenchimento-sem-significado-quando-a-lista-de-exemplo-esta-vazia"></a>2026-09-03 — Dois valores de preenchimento sem significado real aparecem quando a lista de exemplo está vazia

**Confirmado por:** leitura de código

*Resumo simples:* em `MotorApp.kt`, duas contas usam um valor de reserva quando a lista de exemplo
não tem nenhum item — hoje isso nunca acontece de verdade, mas numa build de produção, onde essa
mesma lista ainda vem sempre vazia (decisions/0042), os dois valores de reserva apareceriam na
tela sem representar nada real.

*Detalhe técnico:*
- `selectedStartingPosition = conteudoInicialDePosicoesDeInicio().firstOrNull() ?: 1`: sem nenhuma
  posição de início disponível, mostra a posição `1` como se fosse selecionada, mesmo sem existir.
- `onPauseRequested = { current = AppScreen.Paused(configs.firstOrNull()?.eventName ?: "") }`: sem
  nenhum evento configurado, mostra a tela de sessão pausada com nome de evento vazio.
- Achado na revisão final de PR (revisor-valores-fixos).

Sem correção nesta tarefa — mesma causa raiz da pendência já aberta "Ligar `SessionViewModel` de
verdade..." (ver [tasks.md, Em aberto](<tasks.md#em-aberto>)): sem conteúdo real carregado, qualquer
valor de reserva aqui seria arbitrário; a correção de verdade só existe depois de resolvida a
pendência sobre onde o conteúdo importado fica guardado.

### <a id="2026-09-01-compose-1-12-0-exige-compilesdk-37"></a>2026-09-01 — Compose 1.12.0 exige `compileSdk` 37, um a mais que o já fixado (36)

**Confirmado por:** teste ao vivo

*Resumo simples:* declarar as dependências do Compose (Compose BOM
2026.08.00, decisions/0037) e tentar compilar o primeiro teste de tela
revelou que a versão atual de dez bibliotecas do Compose (`ui`,
`foundation`, `material3`, `animation`, `runtime`, entre outras, todas
1.12.0) exige `compileSdk` 37 — um a mais que o valor já fixado
(decisions/0012, `compileSdk` = 36).

*Detalhe técnico:*
- `gradlew :app:testDebugUnitTest` recusou o build, repetindo pra cada
  uma das dez bibliotecas a mesma mensagem do Android Gradle Plugin:
  "Dependency '...:1.12.0' requires libraries and applications that
  depend on it to compile against version 37 or later of the Android
  APIs" — em tradução livre, essa dependência exige compilar contra a
  versão 37 (ou mais nova) das APIs do Android.
- A mesma mensagem confirma, direto na fonte, que `compileSdk` e
  `targetSdk` são exigências independentes: "updating compileSdk...
  can be done separately from updating targetSdk... and minSdk" — em
  tradução livre, atualizar o `compileSdk` pode ser feito separado de
  atualizar o `targetSdk`/`minSdk`.
- Resolvido subindo `compileSdk` pra 37 em `app/build.gradle.kts`. Ver
  [decisions/0012](<../decisions/0012-versoes-de-plataforma-e-build-do-modulo-app.md>).
- Testado ao vivo depois da correção: `gradlew :app:compileDebugKotlin`
  e `gradlew :app:testDebugUnitTest --tests
  "org.nexo.motor.app.ui.SessionGameScreenTest"`, `BUILD SUCCESSFUL`
  nos dois.

### <a id="2026-09-07-continuar-do-consentimento-bloqueia-a-sessao-inteira-sem-aceitar-os-termos"></a>2026-09-07 — "Continuar" da tela de Consentimento bloqueia a sessão inteira sem aceitar os termos

**Confirmado por:** leitura de código

`EI-REG-03` (Especificação, seção 6.13) exige consentimento explícito só antes de registrar dado
que identifique a pessoa — "sem consentimento, a sessão segue sendo registrada normalmente, só sem
os dados de identificação". `ConsentScreen.kt` (já existente antes desta tarefa, comportamento
mantido) desabilita o botão "Continuar" até a caixa "Li e concordo" ser marcada — o único caminho
pra sair dessa tela é aceitar. Como o gatilho de entrada nessa tela, decidido em
[decisions/0045](<../decisions/0045-gatilho-de-consentimento-e-importar-conteudo.md>), passa a ficar
no meio do caminho de toda sessão nova (a partir de "Iniciar sessão"), essa trava passa a impedir
qualquer sessão de começar sem aceitar os termos — mais restritivo do que `EI-REG-03` exige.

Sem efeito prático até então: nenhuma tela do motor tem campo pra coletar nome ou papel da pessoa
ainda (o dado que `EI-REG-03` protege) — aceitar ou não os termos não mudava, até aqui, nenhum dado
realmente coletado. Só ficou visível porque o gatilho novo (`decisions/0045`) tornou a tela
alcançável de verdade pela primeira vez — antes disso, a trava existia só no código, nunca no
caminho real de uso.

**Corrigido na mesma tarefa:** `ConsentScreen.kt` para de desabilitar "Continuar" — o botão fica
sempre habilitado, e passa a informar tanto se "Li e concordo" foi marcada quanto se "lembrar" foi
marcada (`onContinueRequested(given, rememberChoice)`, antes só `onContinueRequested(rememberChoice)`).
`MotorApp.kt` só grava a escolha lembrada com o valor real de `given` (nunca fixo em `true`).
`wireframe.md` e o protótipo navegável (`design/prototipo-navegavel.js`) atualizados junto. Testado
ao vivo: `gradlew :app:testDebugUnitTest --tests "org.nexo.motor.app.ui.ConsentScreenTest"` e suíte
completa (`:core:test :app:testDebugUnitTest`), `BUILD SUCCESSFUL`.

### <a id="2026-12-14-retomar-sessao-pausada-tambem-depende-de-sessionconfiguration-nunca-persistida"></a>2026-12-14 — Retomar uma sessão pausada também depende de `SessionConfiguration`, nunca persistida

**Confirmado por:** leitura de código

*Resumo simples:* mesmo depois de decidir onde o pacote de conteúdo importado fica guardado
([decisions/0046](<../decisions/0046-armazenamento-do-conteudo-importado.md>)), reconstruir de
verdade uma sessão pausada continua impossível — falta um segundo dado, nunca guardado em disco: a
configuração que a pessoa escolheu ao iniciar aquela sessão (quais eventos, ponto de início,
limiares de dica e de pular, tempo de ociosidade).

*Detalhe técnico:*
- O construtor de `SessionViewModel` ([decisions/0026](<../decisions/0026-forma-de-sessionstate-tipos-de-content-e-construtor-do-viewmodel.md>))
  exige, além de `initialState` e `instance`, uma `SessionConfiguration` (`core/report/Report.kt`)
  — sem ela, não existe como saber se pular está disponível em cada evento, nem os limiares de
  dica/estudo, nem o tempo de ociosidade da sessão que está sendo retomada.
- `SessionStatePersistence.kt` ([decisions/0010](<../decisions/0010-persistencia-do-estado-de-sessao-pausada.md>))
  grava e lê só `SessionState` — nunca `SessionConfiguration`. Nenhum outro arquivo do módulo grava
  essa configuração em lugar nenhum.
- `SessionState` ([decisions/0027](<../decisions/0027-sessionstate-referencia-o-evento-atual-pelo-nome.md>))
  também não guarda a que instância de conteúdo a sessão pertence (`instanceName` ou equivalente)
  — mesmo com o pacote de conteúdo já localizável em disco depois de `decisions/0046`, não há campo
  nenhum, no estado persistido, que diga qual pacote reabrir.
- As duas faltas juntas — não só a ausência de `SessionConfiguration`, mas também a falta de
  referência à instância dentro de `SessionState` — são o que impede `MotorApp.kt` de reconstruir o
  `SessionViewModel` no botão "Retomar" de `PausedSessionScreen` hoje. Resolver isso fica como
  pendência própria, registrada em `tasks.md`, fora do alcance de
  [decisions/0046](<../decisions/0046-armazenamento-do-conteudo-importado.md>).

### <a id="2026-12-16-tempo-de-ociosidade-sem-unidade-decidida"></a>2026-12-16 — Campo "Tempo de ociosidade" da tela de Configuração nunca teve a unidade decidida em nenhum documento

**Confirmado por:** leitura de código

*Resumo simples:* a tela de Configuração da sessão sempre teve um campo de texto livre pra "Tempo
de ociosidade" (EI-NAV-05), mas nenhum documento da cascata nem nenhuma ADR dizia se o número
digitado ali representa segundos, minutos ou milissegundos — resolvido agora em
[decisions/0049](<../decisions/0049-unidade-do-campo-tempo-de-ociosidade.md>).

*Detalhe técnico:*
- `EI-NAV-05` e `EI-PAU-06` (Especificação, seções 6.15 e 6.12) fixam que esse valor é "escolhido
  na configuração de cada sessão" e vira `idleThresholdMillis` (`SessionConfiguration`,
  `core/report`) — nenhum dos dois, nem
  [decisions/0024](<../decisions/0024-mecanismo-do-gatilho-de-ociosidade.md>) (mecanismo do
  gatilho), decidia a unidade do texto que a pessoa digita.
- `SessionConfigurationScreen.kt` já recebia esse campo como `idleThresholdText: String` antes
  desta tarefa, sem nenhuma conversão consumindo esse texto em lugar nenhum — `SessionViewModel`
  nunca era instanciado.
- Resolvido em [decisions/0049](<../decisions/0049-unidade-do-campo-tempo-de-ociosidade.md>):
  texto interpretado em segundos.

### <a id="2026-12-16-leitura-de-peca-ainda-nao-chega-no-sessionviewmodel-real"></a>2026-12-16 — Leitura de peça por NFC ou Bluetooth ainda não chega no `SessionViewModel` de verdade

**Confirmado por:** leitura de código

*Resumo simples:* mesmo com `SessionViewModel` passando a ser instanciado de verdade dentro de
`MotorApp()` nesta tarefa, nenhum código liga isso à leitura física de peça — jogar com peça física
de verdade continua impossível; só os controles de tela (pular, continuar, sair, pausar) funcionam
de ponta a ponta hoje.

*Detalhe técnico:*
- [decisions/0020](<../decisions/0020-ligacao-entre-leitura-de-peca-e-a-tela.md>) já previa que
  "`MainActivity`... continua gerenciando a leitura de NFC e a ligação com `BleAccessoryService`,
  só repassando cada aviso pro `ViewModel` por função direta" — as duas propriedades que existem
  especificamente pra isso (`MainActivity.pieceReadListener`, `.radioStateListener`) continuam
  sempre `null`; nada as atribui, e `BleAccessoryService` nunca é vinculado (*bind*) a partir de
  `MotorApp()`.
- Não resolvido nesta tarefa, de propósito: `MotorApp()` hoje é testado via Robolectric sem uma
  `MainActivity` real hospedando o teste (`MotorAppTest.kt`, `createComposeRule()`); ligar o rádio
  exigiria decidir *como* repassar essa referência pra dentro do Composable (por exemplo,
  `LocalContext.current as MainActivity`, ou um parâmetro novo em `MotorApp()`) sem quebrar essa
  testabilidade — escolha real entre alternativas, fora do alcance desta tarefa (que era ligar o
  `ViewModel` à tela, não ao rádio). Pendência registrada em [tasks.md](<tasks.md#em-aberto>).

### <a id="2026-12-16-botoes-de-exportar-compartilhar-do-resultado-continuam-sem-ligacao"></a>2026-12-16 — Botões de exportar/compartilhar da tela de Resultado continuam sem ligação real

**Confirmado por:** leitura de código

*Resumo simples:* a tela de Resultado já mostra os três números reais (erros, pulos, pausas) depois
desta tarefa, mas os três botões (Exportar CSV, Exportar PDF, Compartilhar) continuam sem nenhum
efeito — tocar neles não faz nada.

*Detalhe técnico:*
- `MotorApp.kt`: `onExportCsv = {}`, `onExportPdf = {}`, `onShare = {}`, sem relação com os três
  arquivos já escritos e testados (`app/report/ReportFileWriter.kt`, `ReportPdfRenderer.kt`,
  `ReportShareIntent.kt`).
- Não é regressão desta tarefa — os três botões já eram sem efeito antes dela. `EI-PAU-04`/
  [decisions/0023](<../decisions/0023-geracao-do-relatorio-de-saida-antes-de-apagar-a-sessao.md>)
  só exigem o relatório gravado automaticamente ao sair ou ao terminar a sessão (mecanismo
  reaproveitado em `onExitConfirmed`, ver
  [architecture.md, Ligação com o núcleo do motor](<architecture.md#ligação-com-o-núcleo-do-motor>)),
  nunca que os botões da própria tela de Resultado funcionem — esses servem só pra consultar ou
  compartilhar de novo depois (`EI-REG-06`/`EI-REG-07`), uso que continua impossível. Pendência
  registrada em [tasks.md](<tasks.md#em-aberto>).

### <a id="2026-12-16-robolectric-nao-simula-pdfdocument-tambem-bloqueia-teste-de-integracao-do-motorapp"></a>2026-12-16 — Limite de `ReportPdfRenderer.kt` sob Robolectric também bloqueia teste de integração de `MotorApp()`

**Confirmado por:** teste ao vivo

*Resumo simples:* `ReportPdfRenderer.kt` já não era testável com Robolectric
([decisions/0025](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>), nota de
acompanhamento) — esse mesmo limite agora também bloqueia qualquer teste que clique de verdade em
"confirmar saída" ou "terminar a sessão" dentro de `MotorApp()`, porque os dois caminhos passam a
escrever o relatório de verdade (CSV e PDF).

*Detalhe técnico:*
- Raciocínio completo em
  [analysis.md#2026-12-16-robolectric-e-pdfdocument-ao-ligar-sessionviewmodel-de-verdade](<analysis.md#2026-12-16-robolectric-e-pdfdocument-ao-ligar-sessionviewmodel-de-verdade>);
  não repetido aqui.
- `MotorAppTest.kt` ajustado pra parar no ponto seguro de verificar (a confirmação de saída
  aparece); o trecho que chega no Resultado e volta pra Navegação segue sem teste automatizado,
  mesma categoria de `ReportPdfRenderer.kt` — pendência registrada em
  [tasks.md](<tasks.md#em-aberto>).

### <a id="2026-12-16-nome-de-arquivo-do-relatorio-reaproveitava-sanitizacao-do-pacote-zip"></a>2026-12-16 — Nome de arquivo do relatório reaproveitava a sanitização do pacote `.zip`, com extensão errada

**Confirmado por:** leitura de código

*Resumo simples:* o relatório da sessão (CSV e PDF) estava sendo escrito com nome errado — por
exemplo, "Instância.zip.csv" em vez de "Instância.csv" — porque a função usada pra montar esse nome
foi escrita pra outro propósito (nomear o pacote de conteúdo guardado), não pro relatório.

*Detalhe técnico:*
- `sanitizeInstanceFileName` (`core/content/ContentPackageStorage.kt`) sempre acrescenta `.zip` ao
  final — correto pro pacote de conteúdo guardado, mas `MotorApp.kt` reaproveitava essa mesma função
  pra montar o nome base do relatório, antes de concatenar `.csv`/`.pdf` por cima.
- Achado na revisão independente desta tarefa, antes de qualquer pessoa jogar uma sessão real —
  nenhum teste cobria `writeSessionReport`/o nome final do arquivo.
- Resolvido extraindo `sanitizeFileNameBase` (mesma regra de caractere seguro, sem a extensão fixa)
  em `ContentPackageStorage.kt`, reaproveitada tanto por `sanitizeInstanceFileName` (acrescenta
  `.zip`) quanto por `MotorApp.kt` (acrescenta `.csv`/`.pdf`) — nunca duas expressões regulares
  iguais em dois lugares.

### <a id="2026-12-16-tema-ordenado-sem-nenhum-evento-ordenado-derruba-sessionscope"></a>2026-12-16 — Tema "com ordem" sem nenhum evento "com ordem", no meio de uma cadeia de mais de um tema, derruba `SessionScope.kt`

**Confirmado por:** leitura de código

*Resumo simples:* o esquema de dado permite um tema marcado "com ordem" cujos eventos são todos
"avulsos" — uma combinação que nenhum documento decide o que significa. Se uma sessão atravessar
esse tema no meio do caminho (nem como ponto de entrada, nem como o último), o aplicativo trava.

*Detalhe técnico:*
- `core/session/SessionScope.kt`, função `sessionEventNames`: pra cada tema do alcance que não é
  o primeiro nem o último (`fromTheme`/`untilTheme`), calcula `orderedEvents.minBy{...}`/
  `.maxBy{...}` (sem `OrNull`) sobre os eventos "com ordem" daquele tema — se essa lista vier vazia,
  as duas funções lançam `NoSuchElementException`, derrubando o aplicativo em vez de mostrar
  qualquer erro pra quem joga.
- Não é código desta tarefa — `SessionScope.kt` já existia assim desde
  [decisions/0028](<../decisions/0028-combinacao-do-recorte-de-temas-e-eventos-numa-sessao.md>); só
  ficou alcançável agora que `SessionConfigurationBuilder.kt` (esta tarefa) monta sessões reais que
  atravessam mais de um tema, a partir de conteúdo importado de verdade, em vez de nunca ser
  chamado com dado real.
- `sessionScopeEventNames` (`app/ui/SessionConfigurationBuilder.kt`, esta tarefa) protege só o
  cálculo do próprio alcance (`untilTheme`/`untilEvent`) com um valor de reserva — não protege, e
  não tem como proteger de fora, os `minBy`/`maxBy` internos de `SessionScope.kt`, que presumem
  (sem o esquema de dado garantir) que todo tema "com ordem" incluído no recorte tem pelo menos um
  evento "com ordem".
- Sem correção nesta tarefa — decidir o que fazer (recusar esse conteúdo na importação, tratar
  esse tema como avulso, ou proteger `SessionScope.kt` com um valor de reserva) é escolha real
  entre alternativas, registrada como pendência em [tasks.md](<tasks.md#em-aberto>), sem ADR ainda.

### <a id="2026-12-16-fixture-de-teste-do-pacote-de-conteudo-nao-tinha-imagem-de-verdade"></a>2026-12-16 — Fixture de teste do pacote de conteúdo não tinha as imagens de verdade dentro do `.zip`

**Confirmado por:** teste ao vivo

*Resumo simples:* o `.zip` de teste compartilhado entre `ImportPickedContentPackageTest` e
`MotorAppTest` só tinha o `content.json` — nunca escrevia os arquivos `frame.png`/`zero.png` que o
próprio manifesto de teste referencia. Isso nunca deu problema porque nada lia essas imagens de
verdade; ao ligar a tela de Referência à imagem real (decisions/0050), quatro testes de
`MotorAppTest.kt` passaram a falhar com `ContentPackageException` (imagem não encontrada no
pacote).

*Detalhe técnico:*
- `contentPackageZip` (`app/src/test/.../ContentPackageTestFixtures.kt`): escrevia só a entrada
  `content.json` no `ZipOutputStream`.
- `contentPackageManifest`, no mesmo arquivo, já referenciava `"image": "frame.png"` em todo
  fotograma e `"zero_mark": {"image": "zero.png"}` em todo evento — caminhos que `ContentPackageArchive.readImage`
  (`core/content`) agora precisa resolver de verdade, porque `ReferenceContent`
  (`SessionGameScreen.kt`) passou a chamar essa leitura em vez de só mostrar o caminho como texto.
- Resolvido escrevendo também `frame.png` e `zero.png` no `.zip` de teste, com um PNG de um pixel
  só (`Bitmap.createBitmap` + `compress`). O modo gráfico padrão deste módulo é `LEGACY` (nenhum
  `@GraphicsMode(NATIVE)` nem `robolectric.properties` configurado) — mesmo nesse modo,
  `ShadowBitmapFactory.decodeByteArray` decodifica de verdade os bytes recebidos, via
  `javax.imageio.ImageIO`, devolvendo `null` se forem inválidos, nunca uma imagem de sucesso
  falsa; confirmado por leitura direta do bytecode de `shadows-framework`/`robolectric` 4.16.1.
  Testado ao vivo: `gradlew :core:test :app:testDebugUnitTest :app:assembleDebug`, `BUILD
  SUCCESSFUL`.

### <a id="2026-12-18-startscanandconnect-sem-checagem-de-permissao-de-bluetooth"></a>2026-12-18 — `startScanAndConnect()` não checava a permissão de Bluetooth antes de escanear

**Confirmado por:** leitura de código

*Resumo simples:* chamar `startScanAndConnect()` sem a permissão de Bluetooth concedida (Android 12
em diante) lança `SecurityException` — a função não checava isso antes de escanear.

*Detalhe técnico:*
- `BluetoothPermissions.kt` expõe `hasBluetoothPermissions(context)`; `startScanAndConnect()`
  (`BleAccessoryService.kt`) não chamava essa função.
- Resolvido: `startScanAndConnect()` passa a checar `hasBluetoothPermissions(this)` antes de
  `scanner.startScan()`, devolvendo `false` sem permissão.
- O pedido de permissão em si ([decisions/0018](<../decisions/0018-estrategia-de-permissao-de-bluetooth-e-nfc.md>))
  continua sem código — pendência em `tasks.md`.

### <a id="2026-12-18-comentario-de-mainactivity-ainda-chama-motorapp-de-navegador-de-demonstracao"></a>2026-12-18 — Comentário em `MainActivity.kt` ainda chama `MotorApp()` de "navegador de demonstração"

**Confirmado por:** leitura de código

*Resumo simples:* o comentário logo antes da chamada a `MotorApp()`, dentro de `MainActivity.kt`,
ainda descreve ela como "um navegador de demonstração entre as 7 telas escritas nesta tarefa — não
é a navegação final do motor", e aponta pra uma pendência (onde o conteúdo importado fica guardado)
já resolvida há dias.

*Detalhe técnico:*
- `MainActivity.kt`, comentário imediatamente antes de `setContent { NexoMotorTheme { MotorApp() } }`.
- [architecture.md, Ponto de entrada real (MotorApp)](<architecture.md#ponto-de-entrada-real-motorapp>)
  já registra `MotorApp()` como "ponto de entrada real das telas do motor", não demonstração, desde
  a resolução de
  [decisions/0040](<../decisions/0040-mecanismo-de-navegacao-entre-telas-do-motor.md>); a pendência
  "onde o conteúdo importado fica guardado" citada no comentário foi resolvida em
  [decisions/0046](<../decisions/0046-armazenamento-do-conteudo-importado.md>) (14-12-2026).
- Comentário nunca atualizado nas tarefas seguintes (decisions/0046, 0048, 0049, 0051), que foram,
  uma a uma, removendo exatamente as limitações que ele descreve.
- Resolvido removendo o comentário, nesta mesma tarefa, ao editar `MainActivity.kt` por outro motivo
  ([decisions/0052](<../decisions/0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md>)).

### <a id="2026-12-17-fixture-de-consentimento-nao-variava-finalidade-prazo"></a>2026-12-17 — Fixture de teste de `collection_purpose`/`retention_period` sempre no mesmo valor, teste da tela de Consentimento não provava a ligação real

**Confirmado por:** leitura de código

*Resumo simples:* os dois testes que provam que a tela de Consentimento mostra a finalidade e o
prazo reais da instância (decisions/0051) usavam sempre os mesmos dois valores da fixture
compartilhada de teste — então, mesmo que a função que monta o texto ignorasse o dado real e
devolvesse sempre a mesma frase fixa, os dois testes passariam do mesmo jeito.

*Detalhe técnico:*
- `ContentPackageTestFixtures.kt`, função `contentPackageManifest`, escrevia
  `"retention_period": "P1Y"` e `"collection_purpose": "teste"` direto na string do manifesto, sem
  parâmetro — diferente de `instanceName`/`themeName`/`events`, que já eram parametrizáveis.
- Achado na revisão independente desta tarefa (`revisor-testes`): se `instance.collectionPurpose`/
  `instance.retentionPeriod` fossem trocados, dentro de `consentTextFor` (`MotorApp.kt`), por um
  valor fixo coincidindo com o padrão da fixture, nenhum teste do arquivo pegaria o erro — não
  existia, em todo `MotorAppTest.kt`, nenhuma instância de teste com valores diferentes desses dois
  campos.
- Resolvido acrescentando os dois parâmetros opcionais (`retentionPeriod`, `collectionPurpose`) a
  `contentPackageManifest`, com os mesmos valores de antes como padrão (preserva todo teste já
  existente); os dois testes de Consentimento passam a guardar, dentro do próprio teste, uma versão
  do pacote com valores diferentes do padrão, provando de verdade que o texto muda com o dado real
  — ver [decisions/0051](<../decisions/0051-consentimento-recebe-a-instancia-real-via-appscreen.md>).

### <a id="2026-12-20-confirmar-saida-deixa-de-exigir-aparelho-para-o-caminho-sem-pdf"></a>2026-12-20 — Confirmar a saída dentro de `MotorApp()` real deixa de exigir aparelho ou emulador, pro caminho que não envolve PDF

**Confirmado por:** teste ao vivo

*Resumo simples:* a pendência registrada em
[2026-12-16](<#2026-12-16-robolectric-nao-simula-pdfdocument-tambem-bloqueia-teste-de-integracao-do-motorapp>)
dizia que clicar "confirmar saída" dentro do `MotorApp()` real derrubava
o teste, porque a escrita automática do relatório, na hora de sair,
desenhava o PDF de verdade (`android.graphics.pdf.PdfDocument`), que o
Robolectric não simula. Essa escrita automática deixou de existir
([decisions/0054](<../decisions/0054-exportar-relatorio-somente-sob-pedido-da-pessoa.md>)),
e o limite junto com ela — pro trecho que não envolve PDF.

*Detalhe técnico:*
- `SessionViewModel.onExitConfirmed` continua chamando
  `buildReportCsv`/`buildReportPdfLines` (`core/report`) antes de
  `deleteSessionState` — as duas são puras, sem nenhuma classe do
  Android, nunca foram a causa do limite. A causa era o que a função
  `writeReport`, passada por quem chamava `onExitConfirmed`, fazia com
  esse conteúdo: antes desta tarefa, `MotorApp.kt` chamava
  `renderReportPdf` (que usa `PdfDocument`) ali mesmo, na confirmação.
- Depois de [decisions/0054](<../decisions/0054-exportar-relatorio-somente-sob-pedido-da-pessoa.md>),
  `writeReport` só guarda `csv`/`pdfLines` em memória (`ReportContent`,
  `MotorApp.kt`) — `renderReportPdf` só é chamado se a pessoa pedir
  "Exportar" (formato PDF) ou "Compartilhar" na tela de Resultado, nunca
  na confirmação de saída.
- Três testes novos em `MotorAppTest.kt` confirmam isso ao vivo:
  confirmar a saída chega na tela de Resultado sem derrubar o teste;
  "Voltar à navegação" sem ter exportado nem compartilhado mostra o
  aviso; exportar CSV (nunca PDF, que continua exigindo aparelho)
  escreve o arquivo de verdade (conferido via
  `ShadowContentResolver`/`registerOutputStream`, mesma técnica de
  `ReportFileWriterTest.kt`) e libera "Voltar à navegação" direto.
  `gradlew :core:test :app:testDebugUnitTest :app:assembleDebug`,
  `BUILD SUCCESSFUL`.
- Continua exigindo aparelho ou emulador, sem mudança: exportar/
  compartilhar em formato PDF (chama `renderReportPdf` de verdade) —
  mesmo limite já registrado em
  [2026-08-17](<#2026-08-17-caminho-antigo-de-reportfilewriter-nao-testavel-com-robolectric>)
  e pendência em `tasks.md`.

### <a id="2026-12-22-peca-lida-com-a-referencia-a-mostra-e-ignorada"></a>2026-12-22 — Peça lida com a referência à mostra é ignorada, e nada leva a sessão adiante dali

**Confirmado por:** leitura de código

*Resumo simples:* toda sessão começa mostrando a referência — o fotograma anterior ou o marco
zero. A decisão do gatilho de toque diz que a referência avança quando uma peça é lida; o código,
porém, descarta qualquer peça lida enquanto a referência está na tela, e a tela de referência não
reage a toque. Numa sessão real, a partida fica parada na referência: só sair e pausar funcionam.

*Detalhe técnico:*
- [decisions/0032](<../decisions/0032-gatilho-de-toque-entre-estados-do-sessionscreen.md>),
  decisão 6: `Reference` e `AwaitingAttempt` "avançam quando uma peça física é lida".
- `SessionViewModel.onPieceRead` (`app/ui/SessionViewModel.kt`) começa com
  `if (_uiState.value.screen !is SessionScreen.AwaitingAttempt) return` — a leitura feita com
  `Reference` na tela é descartada.
- `ReferenceContent` (`app/ui/SessionGameScreen.kt`) só desenha a imagem, sem toque nenhum; a
  única passagem de `Reference` pra `AwaitingAttempt` no `SessionViewModel` é
  `onScreenAcknowledged`, que a tela nunca chama nesse estado.
- `SessionViewModelTest.kt` passa de `Reference` pra `AwaitingAttempt` chamando
  `onScreenAcknowledged()` direto — caminho que a tela real não oferece; nenhum teste de
  `MotorAppTest.kt` lê peça numa sessão real.
- Não é código desta tarefa — os três pontos já existiam assim antes dela. Sem correção aqui:
  pendência em [tasks.md](<tasks.md#em-aberto>).

### <a id="2026-12-27-prototipo-navegavel-tambem-para-na-referencia"></a>2026-12-27 — O protótipo navegável também para na referência: nenhuma peça pode ser simulada ali

**Confirmado por:** leitura de código

*Resumo simples:* o protótipo clicável das telas do motor tem a mesma falha que o aplicativo: a
tela de referência diz que está aguardando a próxima peça, mas o painel que simula a leitura da
peça não oferece botão nenhum nesse momento, e a tela não reage a toque. Toda sessão nova do
protótipo fica parada ali — só sair e pausar funcionam. Ao continuar pro próximo evento de uma
cadeia, o protótipo vai direto pra espera, sem referência nenhuma — o aplicativo mostra a última
peça preenchida do evento anterior.

*Detalhe técnico:*
- [decisions/0032](<../decisions/0032-gatilho-de-toque-entre-estados-do-sessionscreen.md>),
  decisão 6: `Reference` e `AwaitingAttempt` "avançam quando uma peça física é lida".
- [`design/prototipo-navegavel.js`](<../design/prototipo-navegavel.js>), função
  `renderizarSessionScreen`: o estado `Reference` desenha a imagem e o texto "Aguardando a próxima
  peça…", sem a camada de toque livre e sem botão.
- Mesmo arquivo, função `simuladorDeSessao`: os botões "Simular peça certa" e "Simular peça
  errada" só existem com `AwaitingAttempt`; com `Reference`, o painel cai no texto genérico "Fim do
  evento — use o botão da própria tela.", sem botão nenhum.
- Toda sessão nova do protótipo começa em `Reference` (`confirmarConsentimento`, e "Iniciar
  sessão" com escolha de consentimento lembrada). Chegam direto em `AwaitingAttempt` "Retomar", na
  tela de sessão pausada, e "Continuar", no fim de um evento com próximo evento na cadeia
  (`continuarProximoEvento`).
- No caso de "Continuar", `AwaitingAttempt` desenha "— sem imagem, só espera —": o evento seguinte
  começa sem referência. `EI-ENC-02` (Especificação, seção 6.11) diz que, ao continuar, "a
  referência nesse momento segue EI-SES-04, caso 3" — a última peça preenchida do evento anterior,
  como o aplicativo faz. O comentário do protótipo cita a mesma regra ("sem nenhuma imagem de
  transição") pra ir direto, escolha registrada em
  [analysis.md, 31-08-2026](<analysis.md#2026-08-31-verificacao-do-prototipo-navegavel-apos-revisao-de-pr>).
- O protótipo cobre os oito estados da tela de jogo com o gatilho de toque de decisions/0032
  ([decisions/0036](<../decisions/0036-ferramenta-e-fidelidade-do-prototipo-navegavel.md>),
  Decisão, ponto 3); o mesmo ponto parado, no aplicativo, está no achado de
  [22-12-2026](<#2026-12-22-peca-lida-com-a-referencia-a-mostra-e-ignorada>).
- [design/avaliacao-heuristica.md](<../design/avaliacao-heuristica.md>) avalia "Aguardando
  tentativa" e as situações seguintes, nunca a passagem da referência pra primeira tentativa.
- Sem correção nesta tarefa — pendência em [tasks.md](<tasks.md#em-aberto>).

### <a id="2026-12-27-sem-a-permissao-de-bluetooth-a-leitura-por-nfc-nao-chega-na-sessao"></a>2026-12-27 — Sem a permissão de Bluetooth, a leitura por NFC também não chega na sessão

**Confirmado por:** leitura de código

*Resumo simples:* recusar a permissão de Bluetooth deveria desligar só o caminho do acessório
externo — a peça encostada direto no celular (NFC) continuaria funcionando. No código, as duas
ligações saem juntas, da mesma chamada, que só acontece com a permissão concedida: sem ela
(recusada, ou com o pedido ainda sem resposta), nenhuma peça lida por NFC chega na sessão.

*Detalhe técnico:*
- [decisions/0053](<../decisions/0053-mecanismo-de-pedido-de-permissao-de-bluetooth.md>), Decisão,
  ponto 3: recusada a permissão, "o caminho por Bluetooth simplesmente não ativa, o caminho por NFC
  continua intacto" — mesma afirmação em
  [architecture.md, Ponto de entrada real (MotorApp)](<architecture.md#ponto-de-entrada-real-motorapp>).
- [decisions/0052](<../decisions/0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md>), Decisão,
  ponto 4: a função de ativação (`onGameSessionActivated`) grava os três ouvintes em `MainActivity`
  — inclusive `pieceReadListener`, o único que a leitura NFC (`onTagDiscovered`) usa — e vincula o
  `BleAccessoryService`.
- `MotorApp.kt`, `DisposableEffect(activeSession)`: só chama `onGameSessionActivated` com
  `hasBluetoothPermissions` verdadeiro, ou no retorno concedido do pedido
  (`bluetoothPermissionLauncher`); recusado, não chama nada.
- `MainActivity.kt`: `pieceReadListener` só recebe valor dentro de `onGameSessionActivated`;
  `onTagDiscovered` chama `pieceReadListener?.onPieceRead(...)` — com ele nulo, a etiqueta lida é
  descartada sem aviso. O mesmo vale pra `radioStateListener`, que leva o aviso de NFC desligado
  ([decisions/0044](<../decisions/0044-deteccao-de-nfc-bluetooth-desligado-no-aparelho.md>)).
- A mesma independência entre os dois caminhos está em
  [decisions/0017](<../decisions/0017-quem-decide-a-tecnologia-de-leitura.md>), Decisão (qual
  caminho funciona depende só do rádio ligado e da permissão concedida);
  [decisions/0018](<../decisions/0018-estrategia-de-permissao-de-bluetooth-e-nfc.md>), Contexto (a
  permissão de NFC não passa por pedido nenhum);
  [decisions/0052](<../decisions/0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md>), Decisão,
  ponto 1 (o NFC continua ligado com a `Activity` em primeiro plano, sem depender de permissão de
  risco); e no texto mostrado depois de uma recusa
  ([decisions/0053](<../decisions/0053-mecanismo-de-pedido-de-permissao-de-bluetooth.md>), Decisão,
  ponto 4: "Recusando, continua dando pra jogar normalmente, lendo a peça direto pelo celular.",
  conferido em `SessionGameScreenTest.kt`).
- Mesmo mecanismo, antes de ligado à sessão: achado de
  [16-12-2026](<#2026-12-16-leitura-de-peca-ainda-nao-chega-no-sessionviewmodel-real>).
- Três testes de `MotorAppTest.kt` conferem que, sem a permissão, `onGameSessionActivated` não é
  chamado (`decisions0053 - sem permissao e sem recusa anterior, nao ativa a sessao nem mostra
  aviso`, `decisions0053 - sem permissao e com recusa anterior, MotorApp mostra o aviso na tela de
  jogo`, `decisions0053 - resultado do pedido recusado nao ativa a sessao`) — como essa chamada é a
  mesma que liga o NFC, separar as duas ligações mexe nesses três testes.
- Não é código desta tarefa — `MotorApp.kt` e `MainActivity.kt` já eram assim desde
  decisions/0052 e decisions/0053. Sem correção aqui: separar a ligação do NFC da do Bluetooth
  envolve escolha real entre alternativas (por exemplo, duas chamadas separadas em `MotorApp()`, ou
  `MainActivity` checando a permissão só antes de vincular o `Service`) — pendência em
  [tasks.md](<tasks.md#em-aberto>), sem ADR ainda.

### <a id="2026-12-27-no-android-16-o-topo-das-telas-fica-por-baixo-da-barra-de-status"></a>2026-12-27 — Num aparelho com Android 16, o topo das telas fica por baixo da barra de status

**Confirmado por:** teste ao vivo

*Resumo simples:* num celular de verdade (Samsung Galaxy S21 FE, Android 16), o aplicativo ocupa
a tela inteira, inclusive a faixa de cima onde ficam o relógio e a bateria — e nenhuma tela do
motor reserva espaço pra essa faixa. O que fica no topo de cada tela aparece por baixo do relógio:
difícil de ler e, no caso de "Sair", difícil de tocar.

*Detalhe técnico:*
- Visto por captura de tela tirada do próprio aparelho (`adb exec-out screencap`), em quatro
  telas: Navegação (campo "Buscar", botão "Importar conteúdo"), Importar conteúdo ("Voltar"), tela
  de jogo ("Sair", botão de pausar) e Resultado (os três números — "Erros", "Pulos", "Pausas" —
  ficam inteiros dentro da faixa da barra de status). Tocar em "Sair" exigiu mais de uma
  tentativa.
- A confirmação visual anterior da tela inteira
  ([analysis.md, 04-09-2026](<analysis.md#2026-09-04-confirmacao-visual-real-da-ausencia-da-barra-nativa>))
  usou um emulador com Android 14 (`system-images;android-34`), onde isso não apareceu; o módulo
  tem `targetSdk` 36
  ([decisions/0012](<../decisions/0012-versoes-de-plataforma-e-build-do-modulo-app.md>)). A ligação
  entre a versão do Android e esse comportamento fica a confirmar na documentação oficial, ao
  desenhar a correção.
- A ferramenta de teste das telas, sem aparelho
  ([decisions/0037](<../decisions/0037-ferramenta-de-teste-das-telas-compose.md>), Robolectric), não
  cobre o desenho de borda a borda da tela — a mesma ADR, ponto 4, registra que nenhuma tela do
  motor exigia isso. A moldura da janela vem do tema XML, separado do tema do Compose
  ([pitfalls.md, 01-09-2026](<pitfalls.md#2026-09-01-sem-tema-xml-noactionbar-a-barra-nativa-cobre-o-compose>);
  `themes.xml` em
  [architecture.md, Esqueleto mínimo e versões de build](<architecture.md#esqueleto-mínimo-e-versões-de-build>)).
- Sem correção nesta tarefa — pendência em [tasks.md](<tasks.md#em-aberto>).

### <a id="2026-12-27-textos-e-icone-de-pausa-escuros-sobre-o-fundo-escuro"></a>2026-12-27 — Textos e ícone de pausar escuros sobre o fundo escuro, no tema escuro

**Confirmado por:** teste ao vivo

*Resumo simples:* no mesmo celular, com o tema escuro do aparelho, parte dos textos e o ícone de
pausar aparecem pretos sobre o fundo quase preto — quase invisíveis. Os botões com cor própria
aparecem normalmente.

*Detalhe técnico:*
- Visto por captura de tela, no mesmo teste: "Pacote aceito" (Importar conteúdo), a mensagem de
  não correspondência da tela de jogo ("Essa peça não é a próxima da sequência."), os três números
  do Resultado e o ícone de pausar. Já "Importar conteúdo", "Selecionar arquivo (.zip)", "Voltar à
  navegação", "Exportar", "Compartilhar", "Sair" e "Pular peça" aparecem legíveis.
- Contraste bem abaixo do nível comum já exigido em
  [decisions/0035](<../decisions/0035-sistema-visual-cor-tipografia-forma-contraste.md>), ponto 6
  (4,5 para 1 em texto normal; 3 para 1 em componente gráfico, caso do ícone de pausar). O tema
  segue o do sistema (mesma ADR, ponto 3) — no aparelho do teste, o escuro.
- Causa provável, a confirmar ao desenhar a correção: texto e ícone soltos, fora de um componente
  que defina a cor de conteúdo pro tema (como `Surface`), ficam com a cor padrão do Compose
  (preto) em vez da cor do tema escuro — caso de `SessionGameScreen.kt`, que desenha a mensagem e
  o ícone direto dentro de `Box`.
- Cor não é conferida por teste automático:
  [decisions/0037](<../decisions/0037-ferramenta-de-teste-das-telas-compose.md>), ponto 5, deixa a
  fidelidade visual pro protótipo e pra avaliação heurística (mesma régua em
  [architecture.md, Interface](<architecture.md#interface>)). O ícone de pausar vem de
  [decisions/0041](<../decisions/0041-fonte-de-icone-do-botao-de-pausar.md>).
- Sem correção nesta tarefa — pendência em [tasks.md](<tasks.md#em-aberto>).

### <a id="2026-12-27-com-a-referencia-a-mostra-o-aviso-de-nfc-desligado-nao-aparece"></a>2026-12-27 — Com a referência à mostra e o NFC desligado, nenhum aviso aparece

**Confirmado por:** teste ao vivo

*Resumo simples:* no mesmo celular, com o NFC desligado e a referência na tela, a tela não avisou
nada, e a peça encostada não teve efeito até o NFC ser ligado à mão. O aviso de rádio desligado só
existe na tela "aguardando tentativa" — e a referência também espera uma peça.

*Detalhe técnico:*
- O aviso ("NFC desligado") é o campo `disabledRadio`, que só existe em
  `SessionScreen.AwaitingAttempt`
  ([decisions/0044](<../decisions/0044-deteccao-de-nfc-bluetooth-desligado-no-aparelho.md>)); a
  posição dele está em
  [design/wireframe.md, Tela de jogo — posição dos elementos comuns](<../design/wireframe.md#tela-de-jogo--posição-dos-elementos-comuns>).
  Com a referência na tela, ele não tem onde aparecer.
- Com o NFC ligado, a peça encostada chegou na sessão e virou a negativa — a leitura em si
  funcionou. O estado do rádio chega na sessão pelo `radioStateListener`, gravado na ativação da
  sessão (achado sobre
  [o NFC sem a permissão de Bluetooth](<#2026-12-27-sem-a-permissao-de-bluetooth-a-leitura-por-nfc-nao-chega-na-sessao>));
  este teste não chegou a mostrar "aguardando tentativa" com o NFC desligado, então não separa a
  falta do campo na referência de uma eventual falta do próprio aviso de rádio.
- Sem correção nesta tarefa — parte da pendência sobre o botão "Pular peça" e o aviso de conexão
  na tela de referência, em [tasks.md](<tasks.md#em-aberto>).

### <a id="2026-12-27-pedido-de-permissao-de-bluetooth-interrompido-contava-como-concedido"></a>2026-12-27 — Pedido de permissão de Bluetooth interrompido contava como concedido

**Confirmado por:** leitura de código

*Resumo simples:* quando o pedido de permissão de Bluetooth é interrompido antes de a pessoa
responder, o sistema devolve uma resposta vazia. O aplicativo lia essa resposta vazia como "tudo
concedido" e ligava o acessório por Bluetooth mesmo sem permissão nenhuma.

*Detalhe técnico:*
- `MotorApp.kt`, retorno do pedido (`bluetoothPermissionLauncher`, contrato
  `RequestMultiplePermissions`), como escrito desde a implementação de
  [decisions/0053](<../decisions/0053-mecanismo-de-pedido-de-permissao-de-bluetooth.md>):
  `results.values.all { it }`.
- Pedido interrompido chega com as duas listas vazias, a tratar como cancelamento; o contrato
  `RequestMultiplePermissions` monta o mapa juntando as duas listas, então listas vazias dão mapa
  vazio; e `all`, sobre um mapa vazio, devolve verdadeiro. Uma fonte oficial pra cada um dos três
  pontos, lida em
  [analysis.md](<analysis.md#2026-12-27-implementacao-de-decisions-0057>).
- decisions/0053, Decisão, ponto 3 (o acessório liga só com a permissão concedida), e
  [decisions/0018](<../decisions/0018-estrategia-de-permissao-de-bluetooth-e-nfc.md>),
  Consequências (o `BleAccessoryService` só inicia depois da permissão concedida): ligar o
  acessório nesse caso contraria as duas.
- Como o retorno do pedido decide se o acessório liga:
  [architecture.md, Ponto de entrada real (MotorApp)](<architecture.md#ponto-de-entrada-real-motorapp>).

### <a id="2026-12-27-com-a-sessao-pausada-a-peca-lida-continua-chegando-a-sessao"></a>2026-12-27 — Com a sessão pausada, a peça lida continua chegando à sessão

**Confirmado por:** leitura de código

*Resumo simples:* depois de pausar, a sessão continua guardada na memória do aplicativo, pra
"Retomar" seguir dali — e a leitura de peça continua ligada a ela. Uma peça encostada com a tela
de Sessão pausada à mostra vira tentativa da sessão já pausada.

*Detalhe técnico:*
- `MotorApp.kt`: as duas ligações de leitura seguem `DisposableEffect(activeSession)`
  ([decisions/0052](<../decisions/0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md>), ponto
  3; [decisions/0057](<../decisions/0057-ligacao-do-nfc-separada-da-ligacao-do-bluetooth.md>)).
  Pausar (`onPauseRequested`) leva à Sessão pausada sem mexer em `activeSession` — "Retomar" volta
  pra mesma sessão, ainda em memória (teste `decisions0056` de `MotorAppTest.kt`).
- `SessionViewModel.onPieceRead` aceita a peça sempre que a situação guardada da tela de jogo é
  `Reference` ou `AwaitingAttempt`, sem olhar se a sessão está pausada; `onPauseRequested` não troca
  essa situação. `recordAttempt` (`core/session/SessionTransitions.kt`) também não olha
  `SessionState.paused`.
- Cada tentativa recomeça o relógio de ociosidade (`scheduleIdleTimeout`), que `onPauseRequested`
  tinha cancelado.
- Diverge de EI-VAL-01 (a posição esperada é a de "uma sessão em curso") e EI-PAU-01 (a pausa marca
  a sessão como pausada) —
  [Especificação](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>),
  seções 6.4 e 6.12.
- Com a permissão de Bluetooth concedida, as duas leituras já seguiam a mesma `activeSession` desde
  decisions/0052; com a leitura por NFC ligada sem depender dessa permissão (decisions/0057), vale
  também sem ela. Leitura de código que levou a este achado em
  [analysis.md](<analysis.md#2026-12-27-implementacao-de-decisions-0057>).
- Decidir quando a leitura deixa de chegar à sessão pausada (desfazer as duas ligações ao pausar e
  refazê-las ao retomar; o próprio `SessionViewModel` recusando a peça com a sessão pausada) é
  escolha real entre alternativas — pendência em [tasks.md](<tasks.md#em-aberto>), sem ADR ainda.
- As saídas da sessão (sair, terminar, "Sair da sessão") têm regra própria, em decisions/0052,
  ponto 3 — ver o achado de
  [28-12-2026](<#2026-12-28-depois-de-sair-ou-de-terminar-a-sessao-continuava-recebendo-a-peca-lida>).

### <a id="2026-12-28-depois-de-sair-ou-de-terminar-a-sessao-continuava-recebendo-a-peca-lida"></a>2026-12-28 — Depois de sair ou de terminar, a sessão continuava recebendo a peça lida

**Confirmado por:** leitura de código

*Resumo simples:* a leitura de peça deveria se soltar de uma sessão assim que ela termina — ao
confirmar a saída, ao chegar ao fim, ou ao escolher "Sair da sessão" na tela de Sessão pausada. No
código, ela só se soltava no "Voltar à navegação" do Resultado: no próprio Resultado, e na
Navegação depois de "Sair da sessão", uma peça encostada ainda virava tentativa da sessão
encerrada. Com o tempo de ociosidade preenchido, a sessão encerrada podia voltar a aparecer como
pausada na abertura seguinte do aplicativo.

*Detalhe técnico:*
- [decisions/0052](<../decisions/0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md>), Decisão,
  ponto 3: o `DisposableEffect(activeSession)` desfaz a ligação "cobrindo, de uma vez só, toda
  troca de sessão e toda saída da tela de jogo (sair, terminar sem próximo evento, voltar à
  Navegação)".
- `MotorApp.kt`, como escrito desde a implementação de decisions/0052: `activeSession` só voltava a
  `null` no "Voltar à navegação" do Resultado; `finishSessionAndShowResult` (saída confirmada e fim
  sem próximo evento) e o "Sair da sessão" da Sessão pausada (`deleteSessionState`) não mexiam
  nela.
- `SessionViewModel.onExitConfirmed` cancela o relógio de ociosidade e apaga o arquivo da sessão
  pausada, mas não troca a situação guardada da tela de jogo: com `Reference` ou `AwaitingAttempt`
  guardada, a peça lida depois disso ainda passava por `onPieceRead`, que registra a tentativa e
  recomeça o relógio. Vencido o prazo, `goIdle` regravava o arquivo que a saída tinha apagado, e a
  abertura seguinte mostrava a Sessão pausada de uma sessão já encerrada, antes da cópia escondida
  do relatório (`launchScreenFor`).
- Com a permissão de Bluetooth concedida, isso valia desde decisions/0052; com ela recusada, a
  leitura por NFC nem chegava a ligar à sessão
  ([achado de 27-12-2026](<#2026-12-27-sem-a-permissao-de-bluetooth-a-leitura-por-nfc-nao-chega-na-sessao>)).
  Leitura de código que levou a este achado em
  [analysis.md](<analysis.md#2026-12-28-codigo-anterior-a-decisions-0057-saidas-da-sessao-e-pontos-vizinhos>).
- Como cada saída encerra a sessão em memória:
  [architecture.md, Ponto de entrada real (MotorApp)](<architecture.md#ponto-de-entrada-real-motorapp>).

### <a id="2026-12-28-a-peca-lida-por-nfc-chega-a-sessao-fora-da-linha-principal-do-aplicativo"></a>2026-12-28 — A peça lida por NFC chega à sessão fora da linha principal do aplicativo

**Confirmado por:** leitura de código

*Resumo simples:* o aplicativo faz mais de uma coisa ao mesmo tempo, cada uma numa "linha de
execução" própria; a tela e os botões usam a principal. O aviso de peça lida por NFC chega por
outra linha e muda o estado da sessão sem proteção nenhuma — se coincidir, no mesmo instante, com
um toque num botão ou com o fim do tempo de ociosidade, um dos dois registros pode se perder. É
raro (questão de milésimos de segundo), mas possível.

*Detalhe técnico:*
- `MainActivity.onTagDiscovered` repassa a peça a `pieceReadListener?.onPieceRead(...)` direto,
  sem trocar de linha de execução. O retorno do modo leitor de NFC chega fora da linha principal —
  fontes oficiais lidas em
  [analysis.md](<analysis.md#2026-12-28-codigo-anterior-a-decisions-0057-saidas-da-sessao-e-pontos-vizinhos>).
- `SessionViewModel.kt`: `sessionState` e `idleJob` são `var` comuns, sem trava. `onPieceRead` lê e
  grava os dois (`recordAttempt`, `scheduleIdleTimeout`); pela linha principal, `onSkipRequested`,
  `onPauseRequested`, `onExitConfirmed` e o próprio relógio de ociosidade (`viewModelScope`) gravam
  os mesmos.
- Efeitos possíveis de uma coincidência: uma tentativa, um pulo, uma pausa ou uma ociosidade some
  do registro e do relatório; ou o relógio recomeçado pela leitura escapa do cancelamento feito por
  `onExitConfirmed`/`onPauseRequested` e regrava depois o arquivo da sessão pausada.
- Caminho do acessório: `BleAccessoryService` chama `connectGatt` sem `Handler`, numa versão cuja
  referência oficial não diz em que linha de execução os retornos chegam —
  `onCharacteristicChanged` provavelmente na mesma situação, sem confirmação na fonte.
- Nenhum teste exercita isso: `MotorAppTest.kt` entrega a peça dentro de `runOnIdle`, e
  `MainActivityTest.kt` por `dispatchTagDiscovered` — os dois na linha principal.
- Não é código desta tarefa — `onTagDiscovered` e `SessionViewModel.kt` já eram assim desde
  decisions/0052; com a leitura por NFC ligada sem depender da permissão de Bluetooth
  (decisions/0057), vale também sem ela. Decidir onde a leitura passa pra linha principal (em
  `MainActivity` e `BleAccessoryService`, antes de avisar; ou dentro do `SessionViewModel`) é
  escolha real entre alternativas — pendência em [tasks.md](<tasks.md#em-aberto>), sem ADR ainda.

### <a id="2026-12-28-girar-o-aparelho-no-meio-de-uma-sessao-perde-a-sessao"></a>2026-12-28 — Girar o aparelho no meio de uma sessão perde a sessão, e o relógio de ociosidade dela continua correndo

**Confirmado por:** leitura de código

*Resumo simples:* girar o celular, ou trocar entre tema claro e escuro, faz o Android recriar a
tela do aplicativo. A sessão em jogo não sobrevive a isso: o aplicativo volta pra tela inicial. A
sessão perdida, porém, continua com o relógio de ociosidade correndo e, vencido o prazo, grava o
arquivo da sessão pausada — na abertura seguinte, aparece uma "Sessão pausada" que a pessoa nunca
pausou.

*Detalhe técnico:*
- `AndroidManifest.xml`: `MainActivity` sem `android:configChanges` — girar o aparelho ou trocar o
  tema recria a `Activity`.
- `MotorApp.kt`: `current` e `activeSession` usam `remember`, que não sobrevive à recriação —
  `current` volta a `launchScreenFor`, e `activeSession` a `null`.
- `activateSession` cria o `SessionViewModel` direto, fora de qualquer `ViewModelStore`: o
  `viewModelScope` dele nunca é cancelado. O relógio (`scheduleIdleTimeout`, que começa já na
  criação) vence e chama `goIdle` + `saveSessionState` no mesmo arquivo de toda sessão
  (`pausedSessionFile`) — inclusive por cima do arquivo de outra sessão pausada depois.
- Só com o "Tempo de ociosidade" preenchido: vazio, vira `Long.MAX_VALUE`
  (`idleThresholdMillisFrom`, `SessionConfigurationBuilder.kt`).
- As ligações de leitura acompanham a recriação: o `onDispose` da composição antiga chama as
  funções de desligar da `Activity` antiga.
- Não é código desta tarefa — existe desde que `MotorApp()` passou a criar o `SessionViewModel` de
  verdade. Decidir como a sessão sobrevive à tela recriada é escolha real entre alternativas (por
  exemplo, guardar o `SessionViewModel` num `ViewModelStore`; ou declarar em `configChanges` as
  mudanças que a própria tela trata) — pendência em [tasks.md](<tasks.md#em-aberto>), sem ADR
  ainda.

### <a id="2026-12-28-sair-da-sessao-na-sessao-pausada-nao-pede-confirmacao-nem-gera-o-relatorio"></a>2026-12-28 — "Sair da sessão", na tela de Sessão pausada, não pede confirmação nem gera o relatório

**Confirmado por:** leitura de código

*Resumo simples:* sair de uma sessão apaga o progresso que dava pra retomar; por isso a
Especificação exige confirmar antes e gerar o relatório do que aconteceu até ali. Pela tela de
jogo, é assim. Pela tela de Sessão pausada, "Sair da sessão" apaga direto — sem perguntar, sem
relatório e sem a tela de Resultado —, e volta pra Navegação.

*Detalhe técnico:*
- EI-PAU-03 (sair exige confirmação explícita) e EI-PAU-04 (o relatório é gerado antes de apagar o
  estado retomável) — Especificação, seção 6.12; DA-RET-14 (Resultado mostrado ao final de toda
  sessão, inclusive ao sair antes do fim) e DA-RET-15 (aviso explícito antes de apagar o progresso
  retomável) — Projeto Arquitetônico, seção 6.6.
- `PausedSessionScreen.kt`: o botão "Sair da sessão" chama `onExitRequested` direto, sem janela de
  confirmação.
- `MotorApp.kt`: o `onExitRequested` da Sessão pausada chama `deleteSessionState` e vai pra
  `AppScreen.Navigation` — nunca `onExitConfirmed`, que entrega o registro da sessão
  (decisions/0023, decisions/0056), nem `AppScreen.Result`. A tabela de encadeamento de
  [architecture.md, Ponto de entrada real (MotorApp)](<architecture.md#ponto-de-entrada-real-motorapp>)
  descreve esse mesmo caminho.
- Com a sessão pausada ainda em memória (pausada sem fechar o aplicativo), o `SessionViewModel`
  existe, com o registro. Com a sessão pausada lida do arquivo, na abertura do aplicativo, faltam a
  configuração e a instância pra montar o relatório — mesma falta do
  [achado de 14-12-2026](<#2026-12-14-retomar-sessao-pausada-tambem-depende-de-sessionconfiguration-nunca-persistida>).
- Não é código desta tarefa — a falta de confirmação e de relatório nessa saída já existia desde
  [decisions/0040](<../decisions/0040-mecanismo-de-navegacao-entre-telas-do-motor.md>). Pendência em
  [tasks.md](<tasks.md#em-aberto>).

### <a id="2026-12-28-a-ociosidade-marca-a-sessao-como-pausada-sem-mudar-a-tela-de-jogo"></a>2026-12-28 — A ociosidade marca a sessão como pausada sem mudar a tela de jogo, e a peça seguinte conta como tentativa

**Confirmado por:** leitura de código e teste ao vivo

*Resumo simples:* pela regra, ociosidade e pausa têm o mesmo efeito — só muda o que dispara cada
uma. Pausar pelo botão leva à tela de Sessão pausada. Vencido o tempo de ociosidade, a sessão é
marcada como pausada e gravada, mas nada muda na tela: a pessoa não fica sabendo, e a próxima peça
encostada conta como tentativa, sem passar por "Retomar". A única marca é a pausa contada no
Resultado.

*Detalhe técnico:*
- RF-PAU-01
  ([Requisitos](<../../../docs/docs-VMODEL-visao-geral/2 - requisitos-conceito-geral.md>), seção
  6.12): "Ociosidade e pausa têm o mesmo efeito: o estado é guardado e retomado exatamente de onde
  parou. A diferença entre as duas é apenas o que dispara cada uma." EI-PAU-01
  ([Especificação](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>),
  seção 6.12): nos dois casos, o motor "marca a sessão como pausada".
- `SessionViewModel.kt`, `scheduleIdleTimeout`: vencido o prazo, chama `goIdle` e
  `saveSessionState`, sem trocar a situação da tela de jogo (`setScreen`).
  [decisions/0024](<../decisions/0024-mecanismo-do-gatilho-de-ociosidade.md>) fixa o relógio — o
  que o liga, o que o reinicia e o que ele faz ao vencer —, sem tratar do que a tela mostra.
- `MotorApp.kt`: durante o jogo, só o botão de pausar (`onPauseRequested`) leva a
  `AppScreen.Paused`; nada acompanha a ociosidade. Depois dela, a Sessão pausada só aparece se o
  aplicativo for aberto de novo, a partir do arquivo gravado (`launchScreenFor`).
- A peça lida depois da ociosidade vira tentativa pelo mesmo caminho do
  [achado de 27-12-2026](<#2026-12-27-com-a-sessao-pausada-a-peca-lida-continua-chegando-a-sessao>):
  `onPieceRead` só olha a situação da tela de jogo, e `recordAttempt` não olha se a sessão está
  pausada.
- Visto num celular de verdade: a cópia escondida do relatório registrou `WentIdle` 600 segundos
  depois do começo da sessão, sem tentativa até ali; a tela de jogo continuou à mostra, a peça
  encostada depois virou `AttemptRejected` e a negativa, e o Resultado mostrou "Pausas: 1" —
  registros em
  [analysis.md](<analysis.md#2026-12-28-ociosidade-numa-sessao-real-sem-nada-mudar-na-tela>).
- Não é código desta tarefa — `scheduleIdleTimeout` é assim desde decisions/0024. Decidir o que a
  tela mostra quando a ociosidade vence (por exemplo, a mesma Sessão pausada do botão de pausar;
  ou um aviso na própria tela de jogo) é escolha real entre alternativas — pendência em
  [tasks.md](<tasks.md#em-aberto>), sem ADR ainda.

### <a id="2026-12-28-retomar-com-a-sessao-na-memoria-nao-tirava-a-sessao-da-pausa"></a>2026-12-28 — "Retomar", com a sessão ainda na memória, não tirava a sessão da pausa nem religava o relógio de ociosidade

**Confirmado por:** leitura de código

*Resumo simples:* pausar marca a partida como pausada e para o relógio do tempo sem tentativa. O
"Retomar" da tela de Sessão pausada levava de volta à partida sem desfazer nenhuma das duas coisas:
a partida seguia marcada como pausada, e o relógio só voltava a contar na próxima tentativa — uma
partida retomada e deixada de lado nunca chegava a pausar sozinha.

*Detalhe técnico:*
- RF-PAU-01
  ([Requisitos](<../../../docs/docs-VMODEL-visao-geral/2 - requisitos-conceito-geral.md>), seção
  6.12): o estado pausado é "retomado exatamente de onde parou". EI-PAU-06
  ([Especificação](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>),
  seção 6.12): o tempo sem tentativa é contado dentro da sessão em curso.
- `MotorApp.kt`, `AppScreen.Paused`, como escrito desde que `MotorApp()` passou a criar o
  `SessionViewModel` de verdade: o "Retomar" (`onResumeRequested` de `PausedSessionScreen`) voltava
  `gameUiState` ao conteúdo de demonstração e trocava pra `AppScreen.Game` — com a sessão ainda em
  `activeSession`, a tela de jogo voltava a mostrar o mesmo `SessionViewModel`, sem nenhuma chamada
  a ele.
- `SessionViewModel.kt`: nenhum método chamava `resume` (`core/session/SessionTransitions.kt`), a
  única função do núcleo que volta `SessionState.paused` a falso; `onPauseRequested` cancelava o
  relógio de ociosidade, e só `onPieceRead` o recomeçava.
- O mesmo "Retomar", com a sessão lida do arquivo, na abertura do aplicativo: achado de
  [14-12-2026](<#2026-12-14-retomar-sessao-pausada-tambem-depende-de-sessionconfiguration-nunca-persistida>).
- Como "Retomar" tira a sessão da pausa:
  [architecture.md, Ligação com o núcleo do motor](<architecture.md#ligação-com-o-núcleo-do-motor>).

### <a id="2026-12-28-prototipo-navegavel-sem-o-caminho-da-ociosidade"></a>2026-12-28 — O protótipo navegável só pausa pelo botão, e o "Retomar" dele volta sempre a "aguardando tentativa"

**Confirmado por:** leitura de código

*Resumo simples:* no protótipo clicável das telas, a partida só pausa pelo botão de pausar — nada
simula o tempo sem tentativa vencendo —, e "Retomar" leva sempre a "aguardando tentativa", não à
situação em que a partida parou. No aplicativo, o tempo vencido leva à mesma tela de Sessão pausada,
e "Retomar" volta à situação guardada.

*Detalhe técnico:*
- [decisions/0060](<../decisions/0060-ociosidade-leva-a-tela-de-sessao-pausada.md>), decisões 1 e 4:
  a ociosidade vencida leva à Sessão pausada, e "Retomar" volta exatamente à situação guardada da
  tela de jogo.
- [`design/prototipo-navegavel.js`](<../design/prototipo-navegavel.js>): o tempo de ociosidade só é
  guardado (`TEMPO_OCIOSIDADE_EXEMPLO_SEGUNDOS`, `estado.tempoOciosidadeSegundos`, na tela de
  Configuração), sem nada que conte o tempo; durante o jogo, a única entrada em `paused` é o botão
  "Pausar" (`renderizarSessionScreen`); "Retomar" (`telaSessaoPausada`) vai sempre pra
  `AwaitingAttempt`.
- O "Retomar" direto pra `AwaitingAttempt` já aparece, como fato do protótipo, no achado de
  [27-12-2026](<#2026-12-27-prototipo-navegavel-tambem-para-na-referencia>).
- O comentário do topo de `MotorApp.kt` e a tabela de encadeamento de
  [architecture.md, Ponto de entrada real (MotorApp)](<architecture.md#ponto-de-entrada-real-motorapp>)
  conferem o encadeamento com o protótipo — vale pro caminho do botão de pausar, não pro da
  ociosidade.
- Sem correção nesta tarefa — parte da pendência sobre o protótipo navegável, em
  [tasks.md](<tasks.md#em-aberto>).

### <a id="2026-12-29-um-teste-de-motorapptest-falhou-uma-vez-com-erro-de-linha-de-execucao-do-compose"></a>2026-12-29 — Um teste de `MotorAppTest.kt` falhou uma vez com erro de linha de execução do Compose, e passou ao rodar de novo

**Confirmado por:** teste ao vivo

*Resumo simples:* um teste da ligação da leitura de peça caiu uma vez com um erro interno da
biblioteca de telas, sem nenhuma conferência do próprio teste chegar a falhar; rodado de novo, sem
mudança no código que ele percorre, passou. Um teste que falha sozinho de vez em quando pode tanto
esconder um problema quanto apontar um que não existe.

*Detalhe técnico:*
- Teste: `decisions0057 - sessao que termina com o pedido de permissao pendente desliga so a
  leitura por NFC, e a seguinte liga de novo` (`MotorAppTest.kt`) — pausa a sessão, sai pela
  Sessão pausada e começa outra.
- Erro: `android.view.ViewRootImpl$CalledFromWrongThreadException` (`ViewRootImpl.java:11357`),
  seguido de `java.lang.ArrayIndexOutOfBoundsException` (`SlotTable.kt:4483`, do Compose) —
  nenhum `AssertionError`.
- Uma falha só, entre dezenas de execuções de `MotorAppTest.kt` no mesmo dia; em todas as outras,
  esse teste passou.
- Execuções de teste em que isso apareceu:
  [analysis.md](<analysis.md#2026-12-29-verificacao-dos-testes-de-decisions-0059-e-0060-com-erros-plantados>).
- Causa não confirmada.
- Sem correção nesta tarefa — pendência em [tasks.md](<tasks.md#em-aberto>).

### <a id="2026-12-30-nos-testes-de-tela-o-trabalho-de-fundo-da-tela-continuava-fora-da-linha-principal"></a>2026-12-30 — Nos testes de tela, o resto de um trabalho que a tela mandava pra uma linha de fundo continuava nessa linha, diferente do aplicativo de verdade

**Confirmado por:** leitura de código e teste ao vivo

*Resumo simples:* o aplicativo faz mais de uma coisa ao mesmo tempo, cada uma numa "linha de
execução"; só a principal pode mexer na tela. Quando a tela manda um trabalho pra uma linha de
fundo — carregar uma imagem, ler ou gravar um arquivo —, no aplicativo de verdade o resto do
trabalho volta pra linha principal. Nos testes de tela, montados pelo jeito antigo da ferramenta de
teste, esse resto muitas vezes continuava na linha de fundo. A falha isolada de
[29-12-2026](<#2026-12-29-um-teste-de-motorapptest-falhou-uma-vez-com-erro-de-linha-de-execucao-do-compose>)
não voltou ao repetir o roteiro dela, e a ligação entre as duas coisas não se confirmou.

*Detalhe técnico:*
- Os nove arquivos de teste de tela (`MotorAppTest.kt`, `MainActivityMotorAppTest.kt`,
  `ConsentScreenTest.kt`, `ImportContentScreenTest.kt`, `NavigationScreenTest.kt`,
  `PausedSessionScreenTest.kt`, `ResultScreenTest.kt`, `SessionConfigurationScreenTest.kt`,
  `SessionGameScreenTest.kt`) montavam o ambiente com `createComposeRule`/`createAndroidComposeRule`
  de `androidx.compose.ui.test.junit4` — a versão v1, marcada pela própria biblioteca (Compose
  1.12.0) como ultrapassada, que usa `UnconfinedTestDispatcher` como distribuidor da composição.
- Visto ao vivo em `MotorAppTest.kt`: depois de `withContext(Dispatchers.Default)` em
  `ReferenceContent` (`SessionGameScreen.kt`) e de cada leitura e gravação da escolha de
  consentimento em `MotorApp()` (`consentChoiceFlow`, `saveConsentChoice`, `ConsentPreference.kt`),
  o código seguinte rodava em "DefaultDispatcher-worker-N", e a biblioteca aplicava ali mesmo as
  mudanças de estado (`Snapshot.sendApplyNotifications()`, `ApplyingContinuationInterceptor`). A
  composição em si, sempre na linha principal.
- Fora dos testes, a composição usa `AndroidUiDispatcher.CurrentThread`
  (`createLifecycleAwareWindowRecomposer`): o resto do trabalho volta pra linha da tela.
- O guia oficial de migração diz que a v1, "unlike production behavior", pode "inadvertently mask
  real timing issues or race conditions".
- Investigação, fontes e as tentativas de reproduzir: [analysis.md](<analysis.md#2026-12-30-investigacao-da-falha-isolada-de-motorapptest>),
  não repetidas aqui.
- Mecanismo atual, com a v2: [decisions/0061](<../decisions/0061-testes-de-tela-pela-versao-v2-da-ferramenta-de-teste.md>).

## Controle de versão

<!-- uma linha por versão publicada deste documento, mais antiga no
topo -- nunca reescrita, só acrescentada; toda mudança de conteúdo real
do documento sobe a versão (SemVer) e ganha uma linha nova aqui, junto
com o campo Versão da tabela de cabeçalho, que sempre reflete a
última linha desta tabela. Entrada nova em "Achados" (append, sem
reescrever) também conta como mudança de conteúdo real. -->

| Versão | Data | Alteração | Origem da alteração |
|---|---|---|---|
| 0.1.0 | 12-08-2026 | Criação inicial. | Criação inicial |
| 0.2.0 | 14-08-2026 | Achado "Posição de tema/evento com buraco ou duplicada não é detectada" acrescentado. | Desenho do pacote `session` revelou divergência no pacote `hierarchy` já existente |
| 0.3.0 | 14-08-2026 | Achado "Violação de hierarquia era relatada, mas o pacote inteiro ainda ficava disponível pra jogo" acrescentado. | Revisão do desenho do pacote `content`, em conversa direta antes de dar a tarefa como concluída |
| 0.4.0 | 15-08-2026 | Achado "Registro interno de `session` incompleto frente a EI-REG-01" acrescentado. | Revisão do registro de sessão antes de escrever o pacote `report` |
| 0.5.0 | 15-08-2026 | Achado "Mecanismo de PDF de decisions/0019 incompatível com o módulo core" acrescentado. | Revisão do mecanismo de PDF antes de escrever o pacote `report` |
| 0.6.0 | 17-08-2026 | Achado "Caminho antigo de `ReportFileWriter.kt` não testável com Robolectric" acrescentado. | Tentativa de escrever o teste de `ReportFileWriter.kt`/`ReportShareIntent.kt` |
| 0.7.0 | 18-08-2026 | Achado "`SessionViewModel.kt` não tem ação de pausar por toque da pessoa" acrescentado. | Montagem da arquitetura de informação das telas do motor, releitura do Documento de Conceito contra os documentos derivados |
| 0.8.0 | 27-08-2026 | Achado "`SessionViewModel.kt` ganha a ação de pausar por toque da pessoa" acrescentado, fechando a lacuna registrada em 18-08-2026. | Escrita e teste de `onPauseRequested()` em `SessionViewModel.kt` |
| 0.9.0 | 01-09-2026 | Achado "Compose 1.12.0 exige `compileSdk` 37" acrescentado. | Declaração das dependências de Compose pro primeiro teste de tela |
| 0.10.0 | 03-09-2026 | Achado "`SkipMessageContent` nunca mostra a síntese de cadeia" acrescentado. | Achado na revisão de PR (revisor-testes) |
| 0.11.0 | 03-09-2026 | Frase de resolução acrescentada ao achado anterior; dois achados novos: "Leiaute compacto da Configuração nunca mostra o nome do evento" e "Mensagem de pulo trata posições sem resposta como intervalo mesmo quando não são". | Achados na revisão de PR (revisor-testes, revisor-visao-de-conjunto) |
| 0.12.0 | 03-09-2026 | Dois achados novos: "Conteúdo de exemplo não varia a disponibilidade de pular entre eventos" e "Dois valores de preenchimento sem significado real aparecem quando a lista de exemplo está vazia". | Achados na revisão final de PR (revisor-visao-de-conjunto, revisor-valores-fixos) |
| 0.13.0 | 07-09-2026 | Achado "'Continuar' da tela de Consentimento bloqueia a sessão inteira sem aceitar os termos" acrescentado. | Resolução de [decisions/0045](<../decisions/0045-gatilho-de-consentimento-e-importar-conteudo.md>) tornou a tela alcançável de verdade pela primeira vez |
| 0.14.0 | 12-12-2026 | Licença sai da tabela de cabeçalho e passa a ser um rodapé, gerado pela peça `rodape` da prateleira. | Adoção da peça `rodape` da prateleira |
| 0.15.0 | 14-12-2026 | Achado "Retomar uma sessão pausada também depende de `SessionConfiguration`, nunca persistida" acrescentado. | Pesquisa para resolução da pendência "Decidir onde o conteúdo importado fica guardado" |
| 0.16.0 | 16-12-2026 | Quatro achados novos: unidade do campo "Tempo de ociosidade" nunca decidida (fechado por decisions/0049), leitura de peça ainda não chega no `SessionViewModel` real, botões de exportar/compartilhar do Resultado continuam sem ligação, e o limite do Robolectric com `PdfDocument` também bloqueia teste de integração de `MotorApp()`. | Resolução da pendência "Ligar `SessionViewModel` de verdade..." |
| 0.17.0 | 16-12-2026 | Dois achados novos: nome de arquivo do relatório reaproveitava a sanitização do pacote `.zip` (corrigido), e tema "com ordem" sem nenhum evento "com ordem" derruba `SessionScope.kt` (não corrigido, pendência nova). | Revisão independente dos arquivos desta tarefa |
| 0.18.0 | 16-12-2026 | Achado novo: fixture de teste do pacote de conteúdo não tinha as imagens de verdade dentro do `.zip` (corrigido). | Resolução de [decisions/0050](<../decisions/0050-acesso-a-imagem-real-pela-tela-de-jogo.md>) |
| 0.19.0 | 16-12-2026 | Entrada de 16-12-2026 (fixture sem imagem de verdade) precisa o comportamento real do modo gráfico do Robolectric (`LEGACY`, decodificação de verdade via `ImageIO`), confirmado por leitura de bytecode. | Resolução de [decisions/0050](<../decisions/0050-acesso-a-imagem-real-pela-tela-de-jogo.md>) |
| 0.20.0 | 17-12-2026 | Achado novo: fixture de `collection_purpose`/`retention_period` sempre no mesmo valor (corrigido). | Achado na revisão independente desta tarefa (`revisor-testes`), resolução de [decisions/0051](<../decisions/0051-consentimento-recebe-a-instancia-real-via-appscreen.md>) |
| 0.21.0 | 18-12-2026 | Achado novo: comentário de `MainActivity.kt` ainda chamava `MotorApp()` de navegador de demonstração (corrigido). | Achado durante a leitura de código pra resolução de [decisions/0052](<../decisions/0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md>) |
| 0.22.0 | 18-12-2026 | Achado novo: `startScanAndConnect()` não checava a permissão de Bluetooth antes de escanear (corrigido). | Resolução de [decisions/0052](<../decisions/0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md>) |
| 0.23.0 | 20-12-2026 | Achado novo: confirmar a saída dentro de `MotorApp()` real deixa de exigir aparelho pro caminho sem PDF, como efeito da escrita automática de relatório deixar de existir. | Implementação de [decisions/0054](<../decisions/0054-exportar-relatorio-somente-sob-pedido-da-pessoa.md>) |
| 0.24.0 | 22-12-2026 | Achado novo: peça lida com a referência à mostra é ignorada, e nada leva a sessão adiante dali (sem correção, pendência nova). | Leitura de código ao escrever o teste de sessão real de [decisions/0056](<../decisions/0056-copia-escondida-guarda-o-registro-da-sessao.md>) |
| 0.25.0 | 27-12-2026 | Cinco achados novos, sem correção: o protótipo navegável também para na referência, sem nenhuma peça a simular ali, e pula a referência ao continuar pro próximo evento; sem a permissão de Bluetooth, a leitura por NFC também não chega na sessão; num aparelho com Android 16, o topo das telas fica por baixo da barra de status; textos e ícone de pausar escuros sobre o fundo escuro, no tema escuro; com a referência à mostra e o NFC desligado, nenhum aviso aparece. Os quatro primeiros com pendência nova; o quinto, parte da pendência do aviso na tela de referência. | Resolução da pendência "Fazer a peça lida com a referência à mostra contar como tentativa" — ver analysis.md, [pesquisa em documento](<analysis.md#2026-12-27-peca-lida-com-a-referencia-a-mostra-pesquisa-so-em-documento>) e [teste num aparelho de verdade](<analysis.md#2026-12-27-teste-num-aparelho-de-verdade-e-leitura-do-codigo-que-liga-o-nfc>) |
| 0.26.0 | 28-12-2026 | Sete achados novos, todos sobre código anterior a decisions/0057: pedido de permissão de Bluetooth interrompido contava como concedido, e depois de sair ou de terminar, a sessão continuava recebendo a peça lida, contra decisions/0052, ponto 3 — os dois com o mecanismo atual em `architecture.md`; e cinco com pendência nova — com a sessão pausada, a peça lida continua chegando à sessão; a ociosidade marca a sessão como pausada sem mudar a tela de jogo, e a peça seguinte conta como tentativa; a peça lida por NFC chega à sessão fora da linha principal do aplicativo; girar o aparelho no meio de uma sessão perde a sessão, com o relógio de ociosidade dela ainda correndo; "Sair da sessão", na tela de Sessão pausada, não pede confirmação nem gera o relatório. | Implementação de [decisions/0057](<../decisions/0057-ligacao-do-nfc-separada-da-ligacao-do-bluetooth.md>) |
| 0.27.0 | 28-12-2026 | Três achados novos: "Retomar", com a sessão ainda na memória, não tirava a sessão da pausa nem religava o relógio de ociosidade — com o mecanismo atual em `architecture.md`; o protótipo navegável só pausa pelo botão, com o "Retomar" dele sempre em "aguardando tentativa" — parte da pendência sobre o protótipo; e um teste de `MotorAppTest.kt` falhou uma vez com erro de linha de execução do Compose, e passou ao rodar de novo — pendência nova. | Implementação de [decisions/0059](<../decisions/0059-sessao-pausada-ignora-a-peca-lida.md>) e de [decisions/0060](<../decisions/0060-ociosidade-leva-a-tela-de-sessao-pausada.md>) |
| 0.28.0 | 30-12-2026 | Achado novo: nos testes de tela, montados pela versão v1 da ferramenta de teste do Compose, o resto de um trabalho que a tela mandava pra uma linha de fundo continuava nessa linha, diferente do aplicativo de verdade — com o mecanismo atual em decisions/0061. | Investigação da pendência "Investigar a falha que um teste de `MotorAppTest.kt` teve uma vez..." — ver [analysis.md](<analysis.md#2026-12-30-investigacao-da-falha-isolada-de-motorapptest>); implementação de [decisions/0061](<../decisions/0061-testes-de-tela-pela-versao-v2-da-ferramenta-de-teste.md>) |

Licença: Todos os direitos reservados — ver [LICENSE](../../../LICENSE).
