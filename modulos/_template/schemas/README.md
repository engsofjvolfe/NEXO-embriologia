# Schemas — <nome do módulo>

<!-- module-doc-type: schemas-index -->

| Campo | Valor |
|---|---|
| Módulo | <nome do módulo> |
| Documento | Schemas — Índice |
| Versão | 0.2.0 |
| Data | <AAAA-MM-DD> |

> Contratos de dado (JSON Schema, Draft 2020-12) das fronteiras deste
> módulo. Gerado, nunca escrito à mão: a fonte única é o bloco YAML
> dentro do `concept.md` que descreve o contrato — este arquivo é a
> saída de uma geração, não um documento redigido à parte. Existe só
> quando o módulo tem fronteira de dado real pra descrever; dado puro,
> sem narrativa; implementação de código valida contra ele
> (`fastjsonschema`) e nunca o contrário.

## Controle de versão

<!-- uma linha por versão publicada deste documento, mais antiga no
topo -- nunca reescrita, só acrescentada; toda mudança de conteúdo real
deste documento sobe a versão (SemVer) e ganha uma linha nova aqui,
junto com o campo Versão da tabela de cabeçalho, que sempre reflete a
última linha desta tabela. Esta versão é do próprio índice -- cada
arquivo `*.schema.json` carrega o próprio `schema_version`,
independente desta. -->

| Versão | Data | Alteração | Origem da alteração |
|---|---|---|---|
| 0.1.0 | <AAAA-MM-DD> | Criação inicial. | Criação inicial |
| 0.2.0 | 08-12-2026 | Licença sai da tabela do topo e passa a ser um rodapé, gerado pela peça `rodape` da prateleira. | Resolução de [decisions/0046](<../../motor/decisions/0046-licenca-passa-da-tabela-do-topo-para-o-rodape.md>), de escopo compartilhado: a ADR cobre explicitamente tanto `_template` quanto `motor` |

Licença: Todos os direitos reservados — ver [LICENSE](../../../LICENSE).
