# Handoff — NEXO (raiz)

> Resumo curto de "onde o projeto está" e "o que fazer a seguir" —
> só ponteiro, nunca detalhe. Detalhe de verdade mora em `TASKS.md`
> (raiz) e nos documentos do módulo em questão. Modelo pro `handoff.md`
> de cada módulo dentro de `modulos/<nome>/docs/`.

## Índice
- [Estado atual](#estado-atual)
- [Próximo passo](#proximo-passo)

## Estado atual

- Cascata completa do modelo em V do motor aprovada (versão 1.0.0):
  [conceito](<docs/docs-VMODEL-visao-geral/1 - documento-de-conceito-geral.md>),
  [requisitos](<docs/docs-VMODEL-visao-geral/2 - requisitos-conceito-geral.md>),
  [especificação](<docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>),
  [projeto arquitetônico](<docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>)
  e [projeto detalhado](<docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>).
- [`modulos/_template/`](modulos/_template/) — molde de módulo, agora
  com controle de versão em todo arquivo.
- Módulo [motor](modulos/motor/) criado — desenho de código, contrato
  de dado e decisões de linguagem/framework já registrados.
- Código do módulo motor em andamento, dentro de
  [`modulos/motor/core/`](modulos/motor/core/): pacotes `search` (busca
  aproximada), `hierarchy` (cadastro e navegação hierárquica),
  `session` (lógica de uma partida — validação, erro, pular, dica,
  encadeamento, pausa/retomada) e `content` (leitura e validação do
  pacote de conteúdo) já escritos. Projeto Android mínimo do
  módulo [`modulos/motor/app/`](modulos/motor/app/) também já existe,
  sem tela de verdade ainda — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Cobertura de teste dos pacotes `search`, `hierarchy`, `session` e
  `content` revisada contra a documentação; cinco lacunas fechadas com
  teste novo, sem divergência de comportamento encontrada — ver
  [modulos/motor/docs/analysis.md](<modulos/motor/docs/analysis.md#2026-08-14-revisao-de-cobertura-de-teste-dos-pacotes-core>).
  Um sexto ponto (comportamento da busca aproximada com termo vazio)
  formalizado como decisão — ver
  [modulos/motor/decisions/0014](<modulos/motor/decisions/0014-busca-aproximada-com-termo-vazio.md>).
- Pacote `connectivity` completo (lado `core` e lado `app`) — lê a
  peça física direto pela antena do celular ou pelo acessório externo
  por Bluetooth; testado por teste automático dos dois lados (`core`
  desde o início, `app` desde 17-08-2026) — ver
  [modulos/motor/decisions/0015](<modulos/motor/decisions/0015-fronteira-entre-core-e-app-no-pacote-connectivity.md>)
  a
  [modulos/motor/decisions/0018](<modulos/motor/decisions/0018-estrategia-de-permissao-de-bluetooth-e-nfc.md>).
  Registrado que é a pessoa quem decide usar NFC ou Bluetooth, nunca
  uma escolha automática do aplicativo (decisions/0017).
- Achado: o acessório leitor (Bluetooth + NFC) provavelmente depende
  de homologação da ANATEL antes de poder ser usado ou vendido no
  Brasil — nenhum documento da cascata trata disso; pendência nova,
  ainda sem decisão — ver
  [modulos/motor/docs/tasks.md, Em aberto](<modulos/motor/docs/tasks.md#em-aberto>).
- Registro interno de sessão completado (horário de cada acontecimento,
  sugestão de estudo exibida, pausa distinta de ociosidade — os três já
  exigidos pela Especificação, faltavam no código); pacote `content`
  atualizado pro contrato de dado `2.0.0`; pacotes `summary` e `report`
  escritos, este último dividido entre `core` (dado puro) e `app`
  (desenho do PDF, escrita no aparelho) — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- `ViewModel` da sessão escrito (`app/ui/SessionUiState.kt`,
  `SessionViewModel.kt`) — liga leitura de peça, lógica de sessão e o
  que a tela mostra; correção registrada numa decisão anterior que
  tinha adiado o conteúdo do estado sem necessidade — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- `CLAUDE.md` reorganizado — leitura obrigatória movida pro início do
  documento; dezesseis documentos (`TASKS.md`, `HANDOFF.md`,
  `README.md`, `modulos/README.md`, README da cascata VMODEL,
  `_template/` inteiro, `handoff.md`/`concept.md` do módulo motor)
  agora carregam automaticamente em toda sessão, confirmado por teste
  ao vivo; os cinco documentos numerados da cascata e o `prompt
  model.txt` continuam como leitura manual obrigatória — ver
  [TASKS.md, Em aberto](<TASKS.md#em-aberto>).
- Geração do relatório de saída antes de apagar a sessão pausada
  resolvida (EI-PAU-04) — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Gatilho de ociosidade resolvido (EI-PAU-06) — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Ferramenta de teste decidida para os cinco pontos do módulo `app`
  ainda sem comportamento checado (Bluetooth, NFC, escrita/
  compartilhamento de relatório, `ViewModel`, PDF) — escrita dos
  testes em si segue como pendência própria — ver
  [modulos/motor/decisions/0025](<modulos/motor/decisions/0025-ferramenta-de-teste-do-modulo-app.md>).
- Os quatro pontos do módulo `app` que não exigem aparelho ou emulador
  (Bluetooth, NFC, escrita/compartilhamento de relatório no caminho
  novo, `ViewModel`) já testados de verdade — só o desenho do PDF e o
  caminho antigo de escrita de relatório (Android 7 a 9) seguem como
  pendência, por exigirem aparelho. O teste do `ViewModel` (a peça que
  liga leitura de peça, sessão e tela) tinha ficado bloqueado por
  faltar decidir a forma exata de duas partes internas do código —
  resolvido em
  [modulos/motor/decisions/0026](<modulos/motor/decisions/0026-forma-de-sessionstate-tipos-de-content-e-construtor-do-viewmodel.md>);
  ao escrever o teste só a partir do que ficou decidido, sem abrir
  código, uma divergência real apareceu (o código já usava uma forma
  melhor que a decidida — sem duplicar dado que já existe em outro
  lugar) — corrigida via
  [modulos/motor/decisions/0027](<modulos/motor/decisions/0027-sessionstate-referencia-o-evento-atual-pelo-nome.md>),
  não revertendo o código pra bater com a decisão errada.
- Mecanismo que combina o recorte de temas com o recorte de eventos de
  cada tema, pra uma sessão que atravessa mais de um assunto, decidido
  e já escrito, com teste rodado de verdade — ver
  [modulos/motor/decisions/0028](<modulos/motor/decisions/0028-combinacao-do-recorte-de-temas-e-eventos-numa-sessao.md>).
- Responsabilidade pela aparência visual das telas do motor decidida —
  mora dentro do próprio módulo, numa casca única compartilhada por
  toda instância, nunca num módulo separado — ver
  [modulos/motor/decisions/0029](<modulos/motor/decisions/0029-aparencia-visual-das-telas-mora-no-motor.md>).
- Padrão de navegação hierárquica das telas do motor (instância, tema,
  evento) decidido — expansão em acordeão, igual em celular e tablet,
  ver
  [modulos/motor/decisions/0030](<modulos/motor/decisions/0030-padrao-de-navegacao-hierarquica-de-conteudo.md>).
- Jetpack Compose decidido como ferramenta de desenho de tela do
  módulo `app`, destravando o desenho visual das telas — ver
  [modulos/motor/decisions/0031](<modulos/motor/decisions/0031-jetpack-compose-como-ferramenta-de-desenho-de-tela.md>).
- Gatilho de toque entre os oito estados da tela de jogo do motor
  decidido — toque livre em situações sem decisão real, botão nomeado
  quando existe escolha ou consequência, com duas fontes oficiais
  independentes — ver
  [modulos/motor/decisions/0032](<modulos/motor/decisions/0032-gatilho-de-toque-entre-estados-do-sessionscreen.md>).
- Formato de aparelho das telas do motor decidido — celular primeiro,
  sempre a versão de referência completa; tablet só ganha leiaute
  diferente onde há necessidade real reconhecida (hoje, só na tela de
  Configuração da sessão) — ver
  [modulos/motor/decisions/0033](<modulos/motor/decisions/0033-formato-de-aparelho-leiaute-responsivo.md>).
- Mecanismo de carregamento aos poucos do acordeão de navegação das
  telas do motor decidido — ver
  [modulos/motor/decisions/0034](<modulos/motor/decisions/0034-mecanismo-de-carregamento-preguicoso-do-acordeao-de-navegacao.md>).
- Esqueleto (leiaute) das 16 entradas de tela restantes do motor
  escrito, fechando o passo 2 do método de desenho visual — ver
  [modulos/motor/design/wireframe.md](modulos/motor/design/wireframe.md).
- Sistema visual (cor, tipografia, forma, contraste, área de toque)
  das telas do motor decidido, fechando o passo 3 do método de desenho
  visual — ver
  [modulos/motor/decisions/0035](<modulos/motor/decisions/0035-sistema-visual-cor-tipografia-forma-contraste.md>).
- Protótipo navegável das 17 telas do motor montado e avaliado contra
  as dez heurísticas de usabilidade de Nielsen, fechando o passo 4 (e
  último) do método de desenho visual — ver
  [modulos/motor/decisions/0036](<modulos/motor/decisions/0036-ferramenta-e-fidelidade-do-prototipo-navegavel.md>).
  Escrever o código real das telas, em Jetpack Compose, segue como
  pendência própria.
- Módulo `conformidade` e as ferramentas internas ligadas a ele
  (ganchos do Claude Code e do git nativo, agentes de revisão,
  `MANUAL.md`, `FRASES-DE-CONFIRMACAO.md`,
  `configurar-protecao-branch.sh`, `scripts/`, gabarito de PR,
  configuração de estilo de prosa) retirados do envio para o
  repositório remoto, por terem subido por engano -- seguem existindo
  e funcionando só neste computador.
- As 17 entradas de tela do motor estão escritas, testadas e
  encadeadas de verdade no aplicativo — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Achados das três rodadas de revisão de PR das telas do motor
  resolvidos (campo editável, testes de tela novos, divergências de
  código corrigidas, índice de decisões do módulo atualizado) — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Aviso de NFC/Bluetooth desligado no aparelho, achado de revisão de
  PR, resolvido na tela de jogo do motor — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Ausência da barra de título nativa do Android, pendente de
  confirmação visual desde 01-09-2026, confirmada — limite de
  ambiente do emulador local contornado rodando o emulador sem
  janela — ver [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Gatilho de Consentimento e de Importar conteúdo no encadeamento do
  motor decidido e implementado — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Lugar de guarda do conteúdo importado no aparelho decidido e
  implementado, com a ligação real do seletor de arquivo — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Campo de finalidade da coleta e tradução do prazo de retenção pra
  frase legível, pra tela de Consentimento, decididos (`EI-REG-09`) —
  ver [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Lista de Navegação do motor lendo de verdade as instâncias já
  importadas (acordeão com expandir/recolher real), em vez do dado de
  exemplo fixo de antes, e resolvendo a instância/tema/evento reais ao
  tocar numa entrada-folha, em vez de só trocar de tela — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Tela de jogo do motor ligada de verdade à lógica real de sessão
  (`SessionViewModel`), em vez de conteúdo de demonstração — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Tela de jogo do motor mostrando a imagem real do fotograma na
  referência, em vez do caminho do arquivo como texto — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Tela de Consentimento do motor mostrando a finalidade e o prazo
  reais da instância, em vez do texto de exemplo fixo — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Leitura de peça física (NFC ou Bluetooth) do motor ligada de verdade
  à sessão em jogo — jogar com peça física deixa de ser impossível,
  salvo o pedido de permissão de Bluetooth em si, ainda pendente — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Pedido de permissão de Bluetooth em tempo de execução, no momento de
  iniciar uma sessão, escrito — jogar pelo acessório externo deixa de
  exigir que a permissão já tenha sido concedida por fora do
  aplicativo — ver [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Mecanismo de exportar/compartilhar o relatório da tela de Resultado
  redesenhado — deixa de salvar sozinho, passa a exigir pedido
  explícito — ver [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Botão "Exportar", janela de formato e aviso de saída sem exportar da
  tela de Resultado do motor implementados e testados — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Lacuna consciente, deixada em aberto na mudança acima, contra duas
  exigências aprovadas (sempre sobra relatório recuperável depois),
  fechada: cópia automática e escondida do relatório mais recente,
  sem tela de histórico — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Cópia automática e escondida do relatório mais recente implementada e
  testada — reaberta na tela de Resultado ao abrir o aplicativo, com o
  registro da sessão guardado no lugar do texto pronto — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Achado: a peça lida enquanto a imagem de referência do começo da
  sessão está na tela é ignorada, e uma sessão real fica parada ali;
  pendência nova, junto com outras três abertas na mesma implementação
  — ver
  [modulos/motor/docs/tasks.md, Em aberto](<modulos/motor/docs/tasks.md#em-aberto>).
- Peça lida com a imagem de referência na tela — no começo da sessão
  ou de cada evento encadeado — contando como tentativa, como qualquer
  outra, confirmado também num aparelho de verdade — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Achado: sem a permissão de Bluetooth, a leitura por NFC também não
  chega na sessão; pendência nova — ver
  [modulos/motor/docs/tasks.md, Em aberto](<modulos/motor/docs/tasks.md#em-aberto>).
- Achado, no teste num aparelho de verdade (Android 16): o topo das
  telas fica por baixo da barra do relógio, e parte dos textos sai
  escura sobre fundo escuro; pendências novas — ver
  [modulos/motor/docs/tasks.md, Em aberto](<modulos/motor/docs/tasks.md#em-aberto>).
- Separação entre a ligação da leitura por NFC e a do acessório por
  Bluetooth com a sessão em jogo decidida, implementada e confirmada
  num celular de verdade — a leitura por NFC deixa de depender da
  permissão de Bluetooth, e toda saída da sessão desfaz a ligação da
  leitura de peça com ela — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Achados: com a sessão pausada, a peça lida ainda conta como
  tentativa; "Sair da sessão", na tela de sessão pausada, não pede
  confirmação nem gera o relatório; girar o aparelho no meio de uma
  sessão perde a sessão; uma peça lida no mesmo instante de um toque
  na tela pode apagar um registro; e, no teste num celular de verdade,
  o tempo sem tentativa vencido pausa a sessão sem nada mudar na tela;
  pendências novas — ver
  [modulos/motor/docs/tasks.md, Em aberto](<modulos/motor/docs/tasks.md#em-aberto>).
- Peça lida com a sessão pausada deixando de contar como tentativa, e o
  tempo sem tentativa vencido levando à mesma tela de sessão pausada do
  botão de pausar, decididos e implementados — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- Falha isolada de um teste do motor investigada, e testes de tela
  passados pra versão nova da ferramenta de teste — ver
  [modulos/motor/docs/handoff.md](modulos/motor/docs/handoff.md).
- [TASKS.md, Resolvidas](TASKS.md#resolvidas) — pendências já corrigidas.

## Próximo passo

- [TASKS.md, Em aberto](TASKS.md#em-aberto) — pendência aberta atual.
