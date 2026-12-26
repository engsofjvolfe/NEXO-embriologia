# 0055 — Cópia automática e escondida do relatório mais recente, sem tela de histórico

Resumo em linguagem simples: hoje, se a pessoa vê o aviso da tela de Resultado e mesmo
assim escolhe sair sem exportar nem compartilhar, não sobra nenhum relatório salvo em
lugar nenhum — nem o registro bruto da sessão, que já é apagado nesse momento. Esta ADR
fecha essa lacuna, sem reabrir a parte da decisão anterior que já foi resolvida: o
aplicativo passa a guardar, sozinho e sem avisar nada, uma cópia do relatório recém-
montado numa área que só ele mesmo enxerga (nunca a pasta pública de Downloads). Essa
cópia some de novo assim que deixar de ser necessária — exportada, compartilhada, ou
descartada de propósito pela pessoa, numa segunda chance de decidir. Só a cópia da sessão
mais recente existe por vez; o aplicativo não ganha, com esta ADR, uma tela de histórico
com relatórios de sessões antigas.

Convenção dos códigos citados abaixo:
- `EI-REG` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.13.
- `EI-NAV` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.15.
- `DA-RET` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.6.

**Status:** aceito

**Contexto:**

`decisions/0054` trocou o salvamento automático de `decisions/0019` por um pedido
explícito ("Exportar"/"Compartilhar"), com um aviso — nunca um bloqueio — antes de sair
sem ter feito nenhum dos dois. A própria `decisions/0054` já registrou, por escrito, que
essa troca cria uma tensão real com duas exigências antigas, aprovadas e impossíveis de
reescrever: `EI-REG-05` ("o relatório fica salvo localmente... sem exigir login") e
`EI-REG-06` ("continua podendo consultar o mesmo relatório depois... direto no aparelho
onde foi gerado"). Ela escolheu, de propósito, deixar essa lacuna em aberto — "não
decidida ali" — porque a alternativa mais literal (cópia automática) parecia exigir uma
tela nova de "histórico de relatórios anteriores", fora do tamanho daquela mudança.

Reler o texto de `EI-REG-06` com cuidado desfaz essa suposição: ele fala no singular — "o
próprio relatório", "quantas vezes quiser" — sobre reabrir o relatório *daquela sessão*,
nunca uma lista de sessões passadas. Nenhum documento da cascata aprovada (Conceito,
Requisitos, Especificação, Projeto Arquitetônico) exige histórico de mais de uma sessão —
só que a sessão que acabou de terminar não se perca. Isso reduz o tamanho real do que
falta: não uma tela nova, só uma cópia automática do relatório mais recente, com um jeito
de voltar a ela.

A peça técnica que falta — guardar algo sozinho, sem pedir nada, numa área que só o
próprio aplicativo acessa — já existe e já foi testada, só que pra outro dado:
`decisions/0046` guarda o pacote de conteúdo importado exatamente assim. Reaproveitar essa
mesma técnica pro relatório não exige nenhuma pesquisa nova — é a mesma pergunta já
respondida, aplicada a um dado diferente. Pela mesma razão, a preocupação de privacidade
que motivaria hesitar em guardar uma cópia que a pessoa não pediu também já está coberta:
o dado do próprio jogo (erro, posição, configuração usada) já é sempre registrado, com ou
sem consentimento de identificação (`EI-REG-04`); guardar uma cópia a mais, no mesmo
aparelho, sob o mesmo controle de exclusão que a pessoa já tem sobre qualquer dado dela
(`EI-REG-08`), não introduz nenhum risco novo. Por não haver escolha real entre fontes
externas concorrentes — a resposta já estava nos próprios documentos aprovados e numa
decisão já aceita deste módulo —, esta ADR não abre pesquisa externa nova.

**Decisão:**

1. **`core/report` ganha um tipo novo, `PendingReport(csv: String, pdfLines: List<String>)`**
   — o mesmo conteúdo que `buildReportCsv`/`buildReportPdfLines` já produzem, só que
   embrulhado num formato pronto pra persistir. Junto, três funções puras, no mesmo
   padrão `java.io.File` já usado em `core/session` (`decisions/0010`) e `core/content`
   (`decisions/0046`) — nunca uma API de armazenamento do Android:
   `savePendingReport(file: File, report: PendingReport)`,
   `loadPendingReport(file: File): PendingReport?`,
   `deletePendingReport(file: File)`.

2. **`MotorApp()` chama `savePendingReport` automaticamente**, no mesmo instante em que já
   monta o `ReportContent` em memória (logo depois de `onExitConfirmed`) — nunca um passo a
   mais pra pessoa, nunca um arquivo na pasta pública. O caminho real do arquivo
   (`context.filesDir`) é responsabilidade do módulo `app`, mesma separação já usada em
   `SessionStatePersistence`/`ContentPackageStorage`.

3. **Ao abrir o aplicativo, logo depois de checar se existe uma sessão pausada
   (`EI-NAV-01`, já implementado) e só se não existir nenhuma**, `MotorApp()` passa a
   checar também se existe um `PendingReport` salvo. Existindo, a tela inicial não é mais
   `AppScreen.Navigation` — é a própria `AppScreen.Result` (`DA-RET-14`) já existente,
   carregada com aquele relatório. Nenhuma tela nova: os mesmos botões de
   "Exportar"/"Compartilhar" e o mesmo aviso de "voltar sem ter exportado" de
   `decisions/0054` continuam valendo, sem nenhuma mudança neles.

4. **O `PendingReport` salvo é apagado (`deletePendingReport`) em dois momentos, nunca
   antes disso**: (a) assim que a pessoa exporta ou compartilha aquele relatório — de
   qualquer uma das duas telas, a de Resultado original ou esta reaberta no lançamento —,
   porque a partir daí já existe uma cópia de verdade, visível, sob controle dela; (b) se,
   já vendo o aviso pela segunda vez (reaberto no lançamento), a pessoa confirmar de novo
   que quer sair sem exportar — essa segunda confirmação é a decisão final dela, o
   aplicativo não insiste pra sempre.

5. **Só existe um `PendingReport` por vez.** Uma sessão nova que termine sobrescreve
   qualquer cópia anterior ainda pendente — não se acumula lista nenhuma. Satisfaz
   `EI-REG-06` ao pé da letra (reabrir "o próprio relatório", no singular), sem o tamanho
   de uma tela de histórico completo.

6. **Alternativa real descartada, com motivo:** uma tela própria de "histórico de
   relatórios anteriores", cobrindo todas as sessões já jogadas — é o que `decisions/0054`
   presumiu ser necessário, e por isso adiou. Descartada porque nenhum documento aprovado
   exige reabrir mais de uma sessão passada — só a mais recente, se ainda não tiver sido
   exportada ou compartilhada. Fica registrada como possibilidade futura, se um dia surgir
   essa necessidade de verdade, mas não decidida aqui.

**Consequências:**

Fecha a lacuna que `decisions/0054` tinha deixado consciente e documentada — o aplicativo
volta a garantir, sozinho, que `EI-REG-05`/`EI-REG-06` sejam atendidos de verdade, sem
depender só da pessoa lembrar de exportar. Nenhuma parte já decidida em `decisions/0054`
muda: o botão "Exportar", a janela de formato, o aviso antes de sair, e o fato de que
nada vai pra pasta pública sem pedido explícito continuam exatamente iguais. O mecanismo
de guardar algo em segredo, na área privada do aplicativo, não é novo — é o mesmo já
testado em `decisions/0046`, só aplicado a um dado diferente.

Escrever o código em si (`core/report.PendingReport` e as três funções, a checagem nova em
`MotorApp()`, a ligação com `ResultScreen`) segue como pendência própria em `tasks.md` —
esta ADR decide o mecanismo, não implementa.

**Nota de acompanhamento (22-12-2026):**

*Resumo simples:* decisão 1 e o momento da gravação da decisão 2 — ver
[decisions/0056](<0056-copia-escondida-guarda-o-registro-da-sessao.md>).

*Detalhe técnico:* não repetido aqui.
