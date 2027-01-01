package br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmAplicacao;

import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmAdmin.FabAcaoCrmAdmin;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmAtendimento.FabAcaoCRMAtendimento;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmAtendimento.InfoAcaoCRMAtendimento;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmAtendimento.ModuloCRMAtendimento;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmAtendimento.ModuloCRMEmail;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmEmail.ModuloCRMAtendimentoEmail;
import br.org.carameloCode.erp.modulo.crm.api.model.atividadecrm.CPAtividadeCRM;
import br.org.carameloCode.erp.modulo.crm.api.model.contatoprospecto.CPContatoProspecto;
import br.org.carameloCode.erp.modulo.crm.api.model.pessoa.CPPessoa;
import br.org.carameloCode.erp.modulo.crm.api.model.respostaformulario.CPRespostaFormulario;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.cliente.satisfacao.SatisfacaoCliente;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.tipoNotificacao.FabTipoNotificacao;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuarioCliente.UsuarioCrmCliente;
import com.super_bits.Casa_Nova.Intranet_Marketing_Digital.integracoes.typebot.UtilCRMTypeBotSatisfacao;
import com.super_bits.Casa_Nova.Intranet_Marketing_Digital.regras_de_negocio_e_controller.intranetMarketingDigital.controller.ServicoNotificacao;
import br.org.carameloCode.erp.modulo.crm.api.model.telefone.CPTelefone;
import br.org.carameloCode.erp.modulo.crm.api.model.tipodadocrm.CPTipoDadoCRM;
import br.org.carameloCode.erp.modulo.crm.api.model.tipoformulario.CPTipoFormulario;
import br.org.carameloCode.erp.modulo.crm.api.model.usuariocrm.CPUsuarioCRM;
import br.org.carameloCode.erp.modulo.crm.api.model.usuariosb.CPUsuarioSB;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.Atividade.AtividadeCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.Atividade.FabStatusAtividade;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.Atividade.tipoAtividade.TipoAtividadeCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.Atividade.tiposEspeciais.AtividadeCrmLigacaoRealizada;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.Atividade.tiposEspeciais.AtividadeCrmLigacaoRecebida;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot.ConvitePesquisa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot.ServicoConvitePesquisa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.dadosDinamicos.DadoCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.dadosDinamicos.FabDadoCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.dadosDinamicos.TipoDadoCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.formulario.TipoFormulario;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.formulario.resposta.RespostaFormulario;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.mail.emailRecebido.EmailRecebido;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.mail.envioEmail.envioEmail.EnvioEmail;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.pabx.TipoAtvChamadaRecebida;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.Pessoa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.ProspectoRepositorio;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.contatoProspecto.ContatoProspecto;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.historicoRelacionamento.HistoricoRelacionamento;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.relacionamento.TipoRelacionamento;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.tagAtendimento.TagAtendimento;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.grupo.FabGruposCRMCaramelo;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuario.UsuarioCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.wtzpModeloMKT.MensagemMktWhatsapp;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.wtzpModeloMKT.telefone.Telefone;
import br.org.coletivoJava.fw.api.erp.chat.ERPChat;
import br.org.coletivoJava.fw.api.erp.chat.ErroConexaoServicoChat;
import br.org.coletivoJava.fw.api.erp.chat.ErroRegraDeNEgocioChat;
import br.org.coletivoJava.fw.api.erp.chat.ItfErpChatService;
import br.org.coletivoJava.fw.api.erp.chat.model.ComoUsuarioChat;
import br.org.coletivoJava.fw.erp.implementacao.chat.ChatMatrixOrgimpl;
import br.org.coletivoJava.integracoes.asterix_voip.api.FabApiAsterix;
import br.org.coletivoJava.integracoes.restTypebot.api.FabApiRestIntTypebotResultados;
import br.org.coletivoJava.integracoes.restTypebot.api.FabApiRestTypebotBots;
import br.org.coletivoJava.integracoes.restTypebot.api.FabApiRestTypebotWorkspace;
import br.org.coletivoJava.integracoes.restTypebot.implementacao.util.UtilIntegracaoTypebot;

import br.org.coletivojava.fw.utils.agendador.UtilSBAgendadorTarefas;
import com.google.common.collect.Lists;
import com.super_bits.Casa_Nova.Intranet_Marketing_Digital.integracoes.chat.UtilCRMChat;
import com.super_bits.Casa_Nova.Intranet_Marketing_Digital.integracoes.pabx.ResultadoLigacao;
import com.super_bits.Casa_Nova.Intranet_Marketing_Digital.integracoes.pabx.TipoChamada;
import com.super_bits.Casa_Nova.Intranet_Marketing_Digital.integracoes.pabx.UtilCRMPabx;
import com.super_bits.Casa_Nova.Intranet_Marketing_Digital.integracoes.typebot.UtilCRMTypeBot;
import com.super_bits.Casa_Nova.Intranet_Marketing_Digital.integracoes.typebot.UtilCRMTypebotWebhook;
import com.super_bits.Super_Bits.intTypebot.config.FabConfigModuloTypebot;
import com.super_bits.modulos.SBAcessosModel.controller.resposta.RespostaComGestaoEMRegraDeNegocioPadrao;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.feriado.Feriado;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.adminAgenda.UtilImportacaoFeriados;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.mapeamentoAgenda.MapaFeriados;
import com.super_bits.modulos.SBAcessosModel.model.GrupoUsuarioSB;
import com.super_bits.modulosSB.Persistencia.dao.ControllerAbstratoSBPersistencia;
import com.super_bits.modulosSB.Persistencia.dao.ErroEmBancoDeDados;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.Persistencia.dao.consultaDinamica.ConsultaDinamicaDeEntidade;
import com.super_bits.modulosSB.SBCore.ConfigGeral.CarameloCode;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCDataHora;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCJson;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringTelefone;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringVariaveisEntreCaracteres;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.WS.conexaoWebServiceClient.ItfRespostaWebServiceSimples;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.ItfRespostaAcaoDoSistema;
import com.super_bits.modulosSB.SBCore.modulos.TratamentoDeErros.ErroRegraDeNegocio;
import com.super_bits.modulosSB.SBCore.modulos.comunicacao.FabTipoComunicacao;
import com.super_bits.modulosSB.SBCore.modulos.comunicacao.ComoDialogo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.ItensGenericos.basico.UsuarioSistemaRoot;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoUsuario;
import com.super_bits.modulosSB.SBCore.modulos.objetos.validador.ErroValidacao;
import com.super_bits.modulosSB.SBCore.modulos.servicosCore.ErroAcessandoCanalComunicacao;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import org.coletivojava.fw.api.tratamentoErros.ErroPreparandoObjeto;
import org.coletivojava.fw.api.tratamentoErros.FabErro;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import static com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCDataHora.FORMATO_TEMPO.DATA_HORA_AMERICANO;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmAdmin.InfoAcaoCRMAdmin;
import com.super_bits.modulosSB.SBCore.modulos.comunicacao.ERPTipoCanalComunicacao;

