# Decisions — Motor

<!-- module-doc-type: decisions-index -->

| Campo | Valor |
|---|---|
| Módulo | Motor |
| Documento | Decisions — Índice |
| Versão | 0.34.0 |
| Data | 30-12-2026 |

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

## Índice

| ADR | Título |
|---|---|
| [0001](0001-linguagem-do-aplicativo.md) | Linguagem do aplicativo |
| [0002](0002-framework-do-firmware-do-acessorio.md) | Framework do firmware do acessório leitor |
| [0003](0003-estrutura-de-modulos-do-aplicativo.md) | Estrutura de módulos do aplicativo |
| [0004](0004-desenho-do-algoritmo-de-busca-aproximada.md) | Desenho do algoritmo de busca aproximada |
| [0005](0005-abordagem-de-teste-do-nucleo-do-motor.md) | Abordagem de teste do núcleo do motor |
| [0006](0006-localizacao-do-projeto-gradle-no-repositorio.md) | Localização do projeto Gradle no repositório |
| [0007](0007-desenho-do-pacote-hierarchy.md) | Desenho do pacote hierarchy |
| [0008](0008-representacao-do-estado-da-sessao.md) | Representação do estado da sessão em curso |
| [0009](0009-calculo-do-recorte-continuo-de-sessao.md) | Cálculo do recorte contíguo de uma sessão |
| [0010](0010-persistencia-do-estado-de-sessao-pausada.md) | Persistência do estado de sessão pausada em disco |
| [0011](0011-formato-de-serializacao-do-estado-de-sessao.md) | Formato de serialização do estado de sessão persistido |
| [0012](0012-versoes-de-plataforma-e-build-do-modulo-app.md) | Versões de plataforma e build do módulo app |
| [0013](0013-desenho-do-pacote-content.md) | Desenho do pacote content |
| [0014](0014-busca-aproximada-com-termo-vazio.md) | Comportamento da busca aproximada com termo vazio |
| [0015](0015-fronteira-entre-core-e-app-no-pacote-connectivity.md) | Fronteira entre core e app no pacote connectivity |
| [0016](0016-formato-do-identificador-na-notificacao-bluetooth.md) | Formato do identificador de peça na notificação Bluetooth |
| [0017](0017-quem-decide-a-tecnologia-de-leitura.md) | Quem decide a tecnologia de leitura: NFC ou Bluetooth |
| [0018](0018-estrategia-de-permissao-de-bluetooth-e-nfc.md) | Estratégia de permissão de Bluetooth e NFC no aplicativo |
| [0019](0019-mecanismo-de-geracao-guarda-e-compartilhamento-do-relatorio.md) | Mecanismo de geração, guarda e compartilhamento do relatório de sessão |
| [0020](0020-ligacao-entre-leitura-de-peca-e-a-tela.md) | Ligação entre leitura de peça, lógica de sessão e tela |
| [0021](0021-quem-monta-o-texto-de-resumo-e-sintese.md) | Quem monta o texto de resumo e síntese exibido nas telas |
| [0022](0022-conteudo-do-estado-exposto-pelo-viewmodel.md) | Conteúdo do estado exposto pelo ViewModel |
| [0023](0023-geracao-do-relatorio-de-saida-antes-de-apagar-a-sessao.md) | Geração do relatório de saída antes de apagar a sessão pausada |
| [0024](0024-mecanismo-do-gatilho-de-ociosidade.md) | Mecanismo do gatilho de ociosidade |
| [0025](0025-ferramenta-de-teste-do-modulo-app.md) | Ferramenta de teste dos cinco pontos pendentes do módulo app |
| [0026](0026-forma-de-sessionstate-tipos-de-content-e-construtor-do-viewmodel.md) | Forma de SessionState, tipos de content usados pelo ViewModel, e construtor de SessionViewModel |
| [0027](0027-sessionstate-referencia-o-evento-atual-pelo-nome.md) | SessionState referencia o evento atual pelo nome, não guarda a lista da sessão duplicada |
| [0028](0028-combinacao-do-recorte-de-temas-e-eventos-numa-sessao.md) | Combinação do recorte de temas e de eventos numa sessão que atravessa mais de um tema |
| [0029](0029-aparencia-visual-das-telas-mora-no-motor.md) | Aparência visual das telas mora no módulo motor |
| [0030](0030-padrao-de-navegacao-hierarquica-de-conteudo.md) | Padrão de navegação hierárquica de conteúdo |
| [0031](0031-jetpack-compose-como-ferramenta-de-desenho-de-tela.md) | Jetpack Compose como ferramenta de desenho de tela |
| [0032](0032-gatilho-de-toque-entre-estados-do-sessionscreen.md) | Gatilho de toque entre estados do SessionScreen |
| [0033](0033-formato-de-aparelho-leiaute-responsivo.md) | Formato de aparelho (leiaute responsivo) para as telas do motor |
| [0034](0034-mecanismo-de-carregamento-preguicoso-do-acordeao-de-navegacao.md) | Mecanismo de carregamento aos poucos (lazy) do acordeão de navegação |
| [0035](0035-sistema-visual-cor-tipografia-forma-contraste.md) | Sistema visual: cor, tipografia, forma, contraste e área de toque |
| [0036](0036-ferramenta-e-fidelidade-do-prototipo-navegavel.md) | Ferramenta e fidelidade do protótipo navegável |
| [0037](0037-ferramenta-de-teste-das-telas-compose.md) | Ferramenta de teste das telas em Jetpack Compose do módulo app |
| [0038](0038-carregamento-de-imagem-de-fotograma-na-tela.md) | Carregamento de imagem de fotograma na tela |
| [0039](0039-fonte-de-icone-dos-controles-de-tela.md) | Fonte de ícone dos controles de tela |
| [0040](0040-mecanismo-de-navegacao-entre-telas-do-motor.md) | Mecanismo de navegação entre as telas do módulo app |
| [0041](0041-fonte-de-icone-do-botao-de-pausar.md) | Fonte de ícone do botão de pausar (revisão de decisions/0039) |
| [0042](0042-conteudo-de-teste-visual-isolado-por-tipo-de-build.md) | Conteúdo de teste visual isolado por tipo de build |
| [0043](0043-mecanismo-de-classificacao-de-tamanho-de-janela.md) | Mecanismo de classificação de tamanho de janela (isTabletLayout) |
| [0044](0044-deteccao-de-nfc-bluetooth-desligado-no-aparelho.md) | Detecção de NFC/Bluetooth desligado no aparelho, pra tela de jogo |
| [0045](0045-gatilho-de-consentimento-e-importar-conteudo.md) | Gatilho de Consentimento e de Importar conteúdo no encadeamento do motor |
| [0046](0046-armazenamento-do-conteudo-importado.md) | Armazenamento do conteúdo importado |
| [0047](0047-consentimento-informa-finalidade-e-prazo-real.md) | Consentimento informa finalidade e prazo real de retenção (EI-REG-09) |
| [0048](0048-conversao-da-hierarquia-em-entradas-de-navegacao.md) | Conversão da hierarquia guardada em entradas do acordeão de navegação, e resolução da seleção real de evento ao tocar numa entrada-folha |
| [0049](0049-unidade-do-campo-tempo-de-ociosidade.md) | Unidade do campo "Tempo de ociosidade" |
| [0050](0050-acesso-a-imagem-real-pela-tela-de-jogo.md) | Acesso da tela de jogo à imagem real do fotograma |
| [0051](0051-consentimento-recebe-a-instancia-real-via-appscreen.md) | AppScreen.Consent recebe a instância real, em vez de texto fixo |
| [0052](0052-como-motorapp-liga-o-radio-ao-sessionviewmodel.md) | Como MotorApp() liga o rádio (NFC/Bluetooth) ao SessionViewModel real |
| [0053](0053-mecanismo-de-pedido-de-permissao-de-bluetooth.md) | Mecanismo de pedido de permissão de Bluetooth em tempo de execução |
| [0054](0054-exportar-relatorio-somente-sob-pedido-da-pessoa.md) | Relatório exportado só sob pedido explícito da pessoa, nunca sozinho |
| [0055](0055-copia-automatica-escondida-do-relatorio-mais-recente.md) | Cópia automática e escondida do relatório mais recente, sem tela de histórico |
| [0056](0056-copia-escondida-guarda-o-registro-da-sessao.md) | A cópia escondida do relatório guarda o registro da sessão, não o texto pronto |
| [0057](0057-ligacao-do-nfc-separada-da-ligacao-do-bluetooth.md) | Ligação da leitura por NFC separada da ligação do acessório por Bluetooth |
| [0058](0058-tela-de-fundo-dos-testes-de-motorapp-e-da-mainactivity.md) | Tela de fundo dos testes de MotorApp() e da ligação real com MainActivity |
| [0059](0059-sessao-pausada-ignora-a-peca-lida.md) | A sessão pausada ignora a peça lida, e "Retomar" tira a sessão da pausa |
| [0060](0060-ociosidade-leva-a-tela-de-sessao-pausada.md) | Ociosidade vencida leva à mesma tela de Sessão pausada do botão de pausar |
| [0061](0061-testes-de-tela-pela-versao-v2-da-ferramenta-de-teste.md) | Testes de tela montados pela versão v2 da ferramenta de teste do Compose |

