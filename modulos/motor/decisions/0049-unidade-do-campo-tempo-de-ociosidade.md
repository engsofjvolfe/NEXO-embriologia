# 0049 — Unidade do campo "Tempo de ociosidade" na tela de Configuração

Resumo em linguagem simples: a pessoa digita um número no campo "Tempo
de ociosidade" antes de começar a jogar. Esta ADR decide o que esse
número representa — segundos, não minutos nem milissegundos.

Convenção dos códigos citados abaixo:
- `EI-NAV-05`, `EI-PAU-06` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seções 6.15 e 6.12.
- `EI-CFG-01` — mesmo documento, seção 6.14.

**Status:** aceito

**Contexto:**

`EI-NAV-05`/`EI-PAU-06` já exigem que esse valor seja escolhido na
configuração de cada sessão, e
[decisions/0024](0024-mecanismo-do-gatilho-de-ociosidade.md) já fixou
o mecanismo que usa esse valor (`idleThresholdMillis`, contado por uma
corrotina) — mas nenhum documento da cascata, nem aquela ADR, decide a
*unidade* do número que a pessoa digita no campo de texto da tela
(`idleThresholdText`, `SessionConfigurationScreen.kt`). Esse campo já
existia antes desta tarefa, sem nenhum código consumindo o texto
digitado (`SessionViewModel` nunca era instanciado) — a pendência
"Ligar `SessionViewModel` de verdade..." (`tasks.md`) precisa converter
esse texto num número de milissegundos de verdade, tornando essa
escolha inevitável agora.

Três alternativas reais:

1. **Milissegundos** — mesma unidade que o resto do código já usa
   internamente (`idleThresholdMillis`). Mais simples de implementar,
   mas pouco natural pra uma pessoa digitar (ociosidade de dois minutos
   vira "120000").
2. **Minutos** — mais natural pra um tempo de ociosidade (tipicamente
   alguns minutos), mas exige lidar com fração de minuto se alguém
   quiser um valor mais fino.
3. **Segundos** (alternativa escolhida, ver Decisão) — equilíbrio
   entre as duas: número pequeno o bastante pra digitar sem fração (a
   maioria dos tempos de ociosidade razoáveis cabe em dois ou três
   dígitos), sem herdar a unidade interna de implementação só porque é
   a mais fácil de programar.

**Decisão:**

O texto digitado em "Tempo de ociosidade" é interpretado em segundos,
convertido pra milissegundos só no momento de montar a
`SessionConfiguration` real (`idleThresholdMillisFrom`,
`app/ui/SessionConfigurationBuilder.kt`). Texto em branco ou não
numérico não ativa nenhum valor escondido (`EI-CFG-01`: o motor nunca
impõe um padrão) — vira `Long.MAX_VALUE` (efeito prático: a sessão
nunca cai em ociosidade sozinha), nunca um número de segundos
arbitrário.

**Consequências:**

Nenhuma mudança na tela em si — `SessionConfigurationScreen.kt` já
recebia esse campo como texto livre, sem rótulo de unidade nenhum;
essa lacuna (o rótulo "Tempo de ociosidade" não diz a unidade pra quem
usa) fica registrada como achado em `findings.md`, não resolvida por
esta ADR, que só decide o que o motor faz com o número, não o que
aparece escrito na tela. Validar esse valor (impedir texto inválido
antes de a sessão começar) continua fora do alcance: nenhuma tela do
motor valida campo nenhum antes de "Iniciar sessão" hoje.
