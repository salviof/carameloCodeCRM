# CarameloCode CRM

CRM em Java (JPA/Hibernate + JSF/PrimeFaces) construído sobre o framework SuperBits/coletivoJava.
Responda sempre em português do Brasil.

## Estrutura

| Módulo | Conteúdo |
|---|---|
| `modelRegras` | Entidades JPA, enums de ações (`Fab*`), controllers (`Modulo*`), testes cucumber |
| `webApp` | Aplicação JSF: páginas (`Pg*`), serviços de tela, xhtml, composite components em `src/main/webapp/resources` |
| `webappExtensor` | **Cópia gerada** do `webApp` (java, site, resources) pelo `crmAtualizarExtensor.sh`. Não edite à mão: altere o `webApp` e rode o script |
| `apiJava`, `clientERP` | API e cliente ERP |

Para o módulo de agenda/disponibilidade/reserva, leia `CLAUDE_AGENDA.md` antes.

### Framework (fora deste repositório)

- Framework base: `/home/superBits/projetos/coletivoJava/source/fw` (`SBCore`, `SBApiCore`, `SBWebPaginas`, `util/gestaoArquivosProtocoloS3`, ...). Cada submódulo é um repositório git próprio.
- Módulos ERP: `/home/superBits/projetos/coletivoJava/source/erpColetivoJava`.
- Execução de IA (ExecucaoIA, Persona, ModuloExecucaoAcao): `/home/superBits/projetos/carameloCode/source/iaCarameloExecucaoPadrao`.
- O CRM usa esses módulos como dependências `SNAPSHOT`: depois de alterar o framework, rode `mvn install` no módulo alterado antes de compilar o CRM.

## Arquivos gerados (não editar à mão)

- `modelRegras/.../api/model/<entidade>/` (`CP*`, `ValoresLogicos*`, anotação `ValorLogico*`): gerados a partir das entidades. Altere só a entidade e as implementações em `implemetation/model/...` e avise para rodar o gerador.
- `webApp/.../org/coletivoJava/superBitsFW/webPaginas/config/Acoes*` (ex.: `AcoesAdminCrm_ExecucaoIaMbGestao`): beans de acesso às ações, gerados a partir dos enums `Fab*`. Ao criar uma ação nova não crie o getter; o xhtml já pode referenciar o nome que será gerado (`EXECUCAO_IA_CTR_CRIAR_DIALOGO_ATIVIDADE` → `#{acoesAdminCrm_ExecucaoIaMbGestao.execucaoIaCtrCriarDialogoAtividade}`).

## Padrões do código

### Ações

- Declaradas em enums `Fab*` por domínio em `modelRegras/.../crm/api/dominio/acoes/<dominio>/` (ex.: `FabAcaoCrmAdmin`, `FabAcaoCRMIA`).
- Nomenclatura: `<ENTIDADE>_MB_GESTAO` (`@InfoTipoAcaoGestaoEntidade`), `<ENTIDADE>_FRM_<ACAO>` (`@InfoTipoAcaoFormulario`: `LISTAR`, `NOVO`, `EDITAR`, `VISUALIZAR`, `REMOVER`), `<ENTIDADE>_CTR_<ACAO>` (`@InfoTipoAcaoController`: `SALVAR_MERGE`, `REMOVER`, ...).
- Implementação no controller do domínio (`ModuloCRMAdmin`, `ModuloCRM_IA`, ...) com a anotação do domínio, ex.: `@InfoAcaoCRMAdmin(acao = FabAcaoCrmAdmin.X)`, método `public static ItfRespostaAcaoDoSistema`.
- Corpo padrão: `new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(p), p) { regraDeNegocio() {...} }`. Use `atualizarEntidade`, `loadEntidade`, `removerEntidade`; erros de regra com `throw new ErroRegraDeNegocio(...)`; SQL direto com `UtilSBPersistencia.executaSQL(getEMResposta(), ...)`.

