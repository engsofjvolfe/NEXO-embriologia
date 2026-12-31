# Analysis — Motor

<!-- module-doc-type: analysis -->

| Campo | Valor |
|---|---|
| Módulo | Motor |
| Documento | Analysis |
| Versão | 0.43.0 |
| Data | 30-12-2026 |

> Registro datado de como uma investigação foi feita neste módulo — o
> que foi lido, o que foi checado, o raciocínio seguido. Acontece junto
> com `findings.md`, não numa etapa depois — é o relato de como se
> chegou a cada achado. É o único lugar onde narrativa de processo é
> esperada; por existir aqui, `concept.md` nunca precisa carregar esse
> tipo de conteúdo. Cada entrada é datada e não é reescrita depois — uma
> investigação nova ganha entrada nova.
>
> Cada entrada segue [a regra de escrita geral](../../README.md#como-escrever):
> âncora explícita, campo `Levou a` com link pro achado gerado (ou
> `ainda sem conclusão`), resumo simples, depois detalhe técnico.

Convenção dos códigos citados aqui:
- `RF-DIC` — [`2 - requisitos-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/2 - requisitos-conceito-geral.md>), seção 6.8.
- `RF-PAU` — [`2 - requisitos-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/2 - requisitos-conceito-geral.md>), seção 6.12.
- `RF-REG` — [`2 - requisitos-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/2 - requisitos-conceito-geral.md>), seção 6.13.
- `RF-CFG` — [`2 - requisitos-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/2 - requisitos-conceito-geral.md>), seção 6.14.
- `RNF-MOD` — [`2 - requisitos-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/2 - requisitos-conceito-geral.md>), seção 7.
- `EI-INT` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.3.
- `EI-VAL` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.4.
- `EI-ERR` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.5.
- `EI-PUL` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.6.
- `EI-DIC` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.8.
- `EI-SES` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seções 6.9 e 6.10.
- `EI-ENC` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.11.
- `EI-PAU` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.12.
- `EI-REG` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.13.
- `EI-NAV` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.15.
- `DA-ARM` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.3.
- `DA-RET` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.6.
- `DA-REG` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.7.
- `DA-NAV` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.8.
- `PD-LEI` — [`5 - projeto-detalhado.md`](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>), seção 6.1.
- `PD-IMP` — [`5 - projeto-detalhado.md`](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>), seção 6.3.
- `PD-NAV` — [`5 - projeto-detalhado.md`](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>), seção 6.4.

## Índice
- [Investigações](#investigacoes)
- [Controle de versão](#controle-de-versão)

## Investigações

### <a id="2026-08-14-esqueleto-minimo-do-modulo-app"></a>2026-08-14 — Esqueleto mínimo do módulo `app`

**Levou a:** [decisions/0012-versoes-de-plataforma-e-build-do-modulo-app.md](<../decisions/0012-versoes-de-plataforma-e-build-do-modulo-app.md>),
[pitfalls.md#2026-08-14-agp-9-nao-aceita-mais-plugin-kotlin-android](<pitfalls.md#2026-08-14-agp-9-nao-aceita-mais-plugin-kotlin-android>),
[pitfalls.md#2026-08-14-kotlin-embutido-do-agp-exige-versao-igual-no-core](<pitfalls.md#2026-08-14-kotlin-embutido-do-agp-exige-versao-igual-no-core>)

*Resumo simples:* o esqueleto do módulo `app` (manifesto,
`Application`, `Activity` sem tela) foi escrito, compilado e aberto de
verdade num emulador Android — não só "deveria funcionar". Duas
versões de ferramenta de build precisaram ser ajustadas no caminho
(ver `pitfalls.md`).

*Detalhe técnico:*
- SDK de linha de comando do Android instalado (`cmdline-tools`,
  `platform-tools`, plataforma 36, `build-tools` 36.0.0, `emulator`,
  imagem de sistema `system-images;android-34;google_apis;x86_64`),
  licenças aceitas, AVD `nexo_motor_test` criado (perfil Pixel 6) —
  pré-requisito de ambiente pra qualquer um dos passos abaixo.
- Pesquisa direta em fontes oficiais (developer.android.com, acesso em
  14 ago. 2026) pra decidir `minSdk`, `compileSdk`/`targetSdk` e a
  versão do Android Gradle Plugin — detalhe completo e alternativas
  descartadas em
  [decisions/0012](<../decisions/0012-versoes-de-plataforma-e-build-do-modulo-app.md>).
- Duas tentativas de build falharam antes de compilar de verdade,
  ambas por comportamento de ferramenta não documentado em nenhum
  lugar do projeto até agora: o plugin `org.jetbrains.kotlin.android`
  não é mais aceito a partir do AGP 9 (suporte a Kotlin embutido), e o
  Kotlin embutido no AGP 9.3.0 não lê código compilado com uma versão
  de Kotlin mais nova que a que ele mesmo traz — obrigou a descer a
  versão de Kotlin do `core` de 2.4.10 pra 2.2.10. As duas ficaram
  registradas em `pitfalls.md`, não só corrigidas em silêncio.
- Depois da correção: `gradlew :core:test` (suíte já existente do
  `core`, três pacotes) rodada de novo, sem quebra — confirma que
  baixar a versão do Kotlin não mudou nenhum comportamento.
  `gradlew :app:assembleDebug` compilou com sucesso.
- Teste ao vivo: `gradlew :app:installDebug` instalou o APK de debug
  no emulador; `adb shell am start -n org.nexo.motor.app/.MainActivity`
  abriu a tela; `adb shell dumpsys activity activities` confirmou
  `topResumedActivity=...org.nexo.motor.app/.MainActivity` (em
  primeiro plano) e o processo rodando (`adb shell pidof
  org.nexo.motor.app`); `adb logcat` do processo sem nenhum erro ou
  encerramento inesperado, só avisos de desempenho normais de emulador
  com renderização por software (SwiftShader).

### <a id="2026-08-14-revisao-de-cobertura-de-teste-dos-pacotes-core"></a>2026-08-14 — Revisão de cobertura de teste dos pacotes `search`, `hierarchy`, `session` e `content`

**Levou a:** ainda sem conclusão

*Resumo simples:* checagem de cada teste automatizado já existente
nesses quatro pacotes contra a cascata de documentação (não contra o
código de implementação, nunca aberto durante esta investigação), pra
responder se o teste prova mesmo a regra documentada ou só espelha o
que o código já fazia. A maioria dos testes já cita, no próprio nome,
o requisito que prova, e a asserção bate com o texto do documento —
nenhum sinal de teste ajustado ao resultado do código. Cinco pontos
específicos, documentados mas sem nenhum teste provando-os, foram
encontrados e fechados com teste novo.

*Detalhe técnico:*
- Leitura completa, antes de abrir qualquer teste: os cinco documentos
  da cascata aprovada (1 a 5), as ADRs 0004, 0005, 0007 a 0011 e 0013,
  `findings.md`, `pitfalls.md` e `architecture.md` — pra ter, de forma
  independente do código, o que cada pacote deveria fazer antes de ler
  o que cada teste afirma.
- Método: comparar só o nome e o corpo de cada teste com a regra
  documentada correspondente — nunca abrir `core/src/main/` durante a
  checagem, pra não correr o risco de confirmar que o teste bate com o
  que o código já faz, em vez de checar se bate com o que o código
  deveria fazer.
- Cinco lacunas encontradas, cada uma com requisito ou decisão já
  documentada mas nenhum teste cobrindo:
  1. `search`: nenhum teste provava que um item com distância acima do
     limiar (PD-NAV-02) fica de fora do resultado — só a função do
     limiar em si era testada isoladamente.
  2. `session`: `useHint`, listada em
     [architecture.md](<architecture.md#pacote-session--desenho-interno>)
     como parte da API pública de `SessionTransitions.kt`, nunca era
     chamada por nenhum teste.
  3. `session`: `deleteSessionState`, também listada em
     `architecture.md`, ligada a "sair apaga o progresso retomável"
     (EI-PAU-03), nunca era chamada por nenhum teste.
  4. `content`: a "varredura completa, não fail-fast" (decisão 3 da
     [ADR 0013](<../decisions/0013-desenho-do-pacote-content.md>)) nunca
     era comprovada com duas violações independentes ocorrendo juntas
     na mesma importação — todo teste existente provocava só um
     problema de cada vez.
  5. `session`: um teste já existente, citando EI-VAL-03 ("origem da
     peça não é considerada"), na verdade não podia provar isso —
     `recordAttempt` nunca recebe "origem" como parâmetro, só a peça
     apresentada e a esperada. O teste foi reescrito pra afirmar só o
     que de fato checa (duas peças erradas quaisquer recebem o mesmo
     tratamento), sem trocar o comportamento provado.
- Teste novo escrito pra cada um dos cinco pontos, sempre a partir da
  regra documentada, nunca do resultado observado do código.
  `gradlew :core:test` rodado de verdade depois: 81 testes (77 antes),
  0 falhas — nenhuma divergência de comportamento encontrada; a
  implementação já atendia todos os cinco pontos, só faltava o teste
  escrito provando isso.

### <a id="2026-08-14-comportamento-de-busca-aproximada-com-termo-vazio"></a>2026-08-14 — Comportamento da busca aproximada com termo vazio

**Levou a:** [decisions/0014-busca-aproximada-com-termo-vazio.md](<../decisions/0014-busca-aproximada-com-termo-vazio.md>)

*Resumo simples:* um dos seis pontos levantados na investigação
anterior (comportamento de `approximateSearch` com termo vazio, ver
entrada acima) tinha ficado de fora, sem decisão, por uma dúvida real:
isso depende do desenho de uma tela que ainda não existe, ou é uma
decisão do próprio pacote `search`, independente de qualquer tela? A
checagem mostrou que é a segunda — a função já roda hoje, já tem teste
próprio, e o pacote é desenhado pra nunca depender de interface
(RNF-MOD-01), então o contrato dela precisa estar decidido de qualquer
jeito, com ou sem tela.

*Detalhe técnico:*
- Releitura de [decisions/0004](<../decisions/0004-desenho-do-algoritmo-de-busca-aproximada.md>)
  confirmou o precedente direto: os três pontos que essa ADR resolve
  também não vêm de nenhuma tela — vêm da necessidade do próprio
  algoritmo de ter uma resposta pra rodar. Termo vazio é um quarto
  ponto do mesmo tipo, não um ponto de categoria diferente.
- Duas alternativas reais comparadas: devolver a lista de entrada sem
  filtro, ou devolver lista vazia.
- Cinco fontes externas pesquisadas, cobrindo os dois lados da escolha
  e o cenário mais parecido tecnicamente com este pacote (busca
  aproximada sobre lista em memória, sem servidor). Duas trouxeram
  conteúdo oficial verificável, com citação exata confirmada direto na
  fonte: documentação do Elasticsearch (parâmetro `zero_terms_query`,
  padrão devolve nenhum resultado) e documentação do Algolia
  (InstantSearch, padrão devolve todos os resultados). A do
  Elasticsearch resolve um problema diferente do deste pacote (consulta
  de texto contra servidor remoto, "zero termos" geralmente por filtro
  de palavra irrelevante, não filtro de lista em memória) e não entra
  na ADR. As outras três fontes checadas (Fuse.js — biblioteca de busca
  aproximada em memória, o caso tecnicamente mais parecido com
  `search`, mas só confirmada por discussão de comunidade, não por
  página oficial, e no sentido contrário à escolha feita aqui;
  documentação do componente de busca do Material Design, sem texto
  extraível pela ferramenta de leitura automatizada, mesma limitação já
  registrada em `architecture.md`; `SearchView` do Android, que
  documenta um padrão de busca por confirmação, não o filtro em tempo
  real que a categoria NAV do motor vai precisar) não trouxeram
  conteúdo oficial verificável o bastante pra citar.
- Prática de mercado não aponta um lado único pro caso específico deste
  pacote — a decisão em [decisions/0014](<../decisions/0014-busca-aproximada-com-termo-vazio.md>)
  se apoia principalmente na mesma lógica já registrada na decisão 2 da
  ADR 0004, com o precedente do Algolia como reforço (peso técnico
  limitado: escolha de produto, sem justificativa declarada), não como
  base única.
- Nenhuma mudança de código foi necessária — a implementação já
  existente, e o teste já existente antes desta tarefa, já seguiam a
  alternativa escolhida; o teste só ganhou a referência explícita à
  ADR nova.
- Checagem mecânica ao abrir `decisions/README.md` do módulo pra
  acrescentar a ADR 0014: as ADRs 0012 e 0013 já existiam como arquivo
  mas nunca tinham entrado no índice — corrigido junto, retroativamente.

### <a id="2026-08-15-verificacao-de-exigencia-de-homologacao-anatel"></a>2026-08-15 — Verificação de exigência de homologação ANATEL pro acessório leitor

**Levou a:** [tasks.md, Em aberto](<tasks.md#em-aberto>) (pendência
nova, sem decisão ainda)

*Resumo simples:* investigação nascida durante a pesquisa sobre a
descontinuação do chip leitor NFC (PD-LEI-01) — ao comparar peça
genuína contra cópia/clone, pra um projeto que não nasce só como
piloto descartável, apareceu uma exigência legal nunca antes
considerada por nenhum documento da cascata: qualquer equipamento com
Bluetooth ou NFC ativo, pra ser usado ou vendido no Brasil, depende de
homologação da ANATEL, a agência reguladora de telecomunicação do
país.

*Detalhe técnico:*
- Ponto de partida: pesquisa de mercado sobre disponibilidade do NXP
  PN532/C1 e de substitutos (PN7150/PN7160, MFRC522) — cobrindo status
  de ciclo de vida do fabricante, loja brasileira e internacional, e a
  diferença entre chip genuíno e clone. A pergunta "qual o problema
  real de usar um chip clone" levou direto a esta checagem: não é só
  questão de confiabilidade de peça, é exigência legal formal.
- Fontes oficiais lidas por completo, sem ferramenta de resumo,
  seguindo pedido direto de checar fonte primária, nunca resultado de
  busca: Lei nº 9.472, de 16 de julho de 1997, art. 162, §2º;
  Resolução ANATEL nº 715/2019, art. 1º e art. 55; Resolução ANATEL nº
  680/2017, texto integral — as três conferidas como cópia genuína
  (a última, pela estrutura padrão de norma: artigos, parágrafos,
  marcações "Redação dada pela Resolução nº..." de cada atualização
  histórica).
- Enquadramento do achado dentro de engenharia de requisitos: a norma
  ISO/IEC/IEEE 29148:2018 (*Systems and software engineering — Life
  cycle processes — Requirements engineering*) trata restrição legal e
  regulatória como parte do processo de análise de negócio/missão — a
  etapa mais próxima do que os documentos 1 e 2 da cascata (Conceito e
  Requisitos) deste projeto cobrem. Reforça que o lugar "natural" pra
  esse tipo de exigência seria bem no início da cascata, não no
  Projeto Detalhado; mas, como a cascata já está aprovada e é imutável
  (ver
  [docs/docs-VMODEL-visao-geral/README.md](<../../../docs/docs-VMODEL-visao-geral/README.md>)),
  o achado fica registrado aqui e em `tasks.md`, nunca inserido
  retroativamente nos documentos 1 ou 2. Título, número e escopo geral
  confirmados via página oficial do IEEE (`standards.ieee.org`).
- Resolução 680/2017 não cita "Bluetooth" nem "NFC" pelo nome — a
  ligação entre essas tecnologias e as faixas de frequência listadas
  no Anexo I dela (2.400-2.483,5 MHz pro Bluetooth, 13,41-14,01 MHz
  cobrindo os 13,56 MHz do NFC já fixados em PD-LEI-01) é inferência
  técnica desta investigação, não citação literal da norma.

### <a id="2026-08-15-revisao-do-registro-de-sessao-contra-ei-reg-01"></a>2026-08-15 — Revisão do registro interno de `session` contra EI-REG-01

**Levou a:** [findings.md#2026-08-15-registro-de-sessao-incompleto-frente-a-ei-reg-01](<findings.md#2026-08-15-registro-de-sessao-incompleto-frente-a-ei-reg-01>)

*Resumo simples:* antes de escrever o pacote `report` (que monta o
relatório final a partir do registro que `session` mantém), foi
checado se esse registro já carrega tudo que o relatório precisa
mostrar. Não carregava — faltavam três coisas, cada uma confirmada
lendo o texto normativo já aprovado, não por suposição.

*Detalhe técnico:*
- Leitura completa, nesta ordem, antes de qualquer conclusão: Conceito
  (seções 6, 12 e 14), Requisitos (RF-PAU-01, RF-REG-01, RF-CFG-01),
  Especificação (EI-REG-01, EI-PAU-01, EI-DIC-03), Projeto
  Arquitetônico (DA-REG-01 a 03) e
  [decisions/0008](<../decisions/0008-representacao-do-estado-da-sessao.md>)
  — a ADR que desenhou o registro interno de `session` e afirma cobrir
  "exatamente os fatos que EI-REG-01 já exige".
- Comparação, item a item, entre o que EI-REG-01 lista como exigido no
  registro ("tentativa aceita, tentativa rejeitada, dica usada,
  sugestão de estudo exibida, posição pulada, pausa ou ociosidade
  acionada... com a posição, o evento, e o momento em que cada um
  ocorreu") e o que `SessionState.kt`/`SessionTransitions.kt` (antes
  desta correção) de fato registravam. Três lacunas confirmadas:
  1. Nenhum campo de horário existia em `SessionEvent`, embora
     EI-REG-01 e RF-REG-01 exijam "o momento em que cada [fato]
     ocorreu".
  2. `studySuggestionAvailable` calculava só se a sugestão de estudo
     *podia* aparecer (um booleano) — nenhuma função gravava, no
     registro, o momento em que ela *de fato* apareceu na tela, embora
     EI-REG-01 liste "sugestão de estudo exibida" como um dos seis
     fatos a registrar.
  3. Existia um único tipo de evento (`Paused`) para as duas situações
     de interrupção (pausa explícita e ociosidade). Uma primeira
     leitura, só da Especificação, concluiu que isso bastava — conclusão
     corrigida depois de ler também o Conceito (seção 12: "a única
     diferença entre as duas é o que dispara cada uma") e os Requisitos
     (RF-PAU-01, mesma frase; RF-REG-01, que lista "pausa" e
     "ociosidade" como duas categorias separadas na mesma enumeração em
     que "erro" e "pulo" também são duas categorias separadas) — as três
     fontes, lidas juntas, deixam claro que o gatilho é o dado que
     precisa ficar registrado, não só o efeito comum às duas.
- Nenhuma das três lacunas envolveu escolher entre alternativas de
  desenho reais — as três são casos de completar, no código, uma
  exigência que já estava no texto normativo antes deste código
  existir. Por isso a correção virou achado (`findings.md`) e nota de
  acompanhamento em
  [decisions/0008](<../decisions/0008-representacao-do-estado-da-sessao.md>),
  nunca uma ADR nova.

### <a id="2026-08-15-pdfdocument-incompativel-com-modulo-core-kotlin-puro"></a>2026-08-15 — `PdfDocument` incompatível com o módulo `core` (Kotlin puro)

**Levou a:** [findings.md#2026-08-15-mecanismo-de-pdf-incompativel-com-core](<findings.md#2026-08-15-mecanismo-de-pdf-incompativel-com-core>)

*Resumo simples:* antes de escrever o pacote `report`, foi conferido
se a ferramenta de PDF já escolhida em
[decisions/0019](<../decisions/0019-mecanismo-de-geracao-guarda-e-compartilhamento-do-relatorio.md>)
(`android.graphics.pdf.PdfDocument`) realmente compila dentro do
módulo `core`, do jeito que a própria ADR afirma. Não compila — é uma
classe exclusiva do Android, e `core` é montado sem nada de Android.

*Detalhe técnico:*
- Leitura de `modulos/motor/core/build.gradle.kts`: só os plugins
  `kotlinJvm` e `kotlinSerialization` — nenhum plugin Android
  (`com.android.library`), nenhuma dependência do SDK do Android.
  Mesma estrutura já fixada em
  [decisions/0003](<../decisions/0003-estrutura-de-modulos-do-aplicativo.md>):
  `core` é Kotlin puro, `app` depende de `core`, nunca o contrário.
- `android.graphics.pdf.PdfDocument` e `android.graphics.Canvas`
  pertencem ao pacote `android.*`, disponível só quando o módulo Gradle
  usa o plugin Android (`compileSdk` configurado) — um módulo `kotlinJvm`
  puro não enxerga essas classes em tempo de compilação, diferente de
  `java.util.zip.ZipFile` (usado em `content`) ou `java.io.File` (usado
  em `session`), que são parte do Java SE comum, disponíveis em
  qualquer JVM.
- [decisions/0019](<../decisions/0019-mecanismo-de-geracao-guarda-e-compartilhamento-do-relatorio.md>)
  (Decisão, item 1) manda usar `PdfDocument` dentro do que a mesma ADR
  (Consequências) descreve como a parte de `report` "sem depender de
  classe do Android, testável como os demais pacotes de `core`" — as
  duas afirmações não podem ser verdadeiras ao mesmo tempo.
- Precedente direto já existente no próprio módulo, pro mesmo tipo de
  problema: [decisions/0015](<../decisions/0015-fronteira-entre-core-e-app-no-pacote-connectivity.md>)
  já dividiu `connectivity` entre um contrato puro em `core` e a classe
  que gerencia `BluetoothGatt` (Android) em `app`, exatamente porque
  essa classe também não compila em `core`.
- Confirmado ao vivo: escrever o pacote `report` dividido do mesmo jeito
  (`core/report/` só monta dado — texto do CSV, lista de linhas do PDF
  — sem nenhuma classe do Android; `app/report/` desenha o PDF de
  verdade com `PdfDocument`/`Canvas`, escreve os dois arquivos e monta o
  atalho de compartilhar) e rodar `gradlew :app:assembleDebug` — `BUILD
  SUCCESSFUL`, confirmando que a divisão resolve o problema.
- Não envolveu escolher entre alternativas reais de ferramenta —
  `PdfDocument` continua sendo a ferramenta certa, só corrige onde o
  código que a usa mora. Por isso virou achado (`findings.md`) e nota
  de acompanhamento em
  [decisions/0019](<../decisions/0019-mecanismo-de-geracao-guarda-e-compartilhamento-do-relatorio.md>),
  nunca uma ADR nova.

### <a id="2026-08-16-pesquisa-de-ferramenta-de-teste-pro-modulo-app"></a>2026-08-16 — Pesquisa de ferramenta de teste pros cinco pontos pendentes do módulo `app`

**Levou a:** [decisions/0025-ferramenta-de-teste-do-modulo-app.md](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>)

*Resumo simples:* investigação sobre como testar de verdade os cinco
pontos que `tasks.md` já lista como pendentes (`BleAccessoryService.kt`,
`MainActivity.kt`, `ReportPdfRenderer.kt`,
`ReportFileWriter.kt`/`ReportShareIntent.kt`, `SessionViewModel.kt`).
Três dos cinco têm simulação pronta no Robolectric, confirmada lendo o
código-fonte oficial dele, arquivo por arquivo. `SessionViewModel.kt`
não precisa de nenhuma simulação de Android — não toca em nenhuma
classe do Android, então roda com `kotlin-test-junit` puro. Só o
desenho do PDF (`ReportPdfRenderer.kt`) continua sem nenhuma simulação,
exigindo teste instrumentado.

*Detalhe técnico:*
- JUnit e versão de build, checados de novo, sem presumir a resposta:
  o guia oficial de início rápido do Robolectric
  (`robolectric.org/getting-started/`) usa `junit:junit:4.13.2` como
  exemplo de dependência; a tabela de compatibilidade oficial
  (`robolectric.org/compatibility_table/`) lista a versão estável mais
  recente (4.16) testada contra AGP 8.12.0 e Gradle 8.14.3 — mais
  antigos que os 9.3.0/9.7.0 já usados neste projeto
  ([decisions/0012](<../decisions/0012-versoes-de-plataforma-e-build-do-modulo-app.md>)).
  Lançamentos mais novos checados direto na API do GitHub
  (`gh api repos/robolectric/robolectric/releases`): a estável mais
  recente é 4.16.1 (21 jan. 2026), com 4.17-beta-1/2 já em teste (jul.
  2026) — nenhum dos dois traz nota de lançamento sobre AGP 9.x.
  Mitigado, não eliminado, confirmando ao vivo, hoje, o catálogo de
  versão real do "Now in Android" (`gradle/libs.versions.toml`,
  repositório oficial do time do Android,
  `github.com/android/nowinandroid`): usa Robolectric 4.16 junto com
  AGP 9.0.0 e Kotlin 2.3.0, em produção, agora.
- `BleAccessoryService.kt` (Bluetooth): `ShadowBluetoothGatt.java` e
  `ShadowBluetoothLeScanner.java` existem na pasta de shadows oficial
  do Robolectric.
- `MainActivity.kt` (NFC): `ShadowNfcAdapter.java` existe, com dois
  métodos que resolvem exatamente o problema que faltava — o de como
  montar uma etiqueta de teste, nunca resolvido antes: `public static
  Tag createMockTag()` e `public void dispatchTagDiscovered(Tag tag)`.
- Conferido o contrato real de `BleAccessoryService.kt`/`MainActivity.kt`
  contra
  [decisions/0015](<../decisions/0015-fronteira-entre-core-e-app-no-pacote-connectivity.md>)/[decisions/0016](<../decisions/0016-formato-do-identificador-na-notificacao-bluetooth.md>)
  e `architecture.md`, em vez de presumir que "o Robolectric roda contra
  essas classes" já bastava: o contrato das duas não é validar a
  tentativa (`EI-VAL-02`, já testada dentro de `session`) — é decodificar
  o aviso bruto recebido e repassar pro `PieceReadListener`. Conferido
  também que a decodificação em si (`tagIdFromBytes`) já está isolada
  numa função pura, em `core/connectivity`, com teste próprio. Conclusão:
  falta provar só que `onCharacteristicChanged`/`onTagDiscovered` chamam
  `tagIdFromBytes` com o dado certo e repassam o resultado certo pro
  `PieceReadListener`, simulando uma notificação/etiqueta de verdade
  chegando. Considerada a alternativa de isolar as duas classes atrás de
  uma interface (injeção de dependência) — não necessária pra esta ADR,
  porque não mudaria esse alvo (a parte que decodifica já está separada
  e testada, só mudaria onde o teste chama a simulação do Android);
  continua válida por outro motivo (reduzir acoplamento com classe do
  Android, já recomendado em decisions/0015), registrada como pendência
  própria em `tasks.md`, pra outro momento.
- `ReportFileWriter.kt` (escrita/compartilhamento de arquivo, nunca
  pesquisado antes): `ShadowContentResolver.java` tem
  `registerOutputStream(Uri, OutputStream)` e
  `registerOutputStreamSupplier(Uri, Supplier<OutputStream>)` — cobre o
  caminho novo (`MediaStore.Downloads`, Android 10+). `ShadowEnvironment.java`
  tem `setExternalStoragePublicDirectory(Path)` — cobre o caminho
  antigo (Android 7 a 9,
  [decisions/0019](<../decisions/0019-mecanismo-de-geracao-guarda-e-compartilhamento-do-relatorio.md>)).
  `ReportShareIntent.kt` só monta um `Intent`/`Uri` comum — classes já
  simuladas por padrão em qualquer teste Robolectric, sem exigir
  pesquisa própria. Conferido, mesma lógica do bullet acima, o que os
  dois arquivos precisam provar segundo documento 4 (DA-ARM-01,
  DA-ARM-02, checados direto na fonte): que o conteúdo termina só no
  armazenamento local do aparelho (DA-ARM-01), e que
  `buildReportShareIntent` nunca dispara nada sozinho, só monta e
  devolve o `Intent` — quem decide se e quando ele é usado é sempre a
  pessoa (DA-ARM-02). Confirmado que
  `registerOutputStream`/`registerOutputStreamSupplier` (Robolectric)
  permitem checar exatamente o conteúdo que chegou no destino local
  simulado, sem precisar de nada externo, cobrindo a primeira exigência;
  a segunda já é garantida pela própria forma da função (devolve
  `Intent`, nunca chama `startActivity`), sem depender de nenhuma
  simulação pra ser verdade.
- `ReportPdfRenderer.kt` (PDF): `ShadowPdfDocument.java` não existe —
  confirmado direto, pedindo o arquivo pela API do GitHub e recebendo
  `404 Not Found`. Continua precisando de teste instrumentado (aparelho
  ou emulador real) — versão estável atual das três bibliotecas que
  isso exige, checada na página oficial de lançamentos do Android
  Jetpack (`developer.android.com/jetpack/androidx/releases/test`):
  `androidx.test:core` 1.7.0, `androidx.test.ext:junit` 1.3.0,
  `androidx.test:runner` 1.7.0.
- `SessionViewModel.kt` (`onExitConfirmed`, gatilho de ociosidade): sem
  pesquisa nova — [decisions/0020](<../decisions/0020-ligacao-entre-leitura-de-peca-e-a-tela.md>)
  e [decisions/0023](<../decisions/0023-geracao-do-relatorio-de-saida-antes-de-apagar-a-sessao.md>),
  já aceitas, já resolvem sozinhas que nenhuma classe do Android está
  envolvida.

### <a id="2026-08-16-implementacao-do-teste-de-mainactivity-nfc"></a>2026-08-16 — Implementação do teste de `MainActivity.kt` (NFC)

**Levou a:** [pitfalls.md#2026-08-16-nfcadapter-getdefaultadapter-nulo-sem-feature-nfc](<pitfalls.md#2026-08-16-nfcadapter-getdefaultadapter-nulo-sem-feature-nfc>),
[pitfalls.md#2026-08-16-shadownfcadapter-createmocktag-nao-aceita-id](<pitfalls.md#2026-08-16-shadownfcadapter-createmocktag-nao-aceita-id>)

*Resumo simples:* primeiro teste escrito de verdade, a partir da
ferramenta já decidida em [decisions/0025](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>):
prova que a leitura NFC de `MainActivity.kt` decodifica o identificador
bruto da etiqueta e repassa pro `PieceReadListener`, conforme já
documentado. A assinatura de cada função chamada veio só de
`architecture.md` (nunca do `.kt` de implementação); a montagem em si
esbarrou duas vezes em comportamento não óbvio do Robolectric, as duas
resolvidas conferindo o código-fonte oficial da ferramenta, nunca o do
NEXO — registradas em `pitfalls.md`, não aqui, por serem comportamento
de ferramenta, não achado sobre o código do NEXO.

*Detalhe técnico:*
- Alvo do teste fundamentado direto no requisito: EI-VAL-02 (documento
  3) já mora e já é testada dentro de `session`; o que faltava provar
  aqui, especificamente, é que `onTagDiscovered` chama `tagIdFromBytes`
  com o dado certo da etiqueta e repassa o resultado certo pro
  `PieceReadListener` — mesmo raciocínio já registrado na investigação
  de 16/08 sobre a ferramenta de teste, agora aplicado na escrita real.
- `testOptions { unitTests { isIncludeAndroidResources = true } }`
  acrescentado a `app/build.gradle.kts`, e `junit:junit`/`org.robolectric:robolectric`
  acrescentados a `gradle/libs.versions.toml` e como `testImplementation`
  — nenhum dos dois existia antes desta tarefa (decisions/0025 só
  decidiu a ferramenta, não configurou o build).
- Primeira tentativa de compilação falhou em três pontos: import de
  `kotlin.test` (não existe no classpath de teste do `app`, só em
  `core` — corrigido pra `org.junit.Assert`); `ShadowNfcAdapter.createMockTag()`
  chamado com um argumento que ele não aceita (assinatura real
  confirmada lendo `ShadowNfcAdapter.java` direto do repositório oficial
  do Robolectric, `gh api`, branch `master` — não aceita identificador
  nenhum, sempre cria com `id` vazio).
- Corrigido chamando o método estático oculto por trás dele
  (`android.nfc.Tag.createMockTag`) diretamente, pela mesma técnica de
  reflexão que o próprio Robolectric usa por dentro
  (`ReflectionHelpers.callStaticMethod`), com o `id` desejado — a
  assinatura desse método muda a partir da versão de Android seguinte
  ao Tiramisu (parâmetro `cookie` novo), tratado com a mesma
  ramificação por `RuntimeEnvironment.getApiLevel()` que o Robolectric
  usa.
- Segunda falha, em tempo de execução, não de compilação:
  `NfcAdapter.getDefaultAdapter(activity)` devolvendo `null`. Rastreado
  até o `PackageManager` simulado do Robolectric não considerar a
  característica de hardware NFC presente só por ela estar declarada
  `android:required="false"` no manifesto — precisa ser ligada
  explicitamente no teste (`Shadows.shadowOf(packageManager).setSystemFeature(...)`).
- Depois das duas correções, `gradlew :app:testDebugUnitTest --tests
  MainActivityTest` rodado de verdade: `BUILD SUCCESSFUL`, teste
  passando.
- Achado à parte, fora do escopo de teste em si: o nome exato da
  propriedade que expõe o `PieceReadListener` em `MainActivity`
  (`pieceReadListener: PieceReadListener?`) nunca tinha sido registrado
  em `architecture.md` com a mesma precisão que o resto do documento
  usa pra API pública — só prosa solta ("exposto por ela"). Corrigido
  em `architecture.md` (0.27.0), confirmado por este teste.

### <a id="2026-08-17-implementacao-do-teste-de-bleaccessoryservice-bluetooth"></a>2026-08-17 — Implementação do teste de `BleAccessoryService.kt` (Bluetooth)

**Levou a:** [pitfalls.md#2026-08-17-scanrecord-parsefrombytes-e-metodo-oculto](<pitfalls.md#2026-08-17-scanrecord-parsefrombytes-e-metodo-oculto>)

*Resumo simples:* segundo teste escrito de verdade da mesma ferramenta
já decidida em [decisions/0025](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>):
prova o mesmo alvo já fundamentado na investigação de 16/08 (EI-VAL-02
— `onCharacteristicChanged` decodifica o identificador bruto recebido
por Bluetooth e repassa pro `PieceReadListener`), agora implementado de
verdade. Diferente do teste de `MainActivity.kt`, a assinatura de duas
partes específicas — como plugar o escutador, e qual das duas formas
de `onCharacteristicChanged` a classe implementa — não estava
disponível em nenhum documento, exigindo abrir o `.kt` só pra confirmar
essas duas assinaturas (não pra copiar comportamento pro teste).

*Detalhe técnico:*
- Tentativa inicial, só com o que `architecture.md` já documentava:
  `service.pieceReadListener = ...` (mesmo padrão de `MainActivity`)
  falhou na compilação, propriedade privada. Confirmado abrindo
  `BleAccessoryService.kt`: os dois escutadores têm, cada um, um método
  público próprio já pronto (`setPieceReadListener`,
  `setConnectionStateListener`), e o `onCharacteristicChanged`
  implementado é a versão antiga (dois parâmetros, sem `value`,
  lendo `characteristic.value`), a mesma que `pitfalls.md` já registra
  como escolha deliberada deste arquivo (dar suporte a partir do
  Android 7, antes da versão nova existir).
- Checado se esse padrão (método público direto no `Service`, `Binder`
  só devolvendo a instância) é documentado ou improvisado: é o padrão
  oficial — a mesma fonte já pesquisada em 16/08 ("Bound services
  overview") diz "clients call public methods in the service", sem
  distinguir propriedade de método; o exemplo de referência do Google
  pra "conectar a um servidor GATT" (já citado em `decisions/0015`)
  usa a mesma estrutura de `Service` vinculado carregando toda a lógica
  de Bluetooth que este arquivo usa.
- Montado um `ScanResult` de teste anunciando de verdade o UUID do
  Nordic UART Service (bytes de propaganda BLE reais, não um resultado
  qualquer), pra funcionar independente de `startScanAndConnect()`
  filtrar sozinho ou deixar o sistema filtrar — registrado em
  `ShadowBluetoothLeScanner` antes de chamar `startScanAndConnect()`,
  que entrega o resultado assim que `startScan` é chamado.
- Capturado o `BluetoothGattCallback` real que o `Service` registra
  (`Shadows.shadowOf(gatt).gattCallback`, depois que
  `startScanAndConnect()` já disparou a conexão de verdade) — chamado
  `onCharacteristicChanged` diretamente nele, com a característica TX
  carregando o identificador bruto.
- `gradlew :app:testDebugUnitTest --tests
  "org.nexo.motor.app.connectivity.BleAccessoryServiceTest"` rodado de
  verdade: `BUILD SUCCESSFUL`, teste passando.
- Achado à parte, mesma categoria do de `MainActivity`: os dois métodos
  públicos (`setPieceReadListener`, `setConnectionStateListener`)
  nunca tinham sido registrados em `architecture.md` com a mesma
  precisão usada pro resto da API pública — só prosa solta ("avisa o
  PieceReadListener"). Corrigido em `architecture.md`, confirmado por
  este teste.

### <a id="2026-08-17-investigacao-de-teste-de-reportfilewriter-e-reportshareintent"></a>2026-08-17 — Investigação de teste de `ReportFileWriter.kt`/`ReportShareIntent.kt`

**Levou a:** [findings.md#2026-08-17-caminho-antigo-de-reportfilewriter-nao-testavel-com-robolectric](<findings.md#2026-08-17-caminho-antigo-de-reportfilewriter-nao-testavel-com-robolectric>)

*Resumo simples:* dos dois caminhos técnicos que `decisions/0019`
já decidiu pra escrever o relatório (um pra Android 10 em diante,
outro pra Android 7 a 9), só o mais novo dá pra testar com a
ferramenta já escolhida em `decisions/0025` — o mais antigo depende
de um retorno do sistema Android que a ferramenta nunca dispara.
Confirmado por três fontes independentes, não por suposição.

*Detalhe técnico:*
- Guia oficial do Android sobre escrever no `MediaStore` (já citado em
  `decisions/0019`, lido por completo agora): confirma que inserir e
  escrever um item novo é sempre direto — devolve o endereço na hora,
  sem retorno assíncrono no meio; em tradução livre, "dá pra testar com
  chamadas diretas, sem espera".
- Código-fonte oficial do `ShadowContentResolver` (Robolectric):
  `insert()` sem nenhum provedor de conteúdo registrado não falha —
  devolve um endereço próprio, previsível; `openOutputStream()`
  entrega o fluxo já registrado por `registerOutputStream()` pra esse
  mesmo endereço. O caminho novo (Android 10+) é testável assim, sem
  precisar simular nenhum provedor completo.
- Código-fonte oficial do `ShadowMediaScannerConnection` (Robolectric),
  lido por completo: `scanFile()` só grava os caminhos recebidos, nunca
  chama o retorno (`OnScanCompletedListener`) que entrega o endereço
  final. O caminho antigo (Android 7 a 9) depende desse retorno pra
  saber o endereço do arquivo — sem ele, não dá pra confirmar esse
  passo.
- Considerada a possibilidade de outra ferramenta resolver isso: o
  próprio Robolectric tem um "modo de gráficos nativo", com mais de 60
  arquivos de teste próprios cobrindo `Canvas`, `Bitmap`, `Paint`,
  tipografia — nenhum cobrindo `PdfDocument` (achado relacionado,
  reforçando que o ponto já decidido em `decisions/0025` sobre o
  desenho do PDF precisar de aparelho continua correto, com evidência
  mais forte que antes).
- Busca nos problemas já relatados por outras pessoas no repositório
  oficial do Robolectric (`gh api search/issues`), pelos termos
  `PdfDocument` e `MediaScannerConnection`: nenhum resultado nos dois —
  confirmado que a busca em si funciona, testando antes com um termo
  garantido (`Bitmap`, 154 resultados).
- Nenhuma alternativa de ferramenta encontrada que resolva sem
  aparelho — `Paparazzi` (outra ferramenta de teste sem aparelho,
  focada em tela) não tem confirmação de cobrir `PdfDocument`, e usar
  um substituto simulado (mock) só provaria o próprio substituto, não
  o desenho real do PDF.
- Escrito o teste do caminho novo: `writeReportCsv` (prova DA-ARM-01)
  e `buildReportShareIntent` (prova DA-ARM-02). `writeReportPdf` fica
  de fora deste teste — recebe um `PdfDocument` já pronto como
  parâmetro, e só existe um `PdfDocument` de verdade através do teste
  instrumentado de `ReportPdfRenderer.kt`, ainda não escrito; o
  mecanismo de escrita em si (mesmo usado pelas duas funções) já fica
  provado através de `writeReportCsv`.
- `ShadowContentResolver.insert()` sem provedor registrado devolve um
  endereço próprio, previsível (endereço base + contador, começando em
  1 num teste novo) — usado pra registrar, com antecedência, o fluxo
  de saída que o teste depois confere.
- `gradlew :app:testDebugUnitTest --tests
  "org.nexo.motor.app.report.ReportFileWriterTest"` rodado de verdade:
  `BUILD SUCCESSFUL`, os dois testes passando. Suíte completa do
  módulo `app` rodada de novo depois, sem quebra.

### <a id="2026-08-17-lacuna-na-forma-de-sessionstate-e-dos-tipos-de-content"></a>2026-08-17 — Lacuna na forma exata de `SessionState`, dos tipos de `content` e do construtor de `SessionViewModel`

**Levou a:** [tasks.md, Em aberto](<tasks.md#em-aberto>) (pendência
nova, ainda sem decisão)

*Resumo simples:* pra montar, dentro de um teste automático, um
exemplo de "sessão de jogo em andamento" e de "conteúdo já carregado",
seria preciso saber exatamente como essas duas coisas são guardadas
por dentro do programa. Isso nunca foi escrito em nenhum documento de
decisão do projeto, só decidido direto no código, faz tempo. Essa
descrição que falta precisa virar uma tarefa própria, decidida com
calma, antes do teste da peça que liga a leitura de uma peça física à
tela do jogo poder ser escrito.

*Detalhe técnico:*
- Primeira tentativa: abrir `SessionViewModel.kt` inteiro pra resolver
  a dúvida. Errada por método — a regra do módulo não é "quanto código
  foi lido", é "de onde a decisão nasceu"; mesmo um fato pequeno, se
  vem do código em vez do documento, já inverte a ordem que
  `modulos/README.md` (Como navegar) fixa. Revertida — nenhum campo,
  assinatura ou trecho de lógica visto ali entrou em qualquer decisão
  posterior.
- Segunda tentativa: escrever a forma de `SessionState`/`content`/
  `SessionViewModel` direto em `architecture.md`, sem ADR, citando as
  ADRs já existentes (decisions/0008, 0013, 0020, 0022, 0023, 0024)
  como se fosse desenho derivado delas. Também errada, por um motivo
  mais sutil: parte dessas ADRs decide o *conceito* (retrato imutável,
  campos diretos, registro interno), mas nenhuma delas fixa nome de
  campo — a "derivação" era, na prática, um palpite com citação de ADR
  em volta. Prova concreta: ao compilar contra esse palpite, o mesmo
  erro (`ordering` faltando em `ContentEvent`/`ContentTheme`) apareceu
  de novo, idêntico ao da primeira tentativa — mostrando que o segundo
  palpite não era mais fundamentado que o primeiro, só mais bem
  escrito. Revertida por completo (`git reset --hard` até o commit
  anterior, arquivo de teste novo apagado).
- Reconhecido, só depois dessas duas tentativas, que o problema não é
  de método de pesquisa — é que não existe alternativa real a
  comparar pra "qual o nome de um campo de uma classe Kotlin já
  escrita": não é o tipo de decisão que tem fonte externa ou
  precedente de mercado (diferente de decisions/0008, que comparou
  duas fontes reais — Android "state holder" e Microsoft "event
  sourcing" — antes de decidir). A decisão sobre esses nomes já foi
  tomada por quem escreveu o código, e nunca passou por ADR nenhuma —
  ou seja, pelas próprias regras deste projeto, nunca foi decidida de
  verdade, mesmo o código já existindo. "Código que já existe, mas
  nunca passou pela documentação" não vira motivo pra pular a
  documentação — vira pendência pra fazer a documentação nascer agora,
  com o código corrigido depois se divergir do que for decidido, nunca
  o contrário (mesma regra já fixada em `modulos/README.md`).
- Caminho identificado, sem ainda decidir nada, pra quando essa tarefa
  acontecer: pelo menos a parte de `content` tem uma saída sem
  depender de conhecer o construtor de `ContentInstance` — a função já
  documentada `importContentPackage(manifestJson: String)` aceita
  texto no formato já 100% fixado em
  [concept.md, Contrato de dado](<concept.md#contrato-de-dado>) e
  devolve a instância pronta; não resolve `SessionState`, que não tem
  nenhuma função equivalente documentada pra montar o primeiro retrato
  de uma sessão.
- Nenhum arquivo de código ou de `architecture.md` ficou modificado
  depois desta investigação — os dois `git reset --hard` devolveram a
  worktree exatamente ao estado do commit anterior (terceiro teste,
  `ReportFileWriter`/`ReportShareIntent`) antes de qualquer commit
  novo.

### <a id="2026-08-18-formalizacao-da-forma-de-sessionstate-content-e-construtor-do-viewmodel"></a>2026-08-18 — Formalização da forma de `SessionState`, `content` e do construtor de `SessionViewModel`

**Levou a:** [decisions/0026-forma-de-sessionstate-tipos-de-content-e-construtor-do-viewmodel.md](<../decisions/0026-forma-de-sessionstate-tipos-de-content-e-construtor-do-viewmodel.md>)

*Resumo simples:* releitura completa da cascata e das ADRs já citadas pela investigação de 17/08
(decisions/0007, 0008, 0009, 0013, 0020, 0022), sem abrir nenhum arquivo `.kt` em nenhum momento, mais
uma busca externa nova, pra derivar a forma exata que faltava. Achado principal: a pergunta "que nome
dar a um campo" não tem fonte externa (confirmado de novo, mesma conclusão de 17/08), mas a pergunta
"os dados relacionados de uma tela/sessão devem ficar num objeto só, ou espalhados" é uma pergunta
diferente, maior, e essa sim tem fonte oficial — nunca consultada nas duas tentativas anteriores.

*Detalhe técnico:*
- Leitura completa, nesta ordem, numa worktree própria (`adr-sessionstate-content-viewmodel`, criada
  a partir de `develop`, corrigida depois de nascer da branch padrão errada — mesmo comportamento já
  registrado em memória de sessão sobre `EnterWorktree`): `tasks.md` (pendência exata),
  `decisions/0008`, `0013`, `0020`, `0022` (na íntegra, não só o resumo), `architecture.md` (na
  íntegra, incluindo o trecho que tinha ficado de fora numa leitura anterior cortada pela ferramenta),
  `findings.md`, `decisions/README.md`.
- Pesquisa externa, em duas buscas e uma leitura de página oficial: confirmado que não existe fonte
  de mercado ou documentação oficial pra decidir o nome de um campo específico (mesma conclusão da
  investigação de 17/08); encontrada, sim, fonte oficial pra uma pergunta diferente — se dados
  relacionados de uma tela/sessão devem ficar bundlados num objeto só ou espalhados — no guia oficial
  de arquitetura do Android (`developer.android.com/topic/architecture/ui-layer`), que reforça, de
  fora, a mesma direção que `decisions/0008` já tinha tomado.
- Ponto de desenho real encontrado e resolvido sem abrir código: onde a configuração de sessão
  (limiar de dica, disponibilidade de pular) deveria morar — campo do próprio `SessionState`, ou
  parâmetro explícito passado pelo `ViewModel` a cada função de transição. A segunda opção foi
  escolhida por evitar que `session` passe a depender de `report` (que já depende de `session`, pelo
  registro `SessionEvent`) — uma dependência nos dois sentidos entre os mesmos dois pacotes, o que
  `architecture.md` já registra implicitamente ao mostrar que o `ViewModel` já lê `SessionConfiguration`
  (`core/report`) direto pro gatilho de ociosidade.
- Um ponto ficou fora de propósito, sem resposta forçada: como combinar o recorte de temas com o
  recorte de eventos de cada tema, pra uma sessão que atravessa mais de um tema — `sessionScope`
  (decisions/0009) resolve só um grupo por vez. Virou pendência nova em `tasks.md`, não resposta
  chutada dentro desta ADR.

### <a id="2026-08-18-escrita-do-teste-de-sessionviewmodel-e-correcao-da-forma-de-sessionstate"></a>2026-08-18 — Escrita do teste de `SessionViewModel.kt` e correção da forma de `SessionState`

**Levou a:** [decisions/0027-sessionstate-referencia-o-evento-atual-pelo-nome.md](<../decisions/0027-sessionstate-referencia-o-evento-atual-pelo-nome.md>)

*Resumo simples:* o teste foi escrito só a partir do que `architecture.md`/`decisions/0026` já
documentavam — nenhum arquivo de `src/main` foi aberto antes de rodar o teste pela primeira vez.
A primeira rodada não compilou: o código real usa `SessionState.expectedEventName: String`, não
`sessionEvents`/`currentEventIndex` como `decisions/0026` tinha decidido, e o construtor de
`SessionViewModel` tem três nomes de parâmetro diferentes. Comparando os dois desenhos de
`SessionState`, o do código já existente não duplica a lista de eventos da sessão (que já mora em
`SessionConfiguration.eventNames`) — por isso a correção seguiu pro código, e não o contrário: uma
ADR nova (`decisions/0027`) formaliza a forma já existente, com fonte externa própria.

*Detalhe técnico:*
- Teste escrito com dez casos, cobrindo a tela inicial (referência, EI-SES-04), a passagem pra
  aguardar tentativa, aceitar/rejeitar uma peça (EI-VAL-01/02), mudança de estado de conexão sem
  interromper a tela de jogo, pedido/cancelamento/confirmação de saída (EI-PAU-03/04,
  `decisions/0023` — relatório escrito antes do estado ser apagado) e o gatilho de ociosidade, com
  e sem reinício por uma tentativa recente (EI-PAU-01/06, `decisions/0024`).
- Primeira rodada (`gradlew :app:testDebugUnitTest --tests SessionViewModelTest`): falha de
  compilação, não de asserção — `No parameter with name 'sessionEvents' found`,
  `No value passed for parameter 'expectedEventName'`, `No parameter with name 'content' found`,
  `No value passed for parameter 'instance'`, `No parameter with name 'stateFile' found`.
- Comparação dos dois desenhos de `SessionState`, sem adotar o do código só porque já existe:
  `expectedEventName: String` (código) não duplica dado nenhum — `continueToNextEvent` já recebe
  o próximo nome como parâmetro explícito, buscado em `SessionConfiguration.eventNames`, que já
  existe. `sessionEvents: List<String>` + `currentEventIndex: Int` (`decisions/0026`) duplicava
  essa mesma lista dentro de `SessionState`. Fonte externa nova, específica pra este ponto (não a
  mesma citação reaproveitada de `decisions/0026`): o guia oficial de arquitetura do Android define
  o princípio de "fonte única de verdade" (*Single Source of Truth*) — em tradução livre, "quando
  um tipo de dado novo é definido no seu aplicativo, atribua uma única fonte de verdade a ele...
  centraliza toda mudança de um tipo de dado num lugar só" (GOOGLE, [s.d.]). `decisions/0026` já
  tinha citado a mesma família de fonte (guia de arquitetura do Android), mas por outro princípio
  dela (juntar campos relacionados num objeto só) — usado, sem perceber, pra justificar o oposto do
  que este princípio mais específico recomenda. Registrado como correção de raciocínio, não como
  leitura nova por acaso.
- As outras três diferenças (`instance`/`content`, `pausedStateFile` opcional/`stateFile`
  obrigatório, parâmetro `now: () -> Long` a mais) não competiam com nenhuma alternativa de desenho
  considerada em `decisions/0026` — corrigidas como nota de acompanhamento factual na própria ADR,
  sem ADR nova.
- Teste corrigido pra usar os nomes reais (`expectedEventName`, `instance`, `pausedStateFile`);
  segunda rodada: nove de dez testes passaram, um falhou por engano de fixture do próprio teste,
  não do código — `File.createTempFile` cria um arquivo vazio, mas `loadSessionState` só devolve
  `null` quando o arquivo *não existe*; um arquivo vazio-mas-existente não representa nenhuma
  sessão real (o caminho de `app`, `context.filesDir`, nunca existe antes da primeira gravação).
  Corrigido apagando o arquivo temporário logo depois de reservar o nome.
- Terceira rodada: `gradlew :app:testDebugUnitTest --tests
  "org.nexo.motor.app.ui.SessionViewModelTest"`, `BUILD SUCCESSFUL`, dez testes. Suíte completa
  (`gradlew :app:testDebugUnitTest :core:test`) rodada de novo, sem quebra.

### <a id="2026-08-18-combinacao-do-recorte-de-temas-e-eventos-numa-sessao-multitema"></a>2026-08-18 — Combinação do recorte de temas e de eventos numa sessão multi-tema

**Levou a:** [decisions/0028-combinacao-do-recorte-de-temas-e-eventos-numa-sessao.md](<../decisions/0028-combinacao-do-recorte-de-temas-e-eventos-numa-sessao.md>)

*Resumo simples:* releitura completa do Documento de Conceito (seção 10) e da Especificação
(EI-SES-06 a EI-SES-08), sem abrir nenhum arquivo de código, pra decidir como uma sessão que
atravessa mais de um tema vira uma lista única e plana de nomes de evento. A conversa passou por
duas correções antes de fechar no desenho certo — as duas registradas aqui, não escondidas,
porque o raciocínio errado também é parte de como se chegou à resposta certa.

*Detalhe técnico:*
- Primeira leitura, isolada: "atravessar um tema inteiro" (Conceito §10, repetida em EI-SES-07)
  interpretada como uma categoria própria — "tema do meio é sempre inteiro, tema do primeiro e do
  último podem ser parciais". Essa framing (com uma distinção explícita "primeiro/meio/último")
  gerou confusão ao ser explicada — não porque estivesse tecnicamente errada no resultado, mas
  porque tratava como regra separada algo que é consequência de uma regra só.
- Segunda leitura, corrigindo a primeira longe demais: ao simplificar pra "um único ponto de
  início e um único ponto de fim, andando em linha reta", cheguei a dizer que não haveria mais
  nenhuma distinção de tema "sempre inteiro" — o que também não estava certo, porque descartava a
  proibição de "1 e 3 sem o 2" (EI-SES-06) aplicada um nível acima.
- Terceira leitura, a que fechou: as duas primeiras eram, na prática, a mesma coisa, só explicadas
  de dois jeitos que pareciam contraditórios — as duas descreviam o mesmo mecanismo por ângulos
  diferentes, sem que nenhuma das duas estivesse de fato errada no resultado. Conclusão final, com
  o raciocínio completo, registrada só em
  [decisions/0028, Contexto](<../decisions/0028-combinacao-do-recorte-de-temas-e-eventos-numa-sessao.md>) —
  não repetida aqui.
- Checado, antes de fechar a decisão, se o caso de tema/evento avulso (declarado individualmente
  por quem monta o conteúdo, na criação — Conceito §2) já estava coberto: estava, por
  [decisions/0009](<../decisions/0009-calculo-do-recorte-continuo-de-sessao.md>), decisão 2 — um
  item avulso nunca participa de recorte combinado, sozinho ou não. Não precisou de decisão nova.
- Desenho final: uma função nova, genérica sobre tema/evento (mesmo padrão de `sessionScope`),
  que reaproveita `sessionScope` duas vezes — uma pra lista de temas, outra pra lista de eventos de
  cada tema — sem nunca fazer `core/session` depender de `core/content` (RNF-MOD-01). Nenhum
  arquivo de código aberto em nenhum momento desta investigação; código e teste seguem como
  pendência própria em `tasks.md`.
- Pesquisa externa tentada pra uma pergunta diferente da regra em si (essa já vinha do texto
  aprovado, sem precisar de fonte de fora): a escolha de implementação de reaproveitar
  `sessionScope` duas vezes, em vez de escrever um algoritmo novo que percorra os dois níveis numa
  passada só. Três buscas — duas sobre "achatar" (flatten) intervalos aninhados, sem trazer fonte
  oficial diretamente aplicável, e uma sobre o princípio *Don't Repeat Yourself* (DRY) — não
  chegaram a uma fonte que passasse no mesmo padrão já usado nas outras citações deste módulo
  (site oficial ou artigo academicamente validável): o resultado da terceira busca misturava
  Wikipedia, um artigo do LinkedIn e um post de blog não-oficial na mesma resposta, sem
  confirmação direta na fonte primária (o livro em si). Descartada — o argumento fica só na lógica
  interna já registrada em `decisions/0028` (evitar duplicar a mesma regra em dois lugares, com
  risco real de as cópias divergirem depois), sem precisar de nome de princípio nem citação
  externa pra se sustentar — mesmo caso de `decisions/0009`, que também não usou fonte externa.

### <a id="2026-08-18-arquitetura-de-informacao-das-telas-do-motor"></a>2026-08-18 — Arquitetura de informação das telas do motor

**Levou a:** [findings.md#2026-08-18-sessionviewmodel-sem-acao-de-pausar-manual](<findings.md#2026-08-18-sessionviewmodel-sem-acao-de-pausar-manual>)

*Resumo simples:* pra montar o passo 1 do método de desenho visual já registrado em
`architecture.md` (arquitetura de informação — o que precisa existir em cada uma das 17 telas), a
primeira lista foi montada a partir da tabela de telas do Projeto Arquitetônico (seção 6.6) e das
variantes de `SessionScreen` já fechadas em `decisions/0022` — documentos derivados, não a fonte
raiz. Reler o Documento de Conceito inteiro, do início ao fim, revelou duas coisas que os
documentos derivados não cobriam.

*Detalhe técnico:*
- Primeira montagem: 17 entradas da tabela DA-RET, mais os campos exatos de cada situação de jogo
  já decididos em `decisions/0022` — sem abrir nenhum arquivo de código.
- Releitura completa do Documento de Conceito (não só as seções já citadas pelos documentos
  derivados) encontrou duas lacunas:
  1. Seção 12 exige "uma ação explícita de pausar", distinta do gatilho automático de ociosidade —
     sem entrada correspondente na tabela DA-RET nem nas ações do `ViewModel` já documentadas em
     `architecture.md`.
  2. Seção 10 ("composição de uma sessão") — a escolha de até onde uma sessão vai, que a primeira
     versão da lista só citava como justificativa de fundo, sem registrar como um elemento que a
     pessoa realmente vê e escolhe na tela de navegação.
- Ponto 2 não precisou de pendência nova: o mecanismo que calcula até onde a sessão pode ir já
  estava decidido — `decisions/0009` (recorte dentro de um tema) e `decisions/0028` (recorte
  atravessando temas) — e já virou código testado (`sessionScope`/`sessionEventNames`,
  `core/session/SessionScope.kt`). Bastou corrigir a entrada da tela de navegação pra citar esse
  mecanismo em vez da regra em linguagem solta.
- Ponto 1 foi conferido contra o código real antes de virar achado — não bastava a suspeita: abri
  `app/ui/SessionViewModel.kt` (único arquivo lido nesta investigação) e confirmei que ele não
  expõe nenhum método de pausa manual, só o relógio automático. Essa checagem por leitura de código
  é exigida pela própria regra deste documento: um achado em `findings.md` só existe confirmado por
  leitura de código ou teste ao vivo, nunca por dedução a partir de outro documento.

### <a id="2026-08-22-padrao-de-navegacao-hierarquica-e-revisao-das-pendencias-de-tela"></a>2026-08-22 — Padrão de navegação hierárquica e revisão das pendências de tela

**Levou a:** [decisions/0030-padrao-de-navegacao-hierarquica-de-conteudo.md](<../decisions/0030-padrao-de-navegacao-hierarquica-de-conteudo.md>)

*Resumo simples:* decisão de como a navegação entre instância, tema e evento se comporta
(expansão em acordeão, não troca de tela inteira) — resolvida só com a lógica interna da
Especificação, sem fonte externa. No processo de revisar as pendências de desenho visual
relacionadas, três delas ("Ponto de início"/"Configuração da sessão" serem a mesma tela; quantas
telas físicas o Grupo B vira; se o botão de pausar precisa de confirmação) se revelaram já
resolvidas por documentos existentes, nunca conectadas antes — nenhuma delas exigiu decisão nova.

*Detalhe técnico:*
- Duas alternativas reais comparadas pro padrão de navegação: troca de tela inteira a cada nível,
  ou acordeão (expandir em vez de trocar). Decisão pelo acordeão apoiada em duas exigências já
  fixadas na Especificação — `EI-NAV-03` (a escolha de alcance da sessão precisa ficar presa
  visualmente ao item que a originou) e `DA-NAV-02`/`DA-NAV-03` (busca única, que o pacote
  `search` já implementa de forma genérica sobre qualquer lista) — sem precisar de fonte externa.
- Tentativa de embasar com fonte externa (Nielsen Norman Group, citando dois estudos acadêmicos)
  pra um ponto secundário (padrão de navegação hierárquica em geral) — descartada depois de
  checar o peso de cada fonte: um dos dois estudos citados pelo NN/g era, na verdade, um
  relatório técnico da Universidade de Maryland (1999), nunca publicado em revista revisada por
  pares, apesar de citado como se fosse; o outro (Puerta Melguizo et al., 2012, Behaviour &
  Information Technology) tinha dado bibliográfico sólido, mas o texto literal do resumo nunca foi
  confirmado (cinco tentativas de acesso, todas bloqueadas). Decisão final não usa nenhuma citação
  externa — só a lógica interna já registrada acima.
- Um achado revelou uma pendência maior, fora do escopo desta ADR: o acordeão precisa renderizar
  de forma preguiçosa (sem desenhar tudo de uma vez conforme mais níveis abrem), mas o nome exato
  da peça que faz isso depende de qual ferramenta de tela o módulo `app` usa (Jetpack Compose ou
  Views tradicionais) — decisão que nenhum documento do projeto tinha tomado ainda
  (`decisions/0003` registra as duas opções, sem escolher). Virou pendência nova em `tasks.md`,
  fora desta ADR e desta worktree (mesmo porte de `decisions/0001`, linguagem do aplicativo).
- Releitura direta da Especificação (`EI-NAV-05`) revelou que "Ponto de início" e "Configuração
  da sessão" já são a mesma tela — "todos são decididos nessa mesma tela, no mesmo momento" — sem
  nenhuma ambiguidade. Essa pergunta já vinha registrada como pendência aberta desde antes desta
  sessão (rascunho de trabalho, nunca commitado), sem que ninguém tivesse conectado a resposta já
  existente.
- Releitura de `decisions/0022` (já aceita, de 15-08-2026) confirmou que "quantas telas físicas o
  Grupo B vira" também já tinha resposta: `SessionScreen` é um tipo fechado, uma variante por
  entrada da tabela DA-RET — uma tela só, mudando de conteúdo por dentro. Essa mesma frase
  desatualizada tinha sobrevivido em `tasks.md` desde 15-08-2026 (parte do commit que decidiu
  `decisions/0029`), nunca corrigida até esta revisão — achado registrado com commit próprio,
  separado do resto desta tarefa, por se tratar de conteúdo real anterior, não rascunho do dia.
- Releitura do Documento de Conceito (seção 12) e de `EI-PAU-03` confirmou que o botão de pausar
  também já tinha resposta: só "sair" exige confirmação explícita, porque apaga algo irreversível;
  pausar não apaga nada, então age direto, sem confirmação. Único ponto genuíno que sobrou sem
  resposta em documento nenhum, entre as pendências de tela revisadas: o indicador de conexão
  Bluetooth/NFC (`DA-RET-06`).
- Padrão repetido três vezes na mesma tarefa (muitas entradas do acordeão, mesma tela de
  início/configuração, telas físicas do Grupo B) — em nenhum dos três havia de fato uma escolha
  entre alternativas reais a fazer; a documentação já respondia, só não tinha sido lida com
  atenção antes de listar como pendência.
- O achado sobre o Grupo B (`decisions/0022`, 15-08-2026, já fecha o agrupamento de 10 das 17
  entradas de tela) não estava isolado em `tasks.md` — a mesma frase, tratando o agrupamento das
  17 entradas como inteiramente em aberto, sobrevivia em mais quatro lugares. O critério pra
  decidir entre corrigir direto ou acrescentar nota de acompanhamento numa ADR não é "já foi
  mesclada"/"já foi revisada" — é se a informação que falta já existia no momento em que aquele
  texto foi escrito. `decisions/0003` (13-08-2026) e a seção "Layout" de `architecture.md` (mesma
  data) são de antes de `decisions/0022` existir — a afirmação era razoável quando escrita, só
  ficou desatualizada depois; nota de acompanhamento datada é o tratamento certo, sem tocar no
  texto original. Já `decisions/0029` (18-08-2026) e `decisions/0031` (22-08-2026) — e o trecho
  correspondente de `concept.md` — foram escritos depois de `decisions/0022` já existir: a
  informação certa já estava disponível, só não foi checada antes de escrever. Isso é erro de
  nascença, não fato novo surgido depois — corrigidos direto, sem nota de acompanhamento nem
  palavra "corrigido" no changelog, mesmo tratamento já dado a "Ponto de início"/botão de pausar
  mais cedo nesta sessão. `decisions/0031` tinha ganhado nota de acompanhamento numa primeira
  tentativa, corrigida depois que a data de `decisions/0022` foi checada de verdade contra a data
  da própria ADR. Mesmo padrão já visto três vezes antes nesta mesma tarefa (busca aproximada,
  "Ponto de início", Grupo B): tratar como pendência ou como decisão nova algo que já tinha
  resposta, por não conferir contra o que já existia. Confirmado por leitura direta de cada
  arquivo (`grep` pela frase exata) e checagem de data por commit (`git log`), não por suposição
  de que toda ocorrência pedia o mesmo tratamento.

### <a id="2026-08-30-pesquisa-do-sistema-visual-material-design-e-cor-semente"></a>2026-08-30 — Pesquisa do sistema visual (Material Design), acessibilidade e cor semente

**Levou a:** ainda sem conclusão

*Resumo simples:* pesquisa em fonte oficial direta (nunca resumo de
terceiro) pros pontos do passo 3 do método já registrado em
`architecture.md` (aplicar o sistema visual sobre o esqueleto de tela
já pronto — `wireframe.md`): versão do sistema, cor, tipografia,
forma, tema claro/escuro, contraste e área de toque. Confirmado que o
guarda-chuva de processo pra essa etapa já existe — a norma ISO
9241-210, já citada em `architecture.md` — sem precisar de metodologia
nova. Cinco dos sete pontos já foram decididos direto em conversa (cor
dinâmica; tema claro e escuro, com escolha manual pendente de um menu
de configurações ainda não desenhado; forma no padrão do Material;
contraste no nível comum, 4,5 para 1; fonte Roboto, a padrão do
sistema; área de toque de 48dp por 48dp, que é regra técnica do
Android, não escolha). Só a cor semente (a cor fixa de reserva, usada
quando o aparelho não suporta cor dinâmica) segue em aberto, entre uma
combinação vibrante de laranja e azul e uma combinação mais fechada —
sem decisão ainda.

*Detalhe técnico:*
- `m3.material.io` (site oficial do Material Design 3) carrega o
  conteúdo por JavaScript e não deixa a ferramenta de leitura
  automatizada extrair o texto — mesma limitação já registrada em
  `architecture.md, Referências` pra essa mesma fonte. Conteúdo
  técnico confirmado, com trecho literal, pela documentação irmã do
  Android Developers (mesmo dono, texto estático):
  `developer.android.com/develop/ui/compose/designsystems/material3` —
  cor dinâmica (`dynamicLightColorScheme`/`dynamicDarkColorScheme`, só
  Android 12+) com fallback pra esquema fixo (`LightColorScheme`/
  `DarkColorScheme`) baseado numa única cor semente; tipografia em
  cinco categorias (display, headline, title, body, label), cada uma
  em três tamanhos; forma em cinco tamanhos de arredondamento (4dp a
  24dp); tema escuro/claro resolvido por `isSystemInDarkTheme()`.
- Contraste checado em duas fontes oficiais, concordantes: W3C, dono
  do padrão WCAG (`w3.org/WAI/WCAG21/Understanding/contrast-minimum.html`,
  lido por completo, não só resumo de busca) — nível comum (AA) exige
  4,5 para 1 em texto normal, 3 para 1 em texto grande; e Android
  Developers (`developer.android.com/guide/topics/ui/accessibility/apps`)
  — mesma faixa, mais a área de toque mínima de 48dp por 48dp.
- Gestalt (organização visual) confirmado por fonte acadêmica de
  acesso aberto, não blog: capítulo de livro-texto universitário
  (OpenStax Psychology 2e, Rice University,
  `openstax.org/books/psychology-2e/pages/5-6-gestalt-principles-of-perception`,
  lido por completo) — cinco princípios (figura-fundo, proximidade,
  similaridade, continuidade, fechamento), fundadores Max Wertheimer,
  Wolfgang Köhler e Kurt Koffka, início do século XX.
- Psicologia da cor: artigo trazido pelo usuário (Elliot e Maier,
  2014, *Color Psychology: Effects of Perceiving Color on
  Psychological Functioning in Humans*, *Annual Review of Psychology*,
  v. 65, revisado por pares) — três tentativas anteriores de acesso
  direto (Annual Reviews, SSRN, ResearchGate, Semantic Scholar)
  bloqueadas por erro 403. Lido por completo, do resumo à conclusão,
  sem inferir além do texto. O próprio artigo desaconselha usar seus
  achados pra decisão prática: o resumo já avisa que a área está "em
  estágio inicial de desenvolvimento" e falta trabalho antes de
  "recomendações de aplicação" serem justificadas; a seção de
  Direções Futuras reforça isso, em tradução livre, "os efeitos da
  cor são chamativos e atraem atenção da mídia, o que pode empurrar a
  pressa de uma descoberta de laboratório pra uma conclusão sobre
  aplicação no mundo real — achamos melhor resistir a esse impulso".
  A maioria dos achados também é de contexto distante de interface de
  aplicativo (vermelho em competição esportiva, vermelho em atração,
  cor de alimento); o ponto mais próximo (azul associado a "mais
  relaxante, mais confiável" em site e logotipo) vem de comportamento
  de consumidor, não de interface. Decisão tomada: não usar este
  artigo como base pra escolher uma cor — ele mesmo pede pra não ser
  usado assim ainda.
- Seis combinações de laranja e azul montadas numa página comparativa
  (Artifact, gerado nesta sessão, sem citar nenhum rascunho externo ao
  repositório): https://claude.ai/code/artifact/f66529ec-d07a-4bdb-9923-16ca6e538170 —
  do mais vibrante (laranja `#FF6D1F` + azul royal `#2D5FE0`) ao mais
  discreto (pêssego `#FFB37B` + azul claro `#7EB6E8`), cada uma com o
  código hexadecimal exato. Escolha entre a primeira (laranja vibrante
  `#FF6D1F` + azul royal `#2D5FE0`) e a sexta (mostarda `#D98E04` +
  índigo `#38419D`) segue em aberto; contraste calculado à mão pela
  fórmula oficial do WCAG (luminância relativa, mesma fórmula da fonte
  já citada acima) mostra que o índigo da sexta opção tem contraste
  bem mais alto contra fundo claro (8,71 para 1, contra 5,49 para 1 do
  azul royal) mas quase desaparece contra um fundo escuro típico do
  Material (1,96 para 1, contra 3,10 para 1 do azul royal) — como o
  projeto já decidiu suportar os dois temas, um par mais equilibrado
  nos dois modos tem uma vantagem objetiva mensurável, mas o Material
  já gera automaticamente um tom acessível de qualquer cor semente
  (mesma fonte acima: "on-primary... para fornecer contraste acessível
  ao usuário"), então essa vantagem é real mas não decisiva sozinha —
  o restante da escolha (vibrante ou discreto) é preferência, não
  critério técnico.

### <a id="2026-08-30-fechamento-da-decisao-de-cor-semente"></a>2026-08-30 — Fechamento da decisão de cor semente

**Levou a:** [decisions/0035-sistema-visual-cor-tipografia-forma-contraste.md](<../decisions/0035-sistema-visual-cor-tipografia-forma-contraste.md>)

*Resumo simples:* fecha a investigação anterior, no mesmo dia. Duas
coisas novas: a página comparativa das seis combinações de cor passou
a morar dentro do repositório (antes era só um link externo), e uma
fonte oficial nova confirmou que o Google recomenda partir de uma cor
de marca já existente ou preferida, em vez de uma fórmula. Escolha
final: a primeira das seis combinações, laranja `#FF6D1F` e azul royal
`#2D5FE0`.

*Detalhe técnico:*
- Página movida pra
  [cor-semente-candidatas.html](<../design/cor-semente-candidatas.html>),
  dentro de `design/` (pasta nova do módulo, ver nota de acompanhamento
  abaixo), com nota de origem (material gerado por IA, preferência de
  laranja e azul indicada por N. Denominado — autoria do projeto,
  `README.md` da raiz).
- Duas fontes novas do Google (Google Design; Codelab de
  personalização de cor) confirmam que a orientação oficial é manter
  uma cor de marca já existente/preferida — resolve a pergunta se
  existe fonte oficial pra esse tipo de escolha.
- Material Theme Builder (ferramenta correlata) considerado, mas não
  operado nesta investigação — código-fonte arquivado desde 23 jul.
  2026.
- Buscas sobre cor em interação humano-computador e em tecnologia
  educacional, interrompidas antes de trazer resultado, seguem em
  aberto.

### <a id="2026-08-30-nota-pagina-comparativa-e-escolha-desatualizadas"></a>2026-08-30 — Nota de acompanhamento: entrada anterior desatualizada

*Resumo simples:* a entrada
[2026-08-30-pesquisa-do-sistema-visual-material-design-e-cor-semente](<#2026-08-30-pesquisa-do-sistema-visual-material-design-e-cor-semente>),
escrita mais cedo no mesmo dia, cita a página comparativa por um link
externo e descreve a escolha entre a primeira e a sexta combinação
como "ainda em aberto". As duas informações mudaram — página movida
pra dentro do repositório, escolha fechada — registradas na entrada
anterior, sem alterar o texto já escrito daquela.

### <a id="2026-08-30-reorganizacao-de-pasta-do-modulo"></a>2026-08-30 — Reorganização de pasta do módulo: `design/` separado de `docs/`

**Levou a:** ainda sem conclusão (reorganização de arquivo, não decisão de conteúdo)

*Resumo simples:* `docs/` deste módulo, como de qualquer módulo, tem
um conjunto fixo de sete documentos definido pelo molde
(`_template/`). `wireframe.md` e `cor-semente-candidatas.html` tinham
sido criados direto ali, sem checar se cabiam — não cabiam. Os dois
foram movidos pra `design/`, pasta nova, irmã de `docs/`, reservada
pra material visual (esqueleto de tela, aplicação do sistema visual,
protótipo).

*Detalhe técnico:*
- Confirmado por listagem direta de `docs/` que só esses dois arquivos
  não pertenciam ao conjunto fixo do molde.
- Links corrigidos em todo lugar que apontava pro caminho antigo:
  `architecture.md`, `tasks.md`, `handoff.md` (módulo) e `HANDOFF.md`
  (raiz) — os quatro já commitados antes desta correção.
- Pendência em aberto: se essa mesma pasta (`design/`) deveria virar
  parte formal do molde (`_template/`), valendo pra qualquer módulo
  futuro, não só o motor — decisão ainda não tomada.

### <a id="2026-08-30-auditoria-de-desenho-visual-antes-do-prototipo"></a>2026-08-30 — Auditoria de leitura completa antes da tarefa do protótipo navegável

**Levou a:** correções diretas em `concept.md` e `architecture.md`, e notas de acompanhamento em
[decisions/0029](<../decisions/0029-aparencia-visual-das-telas-mora-no-motor.md>),
[decisions/0030](<../decisions/0030-padrao-de-navegacao-hierarquica-de-conteudo.md>) e
[decisions/0031](<../decisions/0031-jetpack-compose-como-ferramenta-de-desenho-de-tela.md>)

*Resumo simples:* antes de montar o protótipo navegável (passo 4 do método de desenho visual),
leitura obrigatória completa de todo documento do módulo ligado à aparência das telas revelou frase
desatualizada em cinco lugares — cada uma escrita antes de uma decisão posterior
([decisions/0035](<../decisions/0035-sistema-visual-cor-tipografia-forma-contraste.md>),
`design/wireframe.md`) resolver o que elas ainda descreviam como pendente. Nenhuma correção
envolveu escolher entre alternativas novas — só reconectar texto antigo a uma decisão já tomada,
mesmo padrão já registrado na investigação de
[22-08-2026](<#2026-08-22-padrao-de-navegacao-hierarquica-e-revisao-das-pendencias-de-tela>).

*Detalhe técnico:*
- `concept.md`: duas frases corrigidas (seção Escopo e tabela da seção Fluxo) — apontam agora pra
  `decisions/0035` e `design/wireframe.md`, em vez de tratar a aparência como sem decisão.
- `architecture.md`, seção Interface: três trechos corrigidos — a mesma frase de aparência sem
  decisão; o lembrete de que a posição do indicador de conexão Bluetooth ainda precisava ser
  desenhada (já fechada em `design/wireframe.md`); e "nenhuma das quatro etapas foi concluída" (só a
  quarta, protótipo navegável, seguia pendente).
- `decisions/0029`, `0030` e `0031` já estavam aceitos — a correção entrou como nota de
  acompanhamento datada, nunca reescrevendo a Decisão nem o texto original de Consequências, mesma
  regra já usada em `decisions/0019`/`0025`.
- `decisions/0034` conferida e deixada como está: a frase ali ("fica para a implementação, quando a
  pendência... chegar") descreve escrita de código, que de fato continua pendente — não é o mesmo
  tipo de desatualização das demais.
- Pasta `Design/` (rascunho de outro ambiente de trabalho, já citado em `decisions/0033`) lida por
  completo nesta sessão, sem usar nenhum conteúdo dela nesta auditoria — nenhuma correção acima se
  apoia nela.

### <a id="2026-08-31-verificacao-do-prototipo-navegavel-apos-revisao-de-pr"></a>2026-08-31 — Verificação do protótipo navegável depois da revisão de PR

**Levou a:** correções diretas em `design/prototipo-navegavel.js` (sem ADR — nenhuma das três
decisões envolveu escolher entre alternativas reais, só completar comportamento já exigido pelos
documentos)

*Resumo simples:* a revisão de PR (`/revisar-pr`) apontou três pontos sem teste de verdade no
protótipo navegável: o ramo "sessão continua pro próximo evento do mesmo tema" nunca tinha sido
implementado nem testado; o leiaute de tablet nunca foi conferido fora da tela de Configuração; e o
botão "Pular peça", em `StudySuggestionShown`, nunca foi clicado de verdade sob a camada de
toque-livre que cobre o resto da tela. Os três pontos foram implementados (o primeiro não existia
ainda) e testados com asserções específicas contra o que EI-ENC-01/02 e `decisions/0033` já exigem
— não só "rodou sem erro".

*Detalhe técnico:*
- Ramo `hasNextEvent`: `eventoAtualTemProximo()` e `continuarProximoEvento()` escritas;
  `rodapeContinuarOuVerResultado()` passa a mostrar "Continuar" (leva pro próximo evento do mesmo
  tema, direto em `AwaitingAttempt`, sem tela de Referência própria — EI-ENC-02) quando existe
  próximo evento, e "Ver resultado" quando não existe. Teste: terminar o Evento 1 (4 fotogramas) do
  Tema A (que tem Evento 2 na sequência) e confirmar o texto do botão, o `sessionSubEstado` seguinte
  (`AwaitingAttempt`, não uma tela de referência separada) e o `totalPosicoes`/`posicaoAtual` do
  evento novo; depois terminar o Evento 2 (último do tema) e confirmar que o botão muda pra "Ver
  resultado".
- Limiares de dica/sugestão de estudo e tempo de ociosidade, antes fixos no texto da tela
  (`3`, `6`, `60s`), viram campos `<input type="number">` de verdade, editáveis, ligados a
  `estado.limiarDica`/`estado.limiarSugestaoEstudo`/`estado.tempoOciosidadeSegundos` — RF-CFG-01/
  RF-DIC-04/RF-PAU-06 (documento 2) já proíbem o motor de impor um valor padrão; o protótipo tinha
  esse número gravado como texto estático, contradizendo a própria regra que ele deveria ilustrar.
  Teste: alterar `estado.limiarDica`/`estado.limiarSugestaoEstudo` pra valores diferentes do exemplo
  original e confirmar que `simularErro()` respeita o valor novo (não o `3`/`6` fixo de antes) pra
  decidir entre `AttemptRejected`, `HintShown` e `StudySuggestionShown`.
- Isolamento do leiaute de tablet (`decisions/0033`): teste navegando, com o controle "tablet"
  marcado, por Configuração, Navegação, tela de jogo (`SessionScreen`) e Resultado, conferindo a
  classe do elemento da moldura (`elMoldura.className`) em cada uma — só Configuração deveria trocar
  pra `"tablet"`, as outras três continuam `"celular"`.
- Botão "Pular peça" sob o toque-livre: teste inicial (sem rolar a página) apontou o elemento no
  centro do botão como "nenhum" — investigado antes de concluir que era bug: o retângulo do botão
  (`getBoundingClientRect`) media `top: 797` numa janela de `805px` de altura, ou seja, o botão
  simplesmente estava abaixo da área visível da janela de teste (rolagem de página comum, sem
  relação com sobreposição de camada). Confirmado chamando `scrollIntoView()` antes de medir de
  novo: com o botão dentro da área visível, `document.elementFromPoint()` no centro dele aponta pro
  próprio botão, não pro `.toque-livre` (`position:absolute;inset:0`) que cobre o resto da tela —
  a hipótese de sobreposição real não se confirmou. Complementado com um clique de verdade
  (`botao.click()`, não a função isolada) confirmando a transição pra `SkipMessageShown`.
- Ferramenta: Microsoft Edge em modo sem interface (`--headless=new --disable-gpu --no-sandbox
  --window-size=1200,900 --dump-dom`), carregando o `.css`/`.js` reais do repositório por caminho
  `file:///` absoluto; resultado lido pelo `<title>` da página (cada falha vira uma frase específica
  ali, não um booleano solto). Roteiro do lado de fora do repositório, no diretório de rascunho da
  sessão — não faz parte da entrega.
- Nenhuma das três correções envolveu escolher entre alternativas reais (não houve segunda opção
  cogitada pra "o que o botão deveria dizer" ou "que classe a moldura deveria ter") — por isso nenhum
  ADR novo, mesma regra já aplicada nas correções anteriores desta sessão.

### <a id="2026-09-01-escrita-da-sessiongamescreen-revela-tres-lacunas"></a>2026-09-01 — Escrita de `SessionGameScreen.kt` revela três lacunas não decididas

**Levou a:** [tasks.md, Em aberto](<tasks.md#em-aberto>) (três
pendências novas, nenhuma decidida ainda)

*Resumo simples:* ao escrever a primeira tela de verdade em Compose
(a tela de jogo, os oito estados de `SessionScreen` mais a confirmação
de saída — decisions/0022, decisions/0032, `design/wireframe.md`),
três pontos que pareciam só "detalhe de implementação" se revelaram,
na prática, decisões reais ainda não tomadas em nenhum documento.
Nenhum dos três bloqueou a tela de compilar ou de ser testada — cada
um recebeu, por enquanto, o comportamento mais simples possível que
não inventa contrato novo, com um comentário no código apontando de
volta pra esta investigação.

*Detalhe técnico:*

- **Carregamento de imagem:** `SessionScreen.Reference.referenceImage`
  e o campo equivalente de outras variantes carregam só o caminho do
  fotograma dentro do pacote de conteúdo (PD-IMP-01, campo `image`) —
  nunca os bytes da imagem em si, que só existem através de
  `ContentPackageArchive.readImage(path): ByteArray`
  ([architecture.md, pacote `content`](<architecture.md#pacote-content--desenho-interno>)),
  fora do que `SessionScreen` carrega. Nenhum documento decide como
  esse caminho vira pixel de verdade na tela — decodificação direta do
  `ByteArray` (`BitmapFactory`, já disponível no próprio Android, sem
  dependência nova) resolveria sem precisar de biblioteca de terceiro,
  mas isso ainda não foi decidido, só percebido como possível. Tratado
  por enquanto como texto (o próprio caminho, visível na tela) — apenas
  pra manter a tela compilável e testável, nunca como resposta final.
- **Forma exata de `SkipMessage`:**
  [architecture.md, pacote `summary`](<architecture.md#pacote-summary--desenho-interno>)
  lista `SkipMessage(answered, unansweredPositions)` e `AnsweredPosition`
  só como nomes de parâmetro da API pública — sem o mesmo nível de
  detalhe de campo que decisions/0022 e decisions/0026 já deram a
  `SessionState`/`ContentInstance`. Implementar de verdade a tela de
  mensagem de pulo (DA-RET-12) exigiria adivinhar esse formato — mesmo
  tipo de lacuna já formalizado antes por
  [decisions/0026](<../decisions/0026-forma-de-sessionstate-tipos-de-content-e-construtor-do-viewmodel.md>)
  pra `SessionState`, sem alternativa real de desenho a comparar (é só
  uma forma de dado Kotlin já escrita, nunca decidida via ADR). Tratado
  por enquanto com um texto fixo, sem tocar nenhum campo interno de
  `SkipMessage`.
- **Fonte de ícone dos controles de tela:**
  [`design/wireframe.md`](<../design/wireframe.md#tela-de-jogo--posição-dos-elementos-comuns>)
  pede um ícone, sem texto, pro controle de pausar. Fonte oficial
  consultada antes de declarar a dependência
  (`developer.android.com/develop/ui/compose/graphics/images/material`,
  acesso em 01 set. 2026): o artefato mais comumente usado pra isso
  (`androidx.compose.material:material-icons-core`/`-extended`) é
  descrito pela própria documentação como "no longer maintained or
  recommended for use in your apps" — em tradução livre, não é mais
  mantido nem recomendado pra uso em aplicativos novos —, com a
  recomendação de baixar um ícone específico (Material Symbols) do
  Google Fonts Icons como recurso `.xml` importado no projeto. Esse
  processo de importação de recurso (qual ícone exato, como o arquivo
  entra no repositório) nunca foi decidido em nenhum documento deste
  módulo. Tratado por enquanto como botão de texto ("Pausar"), mantendo
  o comportamento já fechado (EI-PAU-03 só exige confirmação pra sair,
  nunca pra pausar) — só a aparência exata pedida no wireframe fica
  pendente.
- Nenhum dos três pontos envolveu escolher entre alternativas já
  totalmente pesquisadas — cada um é registrado como pendência em
  `tasks.md`, não como ADR, mesma régua já usada pra "Substituir o
  módulo leitor NFC" e "Confirmar homologação ANATEL": achado real,
  sem decisão ainda, sem forçar uma escolha só pra fechar a tarefa.

### <a id="2026-09-01-confirmacao-visual-do-ponto-de-entrada-real-e-limite-de-ambiente-do-emulador"></a>2026-09-01 — Confirmação visual do ponto de entrada real: achado do tema, limite de ambiente do emulador

**Levou a:** [pitfalls.md#2026-09-01-sem-tema-xml-noactionbar-a-barra-nativa-cobre-o-compose](<pitfalls.md#2026-09-01-sem-tema-xml-noactionbar-a-barra-nativa-cobre-o-compose>)

*Resumo simples:* depois de ligar as sete telas de navegação com a tela de jogo de verdade
(`MotorApp.kt`, decisions/0040), a primeira captura de tela real no emulador mostrou uma barra de
título nativa do Android, preta, sem nenhuma das cores escolhidas — achado real, corrigido e
registrado em `pitfalls.md`. Confirmar de novo, com o tema corrigido, não foi possível nesta
sessão: o emulador deste computador especificamente (não o projeto) trava de forma consistente,
por três causas diferentes em três tentativas — não é uma dúvida a resolver, é um limite real do
ambiente local.

*Detalhe técnico:*
- Primeira captura de tela (antes da correção): confirmou o encadeamento real funcionando de
  verdade (busca, entrada "Fecundação", chegada na Configuração) — mas com uma barra preta no
  topo, texto "NEXO Motor", sobre o conteúdo em Compose. Investigação completa, causa e correção:
  ver o achado em `pitfalls.md` linkado acima.
- Depois de aplicar a correção (tema `NoActionBar` mais a dependência nova
  `com.google.android.material:material`), três tentativas de reabrir o emulador pra tirar uma
  segunda captura de tela, cada uma falhando por um motivo diferente:
  1. Renderização por hardware (padrão): emulador trava sem aviso entre um comando e outro — log
     mostra `UpdateLayeredWindowIndirect failed... Um dispositivo conectado ao sistema não está
     funcionando`, e depois um diálogo de erro relatando falha do driver de gráficos do sistema
     operacional, sugerindo renderização por software.
  2. Renderização por software via `-gpu swiftshader_indirect`: falha ainda mais cedo —
     `Failed to load opengl32sw (Não foi possível encontrar o módulo especificado.)`, um arquivo
     que deveria vir junto da instalação do emulador e não está presente nesta máquina.
  3. Renderização pelo lado do sistema convidado via `-gpu guest`: cai de volta pro mesmo módulo
     ausente (`opengl32sw`), com o mesmo erro da tentativa 2.
- Nenhuma das três é falha do código escrito nesta tarefa — as sete telas e a tela de jogo já
  tinham sido confirmadas rodando de verdade antes desta rodada (tela de jogo, ver
  [analysis.md, achados anteriores](<#investigacoes>); encadeamento real, primeira captura desta
  mesma entrada). O que ficou sem confirmação visual ao vivo, especificamente, é só a ausência da
  barra nativa depois da correção — a build resolve a referência ao tema sem erro
  (`BUILD SUCCESSFUL`, mesmo teste de resolução de recurso que já falhava antes da dependência ser
  acrescentada), e a suíte de teste automatizado (Robolectric) não cobre esse tipo de detalhe
  visual (mesma régua já registrada em `architecture.md`, Interface: "o que esse teste prova é
  comportamento... nunca aparência real").
- Pendência registrada em `tasks.md`: confirmar visualmente, num emulador ou aparelho que não
  tenha esse problema, que a barra nativa realmente sumiu.

### <a id="2026-09-01-fonte-de-icone-oficial-via-repositorio-github-do-google"></a>2026-09-01 — Fonte de ícone oficial pro botão de pausar, via repositório GitHub do Google

**Levou a:** [decisions/0041-fonte-de-icone-do-botao-de-pausar.md](<../decisions/0041-fonte-de-icone-do-botao-de-pausar.md>)

*Resumo simples:* [decisions/0039](<../decisions/0039-fonte-de-icone-dos-controles-de-tela.md>) tinha
descartado usar ícone no botão de pausar porque o único caminho conhecido na hora
(`fonts.google.com/icons`) carrega por JavaScript e não deixa uma ferramenta automatizada escolher
e baixar o arquivo certo — mesma limitação já registrada pra `m3.material.io`. Reaberta a pergunta
por pedido direto, uma fonte alternativa, ainda oficial, resolveu o bloqueio: o repositório no
GitHub que guarda o código-fonte por trás daquele site.

*Detalhe técnico:*
- Confirmado que `github.com/google/material-design-icons` é a fonte de verdade oficial (não uma
  cópia de terceiro): o próprio arquivo `README.md` do repositório diz "The icons can be browsed
  in a more user-friendly way at https://fonts.google.com/icons" — ou seja, o site é só uma
  interface mais fácil de navegar sobre o mesmo catálogo que mora ali.
- Licença do repositório: Apache License 2.0, lida por completo (`LICENSE`, primeira linha:
  "Apache License / Version 2.0, January 2004") — permissiva, compatível com uso neste projeto.
- Diferente da interface JS do site, os arquivos individuais do repositório são texto estático,
  buscáveis direto pela URL de conteúdo bruto do GitHub
  (`raw.githubusercontent.com/google/material-design-icons/master/...`) — sem precisar rodar
  JavaScript nem navegar visualmente. Testado ao vivo, duas vezes, com o mesmo arquivo
  (`symbols/android/pause/materialsymbolsoutlined/pause_24px.xml`): as duas buscas devolveram
  exatamente o mesmo conteúdo (incluindo trechos de `pathData` menos óbvios, com pontos repetidos
  sem efeito visual) — confirmação de que o conteúdo buscado é estável, não uma resposta inventada
  a cada tentativa.
- Conteúdo do arquivo já vem pronto no formato de vetor do Android (`<vector>`,
  `android:pathData`), sem exigir conversão nem ferramenta extra — só salvar como está em
  `app/src/main/res/drawable/`.

### <a id="2026-09-03-fundamentacao-em-documento-dos-quatro-pontos-do-revisor-testes"></a>2026-09-03 — Fundamentação em documento, antes de teste, dos quatro pontos apontados por `revisor-testes`

**Levou a:** [findings.md#2026-09-03-skipmessagecontent-nunca-mostra-a-sintese-de-cadeia](<findings.md#2026-09-03-skipmessagecontent-nunca-mostra-a-sintese-de-cadeia>)
(achado novo) e [tasks.md, Em aberto](<tasks.md#em-aberto>) (pendência
nova sobre a tela "Referência")

*Resumo simples:* a revisão de PR (`revisor-testes`) apontou quatro
telas de jogo/configuração sem teste cobrindo um comportamento já
documentado. Antes de escrever qualquer teste, cada um dos quatro foi
checado contra o documento normativo primeiro — não contra o código já
existente — pra decidir se a fundamentação vem mesmo de um requisito
já fechado ou se seria só o teste copiando o que o código já faz.
Resultado: dois pontos têm base documental direta e seguem pra teste;
um é bloqueado por uma pendência já registrada (o texto que ele testaria
é um placeholder arbitrário, sem formato exigido em documento nenhum);
o quarto revelou um achado de verdade — o código não faz o que o
documento já exige, independente de teste.

*Detalhe técnico:*
- Indicador de conexão (`◐ procurando`, `○ desconectado`):
  `design/wireframe.md`, seção "Tela de jogo — posição dos elementos
  comuns", já fixa as três variantes de texto, com o símbolo exato de
  cada uma — decisão de documento, não do código. Sem alternativa nova
  entre opções, então sem ADR necessária.
- Clique num evento da lista, no leiaute de tablet da Configuração da
  sessão: `design/wireframe.md`, seção "Ponto de início / Configuração
  da sessão", e `decisions/0033` já fixam o comportamento (lista à
  esquerda, painel do evento selecionado à direita). Sem alternativa
  nova, sem ADR necessária.
- Tela "Referência" (`SessionScreen.Reference`): documento 4 (Projeto
  Arquitetônico), item `DA-RET-05`, exige mostrar "o marco zero, o
  fotograma anterior, ou a última peça do evento anterior" — não fixa
  nenhum texto nem formato. O texto hoje exibido
  (`"Referência: ${screen.referenceImage}"`, `SessionGameScreen.kt`) é
  um placeholder já assumido como provisório no próprio comentário do
  código, esperando a mesma pendência que já bloqueia a exibição real
  de imagem de fotograma (decisions/0038, ponto 4) e a ligação de
  `SessionViewModel`. Testar esse texto fixo provaria só a
  interpolação de string, não nenhum requisito — virou pendência
  própria em `tasks.md`, ligada à pendência maior já existente, em vez
  de teste forçado sem base documental.
- Síntese de cadeia na tela de mensagem de pulo (`SkipMessageContent`):
  comparação lado a lado com `EventSummaryContent` (mesmo arquivo)
  contra o item `DA-RET-13` do mesmo documento revelou que a segunda já
  lê e desenha `chainSynthesis` corretamente, mas a primeira nunca lê
  esse campo, mesmo `SessionScreen.SkipMessageShown` já carregando o
  dado pronto. Diferente dos três pontos acima, isso não é lacuna de
  teste — é divergência real entre código e requisito já decidido,
  então virou achado (`findings.md`), não pendência de teste direta.

### <a id="2026-09-03-fundamentacao-em-documento-da-segunda-rodada-de-revisao-de-pr"></a>2026-09-03 — Fundamentação em documento da segunda rodada de achados da revisão de PR

**Levou a:** [findings.md#2026-09-03-leiaute-compacto-da-configuracao-nunca-mostra-o-nome-do-evento](<findings.md#2026-09-03-leiaute-compacto-da-configuracao-nunca-mostra-o-nome-do-evento>), [findings.md#2026-09-03-mensagem-de-pulo-trata-posicoes-sem-resposta-como-intervalo-mesmo-quando-nao-sao](<findings.md#2026-09-03-mensagem-de-pulo-trata-posicoes-sem-resposta-como-intervalo-mesmo-quando-nao-sao>)

*Resumo simples:* dois pontos trazidos por `revisor-testes` e
`revisor-visao-de-conjunto` nesta rodada pareciam simples de resolver
olhando só o código — seguindo a mesma regra da investigação anterior
(documento primeiro, nunca o código), os dois revelaram divergência
real contra requisito já decidido, não só ajuste de teste.

*Detalhe técnico:*
- Releitura de [`wireframe.md`, Ponto de início / Configuração da
  sessão](<../design/wireframe.md#ponto-de-início--configuração-da-sessão-da-ret-0304>),
  item 2 do leiaute celular, mostrou que cada bloco de evento deveria
  levar o nome do evento — comparado contra `CompactLayout`/
  `EventConfigBlock` (`SessionConfigurationScreen.kt`), nenhum dos dois
  desenha esse nome; só o leiaute de tablet mostra, numa lista
  separada. O teste que já existia (`MotorAppTest.kt`, `decisions0043 -
  largura compacta...`) tinha sido escrito contra esse comportamento
  errado, não contra o wireframe — o padrão de teste "decorado" que a
  regra de nunca testar antes de ler documento existe pra evitar.
- Segundo ponto sobre a mesma função `SkipMessageContent`, mas sobre um
  campo diferente do achado de `chainSynthesis` registrado logo acima
  (esse já resolvido) — este é sobre a linha "Sem resposta: N-M", nunca
  sobre a síntese de cadeia. Releitura de `EI-PUL-05` (documento 3,
  seção 6.6 — mensagem de pulo mostra "o intervalo sem resposta") junto
  com `EI-VAL-01`/`EI-PUL-04` (mesmo documento, seções 6.4/6.6 — nada
  força pular o resto do evento depois de um pulo) e o código de
  `buildSkipMessage` (`core/summary/Summary.kt`, monta a lista posição
  a posição, sem checar vizinhança) mostrou que um pulo intercalado com
  respostas normais é possível pela própria mecânica já descrita — e a
  linha "Sem resposta" monta o texto como se essas posições fossem
  sempre um intervalo fechado (primeira à última), o que erraria
  justamente nesse caso. O núcleo (`core/summary`) já calcula a lista
  certa; o erro é só de como a tela escreve essa lista como texto.

Os dois viraram achado (`findings.md`), não pendência de teste direta.
Nenhuma escolha entre alternativas reais em nenhum dos dois — os dois
casos são o código passando a bater com o que o documento já exigia,
mesmo padrão já usado no achado de `hierarchy` sobre posição com
buraco (ver acima, entrada de 14-08-2026).

### <a id="2026-09-03-fundamentacao-em-documento-da-revisao-final-de-pr"></a>2026-09-03 — Fundamentação em documento da revisão final de PR, antes de abrir o PR

**Levou a:** [findings.md#2026-09-03-conteudo-de-exemplo-nao-varia-disponibilidade-de-pular-entre-eventos](<findings.md#2026-09-03-conteudo-de-exemplo-nao-varia-disponibilidade-de-pular-entre-eventos>), [findings.md#2026-09-03-valores-de-preenchimento-sem-significado-quando-a-lista-de-exemplo-esta-vazia](<findings.md#2026-09-03-valores-de-preenchimento-sem-significado-quando-a-lista-de-exemplo-esta-vazia>)

*Resumo simples:* a rodada final de `/revisar-pr` (depois de duas rodadas de correção já
resolvidas) trouxe cinco pontos novos, de três assistentes diferentes. Cada um foi checado contra
o documento que deveria decidir aquilo, antes de qualquer correção — dois viraram achado real
(conteúdo de exemplo, valores de preenchimento), dois foram corrigidos como ajuste direto de
qualidade de teste (sem base documental pra virar achado), e um foi conferido contra o sistema
visual já decidido e concluído que não precisa de correção nenhuma.

*Detalhe técnico:*
- Conteúdo de exemplo (`ConteudoInicial.kt`) e valores de preenchimento sem significado
  (`selectedStartingPosition ?: 1`, nome de evento `?: ""` em `MotorApp.kt`): os dois viraram achado
  confirmado — fato técnico completo (documento comparado, trecho de código, resolução ou motivo de
  não corrigir agora) mora só em
  [findings.md#2026-09-03-conteudo-de-exemplo-nao-varia-disponibilidade-de-pular-entre-eventos](<findings.md#2026-09-03-conteudo-de-exemplo-nao-varia-disponibilidade-de-pular-entre-eventos>)
  e
  [findings.md#2026-09-03-valores-de-preenchimento-sem-significado-quando-a-lista-de-exemplo-esta-vazia](<findings.md#2026-09-03-valores-de-preenchimento-sem-significado-quando-a-lista-de-exemplo-esta-vazia>),
  não repetido aqui.
- Asserção de teste com número fixo (`MotorAppTest.kt`, "Erros: 0"): checado contra o próprio
  código de produção (`MotorApp.kt`, `errorCount = 0`, fixo) — a asserção não provava contagem
  nenhuma, só que a tela de Resultado foi alcançada, porque esse número nunca muda hoje. Sem
  requisito de documento envolvido (não é divergência de comportamento, é escolha de qual texto
  prova qual coisa) — corrigido direto, trocando pela asserção de um botão que também só existe na
  tela de Resultado ("Voltar à navegação"), sem depender de um valor ainda fixo.
- Mistura de estilo de asserção (`SessionConfigurationScreenTest.kt`): `assert()` é a função
  embutida da própria linguagem Kotlin, compilada como instrução JVM `assert` — só executa de
  verdade se a JVM rodar com a flag `-ea` (assertions habilitadas); sem essa flag, a chamada nunca
  falha, mesmo com a condição falsa. `kotlin.test.assertTrue`/`assertFalse`, já usadas no mesmo
  arquivo, são funções normais, sempre ativas, independente de flag. Sem requisito de documento
  envolvido (mesma categoria do ponto anterior) — todas as chamadas convertidas pra
  `kotlin.test.assertEquals`, removendo a dependência da flag.
- Proporção de coluna (`0.3f`/`0.7f`, `TabletLayout`) e recuo de navegação
  (`NavigationEntryIndentStep = 16.dp`): checados contra
  [decisions/0035](<../decisions/0035-sistema-visual-cor-tipografia-forma-contraste.md>), que já
  decide cor, tema, tipografia, forma, contraste e área de toque — nenhum dos sete pontos da
  Decisão cobre proporção de layout nem recuo de indentação. Os dois valores continuam sem decisão
  documentada, mas na mesma categoria de qualquer outro espaçamento já usado nas telas (`16.dp`,
  `12.dp`, `8.dp` de `padding`, por exemplo) — implementação visual comum, não dado de conteúdo ou
  configuração que devesse vir de outro lugar. Sem correção.

### <a id="2026-09-04-confirmacao-visual-real-da-ausencia-da-barra-nativa"></a>2026-09-04 — Confirmação visual real, contornando o limite de ambiente do emulador: a barra de título nativa some de verdade

**Levou a:** [pitfalls.md#2026-09-04-modo-no-window-contorna-a-falha-de-renderizacao-do-emulador-nesta-maquina](<pitfalls.md#2026-09-04-modo-no-window-contorna-a-falha-de-renderizacao-do-emulador-nesta-maquina>)

*Resumo simples:* na sessão de 01-09-2026, não foi possível verificar
com os próprios olhos se a barra preta por cima da tela do aplicativo
tinha realmente sumido, porque o simulador de celular travava sempre
que tentava abrir sua janela visível, nesta máquina específica. Desta
vez, o mesmo simulador foi aberto sem essa janela, escondido, e uma
foto real da tela dele, tirada por fora, mostra: a barra preta não
existe mais. Depois da barra de bateria e relógio do celular, já vem
direto o conteúdo do aplicativo, sem nada estranho no meio.

*Detalhe técnico:*
- Worktree já existente (`confirmar-visual-barra-titulo`, criada numa
  sessão anterior) reaproveitada; uma mudança sem relação com esta
  tarefa (edição de `README.md` sobre um "módulo de Conformidade") já
  estava pendente ali, sem nenhum commit — guardada de lado (`git
  stash`), não descartada de imediato, por não pertencer a este
  trabalho. Descartada só depois, já dentro desta mesma sessão: o
  módulo de Conformidade passou a ter repositório próprio, com README
  explicando a si mesmo, tornando aquela mudança redundante.
- `local.properties` do módulo já existia, com a barra dupla correta
  (mesma armadilha já registrada). AVD `nexo_motor_test` já existia
  nesta máquina.
- Tentativa: `emulator -avd nexo_motor_test -no-window -gpu
  swiftshader_indirect -no-snapshot -no-audio -no-boot-anim`, em
  segundo plano. Log confirmou o backend gráfico `gfxstream`/
  SwiftShader inicializando sem erro — diferente das três tentativas
  de 01-09-2026, nenhuma menção a `opengl32sw` apareceu.
- `adb wait-for-device shell` até `sys.boot_completed` aparecer: boot
  completo confirmado, sem travar.
- `gradlew :app:installDebug`: `BUILD SUCCESSFUL`, instalado no
  dispositivo (`nexo_motor_test(AVD) - 14`).
- `adb shell am start -n org.nexo.motor.app/.MainActivity`, seguido de
  `adb exec-out screencap -p`: duas capturas de tela intermediárias
  mostraram avisos de sistema não relacionados ao NEXO ("Messages
  isn't responding", "System UI isn't responding" — atribuídos à
  lentidão normal de renderização por software, sem aceleração de
  hardware, dispensados sem afetar o teste). Terceira captura, limpa:
  barra de status do sistema seguida direto do campo "Buscar" e da
  lista de navegação ("Instância de exemplo", "Tema A", "Evento 1",
  "Evento 2", "Tema B") — nenhuma barra preta com "NEXO Motor" entre
  as duas, confirmando a correção.
- Pendência de `tasks.md` (01-09-2026) resolvida; mecanismo do
  contorno (rodar sem janela) registrado em `pitfalls.md` — não em
  `decisions/`, porque não envolveu escolher entre alternativas de
  desenho do NEXO, só uma forma de rodar a mesma ferramenta já usada,
  pra contornar um limite de ambiente desta máquina específica, mesma
  categoria já usada nas armadilhas anteriores sobre `local.properties`
  e versão de Kotlin do AGP.
- Emulador encerrado ao final (`adb emu kill`), sem deixar processo de
  fundo pendente.

### <a id="2026-12-15-conversao-da-hierarquia-em-entradas-de-navegacao"></a>2026-12-15 — Conversão da hierarquia guardada em entradas do acordeão de navegação

**Levou a:** [decisions/0048-conversao-da-hierarquia-em-entradas-de-navegacao.md](<../decisions/0048-conversao-da-hierarquia-em-entradas-de-navegacao.md>)

*Resumo simples:* pendência já registrada em `tasks.md` ("Fazer a lista de `AppScreen.Navigation`
percorrer de verdade a hierarquia das instâncias já guardadas"). Checado, antes de escrever
qualquer código, que o requisito (EI-NAV-02, percorrer instância → tema → evento) já está
inteiramente fechado pela cascata e pelas ADRs de navegação (decisions/0030, decisions/0034) — o
que faltava não era requisito novo, era a peça de implementação que as duas ADRs já previam deixar
pra depois ("a estrutura de dado que alimenta... fica pra implementação", decisions/0034,
Consequências).

*Detalhe técnico:*
- Lido `architecture.md` (seção "Ponto de entrada real (MotorApp)") por completo: a primeira das
  quatro limitações explícitas já registradas ali descreve exatamente esta lacuna — `entries`
  vindo sempre de `conteudoInicialDeNavegacao()` (dado de exemplo fixo), nunca de
  `listStoredContentInstances` (decisions/0046, já escrita e testada); `onEntryClicked` ignorando
  qual entrada foi tocada.
- Lido o código real envolvido, nesta ordem, antes de escrever qualquer linha nova:
  `NavigationScreen.kt` (confirma o tipo `NavigationEntry` — `id`, `label`, `depth`, `expandable`,
  `expanded` — já achatado, decisions/0034), `ConteudoInicial.kt` (debug e release, confirma que só
  a Navegação usa dado de exemplo estático, sem nenhuma lógica de expandir/recolher),
  `MotorApp.kt` (confirma `onEntryClicked = { current = AppScreen.Configuration }`, ignorando o
  parâmetro de verdade), `Content.kt`/`ContentPackageStorage.kt` (`core/content`, confirma
  `listStoredContentInstances(storageDirectory: File): List<ContentInstance>` já pronta),
  `Hierarchy.kt` (`core/hierarchy`, confirma `Ordering` como tipo separado da ordem de exibição).
- Releitura de `decisions/0030` (acordeão) e `decisions/0034` (LazyColumn achatada, lazy) para
  confirmar o que já estava decidido (nunca reescrever) e o que explicitamente ficou de fora (o
  formato de dado que alimenta a lista achatada — ponto exato desta tarefa).
- Reconfirmado, lendo `modulos/motor/schemas/pacote-de-conteudo.schema.json`, que `themes` e
  `events` têm `minItems: 1` em todo nível — nenhuma instância ou tema guardado pode existir sem
  filho, então "expansível" nunca precisa de uma checagem de lista vazia à parte.
- Duas perguntas sem resposta em nenhum documento (identificador de cada linha; estado inicial
  expandido ou recolhido) — nenhuma tem fonte externa nem precedente de mercado aplicável (mesma
  categoria já registrada nas investigações de 17 e 18-08-2026 sobre nome de campo: decisão de
  implementação pura, sem alternativa de mercado a comparar) — resolvidas em
  [decisions/0048](<../decisions/0048-conversao-da-hierarquia-em-entradas-de-navegacao.md>).
- `NavigationHierarchy.kt` escrito só depois de todo o acima, sem abrir `MotorApp.kt` de novo
  durante a escrita em si -- testado com `NavigationHierarchyTest.kt` (`kotlin-test`, sem
  Robolectric, mesma ferramenta de `SessionViewModelTest.kt`): `gradlew :app:testDebugUnitTest
  --tests "org.nexo.motor.app.ui.NavigationHierarchyTest"`, `BUILD SUCCESSFUL`, sete testes — um
  deles revelou um erro no próprio teste, não no código (asserção que não levava em conta o evento
  de um tema aparecendo encaixado antes do tema seguinte na lista achatada, com tudo expandido por
  padrão), corrigido antes de prosseguir.
- Achado de ferramenta, sem relação com o requisito em si: `./gradlew`, nesta worktree nova, veio
  sem permissão de execução (`chmod +x` necessário antes do primeiro comando) — registrado em
  `pitfalls.md`, não aqui.

### <a id="2026-12-16-revisao-de-pr-da-conversao-da-hierarquia-em-entradas-de-navegacao"></a>2026-12-16 — Revisão de PR da conversão da hierarquia em entradas de navegação

**Levou a:** correções diretas em `pitfalls.md`, `ConteudoInicial.kt` (debug), `MotorApp.kt`,
`tasks.md` e `NavigationHierarchyTest.kt` -- nenhuma envolveu escolher entre alternativas reais

*Resumo simples:* `/revisar-pr` rodado contra o PR de
[decisions/0048](<../decisions/0048-conversao-da-hierarquia-em-entradas-de-navegacao.md>), quatro
assistentes. Cinco achados reais, cada um checado contra o próprio código/documento antes de
corrigir, nenhum corrigido só por suposição.

*Detalhe técnico:*
- `revisor-valores-fixos`: separador `"|"` e profundidades `0`/`1`/`2` escritos direto, repetidos,
  sem constante nomeada em `NavigationHierarchy.kt` -- nomeados (`ID_SEPARATOR`,
  `INSTANCE_DEPTH`/`THEME_DEPTH`/`EVENT_DEPTH`), sem mudar comportamento.
- `revisor-referencias-cruzadas`: a armadilha nova de `pitfalls.md` (`gradlew` sem permissão de
  execução) citava a armadilha irmã de 15-08-2026 (`local.properties`) só em prosa solta, sem link
  -- corrigido com link markdown de verdade.
- `revisor-visao-de-conjunto`, três achados:
  1. `decisions/0048` afirmava que uma pendência sobre o campo "Buscar" não filtrar a Navegação já
     estava registrada em `tasks.md` -- não estava. Criada de verdade, em vez de só corrigir a
     frase da ADR, porque a lacuna é real (`MotorApp.kt` mantém `searchText`/`onSearchTextChanged`
     sem ligação nenhuma com `navigationEntriesFrom`).
  2. `ConteudoInicial.kt` (debug) tinha uma frase corrigida (changelog de `architecture.md` 0.60.0
     já alegava isso) e uma frase irmã, no mesmo comentário, ainda citando "Tema A/B" -- nome que
     não existe mais em nenhuma das cinco funções restantes do arquivo, já que
     `conteudoInicialDeNavegacao()` foi removida. Corrigida.
  3. Comentário de `MotorApp.kt` (não tocado pelo PR original) ainda descrevia as cinco funções de
     exemplo de forma genérica demais, sem a mesma ressalva já acrescentada ao comentário irmão de
     `ConteudoInicial.kt` (`src/release/`) sobre a Navegação ser a exceção. Corrigido, mesma
     ressalva nos dois lugares.
- `revisor-testes`: nenhum teste decorado; um ponto de cobertura real levantado como pergunta, não
  decidido pelo próprio revisor -- ordenação alfabética contra `Ordering` só testada no nível de
  tema, nunca no de evento. Checado que instância não tem campo de posição nenhum pra testar o
  mesmo contraste (só tema e evento têm `Ordering`) -- teste novo acrescentado só pro nível de
  evento, que de fato faltava.
- Três das sete tentativas de rodar os quatro assistentes em paralelo falharam por limite semanal
  de uso da conta (`rate_limit`, HTTP 429) antes de produzir resultado -- não é achado sobre o
  código, só ambiente; refeitas do zero (nunca retomadas) até as quatro completarem de verdade.
- `gradlew :core:test :app:testDebugUnitTest` rodado de novo depois de todas as correções acima,
  `BUILD SUCCESSFUL`.

### <a id="2026-12-16-robolectric-e-pdfdocument-ao-ligar-sessionviewmodel-de-verdade"></a>2026-12-16 — Confirmação de que o Robolectric também derruba a tela de jogo ao ligar `SessionViewModel` de verdade

**Levou a:** [findings.md#2026-12-16-robolectric-nao-simula-pdfdocument-tambem-bloqueia-teste-de-integracao-do-motorapp](<findings.md#2026-12-16-robolectric-nao-simula-pdfdocument-tambem-bloqueia-teste-de-integracao-do-motorapp>)

*Resumo simples:* depois de ligar `SessionViewModel` de verdade dentro de `MotorApp()` e rodar a
suíte completa, um teste que antes passava (clicar "Sair", confirmar) passou a falhar. A
investigação confirmou que a causa é o mesmo limite já conhecido do Robolectric com `PdfDocument`,
não um erro novo introduzido por esta tarefa.

*Detalhe técnico:*
- `gradlew :core:test :app:testDebugUnitTest :app:assembleDebug` depois da implementação revelou 1
  falha em 147 testes: `MotorAppTest > sair da tela de jogo, confirmado, leva ao resultado, que
  volta pra navegacao FAILED`.
- O relatório de teste
  (`app/build/test-results/testDebugUnitTest/TEST-org.nexo.motor.app.ui.MotorAppTest.xml`) mostra a
  pilha completa: `java.lang.IllegalStateException: document is closed!`, lançada de dentro de
  `android.graphics.pdf.PdfDocument.throwIfClosed`, chamada por `PdfDocument.startPage`, chamada por
  `ReportPdfRenderer.renderReportPdf` (linha 18), chamada pelo `writeSessionReport` novo de
  `MotorApp.kt`, chamado pelo `writeReport` passado pro `onExitConfirmed` do `SessionViewModel`
  real, disparado pelo clique real no botão de confirmar saída.
- Comparando essa pilha com o que já estava registrado em
  [decisions/0025](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>) (nota de
  acompanhamento) e no achado de
  [17-08-2026](<findings.md#2026-08-17-caminho-antigo-de-reportfilewriter-nao-testavel-com-robolectric>)
  — "nenhuma ferramenta sem aparelho simula [o desenho do PDF]" — confirma que não é um erro
  introduzido por esta tarefa: é o mesmo limite de ferramenta, só alcançável agora porque, antes
  dela, `SessionViewModel` nunca era instanciado dentro de `MotorApp()`, então `onExitConfirmed`
  nunca era chamado de verdade por nenhum teste de integração.
- Resolvido ajustando o teste (`MotorAppTest.kt`) pra parar de clicar o botão de confirmar de
  verdade — verifica só que a caixa de confirmação aparece, com os dois botões — e registrando o
  trecho que ficou sem cobertura (chegar no Resultado, voltar pra Navegação, pelos dois caminhos
  que agora escrevem relatório de verdade) como pendência em `tasks.md`, mesma categoria de
  `ReportPdfRenderer.kt`.
- Suíte completa rodada de novo depois do ajuste: 147 testes, `BUILD SUCCESSFUL`.

### <a id="2026-12-16-acesso-a-imagem-real-na-tela-de-referencia"></a>2026-12-16 — Acesso real da tela de jogo à imagem do fotograma, fechando o ponto 4 de `decisions/0038`

**Levou a:** [decisions/0050-acesso-a-imagem-real-pela-tela-de-jogo.md](<../decisions/0050-acesso-a-imagem-real-pela-tela-de-jogo.md>)

*Resumo simples:* [decisions/0038](<../decisions/0038-carregamento-de-imagem-de-fotograma-na-tela.md>)
já tinha decidido como decodificar a imagem (`BitmapFactory`, fora da thread principal, cache por
caminho), mas deixou de propósito, pro momento da implementação, como a tela chega até os bytes —
`ContentPackageArchive` precisa estar acessível na hora em que a tela pede a imagem, e quem decide
isso é sempre `app`, nunca `core` (RNF-MOD-01). Essa escolha, adiada até aqui, foi resolvida nesta
tarefa.

*Detalhe técnico:*
- Duas alternativas reais comparadas: abrir e fechar `ContentPackageArchive` a cada leitura de
  imagem (sem `Closeable` nenhum atravessando o ciclo de vida da sessão), ou manter uma única
  instância aberta durante toda a sessão em jogo, fechando só ao sair. A troca de imagem de
  referência só acontece quando a sessão avança de posição (não a cada recomposição, já que
  `ReferenceContent` cacheia o resultado decodificado por caminho via `produceState`) — abrir um
  `ZipFile` algumas vezes por sessão é custo desprezível perto do risco de vazamento de recurso de
  manter um `Closeable` vivo dentro do `ViewModel`. Primeira alternativa escolhida.
- `SessionGameScreen` (e a cadeia até `ReferenceContent`) passa a receber
  `readFrameImage: (String) -> ByteArray`, nunca um `ContentPackageArchive` nem um `File` direto —
  mantém a tela agnóstica de onde o pacote está guardado. `MotorApp()` fornece essa função abrindo
  o arquivo já guardado ([decisions/0046](<../decisions/0046-armazenamento-do-conteudo-importado.md>))
  dentro de um bloco `use {}` que fecha assim que a imagem é lida.
- Escrever o teste desse caminho revelou duas lacunas de ferramenta, nenhuma delas no código de
  produção: o `.zip` de teste compartilhado entre `ImportPickedContentPackageTest` e
  `MotorAppTest` nunca escrevia as imagens `frame.png`/`zero.png` que o próprio manifesto de teste
  já referenciava — achado real, registrado em
  [findings.md#2026-12-16-fixture-de-teste-do-pacote-de-conteudo-nao-tinha-imagem-de-verdade](<findings.md#2026-12-16-fixture-de-teste-do-pacote-de-conteudo-nao-tinha-imagem-de-verdade>);
  e `captureToImage()`, usado pra conferir a imagem de verdade renderizada na tela, lança erro de
  ponteiro nulo sob o modo gráfico padrão deste módulo (`LEGACY`), exigindo
  `@GraphicsMode(GraphicsMode.Mode.NATIVE)` só no método de teste em questão — armadilha registrada
  em [pitfalls.md#2026-12-16-captureimage-exige-graphicsmode-native](<pitfalls.md#2026-12-16-captureimage-exige-graphicsmode-native>).
- Primeira tentativa de conferir o pixel decodificado, no canto `(0,0)` da imagem capturada, falhou
  — a imagem de um pixel só é esticada e centralizada pra caber na área da tela
  (`ContentScale.Fit`), então o canto cai fora da área de verdade da imagem; corrigido amostrando o
  pixel do centro.
- Suíte completa (`gradlew :core:test :app:testDebugUnitTest :app:assembleDebug`) rodada ao vivo,
  `BUILD SUCCESSFUL`.

### <a id="2026-12-16-revisao-de-quatro-agentes-do-pr-da-imagem-real-na-referencia"></a>2026-12-16 — Revisão de quatro agentes (DRY, valores fixos, overfit nos testes, cadeia documental) do PR da imagem real na Referência

**Levou a:** correções diretas em `ContentPackageTestFixtures.kt`, `SessionGameScreenTest.kt`,
`findings.md`, `pitfalls.md`, `architecture.md` e `tasks.md` -- nenhuma envolveu escolher entre
alternativas reais

*Resumo simples:* quatro assistentes de revisão rodados em paralelo contra o PR de
[decisions/0050](<../decisions/0050-acesso-a-imagem-real-pela-tela-de-jogo.md>), cada um checando
um critério diferente (duplicação de código, valor fixo que deveria vir de outro lugar, teste que
não prova de verdade o comportamento, cadeia de documentação completa). Três achados reais,
corrigidos direto depois de confirmados contra o próprio código.

*Detalhe técnico:*
- Três das primeiras rodadas de agentes caíram por limite de uso da sessão antes de produzir
  resultado — ambiente, não achado sobre o código; relançadas do zero até as quatro completarem de
  verdade.
- **DRY:** `onePixelPngBytes()` (gera a imagem PNG mínima usada em teste) estava escrita duas vezes,
  com o mesmo código, em `ContentPackageTestFixtures.kt` e em `SessionGameScreenTest.kt` — a única
  diferença entre as duas cópias (uma define a cor do pixel, a outra não) não tinha propósito real,
  já que nenhum teste conferia essa cor. Corrigido: versão única em `ContentPackageTestFixtures.kt`
  (arquivo de fixtures compartilhadas), `SessionGameScreenTest.kt` reaproveita.
- **Valores fixos:** nenhum achado real. Três pontos aparentemente suspeitos, checados e
  descartados: `ByteArray(0)` no caminho de demonstração (atalho documentado pra um trecho que
  nunca roda de verdade), `REFERENCE_IMAGE_TAG` (etiqueta de teste, não dado de domínio), e os
  nomes `frame.png`/`zero.png` (valor de fixture, não produção) — os valores reais (diretório/nome
  de arquivo do pacote guardado) continuam vindo das decisões já tomadas
  ([decisions/0038](<../decisions/0038-carregamento-de-imagem-de-fotograma-na-tela.md>),
  [decisions/0046](<../decisions/0046-armazenamento-do-conteudo-importado.md>)).
- **Overfit nos testes:** nenhuma asserção conferia o conteúdo real da imagem decodificada — uma
  implementação quebrada que sempre decodificasse uma imagem fixa passaria no teste do mesmo jeito.
  Corrigido acrescentando `captureToImage()` e a conferência do pixel de verdade (ver entrada
  anterior). Achado extra do mesmo agente: a afirmação, em `findings.md`, de que o Robolectric usa
  "modo gráfico nativo" por padrão estava imprecisa — o padrão real deste módulo é `LEGACY`
  (nenhum `@GraphicsMode(NATIVE)` nem `robolectric.properties` configurado antes desta tarefa);
  mesmo nesse modo, `ShadowBitmapFactory.decodeByteArray` decodifica de verdade os bytes recebidos
  via `javax.imageio.ImageIO` — confirmado por leitura direta do bytecode de
  `shadows-framework`/`robolectric` 4.16.1, já que nenhuma documentação oficial do Robolectric
  declara esse padrão explicitamente. `findings.md` corrigido pra refletir isso.
- **Cadeia documental:** o item marcado como resolvido em `tasks.md` repetia o mecanismo técnico
  inteiro (`BitmapFactory`, `produceState`, `readFrameImage`) em vez de só apontar pra
  `decisions/0050`, contra a própria regra do projeto de que pendência resolvida vira só ponteiro
  pra ADR — reintroduzindo exatamente o problema que uma entrada vizinha, no changelog imediatamente
  anterior do mesmo arquivo, já tinha corrigido. Corrigido, trim pro ponteiro. Ponto de julgamento
  levantado pelo mesmo agente — `pitfalls.md` nunca tinha sido tocado nesta tarefa, por ser a
  primeira vez que o módulo decodifica pixel de verdade sob Robolectric — resolvido como achado
  real, pela armadilha registrada na entrada anterior.
- Confirmado, antes de aplicar qualquer correção, que nenhum arquivo tinha ficado solto no
  repositório por causa da investigação do agente de overfit.
- Suíte completa rodada de novo depois de todas as correções, `BUILD SUCCESSFUL`.

### <a id="2026-12-20-pesquisa-do-mecanismo-de-exportar-relatorio-sob-demanda"></a>2026-12-20 — Pesquisa do novo mecanismo de exportar relatório sob demanda, substituindo o salvamento automático

**Levou a:** [decisions/0054-exportar-relatorio-somente-sob-pedido-da-pessoa.md](<../decisions/0054-exportar-relatorio-somente-sob-pedido-da-pessoa.md>)

*Resumo simples:* a pendência já registrada em `tasks.md` ("Ligar os botões de exportar/compartilhar
da tela de Resultado...") ganhou, no meio do caminho, uma mudança bem maior do que só ligar os
botões já existentes: abandonar de vez o salvamento automático de `decisions/0019`, trocando por um
botão único de exportar (formato escolhido numa janela, vindo de dado, não fixo no código) e um
aviso — nunca um bloqueio — antes de sair sem ter exportado nada. A primeira rodada de pesquisa
partiu, por engano, de uma resposta já escolhida (confirmar que "a janela de salvar como do
sistema" era a ferramenta certa) em vez do problema em si — apontado como erro de método antes de
qualquer decisão nascer dali, refeito do zero numa segunda rodada.

*Detalhe técnico:*
- Primeira tentativa de pesquisa, descartada: buscas já formuladas citando `ACTION_CREATE_DOCUMENT`
  e "Material Design dialog" pelo nome, em vez de perguntar, de forma neutra, o que de fato
  precisava ser resolvido.
- Segunda rodada, a partir do problema real ("como garantir que sempre sobre algo recuperável
  depois, sem o aplicativo escrever nada sozinho"):
  1. Comparação oficial entre `ACTION_CREATE_DOCUMENT` ("salvar como", a pessoa escolhe onde um
     arquivo novo mora) e `ACTION_SEND` (entregar pronto pra outro aplicativo) — confirmado que são
     mecanismos complementares, nunca um substituindo o outro (GOOGLE, [s.d.]a, [s.d.]c). Achado que
     corrigiu uma suposição errada no meio do caminho: escrever direto na pasta pública "Downloads"
     não exige nenhuma das duas janelas — já é permitido sem pedir permissão, desde o Android 10
     (GOOGLE, [s.d.]b) — então o mecanismo de escrita já testado em `decisions/0019` não precisa
     trocar, só o momento em que ele dispara.
  2. Escrita automática dentro da área privada do próprio aplicativo (sem pedir nada) confirmada,
     com fonte oficial, como livre de permissão e fora do tipo de risco que a regra de privacidade
     do Android (armazenamento com escopo) existe pra evitar (GOOGLE, [s.d.]d) — considerada como
     uma segunda camada de segurança, adiada por exigir uma tela nova de histórico dentro do NEXO,
     fora do tamanho desta mudança.
  3. O que fazer quando a pessoa tenta sair sem ter exportado nada: fonte reconhecida (Nielsen
     Norman Group, já citada em `decisions/0032`/`decisions/0036`) recomenda avisar, nunca travar de
     vez — travar é tratado como pior do que deixar a pessoa ir embora sem salvar (NIELSEN NORMAN
     GROUP, [s.d.]a); a opção segura deve ficar em destaque, a opção que perde o trabalho deve ficar
     secundária, discreta (NIELSEN NORMAN GROUP, [s.d.]b).
  4. Checagem sem fonte externa, só de leitura da própria estrutura já decidida deste módulo: qual
     tela cobre, sem exceção, as duas formas de uma sessão terminar (abandonada no meio, ou
     concluída normal)? A tela de confirmação de saída (`DA-RET-15`) só cobre a primeira; a tela de
     Resultado (`DA-RET-14`) é a única que cobre as duas, confirmado contra a tabela de encadeamento
     de `architecture.md, Ponto de entrada real (MotorApp)` — por isso o aviso do ponto 3 mora ali,
     nunca na tela de confirmação de saída, correção de uma primeira sugestão que tinha emparelhado
     o aviso com a tela errada.
- Nenhuma mudança de código feita nesta investigação — decisão registrada em `decisions/0054`;
  escrever o botão, a janela de formato e o aviso de saída seguem como pendência em `tasks.md`.

### <a id="2026-12-20-comparacao-com-implementacao-paralela-em-outra-branch"></a>2026-12-20 — Comparação com implementação paralela da mesma pendência, em outra branch

**Levou a:** [decisions/0054](<../decisions/0054-exportar-relatorio-somente-sob-pedido-da-pessoa.md>),
nota de acompanhamento

*Resumo simples:* ao preparar o commit da implementação do botão "Exportar", apareceu uma segunda
branch, já enviada ao repositório remoto (`exportar-relatorio-acao-explicita`), atacando a mesma
pendência de forma independente, com desenho próprio e documento de decisão próprio (número e
arquivo diferentes do `decisions/0054` seguido aqui). Duas sessões diferentes resolveram a mesma
pendência ao mesmo tempo, sem uma saber da outra — risco que o fluxo de trabalho deste projeto já
existe pra evitar (branch própria por tarefa), mas que não impede duas tarefas diferentes
escolherem o mesmo assunto. Comparados os dois desenhos, ponto a ponto, antes de decidir o que
manter.

*Detalhe técnico:*
- Descoberto ao rodar `git log --all --graph` antes de reescrever o histórico desta branch (ver
  entrada seguinte) — não fazia parte do plano original desta tarefa, só apareceu nessa checagem de
  segurança já exigida antes de qualquer `rebase`.
- Pontos em que a implementação da outra branch estava mais completa ou melhor fundamentada:
  - Janela de escolha de formato com botão de marcar (uma bolinha por formato), uma opção já vindo
    marcada por padrão, e confirmação separada do toque de seleção — nunca escrever o arquivo ao
    simples toque no nome do formato. Fundamentado em fonte externa real (padrão "Export" do Carbon
    Design System, guia de padrões de tela da IBM, recomendado quando existem de 2 a 5 formatos
    possíveis) e no princípio de divulgação progressiva (Nielsen), já usado neste módulo. A
    implementação original desta tarefa não tinha pré-seleção nem confirmação separada — qualquer
    toque no nome do formato já disparava a escrita.
  - Alternativa descartada, registrada com motivo técnico: abrir a tela nativa do Android de
    "salvar arquivo" como a própria janela de escolha — não serve porque essa tela não deixa a
    pessoa escolher o formato dentro dela.
- Pontos em que a implementação original desta tarefa estava mais completa ou mais correta:
  - A lista de formatos, na outra branch, continuava escrita à mão dentro do próprio Composable
    (duas opções fixas, "CSV (planilha)"/"PDF (documento)", e dois parâmetros `onExportCsv`/
    `onExportPdf` separados) — contraria o ponto 2 da Decisão de `decisions/0054` ("lista de
    formatos vem de dado, nunca fixa na própria janela"), que esta tarefa já cumpria com
    `ReportFormat.entries` desde a primeira versão.
  - O aviso de saída sem ter exportado nem compartilhado (ponto 4 da Decisão) não existe na outra
    branch — só o botão único "Exportar" e a janela de formato foram feitos lá, sem o aviso.
- Resolvido adotando o padrão de interação (botão de marcar, pré-seleção, confirmação) da outra
  branch, mantendo a lista vinda de dado e o aviso de saída já implementados aqui — nenhuma das
  duas sozinha cobria tudo que `decisions/0054` já exige. `ReportFormat` ganha também `extension`/
  `mimeType` como dado próprio (não existia em nenhuma das duas implementações originais),
  consolidando tudo que é "dado sobre o formato" num lugar só.
- A outra branch nunca teve a parte de configuração de ganchos do módulo de conformidade misturada
  no commit (diferente desta, ver entrada seguinte) — mas isso é assunto de outra tarefa, não desta
  comparação.

### <a id="2026-12-20-remocao-de-commits-de-configuracao-de-ganchos-fora-de-escopo"></a>2026-12-20 — Remoção de dois commits de configuração de ganchos, fora do escopo desta tarefa

**Levou a:** histórico desta branch reescrito (`git rebase --onto`), sem achado de documento

*Resumo simples:* esta branch já tinha, antes de qualquer trabalho desta tarefa começar, dois
commits que alteravam `.claude/CLAUDE.md` com a configuração do módulo de conformidade (ferramenta
externa, com repositório próprio, fora deste projeto) — conteúdo que nunca foi versionado neste
projeto e não deveria estar aqui. Confirmado que esta branch nunca tinha sido enviada ao
repositório remoto antes, então reescrever o histórico local é seguro (mesma regra já registrada no
`CLAUDE.md` da raiz, seção "Histórico do git").

*Detalhe técnico:*
- `git log --all --graph` mostrou os dois commits (`2dac05c`, `f9afd16`) entre o ponto em que esta
  branch nasceu (`157b54b`, mesmo topo de `develop`) e o commit da implementação desta tarefa.
- `git ls-remote origin ligar-botoes-exportar-resultado` não devolveu nada — confirma que a branch
  nunca foi enviada, sem risco de divergir de uma cópia já pública.
- Resolvido com `git rebase --onto 157b54b f9afd16 ligar-botoes-exportar-resultado` — remove os dois
  commits do meio do histórico, recriando só o commit da implementação em cima do topo real de
  `develop`.
- A configuração de ganchos em si continua existindo e funcionando só nesta máquina, fora do
  controle de versão deste projeto — não é responsabilidade desta tarefa decidir onde ela mora de
  verdade (já existe outra tarefa, em outra worktree, cuidando disso).

### <a id="2026-12-21-releitura-da-lacuna-deixada-por-decisions-0054"></a>2026-12-21 — Releitura da lacuna deixada por `decisions/0054` contra `EI-REG-05`/`EI-REG-06`

**Levou a:** [decisions/0055-copia-automatica-escondida-do-relatorio-mais-recente.md](<../decisions/0055-copia-automatica-escondida-do-relatorio-mais-recente.md>)

*Resumo simples:* a pendência "Avaliar guardar uma cópia automática do relatório... com uma tela
de histórico" presumia, desde que foi escrita em `decisions/0054`, que fechar a lacuna contra
`EI-REG-05`/`EI-REG-06` exigia uma tela nova inteira. Reler o texto exato da exigência, e comparar
com uma decisão já aceita deste mesmo módulo, mostrou que o tamanho real do que falta é bem menor.

*Detalhe técnico:*
- Primeiro passo, antes de decidir qualquer coisa: reler `decisions/0054` e `decisions/0019` por
  completo, sem presumir que a pendência registrada ali já estava certa no tamanho. `decisions/0054`
  já registra, no próprio texto, que a troca do salvamento automático pelo pedido explícito "cria uma
  tensão real" com `EI-REG-05`/`EI-REG-06`, e que a cópia automática "não foi descartada por não
  funcionar, só adiada... fica registrada como possibilidade futura... não decidida aqui" — ou seja,
  a pendência nunca foi "já resolvida pelo aviso", como uma leitura rápida poderia sugerir.
- `EI-REG-06` ("Especificação", seção 6.13), lido ao pé da letra, fala no singular — "o próprio
  relatório", "quantas vezes quiser" — sobre reabrir o relatório *daquela sessão*, nunca uma lista de
  sessões passadas. Checado contra os quatro documentos da cascata (Conceito, Requisitos,
  Especificação, Projeto Arquitetônico): nenhum deles menciona histórico de mais de uma sessão.
  Conclusão: a "tela de histórico" que `decisions/0054` presumiu necessária nunca foi exigida por
  nenhum documento aprovado — só não perder a sessão mais recente.
- Checada a preocupação de privacidade que motivaria hesitar em guardar uma cópia que a pessoa não
  pediu (o lado oposto da tensão, levantado antes de confirmar que havia mesmo uma tensão real):
  `EI-REG-04` já exige que o dado do próprio jogo seja sempre registrado, com ou sem consentimento de
  identificação; `EI-REG-08` já garante que qualquer dado da pessoa, nesse mesmo aparelho, fica sob o
  controle de exclusão dela. Guardar mais uma cópia, no mesmo aparelho, sob o mesmo controle, não
  introduz risco novo — a tensão inicialmente levantada já estava coberta por regra existente.
- A peça técnica que faltava (guardar algo sozinho, sem pedir nada, numa área que só o aplicativo
  acessa) já existe e já foi testada em `decisions/0046`, pro pacote de conteúdo importado — reaproveitada
  aqui pro relatório, sem pesquisa nova. Por essa razão, e pela anterior, nenhuma pesquisa externa foi
  aberta nesta investigação — a resposta já estava nos próprios documentos aprovados e numa decisão já
  aceita deste módulo.
- Nenhuma mudança de código feita nesta investigação — decisão registrada em `decisions/0055`;
  escrever o código em si segue como pendência em `tasks.md`.

### <a id="2026-12-27-peca-lida-com-a-referencia-a-mostra-pesquisa-so-em-documento"></a>2026-12-27 — Peça lida com a referência à mostra: pesquisa só em documento, antes de desenhar a correção

**Levou a:** [architecture.md, Ligação com o núcleo do motor](<architecture.md#ligação-com-o-núcleo-do-motor>),
[findings.md#2026-12-27-prototipo-navegavel-tambem-para-na-referencia](<findings.md#2026-12-27-prototipo-navegavel-tambem-para-na-referencia>)
e [tasks.md, Em aberto](<tasks.md#em-aberto>) (três pendências novas)

*Resumo simples:* antes de desenhar como o aplicativo deve tratar uma peça lida enquanto a
referência está na tela, a pergunta foi respondida só com documento — nunca com o código, cuja
diferença em relação à regra já estava confirmada, por leitura de código, no
[achado de 22-12-2026](<findings.md#2026-12-22-peca-lida-com-a-referencia-a-mostra-e-ignorada>).
Os documentos aprovados já respondem: a peça lida nesse momento é uma tentativa de verdade, igual
a uma peça lida com "aguardando tentativa" na tela. A mesma leitura revelou dois pontos vizinhos
que nenhum documento fecha, e um protótipo parado no mesmo lugar que o aplicativo.

*Detalhe técnico:*
- Leitura completa, antes de qualquer conclusão: os cinco documentos da cascata aprovada,
  `architecture.md`, `findings.md`, `pitfalls.md`, `tasks.md`, todas as ADRs do módulo
  (`decisions/0001` a `0056`, mais o índice), `schemas/` e a pasta `design/` (`wireframe.md`,
  `avaliacao-heuristica.md`, `prototipo-navegavel.html`/`.js`). Dois arquivos de código
  (`SessionViewModel.kt`, `SessionUiState.kt`) chegaram a ser abertos antes de essa leitura
  terminar — nada visto neles entrou em nenhuma conclusão abaixo, mesma régua já registrada na
  investigação de [17-08-2026](<#2026-08-17-lacuna-na-forma-de-sessionstate-e-dos-tipos-de-content>):
  o que conta é de onde a conclusão nasce, e cada uma abaixo nasce de um documento.
- A peça lida com a referência à mostra é uma tentativa, nunca só um gesto que dispensa a
  referência. [Documento de Conceito](<../../../docs/docs-VMODEL-visao-geral/1 - documento-de-conceito-geral.md>),
  seção 5: a referência é mostrada "antes da primeira peça";
  seção 11: ao seguir pro próximo evento de uma cadeia, "a peça seguinte já é aguardada", com a
  última peça do evento anterior no papel de referência.
  [Especificação](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>):
  EI-VAL-01 (em todo momento
  da sessão em curso "existe exatamente uma posição esperada"); EI-SES-03 ("a sessão começa
  considerando a posição esperada igual ao ponto de início escolhido" — a posição esperada já existe
  com a referência na tela); EI-ENC-02 ("passa a aguardar a peça da primeira posição do próximo
  evento; a referência nesse momento segue EI-SES-04"); EI-VAL-02 ("ao receber uma peça, o motor
  compara seu identificador ao identificador da posição esperada"); EI-INT-03 (cada peça "é tratada
  como tentativa isolada, na ordem em que chegam").
  [decisions/0032](<../decisions/0032-gatilho-de-toque-entre-estados-do-sessionscreen.md>),
  decisão 6: `Reference` e `AwaitingAttempt` "avançam quando uma peça física é lida".
- Leitura considerada e descartada: a primeira peça lida só dispensaria a referência, levando a
  "aguardando tentativa" sem contar como tentativa. Contraria EI-VAL-02 e EI-INT-03 (toda peça
  recebida é comparada; cada uma é uma tentativa) — não é uma alternativa de desenho, é uma leitura
  que o texto aprovado não permite; por isso, nenhuma ADR nova. É a sequência que
  [decisions/0022](<../decisions/0022-conteudo-do-estado-exposto-pelo-viewmodel.md>), Consequências,
  lista ("início de tentativa → `Reference` seguido de `AwaitingAttempt`"), escrita antes de
  decisions/0032 fixar, na decisão 6, que as duas situações só avançam pela peça lida — ver a nota
  de acompanhamento de 27-12-2026 naquela ADR.
- A tentativa feita com a referência à mostra recomeça o relógio de ociosidade:
  [decisions/0024](<../decisions/0024-mecanismo-do-gatilho-de-ociosidade.md>), decisão 2, já fixa
  que ele recomeça em toda chamada de `onPieceRead` que registra uma tentativa de verdade, sem
  exceção por tela.
- Nenhuma das duas telas avança por toque (decisions/0032, decisão 6). O achado de 22-12-2026
  registra que a única passagem da referência pra "aguardando tentativa", no `SessionViewModel`, é
  `onScreenAcknowledged` — o gatilho de toque livre que a mesma ADR (decisões 1 e 2) reserva pras
  situações sem decisão real. O "como construir" em `architecture.md` segue a ADR, não esse caminho.
- Dois pontos vizinhos sem decisão em nenhum documento, cada um com alternativas reais — viram
  pendência própria em `tasks.md`, fora desta correção:
  1. **Botão "Pular peça" e aviso de conexão do leitor na tela de referência.**
     [design/wireframe.md, Tela de jogo — posição dos elementos comuns](<../design/wireframe.md#tela-de-jogo--posição-dos-elementos-comuns>)
     põe os dois só em "aguardando tentativa" (o botão também em "sugestão de estudo"), seguindo
     decisions/0032, itens 2 e 6 — mesma posição citada em
     [architecture.md, Interface](<architecture.md#interface>). O aviso de rádio desligado também
     só existe ali: o campo `disabledRadio` é de `AwaitingAttempt`
     ([decisions/0044](<../decisions/0044-deteccao-de-nfc-bluetooth-desligado-no-aparelho.md>)).
     [design/avaliacao-heuristica.md](<../design/avaliacao-heuristica.md>) (heurística 1) justifica o
     aviso de conexão ali por ser "o único momento em que a pessoa precisa saber se o leitor está
     pronto para receber uma peça" — deixa de ser o único quando a referência também recebe peça. EI-PUL-01 deixa pular disponível "a
     qualquer momento em que uma posição esteja em aberto", e com a referência na tela a posição
     esperada já existe (EI-SES-03). Mostrar os dois ali pode mexer na forma de
     `SessionScreen.Reference`, fixada em
     [decisions/0022](<../decisions/0022-conteudo-do-estado-exposto-pelo-viewmodel.md>).
  2. **Peça lida com outra situação da tela de jogo à mostra** (acerto, negativa, dica, sugestão
     de estudo, resumo, mensagem de pulo). Pelo achado de 22-12-2026, o `SessionViewModel` descarta
     toda leitura fora de "aguardando tentativa". decisions/0032 (itens 1 a 3) fixa como essas
     situações avançam (toque ou botão), mas nenhum documento decide o que acontece com uma peça
     lida enquanto elas estão à mostra; EI-INT-03 e EI-ERR-01 ("o motor não impõe limite de
     tentativas nem tempo mínimo de espera entre uma tentativa e a seguinte") são o ponto de partida
     dessa decisão.
- O protótipo navegável para no mesmo lugar que o aplicativo — achado em
  [findings.md](<findings.md#2026-12-27-prototipo-navegavel-tambem-para-na-referencia>), não
  repetido aqui.

### <a id="2026-12-27-teste-num-aparelho-de-verdade-e-leitura-do-codigo-que-liga-o-nfc"></a>2026-12-27 — Teste num aparelho de verdade e leitura do código que liga o NFC à sessão

**Levou a:** [findings.md#2026-12-27-sem-a-permissao-de-bluetooth-a-leitura-por-nfc-nao-chega-na-sessao](<findings.md#2026-12-27-sem-a-permissao-de-bluetooth-a-leitura-por-nfc-nao-chega-na-sessao>),
[findings.md#2026-12-27-no-android-16-o-topo-das-telas-fica-por-baixo-da-barra-de-status](<findings.md#2026-12-27-no-android-16-o-topo-das-telas-fica-por-baixo-da-barra-de-status>),
[findings.md#2026-12-27-textos-e-icone-de-pausa-escuros-sobre-o-fundo-escuro](<findings.md#2026-12-27-textos-e-icone-de-pausa-escuros-sobre-o-fundo-escuro>)
e [findings.md#2026-12-27-com-a-referencia-a-mostra-o-aviso-de-nfc-desligado-nao-aparece](<findings.md#2026-12-27-com-a-referencia-a-mostra-o-aviso-de-nfc-desligado-nao-aparece>)

*Resumo simples:* com a suíte de testes automáticos passando, o aplicativo foi instalado num
celular de verdade, e uma sessão real foi jogada com um cartão de aproximação no lugar da peça. A
peça lida com a referência na tela contou como tentativa e chegou ao Resultado. O mesmo teste
mostrou problemas de tela, e a falta de um aviso levou a ler o código que liga o NFC à sessão.

*Detalhe técnico:*
- Suíte: `gradlew :core:test :app:testDebugUnitTest :app:assembleDebug`, sem falha antes da
  mudança e, depois dela, com `--rerun-tasks`
  ([pitfalls.md](<pitfalls.md#2026-12-19-gradle-up-to-date-nao-confiavel-nesta-maquina>)),
  `BUILD SUCCESSFUL`. Rodada contra o código de antes da mudança, `SessionViewModelTest.kt` teve
  oito falhas, todas em testes que dependem dela — eles conferem o comportamento novo, não o que o
  código já fazia.
- Aparelho: Samsung Galaxy S21 FE (SM-G990E), Android 16, ligado pela depuração sem fio do Android
  (`adb pair`, `adb connect`). O instalável de depuração foi copiado pro aparelho e instalado ali
  mesmo (`pm install`) — a instalação direta (`adb install`) caía no meio da transferência. Um
  pacote de conteúdo de teste foi importado pela tela Importar conteúdo ("Pacote aceito").
- Sessão real: referência na tela, NFC desligado no aparelho, nenhum aviso. Com o NFC ligado à mão,
  um cartão de aproximação encostado, cuja etiqueta não é a esperada, levou à negativa "Essa peça
  não é a próxima da sequência."; tocar nela levou a "aguardando tentativa", com "Pular peça".
  Saída confirmada; o Resultado mostrou "Erros: 1", "Pulos: 0", "Pausas: 0". Registro do aparelho
  (`adb logcat`) sem nenhuma falha do aplicativo.
- Capturas de tela tiradas do próprio aparelho (`adb exec-out screencap`) mostraram o topo das
  telas por baixo da barra de status (tocar em "Sair" exigiu mais de uma tentativa) e textos
  escuros no tema escuro.
- A falta de aviso com o NFC desligado levou a ler `MotorApp.kt` e `MainActivity.kt`:
  `onGameSessionActivated`, que grava em `MainActivity` os ouvintes de peça lida e de rádio, só é
  chamado com a permissão de Bluetooth concedida — o caminho por NFC também depende dessa
  permissão. A falta do aviso na referência vem de outro ponto: o aviso de rádio desligado só
  existe em "aguardando tentativa"
  ([decisions/0044](<../decisions/0044-deteccao-de-nfc-bluetooth-desligado-no-aparelho.md>)).
- Ao final, o aparelho ficou como antes: aplicativo desinstalado, pacote de teste apagado,
  depuração sem fio desconectada.

### <a id="2026-12-27-implementacao-de-decisions-0057"></a>2026-12-27 — Implementação de decisions/0057: o retorno do pedido de permissão e até quando a sessão recebe a peça lida

**Levou a:** [findings.md#2026-12-27-pedido-de-permissao-de-bluetooth-interrompido-contava-como-concedido](<findings.md#2026-12-27-pedido-de-permissao-de-bluetooth-interrompido-contava-como-concedido>)
e [findings.md#2026-12-27-com-a-sessao-pausada-a-peca-lida-continua-chegando-a-sessao](<findings.md#2026-12-27-com-a-sessao-pausada-a-peca-lida-continua-chegando-a-sessao>)

*Resumo simples:* ao separar a ligação da leitura por NFC da ligação do acessório por Bluetooth
([decisions/0057](<../decisions/0057-ligacao-do-nfc-separada-da-ligacao-do-bluetooth.md>)), dois
pontos vizinhos foram lidos com atenção: como o aplicativo entende a resposta do pedido de
permissão de Bluetooth, e até quando uma sessão continua ligada à leitura de peça. O primeiro tinha
um erro; o segundo, uma lacuna de desenho com a sessão pausada.

*Detalhe técnico:*
- Retorno do pedido: `MotorApp.kt` lia o mapa devolvido pelo pedido (`results.values.all { it }`).
  Três fontes oficiais, cada uma lida na própria fonte e cobrindo um passo:
  1. Referência de `ActivityCompat.OnRequestPermissionsResultCallback` (Android Developers,
     `developer.android.com`, acesso em 27 dez. 2026): "It is possible that the permissions
     request interaction with the user is interrupted. In this case you will receive empty
     permissions and results arrays which should be treated as a cancellation" — em tradução
     livre, o pedido pode ser interrompido, e aí as duas listas chegam vazias, a tratar como
     cancelamento.
  2. Código-fonte de `ActivityResultContracts.RequestMultiplePermissions` (AndroidX,
     `android.googlesource.com`, ramo `androidx-main`, acesso em 27 dez. 2026): `parseResult` monta
     o mapa com `permissions.filterNotNull().zip(grantState).toMap()` — duas listas vazias dão
     mapa vazio.
  3. Referência de `all` na biblioteca padrão do Kotlin (`kotlinlang.org`, acesso em 27 dez.
     2026): "if the map contains no entries, the function returns `true`" — sobre um mapa vazio,
     `all` devolve verdadeiro.
  Juntas, as três mostram que um pedido interrompido ligava o acessório sem permissão nenhuma. A
  checagem já usada antes do pedido (`hasBluetoothPermissions`) responde certo também no retorno
  dele — sem alternativa real a comparar, por isso sem ADR.
- Até quando a sessão recebe a peça: com a leitura por NFC ligada sem depender da permissão de
  Bluetooth, ela segue a mesma `activeSession` que o acessório — por isso lidos, em `MotorApp.kt`,
  os pontos onde `activeSession` muda
  ([decisions/0052](<../decisions/0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md>), ponto
  3), `onPieceRead` (`SessionViewModel.kt`) e `recordAttempt`
  (`core/session/SessionTransitions.kt`). O que a leitura mostrou sobre a sessão pausada: achado em
  [findings.md](<findings.md#2026-12-27-com-a-sessao-pausada-a-peca-lida-continua-chegando-a-sessao>),
  não repetido aqui; sobre as saídas da sessão, a
  [entrada seguinte](<#2026-12-28-codigo-anterior-a-decisions-0057-saidas-da-sessao-e-pontos-vizinhos>).
- Testes: cada asserção nasce de um ponto de decisions/0057, de
  [decisions/0053](<../decisions/0053-mecanismo-de-pedido-de-permissao-de-bluetooth.md>), de
  decisions/0052 ou de decisions/0018, citado no próprio teste, e confere um efeito visível — a
  sequência das quatro ligações e a mesma sessão recebendo as duas leituras (`MotorAppTest.kt`); a
  peça encostada ou notificada pelo acessório que chega ao ouvinte, o estado do NFC avisado e o
  vínculo do `Service` (`MainActivityTest.kt`); a peça encostada que chega ao Resultado, pela
  `MainActivity` de verdade (`MainActivityMotorAppTest.kt`); a lista de permissões de cada versão do
  Android (`BluetoothPermissionsTest.kt`) —, nunca um valor interno.
- Suíte: `gradlew :core:test :app:testDebugUnitTest :app:assembleDebug --rerun-tasks`, `BUILD
  SUCCESSFUL`, antes e depois da mudança.

### <a id="2026-12-28-codigo-anterior-a-decisions-0057-saidas-da-sessao-e-pontos-vizinhos"></a>2026-12-28 — Código anterior a decisions/0057: as saídas da sessão e três pontos vizinhos

**Levou a:** [findings.md#2026-12-28-depois-de-sair-ou-de-terminar-a-sessao-continuava-recebendo-a-peca-lida](<findings.md#2026-12-28-depois-de-sair-ou-de-terminar-a-sessao-continuava-recebendo-a-peca-lida>),
[findings.md#2026-12-28-a-peca-lida-por-nfc-chega-a-sessao-fora-da-linha-principal-do-aplicativo](<findings.md#2026-12-28-a-peca-lida-por-nfc-chega-a-sessao-fora-da-linha-principal-do-aplicativo>),
[findings.md#2026-12-28-girar-o-aparelho-no-meio-de-uma-sessao-perde-a-sessao](<findings.md#2026-12-28-girar-o-aparelho-no-meio-de-uma-sessao-perde-a-sessao>)
e [findings.md#2026-12-28-sair-da-sessao-na-sessao-pausada-nao-pede-confirmacao-nem-gera-o-relatorio](<findings.md#2026-12-28-sair-da-sessao-na-sessao-pausada-nao-pede-confirmacao-nem-gera-o-relatorio>)

*Resumo simples:* quatro pontos do código que já existia antes desta tarefa, todos ligados a como
a peça lida chega à sessão e a quando a sessão termina, foram conferidos contra os documentos
aprovados e contra fontes oficiais do Android, lidas na própria fonte. Um quinto ponto, conferido
do mesmo jeito, não se confirmou.

*Detalhe técnico:*
- Saídas da sessão:
  [decisions/0052](<../decisions/0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md>),
  Decisão, ponto 3, já fixa que a ligação se desfaz em "toda saída da tela de jogo (sair, terminar
  sem próximo evento, voltar à Navegação)". Só o tempo na Sessão pausada fica sem regra, porque
  "Retomar" depende da sessão em memória. Onde o código de decisions/0052 divergia dessa regra:
  achado em findings.md.
- Linha de execução da peça lida — três fontes oficiais, lidas na própria fonte (acesso em 28 dez.
  2026):
  1. `NfcActivityManager.java` (Android Open Source Project, `packages/modules/Nfc`, ramo `main`):
     "public final class NfcActivityManager extends IAppCallback.Stub"; `onTagDiscovered` chama
     "callback.onTagDiscovered(tag);" direto, sem `Handler`.
  2. Guia de AIDL (Android Developers): "Calls from a remote process are dispatched from a thread
     pool the platform maintains inside your own process. Be prepared for incoming calls from unknown
     threads, with multiple calls happening at the same time." — em tradução livre, a chamada vinda
     de outro processo chega por um conjunto de linhas de execução do próprio aplicativo, nunca
     garantidamente pela principal.
  3. Referência de `BluetoothDevice` (Android Developers), parâmetro `handler` de `connectGatt`: "If
     `null`, callbacks will happen on an un-specified background thread". A versão de três
     parâmetros, a usada em `BleAccessoryService`, não diz nada sobre linha de execução.
  As duas primeiras, juntas, mostram que o retorno do modo leitor de NFC chega fora da linha
  principal; a terceira deixa o caminho do acessório provável, sem confirmação na fonte.
- Tela recriada: lidos `AndroidManifest.xml`, `MotorApp.kt`, `SessionViewModel.kt` e
  `SessionConfigurationBuilder.kt` (`idleThresholdMillisFrom`) — o encadeamento completo está no
  achado.
- "Sair da sessão" na Sessão pausada: lidos `PausedSessionScreen.kt` e `MotorApp.kt`, conferidos
  contra EI-PAU-03/EI-PAU-04 e DA-RET-14/DA-RET-15;
  [decisions/0040](<../decisions/0040-mecanismo-de-navegacao-entre-telas-do-motor.md>) só decide o
  mecanismo de troca de tela, sem tratar de confirmação nem de relatório.
- Não confirmado: dois toques seguidos em "Permitir Bluetooth" fariam o cancelamento do segundo
  pedido consumir a resposta do primeiro. Código-fonte de `ActivityResultRegistry.kt` (AndroidX,
  ramo `androidx-main`, acesso em 28 dez. 2026): "private val launchedKeys =
  mutableListOf<String>()" — cada lançamento acrescenta uma ocorrência (`launchedKeys.add(key)`) e
  cada resposta tira uma (`launchedKeys.remove(key)`), então a resposta do primeiro pedido ainda
  chega ao retorno. Sem achado.

### <a id="2026-12-28-ociosidade-numa-sessao-real-sem-nada-mudar-na-tela"></a>2026-12-28 — Ociosidade numa sessão real: a sessão marcada como pausada sem nada mudar na tela

**Levou a:** [findings.md#2026-12-28-a-ociosidade-marca-a-sessao-como-pausada-sem-mudar-a-tela-de-jogo](<findings.md#2026-12-28-a-ociosidade-marca-a-sessao-como-pausada-sem-mudar-a-tela-de-jogo>)

*Resumo simples:* numa sessão real, jogada num celular de verdade, o Resultado mostrou uma pausa,
sem o botão de pausar ter sido tocado. O registro da própria sessão mostrou que foi a ociosidade —
e que, depois dela, a tela de jogo continuou igual e a peça seguinte contou como tentativa. A
leitura do código explica por quê.

*Detalhe técnico:*
- Sessão: no mesmo celular do
  [teste de 27-12-2026](<#2026-12-27-teste-num-aparelho-de-verdade-e-leitura-do-codigo-que-liga-o-nfc>)
  (Samsung Galaxy S21 FE, Android 16), com um pacote de conteúdo de teste de um evento só, "Tempo
  de ociosidade" de 600 segundos e o botão de pausar sem ser tocado. A tela não foi acompanhada o
  tempo todo. Resultado: "Erros: 1", "Pulos: 0", "Pausas: 1".
- Registro da sessão: a cópia escondida do relatório (`relatorio-pendente.json`, área privada do
  aplicativo, copiada com `adb exec-out run-as`) tem dois acontecimentos — `WentIdle` às 15:23:30,
  600 segundos depois do começo da sessão, sem nenhuma tentativa até ali; e `AttemptRejected` às
  15:27:23, a peça encostada (um cartão de aproximação, sem relação com as peças do pacote).
- Registro do aparelho (`adb logcat`, `PowerManagerService`): a tela apagou sozinha às 15:24:17,
  por tempo sem uso (`screenOffTimeout=600000`) — 47 segundos depois da ociosidade, então a pausa
  veio dela, não da tela apagando —, e acendeu às 15:27:18.
- Captura de tela (`adb exec-out screencap`) de 15:27: a tela de jogo, com a negativa "Essa peça
  não é a próxima da sequência.", não a Sessão pausada.
- Lidos então [decisions/0024](<../decisions/0024-mecanismo-do-gatilho-de-ociosidade.md>),
  `SessionViewModel.kt` e `MotorApp.kt`: o que mostram está no achado, não repetido aqui.

### <a id="2026-12-29-verificacao-dos-testes-de-decisions-0059-e-0060-com-erros-plantados"></a>2026-12-29 — Verificação dos testes de decisions/0059 e de decisions/0060 com erros plantados a partir das regras

**Levou a:** [findings.md#2026-12-29-um-teste-de-motorapptest-falhou-uma-vez-com-erro-de-linha-de-execucao-do-compose](<findings.md#2026-12-29-um-teste-de-motorapptest-falhou-uma-vez-com-erro-de-linha-de-execucao-do-compose>)
e [pitfalls.md#2026-12-29-rodadas-seguidas-de-teste-podem-esgotar-o-tmp-nesta-maquina](<pitfalls.md#2026-12-29-rodadas-seguidas-de-teste-podem-esgotar-o-tmp-nesta-maquina>)

*Resumo simples:* pra saber se os testes de
[decisions/0059](<../decisions/0059-sessao-pausada-ignora-a-peca-lida.md>) e
[decisions/0060](<../decisions/0060-ociosidade-leva-a-tela-de-sessao-pausada.md>) provam as regras
das duas decisões — e não só repetem o que o código já faz —, cada regra recebe um erro plantado
de propósito no código, um por rodada, desfeito logo depois, e os testes rodam contra ele. A lista
de erros sai das regras, nunca dos testes. Todo erro que muda algo visível derruba pelo menos um
teste.

*Detalhe técnico:*
- Ao desenhar as duas decisões (28-12-2026), o "Retomar" da Sessão pausada e o protótipo navegável
  foram lidos contra RF-PAU-01 e EI-PAU-06: o que a leitura mostrou está em
  [findings.md, "Retomar"](<findings.md#2026-12-28-retomar-com-a-sessao-na-memoria-nao-tirava-a-sessao-da-pausa>)
  e em
  [findings.md, protótipo](<findings.md#2026-12-28-prototipo-navegavel-sem-o-caminho-da-ociosidade>),
  não repetido aqui.
- Lista de erros: montada a partir do texto das duas decisões, antes de abrir os testes — pra cada
  regra, o erro mais provável de alguém cometer ao escrever o código, às vezes mais de um (como "só
  a pausa pelo botão ignora a peça" e "só a ociosidade ignora a peça", pra regra que vale "pelo
  botão ou pela ociosidade"): 36 erros, nos dois arquivos de código (`SessionViewModel.kt` e
  `MotorApp.kt`).
- Um erro por rodada, pra que cada falha aponte uma regra só e um erro não esconda outro. Cada erro
  é aplicado e desfeito logo depois — por edição direta, ou por `git apply` e `git apply -R` no
  mesmo comando dos testes —, com a impressão digital dos dois arquivos (`git hash-object`)
  conferida depois de cada rodada contra a de antes da primeira.
- Compilação forçada a cada rodada (`:app:compileDebugKotlin --rerun`,
  `:app:testDebugUnitTest --rerun`), pela
  [armadilha do Gradle nesta máquina](<pitfalls.md#2026-12-19-gradle-up-to-date-nao-confiavel-nesta-maquina>);
  a impressão digital depois de aplicar o erro, diferente da original, confirma que a rodada roda
  com ele.
- Cada rodada roda as três classes de teste ligadas ao assunto — a do `SessionViewModel`, a do
  `MotorApp` e a da `MainActivity` com o `MotorApp` —, e a que não derrubar nenhuma delas roda de
  novo com todos os testes do módulo `app`.
- Qual teste prova qual regra está no nome de cada teste, que cita a decisão e o ponto
  (`decisions0059 decisao 3`, por exemplo), em `SessionViewModelTest.kt` e `MotorAppTest.kt`.
- Ficam fora da lista, por não mudarem nada visível: a ordem das duas checagens da decisão 1 de
  decisions/0059; recomeçar o relógio na dica ou na sugestão de estudo, que só aparecem logo
  depois de uma tentativa, no mesmo instante em que ela recomeça o relógio; "Retomar" chamar a
  retomada antes ou depois de trocar de tela, mudanças que o Compose aplica juntas; e o botão de
  pausar trocar de tela ele mesmo, além do caminho único de decisions/0060, decisão 3. Um erro da
  lista também não muda nada visível: pausar pelo botão com o pedido de saída aberto — com a
  confirmação de saída na tela, o botão de pausar não existe (`SessionGameScreen.kt`).
- Falha sem nenhuma asserção, por pasta temporária ou por linha de execução do Compose, não conta
  como resultado da rodada: ver
  [pitfalls.md](<pitfalls.md#2026-12-29-rodadas-seguidas-de-teste-podem-esgotar-o-tmp-nesta-maquina>)
  e
  [findings.md](<findings.md#2026-12-29-um-teste-de-motorapptest-falhou-uma-vez-com-erro-de-linha-de-execucao-do-compose>).
- Limite do método: os testes e a lista de erros são da mesma tarefa, e a lista cobre os erros
  mais prováveis de cada regra, não todo erro possível.
- Suíte: `gradlew :core:test :app:testDebugUnitTest :app:assembleDebug --rerun-tasks`,
  `BUILD SUCCESSFUL`, com o código na mesma impressão digital de antes das rodadas.

### <a id="2026-12-30-investigacao-da-falha-isolada-de-motorapptest"></a>2026-12-30 — Investigação da falha isolada de um teste de `MotorAppTest.kt`

**Levou a:** [findings.md#2026-12-30-nos-testes-de-tela-o-trabalho-de-fundo-da-tela-continuava-fora-da-linha-principal](<findings.md#2026-12-30-nos-testes-de-tela-o-trabalho-de-fundo-da-tela-continuava-fora-da-linha-principal>)
e [decisions/0061](<../decisions/0061-testes-de-tela-pela-versao-v2-da-ferramenta-de-teste.md>)

*Resumo simples:* a falha que um teste do aplicativo inteiro teve uma vez, em 29-12-2026 — um erro
de linha de execução errada mexendo na tela, seguido de um erro interno do Compose, sem nenhuma
conferência do teste falhando —, foi investigada lendo o teste, o código que ele percorre e a
própria biblioteca de teste, e rodando de novo o roteiro do teste que falhou. A falha não voltou, e
o caminho exato até o erro não se confirmou. A investigação achou, porém, uma diferença real entre
os testes de tela e o aplicativo de verdade: no jeito de montar o teste usado até então pelo
módulo — o antigo, que a própria biblioteca marca como ultrapassado —, o resto de um trabalho que a tela manda
pra uma linha de fundo continua nessa linha, em vez de voltar pra principal.

*Detalhe técnico:*
- O rastro completo do erro de 29-12-2026 não ficou registrado: o relatório daquela execução morava
  na pasta de build de uma worktree já removida. Do
  [achado de 29-12-2026](<findings.md#2026-12-29-um-teste-de-motorapptest-falhou-uma-vez-com-erro-de-linha-de-execucao-do-compose>)
  sobra só a primeira linha de cada erro.
- Lidos antes de rodar qualquer coisa: o teste (`decisions0057 - sessao que termina com o pedido de
  permissao pendente desliga so a leitura por NFC, e a seguinte liga de novo`, `MotorAppTest.kt`),
  `AppTestSteps.kt`, `ReferenceImageWait.kt`, `MotorApp.kt`, `SessionGameScreen.kt`,
  `ConsentPreference.kt`, `ConsentScreen.kt`, `PausedSessionScreen.kt` e `SessionViewModel.kt`. No
  roteiro desse teste (começar uma sessão, pausar, sair pela Sessão pausada, começar outra), três
  trabalhos saem da linha principal: decodificar a imagem da referência
  (`withContext(Dispatchers.Default)`, `ReferenceContent`), ler a escolha de consentimento
  (`consentChoiceFlow(...).collectAsState`, DataStore) e gravar essa escolha (`saveConsentChoice`,
  dentro de `rememberCoroutineScope().launch`, DataStore). O relógio de ociosidade do
  `SessionViewModel` usa `viewModelScope`, na linha principal.
- Avisos temporários, com o nome da linha de execução, nos três pontos e num `SideEffect` de
  `MotorApp()`, com `MotorAppTest.kt` inteiro rodado (46 testes, todos passando): a composição de
  `MotorApp()` sempre aplicada na linha principal ("SDK 36 Main Thread"); os três trabalhos, muitas
  vezes, seguindo numa linha de fundo ("DefaultDispatcher-worker-N") depois de terminar.
- De onde vem isso: as funções de montar o teste de `androidx.compose.ui.test.junit4` (a versão
  v1), usadas até então pelos nove arquivos de teste de tela. A própria biblioteca, na versão em uso (Compose
  1.12.0), avisa ao compilar: "The v2 APIs use StandardTestDispatcher instead of
  UnconfinedTestDispatcher, which aligns with standard coroutine behavior by queuing tasks rather
  than executing them immediately". Código-fonte da biblioteca (AndroidX, ramo `androidx-main`,
  acesso em 29 dez. 2026), lido na fonte: na v1, o distribuidor da composição é um
  `UnconfinedTestDispatcher` (`createDefaultTestDispatcher`, `ComposeUiTest.android.kt`);
  `ApplyingContinuationInterceptor` aplica as mudanças de estado (`Snapshot.sendApplyNotifications()`)
  logo depois de cada retomada, na linha em que ela aconteceu; `FrameDeferringContinuationInterceptor`
  só segura as retomadas que chegam durante um quadro da tela, as outras seguem na hora. Fora dos
  testes, a composição usa `AndroidUiDispatcher.CurrentThread` (`createLifecycleAwareWindowRecomposer`,
  `WindowRecomposer.android.kt`, mesmo repositório): a retomada volta pra linha da tela.
- Guia oficial de migração (Android Developers, acesso em 29 dez. 2026): na v1, a tarefa "executed
  immediately on the current thread... Unlike production behavior, this immediate execution could
  inadvertently mask real timing issues or race conditions that would occur in a live application";
  "The v1 APIs are deprecated, and it's strongly recommended to migrate to the new APIs".
- Tentativas de reproduzir, com um teste temporário (`ParameterizedRobolectricTestRunner`) repetindo
  o roteiro do teste que falhou — somadas à rodada de `MotorAppTest.kt` inteiro, o roteiro rodou 251
  vezes sem a falha:
  1. 200 repetições, sem mudança nenhuma no código: nenhuma falha.
  2. 50 repetições com uma linha de fundo chamando `Snapshot.sendApplyNotifications()` sem parar,
     durante o roteiro inteiro — amplificação do que a biblioteca já faz de vez em quando: nenhuma
     falha, e a composição de `MotorApp()` sempre aplicada na linha principal. Aplicar as mudanças
     de estado fora da linha principal, sozinho, não leva ao erro.
  3. 5 repetições com uma exceção de entrada e saída forçada logo depois de gravar a escolha de
     consentimento, na linha de fundo — hipótese: uma gravação falhando com o `/tmp` perto de lotar,
     como na [armadilha do mesmo dia](<pitfalls.md#2026-12-29-rodadas-seguidas-de-teste-podem-esgotar-o-tmp-nesta-maquina>):
     o teste falha com a própria `IOException`, rastro limpo, sem o erro de linha errada nem o do
     Compose. Sintoma diferente — hipótese descartada.
- Hipótese que sobra, sem confirmação: no roteiro do teste que falhou, só o ambiente de teste v1 faz
  trabalho da tela seguir fora da linha principal; o caminho dele até o erro de linha errada não foi
  achado.
- Os avisos temporários e a exceção forçada foram desfeitos — `git diff` vazio nos três arquivos de
  código —, e o teste temporário, apagado.
- De passagem, sem ligação confirmada com o `/tmp` lotado: `contentPackageZip`
  (`ContentPackageTestFixtures.kt`) cria um `.zip` em `/tmp` a cada teste que guarda um pacote,
  apagado só quando o processo de teste termina (`deleteOnExit`).

### <a id="2026-12-30-testes-de-tela-na-versao-v2-conferidos-com-erros-plantados"></a>2026-12-30 — Testes de tela na versão v2, conferidos com erros plantados a partir das regras

**Levou a:** [decisions/0061](<../decisions/0061-testes-de-tela-pela-versao-v2-da-ferramenta-de-teste.md>), Consequências

*Resumo simples:* depois de os nove arquivos de teste de tela passarem pra versão v2 da ferramenta
de teste, duas coisas foram conferidas. A primeira: se o resto do trabalho que a tela manda pra uma
linha de fundo passa mesmo a rodar na linha principal do teste — passa. A segunda: se os testes
continuam provando as regras. Na v2, esse resto entra numa fila e só roda quando o teste avança;
uma conferência feita antes da hora poderia passar sem ver um erro. Por isso, seis regras de
decisões já aceitas receberam, cada uma, um erro plantado de propósito no código, um por rodada,
desfeito logo depois. A lista saiu das regras, nunca dos testes. Os seis erros derrubaram pelo
menos um teste cada, numa conferência do próprio teste.

*Detalhe técnico:*
- Todos os testes do módulo `app`, logo depois da troca (`:app:compileDebugKotlin --rerun
  :app:compileDebugUnitTestKotlin --rerun :app:testDebugUnitTest --rerun`): `BUILD SUCCESSFUL`,
  sem nenhuma espera nova em teste nenhum; o aviso de função ultrapassada da v1, dado antes ao
  compilar cada um dos nove arquivos, deixou de aparecer.
- Os avisos temporários da
  [investigação anterior](<#2026-12-30-investigacao-da-falha-isolada-de-motorapptest>), de novo nos
  três pontos e no `SideEffect` de `MotorApp()`, com `MotorAppTest.kt` inteiro rodado na v2: 46
  testes, todos passando; as 492 linhas de aviso mostram a linha principal ("SDK 36 Main Thread"),
  nenhuma uma linha de fundo. Avisos desfeitos depois — `git restore` nos três arquivos de código,
  `git diff` vazio.
- As três regras de decisions/0061 (v2 em todo teste de tela; nenhum distribuidor escolhido à mão;
  espera só pelos meios da ferramenta) dizem como o teste é montado e não mudam nada visível no
  aplicativo: ficam registradas aqui e não entram na lista.
- Lista de erros: tirada do texto das decisões, nunca dos testes. As decisões escolhidas são
  conferidas pelos nove arquivos de teste e dependem de trabalho que a v2 põe na fila — efeito
  disparado pela composição, tarefa lançada pela tela, leitura contínua de dado guardado — ou são
  conferidas por uma ausência, o tipo de conferência que pode passar antes da hora. Pra cada
  regra, o erro mais provável de alguém cometer ao escrever o código:
  1. [decisions/0054](<../decisions/0054-exportar-relatorio-somente-sob-pedido-da-pessoa.md>),
     ponto 2 e nota de 20-12-2026 (só a confirmação separada grava o relatório): tocar no nome do
     formato já exporta. Caíram 2 testes de `ResultScreenTest.kt`, por asserção — "marcar um
     formato sem tocar em Confirmar nao chama onExportFormatSelected" e "marcar PDF e Confirmar
     chama onExportFormatSelected com PDF".
  2. [decisions/0050](<../decisions/0050-acesso-a-imagem-real-pela-tela-de-jogo.md>), pontos 1 e
     2 (a tela mostra a imagem lida do pacote guardado): a tela lê os bytes e mostra uma imagem
     vazia no lugar. Caiu, por asserção, "Reference le a imagem de verdade a partir do caminho do
     fotograma, nunca o texto provisorio" (`SessionGameScreenTest.kt`): esperava o vermelho da
     imagem do pacote, achou quase branco. Caíram também 29 testes de `MotorAppTest.kt`, nenhum
     por asserção: a imagem vazia plantada (`ImageBitmap(1, 1)`) não chega a ser criada no
     ambiente deles (`Bitmap.createBitmap` devolve nulo) — efeito do jeito de plantar, não conta.
  3. [decisions/0060](<../decisions/0060-ociosidade-leva-a-tela-de-sessao-pausada.md>), decisão 3
     (a tela segue o estado da sessão, um caminho só pros dois gatilhos): o botão de pausar troca
     a tela ele mesmo, e a tela deixa de seguir `paused`. Caiu só, por asserção, "decisions0060 -
     pausada pela ociosidade, a sessao vai pra Sessao pausada, ignora a peca lida, e depois de
     Retomar volta a contar" (`MotorAppTest.kt`); os testes do botão de pausar seguiram passando,
     já que nesse erro o botão continua trocando a tela.
  4. [decisions/0057](<../decisions/0057-ligacao-do-nfc-separada-da-ligacao-do-bluetooth.md>),
     ponto 2 (a leitura por NFC liga assim que a sessão existe, sem checagem de permissão
     nenhuma): ligar a leitura por NFC só com a permissão de Bluetooth. Caíram 10 testes: 9 por
     asserção, entre eles "decisions0057 - sem a permissao de Bluetooth, a peca encostada no
     celular conta como tentativa da sessao" (`MainActivityMotorAppTest.kt`, com a `MainActivity`
     de verdade), e 1 por exceção lançada pelo próprio teste (`MotorAppTest.kt`).
  5. [decisions/0057](<../decisions/0057-ligacao-do-nfc-separada-da-ligacao-do-bluetooth.md>),
     ponto 3 (o acessório liga só com a permissão de Bluetooth concedida): ligar o acessório sem
     conferir a permissão. Caíram 9 testes: 4 por asserção — entre eles os dois que conferem uma
     ausência, "decisions0057 - sem permissao e sem recusa anterior, liga a leitura por NFC e pede
     a permissao, sem ligar o acessorio" e "decisions0057 - sem permissao e com recusa anterior,
     liga a leitura por NFC e mostra o aviso, sem ligar o acessorio", o tipo de conferência mais
     exposto a passar antes da hora com a fila da v2 —, 4 por exceção lançada pelo próprio teste
     (`MotorAppTest.kt`) e 1 por exceção no teste com a `MainActivity` de verdade
     (`MainActivityMotorAppTest.kt`).
  6. [decisions/0045](<../decisions/0045-gatilho-de-consentimento-e-importar-conteudo.md>), item 3
     (com a escolha de consentimento lembrada, "Iniciar sessão" vai direto pro jogo): ignorar a
     escolha lembrada. Caiu só, por asserção, "decisions0045 - com escolha lembrada, iniciar
     sessao pula direto pro jogo, sem Consentimento" (`MotorAppTest.kt`).
- Um erro por rodada, aplicado por edição direta e desfeito com `git restore`, com `git diff` vazio
  no código do aplicativo conferido depois de cada rodada. Compilação forçada a cada rodada
  (`:app:compileDebugKotlin --rerun`, `:app:testDebugUnitTest --rerun`), pela
  [armadilha do Gradle nesta máquina](<pitfalls.md#2026-12-19-gradle-up-to-date-nao-confiavel-nesta-maquina>).
- Cada rodada rodou as classes de teste ligadas ao assunto — `ResultScreenTest.kt`,
  `SessionGameScreenTest.kt`, `MotorAppTest.kt` e `MainActivityMotorAppTest.kt`, conforme a regra
  —; todas derrubaram pelo menos um teste ali, sem precisar rodar de novo com todos os testes do
  módulo `app`.
- Falha sem asserção não conta como resultado da rodada — mesmo critério da
  [verificação de 29-12-2026](<#2026-12-29-verificacao-dos-testes-de-decisions-0059-e-0060-com-erros-plantados>).
- Limite do método: a lista cobre o erro mais provável de cada regra escolhida, não todo erro
  possível, nem toda regra conferida pelos nove arquivos de teste.
- Suíte, com o código do aplicativo de novo igual ao guardado no git:
  `gradlew :core:test :app:testDebugUnitTest :app:assembleDebug --rerun-tasks`, `BUILD
  SUCCESSFUL` — 150 testes em `core` e 226 em `app`, nenhuma falha.

## Controle de versão

<!-- uma linha por versão publicada deste documento, mais antiga no
topo -- nunca reescrita, só acrescentada; toda mudança de conteúdo real
do documento sobe a versão (SemVer) e ganha uma linha nova aqui, junto
com o campo Versão da tabela de cabeçalho, que sempre reflete a
última linha desta tabela. Entrada nova em "Investigações" (append,
sem reescrever) também conta como mudança de conteúdo real. -->

| Versão | Data | Alteração | Origem da alteração |
|---|---|---|---|
| 0.1.0 | 12-08-2026 | Criação inicial. | Criação inicial |
| 0.2.0 | 14-08-2026 | Acrescentada a investigação do esqueleto mínimo do módulo `app` (instalação do SDK, pesquisa de versões, duas armadilhas de ferramenta, teste ao vivo no emulador). | Resolução da pendência "Escrever o esqueleto mínimo do módulo `app`" |
| 0.3.0 | 14-08-2026 | Acrescentada a investigação de cobertura de teste dos pacotes `search`, `hierarchy`, `session` e `content` (cinco lacunas encontradas e fechadas com teste novo, sem divergência de comportamento). | Revisão de cobertura de teste, pedido direto |
| 0.4.0 | 14-08-2026 | Acrescentada a investigação do comportamento da busca aproximada com termo vazio, sexto ponto deixado em aberto na investigação anterior. | Resolução de [decisions/0014-busca-aproximada-com-termo-vazio.md](<../decisions/0014-busca-aproximada-com-termo-vazio.md>) |
| 0.5.0 | 15-08-2026 | Acrescentada a investigação da exigência de homologação ANATEL pro acessório leitor (Bluetooth + NFC), com três fontes legais e a norma ISO/IEC/IEEE 29148:2018 como enquadramento metodológico. | Achado revelado durante a pesquisa sobre substituição do chip PN532; pendência nova em `tasks.md` |
| 0.6.0 | 15-08-2026 | Acrescentada a investigação do registro interno de `session` contra EI-REG-01, revelando três lacunas (horário ausente, sugestão de estudo exibida nunca registrada, pausa e ociosidade não distinguíveis). | Preparação pro pacote `report`, que depende desse registro estar completo |
| 0.7.0 | 15-08-2026 | Reordenada a investigação do registro de `session` pra depois da investigação ANATEL (ordem cronológica correta — a de `session` aconteceu depois, não antes, na sequência real de trabalho desta rodada). Acrescentada a investigação de incompatibilidade entre `PdfDocument` e o módulo `core` (Kotlin puro), confirmada ao vivo com `gradlew :app:assembleDebug`. | Preparação pro pacote `report`, correção de ordenação notada durante a revisão |
| 0.8.0 | 16-08-2026 | Acrescentada a investigação de ferramenta de teste pros cinco pontos pendentes do módulo `app` (Bluetooth, NFC, escrita/compartilhamento de arquivo, PDF, `SessionViewModel`). | Resolução da pendência "Decidir ferramenta de teste pro módulo `app`" |
| 0.9.0 | 16-08-2026 | Acrescentada a investigação da implementação do teste de `MainActivity.kt` (NFC) — duas armadilhas de Robolectric encontradas e resolvidas, achado de precisão em `architecture.md` corrigido. | Escrita do primeiro teste real de `BleAccessoryService.kt`/`MainActivity.kt`/`ReportFileWriter.kt`/`ReportShareIntent.kt`/`SessionViewModel.kt` |
| 0.10.0 | 17-08-2026 | Acrescentada a investigação da implementação do teste de `BleAccessoryService.kt` (Bluetooth) — armadilha de Robolectric encontrada e resolvida, achado de precisão em `architecture.md` corrigido. | Escrita do segundo teste real do módulo `app` |
| 0.11.0 | 17-08-2026 | Acrescentada a investigação de teste de `ReportFileWriter.kt`/`ReportShareIntent.kt` — caminho antigo (Android 7 a 9) confirmado não testável com a ferramenta já escolhida, achado registrado; caminho novo testado de verdade (`writeReportCsv`, `buildReportShareIntent`). | Terceiro teste real do módulo `app` escrito e rodado |
| 0.12.0 | 17-08-2026 | Acrescentada a investigação da lacuna na forma exata de `SessionState`, dos tipos de `content` e do construtor de `SessionViewModel` — duas tentativas de contornar sem ADR própria, feitas e revertidas nesta mesma investigação. | Tentativa de escrever o teste de `SessionViewModel.kt`; pendência nova em `tasks.md` |
| 0.13.0 | 18-08-2026 | Acrescentada a investigação que formaliza a forma de `SessionState`, `content` e do construtor de `SessionViewModel` — releitura completa sem código, mais pesquisa externa nova (guia oficial de arquitetura do Android). | Resolução de [decisions/0026](<../decisions/0026-forma-de-sessionstate-tipos-de-content-e-construtor-do-viewmodel.md>) |
| 0.14.0 | 18-08-2026 | Acrescentada a investigação da escrita do teste de `SessionViewModel.kt` — divergência real encontrada ao rodar contra o código, comparação dos dois desenhos de `SessionState`, correção via `decisions/0027`. | Quarto e último teste real do módulo `app` escrito e rodado |
| 0.15.0 | 18-08-2026 | Acrescentada a investigação da combinação do recorte de temas e de eventos numa sessão multi-tema, incluindo as duas leituras corrigidas antes de fechar no desenho certo (conclusão final só apontada, não repetida — está em `decisions/0028`, Contexto) e a tentativa de pesquisa externa pra decisão de reaproveitar `sessionScope`, descartada por não ter fonte no mesmo padrão das demais citações do módulo. | Resolução de [decisions/0028](<../decisions/0028-combinacao-do-recorte-de-temas-e-eventos-numa-sessao.md>) |
| 0.16.0 | 18-08-2026 | Acrescentada a investigação da arquitetura de informação das telas do motor — duas lacunas encontradas ao reler o Documento de Conceito contra os documentos derivados, uma resolvida por citação (mecanismo já existente) e outra confirmada como achado de verdade por leitura de código. | Montagem do passo 1 do método de desenho visual já registrado em `architecture.md`; achado novo em `findings.md` |
| 0.17.0 | 22-08-2026 | Acrescentada a investigação do padrão de navegação hierárquica — decisão apoiada só em lógica interna, tentativa de fonte externa descartada por peso insuficiente, e três pendências de tela que já estavam resolvidas em outros documentos, nunca conectadas antes. | Resolução de [decisions/0030](<../decisions/0030-padrao-de-navegacao-hierarquica-de-conteudo.md>) |
| 0.20.0 | 22-08-2026 | Estendida a mesma investigação: o achado sobre o Grupo B não estava isolado em `tasks.md` — a mesma frase imprecisa se repetia em mais quatro lugares. Critério corrigido: o que separa nota de acompanhamento de correção direta é a data (a informação certa já existia antes daquele texto ser escrito?), não se a worktree já foi mesclada — `decisions/0031` tinha ganhado nota de acompanhamento por engano, corrigido depois de checar a data de verdade. | Auditoria completa por `grep` da frase exata e checagem de data por commit, ao reconciliar esta worktree com `develop` |
| 0.21.0 | 30-08-2026 | Acrescentada a investigação do sistema visual (Material Design), acessibilidade e cor semente — cinco dos sete pontos do passo 3 já decididos em conversa; artigo de psicologia da cor lido por completo e descartado como base de decisão, por pedido explícito do próprio artigo; seis combinações de cor semente comparadas numa página própria, escolha entre duas delas ainda em aberto. | Pesquisa pro passo 3 do método de desenho visual já registrado em `architecture.md` |
| 0.22.0 | 30-08-2026 | Acrescentadas três entradas: fechamento da escolha da cor semente (com fonte oficial nova sobre orientação de marca do Google), nota de acompanhamento sobre a entrada anterior ter ficado desatualizada, e a reorganização de `wireframe.md`/`cor-semente-candidatas.html` pra uma pasta nova (`design/`). | Resolução de [decisions/0035](<../decisions/0035-sistema-visual-cor-tipografia-forma-contraste.md>); correção estrutural de pasta do módulo |
| 0.23.0 | 30-08-2026 | Acrescentada a auditoria de leitura completa que precedeu a tarefa do protótipo navegável — cinco frases desatualizadas sobre aparência visual encontradas e corrigidas em `concept.md`, `architecture.md` e três ADRs (nota de acompanhamento). | Preparação pra "Montar o protótipo navegável", em `tasks.md` |
| 0.24.0 | 31-08-2026 | Acrescentada a verificação do protótipo navegável depois da revisão de PR — três pontos sem teste de verdade implementados (ramo `hasNextEvent`) ou testados (isolamento do leiaute tablet, clique real no botão "Pular peça" sob o toque-livre), com asserções específicas, não genéricas. | Resposta às decisões do usuário sobre os achados de `/revisar-pr` |
| 0.25.0 | 01-09-2026 | Acrescentada a investigação da escrita de `SessionGameScreen.kt` — três lacunas reais encontradas (carregamento de imagem, forma de `SkipMessage`, fonte de ícone dos controles), nenhuma delas bloqueando a tela de compilar/testar. | Escrita da primeira tela real do módulo `app`; três pendências novas em `tasks.md` |
| 0.26.0 | 01-09-2026 | Acrescentada a investigação da confirmação visual do ponto de entrada real — achado do tema `NoActionBar`, e registro do limite de ambiente do emulador local (três causas de travamento diferentes, nenhuma delas no código do projeto). | Achado [pitfalls.md#2026-09-01-sem-tema-xml-noactionbar-a-barra-nativa-cobre-o-compose](<pitfalls.md#2026-09-01-sem-tema-xml-noactionbar-a-barra-nativa-cobre-o-compose>); pendência nova em `tasks.md` |
| 0.27.0 | 01-09-2026 | Acrescentada a investigação da fonte de ícone oficial pro botão de pausar, via repositório GitHub do Google — reabre e resolve o bloqueio registrado em `decisions/0039`. | Resolução parcial de [decisions/0041](<../decisions/0041-fonte-de-icone-do-botao-de-pausar.md>) |
| 0.28.0 | 03-09-2026 | Acrescentada a investigação de fundamentação em documento, antes de teste, dos quatro pontos apontados por `revisor-testes` — dois seguem pra teste, um vira pendência bloqueada, um vira achado real em `findings.md`. | Achados na revisão de PR (revisor-testes) |
| 0.29.0 | 03-09-2026 | Acrescentada a investigação de fundamentação em documento da segunda rodada de revisão de PR — dois pontos que pareciam simples revelaram divergência real (nome do evento no leiaute compacto, formato da mensagem de pulo com posições não-contíguas). | Achados na revisão de PR (revisor-testes, revisor-visao-de-conjunto) |
| 0.30.0 | 03-09-2026 | Acrescentada a investigação de fundamentação em documento da revisão final de PR — cinco pontos checados, dois viram achado real, dois viram ajuste direto de teste, um confirmado sem necessidade de correção (proporção de layout e recuo de navegação, fora do escopo de `decisions/0035`). | Achados na revisão final de PR (revisor-visao-de-conjunto, revisor-testes, revisor-valores-fixos) |
| 0.31.0 | 04-09-2026 | Acrescentada a investigação da confirmação visual real, contornando o limite de ambiente do emulador registrado em 01-09-2026 — rodar o emulador sem janela (`-no-window`) permitiu ligar o sistema Android e tirar captura de tela real, confirmando a ausência da barra de título nativa. | Resolução da pendência "Confirmar visualmente que a barra de título nativa..." em `tasks.md` |
| 0.32.0 | 12-12-2026 | Licença sai da tabela de cabeçalho e passa a ser um rodapé, gerado pela peça `rodape` da prateleira. | Adoção da peça `rodape` da prateleira |
| 0.33.0 | 15-12-2026 | Acrescentada a investigação da conversão da hierarquia guardada em entradas do acordeão de navegação. | Resolução de [decisions/0048](<../decisions/0048-conversao-da-hierarquia-em-entradas-de-navegacao.md>) |
| 0.34.0 | 16-12-2026 | Acrescentada a investigação da revisão de PR da conversão da hierarquia em entradas de navegação — cinco achados reais, corrigidos direto. | Revisão de PR (`/revisar-pr`, quatro assistentes) |
| 0.35.0 | 16-12-2026 | Acrescentada a investigação que confirma, com teste ao vivo, que o limite do Robolectric com `PdfDocument` (já conhecido) também bloqueia teste de integração de `MotorApp()` depois de ligar `SessionViewModel` de verdade. | Resolução da pendência "Ligar `SessionViewModel` de verdade..." |
| 0.36.0 | 16-12-2026 | Acrescentadas duas investigações: o acesso real da tela de jogo à imagem do fotograma, fechando o ponto 4 de `decisions/0038`; e a revisão de quatro agentes desse mesmo PR (DRY, valores fixos, overfit nos testes, cadeia documental), com três achados reais corrigidos direto. | Resolução de [decisions/0050](<../decisions/0050-acesso-a-imagem-real-pela-tela-de-jogo.md>); revisão de PR (quatro assistentes) |
| 0.37.0 | 20-12-2026 | Acrescentada a investigação do novo mecanismo de exportar relatório sob demanda — primeira rodada de pesquisa descartada por partir de uma resposta já escolhida em vez do problema; segunda rodada, neutra, confirma mecanismo de escrita existente, área privada como alternativa adiada, recomendação de avisar (nunca travar) antes de sair sem exportar, e qual tela cobre as duas formas de a sessão terminar. | Resolução de [decisions/0054](<../decisions/0054-exportar-relatorio-somente-sob-pedido-da-pessoa.md>) |
| 0.38.0 | 20-12-2026 | Acrescentadas duas investigações: comparação com implementação paralela da mesma pendência numa branch diferente (padrão de interação da janela de formato adotado, lista de dado e aviso de saída mantidos); remoção de dois commits de configuração de ganchos, fora do escopo desta tarefa, do histórico desta branch. | Implementação de [decisions/0054](<../decisions/0054-exportar-relatorio-somente-sob-pedido-da-pessoa.md>) |
| 0.39.0 | 21-12-2026 | Acrescentada a releitura da lacuna deixada por `decisions/0054` contra `EI-REG-05`/`EI-REG-06` — texto de `EI-REG-06` lido no singular (reabrir a sessão mais recente, não histórico de várias), preocupação de privacidade já coberta por regra existente, mecanismo de guarda escondida já testado em `decisions/0046`, nenhuma pesquisa externa necessária. | Resolução de [decisions/0055](<../decisions/0055-copia-automatica-escondida-do-relatorio-mais-recente.md>) |
| 0.40.0 | 27-12-2026 | Acrescentadas duas investigações: a pesquisa sobre a peça lida com a referência à mostra, feita a partir dos documentos aprovados — tentativa de verdade, nunca só um gesto que dispensa a referência; dois pontos vizinhos sem decisão viram pendência própria; protótipo navegável parado no mesmo ponto —; e o teste num aparelho de verdade, com a leitura do código que liga o NFC à sessão. Acrescentada a convenção dos códigos citados no documento. | Resolução da pendência "Fazer a peça lida com a referência à mostra contar como tentativa" |
| 0.41.0 | 28-12-2026 | Acrescentadas três investigações: a feita na implementação de decisions/0057 — o retorno do pedido de permissão de Bluetooth, conferido em três fontes oficiais, e até quando a sessão recebe a peça lida —; a do código anterior a ela — as saídas da sessão, já com regra em decisions/0052, e três pontos vizinhos (linha de execução da peça lida, tela recriada, "Sair da sessão" na Sessão pausada), com as fontes oficiais lidas —; e a da ociosidade vista numa sessão real, num celular de verdade, que marca a sessão como pausada sem nada mudar na tela. | Implementação de [decisions/0057](<../decisions/0057-ligacao-do-nfc-separada-da-ligacao-do-bluetooth.md>) |
| 0.42.0 | 29-12-2026 | Acrescentada a verificação dos testes de decisions/0059 e de decisions/0060 com erros plantados a partir das regras das duas ADRs. | Implementação de [decisions/0059](<../decisions/0059-sessao-pausada-ignora-a-peca-lida.md>) e de [decisions/0060](<../decisions/0060-ociosidade-leva-a-tela-de-sessao-pausada.md>) |
| 0.43.0 | 30-12-2026 | Acrescentadas duas investigações: a da falha isolada de um teste de `MotorAppTest.kt` — o jeito antigo de montar o teste de tela (v1) achado como a única diferença de ambiente no roteiro que falhou; três tentativas de reproduzir, nenhuma com o mesmo erro —; e a conferência dos testes de tela na versão v2, com erros plantados a partir de seis regras de cinco decisões. | Pendência "Investigar a falha que um teste de `MotorAppTest.kt` teve uma vez..."; implementação de [decisions/0061](<../decisions/0061-testes-de-tela-pela-versao-v2-da-ferramenta-de-teste.md>) |

Licença: Todos os direitos reservados — ver [LICENSE](../../../LICENSE).
