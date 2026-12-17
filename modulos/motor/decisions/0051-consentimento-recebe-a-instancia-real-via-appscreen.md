# 0051 — `AppScreen.Consent` recebe a instância real, em vez de texto fixo

Resumo em linguagem simples: [decisions/0047](0047-consentimento-informa-finalidade-e-prazo-real.md)
já criou o dado (`collection_purpose`) e a função que traduz o prazo (`retentionPeriodText`), mas
nunca decidiu como esses dois dados chegam até a tela de Consentimento dentro de `MotorApp.kt` — a
tela, hoje, é alcançada por dois caminhos diferentes, e só um deles tinha a instância à mão. Esta
ADR decide isso: `AppScreen.Consent` passa a carregar a instância escolhida, nos dois caminhos.

Convenção dos códigos citados abaixo:
- `EI-REG` — documento 3 (Especificação), seção 6.13.

**Status:** aceito

**Contexto:**

`ConsentScreen.kt` recebe um único `consentText: String` já pronto — quem monta esse texto é
`MotorApp.kt`, nunca a própria tela. Hoje esse texto vem de `conteudoInicialDeTextoDeConsentimento()`
(`ConteudoInicial.kt`, decisions/0042), um texto de exemplo fixo — pendência registrada em
`tasks.md`, com o destino já apontado: usar `instance.collectionPurpose` e
`retentionPeriodText(instance.retentionPeriod)` em vez dele (EI-REG-09).

O problema que falta resolver: `AppScreen.Consent` (`app/ui/MotorApp.kt`) é hoje um `data object`,
sem nenhum dado — e a tela é alcançada por dois caminhos diferentes dentro do `when (current)`:

1. `AppScreen.Configuration`, botão "Iniciar sessão", sem escolha de consentimento lembrada — nesse
   ponto, `pending.instance` (dentro de `PendingSessionStart`) já existe.
2. `AppScreen.Configuration`, toque no lembrete de consentimento (`onConsentReminderClicked`) — esse
   caminho nunca passa por `onStartSessionRequested`, então nenhuma variável equivalente a
   `pending.instance` é preenchida ali; só `selection.instance` (a seleção já resolvida da
   Navegação, decisions/0048) está em escopo nesse ponto.

Como os dois caminhos levam ao mesmo `AppScreen.Consent`, sem dado nenhum anexado a ele hoje, não
há como o `when (current) -> AppScreen.Consent -> ConsentScreen(...)` saber de qual instância montar
o texto, não importa qual dos dois caminhos a pessoa usou pra chegar ali.

Alternativas reais:

1. **`AppScreen.Consent` carrega a `ContentInstance` inteira** (`data class Consent(val instance:
   ContentInstance) : AppScreen`) — escolhida, ver Decisão.
2. **`AppScreen.Consent` carrega só os dois valores já extraídos** (`collectionPurpose: String`,
   `retentionPeriodText: String`) — descartada: obrigaria calcular `retentionPeriodText(...)` em
   cada um dos dois pontos que levam à tela, em vez de uma vez só, no lugar que já renderiza a tela;
   sem ganho real, já que a instância inteira já está disponível nos dois pontos.
3. **`AppScreen.Consent` carrega o texto final já composto** (`consentText: String`) — descartada:
   moveria a composição do texto (um detalhe de exibição) pra dentro da definição do tipo de tela,
   longe de onde `ConsentScreen` de fato é chamada; qualquer ajuste futuro no texto exigiria mexer
   nos dois pontos que montam `AppScreen.Consent`, em vez de só na função que monta o texto.
4. **Reaproveitar `pendingSessionStart` (campo que já existe em `MotorApp()`) como fonte da
   instância, sem mudar `AppScreen.Consent`** — descartada: `pendingSessionStart` só é preenchido no
   caminho 1 acima; no caminho 2 (toque no lembrete), ele continuaria `null` ou com o valor de uma
   sessão anterior — a mesma classe de erro (depender de estado solto, preenchido só por um dos
   caminhos que levam à mesma tela) que já motivou `AppScreen.Configuration` a carregar a seleção
   real como dado próprio, em vez de um campo à parte (decisions/0048).

**Decisão:**

1. `AppScreen.Consent` passa de `data object` para `data class Consent(val instance:
   ContentInstance) : AppScreen`.
2. Os dois pontos que hoje escrevem `current = AppScreen.Consent` passam a escrever
   `current = AppScreen.Consent(selection.instance)` — a seleção real já resolvida pela Navegação
   (decisions/0048), disponível nos dois pontos (`pending.instance`, usado pra montar a
   `PendingSessionStart` do caminho 1, também vem de `selection.instance`, então os dois caminhos
   partem da mesma fonte).
3. O texto mostrado por `ConsentScreen` é montado por uma função nova, privada, dentro de
   `MotorApp.kt` (não em `core` — é só junção de dois textos pra exibição, não lógica de domínio
   reutilizada em mais de um lugar): combina `instance.collectionPurpose` com
   `retentionPeriodText(instance.retentionPeriod)`, chamada no próprio `when (current)`, no lugar de
   `conteudoInicialDeTextoDeConsentimento()`.
4. `conteudoInicialDeTextoDeConsentimento()` é removida de `ConteudoInicial.kt` (`src/debug/` e
   `src/release/`), por ficar sem nenhum chamador — mesmo destino já dado a
   `conteudoInicialDeNavegacao()` quando ela ficou sem uso (decisions/0048).

**Consequências:**

Fecha a pendência "Ligar a tela de Consentimento de verdade..." (`tasks.md`), atendendo `EI-REG-09`
de ponta a ponta nos dois caminhos que levam à tela. `ConsentScreen.kt` em si não muda (continua
recebendo só `consentText: String`) — só quem a chama, dentro de `MotorApp.kt`, muda. Nenhum teste
de `ConsentScreenTest.kt` precisa mudar, já que todos passam um texto arbitrário direto; testes
novos em `MotorAppTest.kt` passam a conferir o texto real (finalidade e prazo) nos dois caminhos.

## Referências

Nenhuma fonte externa nova — decisão de engenharia interna, apoiada só em
[decisions/0047](0047-consentimento-informa-finalidade-e-prazo-real.md) e
[decisions/0048](0048-conversao-da-hierarquia-em-entradas-de-navegacao.md), já citadas acima.