- Ordem de execução: `regraDeNegocio` → commit → gatilhos finais (`adicionarGatilhoExecucaoFinalComSucesso`, `adicionarNotificacoesSucesso`), que rodam no fim de `super.executarAcoesFinais()`. Código depois do `super.executarAcoesFinais()` num override já roda depois dos gatilhos.
- Cuidado com `atualizarEntidade` duas vezes no mesmo objeto novo (id nulo): cada merge insere uma linha. Guarde o retorno do primeiro merge.

### Notificações

- Tipos em `FabTipoNotificacao` (`modelRegras/.../entidadesJPA/tipoNotificacao/`): id fixo, `nomeObjeto` único no formato "Destinatário: evento", conteúdo e canais em `getRegistro()`, entidade em `getEntidade()` (todo tipo novo precisa de um `case` nos dois). Os textos são lidos do banco (`getRegistro(em)`); mudar o código não atualiza tipos já gravados.
- Padrão: dentro da `regraDeNegocio`, `ServicoNotificacao.notificar(this, FabTipoNotificacao.X, entidade, destinatarios)` (gera `NotificacaoSB` e chama `adicionarNotificacoesSucesso`; falhas viram aviso na resposta). Destinatários prontos: `getUsuariosClienteDoChamado`, `getResponsaveisDaPessoaDoChamado`, `getUsuariosClienteDaReserva`.
- Os métodos antigos de envio imediato (`notificarChamadoCliente`, `notificarReserva*`) ainda existem para fluxos legados; não use em código novo.
- Canais: `FabLogDisparoComunicacao` (erpColetivoJava/SbErpNotificacoes). Intranet/menu e push do navegador usam o `CarameloPush` (websocket `/carameloPush/{email}`, endereçado pelo e-mail do usuário). Não há implementação de canal MOBILE nem SMS no framework.

- `[link:FabX.ACAO]` no texto (`MapaSubstituicao`, SBCore): usa o parâmetro de URL da página cuja classe é a da ação e procura essa entidade num campo `OBJETO_DE_UMA_LISTA` da entidade da notificação. Se o campo tiver outro tipo em `@InfoCampo`, o link sai sem a entidade.
- Tipo novo não é criado sozinho em banco existente: insira o registro, senão `ServicoNotificacao.notificar` só gera um aviso na resposta e ninguém é notificado.
- `adicionarNotificacoesSucesso` descarta repetição de mesmo tipo e destinatário na mesma resposta: para avisar sobre vários itens, use uma resposta por item.

### Recebimento de e-mail

- Fluxo: `ModuloCRMAplicacao.receberEmailsTodos` → `ModuloCRMEmail.receberEmail` (uma caixa) → `UtilCRCEmailImap.getNovosEmails` (filtra remetentes, só as 10 últimas mensagens) → `salvarEmailRecebido`. E-mail que não é de cliente não é salvo.
- A identificação do cliente fica em `UtilCRCEmailAvancado` (`getContatoPorEmail`, `getPessoaPorDominioEmail`): contato existente, ou domínio de uma única empresa (dois contatos, site, ou um contato com MX). Provedor público, `noreply` e domínio da equipe não identificam. Na pasta de spam não se cadastra contato.
- Grave o `ContatoProspecto` antes do `ControleEmailRecebido`: o `ListenerContatoProspecto` apaga os controles do remetente em outra transação, que ficaria esperando a atual.
- Aviso de e-mail recebido: o dono da caixa recebe o tipo com `[linkWebmail]` (pasta + UID só valem na caixa dele); os demais, o tipo sem o link. Cada usuário recebe um só dos dois por e-mail.
- `linkWebmail` aponta para o Roundcube em `webmail.<domínio da caixa>` (`UtilCRCEmailAvancado.getLinkWebmail`) com `pastaImap` + `idImap` (UID). Se a mensagem mudar de pasta, o UID muda e o link deixa de abrir.
- No `EmailRecebido`, `usuarioCriou` é o dono da caixa (nome usado no aviso); a atividade de recebimento também fica em nome dele. O `ListenerEntidadePadrao` só preenche o usuário de inserção quando está nulo.
- Atividade de log de uma ação: `loadEntidade(MapaTipoAtividadeAcaoDoSistema.getTipoAtividade(FabX.ACAO))`, que cria o tipo no primeiro uso. Não use `FabAtividadeCRMAutoexecucao`: os registros não existem em todos os CRMs.

