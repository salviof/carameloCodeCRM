# Notificações do CRM

Tipos em `FabTipoNotificacao`, envio por `ServicoNotificacao`. Os canais abaixo são os definidos no código; o sistema usa os que estão gravados na tabela `TipoNotificacao`. Não há implementação de SMS no framework: o canal marcado não envia.

## Quem recebe

- **Acompanhamento**: `pessoa.usuarioAtendimento`; se for nulo, `pessoa.usuarioResponsavel`.
- ¹ **Cliente do chamado**: `usuarioCliente`; sem ele, os usuários vinculados aos contatos da pessoa.
- ² **Cliente da reserva**: `atendidoResponsavel`; sem ele, os usuários dos contatos atendidos ou dos contatos da pessoa.
- ³ **Equipe do chamado**: `atendenteResponsavel` + acompanhamento; sem nenhum dos dois, quem cadastrou a pessoa.
- ⁴ **Equipe da reserva**: `atendenteResponsavel` + acompanhamento da pessoa relacionada.

Ninguém recebe duas vezes a mesma notificação: os destinatários são comparados pelo id.

## Tipos

| Id | Tipo | Método que chama | Notificados | Canais |
|---|---|---|---|---|
| 1000000 | `NOTIFICACAO_CLIENTE_CHAMADO_EM_ATENDIMENTO` | `ModuloCRMAtendimentoChamado.chamadoAssumirResponsavel` | cliente do chamado¹ | Menu |
| 1000001 | `NOTIFICACAO_CLIENTE_PROTOCOLO_DE_CHAMADO` | `ModuloCRMCliente.chamadoAbrirChamado` | cliente do chamado¹ | Menu |
| 1000002 | `NOTIFICACAO_CLIENTE_CHAMADO_SOLICITAR_INTERACAO` | `ModuloCRMAtendimentoChamado.chamadoNotificarCliente` | cliente do chamado¹ | Menu, E-mail |
| 1000003 | `NOTIFICACAO_RESPONSAVEIS_CHAMADO_ABERTO` | `ModuloCRMCliente.chamadoReAbrirChamado`<br>`ModuloCRMCliente.chamadoAbrirChamado`<br>`ModuloCRMAtendimentoChamado.chamadoDefinirResponsavel` | abertura, e reabertura sem atendente: responsáveis da pessoa + acompanhamento; reabertura com atendente: equipe do chamado³ + convidados; definição do primeiro responsável: equipe do chamado³ | Menu |
| 1000004 | `NOTIFICACAO_CLIENTE_CHAMADO_FINALIZADO` | `ModuloCRMAtendimentoChamado.chamadoFinalizar` | cliente do chamado¹ | Menu |
| 1000005 | `NOTIFICAR_CLIENTE_AGENDA_REUNIAO` | `ModuloCrmAgenda.reservaAtendimento`<br>`ModuloCrmAgenda.reservaCriarNova`<br>`ModuloCRMCliente.reservaHorario`<br>`ModuloCRMAgendaPublica.reservaPublicaReservar` | cliente da reserva² | Menu, E-mail, SMS |
| 1000006 | `NOTIFICAR_CLIENTE_AGENDA_REUNIAO_ALTERACAO_HORARIO` | `ModuloCrmAgenda.reservaAlterarHorario`<br>`ModuloCrmAgenda.reservaAtendimento`<br>`ModuloCrmAgenda.reservaCriarNova` | cliente da reserva², quando o horário da reserva muda (em `reservaAlterarHorario`, início ou fim; nos demais, só o início) | Menu |
| 1000007 | `NOTIFICAR_CLIENTE_AGENDA_REUNIAO_LINK_REUNIAO` | `ModuloCrmAgenda.pessoaConverter` | cliente da reserva² | Menu, E-mail, SMS |
| 1000008 | `NOTIFICAR_ATENDENTE_CLIENTE_MARCOU_NA_AGENDA` | `ModuloCRMCliente.reservaHorario`<br>`ModuloCRMAgendaPublica.reservaPublicaReservar` | equipe da reserva⁴ | Menu |
| 1000009 | `NOTIFICAR_ATENDENTE_CLIENTE_CONFIRMOU_AGENDA` | `ModuloCRMCliente.reservaHorarioConfirmar`<br>`ModuloCRMAgendaPublica.reservaConfirmar` | equipe da reserva⁴ | Menu |
| 1000010 | `NOTIFICAR_ATENDENTE_LEAD_MARCOU_CONSULTORIA` | `ModuloCRMAgendaPublica.reservaPublicaReservar` | equipe da reserva⁴, quando o contato não existia no CRM | Menu |
| 1000011 | `NOTIFICAR_ATENDENTE_CLIENTE_CANCELOU` | `ModuloCRMCliente.reservaHorarioCancelar`<br>`ModuloCRMAgendaPublica.reservaPubHorarioCancelar` | equipe da reserva⁴, só quando a reserva é de fato excluída | Menu |
| 1000012 | `NOTIFICACAO_RESPONSAVEIS_CHAMADO_TRANSFERIDO_PARA_OUTRO` | `ModuloCRMAtendimentoChamado.chamadoAssumirResponsavel`<br>`ModuloCRMAtendimentoChamado.chamadoDefinirResponsavel` | atendente anterior + acompanhamento, exceto quem assumiu | Menu |
| 1000013 | `NOTIFICACAO_RESPONSAVEIS_CHAMADO_TRANSFERIDO_PARA_VOCE` | `ModuloCRMAtendimentoChamado.chamadoAssumirResponsavel`<br>`ModuloCRMAtendimentoChamado.chamadoDefinirResponsavel` | novo atendente | Menu |
| 1000014 | `NOTIFICACAO_RESPONSAVEIS_CHAMADO_FINALIZADO` | `ModuloCRMCliente.chamadoFinalizar` | equipe do chamado³ | Menu, Matrix |
| 1000015 | `NOTIFICACAO_SOLICITACAO_EQUIPE_ARQUIVO` | `ModuloCRMAtendimentoSolicitacoes.solicitacaoSolicitarArquivoEqipe` | quem recebeu a solicitação (equipe) | Menu, E-mail, Matrix |
| 1000016 | `NOTIFICACAO_SOLICITACAO_EQUIPE_ATUALIZACAO_ARQUIVO` | `ModuloCRMAtendimentoSolicitacoes.solicitacaoSolicitarAtaulizacaoArquivoEqipe` | quem recebeu a solicitação (equipe) | Menu, E-mail, SMS, Matrix, Bloqueio |
| 1000017 | `NOTIFICACAO_SOLICITACAO_EQUIPE_ENVIO_ATUALIZACAO_ARQUIVO` | `ModuloCRMAtendimentoSolicitacoes.envioArquivoAtualizado` | quem fez a solicitação | Menu, E-mail, Matrix |
| 1000018 | `NOTIFICACAO_SOLICITACAO_EQUIPE_ARQUIVO_ENVIO` | `ModuloCRMAtendimentoSolicitacoes.solicitacaoEnviarArquivoEquipe` | quem fez a solicitação | Menu, E-mail, Matrix |
| 1000019 | `NOTIFICACAO_SOLICITACAO_ARQUIVO_DA_EQUIPE_AO_CLIENTE` | `ModuloCRMAtendimentoSolicitacoes.solicitacaoSolicitarArquivoCliente` | quem recebeu a solicitação (cliente) | Menu, E-mail, SMS, Bloqueio |
| 1000020 | `NOTIFICACAO_SOLICITACAO_CONFIRMACAO_AO_CLIENTE` | `ModuloCRMAtendimentoSolicitacoes.solicitacaoSolicitarConfirmacaoCliente` | quem recebeu a solicitação (cliente) | Menu, E-mail, SMS, Bloqueio |
| 1000021 | `NOTIFICACAO_SOLICITACAO_CONFIRMACAO_A_EQUIPE` | `ModuloCRMAtendimentoSolicitacoes.solicitacaoSolicitarArquivoEqipe` | quem recebeu a solicitação (equipe) | Menu, E-mail, SMS, Bloqueio |
| 1000022 | `NOTIFICAR_SOLICITACAO_CONFIRMADA_EQUIPE` | `ModuloCRMAtendimentoSolicitacoes.enviarConfirmacaoEquipe` | quem fez a solicitação | Menu, Matrix |
| 1000023 | `NOTIFICAR_SOLICITACAO_CONFIRMADA_CLIENTE` | `ModuloCRMCliente.solicitacaoResponder` | quem fez a solicitação | Menu, Matrix |
| 1000024 | `NOTIFICACAO_SOLICITACAO_EQUIPE_CHAMADO` | `ModuloCRMCliente.chamadoNotificar`<br>`ModuloCRMAtendimentoSolicitacoes.solicitacaoChamadoEquipe` | `chamadoNotificar`: equipe do chamado³, uma solicitação por pessoa; `solicitacaoChamadoEquipe`: quem recebeu a solicitação | Menu, E-mail, SMS, Matrix, Bloqueio |
| 1000025 | `NOTIFICACAO_SOLICITACAO_ORCAMENTO` | `ModuloCRMAtendimentoSolicitacoes.solicitacaoSolicitarOrcamento` | quem recebeu a solicitação (equipe) | Menu, E-mail, SMS, Bloqueio |
| 1000026 | `NOTIFICACAO_SOLICITACAO_ORCAMENTO_ATENDIDA` | `ModuloCRMAtendimentoSolicitacoes.solicitacaoabirFormularioResolucao` | quem fez a solicitação | Menu, Matrix |
| 1000027 | `NOTIFICACAO_CLIENTE_CHAMADO_RESPONSAVEL_DEFINIDO` | `ModuloCRMAtendimentoChamado.chamadoDefinirResponsavel` | cliente do chamado¹ | Menu, E-mail |
| 1000028 | `NOTIFICACAO_SOLICITACAO_CLIENTE_ARQUIVO_ENVIO` | `ModuloCRMCliente.solicitacaoEnvioArquivo` | quem fez a solicitação | Menu, E-mail, Matrix |

