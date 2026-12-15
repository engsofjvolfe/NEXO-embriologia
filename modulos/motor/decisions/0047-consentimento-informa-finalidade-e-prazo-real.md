# 0047 — Consentimento informa finalidade e prazo real de retenção (EI-REG-09)

Resumo em linguagem simples: a tela que pede autorização pra guardar
dado que identifique quem joga precisa dizer, nesse momento, por
quanto tempo o dado fica guardado e para quê ele está sendo coletado.
O prazo já existia como dado configurável por conteúdo; a finalidade
nunca teve um lugar próprio pra ser escrita. Esta ADR cria esse lugar
(um campo novo, ao lado do prazo) e decide como os dois chegam até a
tela, traduzidos pra frase legível.

Convenção dos códigos citados abaixo:
- `EI-REG` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.13.
- `EI-CFG` — mesmo documento, seção 6.14.
- `RNF-MOD` — [`2 - requisitos-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/2 - requisitos-conceito-geral.md>), seção 7.

**Status:** aceito

**Contexto:**

`EI-REG-09` exige que o motor "informa a finalidade e o prazo no
momento do consentimento". O prazo de retenção já tem campo próprio no
contrato de dado (`retention_period`, obrigatório por instância), mas
`EI-CFG-01` — a tabela que lista todo parâmetro de conteúdo obrigatório
— nunca criou um parâmetro equivalente para a finalidade. Esse buraco
já tinha sido identificado como nota de acompanhamento em
[decisions/0045](0045-gatilho-de-consentimento-e-importar-conteudo.md)
(07-09-2026), que decide só *quando* a tela de Consentimento aparece,
nunca *o que* ela precisa dizer, e aponta pra esta pendência.

Como `3 - especificacao-conceito-geral.md` é um documento já aprovado
da cascata (Situação: Aprovado), ele nunca é reescrito pra acrescentar
esse parâmetro — qualquer correção desse tipo nasce no módulo, não no
documento aprovado. Precedente direto:
[decisions/0021](0021-quem-monta-o-texto-de-resumo-e-sintese.md) já
acrescentou um campo novo (`summary_fragment`) ao contrato de dado
deste módulo (`concept.md`) por motivo equivalente — uma exigência já
aprovada (lá, `EI-RET-04`) sem parâmetro correspondente em nenhum
documento da cascata.

Alternativas consideradas:

1. **Texto fixo e genérico pra finalidade, sem campo novo** — a tela
   mostraria sempre a mesma frase de finalidade, só o prazo vindo do
   dado real. Descartada: `EI-REG-09` liga o prazo "à duração da
   atividade ou pesquisa que motivou a coleta" — a finalidade real
   pode variar bastante entre aplicações (uma atividade comum de sala
   de aula não é a mesma coisa que uma pesquisa acadêmica com
   aprovação de comitê de ética, possibilidade que `EI-REG-03` já
   prevê). Um texto fixo arriscaria descrever errado a finalidade real
   em parte dos casos — o oposto do que `EI-REG-09` pede.
2. **Campo novo, obrigatório, no contrato de dado (`collection_purpose`),
   ao lado de `retention_period`** — escolhida. Mesma lógica já usada
   pro prazo: "cada conteúdo define o seu, o motor nunca impõe um
   padrão" (`EI-CFG-01`).
3. **Mistura: finalidade sempre genérica (`RNF-MOD-01` — o motor não
   conhece o assunto de nenhum conteúdo), só o prazo real** —
   descartada pelo mesmo motivo da alternativa 1. `RNF-MOD-01` fala do
   motor não conhecer *assunto* (tema, evento); finalidade de coleta de
   dado não é assunto de conteúdo, é motivo legal da coleta — algo que
   quem monta o conteúdo sempre sabe, o motor nunca.

Fonte oficial consultada: Lei nº 13.709/2018 (LGPD), art. 15, inciso
I — o fim do tratamento de um dado pessoal depende de "verificação de
que a finalidade foi alcançada ou de que os dados deixaram de ser
necessários" (BRASIL, 2018, art. 15, I). Confirma, na própria lei, que
finalidade e prazo são duas informações distintas — a primeira é a
condição; o prazo é consequência dela —, nunca uma coisa só, reforçando
a escolha da alternativa 2 sobre a 1 e a 3.

**Decisão:**

1. Campo novo, obrigatório, em `instance`, no contrato de dado deste
   módulo: `collection_purpose` (texto, mínimo 1 caractere) — ao lado
   de `retention_period`, escrito por quem monta aquele conteúdo
   específico, sem valor padrão do motor (mesma regra de
   `retention_period`, `EI-CFG-01`).
2. `schema_version` do contrato sobe de `2.0.0` para `3.0.0` — campo
   novo obrigatório quebra compatibilidade com pacote de conteúdo já
   válido na versão anterior, mesma regra já usada na criação de
   `summary_fragment` (decisions/0021).
3. A tela de Consentimento passa a receber os dois dados reais da
   instância já carregada — `collection_purpose`, direto, e
   `retention_period`, convertido do formato técnico (ISO 8601,
   ex.: `P6M`) pra uma frase legível em português (ex.: "6 meses") —
   nunca mais um texto de exemplo fixo.
4. A conversão do prazo técnico pra frase legível é uma função pura
   nova, dentro do núcleo do motor (`core/content`) — recebe o texto
   técnico, devolve a frase pronta, sem conhecer tela nem nenhuma
   classe do Android. Mesmo papel que o pacote `summary` já cumpre
   pros textos de resumo: montar dado pronto pra tela usar, nunca
   decidir aparência.

**Consequências:**

`concept.md` (bloco YAML do contrato de dado) ganha o campo
`collection_purpose`; `schemas/pacote-de-conteudo.schema.json`
regerado a partir dele. O tipo que representa a instância, dentro do
pacote `content` (`core`), ganha o campo correspondente; a validação
de importação de pacote passa a exigir esse campo, mesmo padrão de
erro já usado pra qualquer outro campo obrigatório ausente. Qualquer
pacote de conteúdo já existente hoje (nenhum real publicado ainda, só
o que o próprio pacote `content` usa em teste) precisaria ganhar esse
campo pra seguir válido contra o esquema novo. A função de conversão
de prazo é testável isoladamente, sem depender de `session`, `content`
nem de nenhuma classe do Android — mesmo padrão de `search`.

## Referências

Fonte externa consultada para embasar esta decisão, no formato
definido pela norma ABNT NBR 6023 (Informação e documentação —
Referências). Citada no corpo do documento como (BRASIL, ano, art. N).

BRASIL. **Lei nº 13.709, de 14 de agosto de 2018**. Lei Geral de
Proteção de Dados Pessoais (LGPD), art. 15. Brasília, DF: Presidência
da República, 2018. Disponível em:
https://www.planalto.gov.br/ccivil_03/_ato2015-2018/2018/lei/l13709.htm.
Acesso em: 15 dez. 2026. Nota sobre acesso: o trecho citado foi obtido
por ferramenta de leitura automatizada da página oficial — mesma
limitação de acesso automatizado já registrada em
[`architecture.md`, Referências](<../docs/architecture.md#referências>)
pra outra fonte.
