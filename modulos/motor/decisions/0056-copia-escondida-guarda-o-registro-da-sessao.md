# 0056 — A cópia escondida do relatório guarda o registro da sessão, não o texto pronto

Resumo em linguagem simples: a cópia escondida do relatório mais recente
([decisions/0055](<0055-copia-automatica-escondida-do-relatorio-mais-recente.md>)) guarda o
registro da sessão — a configuração escolhida no início e a lista de tudo o que aconteceu no jogo
— junto com o nome do conteúdo jogado, em vez do texto já pronto da planilha e do documento. É
esse mesmo registro que o fim de uma sessão entrega pra tela de Resultado: os três números da tela
(erros, pulos, pausas) e as duas versões do relatório saem sempre dele, por um caminho só, tanto
na tela de uma sessão que acabou de terminar quanto na tela reaberta ao abrir o aplicativo. Esta
ADR substitui, em `decisions/0055`, a decisão 1 (a forma da cópia) e o momento da gravação fixado
na decisão 2 (quando a cópia é gravada), e, em `decisions/0023`, a forma do parâmetro da decisão 1
(o que o fim da sessão entrega); o resto das duas continua valendo.

Convenção dos códigos citados abaixo:
- `EI-ERR` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.5.
- `EI-REG` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.13.
- `DA-RET` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.6.

**Status:** aceito

**Contexto:**

`decisions/0055`, decisão 1, fixa a cópia escondida como
`PendingReport(csv: String, pdfLines: List<String>)` — o texto que `buildReportCsv`/
`buildReportPdfLines` já montam. A decisão 3 da mesma ADR fixa que a tela reaberta na abertura do
aplicativo é a própria `AppScreen.Result` (`DA-RET-14`), "carregada com aquele relatório".

Essa forma não carrega dois dados que a tela de Resultado usa: os três números que ela mostra
(parâmetros obrigatórios de `ResultScreen`), cada um contado sobre o registro da sessão
(`EI-ERR-02`), e o nome da instância jogada, de onde sai o nome de cada arquivo exportado. Na
abertura do aplicativo não existe sessão em curso de onde tirar nenhum dos dois: a tela reaberta
mostraria "Erros: 0", "Pulos: 0" e "Pausas: 0" mesmo com erros, pulos ou pausas registrados, e os
arquivos exportados ficariam sem o nome da instância.

Três alternativas reais:

1. A cópia guarda o registro da sessão (configuração usada e lista de acontecimentos) e o nome da
   instância; os três números e o texto de cada formato são calculados a partir dele ao reabrir.
2. A cópia mantém o texto pronto e acrescenta o nome da instância e os três números já contados.
3. A cópia mantém o texto pronto e acrescenta só o nome da instância; a tela reaberta não mostra
   os três números.

A alternativa 2 guarda os três números como valor à parte do registro — exatamente o que
`EI-ERR-02` proíbe: "O motor não guarda essa contagem como um valor à parte do registro: ela é
sempre lida a partir dele, para não correr o risco de duas fontes divergentes sobre o mesmo dado".
A alternativa 3 não duplica nada, mas a tela reaberta deixaria de mostrar o que a tela original
mostrou, contra `EI-REG-06` ("continua podendo consultar o mesmo relatório depois") e contra a
própria decisão 3 de `decisions/0055` (a mesma tela, carregada com aquele relatório). A
alternativa 1 atende as duas exigências: o registro é a fonte única dos três números e do texto de
cada formato.

Com a alternativa 1, o registro passa a ser o próprio relatório da sessão — e a forma de entregá-lo
no fim da sessão também pesa. Hoje `onExitConfirmed` entrega o texto já pronto
([decisions/0023](<0023-geracao-do-relatorio-de-saida-antes-de-apagar-a-sessao.md>)). Manter isso
e expor o registro por um caminho à parte faria o mesmo relatório sair por dois caminhos — texto
montado dentro do `SessionViewModel` pra tela de uma sessão que acabou de terminar, registro pra
cópia e pra tela reaberta —, duas fontes pro mesmo conteúdo. Mesmo princípio de fonte única já
aplicado em [decisions/0027](<0027-sessionstate-referencia-o-evento-atual-pelo-nome.md>).

O formato do arquivo não exige escolha nova: o registro (`SessionEvent`) já é gravado em JSON com
`kotlinx.serialization` desde
[decisions/0011](<0011-formato-de-serializacao-do-estado-de-sessao.md>).

**Decisão:**

1. **`PendingReport` é `PendingReport(instanceName: String, configuration: SessionConfiguration,
   log: List<SessionEvent>)`** — substitui a forma da decisão 1 de `decisions/0055`. As três
   funções (`savePendingReport`, `loadPendingReport`, `deletePendingReport`) e o padrão
   `java.io.File` continuam os mesmos. `SessionConfiguration` e `EventConfiguration`
   (`core/report`) ganham `@Serializable`, mesma anotação que `SessionEvent` já tem.

2. **`onExitConfirmed` entrega o registro: `writeReport: (PendingReport) -> Unit`**, no lugar de
   `(csv: String, pdfLines: List<String>) -> Unit` — substitui a forma do parâmetro fixada na
   decisão 1 de `decisions/0023`. A garantia de ordem daquela ADR não muda: o relatório é entregue
   antes de o estado retomável ser apagado. `MotorApp()` grava a cópia escondida de dentro dessa
   função — substitui o momento fixado na decisão 2 de `decisions/0055` ("no mesmo instante em que
   já monta o `ReportContent` em memória (logo depois de `onExitConfirmed`)"): a cópia passa a
   existir antes de o estado retomável ser apagado, a mesma ordem que `decisions/0023` garante pro
   relatório. O resto daquela decisão (nenhum passo a mais pra pessoa, nunca a pasta pública,
   caminho real decidido pelo módulo `app`) continua valendo.

3. **Os três números da tela de Resultado são funções de `core/report` sobre o registro**
   (`reportErrorCount`, `reportSkipCount`, `reportPauseCount`) — a única regra de contagem, usada
   tanto pela tela de uma sessão que acabou de terminar quanto pela reaberta. O `SessionViewModel`
   deixa de contar e de montar texto de relatório: só entrega o registro.

4. **O texto de cada formato é montado a partir do registro só na hora de exportar ou
   compartilhar** (`buildReportCsv`/`buildReportPdfLines`), e o nome dos arquivos vem de
   `instanceName` — o mesmo caminho pras duas telas de Resultado.

5. **Alternativa descartada, com motivo:** manter `onExitConfirmed` entregando o texto pronto e
   expor o registro num método à parte do `SessionViewModel`. Deixaria `decisions/0023` intacta,
   mas o mesmo relatório sairia por dois caminhos diferentes (ver Contexto).

**Consequências:**

`decisions/0055` recebe nota de acompanhamento apontando pra esta ADR (decisão 1 e o momento da
gravação da decisão 2); o resto de lá continua valendo sem mudança. `decisions/0023` recebe nota
de acompanhamento apontando pra esta ADR (forma do parâmetro da decisão 1) — a ordem que ela
garante não muda. `architecture.md` (pacote `report`, Ligação com o núcleo do motor, Ponto de
entrada real) descreve a forma nova. Nenhum documento aprovado da cascata muda.