### Dados dinâmicos e links de token

- Lógica de dado dinâmico: classe com prefixo `ValorLogicoDD` em `org.coletivoJava.fw.projetos.crm.plugin.valorLogicoCampoDinamico` (sem o prefixo não é localizada). O valor é recalculado a cada `getValor()`.
- `getValorTextoFormatado()` devolve a **descrição** da opção/entidade quando preenchida, e só na falta dela o nome; com valor nulo devolve textos como "Ñ Informado". Teste `isVazio()` antes.
- Lógicas de token (`ValorLogicoDDToken*`) devolvem a URL completa, por `UtilCRMUrlTokenAcesso.getUrl` (domínio `atendimento.`); o envio de WhatsApp extrai só o `token.html` nos botões. Fora da aplicação web (cucumber) só existe o `token.html`.
- `gerarTokenDinamico`: validade de 4 dias; reaproveita o token da mesma ação, entidade e e-mail se faltarem 8 h ou mais. Sem e-mail, o filtro é ignorado e pode devolver o token de outro contato.
- `ConvitePesquisa` (antigo `ChatBot`): um por pessoa e tipo de pesquisa, obtido por `ServicoConvitePesquisa.getConvite`, que atualiza `contatoAtendidoResponsavel` (contato da mensagem no WhatsApp, contato principal na atividade).
- Respostas do Typebot: o webhook (`ServletNovoContato`, `/leadAdd`) e o monitor (`respostasFormularioSincronizar`) entram pelo mesmo `formularioTypebotProcessar`. Se algum `TipoPesquisaChatBot` tem o link igual à URL pública do formulário, a resposta é de pesquisa (`UtilCRMTypeBotPesquisa`): o convite é achado pelo `EMAIL` (ou `TELEFONE`), a resposta é gravada na pessoa do convite, e o convite vai para Acessado ou, concluída, Finalizado com `pesquisaRealizada`. Sem convite de quem respondeu, a resposta segue como lead.
- `@ManyToOne` novo ligado a atividade, pessoa ou tipo de atividade: use `fetch = FetchType.LAZY`. Consultas com `ORDER BY` passam de 1017 colunas e o MySQL falha com "Too many columns".

### Sincronização com o Mautic

- Fluxo: `ModuloCRMMauticSync.prospectoAtualizarMautic` → `DemandaSinc` → `MauticSincPessoa` (empresa → campos e dados dinâmicos → contatos). Endpoints no `intMautic` (`FabMauticContatoRest`, `FabMauticFields`): cada item do enum precisa da classe `IntegracaoRestMautic<ItemEmCamel>`, senão ocorre `NullPointerException`. Depois de alterar, `mvn install` no `intMautic`.
- Falha parcial (um dado, campo ou contato) não interrompe o restante: sai no log com `[Mautic]` e no `mensagemErro` da `DemandaSinc` (coluna de 2000 caracteres), e a demanda termina com erro. Com sucesso a demanda é excluída.
- Dados dinâmicos são campos personalizados da **empresa** (`{companyfield=alias}`), nunca do contato. O Mautic corta o alias em 25 caracteres: use sempre `UtilMauticSinc.gerarAlias`.
- Não envie valor padrão nos campos: o Mautic o aplica às empresas com o campo vazio e recusa a empresa inteira se for inválido para o tipo.
- Seletor: o valor enviado tem de ser o nome da opção (`FabTypesMauticDadoDInamico`). Número, data e sim/não não usam o texto formatado.
- A atualização da empresa usa PUT, que esvazia os campos não enviados, inclusive os preenchidos só no Mautic.
- Contato que muda de empresa sai da antiga só se ela for do CRM e não tiver mais contato com o mesmo e-mail.
- Teste: `FluxoSincronizacaoMautic` (tag `@SincronizacaoMautic`, pessoa 2031). **Grava no Mautic real** configurado em `configModuloTestes`; não rode sem autorização.

### Páginas