## Controle de versão

<!-- uma linha por versão publicada deste documento, mais antiga no
topo -- nunca reescrita, só acrescentada; toda mudança de conteúdo real
deste documento (ADR nova acrescentada à lista, por exemplo) sobe a
versão (SemVer) e ganha uma linha nova aqui, junto com o campo Versão
da tabela de cabeçalho, que sempre reflete a última linha desta
tabela. Esta versão é do próprio índice -- cada ADR individual não
leva versão própria, o histórico dela é o campo Status (substituído
pelo ADR-NNNN). -->

| Versão | Data | Alteração | Origem da alteração |
|---|---|---|---|
| 0.1.0 | 12-08-2026 | Criação inicial: ADRs 0001 e 0002. | Criação inicial |
| 0.2.0 | 13-08-2026 | ADR 0003 acrescentada à lista. | Resolução da pendência de estrutura de pastas do Android |
| 0.3.0 | 13-08-2026 | ADRs 0004 e 0005 acrescentadas à lista. | Desenho e primeira implementação do pacote `search` |
| 0.4.0 | 14-08-2026 | ADR 0006 acrescentada à lista. | Decisão sobre onde o projeto Gradle mora no repositório |
| 0.5.0 | 14-08-2026 | ADR 0007 acrescentada à lista. | Desenho do pacote `hierarchy` |
| 0.6.0 | 14-08-2026 | ADR 0008 acrescentada à lista. | Representação do estado da sessão em curso, primeiro ponto de desenho do pacote `session` |
| 0.7.0 | 14-08-2026 | ADR 0010 acrescentada à lista (ADR 0009 ainda como `proposto`, aguardando revisão, por isso ainda fora deste índice). | Persistência do estado de sessão pausada em disco, último ponto de desenho do pacote `session` |
| 0.8.0 | 14-08-2026 | ADR 0009 acrescentada à lista, depois de revisão confirmada. | Cálculo do recorte contíguo de uma sessão |
| 0.9.0 | 14-08-2026 | ADR 0011 acrescentada à lista. | Formato de serialização (JSON, `kotlinx.serialization`) do estado de sessão persistido |
| 0.10.0 | 14-08-2026 | ADRs 0012 e 0013 acrescentadas ao índice, retroativamente — já existiam como arquivo desde a tarefa que as criou, mas nunca tinham entrado nesta lista. | Checagem mecânica ao abrir este arquivo pra acrescentar a ADR 0014 |
| 0.11.0 | 14-08-2026 | ADR 0014 acrescentada à lista. | Formalização do comportamento da busca aproximada com termo vazio |
| 0.12.0 | 14-08-2026 | ADRs 0015 e 0016 acrescentadas à lista. | Fronteira core/app e formato de dado do pacote `connectivity` |
| 0.13.0 | 14-08-2026 | ADR 0017 acrescentada à lista. | Estratégia de permissão de Bluetooth e NFC do pacote `connectivity` |
| 0.14.0 | 14-08-2026 | ADR 0017 renomeada de "Estratégia de permissão..." para "Quem decide a tecnologia de leitura" (o assunto real dela); ADR 0018 acrescentada à lista, herdando o título e o assunto de permissão que a 0017 tinha antes. | Correção de escopo: a automação de escolha entre NFC e Bluetooth foi questionada e revertida antes do commit inicial da 0017 |
| 0.15.0 | 15-08-2026 | ADRs 0019, 0020, 0021 e 0022 acrescentadas ao índice, as três primeiras retroativamente — já existiam como arquivo, mas nunca tinham entrado nesta lista. | Checagem mecânica ao abrir este arquivo pra acrescentar a ADR 0022 |
| 0.16.0 | 16-08-2026 | ADRs 0023 e 0024 acrescentadas ao índice, retroativamente — já existiam como arquivo, mas nunca tinham entrado nesta lista. ADR 0025 acrescentada. | Checagem mecânica ao abrir este arquivo pra acrescentar a ADR 0025 |
| 0.17.0 | 18-08-2026 | ADR 0026 acrescentada à lista. | Formalização da forma de `SessionState`, dos tipos de `content` usados pelo `ViewModel`, e do construtor de `SessionViewModel` |
| 0.18.0 | 18-08-2026 | ADR 0027 acrescentada à lista. | Correção da forma de `SessionState` (decisão 2 de decisions/0026), achada ao rodar o teste de `SessionViewModel.kt` contra o código real |
| 0.19.0 | 18-08-2026 | ADR 0028 acrescentada à lista. | Combinação do recorte de temas e de eventos numa sessão que atravessa mais de um tema |
| 0.20.0 | 22-08-2026 | ADRs 0029 e 0030 acrescentadas ao índice, a primeira retroativamente — já existia como arquivo desde a tarefa que a criou, mas nunca tinha entrado nesta lista. | Checagem mecânica ao abrir este arquivo pra acrescentar a ADR 0030 |
| 0.21.0 | 30-08-2026 | ADRs 0031 e 0032 acrescentadas ao índice, retroativamente — já existiam como arquivo desde a tarefa que as criou, mas nunca tinham entrado nesta lista. ADR 0033 acrescentada. | Checagem mecânica ao abrir este arquivo pra acrescentar a ADR 0033 |
| 0.22.0 | 30-08-2026 | ADR 0034 acrescentada ao índice. | Resolução de [decisions/0034](0034-mecanismo-de-carregamento-preguicoso-do-acordeao-de-navegacao.md) |
| 0.23.0 | 30-08-2026 | ADR 0035 acrescentada ao índice. | Resolução de [decisions/0035](0035-sistema-visual-cor-tipografia-forma-contraste.md) |
| 0.24.0 | 30-08-2026 | ADR 0036 acrescentada ao índice. | Resolução de [decisions/0036](0036-ferramenta-e-fidelidade-do-prototipo-navegavel.md) |
| 0.25.0 | 03-09-2026 | ADRs 0037 a 0043 acrescentadas ao índice, retroativamente — já existiam como arquivo desde a tarefa que as criou (escrita das 17 telas), mas nunca tinham entrado nesta lista. | Achado na revisão final de PR (revisor-referencias-cruzadas) |
| 0.26.0 | 03-09-2026 | ADR 0044 acrescentada ao índice. | Achado na revisão de PR (revisor-referencias-cruzadas) |
| 0.27.0 | 12-12-2026 | Licença sai da tabela de cabeçalho e passa a ser um rodapé, gerado pela peça `rodape` da prateleira. | Adoção da peça `rodape` da prateleira |
| 0.28.0 | 16-12-2026 | ADRs 0045, 0046, 0047 e 0048 acrescentadas ao índice, retroativamente — já existiam como arquivo desde as tarefas que as criaram, mas nunca tinham entrado nesta lista. | Checagem mecânica ao abrir este arquivo |
| 0.29.0 | 17-12-2026 | ADRs 0049 e 0050 acrescentadas ao índice, retroativamente — já existiam como arquivo desde as tarefas que as criaram, mas nunca tinham entrado nesta lista. ADR 0051 acrescentada. | Achado na revisão de PR (revisor-referencias-cruzadas) |
| 0.30.0 | 20-12-2026 | ADRs 0052 e 0053 acrescentadas ao índice, retroativamente — já existiam como arquivo desde as tarefas que as criaram, mas nunca tinham entrado nesta lista. ADR 0054 acrescentada. | Checagem mecânica ao abrir este arquivo pra acrescentar a ADR 0054 |
| 0.31.0 | 22-12-2026 | ADR 0055 acrescentada ao índice, retroativamente — já existia como arquivo desde a tarefa que a criou, mas nunca tinha entrado nesta lista. ADR 0056 acrescentada. | Checagem mecânica ao abrir este arquivo pra acrescentar a ADR 0056 |
| 0.32.0 | 28-12-2026 | ADRs 0057 e 0058 acrescentadas ao índice. | Resolução de [decisions/0057](0057-ligacao-do-nfc-separada-da-ligacao-do-bluetooth.md) e de [decisions/0058](0058-tela-de-fundo-dos-testes-de-motorapp-e-da-mainactivity.md) |
| 0.33.0 | 28-12-2026 | ADRs 0059 e 0060 acrescentadas ao índice. | Resolução de [decisions/0059](0059-sessao-pausada-ignora-a-peca-lida.md) e de [decisions/0060](0060-ociosidade-leva-a-tela-de-sessao-pausada.md) |
| 0.34.0 | 30-12-2026 | ADR 0061 acrescentada ao índice. | Resolução de [decisions/0061](0061-testes-de-tela-pela-versao-v2-da-ferramenta-de-teste.md) |

Licença: Todos os direitos reservados — ver [LICENSE](../../../LICENSE).