/**
 *
 *
 * @author salviofurbino
 * @version 1.0
 * @since 10/05/2019
 */
public class ModuloCRMAplicacao extends ControllerAbstratoSBPersistencia {

    private static ChatMatrixOrgimpl chatService = (ChatMatrixOrgimpl) ERPChat.MATRIX_ORG.getImplementacaoDoContexto();

    @InfoAcaoCRMAplicacao(acao = FabAcaoCrmAplicacao.ACOES_PROGRAMADAS_CTR_RECEBER_EMAILS_AUTO_EXEC)
    public synchronized static ItfRespostaAcaoDoSistema receberEmailsTodos() {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(EmailRecebido.class), null) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                List<GrupoUsuarioSB> grupos = Lists.newArrayList(FabGruposCRMCaramelo.CRM_ATENDIMENTO.getRegistro(),
                        FabGruposCRMCaramelo.CRM_ADMIN.getRegistro());

                List<UsuarioCRM> usuarios = new ConsultaDinamicaDeEntidade(UsuarioCRM.class)
                        .addCondicaoManyToOneContemNoIntervalo(CPUsuarioSB.grupo, grupos)
                        .addCondicaoManyToOneDiferenteDeNulo(CPUsuarioCRM.caixapostalprincipal)
                        .addCondicaoPositivo(CPUsuarioSB.ativo)
                        .resultadoRegistros();

