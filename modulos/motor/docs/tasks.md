# Tasks — Motor

<!-- module-doc-type: tasks -->

| Campo | Valor |
|---|---|
| Módulo | Motor |
| Documento | Tasks |
| Versão | 0.95.0 |
| Data | 30-12-2026 |

> Lista mutável de pendências só deste módulo. Lida depois de
> `concept.md`/`architecture.md`, antes de mexer em qualquer coisa.
> Atualizada direto conforme resolve. Assim que uma pendência vira
> decisão de verdade, o item aqui vira só um ponteiro pra ADR em
> `decisions/` — nunca um resumo paralelo do que a decisão já diz.
> Pendência resolvida (com ou sem ADR) não é apagada — vira item
> riscado na seção `Resolvidas`.
>
> Antes de marcar uma pendência como resolvida: ela envolveu escolher
> entre pelo menos duas alternativas reais? Se sim, a ADR vem
> primeiro (`decisions/000N-titulo.md`) e o item aqui vira só
> ponteiro pra ela — nunca o parágrafo que já explica a escolha
> ficando só aqui, sem ADR nenhuma.
>
> Cada item segue [a regra de escrita geral](../../README.md#como-escrever):
> resumo simples primeiro, detalhe técnico depois.

Convenção dos códigos citados aqui:
- `DA-LEI` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.1.
- `DA-ARM` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.3.
- `DA-REG` — [`4 - projeto-arquitetonico.md`](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>), seção 6.7.
- `PD-LEI` — [`5 - projeto-detalhado.md`](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>), seção 6.1.
- `PD-CON` — [`5 - projeto-detalhado.md`](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>), seção 6.2.
- `PD-IMP` — [`5 - projeto-detalhado.md`](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>), seção 6.3.
- `PD-NAV` — [`5 - projeto-detalhado.md`](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>), seção 6.4.

## Índice
- [Em aberto](#em-aberto)
- [Resolvidas](#resolvidas)
- [Referências](#referências)
- [Controle de versão](#controle-de-versão)

## Em aberto

> Ordem revisada em 03-09-2026: pendências de tela primeiro (resolvem
> mais rápido, é onde o trabalho recente se concentra); pendências do
> acessório físico por último (`firmware`, chip leitor, homologação),
> porque esse acessório não vai existir por enquanto.

- [ ] **Fazer "Sair da sessão", na tela de Sessão pausada, pedir
      confirmação e gerar o relatório, como a saída pela tela de jogo.**

      *Resumo simples:* pela tela de Sessão pausada, sair apaga a
      sessão direto, sem perguntar e sem relatório — pela tela de jogo,
      a mesma saída pede confirmação e mostra o Resultado.

      *Detalhe técnico:* achado completo, com as regras da
      Especificação e do Projeto Arquitetônico que essa saída deixa de
      cumprir, em
      [findings.md](<findings.md#2026-12-28-sair-da-sessao-na-sessao-pausada-nao-pede-confirmacao-nem-gera-o-relatorio>).
      Falta o desenho de como essa saída chega lá — com a sessão lida
      do arquivo, o relatório depende da mesma falta da pendência
      "Persistir a configuração da sessão...", abaixo. Com
      [decisions/0060](<../decisions/0060-ociosidade-leva-a-tela-de-sessao-pausada.md>),
      a tela de Sessão pausada aparece também quando o tempo sem
      tentativa vence — inclusive com o resumo do último evento à
      mostra —, e "Sair da sessão" ali também apaga a sessão sem
      relatório.

- [ ] **Decidir como a sessão sobrevive à tela recriada (girar o
      aparelho, trocar o tema) — hoje ela se perde, e o relógio de
      ociosidade dela continua correndo.**

      *Resumo simples:* girar o celular no meio de uma sessão leva o
      aplicativo de volta à tela inicial, e a sessão perdida ainda pode
      reaparecer depois como "Sessão pausada", sem a pessoa ter pausado.

      *Detalhe técnico:* achado completo em
      [findings.md](<findings.md#2026-12-28-girar-o-aparelho-no-meio-de-uma-sessao-perde-a-sessao>).
      Escolha real entre alternativas — sem ADR ainda.

- [ ] **Decidir onde a peça lida passa pra linha principal do
      aplicativo, antes de chegar à sessão.**

      *Resumo simples:* a peça lida por NFC chega por uma linha de
      execução diferente da dos botões e muda o estado da sessão sem
      proteção; uma coincidência de milésimos de segundo pode apagar um
      registro.

      *Detalhe técnico:* achado completo em
      [findings.md](<findings.md#2026-12-28-a-peca-lida-por-nfc-chega-a-sessao-fora-da-linha-principal-do-aplicativo>).
      Escolha real entre alternativas — sem ADR ainda.

- [ ] **Decidir se a tela de referência mostra o botão "Pular peça" e
      o aviso de conexão do leitor, agora que ela também recebe peça.**

      *Resumo simples:* hoje os dois só aparecem na tela "aguardando
      tentativa". Com a peça lida na referência passando a contar como
      tentativa, a referência também vira um momento de espera por
      peça — e nenhum documento decide se os dois aparecem ali.

      *Detalhe técnico:* raciocínio completo, com os documentos que
      pesam pros dois lados, em
      [analysis.md](<analysis.md#2026-12-27-peca-lida-com-a-referencia-a-mostra-pesquisa-so-em-documento>);
      não repetido aqui. Escolha real entre alternativas (manter a
      referência só com a imagem; ou mostrar os dois ali também, o que
      pode mexer na forma de `SessionScreen.Reference` fixada em
      [decisions/0022](<../decisions/0022-conteudo-do-estado-exposto-pelo-viewmodel.md>))
      — sem ADR ainda. Num aparelho de verdade, com a referência na
      tela e o NFC desligado, nenhum aviso aparece — achado em
      [findings.md](<findings.md#2026-12-27-com-a-referencia-a-mostra-o-aviso-de-nfc-desligado-nao-aparece>).

- [ ] **Decidir o que acontece com uma peça lida enquanto outra
      situação da tela de jogo está à mostra (acerto, negativa, dica,
      sugestão de estudo, resumo, mensagem de pulo).**

      *Resumo simples:* hoje essa leitura é ignorada até a pessoa
      tocar na tela ou num botão. Nenhum documento decide se ela
      deveria contar como tentativa.

      *Detalhe técnico:* raciocínio completo em
      [analysis.md](<analysis.md#2026-12-27-peca-lida-com-a-referencia-a-mostra-pesquisa-so-em-documento>);
      não repetido aqui. Escolha real entre alternativas, sem ADR
      ainda — pode exigir rever como essas situações avançam, hoje
      fixado em
      [decisions/0032](<../decisions/0032-gatilho-de-toque-entre-estados-do-sessionscreen.md>),
      itens 1 a 3.

- [ ] **Decidir se decisions/0032 (gatilho de toque da tela de jogo)
      passa de "proposto" a "aceito".**

      *Resumo simples:* a decisão que fixa como cada situação da tela
      de jogo avança — toque em qualquer lugar, botão com nome, ou peça
      lida — continua marcada como "proposta" desde 29-08-2026, embora
      as telas já sigam ela e outros documentos a tratem como
      decidida.

      *Detalhe técnico:*
      [decisions/0032](<../decisions/0032-gatilho-de-toque-entre-estados-do-sessionscreen.md>)
      segue com `Status: proposto`. O índice
      ([decisions/README.md](<../decisions/README.md>)) a lista desde
      30-08-2026, e o próprio histórico dele já deixou uma ADR
      "proposta" fora da lista até a revisão dela ser confirmada (linha
      0.7.0, ADR 0009). [architecture.md, Ligação com o núcleo do
      motor](<architecture.md#ligação-com-o-núcleo-do-motor>) e o
      [HANDOFF.md](<../../../HANDOFF.md>) da raiz a tratam como
      decidida. Marcar a mudança de status é manutenção permitida numa
      ADR (nota de topo do mesmo índice) — falta a decisão de quem
      conduz o projeto.

- [ ] **Corrigir o protótipo navegável, que também para na tela de
      referência e pula a referência ao continuar pro próximo evento.**

      *Resumo simples:* no protótipo clicável das telas, nenhuma peça
      pode ser simulada com a referência à mostra — toda sessão nova
      fica parada ali. E "Continuar", no fim de um evento, vai direto
      pra espera, sem mostrar a referência do evento seguinte. Também
      falta o tempo sem tentativa: só o botão de pausar leva à Sessão
      pausada, e "Retomar" volta sempre à espera, não à situação em
      que a sessão parou.

      *Detalhe técnico:* achado completo em
      [findings.md](<findings.md#2026-12-27-prototipo-navegavel-tambem-para-na-referencia>).
      O comportamento esperado é o mesmo do aplicativo —
      [decisions/0032](<../decisions/0032-gatilho-de-toque-entre-estados-do-sessionscreen.md>),
      decisão 6, e a referência do evento seguinte ao continuar (regra
      citada no achado). O caminho da ociosidade e o "Retomar": achado
      em
      [findings.md](<findings.md#2026-12-28-prototipo-navegavel-sem-o-caminho-da-ociosidade>);
      o esperado é o de
      [decisions/0060](<../decisions/0060-ociosidade-leva-a-tela-de-sessao-pausada.md>),
      decisões 1 e 4.

- [ ] **Reservar espaço pra barra de status do aparelho em todas as
      telas — num Android 16, o topo de cada tela fica por baixo do
      relógio.**

      *Resumo simples:* num celular de verdade, botões e textos do
      topo das telas ("Sair", "Voltar", "Importar conteúdo", os
      números do Resultado) aparecem por baixo da faixa do relógio e
      da bateria — difíceis de ler e de tocar.

      *Detalhe técnico:* achado completo em
      [findings.md](<findings.md#2026-12-27-no-android-16-o-topo-das-telas-fica-por-baixo-da-barra-de-status>).
      Sem desenho ainda de como cada tela reserva esse espaço.

- [ ] **Fazer textos e o ícone de pausar seguirem a cor do tema escuro
      — hoje parte deles sai preta sobre fundo escuro.**

      *Resumo simples:* no tema escuro do aparelho, "Pacote aceito", a
      mensagem de peça errada, os números do Resultado e o ícone de
      pausar ficam quase invisíveis.

      *Detalhe técnico:* achado completo em
      [findings.md](<findings.md#2026-12-27-textos-e-icone-de-pausa-escuros-sobre-o-fundo-escuro>).
      O contraste exigido já está decidido —
      [decisions/0035](<../decisions/0035-sistema-visual-cor-tipografia-forma-contraste.md>),
      ponto 6 —; falta a implementação.

- [ ] **Decidir o que fazer quando o arquivo da sessão pausada ou o
      da cópia escondida do relatório estiver ilegível — hoje isso
      derruba a abertura do aplicativo.**

      *Resumo simples:* ao abrir, o aplicativo lê sozinho dois
      arquivos que ele mesmo guardou: a sessão pausada e a cópia
      escondida do relatório mais recente. Se um deles estiver
      estragado (por exemplo, uma gravação interrompida no meio), a
      leitura falha e o aplicativo fecha antes de mostrar qualquer
      tela — e de novo a cada abertura, enquanto o arquivo continuar
      lá.

      *Detalhe técnico:* `loadSessionState` (`core/session`,
      [decisions/0010](<../decisions/0010-persistencia-do-estado-de-sessao-pausada.md>))
      e `loadPendingReport` (`core/report`,
      [decisions/0055](<../decisions/0055-copia-automatica-escondida-do-relatorio-mais-recente.md>))
      devolvem nulo só quando o arquivo não existe; com conteúdo que
      não é JSON válido, a leitura (`readJsonFile`,
      `SessionStatePersistence.kt`) lança exceção, e `MotorApp()`
      chama as duas na primeira composição (`launchScreenFor`), sem
      proteção nenhuma. Decidir isso exige escolha real entre
      alternativas (ex.: tratar o arquivo ilegível como inexistente e
      apagá-lo; guardá-lo de lado, sem apagar; avisar a pessoa antes
      de seguir) — sem ADR ainda. Achado na revisão independente da
      implementação de decisions/0055.

- [ ] **Decidir se "Compartilhar", na tela de Resultado, passa a
      percorrer a lista de formatos do relatório, em vez de planilha e
      documento fixos.**

      *Resumo simples:* "Exportar" oferece os formatos a partir de uma
      lista única, guardada como dado; "Compartilhar" manda sempre os
      mesmos dois arquivos, planilha (CSV) e documento (PDF), escritos
      à mão no código. Acrescentar um formato à lista exigiria também
      mexer, à mão, no código de compartilhar.

      *Detalhe técnico:* `ReportFormat` (`core/report`,
      [decisions/0054](<../decisions/0054-exportar-relatorio-somente-sob-pedido-da-pessoa.md>),
      decisão 2) já é o único lugar de dado pra formato.
      `buildReportShareIntent(csvUri, pdfUri)`
      (`app/report/ReportShareIntent.kt`) recebe exatamente dois
      endereços, e `shareReport` (`MotorApp.kt`) escreve CSV e depois
      PDF, um dentro do retorno do outro — a forma que a decisão 4 de
      [decisions/0019](<../decisions/0019-mecanismo-de-geracao-guarda-e-compartilhamento-do-relatorio.md>)
      fixa ("os dois arquivos daquela sessão, CSV e PDF, juntos numa
      única ação"). Mudar isso revê aquela decisão — escolha pra uma
      ADR própria, ainda sem ADR. Achado na revisão independente da
      implementação de decisions/0055.

- [ ] **Escrever num lugar só a regra "erro é tentativa rejeitada" —
      hoje ela aparece em duas funções do núcleo.**

      *Resumo simples:* o núcleo (a parte do aplicativo que guarda as
      regras do jogo) conta erros em dois lugares, cada um com a
      própria cópia da mesma regra: um conta os erros de um evento, o
      outro os da sessão inteira, pra tela de Resultado.

      *Detalhe técnico:* `errorCount` (`core/session/SessionState.kt`,
      erros de um evento, EI-ERR-02) e `reportErrorCount`
      (`core/report/Report.kt`, erros da sessão inteira,
      [decisions/0056](<../decisions/0056-copia-escondida-guarda-o-registro-da-sessao.md>))
      repetem o mesmo teste sobre o registro
      (`it is SessionEvent.AttemptRejected`). Unificar mexe na forma de
      uma das duas funções (por exemplo, `errorCount` com evento
      opcional) — sem decisão ainda. Achado na revisão independente da
      implementação de decisions/0055.

- [ ] **Escrever o teste instrumentado de exportar/compartilhar em
      formato PDF a partir da tela de Resultado, pelo `MotorApp()`
      real.**

      *Resumo simples:* só o caminho que desenha o PDF de verdade
      continua sem teste automatizado.

      *Detalhe técnico:* mesmo limite já registrado na pendência
      "Escrever os testes instrumentados de `ReportPdfRenderer.kt`...",
      logo abaixo — achado em
      [findings.md](<findings.md#2026-12-20-confirmar-saida-deixa-de-exigir-aparelho-para-o-caminho-sem-pdf>).
      Nenhum arquivo de teste instrumentado escrito ainda.

- [ ] **Decidir o que acontece quando um tema "com ordem" não tem
      nenhum evento "com ordem" dentro dele, numa sessão que atravessa
      mais de um tema — hoje isso derruba o aplicativo.**

      *Resumo simples:* o esquema de dado permite cadastrar um tema
      marcado como "com ordem" cujos eventos são todos "avulsos" — uma
      combinação que ninguém decidiu o que significa. Se uma sessão
      precisar atravessar esse tema no meio do caminho (não como ponto
      de entrada nem como último), o aplicativo trava com um erro,
      sem aviso nenhum pra quem joga.

      *Detalhe técnico:* achado completo em
      [findings.md](<findings.md#2026-12-16-tema-ordenado-sem-nenhum-evento-ordenado-derruba-sessionscope>).
      Não é bug desta tarefa — `core/session/SessionScope.kt` já existia
      assim antes (decisions/0028); só ficou alcançável agora que uma
      sessão real atravessa mais de um tema de verdade. Decidir isso
      exige escolha real entre alternativas (ex.: recusar esse pacote
      de conteúdo na importação, tratar o tema como avulso nesse caso,
      ou proteger `SessionScope.kt` com um valor de reserva) — sem ADR
      ainda.

- [ ] **Ligar o campo "Buscar" da tela de Navegação à hierarquia real —
      hoje digitar ali não filtra nada.**

      *Resumo simples:* o campo de busca já aparece na tela, mas
      nenhuma tecla digitada muda a lista mostrada.

      *Detalhe técnico:* `MotorApp.kt` mantém `searchText = ""` e
      `onSearchTextChanged = {}` fixos, sem ligação com
      `navigationEntriesFrom`
      ([decisions/0048](<../decisions/0048-conversao-da-hierarquia-em-entradas-de-navegacao.md>)).
      O comportamento esperado já está decidido —
      [decisions/0030](<../decisions/0030-padrao-de-navegacao-hierarquica-de-conteudo.md>),
      item 4: busca aproximada (`core/search`, PD-NAV-01/02) sobre a
      hierarquia inteira, expandindo sozinho o caminho até cada
      resultado — só falta a implementação, que não fazia parte do
      pedido resolvido em `decisions/0048`. Achado na revisão de PR
      (revisor-visao-de-conjunto).

- [ ] **`architecture.md` diz que `ConteudoInicial.kt` tem "cinco
      funções" — o número real hoje é um.**

      *Resumo simples:* a seção "Ponto de entrada real (MotorApp)" de
      `architecture.md` descreve `ConteudoInicial.kt` (debug e
      release) como tendo cinco funções do padrão
      `conteudoInicialDe*()`. O arquivo, hoje, tem uma só:
      `conteudoInicialDeEstadoDeJogo()`.

      *Detalhe técnico:* achado em duas revisões de PR independentes
      (revisor-visao-de-conjunto, revisor-referencias-cruzadas).
      Decisions/0042 fixou cinco funções originalmente;
      decisions/0048 e decisions/0051 cada uma removeu uma função,
      como consequência de dado real substituindo exemplo fixo, sem
      nenhuma delas atualizar essa contagem em `architecture.md`. Sem
      decisão ainda de quanto detalhe a correção deve carregar (só o
      número atual, ou também qual ADR removeu qual função).

- [ ] **Persistir a configuração da sessão (`SessionConfiguration`) e
      a instância a que ela pertence, pra retomar uma sessão pausada
      reconstruindo o `SessionViewModel` de verdade.**

      *Resumo simples:* hoje, ao reabrir o aplicativo com uma sessão
      pausada, a tela "Sessão pausada" aparece, mas continuar essa
      sessão não é possível de verdade — falta guardar, junto com o
      estado da sessão, qual era a configuração escolhida e de qual
      instância ela veio.

      *Detalhe técnico:* achado novo, revelado ao desenhar
      [decisions/0046](<../decisions/0046-armazenamento-do-conteudo-importado.md>) —
      ver
      [findings.md](<findings.md#2026-12-14-retomar-sessao-pausada-tambem-depende-de-sessionconfiguration-nunca-persistida>).
      Sem desenho ainda de qual API guarda e lê esse dado; a escolha
      provavelmente segue o mesmo padrão já aceito em
      [decisions/0010](<../decisions/0010-persistencia-do-estado-de-sessao-pausada.md>)
      (arquivo simples, núcleo recebe o caminho de fora), mas isso
      ainda não foi decidido numa ADR própria. A cópia escondida do
      relatório já grava a configuração e o nome da instância, só pro
      relatório — forma de `PendingReport` em
      [decisions/0056](<../decisions/0056-copia-escondida-guarda-o-registro-da-sessao.md>);
      o arquivo da sessão pausada segue sem os dois.

- [ ] **Garantir que o aplicativo já inclua, de fábrica, ao menos um
      pacote de conteúdo completo, sem exigir importação no primeiro
      uso.**

      *Resumo simples:* hoje, instalar o aplicativo pela primeira vez
      deixa a lista de Navegação vazia até a pessoa importar algum
      pacote de conteúdo — nenhum documento da cascata trata desse
      ponto, e nenhum pacote de exemplo é incluído dentro do
      instalável.

      *Detalhe técnico:* lacuna pré-existente, nunca antes registrada
      como pendência própria — revelada ao desenhar
      [decisions/0046](<../decisions/0046-armazenamento-do-conteudo-importado.md>).
      Sem desenho, sem decisão, sem responsável ainda; depende também
      de quem monta esse pacote de conteúdo de fábrica (conteúdo
      específico de uma instância, fora do escopo deste módulo — ver
      [concept.md, Escopo](<concept.md#escopo>)).

- [ ] **Avaliar importação parcial de conteúdo (só um tema ou evento
      novo, sem reimportar a instância inteira).**

      *Resumo simples:* hoje só existe um jeito de trazer conteúdo pro
      aplicativo: importar a instância inteira, com todos os temas e
      eventos dentro do mesmo arquivo. Não existe (nem está desenhado)
      um jeito de acrescentar só um tema novo ou só um evento novo a
      uma instância que a pessoa já tem instalada.

      *Detalhe técnico:* essa limitação vem do próprio esquema já
      aprovado ([Projeto Detalhado](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>),
      PD-IMP-01) — o arquivo sempre é um único bloco `instance`, sem
      forma alternativa pra descrever só um tema ou evento avulso.
      Mudar isso exigiria alterar o esquema em si, não é ajuste de
      implementação — pendência registrada só como possibilidade a
      avaliar depois, sem desenho, sem decisão, sem responsável ainda.
      Levantada durante a escrita do pacote `content`
      ([decisions/0013](<../decisions/0013-desenho-do-pacote-content.md>)),
      que hoje só sabe importar instância completa.

- [ ] **Escrever os testes instrumentados de `ReportPdfRenderer.kt` e
      do caminho antigo de `ReportFileWriter.kt` (Android 7 a 9).**

      *Resumo simples:* os dois exigem um aparelho ou emulador Android
      de verdade ligado pra rodar — nenhuma ferramenta sem aparelho
      simula o desenho do PDF nem o retorno que o Android dá quando o
      arquivo termina de ser escrito nesses aparelhos mais antigos.

      *Detalhe técnico:* ver
      [decisions/0025](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>),
      nota de acompanhamento, e
      [findings.md#2026-08-17-caminho-antigo-de-reportfilewriter-nao-testavel-com-robolectric](<findings.md#2026-08-17-caminho-antigo-de-reportfilewriter-nao-testavel-com-robolectric>).
      Nenhum arquivo de teste escrito ainda.

- [ ] **Avaliar isolar `BleAccessoryService.kt`/`MainActivity.kt` atrás
      de uma interface trocável por implementação falsa no teste
      (injeção de dependência).**

      *Resumo simples:* reduziria o quanto de código dessas duas
      classes depende de simulação de Android, seguindo a mesma
      recomendação oficial já citada em `decisions/0015` — mas exige
      refatorar as duas classes, reforma de arquitetura, não escolha de
      ferramenta de teste.

      *Detalhe técnico:* considerada em
      [decisions/0025](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>)
      e não necessária pra decidir a ferramenta de teste desta tarefa —
      a parte que decodifica o identificador (`tagIdFromBytes`) já está
      isolada numa função pura, com teste próprio. A ideia continua
      válida por outro motivo (reduzir acoplamento com classe do
      Android), registrada aqui como pendência própria, sem desenho nem
      decisão ainda.

- [ ] **Escrever os testes de unidade, integração, sistema e
      aceitação.**

      *Resumo simples:* nenhum teste existe ainda — só faz sentido
      escrever depois que o código acima existir.

      *Detalhe técnico:* segue a cascata ascendente descrita em
      `docs/prompt model.txt`: teste de unidade valida o
      [Projeto Detalhado](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>),
      integração valida o
      [Projeto Arquitetônico](<../../../docs/docs-VMODEL-visao-geral/4 - projeto-arquitetonico.md>),
      sistema valida a
      [Especificação](<../../../docs/docs-VMODEL-visao-geral/3 - especificacao-conceito-geral.md>),
      aceitação valida os
      [Requisitos](<../../../docs/docs-VMODEL-visao-geral/2 - requisitos-conceito-geral.md>)
      e o
      [Conceito](<../../../docs/docs-VMODEL-visao-geral/1 - documento-de-conceito-geral.md>).

- [ ] **Validar em campo o limiar de busca aproximada.**

      *Resumo simples:* o número escolhido pro quanto de erro de
      digitação a busca tolera
      ([Projeto Detalhado](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>),
      PD-NAV-02) é um ponto de partida, nunca testado com gente de
      verdade usando o sistema.

      *Detalhe técnico:* ajustar depois de observação de uso real é
      esperado, não conserto de erro — mesma premissa já registrada
      no [Projeto Detalhado](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>),
      seção 8. Critério objetivo pra essa validação, não inventado
      aqui: **precisão** e **revocação** (precision e recall), as duas
      métricas padrão de avaliação de sistema de busca (MANNING;
      RAGHAVAN; SCHÜTZE, 2008, cap. 8) — precisão é a fração dos
      resultados devolvidos que realmente eram o item procurado;
      revocação é a fração das vezes em que o item procurado existia e
      foi mesmo devolvido. Aplicado aqui: reunir uma coleção de teste
      (pares "termo digitado com erro" → "item que deveria aparecer"),
      a partir de nomes reais de um pacote de conteúdo em uso; rodar a
      busca com o limiar atual contra essa coleção; contar quantas
      vezes o item certo apareceu (revocação) e quantos resultados
      errados vieram junto (precisão). Isso não substitui a validação
      em campo (que depende de comportamento real de digitação, não dá
      pra simular) — dá o critério numérico, repetível, pra decidir se
      um limiar novo é de fato melhor que o atual, em vez de julgar só
      pela impressão.

- [ ] **Explicar a organização de pastas do código de `core` em
      linguagem simples, e reavaliar se ainda faz sentido conforme
      mais pacotes nascerem.**

      *Resumo simples:* quem acompanha o projeto sem saber ler Kotlin
      não consegue confirmar sozinho onde cada coisa mora nem por quê
      — falta uma explicação acessível da organização que já existe,
      não um conserto nela.

      *Detalhe técnico:* a organização em si já está decidida
      ([decisions/0003](<../decisions/0003-estrutura-de-modulos-do-aplicativo.md>):
      uma pasta por assunto funcional dentro de `core` — `hierarchy/`,
      `search/`, `session/`, `content/`, `connectivity/`, e ainda por
      escrever, `report/` e `summary/` —, nunca por tipo técnico de
      arquivo misturado. Falta: (1) uma explicação, sem termo técnico,
      de como ler essa árvore de pastas; (2) conferir de novo, conforme
      `report` e `summary` forem escritos, se essa divisão continua
      fazendo sentido ou se algum pacote cresceu demais e merece ser
      dividido.

- [ ] **Empacotar o instalável final e decidir sobre canal de
      distribuição.**

      *Resumo simples:* falta gerar o arquivo instalável assinado do
      aplicativo e, se o motor crescer além de um piloto pequeno,
      decidir se vale registrar uma conta de desenvolvedor verificada.

      *Detalhe técnico:*
      [Projeto Detalhado](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>),
      PD-IMP-07 — marcado `[REVISAR-EXTERNO]`: antes de agir (comprar
      conta, escolher
      canal), reconfirmar na fonte oficial se a política ainda bate
      com o que está registrado lá, já que é regra de terceiro
      (Google), não decisão do NEXO.

- [ ] **Escrever o firmware do acessório leitor.**

      *Resumo simples:* o programa que roda no acessório físico
      opcional — lê a etiqueta da peça e avisa o aplicativo, sem
      guardar conteúdo nem rodar lógica de jogo.

      *Detalhe técnico:* C++/Arduino via PlatformIO, ver
      [decisions/0002](<../decisions/0002-framework-do-firmware-do-acessorio.md>).
      Hardware já fixado: módulo leitor NXP PN532/C1 (PD-LEI-01) e
      microcontrolador Espressif ESP32-D0WD-V3 (PD-LEI-02), ligados por
      I2C (PD-LEI-03). Papel de servidor GATT (peripheral), anunciando
      o Nordic UART Service (PD-CON-01, PD-CON-03); a cada leitura
      bem-sucedida, notifica o identificador da etiqueta na
      característica TX (PD-CON-02, PD-CON-03). Ver
      [architecture.md, acessório leitor (firmware)](<architecture.md#acessório-leitor-firmware>).

- [ ] **Substituir o módulo leitor NFC do acessório — o PN532/C1 já
      foi marcado pelo fabricante como não recomendado pra projeto
      novo.**

      *Resumo simples:* o chip de leitura NFC escolhido pro acessório
      físico (PD-LEI-01) foi marcado pela própria NXP como "não
      recomendado pra projeto novo" (NRND — Not Recommended for New
      Designs) — a peça ainda existe à venda, mas o fabricante
      recomenda migrar pra outra. Qual chip exatamente vira o
      substituto ainda precisa ser confirmado com calma — um
      candidato (PN7160) já apareceu, mas essa parte específica ainda
      não está bem estabelecida, então fica em aberto por enquanto,
      sem fechar nele.

      *Detalhe técnico:* PD-LEI-01, do
      [Projeto Detalhado](<../../../docs/docs-VMODEL-visao-geral/5 - projeto-detalhado.md>)
      (já aprovado, imutável — divergência vira pendência aqui, nunca
      reescrita naquele documento), fixa o NXP PN532/C1 — só essa parte
      (o PN532 estar descontinuado) está confirmada. Não afeta nenhum
      trabalho já feito ou em andamento no pacote `connectivity` até
      agora: o aplicativo fala só com o Bluetooth do acessório (Nordic
      UART Service, PD-CON-01 a PD-CON-04), nunca diretamente com o
      chip leitor — a troca de chip só afeta o firmware do acessório
      (pendência acima, ainda não iniciada) e, possivelmente, a ligação
      elétrica já fixada em PD-LEI-03 (I2C entre o leitor e o
      microcontrolador). Sem decisão tomada ainda sobre qual chip
      exatamente, nem sobre como fazer a troca; registrado aqui só pra
      não perder o alerta antes que o firmware comece a ser escrito —
      a escolha do substituto fica pra quando essa pesquisa for feita
      com mais cuidado.

- [ ] **Confirmar se o acessório leitor (Bluetooth + NFC) precisa de
      homologação ANATEL antes de poder ser usado ou vendido no
      Brasil.**

      *Resumo simples:* toda a cascata do motor (documentos 1 a 5,
      aprovados) decidiu o hardware do acessório — leitor NFC
      (PD-LEI-01), microcontrolador com Bluetooth (PD-LEI-02), serviço
      Bluetooth (PD-CON-01) — sem nunca considerar que, no Brasil, um
      aparelho com rádio (Bluetooth ou NFC com transmissor) só pode
      ser usado ou vendido depois de passar por um processo de
      aprovação da ANATEL, a agência que regula telecomunicação no
      país. Não foi decidido ainda como (ou se) esse processo vai
      acontecer.

      *Detalhe técnico:* três fontes oficiais confirmam a exigência,
      cada uma checada por leitura direta do texto, nunca por resumo
      de terceiro:
      - Lei nº 9.472, de 16 de julho de 1997 (Lei Geral de
        Telecomunicações), art. 162, §2º: veda "a utilização de
        equipamentos emissores de radiofrequência sem certificação
        expedida ou aceita pela Agência" (BRASIL, 1997).
      - Resolução ANATEL nº 715, de 23 de outubro de 2019 (Regulamento
        de Avaliação da Conformidade e de Homologação de Produtos
        para Telecomunicações), art. 55: "a homologação é
        pré-requisito obrigatório para a utilização e a
        comercialização, no País, dos produtos abrangidos por este
        Regulamento" (BRASIL, 2019) — cobre tanto uso quanto venda,
        não só venda.
      - Resolução ANATEL nº 680, de 27 de junho de 2017 (Regulamento
        sobre Equipamentos de Radiocomunicação de Radiação Restrita),
        art. 4º: equipamento de radiação restrita "deve possuir
        certificação emitida ou aceita pela Anatel" (BRASIL, 2017).
        Essa resolução não cita "Bluetooth" nem "NFC" pelo nome — ela
        classifica por faixa de radiofrequência (Anexo I) — mas duas
        faixas listadas ali cobrem exatamente o acessório do NEXO:
        2.400 a 2.483,5 MHz (a faixa que o Bluetooth usa) e 13,41 a
        14,01 MHz (cobre os 13,56 MHz que PD-LEI-01 já fixa pro leitor
        NFC). A ligação entre "Bluetooth/NFC" e essas faixas é leitura
        técnica direta da frequência de operação de cada tecnologia,
        não uma frase literal da norma — nenhuma das três fontes usa
        as palavras "Bluetooth" ou "NFC".

      Nenhum documento da cascata aprovada (imutável, ver
      [docs/docs-VMODEL-visao-geral/README.md](<../../../docs/docs-VMODEL-visao-geral/README.md>))
      trata desse ponto — a pendência nasce aqui, nunca como edição
      retroativa de nenhum dos cinco documentos. Investigação completa
      registrada em
      [analysis.md](<analysis.md#2026-08-15-verificacao-de-exigencia-de-homologacao-anatel>).
      Relacionada à pendência "Substituir o módulo leitor NFC do
      acessório" acima — mesma investigação de origem, mas achado
      independente: mesmo trocando o chip leitor, a exigência de
      homologação continua valendo, porque não depende de qual chip
      específico é usado, só da faixa de frequência em que ele opera.
      Ainda sem decisão, sem responsável, sem desenho de como esse
      processo se encaixaria no fluxo do projeto — só o registro de
      que ele existe. Mesma lógica do marcador `[REVISAR-EXTERNO]` já
      usada no Projeto Detalhado (PD-IMP-05, PD-IMP-07): é regra de
      terceiro (ANATEL), pode mudar — reconfirmar na fonte oficial
      antes de agir (comprar homologação, iniciar processo).

## Resolvidas

- [x] **Investigar a falha que um teste de `MotorAppTest.kt` teve uma
      vez, com erro de linha de execução do Compose, e que não se
      repetiu.** Resolvido — ver
      [decisions/0061](<../decisions/0061-testes-de-tela-pela-versao-v2-da-ferramenta-de-teste.md>)
      e o achado de origem em
      [findings.md](<findings.md#2026-12-29-um-teste-de-motorapptest-falhou-uma-vez-com-erro-de-linha-de-execucao-do-compose>);
      a diferença de ambiente achada na investigação, em
      [findings.md](<findings.md#2026-12-30-nos-testes-de-tela-o-trabalho-de-fundo-da-tela-continuava-fora-da-linha-principal>).
      A causa exata da falha segue sem confirmação — o roteiro do teste
      rodou 251 vezes sem ela; investigação em
      [analysis.md](<analysis.md#2026-12-30-investigacao-da-falha-isolada-de-motorapptest>).
      Testado ao vivo: `gradlew :core:test :app:testDebugUnitTest
      :app:assembleDebug --rerun-tasks`, `BUILD SUCCESSFUL`. Os testes
      de tela, já na v2, também passaram por 6 erros plantados de
      propósito no código, um por rodada, cada um tirado de uma regra
      de decisão aceita — nunca dos próprios testes —: todo erro que
      muda algo visível derruba pelo menos um teste. Método e o que
      fica de fora em
      [analysis.md](<analysis.md#2026-12-30-testes-de-tela-na-versao-v2-conferidos-com-erros-plantados>).
      Sem teste num celular de verdade: a troca é só nos testes, o
      aplicativo instalado não muda.
- [x] **Decidir quando a leitura de peça deixa de chegar à sessão
      pausada.** Resolvido — ver
      [decisions/0059](<../decisions/0059-sessao-pausada-ignora-a-peca-lida.md>)
      e o achado de origem em
      [findings.md](<findings.md#2026-12-27-com-a-sessao-pausada-a-peca-lida-continua-chegando-a-sessao>);
      "Retomar" sem tirar a sessão da pausa, em
      [findings.md](<findings.md#2026-12-28-retomar-com-a-sessao-na-memoria-nao-tirava-a-sessao-da-pausa>).
      Testado ao vivo: `gradlew :core:test :app:testDebugUnitTest
      :app:assembleDebug --rerun-tasks`, `BUILD SUCCESSFUL`. Os testes
      também passaram por 36 erros plantados de propósito no código,
      um por rodada, cada um tirado de uma regra das duas ADRs — nunca
      dos próprios testes —: todo erro que muda algo visível derruba
      pelo menos um teste. Método e o que fica de fora em
      [analysis.md](<analysis.md#2026-12-29-verificacao-dos-testes-de-decisions-0059-e-0060-com-erros-plantados>).
      Sem teste num celular de verdade: nenhum aparelho ligado ao
      computador nesta tarefa.
- [x] **Decidir o que a tela mostra quando o tempo de ociosidade
      vence.** Resolvido — ver
      [decisions/0060](<../decisions/0060-ociosidade-leva-a-tela-de-sessao-pausada.md>)
      e o achado de origem em
      [findings.md](<findings.md#2026-12-28-a-ociosidade-marca-a-sessao-como-pausada-sem-mudar-a-tela-de-jogo>).
      Testado junto da pendência acima, pelos mesmos testes.
- [x] **Fazer a leitura por NFC chegar na sessão também sem a
      permissão de Bluetooth.** Resolvido — ver
      [decisions/0057](<../decisions/0057-ligacao-do-nfc-separada-da-ligacao-do-bluetooth.md>)
      e o achado de origem em
      [findings.md](<findings.md#2026-12-27-sem-a-permissao-de-bluetooth-a-leitura-por-nfc-nao-chega-na-sessao>);
      forma do teste com a `MainActivity` de verdade em
      [decisions/0058](<../decisions/0058-tela-de-fundo-dos-testes-de-motorapp-e-da-mainactivity.md>).
      Ver também
      [findings.md, pedido de permissão interrompido](<findings.md#2026-12-27-pedido-de-permissao-de-bluetooth-interrompido-contava-como-concedido>)
      e
      [findings.md, saída e fim da sessão](<findings.md#2026-12-28-depois-de-sair-ou-de-terminar-a-sessao-continuava-recebendo-a-peca-lida>).
      Testado ao vivo: `gradlew :core:test :app:testDebugUnitTest
      :app:assembleDebug --rerun-tasks`, `BUILD SUCCESSFUL`; e num
      celular de verdade (Android 16), com a permissão de Bluetooth
      recusada: a peça encostada chegou à sessão e contou como
      tentativa; a leitura voltou sozinha depois do pedido de permissão
      e depois de a tela apagar e acender de novo; depois da saída, a
      peça lida não chegou mais à sessão.
- [x] **Fazer a peça lida com a referência à mostra contar como
      tentativa.** Ver
      [architecture.md, Ligação com o núcleo do motor](<architecture.md#ligação-com-o-núcleo-do-motor>)
      e o achado de origem em
      [findings.md](<findings.md#2026-12-22-peca-lida-com-a-referencia-a-mostra-e-ignorada>).
      Sem escolha entre alternativas reais, por isso sem ADR — ver
      [analysis.md](<analysis.md#2026-12-27-peca-lida-com-a-referencia-a-mostra-pesquisa-so-em-documento>);
      teste num aparelho de verdade em
      [analysis.md](<analysis.md#2026-12-27-teste-num-aparelho-de-verdade-e-leitura-do-codigo-que-liga-o-nfc>).
- [x] **Escrever o código de `decisions/0055` (cópia automática e
      escondida do relatório mais recente, e a checagem no
      lançamento do aplicativo).** Resolvido — ver
      [decisions/0055](<../decisions/0055-copia-automatica-escondida-do-relatorio-mais-recente.md>)
      e
      [decisions/0056](<../decisions/0056-copia-escondida-guarda-o-registro-da-sessao.md>)
      (forma da cópia e do que o fim da sessão entrega). Quatro pontos
      ficaram de fora, virando pendências novas no topo de "Em aberto"
      (peça lida com a referência à mostra ignorada, achado em
      [findings.md](<findings.md#2026-12-22-peca-lida-com-a-referencia-a-mostra-e-ignorada>);
      arquivo guardado ilegível derruba a abertura do aplicativo;
      "Compartilhar" com formatos fixos; regra "erro é tentativa
      rejeitada" escrita duas vezes no núcleo).
      Compartilhar e exportar em PDF seguem sem teste automatizado —
      mesma pendência de teste instrumentado já aberta acima. O momento
      em que `MotorApp()` grava a cópia — dentro da função de escrita de
      `onExitConfirmed`, antes de o estado retomável ser apagado
      (decisions/0056, decisão 2) — também fica sem teste próprio, por
      não ter como ser observado de fora; a mesma ordem, do lado do
      `SessionViewModel`, tem teste em `SessionViewModelTest.kt`. Testado ao
      vivo: `gradlew :core:test :app:testDebugUnitTest
      :app:assembleDebug --rerun-tasks`, `BUILD SUCCESSFUL`.
- [x] **Avaliar guardar uma cópia automática do relatório na área
      privada do aplicativo, com uma tela de histórico pra reabrir
      depois.** Resolvido — ver
      [decisions/0055](<../decisions/0055-copia-automatica-escondida-do-relatorio-mais-recente.md>).
      Cópia automática: sim, escondida, só na área privada do
      aplicativo. Tela de histórico: não — nenhum documento aprovado
      exige reabrir mais de uma sessão passada, só a mais recente;
      reaproveita a própria `ResultScreen` já existente, sem tela
      nova. Escrever o código em si vira pendência própria, acima.
- [x] **Escrever o código do botão "Exportar", da janela de escolha de
      formato e do aviso de saída da tela de Resultado.** Resolvido —
      ver [decisions/0054](<../decisions/0054-exportar-relatorio-somente-sob-pedido-da-pessoa.md>).
      `ResultScreen` ganha um botão só, "Exportar" (no lugar de
      "Exportar CSV"/"Exportar PDF"), que abre uma janela com a lista
      de formatos vinda de dado (`ReportFormat.entries`, `core/report`)
      — botão de marcar por formato, um já vindo marcado por padrão, e
      um botão "Confirmar" separado é a única ação que escreve o
      arquivo de verdade; "Voltar à navegação" mostra o aviso (exportar
      em destaque, sair sem exportar secundário) só quando nada foi
      exportado nem compartilhado ainda. `MotorApp.kt` guarda o CSV/
      PDF já montados por `onExitConfirmed` em memória (`ReportContent`)
      até a pessoa pedir "Exportar"/"Compartilhar" — nunca escreve
      sozinho. `ReportFormat` ganha `extension`/`mimeType` como dado
      próprio, ao lado do nome mostrado — `ReportFileWriter.kt` para de
      escrever `"text/csv"`/`"application/pdf"` direto no código.
      Padrão de interação da janela (botão de marcar, pré-seleção,
      confirmação separada) comparado e ajustado contra uma implementação
      paralela da mesma pendência, feita numa branch diferente — ver
      [analysis.md](<analysis.md#2026-12-20-comparacao-com-implementacao-paralela-em-outra-branch>).
      Efeito colateral revelado no caminho: confirmar a saída
      dentro do `MotorApp()` real deixa de exigir aparelho pro caminho
      sem PDF — ver
      [findings.md](<findings.md#2026-12-20-confirmar-saida-deixa-de-exigir-aparelho-para-o-caminho-sem-pdf>).
      Testado ao vivo: `gradlew :core:test :app:testDebugUnitTest
      :app:assembleDebug`, `BUILD SUCCESSFUL`.
- [x] **Escrever o pedido de permissão de Bluetooth em tempo de
      execução, no momento de iniciar uma sessão.** Resolvido — ver
      [decisions/0053](<../decisions/0053-mecanismo-de-pedido-de-permissao-de-bluetooth.md>).
      O aviso de explicação mora numa camada própria de
      `SessionGameScreen`, independente de qual `SessionScreen` está
      em tela, nunca amarrado a `SessionScreen.AwaitingAttempt`.
      `MotorApp()` ganha o terceiro parâmetro
      (`shouldShowBluetoothPermissionRationale`); `MainActivity`
      entrega a versão real, via `shouldShowRequestPermissionRationale`
      do próprio Android. A guarda `activatedSession` só chama
      `onGameSessionDeactivated` quando a sessão descartada de fato
      tinha sido ativada (`session != null`, checado antes da
      comparação de referência) — nunca em cima de duas sessões nulas
      coincidindo, caso da própria primeira composição, antes de
      qualquer sessão existir. Sete testes novos em `MotorAppTest.kt`
      (permissão já concedida ativa direto; sem permissão e sem recusa
      anterior, pede direto sem aviso, com o pedido real conferido via
      `ShadowActivity`; sem permissão e com recusa anterior, mostra o
      aviso; resultado do próprio pedido — concedido ativa, recusado
      não ativa, simulados via `onRequestPermissionsResult`; trocar de
      sessão com o pedido ainda pendente não chama
      `onGameSessionDeactivated`, e o contraste — sessão já ativada
      chama de verdade) e quatro em `SessionGameScreenTest.kt` (aviso
      aparece em `AwaitingAttempt` e em `EventSummary`, independente do
      estado; não aparece quando não deveria; botão chama o pedido).
      Armadilha de ferramenta encontrada e registrada no caminho
      (checagem "já está atualizado" do Gradle não confiável nesta
      máquina) — ver
      [pitfalls.md](<pitfalls.md#2026-12-19-gradle-up-to-date-nao-confiavel-nesta-maquina>).
      Testado ao vivo, com recompilação forçada pra garantir resultado
      de verdade: `gradlew :core:test :app:testDebugUnitTest
      :app:assembleDebug --rerun-tasks`, `BUILD SUCCESSFUL`.
- [x] **Ligar a leitura de peça (NFC ou Bluetooth) ao `SessionViewModel`
      real.** Resolvido — ver
      [decisions/0052](<../decisions/0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md>).
      `MotorApp()` ganha dois parâmetros novos, ligados à existência de
      `activeSession`; `MainActivity` vincula o `BleAccessoryService` e
      repassa os três ouvintes só enquanto uma sessão existe. Dois
      achados revelados no caminho (comentário desatualizado em
      `MainActivity.kt`; `startScanAndConnect()` sem checagem de
      permissão) — ver
      [findings.md](<findings.md#2026-12-18-comentario-de-mainactivity-ainda-chama-motorapp-de-navegador-de-demonstracao>)
      e
      [findings.md](<findings.md#2026-12-18-startscanandconnect-sem-checagem-de-permissao-de-bluetooth>),
      o segundo virando a pendência nova acima (pedido de permissão em
      si, ainda sem código). Testado ao vivo: `gradlew :core:test
      :app:testDebugUnitTest :app:assembleDebug`, `BUILD SUCCESSFUL`.
- [x] **Ligar a tela de Consentimento de verdade à finalidade
      (`collection_purpose`) e ao prazo (`retention_period`) reais da
      instância carregada.** Resolvido — ver
      [decisions/0051](<../decisions/0051-consentimento-recebe-a-instancia-real-via-appscreen.md>).
      Testado ao vivo: `gradlew :core:test :app:testDebugUnitTest
      :app:assembleDebug`, `BUILD SUCCESSFUL`.
- [x] **Escolher a linguagem de programação do aplicativo.** Resolvido
      — ver
      [decisions/0001-linguagem-do-aplicativo.md](<../decisions/0001-linguagem-do-aplicativo.md>).
- [x] **Escolher a linguagem e o framework do firmware do acessório
      leitor.** Resolvido — ver
      [decisions/0002-framework-do-firmware-do-acessorio.md](<../decisions/0002-framework-do-firmware-do-acessorio.md>).
- [x] **Decidir a estrutura exata de pastas do projeto Android.**
      Resolvido — ver
      [decisions/0003-estrutura-de-modulos-do-aplicativo.md](<../decisions/0003-estrutura-de-modulos-do-aplicativo.md>).
- [x] **Escrever o código-fonte do pacote `search` (núcleo do
      aplicativo).** Resolvido — ver
      [decisions/0004-desenho-do-algoritmo-de-busca-aproximada.md](<../decisions/0004-desenho-do-algoritmo-de-busca-aproximada.md>)
      e
      [decisions/0005-abordagem-de-teste-do-nucleo-do-motor.md](<../decisions/0005-abordagem-de-teste-do-nucleo-do-motor.md>).
- [x] **Escrever o código-fonte do pacote `hierarchy` (núcleo do
      aplicativo).** Resolvido — ver
      [decisions/0007-desenho-do-pacote-hierarchy.md](<../decisions/0007-desenho-do-pacote-hierarchy.md>).
- [x] **Detectar posição de tema/evento com buraco ou duplicada na
      validação de `hierarchy`.** Resolvido — ver
      [findings.md#2026-08-14-posicao-com-buraco-nao-detectada](<findings.md#2026-08-14-posicao-com-buraco-nao-detectada>).
- [x] **Escrever o código-fonte do pacote `session` (núcleo do
      aplicativo).** Resolvido — ver
      [decisions/0008-representacao-do-estado-da-sessao.md](<../decisions/0008-representacao-do-estado-da-sessao.md>),
      [decisions/0009-calculo-do-recorte-continuo-de-sessao.md](<../decisions/0009-calculo-do-recorte-continuo-de-sessao.md>),
      [decisions/0010-persistencia-do-estado-de-sessao-pausada.md](<../decisions/0010-persistencia-do-estado-de-sessao-pausada.md>)
      e
      [decisions/0011-formato-de-serializacao-do-estado-de-sessao.md](<../decisions/0011-formato-de-serializacao-do-estado-de-sessao.md>).
      A montagem de texto de resumos, sínteses e da mensagem de três
      partes de pulo (EI-PUL-05, EI-RET-04, EI-ENC-03) não entra neste
      pacote — é responsabilidade do pacote `summary`, ver
      [decisions/0021](<../decisions/0021-quem-monta-o-texto-de-resumo-e-sintese.md>)
      ([architecture.md, pacote `session`](<architecture.md#pacote-session--desenho-interno>)).
- [x] **Escrever o esqueleto mínimo do módulo `app`.** Resolvido — ver
      [decisions/0012-versoes-de-plataforma-e-build-do-modulo-app.md](<../decisions/0012-versoes-de-plataforma-e-build-do-modulo-app.md>);
      testado ao vivo num emulador (ver
      [analysis.md](<analysis.md#2026-08-14-esqueleto-minimo-do-modulo-app>)).
      Duas armadilhas de ferramenta encontradas no caminho, ver
      [pitfalls.md](<pitfalls.md#armadilhas>).
- [x] **Escrever o código-fonte do pacote `content` (núcleo do
      aplicativo).** Resolvido — ver
      [decisions/0013-desenho-do-pacote-content.md](<../decisions/0013-desenho-do-pacote-content.md>).
      Uma armadilha de ferramenta encontrada no caminho, ver
      [pitfalls.md](<pitfalls.md#armadilhas>).
- [x] **Escrever o código-fonte do lado `app` do pacote `connectivity`
      (`Service` de Bluetooth, leitura NFC na `Activity` de entrada).**
      Resolvido — ver
      [decisions/0015](<../decisions/0015-fronteira-entre-core-e-app-no-pacote-connectivity.md>),
      [decisions/0017](<../decisions/0017-quem-decide-a-tecnologia-de-leitura.md>)
      e
      [decisions/0018](<../decisions/0018-estrategia-de-permissao-de-bluetooth-e-nfc.md>).
      Testado por compilação real (`gradlew :app:assembleDebug`,
      `BUILD SUCCESSFUL`) e, depois, por teste automatizado — ver
      "Escrever o teste de `MainActivity.kt` (leitura NFC)" e
      "Escrever o teste de `BleAccessoryService.kt` (Bluetooth)" abaixo.
      Uma armadilha de ferramenta encontrada no caminho, ver
      [pitfalls.md](<pitfalls.md#armadilhas>).
- [x] **Decidir quem monta o texto de resumo/síntese exibido nas
      telas de fim de evento e de cadeia.** Resolvido — ver
      [decisions/0021-quem-monta-o-texto-de-resumo-e-sintese.md](<../decisions/0021-quem-monta-o-texto-de-resumo-e-sintese.md>).
      Escrita do código em si segue como pendência própria, acima.
- [x] **Escrever o código-fonte do pacote `summary`, e ajustar
      `content` pra validar o campo novo `summary_fragment`.**
      Resolvido — ver
      [decisions/0021-quem-monta-o-texto-de-resumo-e-sintese.md](<../decisions/0021-quem-monta-o-texto-de-resumo-e-sintese.md>).
      `schema_version` de `content` sobe pra `2.0.0`,
      `summary_fragment` agora obrigatório em cada fotograma.
- [x] **Escrever o código-fonte do pacote `report` (núcleo do
      aplicativo).** Resolvido — ver
      [decisions/0019-mecanismo-de-geracao-guarda-e-compartilhamento-do-relatorio.md](<../decisions/0019-mecanismo-de-geracao-guarda-e-compartilhamento-do-relatorio.md>),
      nota de acompanhamento incluída. Dividido entre `core/report/`
      (dado puro, testado com `kotlin-test`) e `app/report/` (desenho
      do PDF, escrita no aparelho, atalho de compartilhar) — achado que
      motivou essa divisão em
      [findings.md#2026-08-15-mecanismo-de-pdf-incompativel-com-core](<findings.md#2026-08-15-mecanismo-de-pdf-incompativel-com-core>).
      `ReportFileWriter.kt`/`ReportShareIntent.kt` já testados (caminho
      novo) — ver Resolvidas. `ReportPdfRenderer.kt` e o caminho antigo
      de `ReportFileWriter.kt` seguem como pendência de teste
      instrumentado, acima.
- [x] **Escrever o código-fonte da ligação entre leitura de peça,
      sessão e tela (`ViewModel`).** Resolvido — ver
      [decisions/0020](<../decisions/0020-ligacao-entre-leitura-de-peca-e-a-tela.md>)
      (mecanismo) e
      [decisions/0022](<../decisions/0022-conteudo-do-estado-exposto-pelo-viewmodel.md>)
      (conteúdo do estado). `app/ui/SessionUiState.kt` e
      `SessionViewModel.kt` escritos; `core/session` ganhou
      `referenceImage` (EI-SES-04), achado durante a ADR. Testado só
      por compilação real (`gradlew :app:assembleDebug`,
      `gradlew :core:test`) — sem teste automatizado do `ViewModel` em
      si ainda, mesma pendência "Escrever o teste de
      `SessionViewModel.kt`" acima. Gerar o relatório de saída
      e o gatilho de ociosidade ficam de fora, viram pendências
      próprias acima.
- [x] **Gerar o relatório de saída antes de apagar a sessão pausada
      (EI-PAU-04).** Resolvido — ver
      [decisions/0023-geracao-do-relatorio-de-saida-antes-de-apagar-a-sessao.md](<../decisions/0023-geracao-do-relatorio-de-saida-antes-de-apagar-a-sessao.md>).
      `onExitConfirmed` passa a exigir a função de escrita do relatório
      como parâmetro, sem depender da tela de resultado (DA-RET-14)
      existir. Testado só por compilação real (`gradlew
      :app:assembleDebug`, `gradlew :core:test`) — sem teste
      automatizado ainda, mesma pendência "Escrever o teste de
      `SessionViewModel.kt`" acima (já cobre o `SessionViewModel`
      inteiro, esta função incluída).
- [x] **Decidir o gatilho de ociosidade (EI-PAU-06).** Resolvido — ver
      [decisions/0024-mecanismo-do-gatilho-de-ociosidade.md](<../decisions/0024-mecanismo-do-gatilho-de-ociosidade.md>).
      `SessionViewModel` conta o tempo por corrotina (`viewModelScope`),
      reiniciada a cada tentativa nova; vencido o `idleThresholdMillis`
      configurado sem tentativa nova, chama `goIdle` e grava o estado
      em disco (`saveSessionState`). Testado só por compilação real
      (`gradlew :app:assembleDebug`, `gradlew :core:test`) — sem teste
      automatizado ainda, mesma pendência "Escrever o teste de
      `SessionViewModel.kt`" acima (já cobre o `SessionViewModel`
      inteiro, este relógio incluído).
- [x] **Decidir ferramenta de teste pro módulo `app`.** Resolvido —
      ver
      [decisions/0025-ferramenta-de-teste-do-modulo-app.md](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>).
      Escrita dos testes em si segue como pendências próprias, acima.
- [x] **Escrever o teste de `MainActivity.kt` (leitura NFC).**
      Resolvido — prova EI-VAL-02: `onTagDiscovered` decodifica o
      identificador bruto da etiqueta e repassa pro `PieceReadListener`.
      Ferramenta: Robolectric ([decisions/0025](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>)).
      Duas armadilhas de ferramenta encontradas e resolvidas, ver
      [pitfalls.md](<pitfalls.md#armadilhas>); investigação completa em
      [analysis.md](<analysis.md#2026-08-16-implementacao-do-teste-de-mainactivity-nfc>);
      lacuna de precisão em `architecture.md` (nome exato da propriedade
      que expõe o `PieceReadListener`) corrigida no caminho. Testado ao
      vivo: `gradlew :app:testDebugUnitTest --tests
      "org.nexo.motor.app.MainActivityTest"`, `BUILD SUCCESSFUL`.
- [x] **Escrever o teste de `BleAccessoryService.kt` (Bluetooth).**
      Resolvido — prova EI-VAL-02: `onCharacteristicChanged` decodifica
      o identificador bruto recebido por Bluetooth e repassa pro
      `PieceReadListener`. Ferramenta: Robolectric
      ([decisions/0025](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>)).
      Uma armadilha de ferramenta encontrada e resolvida, ver
      [pitfalls.md](<pitfalls.md#armadilhas>); investigação completa em
      [analysis.md](<analysis.md#2026-08-17-implementacao-do-teste-de-bleaccessoryservice-bluetooth>);
      lacuna de precisão em `architecture.md` (nomes exatos dos métodos
      que expõem os dois escutadores) corrigida no caminho. Testado ao
      vivo: `gradlew :app:testDebugUnitTest --tests
      "org.nexo.motor.app.connectivity.BleAccessoryServiceTest"`,
      `BUILD SUCCESSFUL`.
- [x] **Escrever o teste de `ReportFileWriter.kt`/`ReportShareIntent.kt`
      (caminho novo, Android 10 em diante).** Resolvido — prova
      DA-ARM-01 (`writeReportCsv` escreve o conteúdo no armazenamento
      local) e DA-ARM-02 (`buildReportShareIntent` só monta e devolve o
      `Intent`, nunca dispara nada sozinho). Ferramenta: Robolectric
      ([decisions/0025](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>)).
      Caminho antigo (Android 7 a 9) confirmado exigir teste
      instrumentado — ver
      [findings.md#2026-08-17-caminho-antigo-de-reportfilewriter-nao-testavel-com-robolectric](<findings.md#2026-08-17-caminho-antigo-de-reportfilewriter-nao-testavel-com-robolectric>)
      e pendência acima. Investigação completa em
      [analysis.md](<analysis.md#2026-08-17-investigacao-de-teste-de-reportfilewriter-e-reportshareintent>).
      Testado ao vivo: `gradlew :app:testDebugUnitTest --tests
      "org.nexo.motor.app.report.ReportFileWriterTest"`,
      `BUILD SUCCESSFUL`.
- [x] **Formalizar, via ADR, a forma exata de `SessionState`, dos tipos
      do pacote `content` usados pelo `ViewModel`, e do construtor de
      `SessionViewModel`.** Resolvido — ver
      [decisions/0026](<../decisions/0026-forma-de-sessionstate-tipos-de-content-e-construtor-do-viewmodel.md>),
      forma de `SessionState` corrigida em
      [decisions/0027](<../decisions/0027-sessionstate-referencia-o-evento-atual-pelo-nome.md>).
      Desbloqueou a pendência "Escrever o teste de
      `SessionViewModel.kt`", já resolvida abaixo. Um ponto ficou de
      fora, virando pendência própria, também já resolvida abaixo
      ("Decidir, via ADR, como combinar o recorte de temas...").
- [x] **Escrever o teste de `SessionViewModel.kt`.** Resolvido — prova
      EI-VAL-01/02 (aceitar/rejeitar tentativa), EI-RET-01/02
      (referência e negativa), EI-PAU-03 (pedido/cancelamento de
      saída), EI-PAU-04 (relatório escrito antes de apagar o estado
      retomável, decisions/0023) e EI-PAU-01/06 (gatilho de
      ociosidade, com e sem reinício pelo tempo de uma tentativa nova,
      decisions/0024). Ferramenta: `kotlin-test-junit` +
      `kotlinx-coroutines-test`, sem Robolectric
      ([decisions/0025](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>)).
      Escrito só a partir do que `architecture.md`/`decisions/0026`
      já documentavam, sem abrir nenhum arquivo de `src/main` antes
      de rodar — a primeira rodada não compilou contra o código real,
      revelando a divergência resolvida em
      [decisions/0027](<../decisions/0027-sessionstate-referencia-o-evento-atual-pelo-nome.md>);
      investigação completa em
      [analysis.md](<analysis.md#2026-08-18-escrita-do-teste-de-sessionviewmodel-e-correcao-da-forma-de-sessionstate>).
      Testado ao vivo: `gradlew :app:testDebugUnitTest --tests
      "org.nexo.motor.app.ui.SessionViewModelTest"`, `BUILD
      SUCCESSFUL`, 10 testes; suíte completa (`:app:testDebugUnitTest
      :core:test`) rodada de novo, sem quebra.
- [x] **Decidir, via ADR, como combinar o recorte de temas com o
      recorte de eventos de cada tema numa única lista plana de
      eventos, pra uma sessão que atravessa mais de um tema.**
      Resolvido — ver
      [decisions/0028](<../decisions/0028-combinacao-do-recorte-de-temas-e-eventos-numa-sessao.md>).
- [x] **Escrever o código e o teste de `sessionEventNames`
      (combinação do recorte de temas e de eventos numa sessão que
      atravessa mais de um tema).** Resolvido — prova EI-SES-06/07
      (sessão dentro de um tema só, sessão atravessando dois temas sem
      tema no meio, sessão atravessando três temas com o do meio
      inteiro, sessão cobrindo do primeiro ao último evento). Escrito
      só a partir de `decisions/0028`, sem abrir nenhum arquivo de
      `src/main` antes de rodar; implementação escrita só depois do
      teste já existir, sem overfit num sentido nem no outro.
      Investigação completa em
      [analysis.md](<analysis.md#2026-08-18-combinacao-do-recorte-de-temas-e-eventos-numa-sessao-multitema>).
      Testado ao vivo: `gradlew :core:test --tests
      "org.nexo.motor.core.session.SessionScopeTest"`, `BUILD
      SUCCESSFUL`; suíte completa (`:core:test :app:testDebugUnitTest`)
      rodada de novo, sem quebra.
- [x] **Decidir a ferramenta de desenho de tela do módulo `app`
      (Jetpack Compose ou Views tradicionais).** Resolvido — ver
      [decisions/0031](<../decisions/0031-jetpack-compose-como-ferramenta-de-desenho-de-tela.md>).
      Pendência identificada durante o desenho do padrão de navegação
      hierárquica de conteúdo, numa worktree separada (ainda não
      mesclada em `develop` no momento em que esta foi resolvida) —
      por isso nunca chegou a aparecer aqui como "Em aberto" antes de
      já vir riscada.
- [x] **Decidir o formato de aparelho (leiaute responsivo) para as
      telas do motor.** Resolvido — ver
      [decisions/0033](<../decisions/0033-formato-de-aparelho-leiaute-responsivo.md>).
      Desbloqueia a pendência "Desenhar o esqueleto das 16 entradas de
      tela restantes", abaixo.
- [x] **Decidir o mecanismo de carregamento aos poucos (lazy) da lista
      em acordeão de navegação.** Resolvido — ver
      [decisions/0034](<../decisions/0034-mecanismo-de-carregamento-preguicoso-do-acordeao-de-navegacao.md>).
- [x] **Desenhar o esqueleto (leiaute) das 16 entradas de tela que
      restam, incluindo o indicador de conexão do acessório e o aviso
      de NFC/Bluetooth desligado.** Resolvido — ver
      [wireframe.md](../design/wireframe.md).
- [x] **Aplicar o sistema visual (Material Design) sobre o esqueleto de
      tela já pronto.** Resolvido — ver
      [decisions/0035](<../decisions/0035-sistema-visual-cor-tipografia-forma-contraste.md>).
      Desbloqueia a pendência "Montar o protótipo navegável e avaliar
      contra as boas práticas de usabilidade", abaixo.
- [x] **Montar o protótipo navegável e avaliar contra as boas práticas
      de usabilidade.** Resolvido — fecha o passo 4 (e último) do método
      de desenho visual. Ferramenta e fidelidade decididas em
      [decisions/0036](<../decisions/0036-ferramenta-e-fidelidade-do-prototipo-navegavel.md>)
      (HTML/CSS/JavaScript autocontido, sem biblioteca externa, cor e
      leiaute reais). Protótipo em
      [design/prototipo-navegavel.html](<../design/prototipo-navegavel.html>);
      avaliação contra as dez heurísticas de Nielsen em
      [design/avaliacao-heuristica.md](<../design/avaliacao-heuristica.md>) —
      dois pontos de atenção registrados, nenhum exigindo revisão de
      decisão já fechada. Testado ao vivo: navegador real (Microsoft
      Edge) em modo sem interface, com asserções específicas contra o
      comportamento já documentado — ver
      [analysis.md](<analysis.md#2026-08-31-verificacao-do-prototipo-navegavel-apos-revisao-de-pr>).
- [x] **Escrever o código real das telas do módulo `app` (Jetpack
      Compose) e ligar tudo — telas, `SessionViewModel`, `core`.**
      Resolvido — ver
      [architecture.md, Ponto de entrada real (MotorApp)](<architecture.md#ponto-de-entrada-real-motorapp>)
      e
      [decisions/0040](<../decisions/0040-mecanismo-de-navegacao-entre-telas-do-motor.md>).
- [x] **Confirmar a forma exata de `SkipMessage`/`AnsweredPosition`
      (`core/summary`).** Resolvido — ver
      [architecture.md, pacote `summary`](<architecture.md#pacote-summary--desenho-interno>),
      sem divergência encontrada.
- [x] **Decidir a fonte de ícone dos controles de tela.** Resolvido —
      ver
      [decisions/0039](<../decisions/0039-fonte-de-icone-dos-controles-de-tela.md>)
      (rótulo de texto, decisão original) e
      [decisions/0041](<../decisions/0041-fonte-de-icone-do-botao-de-pausar.md>)
      (revisão: ícone oficial pro botão de pausar, via repositório
      GitHub do Google).
- [x] **Calcular `isTabletLayout`, em `MotorApp.kt`, a partir do
      tamanho real da janela, em vez de valor fixo.** Resolvido — ver
      [decisions/0043](<../decisions/0043-mecanismo-de-classificacao-de-tamanho-de-janela.md>).
- [x] **Decidir como o caminho de imagem de um fotograma vira pixel de
      verdade na tela.** Resolvido — ver
      [decisions/0038](<../decisions/0038-carregamento-de-imagem-de-fotograma-na-tela.md>).
      Exibir a imagem de verdade (em vez do texto provisório já
      usado hoje em `SessionGameScreen.Reference`) segue bloqueado
      pela pendência "Decidir onde o conteúdo importado fica
      guardado", acima.
- [x] **Corrigir o campo "Tempo de ociosidade" (EI-NAV-05) em
      `MotorApp.kt`, que mostrava um valor fixo em vez de um campo
      editável de verdade.** Resolvido — o campo agora guarda o texto
      digitado em estado local do Compose
      (`remember { mutableStateOf("") }`), começando vazio e
      atualizado a cada toque, em vez de um valor fixo sem efeito.
      Achado na revisão de PR (revisor-valores-fixos).
- [x] **Cobrir o indicador de conexão "procurando"/"desconectado", o
      clique num evento da lista no tablet, e mostrar a síntese de
      cadeia na tela de mensagem de pulo — três achados de teste da
      revisão de PR.** Resolvido — dois eram lacuna de teste
      (indicador de conexão, clique no tablet), fundamentados em
      `design/wireframe.md`/`decisions/0033` antes de qualquer teste
      ser escrito, sem alternativa nova, sem ADR. O terceiro
      (`SkipMessageContent` nunca lia `chainSynthesis`, mesmo
      `DA-RET-13` exigindo isso) era divergência real de código —
      corrigido espelhando `EventSummaryContent`, que já fazia certo.
      Achado, investigação e achado registrados em
      [findings.md#2026-09-03-skipmessagecontent-nunca-mostra-a-sintese-de-cadeia](<findings.md#2026-09-03-skipmessagecontent-nunca-mostra-a-sintese-de-cadeia>)
      e
      [analysis.md#2026-09-03-fundamentacao-em-documento-dos-quatro-pontos-do-revisor-testes](<analysis.md#2026-09-03-fundamentacao-em-documento-dos-quatro-pontos-do-revisor-testes>).
      Testado ao vivo: `gradlew :app:testDebugUnitTest --tests
      "org.nexo.motor.app.ui.SessionGameScreenTest" --tests
      "org.nexo.motor.app.ui.SessionConfigurationScreenTest" --tests
      "org.nexo.motor.app.ui.NavigationScreenTest"`, `BUILD
      SUCCESSFUL`; suíte completa (`gradlew :core:test
      :app:testDebugUnitTest`) rodada de novo, sem quebra. Achado na
      revisão de PR (revisor-testes).
- [x] **Mostrar o nome do evento no leiaute compacto da Configuração da
      sessão, e corrigir a mensagem de pulo pra não tratar posições sem
      resposta não-contíguas como um intervalo único — dois achados da
      segunda rodada de revisão de PR.** Resolvido — o primeiro
      (`SessionConfigurationScreen.kt`, `CompactLayout`) divergia de
      `wireframe.md`; corrigido acrescentando o nome do evento no topo
      de cada bloco. O segundo (`SkipMessageContent`) presumia que a
      primeira e a última posição sem resposta formavam sempre um
      intervalo fechado; corrigido agrupando em blocos vizinhos
      (`formatUnansweredPositions`), preservando o núcleo
      (`core/summary`), que já calculava a lista certa. Achados,
      investigação e correção registrados em
      [findings.md#2026-09-03-leiaute-compacto-da-configuracao-nunca-mostra-o-nome-do-evento](<findings.md#2026-09-03-leiaute-compacto-da-configuracao-nunca-mostra-o-nome-do-evento>),
      [findings.md#2026-09-03-mensagem-de-pulo-trata-posicoes-sem-resposta-como-intervalo-mesmo-quando-nao-sao](<findings.md#2026-09-03-mensagem-de-pulo-trata-posicoes-sem-resposta-como-intervalo-mesmo-quando-nao-sao>)
      e
      [analysis.md#2026-09-03-fundamentacao-em-documento-da-segunda-rodada-de-revisao-de-pr](<analysis.md#2026-09-03-fundamentacao-em-documento-da-segunda-rodada-de-revisao-de-pr>).
      Testado ao vivo: `gradlew :core:test :app:testDebugUnitTest`, `BUILD
      SUCCESSFUL`. Achados na revisão de PR (revisor-testes,
      revisor-visao-de-conjunto).
- [x] **Corrigir o conteúdo de exemplo que não variava a disponibilidade de pular entre eventos, a
      asserção de teste que provava só navegação usando um número fixo como se fosse contagem de
      verdade, e a mistura de estilo de asserção num teste de tela — achados da revisão final de
      PR.** Resolvido — primeiro ponto (`ConteudoInicial.kt`) e raciocínio completo dos três em
      [findings.md#2026-09-03-conteudo-de-exemplo-nao-varia-disponibilidade-de-pular-entre-eventos](<findings.md#2026-09-03-conteudo-de-exemplo-nao-varia-disponibilidade-de-pular-entre-eventos>)
      e
      [analysis.md#2026-09-03-fundamentacao-em-documento-da-revisao-final-de-pr](<analysis.md#2026-09-03-fundamentacao-em-documento-da-revisao-final-de-pr>),
      não repetido aqui. Testado ao vivo: `gradlew :core:test :app:testDebugUnitTest`, `BUILD
      SUCCESSFUL`. Achados na revisão final de PR (revisor-visao-de-conjunto, revisor-testes).
- [x] **Cobrir o estado "NFC/Bluetooth desligado no aparelho" no
      indicador de conexão da tela de jogo (`connectionIndicatorText`,
      `SessionGameScreen.kt`).** Resolvido — ver
      [decisions/0044](<../decisions/0044-deteccao-de-nfc-bluetooth-desligado-no-aparelho.md>).
      Tipo novo `Radio` (`core/connectivity`), `RadioStateListener`
      (`app/connectivity`), checagem de `isEnabled` e receptor de
      notificação de sistema em `MainActivity` (NFC) e
      `BleAccessoryService` (Bluetooth); `SessionScreen.AwaitingAttempt`
      ganha o campo `disabledRadio`. `connectionIndicatorText`
      (`SessionGameScreen.kt`) acabou dividida em três funções durante a
      implementação: `radioIndicatorText` (decide a prioridade),
      `disabledRadioText` (texto novo) e `connectionIndicatorText`, que
      continua existindo, cuidando só do indicador sem aviso de rádio
      desligado. Revisão de PR (`/revisar-pr`, quatro assistentes) achou
      um bug real na regra de prioridade — a lógica escrita mostrava o
      aviso do rádio errado (o que a pessoa nem pretendia usar) quando só
      um dos dois estava desligado; corrigido, com dois testes novos
      cobrindo exatamente esse caso, e a tabela da própria ADR corrigida
      pra bater com a lógica de verdade. Testado ao vivo: `gradlew
      :core:test :app:testDebugUnitTest :app:assembleDebug`, `BUILD
      SUCCESSFUL`. Uma armadilha de ferramenta encontrada no caminho,
      ver [pitfalls.md](<pitfalls.md#armadilhas>). Achados na revisão de
      PR (revisor-testes, revisor-visao-de-conjunto,
      revisor-valores-fixos, revisor-referencias-cruzadas).
- [x] **Confirmar visualmente, num ambiente sem o limite de emulador já
      registrado, que a barra de título nativa do Android some de
      verdade depois da correção do tema.** Resolvido — rodando o
      emulador sem janela visível (`-no-window`), o limite desta
      máquina (registrado em 01-09-2026) deixa de se aplicar; captura
      de tela real, tirada direto do dispositivo por `adb`, confirma
      que não existe mais nenhuma barra preta entre a barra de status
      do sistema e o conteúdo em Compose. Ver
      [analysis.md](<analysis.md#2026-09-04-confirmacao-visual-real-da-ausencia-da-barra-nativa>)
      e
      [pitfalls.md](<pitfalls.md#2026-09-04-modo-no-window-contorna-a-falha-de-renderizacao-do-emulador-nesta-maquina>).
- [x] **Decidir o gatilho de Consentimento e de Importar conteúdo —
      quando cada tela aparece de verdade no encadeamento do
      aplicativo.** Resolvido — ver
      [decisions/0045](<../decisions/0045-gatilho-de-consentimento-e-importar-conteudo.md>).
      Importar conteúdo ganha botão sempre visível na Navegação;
      Consentimento passa a aparecer no momento de iniciar uma sessão,
      com opção de lembrar a escolha (Jetpack DataStore) e lembrete não
      bloqueante, sempre reversível, na tela de Configuração da sessão.
      Testado ao vivo: `gradlew :core:test :app:testDebugUnitTest`
      (97 testes) e `gradlew :app:assembleDebug`, `BUILD SUCCESSFUL`.
- [x] **Decidir onde o conteúdo importado (`ContentInstance`) fica
      guardado no aparelho entre uma abertura do aplicativo e outra.**
      Resolvido — ver
      [decisions/0046](<../decisions/0046-armazenamento-do-conteudo-importado.md>).
      Núcleo do motor (`ContentPackageStorage.kt`) guarda, lista e
      substitui pacotes de conteúdo num diretório recebido de fora,
      sem depender de nenhuma classe do Android; o aplicativo decide o
      diretório de verdade (área privada) e liga o seletor de arquivo
      real (`ImportContentScreen`) a esse mecanismo. Três lacunas
      ficaram de fora, cada uma virando pendência nova acima (lista de
      Navegação ainda não percorre as instâncias guardadas,
      configuração de sessão nunca persistida, aplicativo sem conteúdo
      de fábrica). Testado ao vivo: `gradlew :core:test
      :app:testDebugUnitTest`, `BUILD SUCCESSFUL`.
- [x] **Decidir como a tela de Consentimento informa a finalidade e o
      prazo real de retenção de dados (`EI-REG-09`).** Resolvido — ver
      [decisions/0047](<../decisions/0047-consentimento-informa-finalidade-e-prazo-real.md>).
      Ligar isso de verdade à tela de Consentimento segue como
      pendência própria, acima. Testado ao vivo: `gradlew :core:test
      :app:testDebugUnitTest :app:assembleDebug`, `BUILD SUCCESSFUL`.
- [x] **Fazer a lista de `AppScreen.Navigation` percorrer de verdade a
      hierarquia das instâncias já guardadas (instância → tema →
      evento), em vez do dado de exemplo fixo de hoje, e resolver qual
      instância/tema/evento real foi tocado ao chegar numa
      entrada-folha.** Resolvido — ver
      [decisions/0048](<../decisions/0048-conversao-da-hierarquia-em-entradas-de-navegacao.md>).
      `app/ui/NavigationHierarchy.kt` (`navigationEntriesFrom`,
      `navigationSelectionFor`) escrito e testado sem Robolectric
      (`NavigationHierarchyTest.kt`); `MotorApp.kt` passa a ler
      `listStoredContentInstances` de verdade, com estado local de
      ids recolhidos, e `AppScreen.Configuration` passa a carregar a
      `NavigationSelection` resolvida; `onEntryClicked` resolve a
      seleção real antes de trocar de tela; `conteudoInicialDeNavegacao()`
      removida de `ConteudoInicial.kt` (debug e release). Três
      pendências dependentes ("Ligar `SessionViewModel`...", "Escrever
      o teste do estado Referência...", "Ligar a tela de
      Consentimento...") perdem esse bloqueio, ganham ponteiro pro
      bloqueio novo e mais estreito (consumir a seleção já resolvida,
      não mais obtê-la). Testado ao vivo: `gradlew :app:testDebugUnitTest
      :core:test :app:compileReleaseKotlin`, `BUILD SUCCESSFUL`.
- [x] **Ligar `SessionViewModel` de verdade à tela de jogo dentro de
      `MotorApp.kt`.** Resolvido — mecanismo completo em
      [architecture.md, Ponto de entrada real (MotorApp)](<architecture.md#ponto-de-entrada-real-motorapp>)
      e [architecture.md, Ligação com o núcleo do motor](<architecture.md#ligação-com-o-núcleo-do-motor>);
      não repetido aqui. Unidade do campo "Tempo de ociosidade"
      decidida em
      [decisions/0049](<../decisions/0049-unidade-do-campo-tempo-de-ociosidade.md>).
      Três lacunas ficaram de fora, de propósito, virando pendências
      novas acima (leitura de peça ainda não chega no `ViewModel` real,
      botões de exportar/compartilhar do Resultado sem ligação, teste
      instrumentado de sair/terminar sessão); as duas pendências
      dependentes ("Escrever o teste do estado Referência...", "Ligar a
      tela de Consentimento...") perdem o bloqueio que citavam. Revisão
      independente encontrou um nome de arquivo de relatório errado
      (reaproveitava `sanitizeInstanceFileName`, que acrescenta ".zip")
      e duas duplicações de código — corrigidos, ver
      [findings.md](<findings.md#2026-12-16-nome-de-arquivo-do-relatorio-reaproveitava-sanitizacao-do-pacote-zip>).
      Testado ao vivo: `gradlew :core:test :app:testDebugUnitTest
      :app:assembleDebug`, `BUILD SUCCESSFUL` — um teste precisou ser
      ajustado por um limite de ferramenta já conhecido (PDF sob
      Robolectric, ver findings.md).
- [x] **Escrever o teste do estado "Referência" (`SessionScreen.Reference`)
      da tela de jogo, com o conteúdo real (imagem), não o texto
      provisório de antes.** Resolvido — mecanismo completo em
      [decisions/0050](<../decisions/0050-acesso-a-imagem-real-pela-tela-de-jogo.md>);
      não repetido aqui. Achado no caminho: a fixture de teste do
      pacote de conteúdo não tinha as imagens de verdade dentro do
      `.zip`, corrigido — ver
      [findings.md](<findings.md#2026-12-16-fixture-de-teste-do-pacote-de-conteudo-nao-tinha-imagem-de-verdade>).
      Teste confere o pixel de verdade exibido na tela, não só a
      presença de uma imagem qualquer — mecanismo de teste em
      [pitfalls.md](<pitfalls.md#2026-12-16-captureimage-exige-graphicsmode-native>).
      Testado ao vivo: `gradlew :app:testDebugUnitTest --tests
      "org.nexo.motor.app.ui.SessionGameScreenTest"` e suíte completa
      (`gradlew :core:test :app:testDebugUnitTest :app:assembleDebug`),
      `BUILD SUCCESSFUL`.

## Referências

Fontes externas citadas nas pendências "Validar em campo o limiar de
busca aproximada" e "Confirmar se o acessório leitor precisa de
homologação ANATEL", no formato definido pela norma ABNT NBR 6023
(Informação e documentação — Referências). Citadas no corpo do
documento como (AUTOR, ano).

BRASIL. Lei nº 9.472, de 16 de julho de 1997. Dispõe sobre a
organização dos serviços de telecomunicações, a criação e
funcionamento de um órgão regulador e outros aspectos institucionais,
nos termos da Emenda Constitucional nº 8, de 1995 (Lei Geral de
Telecomunicações). Diário Oficial da União, Brasília, DF, 17 jul.
1997. Disponível em: https://www.planalto.gov.br/ccivil_03/leis/l9472.htm.
Acesso em: 15 ago. 2026.

BRASIL. Agência Nacional de Telecomunicações. Resolução nº 680, de 27
de junho de 2017. Aprova o Regulamento sobre Equipamentos de
Radiocomunicação de Radiação Restrita. Diário Oficial da União,
Brasília, DF, 29 jun. 2017. Disponível em:
https://www.anatel.gov.br/legislacao/resolucoes/2017/936-resolucao-680.
Acesso em: 15 ago. 2026.

BRASIL. Agência Nacional de Telecomunicações. Resolução nº 715, de 23
de outubro de 2019. Aprova o Regulamento de Avaliação da Conformidade
e de Homologação de Produtos para Telecomunicações. Diário Oficial da
União, Brasília, DF, 2019. Disponível em:
https://informacoes.anatel.gov.br/legislacao/resolucoes/2019/1350-resolucao-715.
Acesso em: 15 ago. 2026.

MANNING, Christopher D.; RAGHAVAN, Prabhakar; SCHÜTZE, Hinrich.
**Introduction to Information Retrieval**. Cambridge: Cambridge
University Press, 2008. Disponível em:
https://nlp.stanford.edu/IR-book/pdf/08eval.pdf. Acesso em: 13 ago.
2026.

## Controle de versão

<!-- uma linha por versão publicada deste documento, mais antiga no
topo -- nunca reescrita, só acrescentada; toda mudança de conteúdo real
do documento sobe a versão (SemVer) e ganha uma linha nova aqui, junto
com o campo Versão da tabela de cabeçalho, que sempre reflete a
última linha desta tabela. Pendência nova ou resolvida também conta
como mudança de conteúdo real. -->

| Versão | Data | Alteração | Origem da alteração |
|---|---|---|---|
| 0.1.0 | 12-08-2026 | Criação inicial. | Criação inicial |
| 0.2.0 | 13-08-2026 | Pendência "Decidir a estrutura exata de pastas do projeto Android" resolvida — movida para Resolvidas. | Resolução de [decisions/0003-estrutura-de-modulos-do-aplicativo.md](<../decisions/0003-estrutura-de-modulos-do-aplicativo.md>) |
| 0.3.0 | 13-08-2026 | Pendência única "Escrever o código-fonte de cada componente já desenhado" dividida em sete pendências, uma por pacote/componente já fixado em `architecture.md` (`hierarchy`, `session`, `search`, `content`, `connectivity`, `report` e firmware do acessório). | Detalhamento de pendência existente, sem decisão nova |
| 0.4.0 | 13-08-2026 | Pendência "Validar em campo o limiar de busca aproximada" detalhada com critério objetivo de medição (precisão e revocação). | Detalhamento de pendência existente, sem decisão nova |
| 0.5.0 | 14-08-2026 | Pendência "Escrever o código-fonte do pacote `hierarchy`" resolvida — movida para Resolvidas. | Resolução de [decisions/0007-desenho-do-pacote-hierarchy.md](<../decisions/0007-desenho-do-pacote-hierarchy.md>) |
| 0.6.0 | 14-08-2026 | Pendência nova "Detectar posição de tema/evento com buraco ou duplicada" acrescentada já resolvida, movida direto para Resolvidas. | Achado revelado pelo desenho do pacote `session` |
| 0.7.0 | 14-08-2026 | Pendência nova "Explicar a organização de pastas do código de `core` em linguagem simples, e reavaliar conforme mais pacotes nascerem" acrescentada. | Pedido direto, durante o desenho do pacote `session` |
| 0.8.0 | 14-08-2026 | Pendência "Escrever o código-fonte do pacote `session`" resolvida — movida para Resolvidas. | Resolução de [decisions/0008](<../decisions/0008-representacao-do-estado-da-sessao.md>), [decisions/0009](<../decisions/0009-calculo-do-recorte-continuo-de-sessao.md>), [decisions/0010](<../decisions/0010-persistencia-do-estado-de-sessao-pausada.md>) e [decisions/0011](<../decisions/0011-formato-de-serializacao-do-estado-de-sessao.md>) |
| 0.9.0 | 14-08-2026 | Pendências novas "Decidir quem monta o texto de resumo/síntese exibido nas telas" e "Escrever o esqueleto mínimo do módulo `app`" acrescentadas. | Lacuna revelada durante o desenho do pacote `session` |
| 0.10.0 | 14-08-2026 | Pendência "Escrever o esqueleto mínimo do módulo `app`" resolvida — movida para Resolvidas. | Resolução de [decisions/0012-versoes-de-plataforma-e-build-do-modulo-app.md](<../decisions/0012-versoes-de-plataforma-e-build-do-modulo-app.md>) |
| 0.11.0 | 14-08-2026 | Pendência "Escrever o código-fonte do pacote `content`" resolvida — movida para Resolvidas. | Resolução de [decisions/0013-desenho-do-pacote-content.md](<../decisions/0013-desenho-do-pacote-content.md>) |
| 0.12.0 | 14-08-2026 | Pendência nova "Avaliar importação parcial de conteúdo (só um tema ou evento novo)" acrescentada. | Pergunta direta, durante a revisão do pacote `content` |
| 0.13.0 | 14-08-2026 | Pendência "Escrever o código-fonte do pacote `connectivity`" reduzida ao lado `app` (`Service` de Bluetooth, leitura NFC) — o lado `core` já foi escrito, testado e removido do escopo desta pendência. | Resolução parcial de [decisions/0015](<../decisions/0015-fronteira-entre-core-e-app-no-pacote-connectivity.md>) e [decisions/0016](<../decisions/0016-formato-do-identificador-na-notificacao-bluetooth.md>) |
| 0.14.0 | 14-08-2026 | Pendência nova "Substituir o módulo leitor NFC do acessório (PN532/C1 → PN7160)" acrescentada, sobre PD-LEI-01. | Alerta trazido diretamente, já confirmado em sessão anterior |
| 0.15.0 | 15-08-2026 | Pendência "Escrever o código-fonte do lado `app` do pacote `connectivity`" resolvida — movida para Resolvidas. Pendência nova "Decidir ferramenta de teste pro módulo `app`" acrescentada. | Resolução de [decisions/0015](<../decisions/0015-fronteira-entre-core-e-app-no-pacote-connectivity.md>), [decisions/0017](<../decisions/0017-quem-decide-a-tecnologia-de-leitura.md>) e [decisions/0018](<../decisions/0018-estrategia-de-permissao-de-bluetooth-e-nfc.md>) |
| 0.16.0 | 15-08-2026 | Pendência "Desenhar a aparência visual das telas" ganha ponto específico: "Aguardando tentativa" (DA-RET-06) precisa cobrir o `ConnectionState` do acessório, de forma discreta (Documento de Conceito, seção 8). | `Service` de Bluetooth passa a expor o próprio estado de conexão |
| 0.17.0 | 15-08-2026 | Pendência "Substituir o módulo leitor NFC do acessório" abrandada: só o PN532 descontinuado está confirmado — o PN7160 como substituto exato ainda não está bem estabelecido, fica em aberto sem fechar nele. | Pedido direto, revisão antes de fechar a tarefa |
| 0.18.0 | 15-08-2026 | Pendência nova "Confirmar se o acessório leitor precisa de homologação ANATEL" acrescentada, com três fontes legais citadas (Lei 9.472/1997, Resoluções ANATEL 680/2017 e 715/2019). | Achado revelado durante a pesquisa sobre substituição do chip PN532 |
| 0.19.0 | 15-08-2026 | Pendência "Escrever o código-fonte do pacote `report`" ganha ponteiro pro desenho interno já decidido, ainda não riscada (falta o código em si). | Resolução de [decisions/0019](<../decisions/0019-mecanismo-de-geracao-guarda-e-compartilhamento-do-relatorio.md>) |
| 0.20.0 | 15-08-2026 | Pendência nova "Escrever o código-fonte da ligação entre leitura de peça, sessão e tela (`ViewModel`)" acrescentada. | Resolução de [decisions/0020](<../decisions/0020-ligacao-entre-leitura-de-peca-e-a-tela.md>) |
| 0.21.0 | 15-08-2026 | Pendência "Decidir quem monta o texto de resumo/síntese" resolvida — movida para Resolvidas. Pendência nova "Escrever o código-fonte do pacote `summary`, e ajustar `content` pra validar o campo novo `summary_fragment`" acrescentada; `report` e `summary` acrescentados na lista de pacotes da pendência "Explicar a organização de pastas do `core`". | Resolução de [decisions/0021](<../decisions/0021-quem-monta-o-texto-de-resumo-e-sintese.md>) |
| 0.22.0 | 15-08-2026 | Pendências "Escrever o código-fonte do pacote `report`" e "Escrever o código-fonte do pacote `summary`, e ajustar `content`" resolvidas — movidas para Resolvidas. Pendência "Decidir ferramenta de teste pro módulo `app`" passa a citar também o lado `app` de `report`. | Escrita dos pacotes `summary` e `report`; achado sobre `PdfDocument` incompatível com `core` (`findings.md`) motivou dividir `report` entre `core` e `app` |
| 0.23.0 | 15-08-2026 | Pendência "Escrever o código-fonte da ligação entre leitura de peça, sessão e tela (`ViewModel`)" resolvida — movida para Resolvidas. Duas pendências novas acrescentadas ("Gerar o relatório de saída antes de apagar a sessão pausada", "Decidir o gatilho de ociosidade"). | Resolução de [decisions/0022](<../decisions/0022-conteudo-do-estado-exposto-pelo-viewmodel.md>); escrita de `SessionUiState.kt`/`SessionViewModel.kt`, incluindo `onExitConfirmed` |
| 0.24.0 | 16-08-2026 | Pendência "Gerar o relatório de saída antes de apagar a sessão pausada (EI-PAU-04)" resolvida — movida para Resolvidas, já com a nota de teste (testado só por compilação real, sem teste automatizado — mesma pendência "Decidir ferramenta de teste pro módulo `app`"). | Resolução de [decisions/0023](<../decisions/0023-geracao-do-relatorio-de-saida-antes-de-apagar-a-sessao.md>) |
| 0.25.0 | 16-08-2026 | Pendência "Decidir ferramenta de teste pro módulo `app`" passa a citar o `SessionViewModel` (incluindo `onExitConfirmed`), que faltava — checado contra toda ocorrência de "testado só por compilação real" em `architecture.md`, confirmando que são só três pontos afetados hoje (`connectivity`/`app`, `report`/`app`, `SessionViewModel`). Item resolvido do pacote `report` ganha o ponteiro de volta pra essa pendência, que também faltava (mesmo padrão já usado no item do `connectivity`). | Auditoria direta, durante a revisão final da tarefa do relatório de saída |
| 0.26.0 | 16-08-2026 | Corrigida a direção do ponteiro de volta em três itens resolvidos (`connectivity`, `report`, `ViewModel`): diziam "abaixo", mas a pendência "Decidir ferramenta de teste pro módulo `app`" fica na seção "Em aberto", antes de "Resolvidas" no arquivo — o certo é "acima", já usado corretamente no item novo do relatório de saída. | Correção direta, durante a mesma revisão |
| 0.27.0 | 16-08-2026 | Linha `0.24.0` ganha a informação que faltava: o item resolvido do relatório de saída já incluía a nota de teste desde a criação, não só depois — corrige um registro incompleto do próprio histórico. | Revisão final da tarefa do relatório de saída |
| 0.28.0 | 16-08-2026 | Pendência "Decidir o gatilho de ociosidade (EI-PAU-06)" resolvida — movida para Resolvidas. | Resolução de [decisions/0024-mecanismo-do-gatilho-de-ociosidade.md](<../decisions/0024-mecanismo-do-gatilho-de-ociosidade.md>) |
| 0.29.0 | 16-08-2026 | Pendência "Desenhar a aparência visual das telas do motor" corrigida: não cita mais "temporizador" como gatilho ainda pendente de desenho visual — esse gatilho (ociosidade) já está resolvido, independente da aparência; só o gatilho por toque continua pendente. | Checagem mecânica antes de abrir o PR, achado por releitura completa da cadeia de documentos |
| 0.30.0 | 16-08-2026 | Pendência "Decidir ferramenta de teste pro módulo `app`" detalhada: as três categorias (`connectivity`, `report`/`app`, `SessionViewModel`) explicitadas em cinco arquivos/comportamentos concretos que exigem teste próprio (`BleAccessoryService.kt`, `MainActivity.kt`, `ReportPdfRenderer.kt`, `ReportFileWriter.kt`/`ReportShareIntent.kt`, `onExitConfirmed` e o gatilho de ociosidade dentro de `SessionViewModel`). | Ambiguidade encontrada na auditoria desta mesma pendência, antes de escrever qualquer teste |
| 0.31.0 | 16-08-2026 | Pendência "Decidir ferramenta de teste pro módulo `app`" resolvida — movida para Resolvidas. Três pendências novas acrescentadas: "Escrever os testes de `BleAccessoryService.kt`, `MainActivity.kt`, `ReportFileWriter.kt`/`ReportShareIntent.kt` e `SessionViewModel.kt`" (sem aparelho nem emulador), "Escrever o teste instrumentado de `ReportPdfRenderer.kt`" (exige aparelho ou emulador ligado) e "Avaliar isolar `BleAccessoryService.kt`/`MainActivity.kt` atrás de interface" (reforma de arquitetura considerada na ADR, não escolhida por não ser necessária pra decidir ferramenta). | Resolução de [decisions/0025-ferramenta-de-teste-do-modulo-app.md](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>) |
| 0.32.0 | 16-08-2026 | Pendência "Escrever o teste de `MainActivity.kt`" resolvida — movida para Resolvidas, separada da pendência dos outros três pontos. | Primeiro teste real do módulo `app` escrito e rodado (NFC); investigação em [analysis.md](<analysis.md#2026-08-16-implementacao-do-teste-de-mainactivity-nfc>) |
| 0.33.0 | 17-08-2026 | Pendência "Escrever o teste de `BleAccessoryService.kt`" resolvida — movida para Resolvidas, separada da pendência dos dois pontos restantes (`ReportFileWriter.kt`/`ReportShareIntent.kt`, `SessionViewModel.kt`). Ponteiros desatualizados corrigidos em cinco itens já resolvidos que citavam o nome antigo da pendência. | Segundo teste real do módulo `app` escrito e rodado (Bluetooth); investigação em [analysis.md](<analysis.md#2026-08-17-implementacao-do-teste-de-bleaccessoryservice-bluetooth>) |
| 0.34.0 | 17-08-2026 | Pendência "Escrever os testes de `ReportFileWriter.kt`/`ReportShareIntent.kt` e `SessionViewModel.kt`" restrita ao caminho novo de `ReportFileWriter.kt` (Android 10 em diante). Pendência "Escrever o teste instrumentado de `ReportPdfRenderer.kt`" passa a incluir também o caminho antigo de `ReportFileWriter.kt` (Android 7 a 9), que se revelou exigir aparelho pelo mesmo motivo. | Achado [findings.md#2026-08-17-caminho-antigo-de-reportfilewriter-nao-testavel-com-robolectric](<findings.md#2026-08-17-caminho-antigo-de-reportfilewriter-nao-testavel-com-robolectric>), nota de acompanhamento em [decisions/0025](<../decisions/0025-ferramenta-de-teste-do-modulo-app.md>) |
| 0.35.0 | 17-08-2026 | Pendência "Escrever o teste de `ReportFileWriter.kt`/`ReportShareIntent.kt` (caminho novo)" resolvida — movida para Resolvidas, restando só `SessionViewModel.kt` na pendência aberta. Ponteiros desatualizados corrigidos em quatro itens já resolvidos que citavam o nome antigo da pendência. | Terceiro teste real do módulo `app` escrito e rodado; investigação em [analysis.md](<analysis.md#2026-08-17-investigacao-de-teste-de-reportfilewriter-e-reportshareintent>) |
| 0.36.0 | 17-08-2026 | Pendência nova "Formalizar, via ADR, a forma exata de `SessionState`, dos tipos de `content` usados pelo `ViewModel`, e do construtor de `SessionViewModel`" acrescentada, bloqueando "Escrever o teste de `SessionViewModel.kt`". | Achado durante a tentativa de escrever esse teste — investigação em [analysis.md](<analysis.md#2026-08-17-lacuna-na-forma-de-sessionstate-e-dos-tipos-de-content>) |
| 0.37.0 | 18-08-2026 | Pendência "Formalizar, via ADR, a forma exata de `SessionState`..." resolvida — movida para Resolvidas, desbloqueando "Escrever o teste de `SessionViewModel.kt`". Pendência nova "Decidir, via ADR, como combinar o recorte de temas com o recorte de eventos..." acrescentada. | Resolução de [decisions/0026](<../decisions/0026-forma-de-sessionstate-tipos-de-content-e-construtor-do-viewmodel.md>) |
| 0.38.0 | 18-08-2026 | Pendência "Escrever o teste de `SessionViewModel.kt`" resolvida — movida para Resolvidas, dez testes escritos e rodados. Ponteiro do item "Formalizar, via ADR, a forma exata de `SessionState`..." atualizado com a correção de `decisions/0027`. | Quarto e último teste real do módulo `app` escrito e rodado; achado durante a escrita levou a [decisions/0027](<../decisions/0027-sessionstate-referencia-o-evento-atual-pelo-nome.md>) |
| 0.39.0 | 18-08-2026 | Pendência "Decidir, via ADR, como combinar o recorte de temas..." resolvida — movida para Resolvidas. Pendência nova "Escrever o código e o teste de `sessionEventNames`" acrescentada em seu lugar. | Resolução de [decisions/0028](<../decisions/0028-combinacao-do-recorte-de-temas-e-eventos-numa-sessao.md>) |
| 0.40.0 | 18-08-2026 | Pendência "Escrever o código e o teste de `sessionEventNames`" resolvida — movida para Resolvidas, quatro testes escritos e rodados. | `sessionEventNames` implementada e testada, sem quebra na suíte completa |
| 0.41.0 | 18-08-2026 | Pendência "Desenhar a aparência visual das telas do motor" ganha ponteiro pra ADR: o trecho "já decidido... não há fronteira real que justifique separar" passa a apontar pra [decisions/0029](<../decisions/0029-aparencia-visual-das-telas-mora-no-motor.md>), no lugar da frase solta sem análise registrada. | Resolução de [decisions/0029](<../decisions/0029-aparencia-visual-das-telas-mora-no-motor.md>) |
| 0.42.0 | 22-08-2026 | Pendência "Desenhar a aparência visual das telas do motor" ganha ponteiro pra ADR nova (padrão de navegação por acordeão, incluindo o caso de um nível com muitas entradas, resolvido pela busca aproximada já existente, sem pendência própria), e ponteiro pro achado já registrado sobre o botão de pausar ainda sem código correspondente, que não constava aqui. | Resolução de [decisions/0030](<../decisions/0030-padrao-de-navegacao-hierarquica-de-conteudo.md>) |
| 0.43.0 | 22-08-2026 | Pendência nova "Decidir a ferramenta de desenho de tela do módulo `app` (Jetpack Compose ou Views tradicionais)" acrescentada — revelada ao decidir que o acordeão de `decisions/0030` precisa renderizar de forma preguiçosa, mecanismo cujo nome exato depende dessa escolha, ainda não feita em nenhum documento. | Achado durante a escrita de [decisions/0030](<../decisions/0030-padrao-de-navegacao-hierarquica-de-conteudo.md>) |
| 0.44.0 | 22-08-2026 | Corrigido: o trecho "como agrupar esses estados em telas físicas... parte do desenho visual pendente" estava desatualizado desde 15-08-2026 — `decisions/0022` já resolve isso (`SessionScreen`, tipo fechado, uma variante por entrada da tabela DA-RET, uma tela só) e nunca tinha sido conectado aqui. | Achado ao revisar a pendência por completo, na mesma sessão da ADR 0030 |
| 0.45.0 | 22-08-2026 | Pendência nova "Decidir a ferramenta de desenho de tela do módulo `app`" acrescentada já resolvida, movida direto para Resolvidas — nunca existiu aqui como "Em aberto", porque foi identificada numa worktree separada, ainda não mesclada nesta. | Resolução de [decisions/0031](<../decisions/0031-jetpack-compose-como-ferramenta-de-desenho-de-tela.md>) |
| 0.46.0 | 22-08-2026 | Corrigida a duplicidade que a mescla de `develop` trouxe: o item "Decidir a ferramenta de desenho de tela do módulo `app`" acrescentado na linha `0.43.0` desta mesma tabela saiu de "Em aberto" — já resolvido em `develop` (linha `0.45.0`), enquanto essa worktree ainda não tinha essa informação. | Reconciliação ao mesclar `develop` (`decisions/0031`) nesta worktree |
| 0.47.0 | 27-08-2026 | Pendência "Desenhar a aparência visual das telas do motor" perde o bloqueio de código sobre o botão de pausar — `onPauseRequested()` já existe; só o desenho visual do controle segue pendente. | Escrita e teste de `onPauseRequested()` em `SessionViewModel.kt` |
| 0.48.0 | 29-08-2026 | Pendência "Desenhar a aparência visual das telas do motor" ganha ponteiro pra ADR nova: o gatilho de toque entre os oito estados da tela de jogo, antes só citado como pendente, agora está decidido, com duas fontes oficiais independentes (Material Design 3, Nielsen Norman Group). Aparência visual em si, leiaute das 16 entradas de tela restantes, indicador de conexão e protótipo continuam pendentes. | Resolução de [decisions/0032](<../decisions/0032-gatilho-de-toque-entre-estados-do-sessionscreen.md>) |
| 0.49.0 | 30-08-2026 | Pendência única "Desenhar a aparência visual das telas do motor" dividida em cinco pendências menores, marcáveis uma a uma, seguindo o mesmo padrão já usado na linha `0.3.0` deste documento: "Decidir o formato de aparelho (leiaute responsivo)" (nova, bloqueia a seguinte), "Decidir o mecanismo de carregamento aos poucos (lazy) da lista em acordeão" (fecha uma lacuna que `decisions/0030` já previa registrar aqui, mas nunca tinha sido criada), "Desenhar o esqueleto das 16 entradas de tela restantes" (com o indicador de conexão e o aviso de NFC/Bluetooth desligado), "Aplicar o sistema visual (Material Design)" e "Montar o protótipo navegável e avaliar contra as boas práticas de usabilidade". | Detalhamento de pendência existente, sem decisão nova |
| 0.50.0 | 30-08-2026 | Pendência "Decidir o formato de aparelho (leiaute responsivo)" resolvida — movida para Resolvidas. Ponteiros ajustados em "Desenhar o esqueleto das 16 entradas de tela restantes", que perde o bloqueio. | Resolução de [decisions/0033](<../decisions/0033-formato-de-aparelho-leiaute-responsivo.md>) |
| 0.51.0 | 30-08-2026 | Pendência "Decidir o mecanismo de carregamento aos poucos (lazy) da lista em acordeão de navegação" resolvida — movida para Resolvidas. | Resolução de [decisions/0034](<../decisions/0034-mecanismo-de-carregamento-preguicoso-do-acordeao-de-navegacao.md>) |
| 0.52.0 | 30-08-2026 | Pendência "Desenhar o esqueleto das 16 entradas de tela restantes" resolvida — movida para Resolvidas. Ponteiro de bloqueio da pendência "Aplicar o sistema visual (Material Design)" atualizado. | Criação de [wireframe.md](../design/wireframe.md) |
| 0.53.0 | 30-08-2026 | Correção de link. | Correção de link |
| 0.54.0 | 30-08-2026 | Pendência "Aplicar o sistema visual (Material Design) sobre o esqueleto de tela já pronto" resolvida — movida para Resolvidas. Pendência "Montar o protótipo navegável..." perde o bloqueio. | Resolução de [decisions/0035](<../decisions/0035-sistema-visual-cor-tipografia-forma-contraste.md>) |
| 0.55.0 | 30-08-2026 | Pendência "Montar o protótipo navegável e avaliar contra as boas práticas de usabilidade" resolvida — movida para Resolvidas, fechando as quatro etapas do método de desenho visual. Pendência nova "Escrever o código real das telas do módulo `app` (Jetpack Compose) e ligar tudo" acrescentada em seu lugar — a implementação de tela em si nunca tinha pendência própria registrada. | Resolução de [decisions/0036](<../decisions/0036-ferramenta-e-fidelidade-do-prototipo-navegavel.md>) |
| 0.56.0 | 31-08-2026 | Nota de teste do item resolvido "Montar o protótipo navegável..." trocada por ponteiro pra `analysis.md`, com o detalhe das asserções específicas usadas na revisão pós-`/revisar-pr` (antes só dizia "sem erro de execução"). | Verificação com asserções específicas, ver [analysis.md](<analysis.md#2026-08-31-verificacao-do-prototipo-navegavel-apos-revisao-de-pr>) |
| 0.57.0 | 01-09-2026 | Pendência "Escrever o código real das telas..." atualizada: primeira tela (jogo) escrita e testada, ponteiro pra decisions/0037. Três pendências novas acrescentadas, reveladas ao escrever essa tela (carregamento de imagem, forma de `SkipMessage`, fonte de ícone). | Escrita de `SessionGameScreen.kt`; investigação em [analysis.md](<analysis.md#2026-09-01-escrita-da-sessiongamescreen-revela-tres-lacunas>) |
| 0.58.0 | 01-09-2026 | Pendência "Escrever o código real das telas..." resolvida — movida para Resolvidas. Pendências "Confirmar a forma exata de `SkipMessage`..." e "Decidir a fonte de ícone dos controles de tela" resolvidas — movidas para Resolvidas. Três pendências novas acrescentadas. | Resolução de [decisions/0040](<../decisions/0040-mecanismo-de-navegacao-entre-telas-do-motor.md>) e [decisions/0041](<../decisions/0041-fonte-de-icone-do-botao-de-pausar.md>) |
| 0.59.0 | 02-09-2026 | Pendência "Confirmar visualmente que a barra de título nativa..." segue em "Em aberto", com ponteiro pra `analysis.md` e `pitfalls.md`. Pendência nova acrescentada (aviso de NFC/Bluetooth desligado). | Achados na revisão de PR (revisor-visao-de-conjunto, revisor-testes, revisor-valores-fixos) |
| 0.60.0 | 02-09-2026 | Pendência nova "`isTabletLayout` fixo em `MotorApp.kt`" acrescentada já resolvida, movida direto para Resolvidas — nunca existiu aqui como "Em aberto". | Resolução de [decisions/0043](<../decisions/0043-mecanismo-de-classificacao-de-tamanho-de-janela.md>) |
| 0.61.0 | 02-09-2026 | Pendência "Decidir como o caminho de imagem de um fotograma vira pixel de verdade na tela" resolvida — movida para Resolvidas, ponteiro pra decisions/0038. Pendência nova "Ligar `SessionViewModel` de verdade à tela de jogo dentro de `MotorApp.kt`" acrescentada, bloqueada pela pendência do conteúdo importado, cobrindo também a inconsistência entre `onStartSessionRequested` e `onResumeRequested`. Pendência nova "Corrigir o campo Tempo de ociosidade em `MotorApp.kt`" acrescentada já resolvida, movida direto para Resolvidas. | Achados na revisão de PR (revisor-valores-fixos, revisor-testes, revisor-visao-de-conjunto) |
| 0.62.0 | 03-09-2026 | Seção "Em aberto" reordenada (critério registrado na própria seção). Pendência nova "Escrever o teste do estado Referência com conteúdo real" acrescentada, bloqueada pela pendência do conteúdo importado. Três achados de teste resolvidos — movidos direto para Resolvidas. | Achados na revisão de PR (revisor-testes) |
| 0.63.0 | 03-09-2026 | Pendência do conteúdo importado ganha ponteiro cruzado pro trecho equivalente no pacote `content` de `architecture.md`. Dois achados novos resolvidos — movidos direto para Resolvidas (nome do evento no leiaute compacto, formato da mensagem de pulo com posições não-contíguas). | Achados na segunda rodada de revisão de PR (revisor-testes, revisor-visao-de-conjunto) |
| 0.64.0 | 03-09-2026 | Item resolvido da linha anterior ganha a confirmação de teste ao vivo (`gradlew :core:test :app:testDebugUnitTest`, `BUILD SUCCESSFUL`), que faltava. | Suíte completa rodada de novo após as duas correções |
| 0.65.0 | 03-09-2026 | Pendência "Ligar `SessionViewModel` de verdade..." ganha ponteiro pro achado novo sobre os dois valores de preenchimento sem significado, e mais um revisor na atribuição. Um achado novo resolvido — movido direto para Resolvidas (conteúdo de exemplo, asserção de teste com número fixo, mistura de estilo de asserção). | Achados na revisão final de PR (revisor-visao-de-conjunto, revisor-testes, revisor-valores-fixos) |
| 0.66.0 | 03-09-2026 | Item resolvido da linha anterior ganha a confirmação de teste ao vivo (`gradlew :core:test :app:testDebugUnitTest`, `BUILD SUCCESSFUL`), que faltava. | Suíte completa rodada de novo após as três correções |
| 0.67.0 | 03-09-2026 | Pendência "Cobrir o estado NFC/Bluetooth desligado no indicador de conexão da tela de jogo" resolvida — movida para Resolvidas. | Resolução de [decisions/0044](<../decisions/0044-deteccao-de-nfc-bluetooth-desligado-no-aparelho.md>) |
| 0.68.0 | 03-09-2026 | Item resolvido da linha anterior atualizado: nomes reais das três funções em que `connectionIndicatorText` se dividiu, e o bug de precedência achado e corrigido na revisão. | Revisão de PR (`/revisar-pr`, quatro assistentes) |
| 0.69.0 | 04-09-2026 | Pendência "Confirmar visualmente que a barra de título nativa..." resolvida — movida para Resolvidas. | Confirmação visual real, contornando o limite de ambiente do emulador local; ver [analysis.md](<analysis.md#2026-09-04-confirmacao-visual-real-da-ausencia-da-barra-nativa>) |
| 0.70.0 | 07-09-2026 | Pendência "Decidir o gatilho de Consentimento e de Importar conteúdo" resolvida — movida para Resolvidas. | Resolução de [decisions/0045](<../decisions/0045-gatilho-de-consentimento-e-importar-conteudo.md>) |
| 0.71.0 | 07-09-2026 | Pendência nova "Decidir como a tela de Consentimento informa a finalidade e o prazo real de retenção de dados (EI-REG-09)" acrescentada. | Achado na revisão de PR (revisor-referencias-cruzadas), decisions/0045 |
| 0.72.0 | 12-12-2026 | Licença sai da tabela de cabeçalho e passa a ser um rodapé, gerado pela peça `rodape` da prateleira. | Adoção da peça `rodape` da prateleira |
| 0.73.0 | 14-12-2026 | Pendência "Decidir onde o conteúdo importado fica guardado" resolvida — movida para Resolvidas. Pendências "Ligar `SessionViewModel` de verdade..." e "Escrever o teste do estado Referência..." perdem esse bloqueio, ganham ponteiro pro bloqueio novo (lista de Navegação ainda de exemplo). Três pendências novas acrescentadas: "Fazer a lista de `AppScreen.Navigation` percorrer de verdade a hierarquia...", "Persistir a configuração da sessão (`SessionConfiguration`)..." e "Garantir que o aplicativo já inclua, de fábrica, ao menos um pacote de conteúdo completo...". | Resolução de [decisions/0046-armazenamento-do-conteudo-importado.md](<../decisions/0046-armazenamento-do-conteudo-importado.md>) |
| 0.74.0 | 15-12-2026 | Pendência "Decidir como a tela de Consentimento informa a finalidade e o prazo real..." resolvida — movida para Resolvidas. Pendência nova "Ligar a tela de Consentimento de verdade à finalidade e ao prazo reais" acrescentada, bloqueada pela mesma ligação de navegação/`SessionViewModel` que as pendências "Fazer a lista de Navegação...", "Ligar `SessionViewModel` de verdade..." e "Escrever o teste do estado Referência..." já esperam. | Resolução de [decisions/0047](<../decisions/0047-consentimento-informa-finalidade-e-prazo-real.md>) |
| 0.75.0 | 15-12-2026 | Item resolvido "Decidir como a tela de Consentimento informa a finalidade..." ganha a confirmação de teste ao vivo, que faltava. | Suíte completa rodada de verdade (`:core:test :app:testDebugUnitTest :app:assembleDebug`), revelando um ajuste de fixture necessário em `SessionViewModelTest.kt` |
| 0.76.0 | 15-12-2026 | Corrigida a colisão de numeração que a mescla de `develop` trouxe: a ADR desta tarefa ocupava o número `decisions/0046`, já usado por `develop` pra "armazenamento do conteúdo importado" (resolvida enquanto esta tarefa estava em andamento) — renumerada para `decisions/0047`, em todos os ponteiros deste documento. Pendência "Ligar a tela de Consentimento de verdade..." corrigida: a causa raiz não é mais "falta um `ContentInstance` real" (resolvida por `decisions/0046`, de `develop`) — é a mesma ligação de navegação/`SessionViewModel` que as pendências irmãs já esperam. | Reconciliação ao mesclar `develop` (`decisions/0046`, armazenamento do conteúdo importado) nesta worktree |
| 0.77.0 | 15-12-2026 | Pendência "Fazer a lista de `AppScreen.Navigation` percorrer de verdade a hierarquia..., e resolver qual instância/tema/evento real foi tocado..." resolvida — movida para Resolvidas. Três pendências dependentes ("Ligar `SessionViewModel`...", "Escrever o teste do estado Referência...", "Ligar a tela de Consentimento...") ganham ponteiro pro bloqueio novo, mais estreito (consumir a seleção já resolvida, não mais obtê-la). | Resolução de [decisions/0048](<../decisions/0048-conversao-da-hierarquia-em-entradas-de-navegacao.md>) |
| 0.78.0 | 16-12-2026 | Pendência nova "Ligar o campo 'Buscar' da tela de Navegação à hierarquia real" acrescentada — decisions/0048 já citava essa pendência como registrada aqui, mas nunca tinha sido criada de fato. | Achado na revisão de PR (revisor-visao-de-conjunto) |
| 0.79.0 | 16-12-2026 | Pendência "Ligar `SessionViewModel` de verdade..." resolvida — movida para Resolvidas. Pendências "Escrever o teste do estado Referência..." e "Ligar a tela de Consentimento..." perdem o bloqueio que citavam. Três pendências novas acrescentadas: "Ligar a leitura de peça (NFC ou Bluetooth) ao `SessionViewModel` real", "Ligar os botões de exportar/compartilhar da tela de Resultado" e "Escrever o teste instrumentado de 'sair'/'terminar sessão'...". | Resolução de [decisions/0049-unidade-do-campo-tempo-de-ociosidade.md](<../decisions/0049-unidade-do-campo-tempo-de-ociosidade.md>) |
| 0.80.0 | 16-12-2026 | Item resolvido "Ligar `SessionViewModel` de verdade..." trimado — passa a apontar pra `architecture.md` em vez de repetir o mecanismo. Pendência nova acrescentada: "Decidir o que acontece quando um tema 'com ordem' não tem nenhum evento 'com ordem'...", achado real de pane em código já existente, revelado por esta tarefa. | Revisão independente dos arquivos desta tarefa |
| 0.81.0 | 16-12-2026 | Pendência "Escrever o teste do estado Referência..." resolvida — movida para Resolvidas, ponteiro pra decisions/0050. | Resolução de [decisions/0050-acesso-a-imagem-real-pela-tela-de-jogo.md](<../decisions/0050-acesso-a-imagem-real-pela-tela-de-jogo.md>) |
| 0.82.0 | 16-12-2026 | Item resolvido "Escrever o teste do estado Referência..." ganha ponteiro pra `pitfalls.md`, sobre o mecanismo do teste que confere o pixel decodificado. | Resolução de [decisions/0050-acesso-a-imagem-real-pela-tela-de-jogo.md](<../decisions/0050-acesso-a-imagem-real-pela-tela-de-jogo.md>) |
| 0.83.0 | 17-12-2026 | Pendência "Ligar a tela de Consentimento de verdade..." resolvida — movida para Resolvidas. | Resolução de [decisions/0051-consentimento-recebe-a-instancia-real-via-appscreen.md](<../decisions/0051-consentimento-recebe-a-instancia-real-via-appscreen.md>) |
| 0.84.0 | 17-12-2026 | Pendência nova: `architecture.md` cita "cinco funções" em `ConteudoInicial.kt`, número já incorreto (hoje é uma). | Achados na revisão de PR (revisor-visao-de-conjunto, revisor-referencias-cruzadas) |
| 0.85.0 | 18-12-2026 | Pendência "Ligar a leitura de peça (NFC ou Bluetooth) ao `SessionViewModel` real" resolvida — movida para Resolvidas. Pendência nova "Escrever o pedido de permissão de Bluetooth em tempo de execução" acrescentada em seu lugar. | Resolução de [decisions/0052](<../decisions/0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md>) |
| 0.86.0 | 18-12-2026 | Pendência "Escrever o pedido de permissão de Bluetooth em tempo de execução" ganha ponteiro pra ADR nova — mecanismo decidido, texto "sem desenho ainda" removido; falta só a escrita do código. | Resolução de [decisions/0053](<../decisions/0053-mecanismo-de-pedido-de-permissao-de-bluetooth.md>) |
| 0.87.0 | 19-12-2026 | Pendência "Escrever o pedido de permissão de Bluetooth em tempo de execução" resolvida — movida para Resolvidas, com os testes novos e a armadilha de ferramenta encontrada no caminho. | Implementação de [decisions/0053](<../decisions/0053-mecanismo-de-pedido-de-permissao-de-bluetooth.md>) |
| 0.88.0 | 20-12-2026 | Pendência "Ligar os botões de exportar/compartilhar..." reescrita, ponteiro pra ADR nova. Pendência nova acrescentada (cópia automática privada, adiada). | Resolução de [decisions/0054](<../decisions/0054-exportar-relatorio-somente-sob-pedido-da-pessoa.md>) |
| 0.89.0 | 20-12-2026 | Pendência do botão "Exportar"/janela de formato/aviso de saída resolvida — movida para Resolvidas. Pendência do teste instrumentado de sair/terminar sessão estreitada: só o caminho que desenha PDF de verdade continua sem teste automatizado. | Implementação de [decisions/0054](<../decisions/0054-exportar-relatorio-somente-sob-pedido-da-pessoa.md>) |
| 0.90.0 | 21-12-2026 | Pendência "Avaliar guardar uma cópia automática do relatório..." resolvida — movida para Resolvidas: cópia automática sim, tela de histórico não. Pendência nova acrescentada em seu lugar, só pra escrever o código. | Resolução de [decisions/0055-copia-automatica-escondida-do-relatorio-mais-recente.md](<../decisions/0055-copia-automatica-escondida-do-relatorio-mais-recente.md>) |
| 0.91.0 | 22-12-2026 | Pendência "Escrever o código de `decisions/0055`..." resolvida — movida para Resolvidas. Quatro pendências novas no topo de "Em aberto" (peça lida com a referência à mostra ignorada; arquivo guardado ilegível derruba a abertura do aplicativo; "Compartilhar" com formatos fixos; regra "erro é tentativa rejeitada" escrita duas vezes no núcleo). Pendência "Persistir a configuração da sessão..." ganha ponteiro pra forma já gravada pela cópia escondida. | Implementação de [decisions/0055](<../decisions/0055-copia-automatica-escondida-do-relatorio-mais-recente.md>) e resolução de [decisions/0056](<../decisions/0056-copia-escondida-guarda-o-registro-da-sessao.md>) |
| 0.92.0 | 27-12-2026 | Pendência "Fazer a peça lida com a referência à mostra contar como tentativa" movida para Resolvidas. Sete pendências novas no topo de "Em aberto": leitura por NFC sem a permissão de Bluetooth; botão "Pular peça" e aviso de conexão na tela de referência; peça lida com outra situação da tela de jogo à mostra; status "proposto" de decisions/0032; protótipo navegável parado na referência e sem referência ao continuar pro próximo evento; topo das telas por baixo da barra de status; textos e ícone de pausar escuros no tema escuro. | Resolução da pendência "Fazer a peça lida com a referência à mostra contar como tentativa" — ver analysis.md, [pesquisa em documento](<analysis.md#2026-12-27-peca-lida-com-a-referencia-a-mostra-pesquisa-so-em-documento>) e [teste num aparelho de verdade](<analysis.md#2026-12-27-teste-num-aparelho-de-verdade-e-leitura-do-codigo-que-liga-o-nfc>) |
| 0.93.0 | 28-12-2026 | Pendência "Fazer a leitura por NFC chegar na sessão também sem a permissão de Bluetooth" resolvida — movida para Resolvidas, com ponteiro pras duas ADRs e pros dois achados ligados a ela, e com o teste num celular de verdade. Cinco pendências novas no topo de "Em aberto": sessão pausada recebendo a peça lida; tempo de ociosidade vencido sem mudar a tela de jogo; "Sair da sessão", na tela de Sessão pausada, sem confirmação nem relatório; sessão perdida ao recriar a tela; linha de execução da peça lida. | Resolução e implementação de [decisions/0057](<../decisions/0057-ligacao-do-nfc-separada-da-ligacao-do-bluetooth.md>); resolução de [decisions/0058](<../decisions/0058-tela-de-fundo-dos-testes-de-motorapp-e-da-mainactivity.md>) |
| 0.94.0 | 28-12-2026 | Pendências "Decidir quando a leitura de peça deixa de chegar à sessão pausada" e "Decidir o que a tela mostra quando o tempo de ociosidade vence" resolvidas — movidas para Resolvidas, com ponteiro pras duas ADRs e pros achados ligados a elas, e com os testes conferidos contra erros plantados a partir das regras das duas ADRs. Pendência sobre "Sair da sessão", na tela de Sessão pausada, passa a registrar que essa tela aparece também depois do tempo sem tentativa; pendência sobre o protótipo navegável ganha o caminho da ociosidade e o "Retomar". Pendência nova no topo de "Em aberto": investigar a falha que um teste de `MotorAppTest.kt` teve uma vez. | Resolução e implementação de [decisions/0059](<../decisions/0059-sessao-pausada-ignora-a-peca-lida.md>) e de [decisions/0060](<../decisions/0060-ociosidade-leva-a-tela-de-sessao-pausada.md>) |
| 0.95.0 | 30-12-2026 | Pendência "Investigar a falha que um teste de `MotorAppTest.kt` teve uma vez..." resolvida — movida para Resolvidas, com ponteiro pra ADR nova e pros dois achados ligados a ela, a causa exata da falha ainda sem confirmação, e com os testes de tela conferidos contra erros plantados a partir das regras de cinco decisões. | Resolução e implementação de [decisions/0061](<../decisions/0061-testes-de-tela-pela-versao-v2-da-ferramenta-de-teste.md>) |

Licença: Todos os direitos reservados — ver [LICENSE](../../../LICENSE).
