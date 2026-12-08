# Analysis — <nome do módulo>

<!-- module-doc-type: analysis -->

| Campo | Valor |
|---|---|
| Módulo | <nome do módulo> |
| Documento | Analysis |
| Versão | 0.2.0 |
| Data | <AAAA-MM-DD> |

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

## Índice
- [Investigações](#investigacoes)
- [Controle de versão](#controle-de-versão)

## Investigações

<!-- uma entrada por investigação, formato fixo:

### <a id="AAAA-MM-DD-titulo-curto"></a>AAAA-MM-DD — Título curto

**Levou a:** [findings.md#ancora](findings.md#ancora) | ainda sem conclusão

*Resumo simples:* ...

*Detalhe técnico:* o que foi lido, checado, o raciocínio seguido.
-->

## Controle de versão

<!-- uma linha por versão publicada deste documento, mais antiga no
topo -- nunca reescrita, só acrescentada; toda mudança de conteúdo real
do documento sobe a versão (SemVer) e ganha uma linha nova aqui, junto
com o campo Versão da tabela de cabeçalho, que sempre reflete a
última linha desta tabela. Entrada nova em "Investigações" (append,
sem reescrever) também conta como mudança de conteúdo real. -->

| Versão | Data | Alteração | Origem da alteração |
|---|---|---|---|
| 0.1.0 | <AAAA-MM-DD> | Criação inicial. | Criação inicial |
| 0.2.0 | 08-12-2026 | Licença sai da tabela do topo e passa a ser um rodapé, gerado pela peça `rodape` da prateleira. | Resolução de [decisions/0046](<../../motor/decisions/0046-licenca-passa-da-tabela-do-topo-para-o-rodape.md>) |

Licença: Todos os direitos reservados — ver [LICENSE](../../../LICENSE).
