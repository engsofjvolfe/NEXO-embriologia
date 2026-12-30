# Architecture — Motor

<!-- module-doc-type: architecture -->

| Campo | Valor |
|---|---|
| Módulo | Motor |
| Documento | Architecture |
| Versão | 0.74.0 |
| Data | 30-12-2026 |

> Descreve como o módulo é construído por dentro — layout de arquivos,
> pacote, fronteiras, fluxo de dados técnico. É o "como" que corresponde
> ao "o quê" do `concept.md`; lido logo em seguida, quando existir.
>
> Implementação de código deriva sempre daqui e do contrato em
> `schemas/` — nunca o contrário: nunca escrever código primeiro e
> desenhar arquitetura/schema depois só pra bater com o que já foi
> escrito.
>
> Só cobre a parte do módulo cujo "como construir" já foi desenhado a
> partir do `concept.md` — nunca escrito a partir do código já
> existente. Se `concept.md` já cobre uma parte sem esse desenho
> ainda, isso é dito explicitamente aqui, com ponteiro pra pendência
> em `tasks.md` — nunca um documento incompleto sem explicação.
>
> Vale igual quando o módulo já tem código: o "como" aqui é sempre o
> correto, desenhado a partir do requisito em `concept.md`, nunca um
> espelho do código já existente. Se o código atual não bate com o
> "como" desenhado aqui, quem muda é o código, não a arquitetura -- a
> correção fica pendência em `tasks.md` até acontecer.
>
> Cada seção segue [a regra de escrita geral](../../README.md#como-escrever):
> resumo simples primeiro, detalhe técnico depois.

Convenção dos códigos citados neste documento:
- `DA-LEI` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.1.
- `DA-ARM` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.3.
- `DA-IMP` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.4.
- `DA-REG` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.7.
- `DA-CFG` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.5.
- `EI-HIE` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.1.
- `EI-SES` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.10.
- `EI-VAL` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.4.
- `EI-REG` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.13.
- `EI-NAV` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.15.
- `PD-LEI` — [`5 - projeto-detalhado.md`](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>), seção 6.1.
- `PD-CON` — [`5 - projeto-detalhado.md`](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>), seção 6.2.
- `PD-IMP` — [`5 - projeto-detalhado.md`](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>), seção 6.3.
- `PD-NAV` — [`5 - projeto-detalhado.md`](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>), seção 6.4.

## Índice
- [Layout](#layout)
  - [Aparelho de jogo (aplicativo)](#aparelho-de-jogo-aplicativo)
    - [Núcleo do motor](#núcleo-do-motor)
      - [Pacote `search` — desenho interno](#pacote-search--desenho-interno)
      - [Pacote `hierarchy` — desenho interno](#pacote-hierarchy--desenho-interno)
      - [Pacote `session` — desenho interno](#pacote-session--desenho-interno)
    - [Pacote `content` — desenho interno](#pacote-content--desenho-interno)
    - [Pacote `connectivity` — desenho interno](#pacote-connectivity--desenho-interno)
    - [Pacote `report` — desenho interno](#pacote-report--desenho-interno)
    - [Pacote `summary` — desenho interno](#pacote-summary--desenho-interno)
    - [Interface](#interface)
      - [Ligação com o núcleo do motor](#ligação-com-o-núcleo-do-motor)
      - [Ponto de entrada real (MotorApp)](#ponto-de-entrada-real-motorapp)
    - [Esqueleto mínimo e versões de build](#esqueleto-mínimo-e-versões-de-build)
  - [Acessório leitor (firmware)](#acessório-leitor-firmware)
  - [Fronteira de dado entre aplicativo e acessório](#fronteira-de-dado-entre-aplicativo-e-acessório)
  - [Fronteira de dado do pacote de conteúdo](#fronteira-de-dado-do-pacote-de-conteúdo)
- [Referências](#referências)
- [Controle de versão](#controle-de-versão)

## Layout

*Em resumo:* o módulo motor tem dois pedaços de código bem separados —
o aplicativo, que roda no aparelho de quem joga, e o firmware de um
acessório físico opcional, usado só quando o aparelho não tem antena
própria pra ler as peças. Os dois trocam só um dado entre si.

*Em detalhe técnico:* essa divisão em dois componentes já vem
decidida — não é um desenho novo, é a mesma distinção que
[`concept.md`](concept.md), seção Fluxo, e o
[Projeto Arquitetônico](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>),
seção 4, já registram entre "aparelho de jogo" e "acessório leitor".
O que este documento faz é descer um nível: dizer o que cada
componente é responsável por fazer e como os dois se conectam. A
linguagem de programação de cada componente, e a estrutura de módulos e
pacotes do aplicativo, já estão decididas (ver `decisions/`, ADRs 0001,
0002 e 0003, referenciadas ao final de cada subseção abaixo).

### Aparelho de jogo (aplicativo)

*Em resumo:* é onde a lógica do motor roda de verdade — leitura de
peça, validação de tentativa, telas, guarda de sessão e relatório.
Todo comportamento já decidido na cascata (documentos 1 a 5) vira
código aqui. Por dentro, esse componente se divide em duas partes —
núcleo e interface — do mesmo jeito que um motor de jogo se separa de
quem desenha a tela: uma decide, a outra mostra.

*Em detalhe técnico:* linguagem de programação: Kotlin, ver
[decisions/0001-linguagem-do-aplicativo.md](<../decisions/0001-linguagem-do-aplicativo.md>).
Estrutura do projeto Android: dois módulos Gradle — `core` (núcleo do
motor) e `app` (interface), com `app` dependendo de `core` e nunca o
contrário — com pacotes organizados por assunto funcional dentro de cada
um. Alternativas consideradas, decisão completa e motivo em
[decisions/0003-estrutura-de-modulos-do-aplicativo.md](<../decisions/0003-estrutura-de-modulos-do-aplicativo.md>).
Esse projeto Gradle mora dentro de `modulos/motor/` (não na raiz do
repositório) — motivo em
[decisions/0006-localizacao-do-projeto-gradle-no-repositorio.md](<../decisions/0006-localizacao-do-projeto-gradle-no-repositorio.md>).
A árvore abaixo é relativa a `modulos/motor/`:

```
core/
  src/main/kotlin/org/nexo/motor/core/
    hierarchy/      instância, tema, evento — cadastro e navegação hierárquica
    session/        sessão em curso: validação, erro, pular, dica, encadeamento, pausa/ocioso/saída
    search/         busca aproximada (Levenshtein)
    content/        importação e validação do pacote de conteúdo
    connectivity/   cliente BLE, leitura de peça (NFC direta ou via acessório)
    report/         registro de sessão, relatório, exportação CSV/PDF
    summary/        texto de resumo/síntese de fim de evento e de cadeia
app/
  src/main/kotlin/org/nexo/motor/app/
    ui/             telas e o ViewModel que liga sessão à interface — ver
                     "Interface" e "Ligação com o núcleo do motor", abaixo
    connectivity/   Service de Bluetooth e leitura NFC — ver "Pacote
                     `connectivity` — desenho interno", abaixo
    report/         escrita de verdade do relatório no aparelho — ver
                     "Pacote `report` — desenho interno", abaixo
```

O módulo `app` ainda não é desmembrado em módulos de funcionalidade
menores — como as 17 entradas de tela do
[Projeto Arquitetônico](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>),
seção 6.6, se agrupam em telas físicas é parte do desenho visual ainda
pendente (ver [`tasks.md`](tasks.md)) pra 7 delas — as outras 10 já têm
esse agrupamento fechado (`SessionScreen`, tipo fechado, ver
[decisions/0022](<../decisions/0022-conteudo-do-estado-exposto-pelo-viewmodel.md>)),
sem que isso mude a conclusão desta seção (o módulo `app` continua sem
desmembrar).

#### Núcleo do motor

*Em resumo:* tudo que decide alguma coisa — nunca desenha nada na
tela. Já está inteiramente descrito pela cascata, sem nenhuma
pendência de desenho.

*Em detalhe técnico:* responsabilidades, cada uma já decidida em algum
ponto da cascata:

- Leitura de peça (categoria LEI): dois caminhos existem ao mesmo
  tempo, sempre — direto pela antena própria do aparelho (DA-LEI-04),
  ou repassada pelo acessório externo via Bluetooth (ver
  [Fronteira de dado entre aplicativo e acessório](#fronteira-de-dado-entre-aplicativo-e-acessório))
  — nos dois casos, a lógica de validação (categoria VAL, EI-VAL-*)
  trata a leitura do mesmo jeito (DA-LEI-06). Qual caminho "funciona"
  a qualquer momento depende só de qual rádio a pessoa ligou no
  aparelho dela, nunca de uma escolha automática do aplicativo — ponto
  em que este módulo diverge, de propósito, da leitura literal de
  DA-LEI-03; motivo completo em
  [decisions/0017](<../decisions/0017-quem-decide-a-tecnologia-de-leitura.md>).
- Toda a lógica de sessão — hierarquia, validação, erro, pular, dica,
  pausa, registro — como especificado em
  [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>).
- Importação e validação (categoria IMP), item a item, do pacote de
  conteúdo (PD-IMP-01, PD-IMP-02), lendo o arquivo compactado com
  `java.util.zip.ZipFile`, parte do próprio SDK do Android/Java, sem
  biblioteca externa (PD-IMP-03).
- Navegação (categoria NAV) com busca aproximada por distância de
  Levenshtein (PD-NAV-01, PD-NAV-02).
- Guarda local de configuração, registro e relatório (categorias ARM
  e REG), sem servidor central (DA-ARM-01), com o relatório exportado
  em CSV e PDF (DA-REG-01).
- Papel de cliente GATT (papel *central*), quando usa o acessório
  externo, conectando ao Nordic UART Service que o acessório anuncia
  (categoria CON, PD-CON-01 a PD-CON-04). Definição de GATT, serviço e
  característica, e do papel de cliente/central:
  [Projeto Detalhado](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>),
  seção 4 e PD-CON-03.

O núcleo nunca decide aparência — só estado. Pra cada tela, o que o
núcleo entrega pra interface mostrar é exatamente o "conteúdo
funcional" já listado no
[Projeto Arquitetônico](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>),
seção 6.6 — essa tabela já é, na prática, o contrato entre as duas
partes.

##### Pacote `search` — desenho interno

*Em resumo:* dentro do núcleo, o pacote `search` é quem sabe achar um
item de navegação (instância, tema ou evento) mesmo com erro de
digitação. Não decide nada de tela — só recebe uma lista de itens e o
termo que a pessoa digitou, e devolve a lista já filtrada e ordenada.

*Em detalhe técnico:* implementa PD-NAV-01 e PD-NAV-02 (distância de
edição de Levenshtein, limiar de 20% do tamanho do termo digitado,
arredondado pra baixo, mínimo 1). Três pontos que a cascata de
documentação não desce a esse nível de detalhe ficam registrados em
[decisions/0004](<../decisions/0004-desenho-do-algoritmo-de-busca-aproximada.md>):
a comparação ignora maiúscula/minúscula e acento (normaliza os dois
lados antes de comparar, mesmo padrão usado por Google Cloud e
Elasticsearch); a busca compara o termo tanto contra o nome inteiro de
cada item quanto contra qualquer trecho contíguo dele, com o resultado
de nome inteiro aparecendo sempre primeiro; e o empate de distância
preserva a ordem que a lista já tinha (por padrão, alfabética —
DA-NAV-01), nunca decidido pelo próprio pacote. Um quarto ponto, no
mesmo nível, fica registrado em
[decisions/0014](<../decisions/0014-busca-aproximada-com-termo-vazio.md>):
termo vazio (ou só espaço) devolve a lista de entrada sem filtro nem
reordenação, nunca lista vazia.

API pública, genérica o bastante pra servir tanto a lista de
instâncias quanto a de temas ou de eventos — nenhuma das três sabe o
que é "instância" ou "evento", só recebem uma lista de itens e uma
função que extrai o nome de cada um (RNF-MOD-01, o motor não conhece o
assunto do conteúdo):

```
core/search/
  ApproximateSearch.kt   levenshteinDistance, substringLevenshteinDistance,
                          approximateSearchThreshold, approximateSearch<T>
```

Testado com `kotlin-test` + JUnit Jupiter, conforme
[decisions/0005](<../decisions/0005-abordagem-de-teste-do-nucleo-do-motor.md>)
— primeiro pacote do módulo `core` a existir, junto com o esqueleto
mínimo de build do projeto inteiro (`settings.gradle.kts` na raiz,
`core/build.gradle.kts`).

##### Pacote `hierarchy` — desenho interno

*Em resumo:* dentro do núcleo, o pacote `hierarchy` é quem representa
e organiza os três primeiros níveis do conteúdo — instância, tema e
evento — garantindo que a regra "cada tema ou evento é ou tem ordem,
ou é avulso" nunca vire uma combinação impossível dentro do código.
Não decide nada sobre a sessão de jogo em si, nem sobre o conteúdo de
um fotograma — só sobre a estrutura e o nome de cada item.

*Em detalhe técnico:* implementa EI-HIE-01 a EI-HIE-04 (nome único
dentro do grupo imediatamente acima; declaração individual, por item,
de ordem ou avulso; posição obrigatória quando "com ordem", proibida
quando avulso) — incluindo a exigência, do
[Documento de Conceito](<../../../docs/docs-VMODEL-visao-geral/1 - documento-de-conceito-geral.md>),
seção 2, de que um item "com ordem" seja sempre "continuação lógica do
anterior": as posições de um mesmo grupo "com ordem" precisam formar
uma sequência sem buraco nem repetição (1, 2, 3...), não só ser únicas
entre si — ponto que faltava na implementação original, corrigido
depois de um achado (ver
[findings.md](<findings.md#2026-08-14-posicao-com-buraco-nao-detectada>)).
EI-HIE-05 (fotograma sempre ordenado, sem exceção)
fica fora deste pacote — sequência e fotograma são o nível onde "a
mecânica de peça e tentativa... realmente acontece"
([`1 - documento-de-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/1 - documento-de-conceito-geral.md>),
§2), território do pacote `session`, não de navegação hierárquica.
Pelo mesmo motivo, os campos do contrato de dado ligados ao conteúdo
de um evento em si (`zero_mark`, `hint_enabled`, `hint_content`,
`frames`, ver [concept.md, Contrato de dado](<concept.md#contrato-de-dado>))
também ficam fora — `hierarchy` só carrega o que é necessário pra
organizar e navegar: nome, e a relação de ordem/avulso com os vizinhos
do mesmo grupo.

Dois pontos que a cascata de documentação não desce a esse nível de
detalhe ficam registrados em
[decisions/0007](<../decisions/0007-desenho-do-pacote-hierarchy.md>):
a relação "com ordem" ou "avulso" é representada por um tipo próprio
(`Ordering`), com duas formas que o próprio compilador Kotlin já
diferencia — torna impossível, em tempo de compilação, um item avulso
carregar uma posição por engano, ou um item com ordem não carregar
nenhuma; e a checagem de nome repetido dentro do mesmo grupo
(EI-HIE-01) devolve a lista completa do que foi encontrado de errado,
em vez de parar no primeiro problema — mesma postura já usada em
DA-CFG-03/PD-IMP-02 para item de conteúdo incompleto ("recusado
sozinho, sem impedir a importação do restante"). Um terceiro ponto,
descoberto só depois, durante o desenho do pacote `session` — checar
posição não bastava conferir só unicidade; buraco na numeração (ex.:
posições 1 e 3, sem o 2) também precisa ser recusado, pelo mesmo
motivo acima ("continuação lógica do anterior") — está registrado em
[findings.md](<findings.md#2026-08-14-posicao-com-buraco-nao-detectada>),
não numa ADR nova, porque não envolveu escolher entre alternativas
reais, só corrigir a implementação pra bater com o que o Conceito já
exigia.

API pública:

```
core/hierarchy/
  Hierarchy.kt             Ordering (Ordered/Standalone), Event, Theme, Instance
  HierarchyValidation.kt   HierarchyViolation (DuplicateThemeName, DuplicateEventName,
                           NonContiguousThemePositions, NonContiguousEventPositions),
                           validate(instance: Instance): List<HierarchyViolation>
```

O cálculo de qual trecho, dentro de um grupo já validado, entra numa
sessão que atravesse mais de um evento ou tema (escolher um ponto de
início e até onde a sessão vai) não entra neste pacote: `hierarchy`
garante que a numeração de um grupo "com ordem" já chega sem buraco
nem repetição (ver acima); decidir e montar esse recorte é
responsabilidade do pacote `session` (ver
[decisions/0009](<../decisions/0009-calculo-do-recorte-continuo-de-sessao.md>)).

Testado com `kotlin-test` + JUnit Jupiter, mesma ferramenta já fixada
em [decisions/0005](<../decisions/0005-abordagem-de-teste-do-nucleo-do-motor.md>)
para todo pacote de `core`.

##### Pacote `session` — desenho interno

*Em resumo:* dentro do núcleo, o pacote `session` é quem sabe o que
está acontecendo numa partida agora — qual peça se espera, quantos
erros já aconteceram, se a dica já pode aparecer, se a sessão está
pausada. É o pacote mais complexo do núcleo: reúne quase toda a
mecânica de jogo descrita na Especificação, em vez de uma regra
isolada como `search` ou `hierarchy`.

*Em detalhe técnico:* implementa EI-VAL-01 a EI-VAL-03 (validação de
tentativa), EI-ERR-01/02 (contagem de erro do evento), EI-PUL-01 a
EI-PUL-05 (pular), EI-DIC-01 a EI-DIC-04 (dica e sugestão de estudo),
EI-SES-05 a EI-SES-08 (composição de sessão), EI-ENC-01 a EI-ENC-03
(encadeamento e resumos), EI-PAU-01 a EI-PAU-06 (pausa, ocioso,
saída). A regra de qual referência mostrar antes de cada tentativa
(EI-SES-01 a EI-SES-04) já está inteiramente fechada pela própria
Especificação, sem alternativa de desenho — vira código direto, sem
exigir ADR.

Cinco pontos que a cascata de documentação não desce a esse nível de
detalhe ficam registrados em
[decisions/0008](<../decisions/0008-representacao-do-estado-da-sessao.md>),
[decisions/0009](<../decisions/0009-calculo-do-recorte-continuo-de-sessao.md>)
(combinação de tema e evento numa sessão multi-tema em
[decisions/0028](<../decisions/0028-combinacao-do-recorte-de-temas-e-eventos-numa-sessao.md>)),
[decisions/0010](<../decisions/0010-persistencia-do-estado-de-sessao-pausada.md>)
e
[decisions/0026](<../decisions/0026-forma-de-sessionstate-tipos-de-content-e-construtor-do-viewmodel.md>)
(campo do evento em curso corrigido por
[decisions/0027](<../decisions/0027-sessionstate-referencia-o-evento-atual-pelo-nome.md>)):

- **Representação do estado:** o estado de uma sessão em curso é um
  único objeto imutável, substituído a cada transição (tentativa,
  pulo, dica usada, pausa) — nunca alterado em lugar —, carregando um
  registro interno de tudo que já aconteceu. Os números que a
  Especificação exige nunca guardar soltos (EI-ERR-02: contagem de
  erro do evento; EI-DIC-01, mesma lógica: contagem de tentativas
  seguidas por posição) são sempre calculados a partir desse registro,
  nunca de um contador à parte.
- **Cálculo do recorte contíguo:** montar uma sessão que atravesse
  mais de um evento ou tema (EI-SES-06 a EI-SES-08) nunca aceita um
  conjunto livre de itens escolhidos e checado depois — é sempre um
  trecho calculado a partir de um ponto de início, percorrendo a lista
  já ordenada que `hierarchy` garante sem buraco nem repetição (ver
  [findings.md](<findings.md#2026-08-14-posicao-com-buraco-nao-detectada>)).
- **Combinação de tema e evento numa sessão multi-tema:** quando a
  sessão atravessa mais de um tema, o recorte de temas e o recorte de
  eventos de cada tema não são dois cálculos independentes — um tema
  que a sessão só atravessa (nem o primeiro, nem o último da lista)
  entra sempre com todos os seus eventos com ordem; só o primeiro e o
  último tema da sessão podem ficar parciais. Nunca uma regra própria
  — é a mesma proibição de pular item no meio de um grupo (EI-SES-06),
  aplicada um nível acima duas vezes.
- **Persistência da sessão pausada:** gravar e ler o estado de uma
  sessão pausada usa só `java.io.File`, nunca uma API de armazenamento
  do Android — o caminho do arquivo é recebido como parâmetro; decidir
  esse caminho de verdade (`context.filesDir`) é responsabilidade do
  módulo `app`, não de `core`.
- **Forma exata dos campos:** o retrato carrega o nome do evento em
  curso agora (`expectedEventName`) — nunca a lista inteira de eventos
  da sessão, que já mora em `SessionConfiguration.eventNames`
  (`core/report`) e não é duplicada aqui —, a posição esperada dentro
  dele (`expectedPosition`), se a sessão está pausada (`paused`) e o
  registro interno (`log`); cada variante de `SessionEvent` carrega
  evento, posição e horário. Configuração por evento (limiar de dica,
  disponibilidade de pular) nunca é campo do retrato — entra como
  parâmetro direto em cada função de transição que precisa dela, para
  não fazer `session` depender de `report` (que já depende de
  `session`); avançar pro próximo evento (`continueToNextEvent`)
  recebe o próximo nome como parâmetro explícito, buscado por quem
  chama em `SessionConfiguration.eventNames`.

API pública:

```
core/session/
  SessionState.kt              SessionState (retrato imutável), SessionEvent (registro interno,
                                sete variantes: AttemptAccepted, AttemptRejected, HintUsed,
                                StudySuggestionShown, PositionSkipped, Paused, WentIdle — cada
                                uma com timestamp próprio), errorCount(event), consecutiveAttempts(position)
                                — derivados do registro; forma exata de cada campo em
                                decisions/0026, campo do evento em curso corrigido em
                                decisions/0027
  SessionScope.kt               sessionScope<T>(siblings: List<T>, ordering: (T) -> Ordering, from: T, until: T): List<T>;
                                 sessionEventNames<Theme, Event>(themes, themeOrdering, eventsOf,
                                 eventOrdering, eventName, fromTheme, fromEvent, untilTheme,
                                 untilEvent): List<String> — combina os dois níveis, genérico,
                                 sem depender de content (decisions/0028)
  SessionTransitions.kt         recordAttempt, skipPosition, hintAvailable, useHint,
                                 studySuggestionAvailable, showStudySuggestion, eventComplete,
                                 continueToNextEvent, pause, goIdle, resume — cada uma devolve um
                                 novo SessionState, nunca altera o estado recebido em lugar
  SessionStatePersistence.kt    saveSessionState(state: SessionState, file: File),
                                 loadSessionState(file: File): SessionState?,
                                 deleteSessionState(file: File)
  SessionReference.kt            referenceImage(startingPosition: Int, isFirstEventOfSession: Boolean,
                                 previousFrameImage: String?, zeroMarkImage: String,
                                 lastFilledImageOfPreviousEvent: String?): String — EI-SES-04 pelas
                                 próprias palavras (ver decisions/0022, Consequências)
```

Todo evento do registro carrega o próprio horário (`timestamp: Long`,
milissegundos), recebido como parâmetro explícito por quem chama cada
função de transição — mesma lógica de `expectedTagId` abaixo: `session`
não lê relógio nenhum sozinho, só guarda o valor que recebe.
`showStudySuggestion` registra o momento em que a sugestão de estudo
aparece na tela, mesmo padrão já usado entre `hintAvailable`/`useHint`.
Horário, `WentIdle` e `StudySuggestionShown` fecham uma lacuna entre o
registro e EI-REG-01 — motivo completo em
[findings.md](<findings.md#2026-08-15-registro-de-sessao-incompleto-frente-a-ei-reg-01>).

`recordAttempt` e `continueToNextEvent` recebem o identificador
esperado (`expectedTagId`) e o nome do próximo evento como parâmetro,
em vez de descobrir isso sozinhos — `session` não conhece o pacote
`content`, então quem chama essas funções é
responsável por já ter em mãos o dado que vem de lá, mesma lógica de
desacoplamento por assunto já usada em todo o núcleo
(RNF-MOD-01, [decisions/0003](<../decisions/0003-estrutura-de-modulos-do-aplicativo.md>)).
Pela mesma razão, a montagem de texto da mensagem de três partes
(EI-PUL-05) e das sínteses de resumo/cadeia (EI-RET-04, EI-ENC-03) não
entra neste pacote — é responsabilidade do pacote `summary` (ver
[pacote `summary`](#pacote-summary--desenho-interno),
[decisions/0021](<../decisions/0021-quem-monta-o-texto-de-resumo-e-sintese.md>)),
que combina o registro daqui com os textos que só `content` tem;
`session` só registra os fatos (o quê, quando, em que posição) que
esse outro pacote vai precisar.

O registro interno do estado é também a fonte que o pacote `report`
(ver [pacote `report`](#pacote-report--desenho-interno),
[decisions/0019](<../decisions/0019-mecanismo-de-geracao-guarda-e-compartilhamento-do-relatorio.md>))
usa para montar o relatório final (EI-REG-01/02) — `session` só expõe
o registro; `report` decide formato e exportação, sem que `session`
precise saber nada sobre isso.

Testado com `kotlin-test` + JUnit Jupiter, mesma ferramenta já fixada
em [decisions/0005](<../decisions/0005-abordagem-de-teste-do-nucleo-do-motor.md>)
para todo pacote de `core`.

##### Pacote `content` — desenho interno

*Em resumo:* dentro do núcleo, o pacote `content` é quem lê o arquivo
que reúne todo o conteúdo de uma área (temas, eventos, fotogramas,
textos) e confere se ele bate exatamente com o formato já combinado.
Nunca corrige nem altera o arquivo — só decide, sem meio-termo: ou o
pacote inteiro está certo e vira uma instância pronta pra jogo, ou não
está, e nada dele fica disponível, com a lista completa do que precisa
ser corrigido.

*Em detalhe técnico:* implementa PD-IMP-01 (esquema do pacote de
conteúdo) e PD-IMP-03 (leitura do arquivo ZIP com
`java.util.zip.ZipFile`), além de DA-CFG-01/02 (validação de conteúdo
incompleto).

**Regra de aceitação — tudo ou nada, em qualquer nível da
hierarquia.** Havendo qualquer violação — falta um tema numa
instância, falta um evento num tema, falta uma sequência de
fotogramas num evento, ou é só um campo isolado — o pacote inteiro é
recusado; a instância só é devolvida quando a lista de violações vem
completamente vazia. Diverge, de propósito, da leitura literal de
DA-CFG-03 e PD-IMP-02 ("item recusado sozinho, sem travar o restante
do pacote") — ver
[decisions/0013](<../decisions/0013-desenho-do-pacote-content.md>),
decisão 1, que usa o mecanismo de revisão que o próprio Projeto
Arquitetônico já previu pra essa escolha específica, sem reescrever
nenhum documento da cascata.

Três detalhes técnicos que essa regra exige, e que a cascata de
documentação não desce a esse nível, ficam registrados em
[decisions/0013](<../decisions/0013-desenho-do-pacote-content.md>):

- **Nome do manifesto:** o arquivo JSON dentro do ZIP tem nome fixo,
  `content.json`, na raiz do pacote.
- **Varredura completa, não fail-fast:** o manifesto é parseado como
  árvore genérica (`JsonElement`, kotlinx.serialization), nunca
  decodificado direto pra um tipo Kotlin tipado — cada tema, evento e
  fotograma é validado individualmente, e um problema numa parte não
  impede de continuar checando o resto, juntando a lista completa de
  violações numa só passada (cada fotograma identificado pelo índice
  dele dentro do evento, já que não tem `position` própria). A árvore
  inteira (mesmo vindo de partes com erro) ainda passa pela checagem
  de `hierarchy.validate()` (ver
  [pacote `hierarchy`](#pacote-hierarchy--desenho-interno)) e pela
  checagem de `tag_id` único em todo o pacote — essa unicidade só dá
  pra confirmar depois que tudo já foi lido, nunca olhando um
  fotograma sozinho.

API pública:

```
core/content/
  Content.kt                 Frame, ContentEvent, ContentTheme, ContentInstance (ganha
                              collectionPurpose, ao lado de retentionPeriod — decisions/0047) —
                              forma exata de cada campo em decisions/0026 (transcrição do contrato
                              de dado, com ordering/position do JSON reunidos no campo Ordering de
                              hierarchy), ContentViolation (sealed: InvalidManifest, InvalidTheme,
                              InvalidEvent, InvalidFrame, DuplicateTagId, Hierarchy),
                              ContentImportResult
  ContentImport.kt            importContentPackage(manifestJson: String): ContentImportResult
  ContentPackageArchive.kt    ContentPackageArchive (Closeable, abre um ZipFile),
                              readManifest(): String, readImage(path: String): ByteArray
  ContentPackageStorage.kt    sanitizeInstanceFileName(instanceName: String): String,
                              storeContentPackage(sourceFile: File, storageDirectory: File):
                              ContentImportResult, listStoredContentInstances(storageDirectory: File):
                              List<ContentInstance> — decisions/0046
  RetentionPeriod.kt          retentionPeriodText(retentionPeriod: String): String — traduz o
                              prazo técnico (ISO 8601 de duração, ex.: "P6M") pra frase legível em
                              português (ex.: "6 meses"), pra exibição na tela de Consentimento —
                              decisions/0047
```

A leitura do arquivo ZIP fica isolada da validação do JSON —
`importContentPackage` recebe o texto do manifesto já lido, sem saber
que ele veio de um arquivo compactado. Mesma separação de assunto já
usada entre `SessionState.kt` (lógica pura) e
`SessionStatePersistence.kt` (E/S em arquivo). Cada chamada de
`importContentPackage` processa um único arquivo e devolve uma única
instância (completa) ou nenhuma — nunca mescla conteúdo de mais de uma
importação; o que fazer quando um nome de instância já existente é
reimportado (`storeContentPackage` substitui o pacote guardado) e onde
os pacotes já importados ficam guardado entre uma abertura do
aplicativo e outra são responsabilidade de `ContentPackageStorage.kt`,
acima — ver [decisions/0046](<../decisions/0046-armazenamento-do-conteudo-importado.md>).

Testado com `kotlin-test` + JUnit Jupiter, mesma ferramenta já fixada
em [decisions/0005](<../decisions/0005-abordagem-de-teste-do-nucleo-do-motor.md>)
para todo pacote de `core`.

#### Pacote `connectivity` — desenho interno

*Em resumo:* dentro do núcleo, o pacote `connectivity` guarda só a
descrição de "uma peça foi lida" — sem saber, ele mesmo, se essa
leitura veio da antena do próprio aparelho ou foi repassada pelo
acessório externo por Bluetooth (DA-LEI-06: "os dois casos tratados do
mesmo jeito"). O código que liga de verdade o rádio — Bluetooth ou NFC
— não mora aqui: mora no módulo `app`, decisão registrada em
[decisions/0015](<../decisions/0015-fronteira-entre-core-e-app-no-pacote-connectivity.md>).

*Em detalhe técnico:* implementa a parte de `core` de DA-LEI-04
(caminho direto) e DA-LEI-06 (tratamento igual dos dois caminhos) e o
contrato de protocolo de PD-CON-01 a PD-CON-04 (Nordic UART Service) —
nunca a conexão em si. Não implementa a escolha automática entre os
dois caminhos que a leitura literal de DA-LEI-03 sugere — ver
[decisions/0017](<../decisions/0017-quem-decide-a-tecnologia-de-leitura.md>).

Um ponto que a cascata de documentação não desce a esse nível de
detalhe — e que o texto de "Núcleo do motor" acima, escrito antes
desta seção existir, só descreve em palavras ("papel de cliente
GATT... conectando ao Nordic UART Service") — fica registrado em
[decisions/0015](<../decisions/0015-fronteira-entre-core-e-app-no-pacote-connectivity.md>):
esse "papel de cliente GATT" é um conceito de protocolo (quem pede
dado, quem responde — PD-CON-03), não uma afirmação de que a classe
que gerencia `BluetoothGatt` mora dentro de `core` — onde essa classe
mora de fato é o assunto dos dois parágrafos abaixo.

API pública:

```
core/connectivity/
  NordicUartService.kt   SERVICE_UUID, RX_CHARACTERISTIC_UUID, TX_CHARACTERISTIC_UUID —
                          os três UUIDs fixados em PD-CON-02, como java.util.UUID puro
  TagId.kt                tagIdFromBytes(bytes: ByteArray): String — decodifica um
                          identificador físico bruto (bytes) pro mesmo formato de texto
                          hexadecimal maiúsculo usado no campo tag_id do pacote de
                          conteúdo (PD-IMP-01)
  ConnectionState.kt      enum DISCONNECTED/SCANNING/CONNECTED — dado puro, sem nenhuma
                          opinião sobre como isso aparece pra pessoa (isso é aparência,
                          fora de escopo aqui); usado só pelo lado app do Bluetooth, já
                          que a leitura NFC não tem estado de conexão (é por peça, não
                          contínua)
  Radio.kt                enum NFC/BLUETOOTH — dado puro, identifica qual rádio físico
                          está em jogo; usado só pelo aviso de "rádio desligado no
                          aparelho", nunca combinado dentro de ConnectionState (motivo
                          completo em decisions/0044)
```

Nenhum tipo do pacote depende de classe do Android — testável por
teste de unidade comum, com `kotlin-test` + JUnit Jupiter
([decisions/0005](<../decisions/0005-abordagem-de-teste-do-nucleo-do-motor.md>)),
mesma ferramenta já fixada pra todo pacote de `core`. `tagIdFromBytes`
serve os dois caminhos de leitura igual (DA-LEI-06): tanto o
identificador bruto lido diretamente de uma etiqueta NFC pela antena
do próprio aparelho quanto o que chega pela notificação da
característica TX do acessório passam pela mesma função antes de virar
o `tag_id` que `session.recordAttempt` espera receber.

O código que liga de verdade o Bluetooth — gerencia `BluetoothGatt`,
conecta ao Nordic UART Service usando os UUIDs acima, recebe a
notificação — mora em `app`, dentro de um `Service` vinculado
(`connectivity/BleAccessoryService.kt`, pacote novo dentro de `app`,
irmão de `ui/`). O código que recebe a leitura NFC direta mora na
`Activity` de entrada que já existe
([decisions/0012](<../decisions/0012-versoes-de-plataforma-e-build-do-modulo-app.md>),
`MainActivity`), usando o modo leitor de NFC já decidido em DA-LEI-04
(`enableReaderMode()` com um `NfcAdapter.ReaderCallback`) — motivo
completo e fonte oficial em
[decisions/0015](<../decisions/0015-fronteira-entre-core-e-app-no-pacote-connectivity.md>).

O acessório manda o identificador físico bruto na notificação da
característica TX, sem nenhuma conversão prévia — o mesmo formato de
bytes que o módulo leitor PN532 devolve (PD-LEI-01) — pra que
`tagIdFromBytes` seja a única conversão que existe, usada pelos dois
caminhos por igual; motivo completo em
[decisions/0016](<../decisions/0016-formato-do-identificador-na-notificacao-bluetooth.md>).

O aplicativo dá suporte aos dois caminhos de leitura ao mesmo tempo,
sempre — qual "funciona de verdade" a qualquer momento depende só de
qual rádio a pessoa ligou no aparelho dela, nunca de uma escolha
automática do aplicativo; motivo completo em
[decisions/0017](<../decisions/0017-quem-decide-a-tecnologia-de-leitura.md>).

O `AndroidManifest.xml` do módulo `app` declara a permissão de NFC e
as cinco permissões de Bluetooth exigidas pelas versões de Android
entre `minSdk` 24 e `targetSdk` 36 (duas faixas de versão diferentes,
ver [decisions/0012](<../decisions/0012-versoes-de-plataforma-e-build-do-modulo-app.md>)),
mais as duas declarações de hardware opcional (NFC e Bluetooth de
baixo consumo — nenhum dos dois é obrigatório pro aplicativo instalar).
O aplicativo pede a permissão de Bluetooth pra pessoa no momento em que
uma sessão de jogo está prestes a começar — sempre, independente do
aparelho ter ou não NFC — nunca de antemão. Lista exata de permissões,
motivo de cada uma, e por que pedir só nesse momento (com fonte oficial
do Android): [decisions/0018](<../decisions/0018-estrategia-de-permissao-de-bluetooth-e-nfc.md>).

API do lado `app`:

```
app/connectivity/
  PieceReadListener.kt         fun interface PieceReadListener { onPieceRead(tagId: String) } —
                                formato único de aviso, usado tanto pelo Service de Bluetooth
                                quanto pela leitura NFC de MainActivity, em vez de cada caminho
                                inventar o próprio formato
  ConnectionStateListener.kt   fun interface ConnectionStateListener {
                                onConnectionStateChanged(state: ConnectionState) } — só o
                                Service de Bluetooth usa (ver acima, por que NFC não tem isso)
  RadioStateListener.kt        fun interface RadioStateListener {
                                onRadioStateChanged(radio: Radio, enabled: Boolean) } — MainActivity
                                (NFC) e BleAccessoryService (Bluetooth) usam cada um a própria
                                instância, um rádio por vez (decisions/0044)
  BluetoothPermissions.kt      requiredBluetoothPermissions(), hasBluetoothPermissions(context) —
                                lista as permissões exigidas pela versão do Android em uso
                                (decisions/0018), num lugar só
  BleAccessoryService.kt       Service vinculado (LocalBinder); quem se conecta usa
                                setPieceReadListener(listener)/setConnectionStateListener(listener)/
                                setRadioStateListener(listener), métodos públicos direto na
                                instância devolvida pelo Binder (mesmo padrão do exemplo de
                                referência oficial do Android pra Service vinculado no mesmo
                                processo do cliente); startScanAndConnect() checa antes
                                adapter.isEnabled — se desligado, avisa o RadioStateListener e não
                                busca; senão procura por perto um aparelho anunciando o Nordic UART
                                Service e conecta no primeiro encontrado (só costuma existir um por
                                ambiente — não há tela de escolha entre vários, pendência ainda em
                                aberto se algum dia isso deixar de valer); avisa o
                                ConnectionStateListener a cada mudança de estado (procurando,
                                conectado, desconectado) e o PieceReadListener a cada leitura — o
                                único lugar que muda os dois estados é updateConnectionState, em
                                vez de repetir a lógica de avisar em cada ponto que a conexão muda;
                                onCharacteristicChanged decodifica a notificação da característica
                                TX com tagIdFromBytes; registra dinamicamente, em onCreate/onDestroy,
                                um receptor de BluetoothAdapter.ACTION_STATE_CHANGED, avisando o
                                RadioStateListener a cada troca de estado do rádio em si — cobre o
                                caso de a pessoa desligar o Bluetooth com o Service já vivo, entre
                                uma tentativa e outra (decisions/0044)
```

`MainActivity` (esqueleto já existente, ver
[decisions/0012](<../decisions/0012-versoes-de-plataforma-e-build-do-modulo-app.md>))
implementa `NfcAdapter.ReaderCallback` e liga/desliga o modo leitor em
`onResume`/`onPause`; `onTagDiscovered` decodifica o identificador bruto
da etiqueta com a mesma `tagIdFromBytes` e entrega pro
`PieceReadListener` exposto por ela através da propriedade gravável
`pieceReadListener: PieceReadListener?` (confirmada ao escrever o
teste desta classe, ver
[analysis.md](<analysis.md#2026-08-16-implementacao-do-teste-de-mainactivity-nfc>)).
Nem `MainActivity` nem
`BleAccessoryService` decidem o que fazer com uma leitura além de
entregá-la — quem consome esse aviso é o `ViewModel` descrito em
["Interface", abaixo](#interface), ver
[decisions/0020](<../decisions/0020-ligacao-entre-leitura-de-peca-e-a-tela.md>).

`MainActivity` também expõe a propriedade gravável `radioStateListener:
RadioStateListener?`: em `onResume`, checa `nfcAdapter?.isEnabled` e
avisa o resultado, além de registrar dinamicamente (desregistrado em
`onPause`) um receptor de `NfcAdapter.ACTION_ADAPTER_STATE_CHANGED` —
mesmo ciclo de vida do modo leitor, já que ler NFC só faz sentido com a
`Activity` em primeiro plano. Motivo completo dos dois mecanismos (NFC
e Bluetooth), com fonte oficial pra cada um:
[decisions/0044](<../decisions/0044-deteccao-de-nfc-bluetooth-desligado-no-aparelho.md>).

`MainActivity` entrega a `MotorApp()` quatro funções de ligação, métodos
dela mesma — `internal`, não `private`, pra o teste de `MainActivity`
chamar cada uma direto, sem montar uma sessão pela tela:

- `activateNfcReading`/`deactivateNfcReading` (leitura por NFC): a
  ativação grava os dois ouvintes recebidos em
  `pieceReadListener`/`radioStateListener` e avisa na hora o estado
  atual do NFC; a desativação volta os dois pra `null`.
- `activateBluetoothAccessory`/`deactivateBluetoothAccessory` (acessório
  por Bluetooth): a ativação guarda os três ouvintes recebidos
  (`PieceReadListener`, `ConnectionStateListener`, `RadioStateListener`),
  separados dos dois da leitura por NFC, e vincula o
  `BleAccessoryService` — vinculado, repassa os três a ele e chama
  `startScanAndConnect()`; a desativação tira os três do `Service`,
  chama `disconnect()` e desvincula. Nunca em `onStart`/`onStop`.

Quem recebe os ouvintes das duas leituras é o `SessionViewModel` da
sessão em curso; quando `MotorApp()` chama cada par, e a checagem de
permissão do par do acessório, na seção
["Ponto de entrada real (MotorApp)", abaixo](#ponto-de-entrada-real-motorapp).
Motivo do vínculo só na ativação:
[decisions/0052](<../decisions/0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md>);
da separação entre as duas leituras:
[decisions/0057](<../decisions/0057-ligacao-do-nfc-separada-da-ligacao-do-bluetooth.md>).

Ferramenta de teste: Robolectric + JUnit 4
([decisions/0025](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>)). A entrega das funções
de ligação a `MotorApp()` é conferida com a `MainActivity` de verdade aberta pelo teste
(`createAndroidComposeRule<MainActivity>()`, da versão v2 da ferramenta de teste do Compose —
[decisions/0061](<../decisions/0061-testes-de-tela-pela-versao-v2-da-ferramenta-de-teste.md>)) —
[decisions/0058](<../decisions/0058-tela-de-fundo-dos-testes-de-motorapp-e-da-mainactivity.md>).

#### Pacote `report` — desenho interno

*Em resumo:* dentro do núcleo, o pacote `report` monta o conteúdo dos
dois formatos de relatório (CSV e PDF) a partir do registro que
`session` já mantém — nunca decide onde o arquivo é salvo no
aparelho, nem desenha nada. Dividido entre `core` e `app` pelo mesmo
motivo que `connectivity` já é: a ferramenta de desenho do PDF só
existe dentro do Android.

*Em detalhe técnico:* implementa DA-REG-01/02 (dois formatos, mesmo
registro) e EI-REG-01/02 (o que cada relatório precisa conter).
Mecanismo de geração de cada formato, onde o arquivo fica guardado no
aparelho, e o atalho de compartilhar na tela de resultado (DA-RET-14):
[decisions/0019](<../decisions/0019-mecanismo-de-geracao-guarda-e-compartilhamento-do-relatorio.md>),
nota de acompanhamento incluída (motivo completo em
[findings.md](<findings.md#2026-08-15-mecanismo-de-pdf-incompativel-com-core>)).

API pública do lado `core` — monta o conteúdo dos dois formatos, nunca
desenha nem escreve o relatório no aparelho (isso é `app/report`, abaixo),
recebendo o registro de `session` (`SessionEvent`) e a configuração da
sessão (`SessionConfiguration`, montada por
`app/ui/SessionConfigurationBuilder.kt` — ver "Ponto de entrada real
(MotorApp)", abaixo) como parâmetro:

```
core/report/
  Report.kt   ReportFormat(label, extension, mimeType) — enum CSV/PDF, único lugar de dado pra
              tudo ligado a formato (decisions/0054): nenhum dos três campos é calculado a
              partir de outro
              EventConfiguration(eventName, skipEnabled, hintThreshold, studyThreshold),
              SessionConfiguration(eventNames, startingPosition, idleThresholdMillis, events) —
              os dois com @Serializable, gravados dentro de PendingReport (decisions/0056)
              sessionEventTypeName(event: SessionEvent): String — nome em português de cada
              uma das sete variantes de SessionEvent, usado nas duas linhas abaixo
              buildReportCsv(configuration, log: List<SessionEvent>): String — texto CSV,
              escapado conforme RFC 4180 (DA-REG-01), terminador de linha CRLF
              buildReportPdfLines(configuration, log: List<SessionEvent>): List<String> —
              uma linha de texto por item; app/report desenha cada linha, nunca decide o texto
              reportErrorCount/reportSkipCount/reportPauseCount(log: List<SessionEvent>): Int —
              os três números da tela de Resultado (DA-RET-14), contados sobre o registro
              (EI-ERR-02) — decisions/0056
  PendingReport.kt   PendingReport(instanceName: String, configuration: SessionConfiguration,
              log: List<SessionEvent>) — o registro da sessão, nunca o texto pronto: fonte
              única dos três números e do texto de cada formato (decisions/0056);
              savePendingReport(file: File, report: PendingReport), loadPendingReport(file:
              File): PendingReport?, deletePendingReport(file: File) — gravadas e lidas pelo
              mesmo código de SessionStatePersistence.kt (core/session, JSON de decisions/0011),
              nunca uma cópia dele; mesmo padrão de java.io.File de core/session (decisions/0010)
              e core/content (decisions/0046), nunca API de armazenamento do Android —
              decisions/0055
```

API do lado `app` — só aqui existe classe do Android:

```
app/report/
  ReportPdfRenderer.kt   renderReportPdf(lines: List<String>): PdfDocument — desenha cada
                          linha com Canvas, paginando quando a página enche
  ReportFileWriter.kt     writeReportCsv/writeReportPdf(context, fileName, conteúdo,
                          onWritten: (Uri) -> Unit) — os dois caminhos da decisão 3 de
                          decisions/0019 (MediaStore.Downloads a partir do Android 10;
                          getExternalStoragePublicDirectory + MediaScannerConnection.scanFile
                          antes disso), entregando pro callback o content:// Uri do arquivo
                          já escrito
  ReportShareIntent.kt    buildReportShareIntent(csvUri, pdfUri): Intent — ACTION_SEND_MULTIPLE,
                          tipo genérico "*/*", decisão 4 de decisions/0019
  PendingReportFile.kt    caminho real (context.filesDir) do arquivo que guarda o
                          PendingReport pendente — único lugar que conhece esse caminho,
                          mesma separação já usada em SessionStatePersistence/
                          ContentPackageStorage — decisions/0055
```

`AndroidManifest.xml` ganha `WRITE_EXTERNAL_STORAGE` com
`android:maxSdkVersion="28"`, ao lado das já existentes de Bluetooth e
NFC. A tela de Resultado já chama esse código de verdade, sob pedido
explícito da pessoa; desenho e motivo completos em
[decisions/0054](<../decisions/0054-exportar-relatorio-somente-sob-pedido-da-pessoa.md>),
não repetidos aqui.

O aplicativo também guarda sozinho, sem pedir nada, uma cópia escondida do relatório mais
recente (`PendingReport`) — só na área privada do aplicativo, nunca na pasta pública
"Downloads" —, pra garantir que sempre sobra algo recuperável, mesmo que a pessoa nunca peça
"Exportar". Quando essa cópia é gravada, reaberta e apagada:
["Ponto de entrada real (MotorApp)", abaixo](#ponto-de-entrada-real-motorapp); motivo
completo em
[decisions/0055](<../decisions/0055-copia-automatica-escondida-do-relatorio-mais-recente.md>).

Lado `core` testável com `kotlin-test` + JUnit Jupiter
([decisions/0005](<../decisions/0005-abordagem-de-teste-do-nucleo-do-motor.md>)),
mesma ferramenta de todo pacote de `core`. Lado `app`, ferramenta de
teste por arquivo
([decisions/0025](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>)):
`ReportPdfRenderer.kt` exige teste instrumentado (aparelho ou
emulador); `ReportFileWriter.kt` usa Robolectric + JUnit 4 só no
caminho novo (`MediaStore.Downloads`, Android 10 em diante) — o
caminho antigo (`getExternalStoragePublicDirectory` +
`MediaScannerConnection.scanFile`, Android 7 a 9) também exige teste
instrumentado, mesma categoria de `ReportPdfRenderer.kt`;
`ReportShareIntent.kt` usa Robolectric + JUnit 4 nos dois casos, sem
depender de nenhum dos dois caminhos.

#### Pacote `summary` — desenho interno

*Em resumo:* dentro do núcleo, o pacote `summary` monta o texto (ou a
lista de dados) de fim de evento e de fim de cadeia — mensagem de
pulo, síntese sem pulo — a partir do que `session` e `content` já
sabem, sem conhecer nenhum dos dois por dentro.

*Em detalhe técnico:* implementa EI-PUL-05, EI-RET-04 e EI-ENC-03.
Mecanismo completo, incluindo o campo novo no contrato de dado
(`summary_fragment`, ver [concept.md](<concept.md#contrato-de-dado>)):
[decisions/0021](<../decisions/0021-quem-monta-o-texto-de-resumo-e-sintese.md>).

API pública, recebendo sempre dado já extraído de `session`/`content`
pelo `ViewModel` — o pacote nunca conhece esses dois por dentro, mesmo
espírito de `search`:

```
core/summary/
  Summary.kt   PositionOutcome (sealed: Answered(position, confirmationText), Skipped(position)),
               AnsweredPosition(position: Int, confirmationText: String?),
               SkipMessage(answered: List<AnsweredPosition>, unansweredPositions: List<Int>),
               buildSkipMessage(positions: List<PositionOutcome>): SkipMessage — EI-PUL-05
               ChainOutcome (Filled/Lost), ChainSkipSynthesis(filledCount, lostCount),
               buildChainSkipSynthesis(outcomes: List<ChainOutcome>): ChainSkipSynthesis — EI-ENC-03, caso com pulo
               buildContinuousSynthesis(summaryFragmentsInOrder: List<String>): String — EI-RET-04, EI-ENC-03 sem pulo
```

Forma exata de `AnsweredPosition` e `SkipMessage` confirmada ao escrever
`SkipMessageContent` (tela de jogo, `SessionGameScreen.kt`) direto a
partir do que já estava documentado aqui — compilou de primeira contra
o código real, sem nenhuma divergência, então não gerou ADR de
correção (diferente do caso de `SessionState`, decisions/0027).

`buildSkipMessage` nunca recebe nem devolve o conteúdo de uma posição
pulada — só a posição em si, preservando a proibição de revelar
conteúdo pulado (EI-PUL-05, Documento de Conceito, seções 1 e 13).
`buildContinuousSynthesis` concatena os fragmentos na ordem recebida,
com um espaço simples entre eles — quem monta o conteúdo já escreve
cada `summary_fragment` pensando em encaixar com o vizinho (ver
[decisions/0021](<../decisions/0021-quem-monta-o-texto-de-resumo-e-sintese.md>)),
então a função em si não precisa de nenhuma pontuação especial, só
juntar.

Testável como os demais pacotes de `core`, com `kotlin-test` + JUnit
Jupiter
([decisions/0005](<../decisions/0005-abordagem-de-teste-do-nucleo-do-motor.md>)),
já que não depende de nenhuma classe do Android.

#### Interface

*Em resumo:* as telas — o que mostra o estado que o núcleo decide,
nunca decide nada por conta própria. Continua dentro do módulo motor,
não um módulo separado — motivo completo em
[decisions/0029](<../decisions/0029-aparencia-visual-das-telas-mora-no-motor.md>).

*Em detalhe técnico:* o fluxo funcional de cada tela (quais existem, o
que cada uma mostra) já está fixado no
[Projeto Arquitetônico](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>),
seção 6.6. A tecnologia usada pra desenhar essa interface é Jetpack
Compose, não o sistema de Views tradicional — ver
[decisions/0031](<../decisions/0031-jetpack-compose-como-ferramenta-de-desenho-de-tela.md>).
A aparência visual em si (cor, fonte, layout) já está decidida — ver
[decisions/0035](<../decisions/0035-sistema-visual-cor-tipografia-forma-contraste.md>):
Material Design 3, cor semente laranja e azul royal (com cor dinâmica
como padrão em aparelhos que suportam), tipografia e forma no padrão
do próprio Material, contraste no nível comum da WCAG (AA — a norma
internacional de acessibilidade de contraste de tela) e área de toque
mínima de 48dp por 48dp — uma casca única, neutra, reaproveitada por
toda instância, já que a única coisa que varia de fato entre
instâncias é o conteúdo (fotogramas, textos), não a aparência das
telas em si.

O estado de conexão do acessório Bluetooth em "Aguardando tentativa"
(DA-RET-06), e o aviso de NFC/Bluetooth desligado, já têm posição
decidida — ver
[wireframe.md, Tela de jogo — posição dos elementos comuns](<../design/wireframe.md#tela-de-jogo--posição-dos-elementos-comuns>).

Material Design decide só a aparência (cor, componente, espaçamento)
— não decide onde cada elemento vai em cada tela. Essa segunda
decisão (layout, composição) segue um processo com método próprio,
reconhecido fora deste projeto, chamado design centrado no usuário
(NORMAN, 2013; INTERNATIONAL ORGANIZATION FOR STANDARDIZATION, 2019):

1. Arquitetura de informação — o que precisa existir em cada tela. Já
   resolvido: é a coluna "Conteúdo funcional" da tabela do
   [Projeto Arquitetônico](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>),
   seção 6.6.
2. Wireframe — layout de cada tela (onde cada elemento vai), sem cor
   nem fonte ainda.
3. Aplicação do sistema visual (Material Design — GOOGLE, [s.d.]) em
   cima do wireframe já pronto.
4. Protótipo navegável e avaliação contra as heurísticas de
   usabilidade (NIELSEN, 1994) antes de virar código de verdade.

As quatro etapas já estão concluídas. Dentro do passo 2
(wireframe), três pontos já estão decididos: o padrão de navegação
entre instância, tema e evento usa expansão em acordeão (tocar num
item abre a lista do nível seguinte embaixo dele, sem trocar de tela),
igual em celular e tablet — ver
[decisions/0030](<../decisions/0030-padrao-de-navegacao-hierarquica-de-conteudo.md>)
—; o formato de aparelho que o restante do wireframe segue (celular
primeiro, sempre a versão de referência; tablet só ganha leiaute
diferente onde há necessidade real reconhecida) — ver
[decisions/0033](<../decisions/0033-formato-de-aparelho-leiaute-responsivo.md>)
—; e o mecanismo que renderiza esse acordeão sem travar conforme
cresce (uma única `LazyColumn`, nunca lista preguiçosa dentro de
outra) — ver
[decisions/0034](<../decisions/0034-mecanismo-de-carregamento-preguicoso-do-acordeao-de-navegacao.md>).
O restante do wireframe (as outras 16 entradas de tela, mais como
indicar o estado de conexão do acessório) já está escrito em
[wireframe.md](../design/wireframe.md). "Ponto de início" e "Configuração da
sessão" já são a mesma tela — a própria Especificação (`EI-NAV-05`) já
diz que essa configuração "é feita uma única vez, na tela de
início... todos são decididos nessa mesma tela, no mesmo momento";
não é uma pergunta em aberto. O botão de pausar também já está
decidido — `EI-PAU-03` só exige confirmação pra sair, nunca pra
pausar; o método (`onPauseRequested`) já existe em
`SessionViewModel.kt` (ver
["Ligação com o núcleo do motor"](#ligação-com-o-núcleo-do-motor)),
com o desenho visual do controle em si fechado em
[wireframe.md](../design/wireframe.md).

Passo 3 (sistema visual) resolvido em
[decisions/0035](<../decisions/0035-sistema-visual-cor-tipografia-forma-contraste.md>)
(Material Design 3, cor, tipografia, forma, contraste, área de toque).
Passo 4 (protótipo navegável e avaliação) resolvido em
[decisions/0036](<../decisions/0036-ferramenta-e-fidelidade-do-prototipo-navegavel.md>)
(ferramenta e fidelidade), com o protótipo em si em
[`design/prototipo-navegavel.html`](<../design/prototipo-navegavel.html>)
e a avaliação contra as dez heurísticas de Nielsen em
[`design/avaliacao-heuristica.md`](<../design/avaliacao-heuristica.md>).

Teste de tela: Robolectric, como teste local (sem aparelho nem
emulador), com `createComposeRule()` da versão v2 da ferramenta de teste
do Compose (`androidx.compose.ui.test.junit4.v2`) — nela, o resto de um
trabalho que a tela manda pra uma linha de fundo entra numa fila e roda
na linha principal do teste, como no aplicativo de verdade, ver
[decisions/0061](<../decisions/0061-testes-de-tela-pela-versao-v2-da-ferramenta-de-teste.md>)
—, mesma versão de Robolectric já
fixada em [decisions/0025](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>),
mesma pasta (`test`, nunca `androidTest`) dos demais testes de `app` —
ver [decisions/0037](<../decisions/0037-ferramenta-de-teste-das-telas-compose.md>).
O que esse teste prova é comportamento (texto certo pro estado certo,
botão certo chamando o método certo do `ViewModel`), nunca aparência
visual (cor, fonte, espaçamento) — isso já foi validado no protótipo
navegável e na avaliação heurística acima. Exceção estreita: o teste
do estado "Referência" confere um pixel da imagem exibida, mas não por
aparência — é a única forma de provar que a tela mostra o conteúdo de
verdade decodificado, não um resultado fixo descartando os bytes
recebidos (ver parágrafo seguinte, `pitfalls.md`).

`SessionGameScreen` ganha o parâmetro `readFrameImage: (String) -> ByteArray`, repassado até
`ReferenceContent` — fecha o ponto 4 de
[decisions/0038](<../decisions/0038-carregamento-de-imagem-de-fotograma-na-tela.md>). `MotorApp()`
fornece essa função a partir do pacote guardado (decisions/0046) da instância em jogo, com o
mecanismo exato (abrir/fechar a cada leitura) decidido em
[decisions/0050](<../decisions/0050-acesso-a-imagem-real-pela-tela-de-jogo.md>). Mecanismo de teste
desse pixel (`captureToImage()`, exige `@GraphicsMode(NATIVE)` só nesse método): ver
[pitfalls.md](<pitfalls.md#2026-12-16-captureimage-exige-graphicsmode-native>).

##### Ligação com o núcleo do motor

*Em resumo:* separado da aparência (já decidida — ver acima), o mecanismo que
liga a leitura de uma peça à lógica de sessão e ao que a tela mostra
já está decidido e escrito — inclusive o conteúdo exato de cada
situação que a tela precisa mostrar, e inclusive o fio que leva o
aviso de peça lida (NFC ou Bluetooth) até a sessão em jogo de verdade.

*Em detalhe técnico:*
[decisions/0020](<../decisions/0020-ligacao-entre-leitura-de-peca-e-a-tela.md>)
e
[decisions/0022](<../decisions/0022-conteudo-do-estado-exposto-pelo-viewmodel.md>):
`app/ui/SessionViewModel.kt` implementa `PieceReadListener`,
`ConnectionStateListener` e `RadioStateListener` (este último, de
[decisions/0044](<../decisions/0044-deteccao-de-nfc-bluetooth-desligado-no-aparelho.md>))
— `MainActivity` (ou o que vier a
substituí-la) continua gerenciando a leitura de NFC e a ligação com
`BleAccessoryService`, só repassando cada aviso pro `ViewModel` por
função direta, nunca por referência à tela ou ao `Service` — e expõe
`uiState: StateFlow<SessionUiState>` (`app/ui/SessionUiState.kt`,
formato fechado em decisions/0022, com o campo `paused` acrescentado por
[decisions/0060](<../decisions/0060-ociosidade-leva-a-tela-de-sessao-pausada.md>)).
O mecanismo concreto desse "repasse
por função direta", dentro de `Compose` (a ferramenta de desenho de
tela), ficou registrado separado, na seção
["Ponto de entrada real (MotorApp)", abaixo](#ponto-de-entrada-real-motorapp) —
ver [decisions/0052](<../decisions/0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md>). Internamente chama `session`,
`content` e `summary` pra transformar cada aviso, pulo, dica, sugestão
de estudo ou continuação de evento num novo `SessionScreen`. Ações que
a tela de jogo ainda vai disparar já têm método próprio no `ViewModel`
(`onSkipRequested`, `onScreenAcknowledged`, `onContinueRequested`,
`onExitRequested`, `onExitCancelled`, `onExitConfirmed`,
`onPauseRequested`) — o efeito de cada uma (que `SessionScreen`
resulta) está fechado; o gatilho exato na tela (toque livre ou botão
nomeado, por situação) também já está decidido, ver
[decisions/0032](<../decisions/0032-gatilho-de-toque-entre-estados-do-sessionscreen.md>).
`onPauseRequested`
não pede confirmação (`EI-PAU-03` só exige isso pra sair) — cancela o
relógio de ociosidade e grava o estado da sessão em disco na hora,
com `pause` (`core/session`), mesma função que já existia desde a
resolução do achado
[findings.md#2026-08-15-registro-de-sessao-incompleto-frente-a-ei-reg-01](<findings.md#2026-08-15-registro-de-sessao-incompleto-frente-a-ei-reg-01>),
nunca antes chamada por nenhum caminho de `app` — mesmo padrão do
gatilho de ociosidade, descrito duas linhas abaixo, só que disparado
pela pessoa em vez de por tempo. `onResumeRequested` faz o caminho de
volta, chamado pelo "Retomar" da tela de Sessão pausada (ver "Ponto de
entrada real (MotorApp)", abaixo): tira a sessão da pausa (`resume`,
`core/session`) e recomeça o relógio de ociosidade — com a sessão já em
curso, não faz nada; não registra nada nem mexe no arquivo da sessão
pausada
([decisions/0059](<../decisions/0059-sessao-pausada-ignora-a-peca-lida.md>),
decisão 2). `onExitConfirmed` recebe, como
parâmetro obrigatório, a função que recebe o relatório da sessão
(`writeReport: (PendingReport) -> Unit`) — chama essa função com o
registro da sessão (`PendingReport`, `core/report`) antes de apagar o
estado retomável (`deleteSessionState`, decisions/0010), garantindo
por construção a ordem que EI-PAU-04 exige — motivo da ordem em
[decisions/0023](<../decisions/0023-geracao-do-relatorio-de-saida-antes-de-apagar-a-sessao.md>),
forma do parâmetro em
[decisions/0056](<../decisions/0056-copia-escondida-guarda-o-registro-da-sessao.md>).
O `SessionViewModel` não conta nem monta texto de relatório — só
entrega o registro.

O gatilho de ociosidade (EI-PAU-06) também já está escrito: uma
corrotina em `viewModelScope` conta o `idleThresholdMillis` configurado
(`SessionConfiguration`, `core/report`) só com a sessão em curso —
começa com a sessão, recomeça a cada tentativa nova e a cada retomada
([decisions/0059](<../decisions/0059-sessao-pausada-ignora-a-peca-lida.md>),
decisão 3) — e, ao vencer o prazo, chama `goIdle` e grava o estado
em disco (`saveSessionState`, mesmo arquivo que `onExitConfirmed` usa
— que também cancela esse relógio antes de apagar o estado) —
alternativas consideradas e motivo completo da escolha do mecanismo:
[decisions/0024](<../decisions/0024-mecanismo-do-gatilho-de-ociosidade.md>).
O campo `paused` de `SessionUiState` acompanha a pausa da sessão
(`SessionState.paused`): fica verdadeiro com `onPauseRequested` ou com
a ociosidade vencida, e volta a falso com `onResumeRequested` — é por
ele que `MotorApp()` leva à tela de Sessão pausada pelos dois gatilhos
(ver "Ponto de entrada real (MotorApp)", abaixo;
[decisions/0060](<../decisions/0060-ociosidade-leva-a-tela-de-sessao-pausada.md>)).

Com a sessão pausada — pelo botão ou pela ociosidade
(`SessionState.paused`) —, a peça lida (`onPieceRead`) é ignorada:
nenhuma tentativa, nenhuma troca de tela, nenhum recomeço do relógio
([decisions/0059](<../decisions/0059-sessao-pausada-ignora-a-peca-lida.md>),
decisão 1). Com a sessão em curso, a peça lida vira tentativa com
qualquer uma das duas situações da tela de jogo que esperam uma peça à
mostra —
`SessionScreen.Reference` e `SessionScreen.AwaitingAttempt`
([decisions/0032](<../decisions/0032-gatilho-de-toque-entre-estados-do-sessionscreen.md>),
decisão 6) —, pelo mesmo caminho nas duas: compara o identificador
lido com o da posição esperada (`recordAttempt`, EI-VAL-02), recomeça
o relógio de ociosidade descrito acima e troca a tela pelo resultado
da tentativa (`AttemptAccepted`, `AttemptRejected`, `HintShown` ou
`StudySuggestionShown`, variantes de
[decisions/0022](<../decisions/0022-conteudo-do-estado-exposto-pelo-viewmodel.md>)).
A primeira peça lida com a referência à mostra é, portanto, a primeira
tentativa daquela posição — nunca só um gesto que dispensa a
referência; motivo, a partir dos documentos aprovados, em
[analysis.md](<analysis.md#2026-12-27-peca-lida-com-a-referencia-a-mostra-pesquisa-so-em-documento>).
Nenhuma das duas situações avança por toque (mesma decisão 6):
`onScreenAcknowledged`, o gatilho de toque livre das situações sem
decisão real (mesma ADR, decisões 1 e 2), não se aplica a nenhuma
delas. O que acontece com uma peça lida enquanto outra situação da
tela de jogo está à mostra segue sem decisão — pendência própria em
[`tasks.md`](tasks.md).

O construtor de `SessionViewModel` recebe o primeiro retrato da
sessão, a `ContentInstance` já importada (parâmetro `instance`), a
`SessionConfiguration` (mesmo tipo já citado acima, `core/report`), o
arquivo onde `SessionStatePersistence` grava/lê o estado pausado
(`pausedStateFile: File?`, opcional — permite montar o `ViewModel` sem
persistência) e uma função que devolve o horário atual (`now: () ->
Long`, injetada em vez de lida direto do relógio do sistema, mesma
lógica de parâmetro explícito já usada em toda parte de `session`) —
nunca `Context`, `Service` ou a tela em si, mesmo limite já fixado
acima; forma exata em
[decisions/0026](<../decisions/0026-forma-de-sessionstate-tipos-de-content-e-construtor-do-viewmodel.md>),
nomes de parâmetro corrigidos em nota de acompanhamento lá mesma.

Ferramenta de teste: `kotlin-test-junit`, sem Robolectric — nenhuma
classe do Android envolvida
([decisions/0025](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>)).

##### Ponto de entrada real (MotorApp)

*Em resumo:* separado da lógica de sessão (já descrita acima), falta descrever qual tela o
aplicativo mostra primeiro ao abrir, e como ele troca de uma tela pra outra conforme a pessoa usa.
`app/ui/MotorApp.kt` é essa peça — decide, ao abrir, se existe uma sessão pausada esperando
retomada (EI-NAV-01), se reabre o Resultado guardado na cópia escondida do relatório mais recente
(decisions/0055) ou se mostra a navegação normal (EI-NAV-02), e encadeia as sete telas de
navegação já escritas com a tela de jogo.

*Em detalhe técnico:* mecanismo de troca de tela decidido em
[decisions/0040](<../decisions/0040-mecanismo-de-navegacao-entre-telas-do-motor.md>). `MotorApp()`
verifica, na primeira composição, se existe um arquivo de sessão pausada em disco
(`loadSessionState`, `core/session`, decisions/0010) — havendo um, a tela inicial é
`AppScreen.Paused` (`PausedSessionScreen`); não havendo, verifica se existe um
`PendingReport` salvo (`loadPendingReport`, `core/report`, decisions/0055) — havendo um, a
tela inicial é a própria `AppScreen.Result` (`ResultScreen`) já existente, carregada com
aquele relatório, nunca uma tela nova; não havendo nenhum dos dois, é
`AppScreen.Navigation` (`NavigationScreen`) — implementação direta de EI-NAV-01/EI-NAV-02,
estendida por decisions/0055 pro caso do relatório pendente.

Encadeamento das telas já escritas, conferido contra o protótipo navegável já validado
(decisions/0036, `design/prototipo-navegavel.js`):

```
(abertura do app)       sessão pausada existe -> AppScreen.Paused
                          sem sessão pausada, PendingReport existe -> AppScreen.Result,
                          carregado com aquele relatório (decisions/0055)
                          sem os dois -> AppScreen.Navigation
AppScreen.Paused         "Retomar" -> onResumeRequested, com a sessão ainda na memória
                          (decisions/0059) -> AppScreen.Game
                          "Sair da sessão" -> deleteSessionState (core/session) -> AppScreen.Navigation
AppScreen.Navigation     tocar numa entrada expansível (instância/tema) -> expande/recolhe, continua
                          em AppScreen.Navigation
                          tocar numa entrada-folha (evento) -> AppScreen.Configuration, com a
                          seleção real (decisions/0048)
                          "Importar conteúdo" -> AppScreen.ImportContent
AppScreen.ImportContent  "Voltar" -> AppScreen.Navigation
AppScreen.Configuration  "Iniciar sessão", sem escolha de consentimento lembrada -> AppScreen.Consent
                          "Iniciar sessão", com escolha de consentimento lembrada -> AppScreen.Game
                          toque no lembrete de consentimento -> AppScreen.Consent
AppScreen.Consent        "Continuar" (com "Li e concordo" marcado) -> AppScreen.Game
AppScreen.Game           sessão pausada, pelo botão de pausar ou pela ociosidade vencida
                          (decisions/0060) -> AppScreen.Paused
                          saída confirmada -> AppScreen.Result
                          continuar, hasNextEvent true -> continua em AppScreen.Game
                          continuar, hasNextEvent false -> AppScreen.Result
AppScreen.Result         exportar ou compartilhar, arquivo escrito -> deletePendingReport
                          (decisions/0055), continua em AppScreen.Result
                          "Voltar à navegação", já exportado/compartilhado -> AppScreen.Navigation
                          "Voltar à navegação", nada exportado/compartilhado ainda -> aviso
                          (decisions/0054) antes de continuar; confirmando sair mesmo assim ->
                          AppScreen.Navigation, com deletePendingReport só se este Resultado
                          veio da abertura do app (decisions/0055)
```

O gatilho de `AppScreen.ImportContent` e de `AppScreen.Consent`, incluindo o mecanismo de lembrar a
escolha de consentimento entre sessões, foi decidido em
[decisions/0045](<../decisions/0045-gatilho-de-consentimento-e-importar-conteudo.md>) — substitui a
limitação "Consentimento e Importar conteúdo não têm gatilho real ainda", registrada mais abaixo em
versões anteriores deste documento. `AppScreen.ImportContent` chama de verdade o seletor de arquivo
do Android (`ActivityResultContracts.OpenDocument`) e `storeContentPackage` (`core/content`,
decisions/0046) — o pacote escolhido é validado e guardado de fato, com o resultado real
(`ImportScreenResult.Accepted`/`Rejected`) mostrado na tela, em vez do `onSelectFileRequested = {}`
vazio de antes.

`MotorApp()` distingue "terminou este evento, tem próximo" de "terminou a sessão inteira" lendo
direto o campo `hasNextEvent` que `SessionScreen.EventSummary`/`SkipMessageShown` já carregam desde
decisions/0022 (nenhuma decisão nova: o campo já existia, só não era lido por `MotorApp()` até esta
tarefa). Havendo próximo evento, o botão "Continuar" chama `SessionViewModel.onContinueRequested()`
(avança pro próximo evento, sem trocar de `AppScreen`); não havendo, `MotorApp()` chama
`onExitConfirmed` — reaproveitado do caminho de saída, ver
[Ligação com o núcleo do motor](#ligação-com-o-núcleo-do-motor) — e troca pra `AppScreen.Result`.

`SessionConfigurationScreen` recebe `isTabletLayout` calculado de verdade a partir do tamanho real
da janela — `MotorApp()` chama `currentWindowAdaptiveInfo().windowSizeClass.isWidthAtLeastBreakpoint(
WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)` (biblioteca oficial `androidx.compose.material3.adaptive`),
nenhum limiar copiado à mão pro código do motor — ver
[decisions/0043](<../decisions/0043-mecanismo-de-classificacao-de-tamanho-de-janela.md>). Guarda da
escolha de consentimento lembrada entre sessões:
[decisions/0045](<../decisions/0045-gatilho-de-consentimento-e-importar-conteudo.md>).

A lista de `AppScreen.Navigation` lê `listStoredContentInstances` de verdade
([decisions/0046](<../decisions/0046-armazenamento-do-conteudo-importado.md>)), convertida na
lista achatada do acordeão por `navigationEntriesFrom` (`app/ui/NavigationHierarchy.kt`,
[decisions/0048](<../decisions/0048-conversao-da-hierarquia-em-entradas-de-navegacao.md>)) — nunca
mais `conteudoInicialDeNavegacao()`, que deixou de existir. Tocar numa entrada expansível
(instância ou tema) alterna expandir/recolher (`collapsedNavigationEntryIds`, estado local de
`MotorApp()`); tocar numa folha (evento) resolve a instância/tema/evento reais
(`navigationSelectionFor`, `NavigationSelection`, decisions/0048)
e segue pra `AppScreen.Configuration` já carregando essa seleção.

Uma limitação explícita segue, não escondida atrás de dado de exemplo silencioso:

- **Retomar uma sessão pausada não reconstrói a sessão de verdade.** O botão "Retomar" de
  `PausedSessionScreen` leva pra `AppScreen.Game`, mas sem reconstruir o `SessionViewModel` a
  partir do `SessionState` já lido do arquivo: `SessionState` (decisions/0027) não guarda a que
  instância a sessão pertence, e o arquivo da sessão pausada não guarda a `SessionConfiguration`
  (`core/report`) — as duas faltas juntas, não a falta de um lugar pra guardar o conteúdo (já
  resolvida em decisions/0046), impedem montar o `SessionViewModel` de volta
  (`instance`/`configuration`, parâmetros obrigatórios do construtor, decisions/0026). Achado
  completo em
  [findings.md](<findings.md#2026-12-14-retomar-sessao-pausada-tambem-depende-de-sessionconfiguration-nunca-persistida>);
  registrado como pendência em [`tasks.md`](tasks.md).

A pausa, pelo botão ou pela ociosidade vencida, leva à tela de Sessão pausada pelo mesmo caminho:
`MotorApp()` troca pra `AppScreen.Paused` quando o campo `paused` do estado da sessão em curso fica
verdadeiro — o botão de pausar só pede a pausa ao `SessionViewModel` (`onPauseRequested`), sem
trocar de tela ele mesmo. "Retomar", com a sessão ainda na memória do aplicativo, chama
`onResumeRequested` antes de voltar a `AppScreen.Game`; a situação da tela de jogo e um pedido de
saída ainda sem resposta voltam como estavam. Motivo e alternativas descartadas:
[decisions/0059](<../decisions/0059-sessao-pausada-ignora-a-peca-lida.md>) e
[decisions/0060](<../decisions/0060-ociosidade-leva-a-tela-de-sessao-pausada.md>). O protótipo
navegável, contra o qual a tabela acima foi conferida, só tem o caminho do botão — ver
[findings.md](<findings.md#2026-12-28-prototipo-navegavel-sem-o-caminho-da-ociosidade>).

`AppScreen.Consent` passa a carregar a `ContentInstance` escolhida, nos dois pontos que levam a essa
tela — `ConsentScreen` recebe o texto real de finalidade/prazo (`collection_purpose`,
`retentionPeriodText(retention_period)`), nunca mais o texto de exemplo de
`conteudoInicialDeTextoDeConsentimento()` (removida, decisions/0042). Forma exata do dado carregado
e as alternativas descartadas: [decisions/0051](<../decisions/0051-consentimento-recebe-a-instancia-real-via-appscreen.md>).

`SessionViewModel` agora é instanciado de verdade dentro de `MotorApp()` ao iniciar uma sessão nova
(direto, ou depois do Consentimento): `app/ui/SessionConfigurationBuilder.kt` (novo) resolve o
alcance real da sessão a partir da seleção da Navegação (EI-NAV-03, cobrindo o resto do grupo
contíguo a partir do evento escolhido; EI-SES-08, item avulso limitado a si mesmo — ambos via
`core/session.sessionEventNames`, já existente) e monta a `SessionConfiguration`/`EventConfiguration`
que o construtor de `SessionViewModel` exige (decisions/0026). `SessionGameScreen` passa a receber
o estado real (`onScreenAcknowledged`/`onSkipRequested`/`onContinueRequested` chamando o
`ViewModel` de verdade) e `ResultScreen` as contagens reais (funções de contagem de
`core/report`, ver [pacote `report`](#pacote-report--desenho-interno)).
Unidade do campo "Tempo de ociosidade"
(texto livre, nunca decidida antes): segundos, ver
[decisions/0049](<../decisions/0049-unidade-do-campo-tempo-de-ociosidade.md>). Uma lacuna revelada
por esta ligação — os botões de exportar/compartilhar do Resultado, sem ligação nenhuma — ficou de
fora de propósito naquela tarefa, registrada em [findings.md](findings.md) e resolvida depois em
[decisions/0054](<../decisions/0054-exportar-relatorio-somente-sob-pedido-da-pessoa.md>).

`AppScreen.Result` carrega o registro da sessão (`PendingReport`) e a marca de que veio da
abertura do aplicativo (`reopenedAtLaunch`, falsa em qualquer outro caminho) — o dado viaja
dentro da própria tela, nunca num estado solto ao lado dela, mesmo mecanismo de
`AppScreen.Consent`
([decisions/0051](<../decisions/0051-consentimento-recebe-a-instancia-real-via-appscreen.md>)).
O registro chega por um de dois caminhos: lido da cópia guardada, na abertura do aplicativo
(tabela acima), ou entregue por `onExitConfirmed`, ao terminar uma sessão — `MotorApp()` grava
a cópia escondida (`savePendingReport`) de dentro da função de escrita, antes de o estado
retomável ser apagado. Sem `SessionViewModel` reconstruído (retomada de sessão pausada,
limitação acima), não existe registro: `AppScreen.Result` vai sem ele, com os três números
zerados, nada a exportar e nenhuma cópia gravada. `ResultScreen` liga "Exportar"/"Compartilhar" a
`writeReportFormat`/`shareReport` (`MotorApp.kt`), que montam o texto de cada formato a partir
do registro só na hora do pedido. Desenho completo, motivo e alternativas descartadas, não
repetidos aqui:
[decisions/0054](<../decisions/0054-exportar-relatorio-somente-sob-pedido-da-pessoa.md>),
[decisions/0055](<../decisions/0055-copia-automatica-escondida-do-relatorio-mais-recente.md>) e
[decisions/0056](<../decisions/0056-copia-escondida-guarda-o-registro-da-sessao.md>).

`MotorApp()` recebe dois pares de parâmetros, um por leitura, os dois entregando o
`SessionViewModel` da sessão em curso como ouvinte: `onGameSessionActivated`/
`onGameSessionDeactivated` (leitura por NFC), chamados assim que `activeSession` passa a existir e
quando ela deixa de existir, com ou sem a permissão de Bluetooth; e
`onBluetoothAccessoryActivated`/`onBluetoothAccessoryDeactivated` (acessório por Bluetooth),
chamados só com a permissão concedida (parágrafo seguinte) e desfeitos antes do par do NFC. O que
cada função faz em `MainActivity`: seção
["Pacote `connectivity`", acima](#pacote-connectivity--desenho-interno). `activeSession` deixa de
existir em toda saída da sessão — saída confirmada, fim sem próximo evento e "Sair da sessão" na
Sessão pausada —, e as duas ligações se desfazem junto com ela, já na troca pra tela seguinte.
Pausar não é saída: a sessão segue existindo durante a pausa, e as duas ligações com ela seguem de
pé — a peça lida chega ao `SessionViewModel`, que a ignora
([decisions/0059](<../decisions/0059-sessao-pausada-ignora-a-peca-lida.md>), decisão 5).
Ligação do rádio à sessão, e as saídas em que ela se desfaz:
[decisions/0052](<../decisions/0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md>), ponto 3;
separação em dois pares:
[decisions/0057](<../decisions/0057-ligacao-do-nfc-separada-da-ligacao-do-bluetooth.md>).

Antes de chamar `onBluetoothAccessoryActivated`, `MotorApp()` checa `hasBluetoothPermissions` —
faltando a permissão, um terceiro parâmetro (`shouldShowBluetoothPermissionRationale`) decide se
dispara o pedido do sistema direto (primeira vez) ou mostra uma frase curta explicando o motivo
antes do pedido (depois de uma recusa anterior); recusada de novo, o caminho por Bluetooth
simplesmente não ativa. Essa
explicação mora numa camada própria dentro do
`Box` de `SessionGameScreen` (dois parâmetros novos,
`bluetoothPermissionRationaleVisible`/`onRequestBluetoothPermission`), visível independente de qual
`SessionScreen` está em tela no momento -- nunca amarrada a `AwaitingAttempt` especificamente, já
que o pedido acontece assim que a sessão começa a existir, antes mesmo de a tela chegar lá.
Mecanismo completo, com pesquisa em fonte oficial:
[decisions/0053](<../decisions/0053-mecanismo-de-pedido-de-permissao-de-bluetooth.md>).

No retorno do pedido de permissão, quem decide se o acessório liga é a mesma
`hasBluetoothPermissions` usada antes dele — nunca o resultado devolvido pelo próprio pedido, que
chega vazio quando o pedido é interrompido antes de a pessoa responder e, vazio, passaria por
concedido. Achado completo em
[findings.md](<findings.md#2026-12-27-pedido-de-permissao-de-bluetooth-interrompido-contava-como-concedido>).

Nenhum dado de conteúdo (nome de instância, tema, evento) é declarado dentro de `MotorApp.kt` —
o arquivo chama cinco funções (`conteudoInicialDe*()`) sem saber de onde vem a resposta; cada tipo
de build do Android (`debug`, `release`) fornece a própria versão delas, numa pasta própria
(`src/debug/`, `src/release/`), nunca em `src/main/` — mecanismo estrutural decidido em
[decisions/0042](<../decisions/0042-conteudo-de-teste-visual-isolado-por-tipo-de-build.md>). Numa
build de depuração, essas funções devolvem conteúdo de exemplo rico o bastante pra exercitar o
encadeamento (eventos com dica habilitada/desabilitada, disponibilidade de pular variando, mais de
uma posição de início); numa build de produção, devolvem sempre vazio/neutro — reflexo honesto de que o
aplicativo, hoje, não tem nenhum jeito real de carregar conteúdo importado, sem esconder isso
atrás de um exemplo silencioso.

Ferramenta de teste: Robolectric, mesma de toda tela em Compose
([decisions/0037](<../decisions/0037-ferramenta-de-teste-das-telas-compose.md>)), com a tela de fundo
genérica aberta ao teste (`createAndroidComposeRule<ComponentActivity>()`, da versão v2 da
ferramenta de teste do Compose —
[decisions/0061](<../decisions/0061-testes-de-tela-pela-versao-v2-da-ferramenta-de-teste.md>)), que
confere e responde o pedido de permissão de Bluetooth —
[decisions/0058](<../decisions/0058-tela-de-fundo-dos-testes-de-motorapp-e-da-mainactivity.md>).

#### Esqueleto mínimo e versões de build

*Em resumo:* antes de qualquer tela de verdade existir, o módulo `app`
precisa só existir como projeto Android capaz de abrir num aparelho ou
emulador — sem aparência, sem lógica, só o mínimo que o próprio Android
exige pra reconhecer o que está instalado.

*Em detalhe técnico:* três arquivos, sem nenhuma dependência da
Interface descrita acima (que continua pendente):

```
app/
  src/main/AndroidManifest.xml   declaração do pacote, da Application
                                  e da Activity de entrada;
                                  android:theme aponta pro tema abaixo
  src/main/res/values/themes.xml Theme.NexoMotor, estendendo
                                  Theme.Material3.DayNight.NoActionBar
                                  -- ver pitfalls.md
  src/main/kotlin/org/nexo/motor/app/
    NexoMotorApplication.kt      subclasse mínima de Application
    MainActivity.kt              estende ComponentActivity, a forma
                                  exigida pelo próprio Compose já
                                  escolhido em decisions/0031 pra
                                  hospedar uma tela (setContent) — sem
                                  alternativa real, não é uma escolha
                                  nova. Chama setContent com
                                  NexoMotorTheme { MotorApp() } -- ponto
                                  de entrada real, ver "Ponto de entrada
                                  real (MotorApp)", acima
  src/debug/kotlin/org/nexo/motor/app/ui/
    ConteudoInicial.kt            conteúdo de exemplo pra MotorApp.kt,
                                  só em build de depuração --
                                  decisions/0042
  src/release/kotlin/org/nexo/motor/app/ui/
    ConteudoInicial.kt            mesmas funções, sempre vazias --
                                  decisions/0042
```

Versão mínima de Android aceita, versão usada como alvo/compilação, e
versão do Android Gradle Plugin (a ferramenta que ensina o Gradle a
montar um projeto Android, além do Kotlin puro que `core` já usa):
decididas em
[decisions/0012](<../decisions/0012-versoes-de-plataforma-e-build-do-modulo-app.md>).

Testado só por build real (`gradlew :app:assembleDebug`) e instalação
num emulador — sem teste automatizado ainda, porque não há nenhum
comportamento pra testar além de "o pacote instala e abre".

### Acessório leitor (firmware)

*Em resumo:* só existe pra aparelhos sem antena NFC própria. Lê a
etiqueta e informa o identificador ao aplicativo — não guarda
conteúdo nem roda lógica de jogo, como já registrado no
[Projeto Arquitetônico](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>),
seção 4.

*Em detalhe técnico:*

- Hardware já fixado: módulo leitor NXP PN532/C1 (PD-LEI-01) e
  microcontrolador Espressif ESP32-D0WD-V3 (PD-LEI-02), ligados entre
  si por I2C (PD-LEI-03).
- Papel de servidor GATT (papel *peripheral*, oposto ao de
  cliente/central do aplicativo — ver
  [Aparelho de jogo](#aparelho-de-jogo-aplicativo), ambos definidos
  no [Projeto Detalhado](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>),
  PD-CON-03), anunciando o Nordic UART Service (PD-CON-01, PD-CON-03).
- A cada leitura de etiqueta bem-sucedida pelo PN532, notifica o
  identificador da etiqueta na característica TX do serviço
  (PD-CON-02, PD-CON-03).

Linguagem e framework de firmware: C++ com framework Arduino, via
PlatformIO — ver
[decisions/0002-framework-do-firmware-do-acessorio.md](<../decisions/0002-framework-do-firmware-do-acessorio.md>).

### Fronteira de dado entre aplicativo e acessório

*Em resumo:* os dois trocam só um dado — o identificador da etiqueta
lida, mandado do acessório pro aplicativo. Nada mais atravessa essa
fronteira hoje.

*Em detalhe técnico:* o acessório notifica o identificador na
característica TX; a característica RX (escrita, do aplicativo pro
acessório) existe, reservada, seguindo o par completo do serviço
padrão, mas nenhuma comunicação nesse sentido é exigida pelos
requisitos atuais — TX e RX definidas no
[Projeto Detalhado](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>),
PD-CON-02 e PD-CON-03. Tamanho de mensagem nunca chega perto do
limite de MTU da conexão — *Maximum Transmission Unit*, o tamanho
máximo de dado que cabe numa única mensagem trocada pela conexão —,
então não há fragmentação a tratar (mesmo documento, PD-CON-04; o
termo "MTU" em si não tem definição em nenhum documento da cascata,
só a citação de PD-CON-04).

### Fronteira de dado do pacote de conteúdo

*Em resumo:* quem monta o conteúdo de uma instância entrega um único
arquivo pro aplicativo; o aplicativo só aceita esse arquivo se ele
bater exatamente com o contrato já fixado.

*Em detalhe técnico:* o contrato está no bloco YAML de
[`concept.md`](concept.md), seção Contrato de dado, gerado em
[`schemas/`](../schemas/) — essa é a única porta de entrada de
conteúdo novo no motor (DA-IMP-01, DA-IMP-02). O aplicativo nunca
escreve esse arquivo, só lê (PD-IMP-03); a ferramenta que um dia vier
a gerar esse arquivo pra quem monta conteúdo fica fora do escopo deste
módulo (mesma premissa já registrada no
[Projeto Arquitetônico](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>)
e no
[Projeto Detalhado](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>),
ambos seção 8).

## Referências

Fontes externas citadas na seção [Interface](#interface), no formato
definido pela norma ABNT NBR 6023 (Informação e documentação —
Referências). Citadas no corpo do documento como (AUTOR, ano).

GOOGLE. **Material Design 3**. [S.l.], [s.d.]. Disponível em:
https://m3.material.io/. Acesso em: 12 ago. 2026. Nota sobre acesso:
o site carrega o conteúdo por JavaScript — a ferramenta de leitura
automatizada usada na elaboração deste documento não conseguiu trazer
o texto completo da página, só confirmar que ela existe e pertence ao
domínio oficial do Google para o Material Design.

INTERNATIONAL ORGANIZATION FOR STANDARDIZATION. **ISO 9241-210:2019 —
Ergonomics of human-system interaction — Part 210: Human-centred
design for interactive systems**. Geneva: ISO, 2019. Disponível em:
https://www.iso.org/standard/77520.html. Acesso em: 12 ago. 2026.
Nota sobre acesso: o acesso automatizado ao domínio iso.org não foi
possível durante a elaboração deste documento (erro do servidor) —
mesma situação já registrada no
[Projeto Detalhado](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>)
para o site da NXP.

NIELSEN, Jakob. **10 Usability Heuristics for User Interface
Design**. Nielsen Norman Group, 24 abr. 1994, revisado em 30 jan.
2024. Disponível em: https://www.nngroup.com/articles/ten-usability-heuristics/.
Acesso em: 12 ago. 2026.

NORMAN, Donald A. **The Design of Everyday Things**: revised and
expanded edition. New York: Basic Books, 2013.

## Controle de versão

<!-- uma linha por versão publicada deste documento, mais antiga no
topo -- nunca reescrita, só acrescentada; toda mudança de conteúdo real
do documento sobe a versão (SemVer) e ganha uma linha nova aqui, junto
com o campo Versão da tabela de cabeçalho, que sempre reflete a
última linha desta tabela. -->

| Versão | Data | Alteração | Origem da alteração |
|---|---|---|---|
| 0.1.0 | 12-08-2026 | Criação inicial: layout do aparelho de jogo (núcleo e interface), do acessório leitor, e das duas fronteiras de dado. | Criação inicial |
| 0.2.0 | 13-08-2026 | Estrutura de módulos e pacotes do projeto Android resolvida (dois módulos Gradle, `core` e `app`), substituindo a pendência registrada na seção "Aparelho de jogo (aplicativo)". | Resolução de [decisions/0003-estrutura-de-modulos-do-aplicativo.md](<../decisions/0003-estrutura-de-modulos-do-aplicativo.md>) |
| 0.3.0 | 14-08-2026 | Acrescentado o desenho interno do pacote `search` (API pública, normalização de texto, comparação inteira e por trecho, abordagem de teste), e a localização do projeto Gradle dentro de `modulos/motor/`. | Resolução de [decisions/0004-desenho-do-algoritmo-de-busca-aproximada.md](<../decisions/0004-desenho-do-algoritmo-de-busca-aproximada.md>), [decisions/0005-abordagem-de-teste-do-nucleo-do-motor.md](<../decisions/0005-abordagem-de-teste-do-nucleo-do-motor.md>) e [decisions/0006-localizacao-do-projeto-gradle-no-repositorio.md](<../decisions/0006-localizacao-do-projeto-gradle-no-repositorio.md>) |
| 0.4.0 | 14-08-2026 | Acrescentado o desenho interno do pacote `hierarchy` (tipos que representam instância, tema e evento, representação de ordem/avulso que o compilador já diferencia, validação de nome único devolvendo lista de violações). | Resolução de [decisions/0007-desenho-do-pacote-hierarchy.md](<../decisions/0007-desenho-do-pacote-hierarchy.md>) |
| 0.5.0 | 14-08-2026 | Validação de `hierarchy` passa a exigir posição sem buraco nem repetição dentro de um grupo "com ordem", não só posição única; ajustado o ponteiro do cálculo de recorte contíguo, agora de responsabilidade de `session`. | Achado [findings.md#2026-08-14-posicao-com-buraco-nao-detectada](<findings.md#2026-08-14-posicao-com-buraco-nao-detectada>), revelado pelo desenho de [decisions/0009-calculo-do-recorte-continuo-de-sessao.md](<../decisions/0009-calculo-do-recorte-continuo-de-sessao.md>) |
| 0.6.0 | 14-08-2026 | Acrescentado o desenho interno do pacote `session` (representação do estado, cálculo de recorte contíguo, persistência da sessão pausada). | Resolução de [decisions/0008-representacao-do-estado-da-sessao.md](<../decisions/0008-representacao-do-estado-da-sessao.md>), [decisions/0009-calculo-do-recorte-continuo-de-sessao.md](<../decisions/0009-calculo-do-recorte-continuo-de-sessao.md>) e [decisions/0010-persistencia-do-estado-de-sessao-pausada.md](<../decisions/0010-persistencia-do-estado-de-sessao-pausada.md>) |
| 0.7.0 | 14-08-2026 | Acrescentadas as transições de estado do pacote `session` (validar tentativa, pular, dica, sugestão de estudo, encadeamento, pausa/retomada) e o formato de serialização (JSON). | Resolução de [decisions/0011-formato-de-serializacao-do-estado-de-sessao.md](<../decisions/0011-formato-de-serializacao-do-estado-de-sessao.md>) |
| 0.8.0 | 14-08-2026 | Acrescentado o esqueleto mínimo do módulo `app` (manifesto, `Application`, `Activity` sem tela) e as versões de plataforma/build que ele usa. | Resolução de [decisions/0012-versoes-de-plataforma-e-build-do-modulo-app.md](<../decisions/0012-versoes-de-plataforma-e-build-do-modulo-app.md>) |
| 0.9.0 | 14-08-2026 | Acrescentado o desenho interno do pacote `content` (nome fixo do manifesto, validação por árvore JSON genérica item a item, regra de fotograma malformado, unicidade de `tag_id` em todo o pacote); removida a menção a `content` como "ainda não desenhado" na seção do pacote `session`. | Resolução de [decisions/0013-desenho-do-pacote-content.md](<../decisions/0013-desenho-do-pacote-content.md>) |
| 0.10.0 | 14-08-2026 | Seção do pacote `content` revisada: regra de aceitação passa a ser tudo ou nada (qualquer violação recusa o pacote inteiro), substituindo a exclusão item a item descrita na versão anterior. | Revisão direta de [decisions/0013-desenho-do-pacote-content.md](<../decisions/0013-desenho-do-pacote-content.md>), antes de dar a tarefa como concluída |
| 0.11.0 | 14-08-2026 | Acrescentado o quarto ponto do desenho de `search` (comportamento com termo vazio). | Resolução de [decisions/0014-busca-aproximada-com-termo-vazio.md](<../decisions/0014-busca-aproximada-com-termo-vazio.md>) |
| 0.12.0 | 14-08-2026 | Acrescentado o desenho interno do pacote `connectivity` (contrato puro em `core`, UUIDs do Nordic UART Service, decodificação de identificador físico, formato do dado transmitido pelo acessório) e a fronteira com o `Service`/`Activity` de `app` que hospedam o código real de Bluetooth e NFC; acrescentado pacote `connectivity` na árvore de `app`. | Resolução de [decisions/0015-fronteira-entre-core-e-app-no-pacote-connectivity.md](<../decisions/0015-fronteira-entre-core-e-app-no-pacote-connectivity.md>) e [decisions/0016-formato-do-identificador-na-notificacao-bluetooth.md](<../decisions/0016-formato-do-identificador-na-notificacao-bluetooth.md>) |
| 0.13.0 | 14-08-2026 | Registrado que a escolha entre os dois caminhos de leitura (NFC direto ou acessório por Bluetooth) é da pessoa, nunca automática do aplicativo — ajustadas as duas citações de DA-LEI-03 em "Núcleo do motor" e na seção `connectivity` que sugeriam o contrário; acrescentada a estratégia de permissão de Bluetooth e NFC (declarações de manifesto, momento do pedido). | Resolução de [decisions/0017-quem-decide-a-tecnologia-de-leitura.md](<../decisions/0017-quem-decide-a-tecnologia-de-leitura.md>) e [decisions/0018-estrategia-de-permissao-de-bluetooth-e-nfc.md](<../decisions/0018-estrategia-de-permissao-de-bluetooth-e-nfc.md>) |
| 0.14.0 | 15-08-2026 | Acrescentada a API do lado `app` do pacote `connectivity` (`PieceReadListener.kt`, `BluetoothPermissions.kt`, `BleAccessoryService.kt`) e a leitura NFC em `MainActivity`; testado por compilação real. | Escrita do lado `app` do pacote `connectivity` |
| 0.15.0 | 15-08-2026 | Acrescentado `ConnectionState` (`core`) e `ConnectionStateListener` (`app`) — o `Service` de Bluetooth passa a avisar quando muda de estado (procurando/conectado/desconectado), não só quando lê uma peça. | Pendência "como a pessoa sabe se está conectado", parte de dado (sem aparência) |
| 0.16.0 | 15-08-2026 | Acrescentado o desenho interno do pacote `report` (geração de CSV e PDF sem biblioteca externa, guarda na pasta pública "Downloads" do aparelho por dois caminhos conforme a versão do Android, atalho de compartilhar na tela de resultado); acrescentado pacote `report` na árvore de `app`; ajustado o ponteiro na seção do pacote `session` que citava `report` como "ainda não desenhado". | Resolução de [decisions/0019-mecanismo-de-geracao-guarda-e-compartilhamento-do-relatorio.md](<../decisions/0019-mecanismo-de-geracao-guarda-e-compartilhamento-do-relatorio.md>) |
| 0.17.0 | 15-08-2026 | Acrescentada a seção "Ligação com o núcleo do motor" (ViewModel que guarda o estado da sessão, alimentado por função direta a partir de `MainActivity`/`BleAccessoryService`, nunca por referência à tela ou ao `Service`); ajustado o parágrafo do pacote `connectivity` que apontava esse consumo como pendência. | Resolução de [decisions/0020-ligacao-entre-leitura-de-peca-e-a-tela.md](<../decisions/0020-ligacao-entre-leitura-de-peca-e-a-tela.md>) |
| 0.18.0 | 15-08-2026 | Acrescentado o desenho interno do pacote `summary` (mensagem de pulo como dado organizado, síntese sem pulo concatenando `summary_fragment`) e o pacote `summary` na árvore de `core`; ajustado o parágrafo do pacote `session` que citava a montagem de texto como responsabilidade indefinida de `content`. | Resolução de [decisions/0021-quem-monta-o-texto-de-resumo-e-sintese.md](<../decisions/0021-quem-monta-o-texto-de-resumo-e-sintese.md>) |
| 0.19.0 | 15-08-2026 | Seção do pacote `session` revisada: `SessionEvent` ganha `timestamp` em toda variante e dois tipos novos (`StudySuggestionShown`, `WentIdle`, ao lado do `Paused` já existente); API pública atualizada com `showStudySuggestion` e `goIdle`. | Nota de acompanhamento em [decisions/0008](<../decisions/0008-representacao-do-estado-da-sessao.md>), achado [findings.md#2026-08-15-registro-de-sessao-incompleto-frente-a-ei-reg-01](<findings.md#2026-08-15-registro-de-sessao-incompleto-frente-a-ei-reg-01>) |
| 0.20.0 | 15-08-2026 | Seção do pacote `summary` ganha a API pública (`buildSkipMessage`, `buildChainSkipSynthesis`, `buildContinuousSynthesis`), que faltava. | Escrita do código-fonte do pacote `summary` |
| 0.21.0 | 15-08-2026 | Seção do pacote `report` reescrita: dividido entre `core/report/` (dado puro) e `app/report/` (desenho do PDF, escrita no aparelho, atalho de compartilhar), corrigindo a afirmação de que o pacote inteiro ficaria sem depender de Android. | Nota de acompanhamento em [decisions/0019](<../decisions/0019-mecanismo-de-geracao-guarda-e-compartilhamento-do-relatorio.md>), achado [findings.md#2026-08-15-mecanismo-de-pdf-incompativel-com-core](<findings.md#2026-08-15-mecanismo-de-pdf-incompativel-com-core>) |
| 0.22.0 | 15-08-2026 | Acrescentada `referenceImage` na API do pacote `session` (EI-SES-04); seção "Ligação com o núcleo do motor" reescrita com a API real de `app/ui/SessionViewModel.kt` e `SessionUiState.kt`, substituindo a descrição abstrata do mecanismo; `onExitConfirmed` já apaga o estado retomável da sessão; registrados os dois pontos que ainda faltam escrever (chamar a geração do relatório de saída a partir da tela de resultado, gatilho de ociosidade). | Resolução de [decisions/0022-conteudo-do-estado-exposto-pelo-viewmodel.md](<../decisions/0022-conteudo-do-estado-exposto-pelo-viewmodel.md>); testado por compilação real (`:app:assembleDebug`, `:core:test`) |
| 0.23.0 | 16-08-2026 | `onExitConfirmed` passa a exigir a função de escrita do relatório (`writeReport`) como parâmetro, chamada com o conteúdo já montado por `core/report` antes de apagar o estado retomável — remove o ponto pendente sobre gerar o relatório de saída, que não dependia mais da tela de resultado existir. | Resolução de [decisions/0023-geracao-do-relatorio-de-saida-antes-de-apagar-a-sessao.md](<../decisions/0023-geracao-do-relatorio-de-saida-antes-de-apagar-a-sessao.md>) |
| 0.24.0 | 16-08-2026 | Menção ao gatilho de ociosidade (EI-PAU-06), na seção "Ligação com o núcleo do motor", simplificada pra um ponteiro só com link — repetia detalhe que já mora em `tasks.md`, sem nem linkar pra lá, inconsistente com o padrão usado cinco linhas acima no mesmo parágrafo. | Correção direta, durante a revisão final da tarefa do relatório de saída |
| 0.25.0 | 16-08-2026 | Gatilho de ociosidade (EI-PAU-06) escrito: seção "Ligação com o núcleo do motor" descreve o relógio por corrotina (`viewModelScope`), o cancelamento em `onExitConfirmed`, e a gravação em disco do estado ao vencer o prazo — substitui a menção a essa pendência. | Resolução de [decisions/0024-mecanismo-do-gatilho-de-ociosidade.md](<../decisions/0024-mecanismo-do-gatilho-de-ociosidade.md>) |
| 0.26.0 | 16-08-2026 | Três pontos que citavam "testado só por compilação real"/pendência atualizados: pacote `connectivity`/`app` (Bluetooth e NFC), pacote `report`/`app` (PDF e escrita de arquivo) e `SessionViewModel` — cada um agora aponta pra ferramenta de teste decidida. | Resolução de [decisions/0025-ferramenta-de-teste-do-modulo-app.md](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>) |
| 0.27.0 | 16-08-2026 | Precisada a exposição do `PieceReadListener` por `MainActivity`: nome e tipo exatos da propriedade (`pieceReadListener: PieceReadListener?`), que antes só estava descrita em prosa solta, sem o nível de precisão que o resto do documento usa pra API pública. | Confirmado ao escrever e rodar de verdade o teste de `MainActivity.kt` |
| 0.28.0 | 17-08-2026 | Precisada a exposição dos escutadores por `BleAccessoryService`: `setPieceReadListener`/`setConnectionStateListener` são métodos públicos direto na instância, mesmo padrão do exemplo de referência oficial do Android — antes só descritos em prosa solta ("avisa o PieceReadListener"), sem dizer como um escutador chega até ali de fora. | Confirmado ao escrever e rodar de verdade o teste de `BleAccessoryService.kt` |
| 0.29.0 | 17-08-2026 | Ferramenta de teste do lado `app` do pacote `report` separada por arquivo: `ReportPdfRenderer.kt` e o caminho antigo de `ReportFileWriter.kt` exigem teste instrumentado; o caminho novo de `ReportFileWriter.kt` e `ReportShareIntent.kt` usam Robolectric — antes os três apareciam juntos como "Robolectric + JUnit 4", impreciso desde a resolução de decisions/0025. | Nota de acompanhamento em [decisions/0025](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>) |
| 0.30.0 | 18-08-2026 | Forma exata dos campos de `SessionState`, `SessionEvent`, dos tipos de `content` (`Frame`, `ContentEvent`, `ContentTheme`, `ContentInstance`) e do construtor de `SessionViewModel` acrescentada às seções dos pacotes `session`, `content` e "Ligação com o núcleo do motor" — antes só o nome dos tipos estava registrado, nunca os campos. | Resolução de [decisions/0026](<../decisions/0026-forma-de-sessionstate-tipos-de-content-e-construtor-do-viewmodel.md>) |
| 0.31.0 | 18-08-2026 | Seção do pacote `session` corrigida: `SessionState` carrega `expectedEventName`, não `sessionEvents`/`currentEventIndex` — corrige uma duplicação de dado já registrada em `SessionConfiguration.eventNames`. Seção "Ligação com o núcleo do motor" corrigida com os nomes reais do construtor (`instance`, `pausedStateFile`, `now`). | Resolução de [decisions/0027](<../decisions/0027-sessionstate-referencia-o-evento-atual-pelo-nome.md>); achado ao rodar o teste de `SessionViewModel.kt` contra o código real |
| 0.32.0 | 18-08-2026 | Acrescentado o mecanismo que combina o recorte de temas com o recorte de eventos de cada tema numa sessão que atravessa mais de um tema (`sessionEventNames`, `SessionScope.kt`) — antes só o recorte de um nível só estava documentado. | Resolução de [decisions/0028](<../decisions/0028-combinacao-do-recorte-de-temas-e-eventos-numa-sessao.md>) |
| 0.33.0 | 18-08-2026 | Seção "Interface" ganha ponteiro pra ADR: "não vira módulo separado" passa a apontar pra [decisions/0029](<../decisions/0029-aparencia-visual-das-telas-mora-no-motor.md>), no lugar do ponteiro solto pra `tasks.md`. | Resolução de [decisions/0029](<../decisions/0029-aparencia-visual-das-telas-mora-no-motor.md>) |
| 0.34.0 | 22-08-2026 | Seção "Interface" precisada: dentro do passo 2 (wireframe), o padrão de navegação entre instância, tema e evento (expansão em acordeão, igual em celular e tablet) já está decidido, substituindo a afirmação de que nenhuma das quatro etapas tinha sido executada. | Resolução de [decisions/0030](<../decisions/0030-padrao-de-navegacao-hierarquica-de-conteudo.md>) |
| 0.35.0 | 22-08-2026 | Seção "Interface" registra que "Ponto de início" e "Configuração da sessão" já são a mesma tela — a Especificação (`EI-NAV-05`) já diz isso direto ("a tela de início... todos são decididos nessa mesma tela, no mesmo momento"). | Leitura direta da Especificação, ao revisar o padrão de navegação de decisions/0030 |
| 0.36.0 | 22-08-2026 | Seção "Interface" registra que o botão de pausar já não precisa de confirmação nenhuma (`EI-PAU-03` só exige isso pra sair) — falta só o método novo em `SessionViewModel.kt`, não desenho. | Leitura direta da Especificação e do Documento de Conceito, seção 12 |
| 0.37.0 | 22-08-2026 | Seção "Interface" ganha a tecnologia de renderização decidida (Jetpack Compose), separada da aparência visual em si, que continua pendente. | Resolução de [decisions/0031](<../decisions/0031-jetpack-compose-como-ferramenta-de-desenho-de-tela.md>) |
| 0.38.0 | 22-08-2026 | Corrigido: a seção "Layout" tratava o agrupamento das 17 entradas de tela em telas físicas como inteiramente pendente — 10 delas (variações de conteúdo dentro da sessão em jogo) já têm esse agrupamento fechado desde [decisions/0022](<../decisions/0022-conteudo-do-estado-exposto-pelo-viewmodel.md>); só as outras 7 seguem sem essa decisão. | Achado ao revisar a pendência de desenho visual por completo, na mesma sessão de [decisions/0030](<../decisions/0030-padrao-de-navegacao-hierarquica-de-conteudo.md>) |
| 0.40.0 | 29-08-2026 | Seção "Ligação com o núcleo do motor" corrigida: o gatilho exato na tela (toque livre ou botão nomeado, por situação) deixa de estar descrito como pendente — já está decidido. | Resolução de [decisions/0032](<../decisions/0032-gatilho-de-toque-entre-estados-do-sessionscreen.md>) |
| 0.41.0 | 30-08-2026 | Seção "Interface" ganha o formato de aparelho decidido (celular primeiro; tablet só com leiaute diferente onde há necessidade real reconhecida), dentro do passo 2 (wireframe) do método. | Resolução de [decisions/0033](<../decisions/0033-formato-de-aparelho-leiaute-responsivo.md>) |
| 0.42.0 | 30-08-2026 | Seção "Interface" ganha o mecanismo de carregamento aos poucos do acordeão de navegação (`LazyColumn` única, achatada), dentro do passo 2 (wireframe) do método. | Resolução de [decisions/0034](<../decisions/0034-mecanismo-de-carregamento-preguicoso-do-acordeao-de-navegacao.md>) |
| 0.43.0 | 30-08-2026 | Seção "Interface" registra que o passo 2 (wireframe) do método está completo — o esqueleto das 16 entradas de tela restantes, mais o indicador de conexão do acessório e o botão de pausar, agora mora em [wireframe.md](../design/wireframe.md). | Criação de [wireframe.md](../design/wireframe.md) |
| 0.44.0 | 30-08-2026 | Link pra `wireframe.md` corrigido — arquivo movido de `docs/` pra uma pasta nova, `design/`, fora do conjunto fixo de documentos do molde do módulo. | Reorganização de pasta do módulo |
| 0.45.0 | 30-08-2026 | Seção "Interface" corrigida: três trechos desatualizados removidos — a aparência visual não estava mais "sem decisão" desde [decisions/0035](<../decisions/0035-sistema-visual-cor-tipografia-forma-contraste.md>); o indicador de conexão Bluetooth em "Aguardando tentativa" já tem posição fechada em `wireframe.md`; e a frase "nenhuma das quatro etapas foi concluída" já não valia (as três primeiras estavam prontas, só a quarta — protótipo navegável — seguia pendente). | Auditoria de leitura completa antes da tarefa do protótipo navegável |
| 0.46.0 | 01-09-2026 | Seção "Interface" ganha a ferramenta de teste das telas em Compose (Robolectric, teste local, `createComposeRule()`) — lacuna encontrada ao começar a escrever o código real das telas: nenhum documento decidia isso ainda. | Resolução de [decisions/0037](<../decisions/0037-ferramenta-de-teste-das-telas-compose.md>) |
| 0.47.0 | 01-09-2026 | Seção "Esqueleto mínimo e versões de build" corrigida. | Ligação provisória da tela de jogo à `MainActivity` |
| 0.48.0 | 01-09-2026 | Acrescentada a seção "Ponto de entrada real (MotorApp)" (verificação de sessão pausada ao abrir, EI-NAV-01/EI-NAV-02, encadeamento real das sete telas de navegação com a tela de jogo, duas limitações explícitas registradas); acrescentado `EI-NAV` à convenção de códigos do documento. | Resolução de [decisions/0040-mecanismo-de-navegacao-entre-telas-do-motor.md](<../decisions/0040-mecanismo-de-navegacao-entre-telas-do-motor.md>) |
| 0.49.0 | 01-09-2026 | Seção "Esqueleto mínimo e versões de build" atualizada com o tema `NoActionBar` e o novo ponto de entrada real de `MainActivity.kt`. | Achado [pitfalls.md#2026-09-01-sem-tema-xml-noactionbar-a-barra-nativa-cobre-o-compose](<pitfalls.md#2026-09-01-sem-tema-xml-noactionbar-a-barra-nativa-cobre-o-compose>) |
| 0.50.0 | 02-09-2026 | Seção "Ponto de entrada real (MotorApp)" corrigida: encadeamento de pausar (leva à Sessão pausada, não à Navegação) e de sair confirmado (leva ao Resultado, não à Navegação) conferido contra o protótipo navegável; conteúdo de exemplo deixa de morar em `src/main/`, passa a vir de `src/debug/`/`src/release/`. Árvore da seção "Esqueleto mínimo e versões de build" ganha as duas pastas novas. | Resolução de [decisions/0042](<../decisions/0042-conteudo-de-teste-visual-isolado-por-tipo-de-build.md>) |
| 0.51.0 | 02-09-2026 | Seção "Ponto de entrada real (MotorApp)" ganha terceira limitação explícita: `isTabletLayout` fixo em `false`, nunca calculado a partir de `WindowSizeClass`. | Achado na revisão de PR (revisor-valores-fixos) |
| 0.52.0 | 02-09-2026 | Seção "Ponto de entrada real (MotorApp)" corrigida: `isTabletLayout` deixa de ser limitação — `MotorApp()` já calcula o valor real via `WindowSizeClass`, voltando a duas limitações explícitas. | Resolução de [decisions/0043](<../decisions/0043-mecanismo-de-classificacao-de-tamanho-de-janela.md>) |
| 0.53.0 | 03-09-2026 | Seção "Ponto de entrada real (MotorApp)" ganha terceira limitação explícita: `SessionViewModel` nunca é instanciado dentro de `MotorApp()` — interação de jogo e resultado exibido são demonstração, não a lógica real da sessão. | Achado na revisão de PR (revisor-testes, revisor-visao-de-conjunto) |
| 0.54.0 | 03-09-2026 | Ligado o trecho do pacote `content` sobre reimportação de instância já existente à lacuna equivalente já registrada em "Ponto de entrada real (MotorApp)" e em `tasks.md` — mesmo assunto, três lugares, sem se referenciar antes. Tabela de encadeamento ganha nota explícita: o rótulo "continuar (fim de sessão)" descreve o comportamento de hoje (demonstração), não uma regra fixa. | Achados na revisão de PR (revisor-referencias-cruzadas, revisor-visao-de-conjunto) |
| 0.55.0 | 03-09-2026 | Pacote `connectivity` ganha o tipo `Radio` (core) e o mecanismo de aviso de rádio desligado: `RadioStateListener`, checagem de `isEnabled` e receptor de notificação de sistema em `MainActivity` (NFC) e `BleAccessoryService` (Bluetooth). | Resolução de [decisions/0044](<../decisions/0044-deteccao-de-nfc-bluetooth-desligado-no-aparelho.md>) |
| 0.56.0 | 07-09-2026 | Seção "Ponto de entrada real (MotorApp)" ganha o gatilho real de `AppScreen.ImportContent` e `AppScreen.Consent` no encadeamento (tabela revisada); a limitação "Consentimento e Importar conteúdo não têm gatilho real ainda" é removida, restando duas. | Resolução de [decisions/0045](<../decisions/0045-gatilho-de-consentimento-e-importar-conteudo.md>) |
| 0.57.0 | 12-12-2026 | Licença sai da tabela de cabeçalho e passa a ser um rodapé, gerado pela peça `rodape` da prateleira. | Adoção da peça `rodape` da prateleira |
| 0.58.0 | 14-12-2026 | Pacote `content` ganha `ContentPackageStorage.kt` (guarda, lista e substitui pacotes importados); `AppScreen.ImportContent` passa a chamar de verdade o seletor de arquivo e essa guarda. Seção "Ponto de entrada real (MotorApp)" reescrita: duas das três limitações (Navegação sem lógica real, `SessionViewModel` nunca instanciado) corrigidas para não apontar mais pra "onde guardar o conteúdo" como causa raiz; terceira limitação nova (retomar sessão pausada) aponta pra achado novo em `findings.md`. | Resolução de [decisions/0046-armazenamento-do-conteudo-importado.md](<../decisions/0046-armazenamento-do-conteudo-importado.md>) |
| 0.59.0 | 15-12-2026 | Seção do pacote `content` ganha o campo novo `collectionPurpose` em `ContentInstance` e a função `retentionPeriodText`, ao lado de `ContentPackageStorage.kt` (decisions/0046). Seção "Ponto de entrada real (MotorApp)" ganha quarta limitação explícita: `AppScreen.Consent` ainda mostra texto fixo, não a finalidade e o prazo reais — mesma causa raiz da limitação de `SessionViewModel` (Navegação sem lógica real). | Resolução de [decisions/0047](<../decisions/0047-consentimento-informa-finalidade-e-prazo-real.md>), reconciliada com [decisions/0046](<../decisions/0046-armazenamento-do-conteudo-importado.md>) ao mesclar `develop` |
| 0.60.0 | 15-12-2026 | Seção "Ponto de entrada real (MotorApp)" perde a primeira das quatro limitações (Navegação sem lógica real) — resolvida; `entries` passa a vir de `listStoredContentInstances`/`navigationEntriesFrom`, nunca mais de `conteudoInicialDeNavegacao()` (removida de `ConteudoInicial.kt`, debug e release); tabela de encadeamento ganha `navigationSelectionFor`/`NavigationSelection`: tocar numa entrada-folha resolve a instância/tema/evento reais antes de trocar pra `AppScreen.Configuration`. Limitações restantes (`SessionViewModel`, `AppScreen.Consent`) passam a apontar só pro nome da pendência em `tasks.md`, sem repetir a causa raiz já detalhada lá. Corrigida também a descrição do conteúdo de exemplo das cinco funções restantes de `ConteudoInicial.kt`, que ainda citava "dois temas" (característica do exemplo de Navegação removido). | Resolução de [decisions/0048](<../decisions/0048-conversao-da-hierarquia-em-entradas-de-navegacao.md>) |
| 0.61.0 | 16-12-2026 | Seção "Ponto de entrada real (MotorApp)" perde a limitação de `SessionViewModel` nunca instanciado — resolvida, com `SessionConfigurationBuilder.kt` descrito. Tabela de encadeamento e o parágrafo seguinte corrigidos: `MotorApp()` já distingue `hasNextEvent` (campo já decidido em decisions/0022, só não lido até agora) em vez de sempre ir ao Resultado. Seção "Ligação com o núcleo do motor" passa a citar `onContinueRequested` entre os métodos já ligados de verdade. | Resolução de [decisions/0049](<../decisions/0049-unidade-do-campo-tempo-de-ociosidade.md>) |
| 0.62.0 | 16-12-2026 | Seção "Interface" ganha ponteiro pra ADR nova. | Resolução de [decisions/0050](<../decisions/0050-acesso-a-imagem-real-pela-tela-de-jogo.md>) |
| 0.63.0 | 16-12-2026 | Seção "Interface" precisa a exceção do teste do estado Referência (confere o pixel decodificado, não aparência visual) e aponta pro mecanismo desse teste em `pitfalls.md`. | Resolução de [decisions/0050](<../decisions/0050-acesso-a-imagem-real-pela-tela-de-jogo.md>) |
| 0.64.0 | 17-12-2026 | Seção "Ponto de entrada real (MotorApp)" perde a limitação de `AppScreen.Consent` com texto fixo — resolvida: a tela passa a carregar a `ContentInstance` real, com o mecanismo exato apontado pra ADR nova. | Resolução de [decisions/0051](<../decisions/0051-consentimento-recebe-a-instancia-real-via-appscreen.md>) |
| 0.65.0 | 18-12-2026 | Três seções ("Pacote `connectivity`", "Ligação com o núcleo do motor", "Ponto de entrada real (MotorApp)") ganham ponteiro pra ADR nova. | Resolução de [decisions/0052](<../decisions/0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md>) |
| 0.66.0 | 18-12-2026 | Seção "Ponto de entrada real (MotorApp)" ganha parágrafo novo: terceiro parâmetro de `MotorApp()` (`shouldShowBluetoothPermissionRationale`), ordem de checagem de permissão antes de ativar a sessão, explicação mostrada numa camada própria dentro do `Box` de `SessionGameScreen`, visível independente de qual `SessionScreen` está em tela (nunca amarrada a um estado específico como `AwaitingAttempt`, já que o pedido acontece antes de a tela chegar lá). | Resolução de [decisions/0053](<../decisions/0053-mecanismo-de-pedido-de-permissao-de-bluetooth.md>) |
| 0.67.0 | 20-12-2026 | Seção do pacote `report` corrigida: a chamada ao código de exportar/compartilhar segue pendente, mas o gatilho deixa de ser automático. Tabela de encadeamento de "Ponto de entrada real (MotorApp)" ganha a condição nova no "Voltar à navegação" da tela de Resultado. | Resolução de [decisions/0054](<../decisions/0054-exportar-relatorio-somente-sob-pedido-da-pessoa.md>) |
| 0.68.0 | 20-12-2026 | Seção "Ponto de entrada real (MotorApp)" ganha o ponteiro pro mecanismo real de exportar/compartilhar, substituindo a pendência registrada na linha anterior; API pública do pacote `report` (`core/report/Report.kt`) ganha `ReportFormat`, que faltava na listagem. | Implementação de [decisions/0054](<../decisions/0054-exportar-relatorio-somente-sob-pedido-da-pessoa.md>) |
| 0.69.0 | 21-12-2026 | Pacote `report` ganha `PendingReport` (core) e `PendingReportFile` (app) — cópia automática e escondida do relatório mais recente, na área privada do aplicativo. Seção "Ponto de entrada real (MotorApp)" estendida: abertura do app passa a checar também um relatório pendente, depois da checagem de sessão pausada, abrindo direto em `AppScreen.Result` quando existir; tabela de encadeamento ganha as duas chamadas a `deletePendingReport`. | Resolução de [decisions/0055-copia-automatica-escondida-do-relatorio-mais-recente.md](<../decisions/0055-copia-automatica-escondida-do-relatorio-mais-recente.md>) |
| 0.70.0 | 22-12-2026 | Pacote `report`: `PendingReport` guarda o registro da sessão (instância, configuração, acontecimentos) em vez do texto pronto, gravado e lido pelo mesmo código da sessão pausada; `SessionConfiguration`/`EventConfiguration` ganham `@Serializable`; acrescentadas três funções de contagem pra tela de Resultado; `ReportFileWriter.kt` descrito avisando arquivo escrito só depois de escrever; a introdução da API do lado `core` ganha `SessionConfigurationBuilder.kt` como quem monta a configuração da sessão; parágrafo da cópia escondida reduzido a ponteiro pra "Ponto de entrada real (MotorApp)". "Ligação com o núcleo do motor": `onExitConfirmed` entrega o registro em vez do texto pronto, e `SessionViewModel` deixa de contar e de montar texto de relatório. "Ponto de entrada real (MotorApp)": o resumo da seção ganha a reabertura do Resultado guardado; `AppScreen.Result` ganha o registro, gravado como cópia escondida antes de o estado retomável ser apagado, e fica sem ele quando não existe `SessionViewModel` reconstruído; a tabela de encadeamento ganha a linha de exportar/compartilhar e muda quando a cópia é apagada; a limitação de retomar sessão pausada deixa de dizer que a `SessionConfiguration` nunca é gravada. | Resolução de [decisions/0056](<../decisions/0056-copia-escondida-guarda-o-registro-da-sessao.md>) |
| 0.71.0 | 27-12-2026 | Seção "Ligação com o núcleo do motor" ganha o tratamento da peça lida com a referência à mostra — vira tentativa pelo mesmo caminho de "aguardando tentativa", recomeça o relógio de ociosidade, nenhuma das duas situações avança por toque —, com ponteiro pra pendência da peça lida com outra situação da tela de jogo à mostra. Seção "Ponto de entrada real (MotorApp)" ganha a segunda limitação explícita: sem a permissão de Bluetooth, a leitura por NFC também não chega na sessão. | Resolução da pendência "Fazer a peça lida com a referência à mostra contar como tentativa" — ver [analysis.md](<analysis.md#2026-12-27-peca-lida-com-a-referencia-a-mostra-pesquisa-so-em-documento>) |
| 0.72.0 | 28-12-2026 | Seção "Pacote `connectivity`": as quatro funções de ligação de `MainActivity` ganham nome e o que cada uma faz, uma por leitura — o vínculo com o `BleAccessoryService` passa a acontecer na ativação do acessório por Bluetooth; a ferramenta de teste ganha a conferência da entrega dessas funções com a `MainActivity` de verdade (decisions/0058). Seção "Ligação com o núcleo do motor": a lista das interfaces que `SessionViewModel` implementa ganha `RadioStateListener` (decisions/0044). Seção "Ponto de entrada real (MotorApp)": `MotorApp()` passa a ter dois pares de parâmetros, um por leitura — NFC ligado assim que a sessão existe, acessório por Bluetooth só com a permissão concedida —, e a checagem de permissão passa a valer só pro par do acessório, a mesma antes do pedido e no retorno dele; `activeSession` deixa de existir em toda saída da sessão (saída confirmada, fim sem próximo evento, "Sair da sessão" na Sessão pausada), desfazendo as duas ligações; a frase que abre a lista de limitações deixa de citar as duas já resolvidas antes (`SessionViewModel` nunca instanciado dentro de `MotorApp()`, `AppScreen.Consent` com texto fixo); a limitação sobre o NFC sem a permissão de Bluetooth sai da lista, e entra outra: com a sessão pausada, a peça lida continua chegando à sessão; a ferramenta de teste de `MotorApp()` passa a ser a tela de fundo genérica aberta ao teste (decisions/0058). | Resolução e implementação de [decisions/0057](<../decisions/0057-ligacao-do-nfc-separada-da-ligacao-do-bluetooth.md>); resolução de [decisions/0058](<../decisions/0058-tela-de-fundo-dos-testes-de-motorapp-e-da-mainactivity.md>) |
| 0.73.0 | 28-12-2026 | Seção "Ligação com o núcleo do motor": com a sessão pausada, pelo botão ou pela ociosidade, a peça lida é ignorada; método novo `onResumeRequested`, que tira a sessão da pausa e recomeça o relógio de ociosidade; o relógio conta só com a sessão em curso, recomeçando também a cada retomada; `SessionUiState` ganha o campo `paused`. Seção "Ponto de entrada real (MotorApp)": a tabela de encadeamento passa a levar à Sessão pausada pelos dois gatilhos (botão de pausar e ociosidade vencida), com "Retomar" chamando `onResumeRequested`; pausar não desfaz as ligações de leitura; a limitação "com a sessão pausada, a peça lida continua chegando à sessão" sai da lista, que fica com uma limitação só; registrado que o protótipo navegável, contra o qual a tabela foi conferida, só tem o caminho do botão de pausar. | Resolução de [decisions/0059](<../decisions/0059-sessao-pausada-ignora-a-peca-lida.md>) e de [decisions/0060](<../decisions/0060-ociosidade-leva-a-tela-de-sessao-pausada.md>) |
| 0.74.0 | 30-12-2026 | As três menções às funções de montar o teste de tela ("Pacote `connectivity`", "Interface", "Ponto de entrada real (MotorApp)") passam a citar a versão v2 da ferramenta de teste do Compose. | Resolução de [decisions/0061](<../decisions/0061-testes-de-tela-pela-versao-v2-da-ferramenta-de-teste.md>) |

Licença: Todos os direitos reservados — ver [LICENSE](../../../LICENSE).