                usuarios.forEach(usr -> {
                    try {
                        Thread.sleep(10000);
                    } catch (InterruptedException ex) {
                        Logger.getLogger(ModuloCRMAplicacao.class.getName()).log(Level.SEVERE, null, ex);
                    }

                    new Thread("RecebendoEmails") {
                        @Override
                        public void run() {
                            if (usr.getCaixaPostalPrincipal().isAtivo()) {
                                ModuloCRMEmail.receberEmail(usr);
                            }
                        }

                    }.start();

                });
            }
        };

    }

    @InfoAcaoCRMAplicacao(acao = FabAcaoCrmAplicacao.ACOES_PROGRAMADAS_CTR_ALTERAR_TODOS_RELACIONAMENTOS_POR_INERCIA)
    public synchronized static ItfRespostaAcaoDoSistema relacionamentoPorInerciaTodos() {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(ProspectoRepositorio.class
        ), null) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                ProspectoRepositorio.getUltimasAlteracoesProspectos().stream().forEach(up
                        -> {
                    alteracaoDeRelacionamentoPorInercia(up);
                });
            }
        };

    }

    @InfoAcaoCRMAplicacao(acao = FabAcaoCrmAplicacao.ACOES_PROGRAMADAS_CTR_ALTERAR_RELACIONAMENTO_POR_INERCIA)
    public synchronized static ItfRespostaAcaoDoSistema alteracaoDeRelacionamentoPorInercia(HistoricoRelacionamento pHistorico
    ) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pHistorico), pHistorico) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                HistoricoRelacionamento historicoAtualizado = loadEntidade(pHistorico);
                {
                    if (historicoAtualizado.getNovoRelacionamento() != null) {
                        int horasAceitaveis = historicoAtualizado.getNovoRelacionamento().getTempoAcaoInerciaRelacionamento() + historicoAtualizado.getNovoRelacionamento().getTempoAceitavelResolucao();
                        if (horasAceitaveis > 0) {
                            Date dataAceitavel = UtilCRCDataHora.incrementaHoras(historicoAtualizado.getDataHora(), horasAceitaveis);

                            TipoRelacionamento relacionamentoGerado;
                            if (historicoAtualizado.getAtividadeReferencia().getRelacionamentoGerado() != null) {
                                relacionamentoGerado = historicoAtualizado.getAtividadeReferencia().getRelacionamentoGerado();
                            } else {
                                relacionamentoGerado = historicoAtualizado.getNovoRelacionamento();
                            }

                            if (relacionamentoGerado != null && relacionamentoGerado.getRelacionamentoPeranteInercia() != null) {

                                if (dataAceitavel.getTime() >= new Date().getTime()) {

                                    Pessoa prosp = loadEntidade(historicoAtualizado.getAtividadeReferencia().getProspectoEmpresa());
                                    try {
                                        prosp.alterarRelacionamento(historicoAtualizado.getAtividadeReferencia().getRelacionamentoGerado().getRelacionamentoPeranteInercia());
                                    } catch (ErroValidacao ex) {
                                        SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro alterando status automátcamente " + ex.getMensagemAoUsuario(), ex);
                                    }
                                    if (atualizarEntidade(prosp) == null) {
                                        throw new ErroRegraDeNegocio("Erro alterando relacionamento devido a inercia");
                                    }
                                } else {
                                    UtilSBAgendadorTarefas.agendarTarefa(FabAcaoCrmAplicacao.ACOES_PROGRAMADAS_CTR_ALTERAR_RELACIONAMENTO_POR_INERCIA,
                                            dataAceitavel, historicoAtualizado);
                                }
                            }

                        }
                    }
                }
            }
        }.getResposta();

    }

    @InfoAcaoCRMAplicacao(acao = FabAcaoCrmAplicacao.ACOES_PROGRAMADAS_CTR_ENVIAR_EMAIL_PROGRAMADO)
    public synchronized static ItfRespostaAcaoDoSistema enviarEmailProgramado(EnvioEmail pEmail
    ) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(EnvioEmail.class
        ), pEmail) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                if (pEmail.getDataHoraAgendamentoDisparo().getTime() <= new Date().getTime() + 1000) {
                    if (!ModuloCRMAtendimentoEmail.email_enviar(pEmail).isSucesso()) {

                        String mensagem = "Houve uma falha enviando um e-mail agendado, o envio foi reagendado para "
                                + UtilCRCDataHora.getDataSTRFormatoUsuario(pEmail.getDataHoraInsercao());
                        ComoDialogo dialogo = SBCore.getServicoComunicacao().gerarComunicacaoSistema_Usuario(FabTipoComunicacao.NOTIFICAR,
                                (ComoUsuario) pEmail.getUsuarioCriou(), mensagem
                        );

                        try {
                            SBCore.getServicoComunicacao().dispararComunicacao(dialogo, ERPTipoCanalComunicacao.INTRANET_MENU);
                        } catch (ErroAcessandoCanalComunicacao ex) {

                        }
                        UtilSBAgendadorTarefas.agendarTarefa(FabAcaoCrmAplicacao.ACOES_PROGRAMADAS_CTR_ENVIAR_EMAIL_PROGRAMADO,
                                UtilCRCDataHora.incrementaHoras(pEmail.getDataHoraAgendamentoDisparo(), 1), pEmail);
                    }
                }

            }

        };

    }

    @InfoAcaoCRMAplicacao(acao = FabAcaoCrmAplicacao.ACOES_PROGRAMADAS_CTR_INICIALIZAR_TAREFAS_AGENDADAS)
    public synchronized static ItfRespostaAcaoDoSistema inicializarTarefasAgendadas() {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(UsuarioSistemaRoot.class
        ), null) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                boolean processook = true;
                try {
                    //agendamento envio de e-mail
                } catch (Throwable t) {
                    SBCore.RelatarErro(FabErro.PARA_TUDO, "Falha inicializando agendamento de e-mails", t);
                    processook = false;
                }
                try {
                    //agendamento inercia de relacionamento
                } catch (Throwable t) {
                    SBCore.RelatarErro(FabErro.PARA_TUDO, "Falha inicializando agendamento de e-mails", t);
                    processook = false;
                }
                if (!processook) {
                    throw new ErroRegraDeNegocio("Houveram falhas ao agendar tarefas agendadas, verifique o log");
                }
            }

        };

    }

    @InfoAcaoCRMAplicacao(acao = FabAcaoCrmAplicacao.ATIVIDADE_AUTONOMA_CRM_CTR_ALTERAR_RELACIONAMENTO)
    public static ItfRespostaAcaoDoSistema atividadeAlterarRElacionamentoPessoa(AtividadeCRM pAtividade) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(AtividadeCRM.class), pAtividade) {
            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais(); //To change body of generated methods, choose Tools | Templates.
                if (isSucesso()) {
                    atividadeAlteracaoRelacionamentoAcoesAutonomas(pAtividade);
                }
            }

            @Override
            public void regraDeNegocio() {
                AtividadeCRM atividadeAtualizada = loadEntidade(pAtividade);
                TipoRelacionamento novoRelacionamento = (TipoRelacionamento) atividadeAtualizada.getCampoInstanciadoByNomeOuAnotacao(CPAtividadeCRM.relacionamentogerado).getValor();
                novoRelacionamento = loadEntidade(novoRelacionamento);

                if (novoRelacionamento != null) {

                    final Pessoa prospectoLoaded = atividadeAtualizada.getProspectoEmpresa();
                    if (atividadeAtualizada.getRelacionamentoGerado().getPeso() > prospectoLoaded.getRelacionamento().getPeso()) {
                        //        addAviso("Parabéns, " + prospectoLoaded.getNome() + " possui um novo relacionamento conosco: " + atividadeAtualizada.getRelacionamentoGerado().getNome());
                    }
                    if (atividadeAtualizada.getRelacionamentoGerado().getPeso() < prospectoLoaded.getRelacionamento().getPeso()) {
                        //       addAviso("Poxa vida, o novo relacionamento de " + prospectoLoaded.getNome() + " foi redefinido para" + atividadeAtualizada.getRelacionamentoGerado().getNome());
                    }
                    if (atividadeAtualizada.getRelacionamentoGerado().getPeso() == prospectoLoaded.getRelacionamento().getPeso()) {
                        //       addAviso("O novo relacionamento de " + prospectoLoaded.getNome() + " foi redefinido para" + atividadeAtualizada.getRelacionamentoGerado().getNome());

                    }
                    try {
                        prospectoLoaded.getCPinst("relacionamento").setValorSeValido(novoRelacionamento);
                        prospectoLoaded.getHistoricoRelacionamento().get(prospectoLoaded.getHistoricoRelacionamento().size() - 1).setAtividadeReferencia(atividadeAtualizada);
                    } catch (ErroValidacao ex) {
                        addErro("Erro alterando relacionamento: " + ex.getMensagemAoUsuario());
                    }
                    Pessoa prospectoAtualizado = UtilSBPersistencia.mergeRegistro(prospectoLoaded, getEMResposta());

                    setRetorno(prospectoAtualizado);

                }
            }

        }.getResposta();

    }

    @InfoAcaoCRMAplicacao(acao = FabAcaoCrmAplicacao.ATIVIDADE_AUTONOMA_CRM_CTR_ALTERACAO_RELACIONAMENTO_ACOES_AUTOMATICAS)
    public static ItfRespostaAcaoDoSistema atividadeAlteracaoRelacionamentoAcoesAutonomas(AtividadeCRM pAtividade) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pAtividade), pAtividade) {
            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais(); //To change body of generated methods, choose Tools | Templates.

            }

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                AtividadeCRM atividadeAtualizada = loadEntidade(pAtividade);
                TipoRelacionamento novoRelacionamento = (TipoRelacionamento) atividadeAtualizada.getCampoInstanciadoByNomeOuAnotacao(CPAtividadeCRM.relacionamentogerado).getValor();
                novoRelacionamento = loadEntidade(novoRelacionamento);
                final Pessoa prospectoLoaded = atividadeAtualizada.getProspectoEmpresa();
                if (!novoRelacionamento.getUsuariosResponsaveis().isEmpty()) {

                    if (novoRelacionamento.isResponsabilidadeexclusiva()) {
                        prospectoLoaded.getUsuariosResponsaveis().clear();
                    }

                    for (UsuarioCRM usuario : novoRelacionamento.getUsuariosResponsaveis()) {
                        if (!prospectoLoaded.getUsuariosResponsaveis().contains(usuario)) {
                            prospectoLoaded.getUsuariosResponsaveis().add(usuario);
                        }
                    }
                }
                setRetorno(atualizarEntidade(prospectoLoaded, false));
            }

        }.getResposta();

    }

    @InfoAcaoCRMAtendimento(acao = FabAcaoCRMAtendimento.EXECUCAO_ATIVIDADE_CTR_CRIAR_CHAT_BOT)
    public static ItfRespostaAcaoDoSistema atividadeCriarChatBot(AtividadeCRM pAtividade) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pAtividade), pAtividade) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {

                AtividadeCRM atividade = loadEntidade(pAtividade);

                if (atividade.getId() != null && atividade.getId() > 0
                        && atividade.getTipoAtividade().getTipoChatBot() != null) {
                    // um convite por pessoa e tipo: reaproveita o já emitido
                    ConvitePesquisa convite = ServicoConvitePesquisa.getConvite(atividade, getEMResposta());
                    convite = atualizarEntidade(convite);
                    atividade.setChatBot(convite);
                    atualizarEntidade(atividade);
                    setRetorno(convite);
                }
            }

        }.getResposta();

    }

    @InfoAcaoCRMAtendimento(acao = FabAcaoCRMAtendimento.EXECUCAO_ATIVIDADE_CTR_ENVIARWHATSAPP)
    public static ItfRespostaAcaoDoSistema atividadeEnviarMensagemWhatsapp(AtividadeCRM pAtividade) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pAtividade), pAtividade) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {

                AtividadeCRM atividade = loadEntidade(pAtividade);
                List<ContatoProspecto> contatos = new ArrayList<>();
                MensagemMktWhatsapp novaMensagem = new MensagemMktWhatsapp();
                ContatoProspecto contatoPrincipal = atividade.getProspectoEmpresa().getContatoPrincipal();
                if (contatoPrincipal.isPossuiTelefone()) {
                    String telefone = UtilCRCStringTelefone.gerarCeluarWhatasapp(contatoPrincipal.getCelular());
                    if (telefone == null) {
                        throw new ErroRegraDeNegocio("Telefone não ");
                    }
                    try {
                        novaMensagem.prepararNovoObjeto(contatoPrincipal);
                        novaMensagem.setTipo(atividade.getTipoAtividade().getTipoMensagemWtzap());
                        novaMensagem.setAtividade(atividade);

                        ItfRespostaAcaoDoSistema envioMEnsagem = ModuloCRMAtendimento.contatoProspectoEnviarWhatsAppMtk(novaMensagem).dispararMensagens();

                        if (!envioMEnsagem.isSucesso()) {
                            throw new ErroRegraDeNegocio("Falha envian do mensagem");
                        }
                        novaMensagem = (MensagemMktWhatsapp) envioMEnsagem.getRetorno();
                        setRetorno(novaMensagem);
                    } catch (ErroPreparandoObjeto ex) {
                        Logger.getLogger(ModuloCRMAplicacao.class.getName()).log(Level.SEVERE, null, ex);
                    }

                }
            }

        }.getResposta();

    }

    @InfoAcaoCRMAplicacao(acao = FabAcaoCrmAplicacao.ATIVIDADE_AUTONOMA_CRM_CTR_CONCLUSAO_ACOES_AUTOMATICAS)
    public static ItfRespostaAcaoDoSistema atividadeAcoesAtomaticasPosConclusao(AtividadeCRM pAtividadeOriginal) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(AtividadeCRM.class), pAtividadeOriginal) {

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                AtividadeCRM atividadeAtualizada = loadEntidade(pAtividadeOriginal);
                atividadeAtualizada.setDadosRevisados(true);

                if (!atividadeAtualizada.getStatusAtividade().equals(FabStatusAtividade.CONCLUIDA_COM_SUCESSSO.getRegistro())) {
                    throw new ErroRegraDeNegocio("a Atividade não foi concluída");
                }

                if (atividadeAtualizada.getTipoAtividade().getAtividadeAgendada() != null) {
                    ItfRespostaAcaoDoSistema resposta = atividadeConclusaoAgendarNova(atividadeAtualizada);
                    if (!resposta.isSucesso()) {
                        resposta.dispararMensagens();
                    }
                }
                //  if (atividadeAtualizada.getTipoAtividade().getEmailTransacionalMkt() != null) {
                //      ItfRespostaAcaoDoSistema respostaEmailtransacional = atividadeConcluisaoEmailMktTransacional(atividadeAtualizada);
                //      if (!respostaEmailtransacional.isSucesso()) {
                //          respostaEmailtransacional.dispararMensagens();
                //      }
                //   }
                if (!atividadeAtualizada.getTipoAtividade().getTagsAtendimentoAdicionadas().isEmpty()
                        || !atividadeAtualizada.getTipoAtividade().getTagsAtendimentoRemovidas().isEmpty()) {

                    ItfRespostaAcaoDoSistema respostaAlterarTags = atividadeConclusaoAcaoAtomaticaAlterarTags(atividadeAtualizada);
                    if (!respostaAlterarTags.isSucesso()) {
                        respostaAlterarTags.dispararMensagens();
                    }
                }

                if (atividadeAtualizada.getTipoAtividade().getTipoChatBot() != null) {
                    ItfRespostaAcaoDoSistema respostaConvite = atividadeCriarChatBot(atividadeAtualizada);
                    if (respostaConvite.isSucesso()) {
                        // esta instância foi carregada antes do convite e é gravada
                        // no fim da ação: sem isto, o vínculo voltaria a ser nulo
                        // (getReference: uma consulta aqui gravaria a atividade antes da hora e
                        // travaria o registro para o envio do WhatsApp, em outra transação)
                        atividadeAtualizada.setChatBot(getEMResposta().getReference(ConvitePesquisa.class,
                                ((ConvitePesquisa) respostaConvite.getRetorno()).getId()));
                    } else {
                        respostaConvite.dispararMensagens();
                    }
                }

                if (atividadeAtualizada.getTipoAtividade().getTipoMensagemWtzap() != null) {
                    ItfRespostaAcaoDoSistema respostaenvioMensagemWtzap = ModuloCRMAplicacao.atividadeEnviarMensagemWhatsapp(atividadeAtualizada);
                    if (!respostaenvioMensagemWtzap.isSucesso()) {
                        respostaenvioMensagemWtzap.dispararMensagens();
                    }
                }

            }
        }.getResposta();

    }

    @InfoAcaoCRMAplicacao(acao = FabAcaoCrmAplicacao.ATIVIDADE_AUTONOMA_CRM_CTR_CONCLUSAO_AGENDAR_NOVA_ATIVIDADE)
    public static ItfRespostaAcaoDoSistema atividadeConclusaoAgendarNova(AtividadeCRM pAtividade) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pAtividade), pAtividade) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {

                AtividadeCRM atividadeAtualizada = UtilSBPersistencia.loadEntidade(pAtividade, getEMResposta());
                TipoAtividadeCRM tipoAtividade = atividadeAtualizada.getTipoAtividade();
                TipoAtividadeCRM novoTipoAtividade = tipoAtividade.getAtividadeAgendada();
                AtividadeCRM novaAtividade = new AtividadeCRM();
                novaAtividade.prepararNovoObjeto(novoTipoAtividade, atividadeAtualizada.getProspectoEmpresa());
                novaAtividade.setStatusAtividade(FabStatusAtividade.AGENDADO.getRegistro());
                int diasAgendamento = tipoAtividade.getDiasAgendarNovaAtividade();
                if (diasAgendamento == 0) {
                    diasAgendamento = 1;
                }
                novaAtividade.setDataHoraPrevisaoExecucao(UtilCRCDataHora.incrementaDias(atividadeAtualizada.getDataHoraRealizacao(), diasAgendamento));
                novaAtividade.setAnotacoes(pAtividade.getAnotacoes());
                novaAtividade.setAnotacoes("Atividade Agendada dia " + UtilCRCDataHora.getDataSTRFormatoUsuario(new Date())
                        + " devido a conclusão de  " + atividadeAtualizada.getTipoAtividade().getNomeAtividade());

                setRetorno(atualizarEntidade(novaAtividade, false));

                addAlerta("Nova Atividade : " + novaAtividade.getTipoAtividade().getNome() + ", agendada para " + UtilCRCDataHora.converteDataEmStringFormatada(novaAtividade.getDataHoraPrevisaoExecucao()));

            }

        }.getResposta();
    }

    @InfoAcaoCRMAplicacao(acao = FabAcaoCrmAplicacao.ATIVIDADE_AUTONOMA_CRM_CTR_CONCLUSAO_ALTERAR_TAGS)
    public static ItfRespostaAcaoDoSistema atividadeConclusaoAcaoAtomaticaAlterarTags(AtividadeCRM pAtividade) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pAtividade), pAtividade) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {

                AtividadeCRM atividadeAtualizada = UtilSBPersistencia.loadEntidade(pAtividade, getEMResposta());
                final Pessoa prospectoLoaded = atividadeAtualizada.getProspectoEmpresa();
                atividadeAtualizada.getTipoAtividade().getTagsAtendimentoAdicionadas().forEach(
                        tag -> {
                            if (!prospectoLoaded.getTagsAtendimento().contains(tag)) {
                                prospectoLoaded.getTagsAtendimento().add(tag);
                            }
                        });
                List<TagAtendimento> tagsRemover = new ArrayList<>();
                atividadeAtualizada.getTipoAtividade().getTagsAtendimentoRemovidas().stream()
                        .filter(tag -> prospectoLoaded.getTagsAtendimento().contains(tag)).forEach(tagsRemover::add);
                tagsRemover.forEach(tag -> prospectoLoaded.getTagsAtendimento().remove(tag));
                setRetorno(atualizarEntidade(prospectoLoaded, false));
            }

        }.getResposta();

    }

    @InfoAcaoCRMAplicacao(acao = FabAcaoCrmAplicacao.ATIVIDADE_AUTONOMA_CRM_CTR_CONCLUSAO_DISPARAR_TRANSACIONAL)
    public static ItfRespostaAcaoDoSistema atividadeConcluisaoEmailMktTransacional(AtividadeCRM pAtividade) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pAtividade), pAtividade) {
            @Override
            public void regraDeNegocio() {

                AtividadeCRM atividade = loadEntidade(pAtividade);

            }

        }.getResposta();

    }

    /**
     *
     * listar os formularios dos ultimos 7 dias. /// aqueles formularios que não
     * tenham sido registrados, serão registrados. /// aqueles formulários que
     * não tenham sido processados com sucesso, serão re-processados.
     * <p>
     * //Talvez adicionar um limite maior de results (padrao 50)
     *
     * @return
     */
    @InfoAcaoCRMAplicacao(acao = FabAcaoCrmAplicacao.ACOES_PROGRAMADAS_CTR_TYPEBOT_FORM_SINCRONIZAR_AUTO_EXEC)
    public static ItfRespostaAcaoDoSistema formularioSincronizar() {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(TipoFormulario.class), new TipoFormulario()) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                List<TipoFormulario> formulariosBanco = UtilSBPersistencia.getListaTodos(TipoFormulario.class, getEMResposta());
                System.out.println("Lista de formulario " + formulariosBanco.toString());
                List<String> idsExistentes = formulariosBanco.stream()
                        .map(tf -> tf.getCodigoTypebot())
                        .collect(Collectors.toList());

                ItfRespostaWebServiceSimples resposta = FabApiRestTypebotWorkspace.LISTAR_TODOS_WORKSPACES.getAcao().getResposta();
                if (!resposta.isSucesso()) {
                    if (!resposta.getMensagens().isEmpty()) {
                        throw new ErroRegraDeNegocio(resposta.getMensagens().get(0).getMenssagem());
                    }
                }
                JsonArray workspaces = resposta.getRespostaComoObjetoJson().getJsonArray("workspaces");
                if (!resposta.isSucesso()) {
                    throw new ErroRegraDeNegocio("Falha conectando com typebot, cheque as configurações e o serviço");
                }
                final String prWorkspace = FabConfigModuloTypebot.WORKSPACE.getValorParametroSistema();
                String workspaceId = workspaces.stream()
                        .map(JsonValue::asJsonObject)
                        .filter(obj -> (obj.getString("name")).contains(prWorkspace))
                        .map(obj -> obj.getString("id"))
                        .findFirst()
                        .orElse(null);
                if (workspaceId == null) {
                    throw new ErroRegraDeNegocio("Workspace [" + prWorkspace + "] não encontrada");
                }

                JsonArray typebots = FabApiRestTypebotBots.LISTAR_TODOS_TYPEBOTS.getAcao(workspaceId).getResposta().getRespostaComoObjetoJson().getJsonArray("typebots");

                final List<String> typebotsDoWorkspace = new ArrayList<>();

                typebots.stream()
                        .map(jv -> jv.asJsonObject().getString("id"))
                        .forEach(typebotsDoWorkspace::add);

                for (String typebotId : typebotsDoWorkspace) {
                    TipoFormulario tipoFormulario = null;
                    JsonObject typebotLido = null;
                    if (!idsExistentes.contains(typebotId)) {
                        JsonObject typebotInfo = FabApiRestTypebotBots.OBTER_TYPEBOT_BY_ID.getAcao(typebotId).getResposta().getRespostaComoObjetoJson().getJsonObject("typebot");
                        typebotLido = typebotInfo;
                        if (!typebotInfo.isNull("publicId")) {
                            tipoFormulario = new TipoFormulario();
                            tipoFormulario.setCodigoTypebot(typebotId);
                            tipoFormulario.setIntegrarDados(UtilIntegracaoTypebot.isIntegrarDadosTrue(typebotInfo));
                            tipoFormulario.setUrlPublica(FabConfigModuloTypebot.URL_TYPEBOT_CLIENTE.getValorParametroSistema() + "/" + typebotInfo.getString("publicId"));
                            UtilSBPersistencia.mergeRegistro(tipoFormulario, getEMResposta());
                        } else {
                            System.out.println("ignorando tipo de formulário não publicado");
                        }
                    } else {
                        ConsultaDinamicaDeEntidade conslta = new ConsultaDinamicaDeEntidade(TipoFormulario.class, getEMResposta());
                        conslta.addcondicaoCampoIgualA(CPTipoFormulario.codigotypebot, typebotId);
                        tipoFormulario = conslta.getPrimeiroRegistro();
                        if (false) {
                            // Atualizar url publica?
                            JsonObject typebotInfo = FabApiRestTypebotBots.OBTER_TYPEBOT_BY_ID.getAcao(typebotId).getResposta().getRespostaComoObjetoJson().getJsonObject("typebot");
                            tipoFormulario.setUrlPublica(FabConfigModuloTypebot.URL_TYPEBOT_CLIENTE.getValorParametroSistema() + "/" + typebotInfo.getString("publicId"));
                            UtilSBPersistencia.mergeRegistro(tipoFormulario, getEMResposta());
                        }

                    }
                    // typebot monitorado: garante o webhook de volta para o CRM no fim do fluxo
                    if (tipoFormulario != null && tipoFormulario.isIntegrarDados()) {
                        try {
                            UtilCRMTypebotWebhook.garantirWebhookCRM(typebotId, typebotLido);
                        } catch (Throwable t) {
                            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha adicionando o webhook do CRM no typebot " + typebotId, t);
                        }
                    }

                }

            }
        }.getResposta();

    }

    @InfoAcaoCRMAdmin(acao = FabAcaoCrmAdmin.TIPO_FORMULARIO_TYPEBOT_CTR_PROCESSAR)
    public synchronized static ItfRespostaAcaoDoSistema formularioTypebotProcessar(TipoFormulario pTipo) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(TipoFormulario.class), pTipo) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                TipoFormulario tipoFormulario = loadEntidade(pTipo);
                List<String> respostasJaProcessadas = UtilCRCStringVariaveisEntreCaracteres.extrairVariaveisEntreColchete(tipoFormulario.getUltimas50RespCodigos());
                JsonObject respostasws = FabApiRestIntTypebotResultados.LISTAR_7_DIAS.getAcao(tipoFormulario.getCodigoTypebot(), 100)
                        .getResposta().getRespostaComoObjetoJson();
                JsonArray respostas = respostasws.getJsonArray("results");

                for (JsonValue respostaJV : respostas) {
                    RespostaFormulario respostaForm = null;
                    Map<String, String> dadosDinamicosParaAtualizar = null;
                    try {
                        // antes do filtro de já processadas: a resposta pode ter sido lida incompleta antes
                        ServicoConvitePesquisa.marcarPesquisaRealizada(respostaJV.asJsonObject(), tipoFormulario);
                    } catch (Throwable t) {
                        SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha marcando convite como pesquisa realizada", t);
                    }
                    try {

                        if (respostasJaProcessadas.contains(respostaJV.asJsonObject().getString("id"))) {

                            continue;
                        }
                        boolean respostaNova = !respostaJV.asJsonObject().containsKey("id")
                                || new ConsultaDinamicaDeEntidade(RespostaFormulario.class, getEMResposta())
                                        .addcondicaoCampoIgualA(CPRespostaFormulario.codigoresposta, respostaJV.asJsonObject().getString("id"))
                                        .getPrimeiroRegistro() == null;
                        respostaForm = UtilCRMTypeBot.gerarRespostaByJson(respostaJV.asJsonObject(), tipoFormulario, true);

                        if (respostaForm.getPessoa() == null) {
                            continue;
                        }
                        boolean dadosprocessadosSucesso = true;
                        dadosDinamicosParaAtualizar = UtilCRMTypeBot.parseVariablesWithJakarta(respostaJV.asJsonObject().getJsonArray("variables"));
                        for (String nomeDadoDinamico : dadosDinamicosParaAtualizar.keySet()) {
                            if (nomeDadoDinamico.toLowerCase().contains("dados.")) {
                                try {
                                    String nomeTipoDado = nomeDadoDinamico.substring(6);
                                    TipoDadoCRM tipoDado = (TipoDadoCRM) new ConsultaDinamicaDeEntidade(TipoDadoCRM.class, getEMResposta())
                                            .addcondicaoCampoIgualA(CPTipoDadoCRM.nome, nomeTipoDado)
                                            .getPrimeiroRegistro();

                                    if (tipoDado != null) {
                                        DadoCRM dadoAtualizado = FabDadoCRM.getDadoNovoSeNaoExistir(respostaForm.getPessoa(), tipoDado);
                                        dadoAtualizado.setValorEmpacotado(dadosDinamicosParaAtualizar.get(nomeDadoDinamico));
                                        dadoAtualizado = UtilSBPersistencia.mergeRegistro(dadoAtualizado);
                                        if (dadoAtualizado == null) {
                                            throw new UnsupportedOperationException("Falha atualizando dados");
                                        }
                                    }
                                } catch (Throwable t) {
                                    SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha processando " + nomeDadoDinamico, t);
                                    dadosprocessadosSucesso = false;
                                }

                            }
                        }
                        respostaForm.setDadosProcessadosSucesso(dadosprocessadosSucesso);
                        try {
                            UtilCRMTypeBotSatisfacao.aplicarSatisfacaoDaResposta(respostaJV.asJsonObject(), respostaForm, respostaNova);
                        } catch (Throwable t) {
                            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha aplicando a satisfação da resposta " + respostaForm.getCodigoResposta(), t);
                        }

                        if (respostaForm.getUsuarioResponsavelAtendimento() != null) {
                            if (tipoFormulario.isNotificarAtendente()) {
                                try {
                                    ComoUsuarioChat usuarioAtdChat = UtilCRMChat.gerarUsuarioAtendimento(respostaForm.getPessoa().getUsuarioResponsavel());
                                    if (usuarioAtdChat != null) {
                                        String linkLead = SBCore.getServicoVisualizacao().getEndrRemotoFormulario(FabAcaoCRMAtendimento.PROSPECTO_FRM_OPCOES_DO_PROSPECTO, respostaForm.getPessoa());
                                        String textoNotificacao = "Chegou um novo LEAD:" + respostaForm.getPessoa().getNome() + " acesse os detalhes via: " + linkLead;
                                        ItfErpChatService servicoChat = CarameloCode.getServicoERP(ERPChat.MATRIX_ORG);
                                        servicoChat.enviarDirect(usuarioAtdChat.getCodigoUsuario(), textoNotificacao);
                                    }
                                } catch (Throwable t) {
                                    SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro enviando direct para o vendedor", t);
                                }
                            }

                        }
                        UtilSBPersistencia.mergeRegistro(respostaForm);
                    } catch (ErroValidacao
                            | ErroRegraDeNegocio ex) {
                        if (respostaForm != null && tipoFormulario.isNotificarAtendente() && dadosDinamicosParaAtualizar != null) {
                            if (!respostaForm.isAtendenteNotificado()) {
                                UsuarioCRM usuarioAtend = UtilCRMTypeBot.getUsuarioAtendimento(dadosDinamicosParaAtualizar);
                                ComoUsuarioChat usuarioAtendChat = null;
                                if (usuarioAtend == null) {
                                    continue;
                                }
                                try {
                                    usuarioAtendChat = UtilCRMChat.gerarUsuarioAtendimento(usuarioAtend);
                                } catch (ErroConexaoServicoChat | ErroRegraDeNEgocioChat ex1) {
                                    continue;
                                }
                                if (usuarioAtendChat != null) {
                                    ItfErpChatService servicoChat = CarameloCode.getServicoERP(ERPChat.MATRIX_ORG);
                                    String resultado = dadosDinamicosParaAtualizar.entrySet()
                                            .stream()
                                            .map(e -> e.getKey() + " -> " + e.getValue())
                                            .collect(Collectors.joining(", "));
                                    try {
                                        if (!(servicoChat.enviarDirect(usuarioAtendChat.getCodigoUsuario(),
                                                "Falha registrando resposta de formulário: " + ex.getMessage() + " | com os dados: " + resultado) != null)) {
                                            respostaForm.setAtendenteNotificado(true);
                                            UtilSBPersistencia.mergeRegistro(respostaForm);
                                        }
                                    } catch (ErroConexaoServicoChat ex1) {
                                        SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha enviando notifcação para o ", ex);
                                    }
                                }
                            }

                        }
                        if (respostaJV.asJsonObject().containsKey("id") && respostaJV.asJsonObject().containsKey("formId")) {
                            // Salvar Resposta, marcando flag para não ser mais processada?
                        }

                        continue;
                    } catch (Throwable t) {
                        SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha processando resposta" + UtilCRCJson.getTextoByJsonObjeect(respostasws), t);
                        continue;
                    }

                }
            }
        }.getResposta();

    }

    @InfoAcaoCRMAplicacao(acao = FabAcaoCrmAplicacao.ACOES_PROGRAMADAS_CTR_TYPEBOT_RESPOSTA_SINCRONIZAR_AUTO_EXEC)
    public static ItfRespostaAcaoDoSistema respostasFormularioSincronizar() {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(RespostaFormulario.class
        ), new RespostaFormulario()) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {

                List<TipoFormulario> tipoFormularios = UtilSBPersistencia.getListaTodos(TipoFormulario.class, getEMResposta());

                for (TipoFormulario tipoFormulario : tipoFormularios) {
                    if (tipoFormulario.isIntegrarDados()) {
                        System.out.println(tipoFormulario.getId());
                        formularioTypebotProcessar(tipoFormulario);

                        //        ConsultaDinamicaDeEntidade conulta = new ConsultaDinamicaDeEntidade(RespostaFormulario.class, getEm())
                        //              .addcondicaoCampoIgualA("codigoResposta",);
                    }
                }

            }
        }
                .getResposta();
    }

    /**
     * Aplica uma nova satisfação ao cliente e avisa o atendimento e o
     * responsável comercial dele. Para origens sem usuário logado, como a
     * leitura das respostas do Typebot.
     *
     * @param pPessoa cliente
     * @param pSatisfacao nova satisfação
     * @param pContato contato que declarou (opcional): se tiver usuário de
     * cliente vinculado, a satisfação dele também é atualizada. Sem usuário
     * vinculado, só a empresa é atualizada e nenhuma conta é criada.
     * @return resposta com a pessoa atualizada
     */
    @InfoAcaoCRMAplicacao(acao = FabAcaoCrmAplicacao.ACOES_PROGRAMADAS_CTR_NOTIFICAR_MUDANCA_SATISFACAO_CLIENTE)
    public static ItfRespostaAcaoDoSistema satisfacaoClienteNotificarMudanca(Pessoa pPessoa, SatisfacaoCliente pSatisfacao, ContatoProspecto pContato) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(Pessoa.class), pPessoa) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                if (pPessoa == null || pSatisfacao == null) {
                    throw new ErroRegraDeNegocio("Informe o cliente e a satisfação");
                }
                Pessoa pessoa = loadEntidade(pPessoa);
                SatisfacaoCliente novaSatisfacao = loadEntidade(pSatisfacao);
                if (pessoa.getSatisfacao() != null && pessoa.getSatisfacao().getId().equals(novaSatisfacao.getId())) {
                    throw new ErroRegraDeNegocio("Nenhuma modificação realizada.");
                }
                pessoa.setSatisfacao(novaSatisfacao);
                pessoa = atualizarEntidade(pessoa);

                if (pContato != null) {
                    ContatoProspecto contato = loadEntidade(pContato);
                    //o getter, e não o campo instanciado: o valor lógico do campo cria a conta de cliente
                    UsuarioCrmCliente usuarioCliente = contato.getUsuarioVinculado();
                    if (usuarioCliente != null) {
                        usuarioCliente.setSatisfacao(novaSatisfacao);
                        atualizarEntidade(usuarioCliente);
                    }
                }

                List<ComoUsuario> equipe = ServicoNotificacao.getAtendimentoEComercialDaPessoa(pessoa);
                if (equipe.isEmpty()) {
                    addAviso(pessoa.getNome() + " não tem atendimento nem responsável comercial: a satisfação foi atualizada sem aviso à equipe");
                } else {
                    ServicoNotificacao.notificar(this, FabTipoNotificacao.NOTIFICACAO_EQUIPE_SATISFACAO_CLIENTE_ALTERADA, pessoa, equipe);
                }
                setRetorno(pessoa);
            }
        }.getResposta();
    }

    @InfoAcaoCRMAplicacao(acao = FabAcaoCrmAplicacao.ACOES_PROGRAMADAS_CTR_ATUALIZAR_LEADS_URGENTES_AUTO_EXEC)
    public static ItfRespostaAcaoDoSistema leadsUrgentes() {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(RespostaFormulario.class
        ), new RespostaFormulario()) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {

                List<TipoRelacionamento> tipoFormularios = UtilSBPersistencia.getListaTodos(TipoRelacionamento.class, getEMResposta());

                List<TipoRelacionamento> tipoComPraso = new ArrayList<>();
                tipoFormularios.stream().filter(tp -> tp.getTempoAceitavelResolucao() > 0).forEach(tipoComPraso::add);

                for (TipoRelacionamento tp : tipoComPraso) {
                    List<Pessoa> pessoasDoRelacionamento = new ConsultaDinamicaDeEntidade(Pessoa.class, getEMResposta()).addCondicaoManyToOneIgualA(CPPessoa.relacionamento, tp).gerarResultados();
                    for (Pessoa pessoa : pessoasDoRelacionamento) {
                        boolean valorBanco = pessoa.isPossuiDemandaUrgencia();
                        boolean valorProcessado = pessoa.getCPinst(CPPessoa.possuidemandaurgencia).getValorComoBoolean();
                        if (valorBanco != valorProcessado) {
                            UtilSBPersistencia.mergeRegistro(pessoa);
                        }
                    }
                }

            }
        }
                .getResposta();
    }

    @InfoAcaoCRMAplicacao(acao = FabAcaoCrmAplicacao.ATIVIDADE_AUTONOMA_CRM_CTR_SINCRONIZAR_PABX_AUTO_EXEC)
    public synchronized static ItfRespostaAcaoDoSistema sincronizarChamadasPabx() {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(TipoAtvChamadaRecebida.class), new TipoAtvChamadaRecebida()) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                final int DIAS_DECREMENTADOS = 2;
                Date dataInicial = UtilCRCDataHora.decrementarDias(new Date(), DIAS_DECREMENTADOS);
                Date dataFinal = new Date();
                SimpleDateFormat sdf = new SimpleDateFormat(DATA_HORA_AMERICANO.getSimpleDateFormatStr());

                String dataInicialFormatada = sdf.format(dataInicial);
                String dataFinalFormatada = sdf.format(dataFinal);

                ItfRespostaWebServiceSimples resp = FabApiAsterix.LIGACOES_LISTAR.getAcao(dataInicialFormatada, dataFinalFormatada).getResposta();

                if (resp == null || !resp.isSucesso()) {
                    if (resp != null) {
                        throw new ErroRegraDeNegocio("Falha comunicando com Serviço de PABX" + resp.getRespostaTexto());
                    } else {
                        throw new ErroRegraDeNegocio("Falha comunicando com Serviço de PABX");
                    }
                }
                JsonObject respostaWs = resp.getRespostaComoObjetoJson();

                JsonArray retorno = null;
                if (respostaWs.getJsonArray("RETORNO") != null) {
                    retorno = respostaWs.getJsonArray("RETORNO");
                } else {

                }

                if (retorno == null || retorno.isEmpty()) {
                    return;
                }
                for (JsonValue r : retorno) {
                    if (r.asJsonObject().getString("clid") == null || r.asJsonObject().getString("clid").isEmpty()) {
                        continue;
                    }
                    ResultadoLigacao resultadoLigacao = UtilCRMPabx.interpretar(r.asJsonObject().getString("clid"));
                    String numeroEmpresa;
                    String numeroCliente;
                    String numeroExternoDDDFormatado = resultadoLigacao.getNumeroExterno().replaceFirst("^0", "");
                    String numeroDesticoDDDFormatado = r.asJsonObject().getString("dst").replaceFirst("^0", "");

                    if (resultadoLigacao.getRamal() != null) {
                        numeroEmpresa = UtilCRCStringTelefone.gerarNumeroTelefoneInternacional(numeroExternoDDDFormatado);
                        numeroCliente = UtilCRCStringTelefone.gerarNumeroTelefoneInternacional(numeroDesticoDDDFormatado);
                    } else {
                        numeroCliente = UtilCRCStringTelefone.gerarNumeroTelefoneInternacional(numeroExternoDDDFormatado);
                        numeroEmpresa = UtilCRCStringTelefone.gerarNumeroTelefoneInternacional(numeroDesticoDDDFormatado);
                    }
                    if (resultadoLigacao.getTipo() == TipoChamada.DESCONHECIDA) {
                        continue;
                    }

                    //SALVAR AUDIO SO SE SALVAR A ATIVIDADE, FAZER ALGO COM A TRANSACAO SE UM N FOR SALVO OUTRO N FOR
                    //CRIAR UMA CONTROLLER DE ATIVIDADEVOIP
                    //SE DER ERRO MESMO ASSIM CONTINUAR, TALVEZ FORA DO FOR
                    String dataInicialJson = r.asJsonObject().getString("calldate");
                    String audioId = r.asJsonObject().getString("uniqueid");
                    try {
                        processarLigacaoPorStatus(resultadoLigacao, numeroEmpresa, numeroCliente, dataInicialJson, audioId);
                    } catch (ErroPreparandoObjeto e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            private void processarLigacaoPorStatus(ResultadoLigacao pResultadoLigacao, String pNumeroEmpresa, String pNumeroCliente, String pDataInicialJson, String pAudioId) throws ErroRegraDeNegocio, ErroPreparandoObjeto {

                SimpleDateFormat sdf = new SimpleDateFormat(DATA_HORA_AMERICANO.getSimpleDateFormatStr());
                if (pNumeroEmpresa == null) {
                    return;
                }
                Telefone telefone = new ConsultaDinamicaDeEntidade(Telefone.class, getEm()).addcondicaoCampoIgualA(CPTelefone.telefone, pNumeroEmpresa).getPrimeiroRegistro();
                if (telefone == null) {
                    return;
                }
                if (pNumeroCliente == null) {
                    return;
                }
                ContatoProspecto contatoProspecto = new ConsultaDinamicaDeEntidade(ContatoProspecto.class, getEm()).addcondicaoCampoIgualA(CPContatoProspecto.celularformatointernacional, pNumeroCliente).getPrimeiroRegistro();
                if (contatoProspecto == null) {
                    return;
                }

                AtividadeCRM atividadeCRM;
                if (pResultadoLigacao.getTipo() == TipoChamada.RECEBIDA) {
                    atividadeCRM = new AtividadeCrmLigacaoRecebida();
                    atividadeCRM.prepararNovoObjeto(contatoProspecto.getProspecto(), telefone.getTipoChamadaRecebida());
                } else if (pResultadoLigacao.getTipo() == TipoChamada.REALIZADA) {
                    atividadeCRM = new AtividadeCrmLigacaoRealizada();
//                    ((ComoAtividadeVoip) atividadeCRM).prepararNovoObjeto(contatoProspecto.getProspecto(), telefone.getTipoChamadaRealizada());
                    atividadeCRM.prepararNovoObjeto(contatoProspecto.getProspecto(), telefone.getTipoChamadaRealizada());
                } else {
                    return;
                }
//                AudioVoip audio = new ConsultaDinamicaDeEntidade(AudioVoip.class, getEm()).addcondicaoCampoIgualA(CPAudioVoip.uniqueid, pAudioId).getPrimeiroRegistro();
//                if(audio == null) {
                //TODO : BAIXAR O AUDIO DPS DA REQUEST
                // JsonObject respostaWs = FabApiAsterix.LIGACOES_BAIXAR_AUDIO.getAcao(pAudioId).getResposta().getRespostaComoObjetoJson();
//                    audio = new AudioVoip();
//                    audio.setUniqueId(pAudioId); //todo setArquivo()
//                    audio = atualizarEntidade(audio);
//
//                }
//                ((ComoAtividadeVoip) atividadeCRM).setAudioVoip(audio);

                try {
                    Date dataConvertida = sdf.parse(pDataInicialJson);
                    atividadeCRM.setDataHoraInicioAtividade(dataConvertida);
                } catch (ParseException e) {
                    throw new RuntimeException("Erro ao converter data", e);
                }

                atualizarEntidade(atividadeCRM, false);
            }
        };
    }

    /**
     * Roda no primeiro dia de cada mês e importa da BrasilAPI os feriados
     * nacionais do ano atual e do seguinte. O ano que já tem feriado com
     * origem API na tabela é pulado, então na prática a API é chamada uma vez
     * por ano. A regra fica no UtilImportacaoFeriados do SbErpAgenda.
     */
    @InfoAcaoCRMAplicacao(acao = FabAcaoCrmAplicacao.ACOES_PROGRAMADAS_CTR_FERIADOS_IMPORTAR_AUTO_EXEC)
    public synchronized static ItfRespostaAcaoDoSistema feriadosImportarAutoExec() {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(Feriado.class), new Feriado()) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                List<Feriado> existentes = new ArrayList<>();
                List<Feriado> doBanco = UtilSBPersistencia.getListaTodos(Feriado.class, getEMResposta());
                if (doBanco != null) {
                    existentes.addAll(doBanco);
                }
                List<String> avisos = new ArrayList<>();
                UtilImportacaoFeriados.importarNacionais(existentes, novo -> atualizarEntidade(novo), avisos);
                for (String aviso : avisos) {
                    addAviso(aviso);
                }
            }

            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();
                MapaFeriados.recarregar();
            }
        }.getResposta();
    }
}
