# Pitfalls — <nome do módulo>

<!-- module-doc-type: pitfalls -->

| Campo | Valor |
|---|---|
| Módulo | <nome do módulo> |
| Documento | Pitfalls |
| Versão | 0.2.0 |
| Data | <AAAA-MM-DD> |

> Comportamento não óbvio de ferramenta/mecanismo usado só neste módulo
> — pra não redescobrir o mesmo problema depois. Registrado conforme
> aparece, tipicamente durante a implementação (quando o código encontra
> o comportamento real de ferramenta/ambiente). Raramente muda; se mudar
> (versão nova de dependência, por exemplo), mesma regra de
> `findings.md`: entrada nova, não reescrita.
>
> Cada entrada segue [a regra de escrita geral](../../README.md#como-escrever):
> âncora explícita, resumo simples, depois detalhe técnico.

## Índice
- [Armadilhas](#armadilhas)
- [Controle de versão](#controle-de-versão)

## Armadilhas

<!-- uma entrada por armadilha, formato fixo (âncora com data, mesma
regra de findings.md/analysis.md -- ver README.md#como-escrever):

### <a id="AAAA-MM-DD-titulo-curto"></a>AAAA-MM-DD — Título curto

*Resumo simples:* ...

*Detalhe técnico:* ...
-->

## Controle de versão

<!-- uma linha por versão publicada deste documento, mais antiga no
topo -- nunca reescrita, só acrescentada; toda mudança de conteúdo real
do documento sobe a versão (SemVer) e ganha uma linha nova aqui, junto
com o campo Versão da tabela de cabeçalho, que sempre reflete a
última linha desta tabela. Entrada nova em "Armadilhas" (append, sem
reescrever) também conta como mudança de conteúdo real. -->

| Versão | Data | Alteração | Origem da alteração |
|---|---|---|---|
| 0.1.0 | <AAAA-MM-DD> | Criação inicial. | Criação inicial |
| 0.2.0 | 08-12-2026 | Licença sai da tabela do topo e passa a ser um rodapé, gerado pela peça `rodape` da prateleira. | Resolução de [decisions/0046](<../../motor/decisions/0046-licenca-passa-da-tabela-do-topo-para-o-rodape.md>) |

Licença: Todos os direitos reservados — ver [LICENSE](../../../LICENSE).
