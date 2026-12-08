# Decisions — <nome do módulo>

<!-- module-doc-type: decisions-index -->

| Campo | Valor |
|---|---|
| Módulo | <nome do módulo> |
| Documento | Decisions — Índice |
| Versão | 0.2.0 |
| Data | <AAAA-MM-DD> |

> Decisões (ADR) específicas deste módulo — um arquivo por decisão,
> numerado (`0001-titulo-curto.md`, `0002-...`).
>
> Não é uma etapa fixa do fluxo do módulo — nasce em qualquer ponto (ao
> decidir o conceito entre alternativas, ao desenhar a arquitetura, ao
> formalizar o schema, ao implementar), sempre que existe uma escolha
> real entre alternativas que precisa ficar registrada com o contexto
> que a motivou.
>
> Cada arquivo começa com um resumo em linguagem simples (porta de
> entrada, não conta como um dos quatro campos fixos), seguido dos
> quatro campos fixos:
> - **Status** — só o estado (`proposto` / `aceito` / `substituído pelo
>   ADR-NNNN`).
> - **Contexto** — o que motivou a decisão, o diagnóstico.
> - **Decisão** — o que foi decidido.
> - **Consequências** — o que foi verificado, o que mudou de fato, o que
>   ficou de fora.
>
> Nunca editado depois de aceito pra revisar a decisão em si — decisão
> que muda gera um ADR novo, que substitui o antigo (o antigo marcado
> como substituído no campo Status, não apagado). Edição depois de
> aceito é permitida só como manutenção que não muda a decisão em si:
> corrigir erro factual, marcar transição de Status, acrescentar nota de
> acompanhamento datada com verificação posterior -- essa nota também
> começa com um resumo simples antes do detalhe técnico.

## Controle de versão

<!-- uma linha por versão publicada deste documento, mais antiga no
topo -- nunca reescrita, só acrescentada; toda mudança de conteúdo real
deste documento sobe a versão (SemVer) e ganha uma linha nova aqui,
junto com o campo Versão da tabela de cabeçalho, que sempre reflete a
última linha desta tabela. Esta versão é do próprio índice -- cada ADR
individual não leva versão própria, o histórico dela é o campo Status
(substituído pelo ADR-NNNN). -->

| Versão | Data | Alteração | Origem da alteração |
|---|---|---|---|
| 0.1.0 | <AAAA-MM-DD> | Criação inicial. | Criação inicial |
| 0.2.0 | 08-12-2026 | Licença sai da tabela do topo e passa a ser um rodapé, gerado pela peça `rodape` da prateleira. | Resolução de [decisions/0046](<../../motor/decisions/0046-licenca-passa-da-tabela-do-topo-para-o-rodape.md>), de escopo compartilhado: a ADR cobre explicitamente tanto `_template` quanto `motor` |

Licença: Todos os direitos reservados — ver [LICENSE](../../../LICENSE).
