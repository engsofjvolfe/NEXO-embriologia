# 0054 — Relatório exportado só sob pedido explícito da pessoa, nunca sozinho

Resumo em linguagem simples: a decisão anterior (`decisions/0019`) mandava
o aplicativo guardar o relatório (CSV e PDF) sozinho, sem a pessoa pedir
nada, assim que a sessão terminasse. Esta ADR substitui essa parte: agora
nada é escrito em arquivo nenhum sem um pedido explícito — um botão só,
"Exportar", abre uma janela onde a pessoa escolhe o formato numa lista que
vem de dado (nunca fixa no código, pra caber formato novo no futuro sem
reescrever a janela); "Compartilhar" continua do jeito que já estava
pensado, entregando o relatório pronto direto pra outro aplicativo, sem
deixar nada salvo. Como a exigência antiga (sempre sobra algo pra
consultar depois) continua valendo e não pode ser reescrita, ela passa a
ser atendida de outro jeito: a tela de Resultado avisa a pessoa, antes de
voltar pra navegação, se ela ainda não exportou nem compartilhou nada
daquela sessão — nunca travando a saída, só avisando, com "exportar" em
destaque.

Convenção dos códigos citados abaixo:
- `EI-REG` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.13.
- `EI-PAU` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.12.
- `DA-RET` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.6.
- `DA-ARM` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.3.
- `DA-REG` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.7.

**Status:** aceito

**Contexto:**

`decisions/0019` decidiu que o relatório de uma sessão (CSV e PDF) é
"montado sozinho, sem a pessoa escolher nada, assim que o jogo termina",
guardado direto na pasta pública do aparelho. Essa escolha deixa de
valer: escrever arquivo fora da área privada do próprio aplicativo sem
nenhum pedido do usuário é tratado, pela própria documentação oficial do
Android, como o tipo de comportamento que a regra de armazenamento com
escopo (scoped storage) existe pra evitar — antes dessa regra, um
aplicativo podia espalhar arquivo pelo aparelho sem o usuário perceber,
abrindo espaço pra coleta de dado escondida; a correção oficial do
sistema foi justamente passar a exigir um pedido explícito (um seletor
de arquivo, uma tela de "salvar como") pra qualquer escrita fora da área
privada do aplicativo. Não é só preferência de estilo deste projeto —
tem o mesmo motivo, por trás, que já levou este módulo a decidir, antes,
que a pessoa escolhe entre NFC e Bluetooth, nunca o aplicativo sozinho
(`decisions/0017`): nenhuma ação que afeta o aparelho de verdade
acontece sem a pessoa pedir.

