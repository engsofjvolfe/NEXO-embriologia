# 0046 — Armazenamento do conteúdo importado

Resumo em linguagem simples: depois que uma pessoa importa um pacote de conteúdo (o arquivo `.zip`
com temas, eventos e fotogramas de uma instância), o aplicativo precisa continuar enxergando esse
pacote da próxima vez que abrir — hoje ele simplesmente desaparece, porque nada grava nada em
disco. Esta ADR decide onde esse pacote fica guardado, com qual nome, e o que acontece quando a
pessoa importa de novo um pacote com o mesmo nome de instância de um que já existia.

Convenção dos códigos citados abaixo:
- `EI-CFG` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.14.
- `EI-NAV` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.15.
- `EI-REG` — [`3 - especificacao-conceito-geral.md`](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>), seção 6.13.
- `DA-ARM` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.3.
- `DA-IMP` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.4.
- `DA-CFG` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.5.
- `PD-IMP` — [`5 - projeto-detalhado.md`](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>), seção 6.3.

**Nota de leitura — marcador `[REVISAR-EXTERNO]`:** mesmo marcador já usado nas ADRs anteriores
deste módulo. Os trechos abaixo marcados descrevem documentação oficial de um terceiro
(Android/Google) — não uma decisão deste projeto, sujeita a mudar em qualquer revisão futura dela.
Quem ler este documento depois deve tratar esse conteúdo como possivelmente desatualizado e
reconfirmar na fonte oficial (seção Referências) antes de usar como base pra mudar código.

**Status:** aceito

**Contexto:**

`architecture.md`, seções "Ponto de entrada real (MotorApp)" e pacote `content`, e `tasks.md`
já registram a mesma lacuna em três lugares: o pacote aceito por `ImportContentScreen` não é
persistido, e [decisions/0013](0013-desenho-do-pacote-content.md) já nomeia duas alternativas pra
quando um nome de instância já existente é reimportado ("substituir, manter as duas"), deixando a
escolha entre elas, de propósito, "fora do escopo deste pacote", "numa camada de armazenamento
ainda não desenhada".

O precedente direto pra "onde guardar" já existe neste módulo, aplicado a outro dado:
[decisions/0010](0010-persistencia-do-estado-de-sessao-pausada.md) decidiu que `core/session` grava
o estado de sessão pausada em disco sem que `core` dependa de nenhuma classe do Android (`Context`)
— usando só `java.io.File`, com o caminho de verdade decidido por `app`. `ContentPackageArchive`
(`core/content`) já lê um pacote `.zip` com `java.util.zip.ZipFile`, a mesma classe de Java puro que
só pede um `File` — nenhuma razão nova pra reabrir a discussão já fechada em `decisions/0010` sobre
isolar `Context` atrás de uma interface; o motivo que justificaria isso (dependência instável,
presa a uma plataforma, difícil de testar) não se aplica a `File`, pela mesma análise de lá.

Existe, porém, um precedente *oposto* no mesmo módulo, que precisa ser distinguido, não ignorado:
[decisions/0019](0019-mecanismo-de-geracao-guarda-e-compartilhamento-do-relatorio.md) escolheu
guardar o relatório de sessão na pasta **pública** "Downloads" do aparelho, rejeitando
explicitamente a área privada do aplicativo — motivo citado ali: `EI-REG-06` exige que a pessoa
"continue podendo consultar o mesmo relatório depois... direto no aparelho", sem depender de abrir
o NEXO de novo, e que o arquivo apareça no gerenciador de arquivos comum. Esse requisito é
específico de **relatório** (dado sobre o que a pessoa jogou, EI-REG-01 a EI-REG-09) — nenhum
documento da cascata estende essa mesma exigência a **pacote de conteúdo importado** (dado que
quem organiza o conteúdo escreveu, não a pessoa que joga). `DA-ARM-01`, a única exigência que de
fato cobre os dois casos, pede só "local, sem servidor" — satisfeito igualmente por área privada ou
pública. Sem a exigência específica de `EI-REG-06`, a escolha certa pro conteúdo importado volta a
ser a área privada (`decisions/0010`), pelo mesmo motivo que já valia lá: mais simples, sem
permissão de armazenamento externo a declarar, sem risco de a pessoa apagar o arquivo por engano
pelo gerenciador de arquivos do aparelho (o que inutilizaria uma instância inteira sem aviso do
NEXO).