## Avisos que não passam pela fábrica

Não existe um tipo correspondente em `FabTipoNotificacao`, então continuam com envio direto.

| Método | Canal | Notificados |
|---|---|---|
| `ModuloCRMCliente.chamadoCancelar` | Matrix | equipe do chamado³ |
| `ModuloCRMChamado.chamadosNotificarChamadoAberto` (lembrete automático) | Matrix | equipe do chamado³; sem ninguém, o administrador |
| `ModuloCRMCliente.satisfacaoDeclararSatisfeito`, `satisfacaoDeclararMuitoSatisfeito`, `satisfacaoDeclararInsatisfeito` | Matrix | atendimento, responsável comercial e responsáveis da pessoa |
| `ModuloCRMCliente.arquivoUpload` | SMS direto | responsável comercial |

E-mails e mensagens escritos pelo usuário, avisos de atividades (`ServicosCRM`) e links de acesso (`ModuloCRMAcoesWeb`) não foram incluídos neste levantamento.

## Atualização do banco

Os textos e canais são lidos do banco. Para os tipos já gravados:

```sql
UPDATE TipoNotificacao SET assunto = 'O Horário da reunião foi alterado', conteudoHTML = 'Olá, [atendidoResponsavel.nome]. O horário da reunião sobre <i>''[tipoAgendamento.nome]''</i> com [atendenteResponsavel.nome] foi alterado para [inicioReservaAtendente].' WHERE id = 1000006;
UPDATE TipoNotificacao SET assunto = '[pessoaRelacionada], agendou uma reunião com [atendenteResponsavel.nome]', conteudoHTML = '[atendidoResponsavel.nome], da empresa [pessoaRelacionada], agendou uma reunião com [atendenteResponsavel.nome], dia [inicioReservaAtendente], sobre [tipoAgendamento.nome] ' WHERE id = 1000008;
UPDATE TipoNotificacao SET assunto = '[pessoaRelacionada], confirmou a reunião com [atendenteResponsavel.nome]', conteudoHTML = '[atendidoResponsavel.nome], da empresa [pessoaRelacionada], confirmou a reunião com [atendenteResponsavel.nome], dia [inicioReservaAtendente], sobre [tipoAgendamento.nome] ' WHERE id = 1000009;
UPDATE TipoNotificacao SET assunto = 'Novo Lead: [pessoaRelacionada], agendou uma reunião com [atendenteResponsavel.nome]', conteudoHTML = '[atendidoResponsavel.nome], da empresa [pessoaRelacionada], agendou uma reunião com [atendenteResponsavel.nome], pela agenda pública, dia [inicioReservaAtendente], sobre [tipoAgendamento.nome] ' WHERE id = 1000010;
UPDATE TipoNotificacao SET assunto = '[pessoaRelacionada], CANCELOU a reunião com [atendenteResponsavel.nome]', conteudoHTML = '[atendidoResponsavel.nome], da empresa [pessoaRelacionada], CANCELOU a reunião com [atendenteResponsavel.nome], dia [inicioReservaAtendente], sobre [tipoAgendamento.nome] ' WHERE id = 1000011;
UPDATE TipoNotificacao SET notificarViaMatrix = 1 WHERE id = 1000014;
UPDATE TipoNotificacao SET assunto = '[contatoPessoa.nome], respondeu!', conteudoHTML = '[contatoPessoa.nome], de [pessoa.nome], respondeu: [descricaoConfirmacao], sobre: [observacao]' WHERE id = 1000023;
```