Essa troca cria uma tensão real com duas exigências antigas, já
aprovadas e impossíveis de reescrever: `EI-REG-05` ("o relatório fica
salvo localmente... sem exigir login") e `EI-REG-06` ("continua podendo
consultar o mesmo relatório depois... direto no aparelho onde foi
gerado"). As duas presumem que sempre sobra alguma coisa salva — o que
deixa de ser garantido se ninguém mais escreve nada sozinho e a pessoa
puder ir embora sem nunca pedir pra exportar.

Pesquisa completa — incluindo uma primeira tentativa descartada, por
partir de uma resposta já escolhida em vez do problema em si — registrada
em
[analysis.md#2026-12-20-pesquisa-do-mecanismo-de-exportar-relatorio-sob-demanda](<../docs/analysis.md#2026-12-20-pesquisa-do-mecanismo-de-exportar-relatorio-sob-demanda>),
não repetida aqui. Conclusões que sustentam a Decisão abaixo:
- A ferramenta de escrita já testada em `decisions/0019` não precisa
  trocar — só o momento em que ela dispara (GOOGLE, [s.d.]a, [s.d.]b,
  [s.d.]c).
- Uma cópia automática na área privada do aplicativo resolveria a
  tensão de forma mais literal, mas foi adiada por exigir uma tela de
  histórico nova dentro do NEXO (GOOGLE, [s.d.]d).
- Avisar, nunca travar, é a recomendação de fonte reconhecida pra
  quando alguém tenta sair sem ter salvo algo (NIELSEN NORMAN GROUP,
  [s.d.]a, [s.d.]b).
- A tela de Resultado (`DA-RET-14`), não a tela de confirmação de saída
  (`DA-RET-15`), é a única que cobre as duas formas de uma sessão
  terminar (abandonada no meio, ou concluída normal) — ver
  [architecture.md, Ponto de entrada real (MotorApp)](<../docs/architecture.md#ponto-de-entrada-real-motorapp>),
  tabela de encadeamento.

**Decisão:**

1. **As três linhas de ação da tela de Resultado viram duas**: um botão
   só, "Exportar", no lugar de "Exportar CSV" e "Exportar PDF"; e
   "Compartilhar", sem mudança.

2. **"Exportar" abre uma janela com a lista de formatos disponíveis,
   vinda de dado, nunca fixa na própria janela** — hoje CSV e PDF;
   acrescentar um formato novo no futuro significa acrescentar um item
   nessa lista, não reescrever a janela. Escolher um formato ali — com
   confirmação separada, ver a Nota de acompanhamento abaixo — é a
   única ação que escreve o arquivo de verdade, usando exatamente o
   mesmo mecanismo já decidido e já testado em `decisions/0019` (mesmo
   código de escrita, mesmo lugar no aparelho — decisão 3 daquela ADR),
   só que agora disparado por esse pedido explícito, nunca sozinho ao
   fim da sessão.

3. **"Compartilhar" continua exatamente como `decisions/0019` (decisão
   4) já previa**: monta o conteúdo dos dois formatos na hora, entrega
   direto pra outro aplicativo escolhido pela pessoa, e não deixa nada
   salvo por conta própria depois.

4. **A tela de Resultado passa a avisar, não a travar**: ao tocar em
   "Voltar à navegação", se a pessoa ainda não exportou nem compartilhou
   nada daquela sessão, aparece um aviso primeiro — "exportar" como
   opção em destaque, "sair sem exportar" como opção secundária,
   discreta. Já tendo exportado ou compartilhado (qualquer um dos dois
   conta), "Voltar à navegação" age direto, sem aviso nenhum a mais.
   Esse aviso mora só aqui, nunca na tela de confirmação de saída
   (`DA-RET-15`), porque só a tela de Resultado cobre as duas formas de
   uma sessão terminar. Mesma categoria de interface já usada no
   lembrete de consentimento ("curto e não bloqueante", decisão 3 de
   [decisions/0045](<0045-gatilho-de-consentimento-e-importar-conteudo.md>)):
   avisar sem exigir decisão imediata, em vez de travar o fluxo até a
   pessoa agir.

5. **Alternativas reais descartadas, com motivo:**
   - Travar a saída até a pessoa exportar — descartada porque a fonte
     consultada trata isso como pior do que deixar o usuário ir embora
     sem salvar.
   - Guardar uma cópia escondida automática, dentro da área privada do
     aplicativo, como garantia extra — não descartada por não funcionar,
     só adiada: resolveria a exigência antiga de forma mais literal, mas
     exige uma tela nova de "relatórios anteriores" dentro do NEXO, fora
     do tamanho desta mudança. O mecanismo de guardar algo na área
     privada do aplicativo, em si, já existe e já está testado — ver
     [decisions/0046](<0046-armazenamento-do-conteudo-importado.md>),
     decisão 2, usado ali pro pacote de conteúdo importado; o que falta
     pra este caso é só a tela nova, não o mecanismo de guarda. Fica
     registrada como possibilidade futura em
     [tasks.md](<../docs/tasks.md#em-aberto>), não decidida aqui.

**Consequências:**

O código já escrito e já testado que monta cada formato
(`core/report.buildReportCsv`/`buildReportPdfLines`) e que escreve/
compartilha de verdade (`app/report.ReportFileWriter`/
`ReportPdfRenderer`/`ReportShareIntent`) continua sendo reaproveitado
sem mudança nenhuma — só muda quem chama essas funções, e quando.

A exigência antiga (`EI-REG-05`/`EI-REG-06`, sempre sobra algo salvo pra
consultar depois) passa a ser atendida pelo aviso do ponto 4, não por
um salvamento automático. Fica uma lacuna estreita, consciente, não
escondida: se a pessoa vir o aviso e mesmo assim escolher sair sem
exportar, não sobra relatório nenhum salvo — é escolha informada dela,
não o aplicativo decidindo sozinho.

Contar "já exportou" e "já compartilhou" como equivalentes, pra decidir
se o aviso aparece, é uma escolha direta desta ADR, não pesquisada à
parte — ambos são ações deliberadas da pessoa sobre o relatório daquela
sessão.

Pendência pra outra etapa, não coberta aqui: a posição exata da janela
de escolha de formato e do aviso de saída, na tela, é assunto de
[`wireframe.md`](<../design/wireframe.md>); escrever o código real do
botão, da janela e do aviso é pendência registrada em
[tasks.md](<../docs/tasks.md#em-aberto>).

**Nota de acompanhamento (20-12-2026):**

*Resumo simples:* a janela de escolha de formato, escrita depois desta
ADR, usa botão de marcar (uma bolinha por formato) com uma opção já
vindo marcada por padrão e um botão de confirmar separado — nunca
escrever o arquivo ao simples toque no nome do formato. Dois pontos
motivam essa forma específica, nenhum decidido na ADR original: a
fonte que recomenda esse padrão de interação, e uma alternativa
descartada (abrir a tela nativa do Android de "salvar arquivo" como a
própria janela de escolha).

*Detalhe técnico:* fonte, motivo e alternativa descartada completos,
não repetidos aqui, em
[analysis.md#2026-12-20-comparacao-com-implementacao-paralela-em-outra-branch](<../docs/analysis.md#2026-12-20-comparacao-com-implementacao-paralela-em-outra-branch>).

**Nota de acompanhamento (21-12-2026):**

*Resumo simples:* a lacuna consciente registrada acima, contra `EI-REG-05`/`EI-REG-06`
(nada sobra se a pessoa sair sem exportar depois de avisada), deixa de existir. O
aplicativo passa a guardar, sozinho e escondido, uma cópia do relatório mais recente —
sem reabrir nenhuma das decisões já tomadas aqui.

*Detalhe técnico:* não repetido aqui, ver
[decisions/0055](<0055-copia-automatica-escondida-do-relatorio-mais-recente.md>).

## Referências

Fontes externas consultadas para esta decisão, no formato definido pela
norma ABNT NBR 6023 (Informação e documentação — Referências). Citadas
no corpo do documento como (ENTIDADE, ano). Pesquisa completa, com o
contexto de cada busca, em
[analysis.md#2026-12-20-pesquisa-do-mecanismo-de-exportar-relatorio-sob-demanda](<../docs/analysis.md#2026-12-20-pesquisa-do-mecanismo-de-exportar-relatorio-sob-demanda>).

GOOGLE. **Common intents**. Android Developers, [s.d.]a. Disponível em:
https://developer.android.com/guide/components/intents-common. Acesso
em: 20 dez. 2026.

GOOGLE. **Access documents and other files from shared storage**.
Android Developers, [s.d.]b. Disponível em:
https://developer.android.com/training/data-storage/shared/documents-files.
Acesso em: 20 dez. 2026.

GOOGLE. **Send data to other apps**. Android Developers (Jetpack
Compose), [s.d.]c. Disponível em:
https://developer.android.com/develop/ui/compose/sharing/send. Acesso
em: 20 dez. 2026.

GOOGLE. **Access app-specific files**. Android Developers, [s.d.]d.
Disponível em: https://developer.android.com/training/data-storage/app-specific.
Acesso em: 20 dez. 2026.

NIELSEN NORMAN GROUP. **User Control and Freedom (Usability Heuristic
#3)**. [s.d.]a. Disponível em:
https://www.nngroup.com/articles/user-control-and-freedom/. Acesso em:
20 dez. 2026.

NIELSEN NORMAN GROUP. **Cancel vs Close: Design to Distinguish the
Difference**. [s.d.]b. Disponível em:
https://www.nngroup.com/articles/cancel-vs-close/. Acesso em: 20 dez.
2026.