Duas perguntas específicas, sem resposta em nenhum documento já aprovado:

1. **Guardar o pacote original, ou guardar só o `ContentInstance` já interpretado?** O
   `ContentInstance` (gerado por `importContentPackage`) não carrega nenhuma imagem — cada
   `Frame.image` é só um caminho de texto dentro do `.zip` original (`DA-IMP-02`), lido sob demanda
   por `ContentPackageArchive.readImage`. Guardar só o `ContentInstance` ainda exigiria manter o
   `.zip` original em algum lugar pra entregar imagem — então guardar as duas formas seria duplicar
   o mesmo dado em dois formatos, sem necessidade.
2. **Substituir, ou manter as duas, quando o nome da instância reimportada já existe?**
   `EI-CFG-02` já exige nome único entre instâncias — "manter as duas" com o mesmo nome violaria
   essa exigência direto, a não ser que o motor inventasse algum esquema de desambiguação (sufixo,
   por exemplo) que nenhum documento pede nem sugere. Sobra, na prática, "substituir" como única
   alternativa real que não contraria `EI-CFG-02`.

**Decisão:**

1. **O pacote `.zip` original é guardado como está, nunca reconvertido pra outro formato.** O
   `ContentInstance` em memória continua sendo sempre derivado por `importContentPackage`, a partir
   do manifesto lido de dentro do `.zip` guardado — nunca persistido numa segunda forma separada.
   Reaproveita código já testado (`ContentImport.kt`), evita duas fontes de verdade pro mesmo dado,
   e resolve a pergunta das imagens de graça (elas continuam vindo de dentro do mesmo `.zip`, sem
   nenhum mecanismo novo).

2. **`core/content` grava e lê usando só `java.io.File`, nunca uma API de armazenamento do
   Android** — mesmo padrão de `decisions/0010`, decisão 1, agora aplicado ao pacote de conteúdo em
   vez do estado de sessão. O diretório onde os pacotes ficam é recebido como parâmetro; decidir o
   diretório de verdade (`context.filesDir`, área privada do aplicativo — ver Contexto, distinção
   com `decisions/0019`) é responsabilidade do módulo `app`, único com acesso a `Context` — mesma
   divisão de `decisions/0010`, decisão 2.

3. **Cada pacote guardado é nomeado a partir do `name` da própria instância, sanitizado pra virar
   um nome de arquivo seguro.** É o único dado que `EI-CFG-02` já garante único — a pessoa não
   escolhe o nome do arquivo `.zip` que seleciona, então esse nome de arquivo original é descartado.
   A sanitização troca qualquer caractere fora de letras, dígitos, `.`, `_` e `-` por `_`, porque
   `name` é texto livre (só `minLength: 1` no esquema — `concept.md`, Contrato de dado) e precisa
   virar um nome de arquivo válido em qualquer sistema de arquivos, sem exigir validação adicional
   no esquema em si (que continua sendo dado puro, sem essa regra de apresentação —
   `modulos/README.md`, Como escrever).

4. **Reimportar um pacote cujo nome de instância já existe substitui o pacote antigo** — resolve a
   pergunta 2 (acima) a favor de "substituir", a única das duas alternativas de `decisions/0013`
   compatível com `EI-CFG-02`. Substituir direto é também o comportamento já natural de `DA-CFG-02`
   ("não existe conteúdo incompleto, mas disponível") — ou o pacote novo passa inteiro pela
   validação e substitui, ou é recusado e o pacote antigo continua intacto; nunca um estado misto.

5. **Listar as instâncias já guardadas é reabrir cada pacote e rodar `importContentPackage` de
   novo**, nunca ler um índice separado guardado à parte. Reaproveita a mesma validação já testada;
   o custo de reparsear um manifesto JSON a cada abertura da tela de Navegação é desprezível perto do
   ganho de nunca ter duas representações do mesmo pacote podendo divergir entre si.

API pública, esboço (core, sem nenhuma dependência de Android):

```kotlin
// core/content/ContentPackageStorage.kt
fun sanitizeInstanceFileName(instanceName: String): String
fun storeContentPackage(sourceFile: File, storageDirectory: File): ContentImportResult
fun listStoredContentInstances(storageDirectory: File): List<ContentInstance>
```