- `webApp/.../crm/paginas/<dominio>/Pg*`: `@Named @ViewScoped @InfoPagina(...)` + anotação da ação de gestão, estendendo `MB_paginaCadastroEntidades<Entidade>`. Exemplo: `PgModeloEmailMkt`.
- A listagem padrão (`listarDados`) não filtra por usuário: telas acessíveis ao cliente precisam sobrescrever e filtrar pelo usuário logado (ex.: `PgNotificacaoRegistrada`, `PgSuporteCliente`).
- Templates (`layoutsPaginas.*`) e o menu do topo (`CRCMenuPadraoBasico`) vêm do taglib `fw/carameloWebAppTaglib` (`META-INF/resources/SBComp`); alterar exige `mvn install` do taglib e reiniciar o Jetty. A barra do topo tem altura `--altura-topbar` (80px); use essa variável em `position: sticky` e cálculos de altura.
- Área do cliente: `site/atendimento_ao_cliente/`, CSS por componente em `resources/<componente>/*.css` (`chamado/chamado.css`, `crmConversa/conversa.css`, `migalhaPaoCRM/migalhaPao.css`). O chat fica no componente `matrix/salaDebate` (ver "Chat Matrix").
- `webApp/src/main/webapp/resources/SBComp/...` sobrescreve o arquivo de mesmo caminho do taglib (ex.: `SBSystemPages/acessoTokenExclusivoDinamico.xhtml`). Correção feita só aqui não chega aos outros sistemas do taglib.
- Tela do usuário (`sessaoAtualSBWP.telaUsuario`, `umMobile`): gravada por `sessaoAtualSBWP.defineInfoTela`, que lê o parâmetro `contactfrm:clientinfo`. O `cabecalhoInicialDoBody` só envia enquanto `!tipoViewDefinido`, por ajax e sem esperar a resposta. Antes de redirecionar por JS, espere esse envio terminar: o redirecionamento aborta o ajax que ainda está na fila. A página de acesso por token envia a tela e calcula a URL na mesma requisição e só redireciona no `oncomplete`. `encerrarSessao(false)` invalida a sessão HTTP e perde a tela gravada.

### Chat Matrix

- Componente `matrix/salaDebate` (namespace `jsf/composite/matrix`, prefixo `SBMatrix`): iframe do kiosk do Element (`infraElementKiosk/README.md`), com `salaDebate.js`/`salaDebate.css` na mesma pasta. `altura` é a altura do bloco do iframe, com unidade (`600px`, `100%`); `alturaContainer` tem padrão 60vh. Não use dentro de `h:form`: o componente tem forms próprios.
- A sala é gerada em segundo plano: `ServicoChatView.getSala*` dispara `CarregamentoSalaChat` (pool de threads, chave por sala, como `chamado:214`) e devolve `null` até ficar pronta. O `p:poll` do componente atualiza o bloco até existir URL. Nas páginas, use `rendered="#{X != null or servicoChatView.salaPendente}"`. O gerador roda sem a sessão: não pode usar `SBCore.getUsuarioLogado()` nem o EntityManager da página.
- A tela de espera ("Estamos preparando a sala para você" + frases aleatórias) cobre o bloco até o kiosk mandar `salaPronta` via `postMessage`. Para isso a URL leva `modo=kiosk&incorporado=crm` (`DefinicaoURLChat`, subdomínio pelo grupo do usuário recebido: `chatcliente`, `chatatendimento`, `chatcomunidade` ou `chat`), e a origem do CRM precisa estar em `KIOSK_CND_ORIGENS_PAI` no container do kiosk. Se o kiosk não responder em 8 s depois de carregar (ex.: tela de login do SSO), a espera é liberada.

### Execução de IA

- Cada entidade editável com IA tem uma subclasse de `ExecucaoIA` em `modelRegras/.../ia/entidadesJPA/execucaoAtividade/` com `prepararNovoObjeto` (`@InfoPreparacaoObjeto`) que define a entidade alvo e a persona.
- `ServicoIA` (webApp) localiza o diálogo pela entidade selecionada na página (`entidadeAlvoNome` = nome da classe concreta sem proxy + id).
- Composite components em `webApp/src/main/webapp/resources/iaDialogos/`: `iaInlineEditor` recebe `acaoCriarDialogo` e `acaoAtualizarDados`; os componentes específicos (`iaInlineEditorModeloEmailMkt`, ...) só repassam as ações. `recarregarEntidade="false"` para ações transitórias (alteram a entidade em memória sem gravar).

