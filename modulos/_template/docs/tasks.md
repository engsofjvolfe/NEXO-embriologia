# Tasks — <nome do módulo>

<!-- module-doc-type: tasks -->

| Campo | Valor |
|---|---|
| Módulo | <nome do módulo> |
| Documento | Tasks |
| Versão | 0.2.0 |
| Data | <AAAA-MM-DD> |

> Lista mutável de pendências só deste módulo. Lida depois de
> `concept.md`/`architecture.md`, antes de mexer em qualquer coisa.
> Atualizada direto conforme resolve. Assim que uma pendência vira
> decisão de verdade, o item aqui vira só um ponteiro pra ADR em
> `decisions/` — nunca um resumo paralelo do que a decisão já diz.
> Pendência resolvida (com ou sem ADR) não é apagada — vira item
> riscado na seção `Resolvidas`.
>
> Antes de marcar uma pendência como resolvida: ela envolveu escolher
> entre pelo menos duas alternativas reais? Se sim, a ADR vem
> primeiro (`decisions/000N-titulo.md`) e o item aqui vira só
> ponteiro pra ela — nunca o parágrafo que já explica a escolha
> ficando só aqui, sem ADR nenhuma.
>
> Cada item segue [a regra de escrita geral](../../README.md#como-escrever):
> resumo simples primeiro, detalhe técnico depois.

## Índice
- [Em aberto](#em-aberto)
- [Resolvidas](#resolvidas)
- [Controle de versão](#controle-de-versão)

## Em aberto

<!-- uma entrada por pendência:

- [ ] **Título curto.**

      *Resumo simples:* ...

      *Detalhe técnico:* ...
-->

## Resolvidas

<!-- pendência concluída vira ponteiro riscado, nunca é apagada:

- [x] **Título curto.** Resolvido -- ver [findings.md](findings.md#ancora)
      ou [decisions/000N-titulo.md](decisions/000N-titulo.md).
-->

## Controle de versão

<!-- uma linha por versão publicada deste documento, mais antiga no
topo -- nunca reescrita, só acrescentada; toda mudança de conteúdo real
do documento sobe a versão (SemVer) e ganha uma linha nova aqui, junto
com o campo Versão da tabela de cabeçalho, que sempre reflete a
última linha desta tabela. Pendência nova ou resolvida também conta
como mudança de conteúdo real. -->

| Versão | Data | Alteração | Origem da alteração |
|---|---|---|---|
| 0.1.0 | <AAAA-MM-DD> | Criação inicial. | Criação inicial |
| 0.2.0 | 08-12-2026 | Licença sai da tabela do topo e passa a ser um rodapé, gerado pela peça `rodape` da prateleira. | Resolução de [decisions/0046](<../../motor/decisions/0046-licenca-passa-da-tabela-do-topo-para-o-rodape.md>) |

Licença: Todos os direitos reservados — ver [LICENSE](../../../LICENSE).