O tipo 1000028 é novo e precisa ser inserido antes de publicar a versão. Confira se o id está livre; a linha é copiada do tipo 1000018, que tem os mesmos canais:

```sql
SELECT id, nome FROM TipoNotificacao WHERE id IN (1000018, 1000028); -- só o 1000018 deve aparecer

CREATE TEMPORARY TABLE tmpTipoNtf AS SELECT * FROM TipoNotificacao WHERE id = 1000018;
UPDATE tmpTipoNtf SET id = 1000028,
    nome = 'Equipe: arquivo solicitado enviado pelo cliente',
    nomeEntidadeReferencia = 'SolicitacaoArquivoCliente',
    assunto = '[contatoPessoa.nome] enviou o arquivo solicitado de [pessoa.nomeCurto]',
    conteudoHTML = '[contatoPessoa.nome] atendeu a sua solicitação e enviou um arquivo em [categoriaArqCliente.nome], de [pessoa.nome]. <p> Acesse a pasta em: [link:FabAcaoCRMAtendimento.DOCUMENTOS_PESSOA_FRM_LISTAR_PASTAS_CLIENTE] </p>';
INSERT INTO TipoNotificacao SELECT * FROM tmpTipoNtf;
DROP TEMPORARY TABLE tmpTipoNtf;
```