#### Criar uma execução de IA para uma entidade

Exemplos completos: e-mail marketing (`ModeloEmailMarketing` → `ExecucaoIAModeloEmailMkt`) e pesquisa Typebot (`TipoPesquisaChatBot` → `ExecucaoIAPesquisaTypebot`). Passos:

1. **Subclasse de `ExecucaoIA`** em `ia/entidadesJPA/execucaoAtividade/`, `@Entity` (tabela única `ExecucaoIA`, então o campo novo vira coluna nela) com um `@ManyToOne` para a entidade. No `prepararNovoObjeto` (`@InfoPreparacaoObjeto(classesPrConstructorPrincipal = Entidade.class)`): `getParametroInicialEnviado`, `setPersona(...)`, `setEntidadeAlvoNome(Entidade.class.getSimpleName())` e `setEntidadeAlvoCodigo(id)`. Sem persona, lance `ErroPreparandoObjeto` ("Persona não foi definida"); a persona normalmente vem de um campo da entidade (ex.: `TipoPesquisaChatBot.personaCoautoria`). Inclua a classe no `persistence.xml` e crie a coluna nos bancos.
2. **Tipo de execução** em `FabTipoExecucaoIA`: item novo com id fixo e `case` em `getRegistro()` (instrução principal, descrição, `setStructuredOutputConfig` com os campos da resposta, `setHabilitarPLaceHolders`). O registro nasce pelo teste de conformidade; mudar o texto no código não atualiza um registro já gravado.
3. **Dois mapeamentos entidade → execução, os dois obrigatórios:**
    - `FabTipoExecucaoIA.getClasseExecucaoPorEntidade`: entidade → classe da execução.
    - `ServicoInteligenciaArtificialCRM.getFabricaExecucaoPorEntidade` (`modelRegras/.../crm/config/`): entidade → item do `FabTipoExecucaoIA`. É este que o `ServicoIA.criarDialogoIAParaEntidade` usa: se faltar, o botão "Iniciar diálogo" mostra "Não foi possível preparar o diálogo de IA para este registro".
4. **Ações** em `FabAcaoCRMIA`, com `@InfoTipoAcaoController(entidade = <SubclasseExecucao>.class)`: `EXECUCAO_IA_CTR_CRIAR_DIALOGO_<X>` e a de executar/aplicar (`EXECUCAO_IA_CTR_ATUALIZAR_...` ou `..._REVISAR_...`). A ação recebe a execução, não a entidade: o `ServicoIA` monta a execução pela fábrica e só então chama a ação, então não é preciso ação intermediária no MB da entidade.
5. **Implementação** em `ModuloCRM_IA` (`@InfoAcaoCRM_IA`): criar diálogo = definir `setTipoExecucao(FabTipoExecucaoIA.X.getRegistro())` e gravar. Executar = passar o estado atual por `setComentarioRodaPeDialogo` (não na `novaMensagem`, para não repetir no histórico), `ModuloExecucaoAcao.executarDialogo`, validar a saída estruturada e aplicar na entidade.
6. **Prompt por lógica**: depois de rodar o gerador, sobrescreva `ValorLogicoExt...<Execucao>SystemPromptMD` (`implemetation/model/<execucao>/`): `gerarPlaceHolder()` e `getInstrucoesExecucao(em)` (ex.: `ValorLogicoExtErpcaramExecucaoIAAtividadeSystemPromptMD`).
7. **Tela**: ação `<ENTIDADE>_FRM_EDITAR_COM_IA` no Fab da entidade (registrada na página com `adicionarAcaoDeEntidade`), xhtml com o componente específico (`iaInlineEditor<X>`) que repassa `acaoCriarDialogo` e `acaoAtualizarDados` (`#{acoesAdminCrm_ExecucaoIaMbGestao.execucaoIaCtr...}`, getters gerados). Exemplos: `modelo_email_marketing_editar_com_ia.xhtml` e `form_chat/form_chat_editar_com_ia.xhtml`. A ação nova só existe no CRM depois do teste de conformidade; antes disso o xhtml falha.

