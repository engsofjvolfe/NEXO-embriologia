# Findings — <nome do módulo>

<!-- module-doc-type: findings -->

| Campo | Valor |
|---|---|
| Módulo | <nome do módulo> |
| Documento | Findings |
| Versão | 0.2.0 |
| Data | <AAAA-MM-DD> |

> Achados confirmados (por leitura de código, teste ao vivo, ou os dois)
> sobre este módulo — cada entrada datada.
>
> Checa se o código já existente bate com o requisito que `concept.md`
> já descreve -- nunca o contrário: um achado aqui não muda o que
> `concept.md` diz que deveria existir, só revela onde o código diverge
> disso (a divergência vira pendência em `tasks.md`). Pode acontecer a
> qualquer momento: antes de `architecture.md` existir, ou depois,
> quando a implementação revela algo não previsto no desenho.
>
> Um achado, uma vez escrito, não é apagado nem reescrito se deixar de
> valer depois (mudança real de código, por exemplo) — ganha uma entrada
> nova, datada, dizendo o que mudou. Igual ADR: acrescenta, não
> reescreve por cima.
>
> Cada entrada segue [a regra de escrita geral](../../README.md#como-escrever):
> âncora explícita, campo `Confirmado por` com valor fixo, resumo
> simples, depois detalhe técnico.

## Índice
- [Achados](#achados)
- [Controle de versão](#controle-de-versão)

## Achados

<!-- uma entrada por achado, formato fixo:

### <a id="AAAA-MM-DD-titulo-curto"></a>AAAA-MM-DD — Título curto

**Confirmado por:** leitura de código | teste ao vivo | leitura de
código e teste ao vivo

*Resumo simples:* ...

*Detalhe técnico:*
- ...
-->

## Controle de versão

<!-- uma linha por versão publicada deste documento, mais antiga no
topo -- nunca reescrita, só acrescentada; toda mudança de conteúdo real
do documento sobe a versão (SemVer) e ganha uma linha nova aqui, junto
com o campo Versão da tabela de cabeçalho, que sempre reflete a
última linha desta tabela. Entrada nova em "Achados" (append, sem
reescrever) também conta como mudança de conteúdo real. -->

| Versão | Data | Alteração | Origem da alteração |
|---|---|---|---|
| 0.1.0 | <AAAA-MM-DD> | Criação inicial. | Criação inicial |
| 0.2.0 | 08-12-2026 | Licença sai da tabela do topo e passa a ser um rodapé, gerado pela peça `rodape` da prateleira. | Resolução de [decisions/0046](<../../motor/decisions/0046-licenca-passa-da-tabela-do-topo-para-o-rodape.md>) |

Licença: Todos os direitos reservados — ver [LICENSE](../../../LICENSE).
