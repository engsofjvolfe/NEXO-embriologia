# Handoff — <nome do módulo>

<!-- module-doc-type: handoff -->

| Campo | Valor |
|---|---|
| Módulo | <nome do módulo> |
| Documento | Handoff |
| Versão | 0.2.0 |
| Data | <AAAA-MM-DD> |

> Resumo curto de "onde este módulo está" e "o que fazer a seguir" nele.
> Última etapa do fluxo — atualizado depois de qualquer uma das outras
> mudar. Só ponteiro, nunca detalhe, nunca resumo — detalhe de verdade
> mora em `concept.md`, `tasks.md`, `findings.md` ou `decisions/`. Fica
> desatualizado rápido se carregar mais que isso. Modelo: o
> `HANDOFF.md` da raiz do projeto, que só aponta.
>
> Cada linha segue [a regra de escrita geral](../../README.md#como-escrever):
> link markdown de verdade + uma frase curta, nunca uma descrição do
> que o conteúdo diz. Arquivo que só existe uma vez por módulo
> (`concept.md`, `architecture.md`, `tasks.md`, `findings.md`,
> `pitfalls.md`, `analysis.md`) leva frase genérica, sobre o papel do
> arquivo, nunca o assunto específico do que tem dentro dele -- ex.:
> "achados confirmados até agora", nunca "achado sobre X". Link pra
> dentro de `decisions/` é a exceção: como pode haver várias ADRs,
> nomear a decisão específica ali não é descrição de conteúdo, é a
> única forma de diferenciar uma ADR da outra na lista.

## Índice
- [Estado atual](#estado-atual)
- [Próximo passo](#proximo-passo)
- [Controle de versão](#controle-de-versão)

## Estado atual

<!-- só links, cada um com uma frase curta, nunca um resumo do conteudo:

- [findings.md](findings.md) — achados confirmados até agora.
- [tasks.md, Resolvidas](tasks.md#resolvidas) — pendências já corrigidas.
- [decisions/000N-titulo.md](decisions/000N-titulo.md) — decisão já
  tomada (e implementada, se for o caso).
-->

## Próximo passo

<!--
- [tasks.md, Em aberto](tasks.md#em-aberto) — pendências abertas.
-->

## Controle de versão

<!-- uma linha por versão publicada deste documento, mais antiga no
topo -- nunca reescrita, só acrescentada; toda mudança de conteúdo real
do documento sobe a versão (SemVer) e ganha uma linha nova aqui, junto
com o campo Versão da tabela de cabeçalho, que sempre reflete a
última linha desta tabela. -->

| Versão | Data | Alteração | Origem da alteração |
|---|---|---|---|
| 0.1.0 | <AAAA-MM-DD> | Criação inicial. | Criação inicial |
| 0.2.0 | 08-12-2026 | Licença sai da tabela do topo e passa a ser um rodapé, gerado pela peça `rodape` da prateleira. | Resolução de [decisions/0046](<../../motor/decisions/0046-licenca-passa-da-tabela-do-topo-para-o-rodape.md>) |

Licença: Todos os direitos reservados — ver [LICENSE](../../../LICENSE).
