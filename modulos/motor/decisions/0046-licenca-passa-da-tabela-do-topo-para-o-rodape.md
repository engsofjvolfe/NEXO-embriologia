# 0046 — Licença passa da tabela do topo para o rodapé

Resumo em linguagem simples: até agora, a linha "Licença" vivia escrita à mão, dentro da tabela
"Campo | Valor" do topo de cada documento. Essa linha passa a viver no fim do documento (um
rodapé de verdade), escrita e mantida por uma ferramenta — nunca mais digitada à mão.

**Status:** aceito

**Contexto:**

O projeto adota as peças da prateleira (ferramentas externas, compartilhadas entre projetos, que
nunca são copiadas nem modificadas — só configuradas) na tarefa `adotar-pecas-prateleira`. Uma
dessas peças, `rodape`, existe justamente para pôr, conferir ou entregar o texto de licença no fim
de cada documento, de um jeito consistente e nunca escrito à mão — é o mesmo mecanismo que todo
README da própria prateleira já usa, como uma linha em itálico no fim do arquivo.

O jeito que esse rodapé funciona (README da peça `rodape-de-documento`, da central da prateleira)
é sempre no fim do documento ou no fim de cada seção — nunca dentro de uma tabela que já existe no
topo. Isso não bate com a convenção anterior deste projeto, que colocava a linha "Licença" dentro
da tabela "Campo | Valor" do cabeçalho. Adotar a peça exige, então, mudar onde essa linha mora.

**Decisão:**

A linha "Licença" sai da tabela "Campo | Valor" do topo de cada documento com esse cabeçalho e
passa a ser um rodapé de verdade, no fim do documento — gerado e mantido pela peça `rodape`, nunca
escrito à mão. A peça resolve, pra cada documento, o caminho relativo certo até o arquivo
`LICENSE` da raiz, então o texto do rodapé não precisa ser ajustado à mão por módulo nem por
profundidade de pasta.

Isso vale para todo documento que já tinha essa linha: os moldes em `modulos/_template/`
(`docs/*.md`, `schemas/README.md`, `decisions/README.md`) e as cópias já preenchidas em
`modulos/motor/` (os mesmos três grupos, mais `design/*.md`, que também usa esse cabeçalho). Os
cinco documentos da cascata do motor, em `docs/docs-VMODEL-visao-geral/`, ficam de fora: uma vez
com `Situação: Aprovado`, são imutáveis, sem nenhuma exceção (`docs/docs-VMODEL-visao-geral/README.md`,
"Regra de imutabilidade") — continuam com a linha antiga, escrita à mão, como já estava, porque
mudar qualquer parte deles, inclusive essa linha, nunca é permitido depois da aprovação.

**Consequências:**

- A linha "Licença" some da tabela "Campo | Valor" em todo documento afetado — confirmado que a
  peça `rodape`, rodada com `--conferir`, não aponta mais nenhum desses documentos como fora do
  dia depois da mudança.
- O rodapé em si passa a ser gravado e conferido pela peça `rodape`, configurada em
  `dados/rodape/` (fora do controle de versão deste repositório, como toda pasta de dados das
  peças da prateleira).
- Os cinco documentos da cascata do motor continuam com a linha antiga, na tabela do topo —
  decisão explícita, não um esquecimento: eles são imutáveis depois de aprovados, e essa regra
  vale sem exceção, mesmo para esta mudança.
- `modulos/README.md` nunca citou a tabela do topo como o lugar da licença, então não precisa de
  ajuste. A regra geral, em `.claude/CLAUDE.md`, "Regras gerais", passa a descrever o rodapé como
  o lugar certo. Quem escrever um documento novo de módulo não escreve essa linha à mão: ela nasce
  do rodapé, pela peça.