Do lado `app`: o seletor de arquivo é o `ACTION_OPEN_DOCUMENT` da própria Storage Access Framework
do Android (já decidido em `DA-IMP-04` — "a tela padrão do sistema Android de escolher arquivo"),
chamado pela API moderna de resultado de atividade, `ActivityResultContracts.OpenDocument`
(`androidx.activity`, já dependência deste módulo) — devolve um `Uri` de conteúdo, nunca um `File`
direto; `app` copia os bytes desse `Uri` (via `ContentResolver.openInputStream`) pra um arquivo
temporário antes de chamar `storeContentPackage`, porque `core` só sabe trabalhar com `java.io.File`
(decisão 2 acima). `[REVISAR-EXTERNO]` Confirmado direto nas duas fontes oficiais (seção
Referências): a documentação de treinamento do Android descreve `ACTION_OPEN_DOCUMENT` como a ação
que "permite que os usuários selecionem um documento ou arquivo específico para abrir" (GOOGLE,
[s.d.]a); a referência de `ActivityResultContracts.OpenDocument` confirma que essa classe é "um
`ActivityResultContract` para pedir que o usuário abra um documento, recebendo seu conteúdo como um
`Uri`" do tipo `file:`/`http:`/`content:`, com a entrada sendo "os tipos MIME pra filtrar" (GOOGLE,
[s.d.]b) — exatamente o par (filtrar por `application/zip`, devolver um `Uri`) que a implementação
usa.

**Consequências:**

`core/content` ganha um arquivo novo, testável só com `kotlin-test` (arquivo temporário comum, sem
simular nada do Android) — mesma consistência já mantida em todo o resto de `core`. `app` passa a
chamar de verdade o seletor de arquivo e `storeContentPackage` a partir de `AppScreen.ImportContent`,
fechando a lacuna "o pacote aceito... ainda não é persistido" registrada em `decisions/0045`.

Fica de fora desta decisão, registrado como pendência nova em `tasks.md`:

- **O pacote guardado ainda não aparece na lista real de `AppScreen.Navigation`.** Decisões/0045
  presumia que isso seria resolvido junto com esta ADR — não é: a lista de Navegação hoje não tem
  nenhuma lógica real de percorrer a hierarquia (instância → tema → evento) nem de reagir a toque
  pra expandir um nível, só dado de exemplo fixo (`ConteudoInicial.kt`, `decisions/0042`); ligar o
  resultado desta ADR a uma Navegação de verdade depende dessa lógica, ainda não desenhada — mesmo
  assunto da pendência "ligar `SessionViewModel` de verdade à tela de jogo", não desta. A instância
  guardada por esta ADR também não é usada pra exibir imagem real na tela "Referência", pela mesma
  razão: `decisions/0038`, pontos 3 e 4, já previa que manter um `ContentPackageArchive` acessível
  pra tela consumir imagem sob demanda dependia exatamente desta pendência — resolver onde o pacote
  fica guardado não resolve, sozinho, manter essa instância viva durante o jogo.
- **O aplicativo ainda não inclui nenhum pacote de conteúdo de fábrica** (`DA-IMP-03`) — continua
  dependendo inteiramente de uma importação manual, mesmo depois desta ADR. Não é regressão desta
  tarefa (nunca existiu), só nunca tinha virado pendência própria em `tasks.md` antes.
- **Retomar uma sessão pausada continua sem reconstruir a sessão de verdade.** Esta ADR resolve
  onde o *conteúdo* fica guardado, mas `SessionState` (`decisions/0027`) não guarda a que instância
  uma sessão pertence, e `SessionConfiguration` (`core/report`) nunca é persistida — as duas faltas
  juntas, não só o conteúdo, são o que impede reconstruir o `SessionViewModel` ao retomar. Achado
  completo em
  [findings.md](<../docs/findings.md#2026-12-14-retomar-sessao-pausada-tambem-depende-de-sessionconfiguration-nunca-persistida>).

## Referências

Fontes externas consultadas para embasar esta decisão, no formato definido pela norma ABNT NBR 6023
(Informação e documentação — Referências). Citadas no corpo do documento como (ENTIDADE, ano).

GOOGLE. **Access documents and other files from shared storage**. Android Developers, [s.d.]a.
Disponível em: https://developer.android.com/training/data-storage/shared/documents-files. Acesso
em: 14 dez. 2026.

GOOGLE. **ActivityResultContracts.OpenDocument**. Android Developers, [s.d.]b. Disponível em:
https://developer.android.com/reference/androidx/activity/result/contract/ActivityResultContracts.OpenDocument.
Acesso em: 14 dez. 2026.
