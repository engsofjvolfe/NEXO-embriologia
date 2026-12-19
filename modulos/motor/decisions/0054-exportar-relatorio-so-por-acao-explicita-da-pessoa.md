# 0054 — Relatório só vira arquivo depois de ação explícita da pessoa, com escolha de formato numa janela própria

Resumo em linguagem simples: até agora, assim que uma sessão de jogo terminava, o sistema escrevia
sozinho, sem a pessoa pedir nada, os dois arquivos do relatório (a planilha CSV e o documento PDF)
na pasta "Downloads" do celular — antes mesmo de a tela de Resultado aparecer. Isso muda: nenhum
arquivo é escrito sozinho a partir de agora. A tela de Resultado passa a ter um botão único,
"Exportar" (no lugar dos dois botões separados que existiam antes, "Exportar CSV" e "Exportar
PDF"); tocar nele abre uma janela pequena, dentro do próprio aplicativo (nunca a tela de "salvar
arquivo" do sistema Android), onde a pessoa escolhe qual dos dois formatos quer — uma opção já vem
marcada por padrão —, e só depois dessa escolha confirmada o arquivo é de fato criado. O botão
"Compartilhar" é uma ação diferente (manda os dois arquivos juntos pra outro aplicativo, em vez de
criar um arquivo novo) e continua existindo, separado, sem mudança nenhuma.

Convenção dos códigos citados abaixo:
- `EI-REG` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.13.
- `EI-PAU` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.12.
- `DA-RET` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.6.

**Status:** aceito

**Contexto:**

[decisions/0019](0019-mecanismo-de-geracao-guarda-e-compartilhamento-do-relatorio.md), já aceita,
descrevia o relatório como "montado sozinho, sem a pessoa escolher nada, assim que o jogo termina"
— essa frase nunca foi pesada ali como escolha entre alternativas reais; entrou como premissa, sem
nenhuma fonte (interna ou externa) sustentando que escrever o arquivo automaticamente, sem ação da
pessoa, fosse a forma certa. Revisão direta confirma que nenhum documento da cascata (Conceito,
Requisitos, Especificação, Projeto Arquitetônico, Projeto Detalhado) exige isso: `EI-REG-02` exige
só que o motor "monte" um relatório ao final da sessão — monta o conteúdo (o texto da planilha, as
linhas do documento), não que esse conteúdo vire arquivo de verdade no aparelho sem ninguém pedir.
`EI-PAU-04`/[decisions/0023](0023-geracao-do-relatorio-de-saida-antes-de-apagar-a-sessao.md) exigem
só que esse conteúdo exista, montado, antes do estado retomável da sessão ser apagado — nenhum dos
dois exige que ele já esteja escrito em arquivo nesse momento.

Escrever automaticamente, sem ação da pessoa, um arquivo numa pasta pública do celular (fora da
área privada do aplicativo) também não é o comportamento padrão deste tipo de interação — confirmado
por pesquisa, não por suposição: quando um programa deixa a pessoa exportar algo que existe em mais
de um formato, o padrão reconhecido é uma janela pequena do próprio aplicativo, mostrada só depois
de a pessoa pedir ("Exportar"), com os formatos possíveis como opções de marcar (uma bolinha por
formato), uma já vindo marcada por padrão — ver
[Carbon Design System, padrão "Export"](https://v10.carbondesignsystem.com/community/patterns/export-pattern/),
que recomenda exatamente essa forma quando existem de 2 a 5 formatos possíveis. A prática de
mostrar, de cara, numa caixa pequena e focada, só a escolha que realmente importa (aqui, qual
formato) — sem abrir uma tela grande nem pedir mais do que isso — segue o princípio de divulgação
progressiva (*progressive disclosure*), de Jakob Nielsen, cofundador da Nielsen Norman Group, já
citada como fonte neste módulo em
[decisions/0032](0032-gatilho-de-toque-entre-estados-do-sessionscreen.md).

Dois pontos de desenho foram considerados e descartados antes de chegar na decisão abaixo:

1. Manter dois botões separados ("Exportar CSV", "Exportar PDF"), cada um escrevendo o próprio
   formato direto, sem janela nenhuma — descartado porque exige dois controles pra uma única ação
   (exportar), quando um botão só, com a escolha dentro dele, resolve o mesmo caso com menos
   elementos na tela.
2. Abrir a tela padrão do próprio Android de "salvar arquivo" (`ACTION_CREATE_DOCUMENT`, Storage
   Access Framework) como "a janela que abre" — descartado porque essa tela do sistema não deixa a
   pessoa escolher o formato dentro dela: o aplicativo já precisa decidir o formato
   (`type = "application/pdf"`, por exemplo) antes de abrir essa tela, que só pede nome e lugar pra
   salvar (confirmado por leitura direta da
   [documentação oficial do Android sobre o Storage Access Framework](https://developer.android.com/training/data-storage/shared/documents-files))
   — o contrário do que se precisa aqui, que é escolher o formato dentro da própria janela.

**Decisão:**

1. **Nenhum arquivo do relatório é escrito em disco automaticamente.** O conteúdo do relatório
   (texto da planilha, linhas do documento) continua sendo montado no momento em que a sessão
   termina — exigência de `EI-REG-02`/`EI-PAU-04`, sem mudança —, mas esse conteúdo fica guardado só
   em memória, esperando ação da pessoa; nenhuma chamada a `writeReportCsv`/`writeReportPdf`
   acontece nesse momento.

2. **A tela de Resultado (`DA-RET-14`) passa a ter um botão único, "Exportar"**, no lugar dos dois
   botões separados "Exportar CSV"/"Exportar PDF" que existiam antes. Tocar nele abre uma janela
   pequena, do próprio aplicativo (nunca a tela de "salvar arquivo" do Android), com duas opções de
   marcar — "CSV (planilha)" e "PDF (documento)" —, a primeira já vindo marcada por padrão, e um
   botão de confirmar. Confirmada a escolha, o arquivo do formato escolhido é escrito de verdade,
   chamando a função já existente e já testada (`writeReportCsv` ou `writeReportPdf`, conforme o
   caso).

3. **O botão "Compartilhar" continua existindo, separado, sem mudança nenhuma** — é uma ação
   diferente da de exportar (manda os dois arquivos juntos pra outro aplicativo, em vez de criar um
   arquivo novo), e [decisions/0019](0019-mecanismo-de-geracao-guarda-e-compartilhamento-do-relatorio.md),
   decisão 4, já decidiu como ele funciona (`Intent.ACTION_SEND_MULTIPLE`, tipo genérico). Tocar em
   "Compartilhar" passa a escrever os dois arquivos primeiro (reaproveitando as mesmas funções do
   item 2, chamadas uma vez pra cada formato), só então monta e abre o atalho de compartilhar —
   mesma lógica do item 1: nenhuma escrita acontece sem a pessoa ter tocado em algum controle da
   tela.

**Consequências:**

A frase de [decisions/0019](0019-mecanismo-de-geracao-guarda-e-compartilhamento-do-relatorio.md)
que descrevia o relatório como escrito "sozinho, sem a pessoa escolher nada, assim que o jogo
termina" deixa de valer — aquele documento ganha uma nota de acompanhamento apontando pra esta ADR,
sem reescrever o texto original (ver regra de `decisions/README.md`). O restante de
`decisions/0019` (ferramenta de geração de cada formato, onde o arquivo fica guardado no aparelho,
formato do atalho de compartilhar) continua valendo sem mudança — só o momento da escrita
automática é revisto aqui.

`MotorApp.kt` passa a guardar o conteúdo do relatório (texto da planilha, linhas do documento) como
um dado comum, em memória, entre o fim da sessão e o toque em "Exportar" ou "Compartilhar" — nunca
grava nada sozinho. `ResultScreen.kt` perde os dois botões separados "Exportar CSV"/"Exportar PDF",
ganhando um botão único "Exportar" que abre a janela de escolha de formato por dentro do próprio
Composable — os parâmetros `onExportCsv`/`onExportPdf` continuam existindo, só que agora chamados a
partir da escolha feita na janela, nunca direto por um botão próprio. A janela de escolha segue o
mesmo sistema visual já decidido em
[decisions/0035](0035-sistema-visual-cor-tipografia-forma-contraste.md), sem decisão nova de
aparência.

[wireframe.md, Resultado / relatório](<../design/wireframe.md#resultado--relatório-da-ret-14>)
precisa de correção: descrevia "três linhas de ação, empilhadas: Exportar CSV, Exportar PDF,
Compartilhar" — passa a descrever duas ações (Exportar, Compartilhar) mais a janela de escolha de
formato.

## Referências

Fontes externas citadas no Contexto, no formato definido pela norma ABNT NBR 6023 (Informação e
documentação — Referências). Citadas no corpo do documento como (ENTIDADE, ano).

CARBON DESIGN SYSTEM. **Export pattern**. IBM, [s.d.]. Disponível em:
https://v10.carbondesignsystem.com/community/patterns/export-pattern/. Acesso em: 19 dez. 2026.

GOOGLE. **Access documents and other files from shared storage**. Android Developers, [s.d.].
Disponível em: https://developer.android.com/training/data-storage/shared/documents-files. Acesso
em: 19 dez. 2026.

NIELSEN, Jakob. **10 Usability Heuristics for User Interface Design**. Nielsen Norman Group, 24
abr. 1994, revisado em 30 jan. 2024. Disponível em:
https://www.nngroup.com/articles/ten-usability-heuristics/. Já citada em
[decisions/0032](0032-gatilho-de-toque-entre-estados-do-sessionscreen.md) — não repetida aqui como
fonte nova, só reaproveitada pelo mesmo princípio (divulgação progressiva), do mesmo autor.