## Build e testes

- Compilar: `mvn -o -q -pl modelRegras install -DskipTests` e depois `mvn -o -q -pl webApp compile`. Maven e JDK: `JAVA_HOME=/usr/java/jdk1.8.0_202-amd64 /usr/lib/apache-netbeans/java/maven/bin/mvn`.
- Testes de regra: cucumber em `modelRegras/src/test` (features em `src/test/resources/caracteristicas/`).
- Execução local: `jetty:run` em `webApp` (porta 8080), servindo `src/main/webapp` direto (xhtml/css valem sem reiniciar).
- `crm.casanovadigital.com.br` aponta para o servidor remoto e não recebe edições locais sem deploy. Quando uma correção "não funcionar", confirme primeiro em qual URL foi testado.

- Teste sem banco nem rede: `UtilCRCEmailAvancadoDominioTest`. `AtividadeCRMEmailRecepcaoTest` conecta em caixa postal real.
- Entidade nova: inclua no `persistence.xml` do `modelRegras` e no do `Casa_Nova/source/Intranet_Marketing_Digital` (outro repositório), e crie as colunas nos bancos existentes.

### Pendências de implantação (30/12/2026; apague quando concluir)

- Colunas `TipoAtividadeCRM.nomeUnicoAcao`, `EmailCrm.linkWebmail`, `EmailCrm.pastaImap` (`VARCHAR(255)`) e `EmailCrm.idImap` (`BIGINT`) em cada CRM.
- Registro dos tipos de notificação `1000029` (`NOTIFICACAO_EQUIPE_EMAIL_RECEBIDO`) e `1000030` (`NOTIFICACAO_EQUIPE_EMAIL_RESPONDIDO_A_OUTRO`) nos bancos existentes (`INSERT ... SELECT` copiando o tipo `1000003` e trocando nome, textos, entidade e canais).
- `TipoAtividadeLogAcao` no `persistence.xml` do `Intranet_Marketing_Digital`.
- Rodar o gerador (`CPEmailRecebido` ainda sem `idImap` e `pastaImap`).
- Decidir se sai a trava "Aguardando resposta do usuário" em `solicitacaoSolicitarArquivoEquipe` e `solicitacaoSolicitarOrcamento`: ela impede o reenvio dessas solicitações.
- Rodar `crmAtualizarExtensor.sh` (parâmetro `Contato` do `PgProspecto`).
- Testar o recebimento com uma caixa real.
- Conferir em cada CRM, antes do deploy, as colunas `ConvitePesquisa.contatoAtendidoResponsavel_id` (`BIGINT`, FK para `ContatoProspecto`) e `ConvitePesquisa.pesquisaRealizada` (`BIT(1) NOT NULL DEFAULT b'0'`), além da renomeação das tabelas de `ChatBot`.
- Levar no deploy os jars novos do `intMautic` e do `SBAcessosModel` (regra de 8 h do token).
- Trocar o valor padrão `ValorLogicoDDTipoFormularioPesquisa` por `ValorLogicoDDTokenUrlConvitePesquisa` nos `TipoDadoCRM` existentes.
- Rodar o gerador também para `CPConvitePesquisa` e para a ação `TIPO_FORMULARIO_TYPEBOT_CTR_CRIAR_TIPO_PESQUISA`.
- Conferir no Mautic os seletores, os links de token e a troca de empresa do contato (ainda não testados). Modelos de e-mail com `https://.../[dados.TOKEN]` devem ficar só com o marcador, e os que usam dados de nome com mais de 25 caracteres precisam ser reenviados.
- Decidir a ressincronização automática com o Mautic: os links de token gravados lá vencem em 4 dias.

## Git

- Os commits do repositório são automáticos ("Atualizacao automática"). Não faça commit sem pedido explícito.
