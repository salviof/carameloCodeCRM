/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmCliente;

import br.org.coletivoJava.fw.api.erp.chat.ERPChat;
import br.org.coletivoJava.fw.api.erp.chat.ErroConexaoServicoChat;
import br.org.coletivoJava.fw.api.erp.chat.ErroRegraDeNEgocioChat;
import br.org.coletivoJava.fw.api.erp.chat.model.ComoChatSalaBean;
import br.org.coletivoJava.fw.api.erp.chat.model.ComoUsuarioChat;
import br.org.coletivoJava.integracoes.amazonSMS.FabIntegracaoSMS;
import com.super_bits.Casa_Nova.Intranet_Marketing_Digital.integracoes.chat.UtilCRMChat;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.arquivos.arquivoCliente.ArquivoCliente;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chamado.ChamadoCliente;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chamado.EventoChamado;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chamado.FabStatusChamado;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chamado.NotificacaoResponsaveisChamado;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chamado.StatusChamado;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.cliente.satisfacao.FabSatisfacaoCliente;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.cliente.satisfacao.SatisfacaoCliente;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.Pessoa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.tipoNotificacao.FabTipoNotificacao;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuario.UsuarioCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuarioCliente.UsuarioCrmCliente;

import com.super_bits.Casa_Nova.Intranet_Marketing_Digital.regras_de_negocio_e_controller.intranetMarketingDigital.controller.ServicoNotificacao;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.acessoAnonimo.FabAcaoAcessoAnonimoIntranet;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.acessoAnonimo.InfoAcaoaAcessoAnonimoCRM;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmAtendimento.FabAcaoCRMAtendimento;
import com.super_bits.modulos.SBAcessosModel.controller.resposta.RespostaComGestaoEMRegraDeNegocioPadrao;
import com.super_bits.modulosSB.Persistencia.dao.ControllerAbstratoSBPersistencia;
import com.super_bits.modulosSB.Persistencia.dao.ErroEmBancoDeDados;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.Persistencia.dao.consultaDinamica.ConsultaDinamicaDeEntidade;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCDataHora;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringTelefone;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringValidador;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.WS.conexaoWebServiceClient.ItfRespostaWebServiceSimples;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.ItfRespostaAcaoDoSistema;
import com.super_bits.modulosSB.SBCore.modulos.TratamentoDeErros.ErroRegraDeNegocio;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;
import br.org.carameloCode.erp.modulo.crm.api.model.pessoa.CPPessoa;
import br.org.carameloCode.erp.modulo.crm.api.model.usuariocrmcliente.CPUsuarioCrmCliente;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.mapeamentoAgenda.MapaHorariosDisponiveis;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.reserva.FabStatusReservaHorario;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.reserva.ReservaHorario;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.reserva.StatusReserva;
import br.org.carameloCode.erp.modulo.crm.api.model.solicitacao.CPSolicitacao;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.agenda.ReservaHorarioCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.solicitacao.FabStatusSolicitacao;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.solicitacao.Solicitacao;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.solicitacao.SolicitacaoArquivoCliente;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.solicitacao.SolicitacaoArquivoEquipe;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.solicitacao.SolicitacaoAtividadeCliente;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.solicitacao.SolicitacaoChamado;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.solicitacao.SolicitacaoConfirmacaoCliente;

import br.org.carameloCode.erp.modulo.notificacao.api.ERPNotificacoes;
import br.org.carameloCode.erp.modulo.notificacao.entidadesJPA.notificacao.NotificacaoSB;
import br.org.carameloCode.erp.modulo.notificacao.entidadesJPA.notificacao.NotificacaoUsrParaUsr;
import br.org.carameloCode.erp.modulo.notificacao.entidadesJPA.tipoNotificacao.TipoNotificacaoUsrComUsr;
import com.super_bits.modulosSB.SBCore.ConfigGeral.CarameloCode;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringGerador;
import com.super_bits.modulosSB.SBCore.modulos.comunicacao.ComoDialogo;
import com.super_bits.modulosSB.SBCore.modulos.comunicacao.FabStatusComunicacao;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoEntidadeSimples;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoUsuario;
import groovy.transform.AutoExternalize;
import org.coletivojava.fw.api.tratamentoErros.ErroPreparandoObjeto;
import org.coletivojava.fw.api.tratamentoErros.FabErro;

/**
 *
 * @author sfurbino
 */
public abstract class ModuloCRMCliente extends ControllerAbstratoSBPersistencia {

    @InfoAcaoaAcessoAnonimoCRM(acao = FabAcaoAcessoAnonimoIntranet.LOGIN_CTR_CLIENTE_CADASTRAR_SENHA_PRIMEIRO_ACESSO)
    public static ItfRespostaAcaoDoSistema cadastrarNovaSenhaUsuario(UsuarioCrmCliente pUsuario) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(UsuarioCrmCliente.class), pUsuario) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                UsuarioCrmCliente usuario = null;
                if (pUsuario.getId() != null && pUsuario.getId() > 0) {
                    usuario = loadEntidade(pUsuario);
                    usuario.setEmail(pUsuario.getEmail());
                    usuario.setTelefone(pUsuario.getTelefone());
                    usuario.setNome(pUsuario.getNome());
                    usuario.setSenha(pUsuario.getSenha());
                } else {
                    usuario = pUsuario;
                }
                if (UtilCRCStringValidador.isNuloOuEmbranco(pUsuario.getSenha())) {
                    throw new ErroRegraDeNegocio("A senha não pode ser nula");
                }
                if (usuario.getSenha().length() < 4) {
                    throw new ErroRegraDeNegocio("A senha precisa ter 4 caracteres");
                }
                if (usuario.getRepresentanteLegal() == null) {
                    throw new ErroRegraDeNegocio("O representante legal não foi cadastrado");
                }
                String chaveSecretaMAtrix = (String) usuario.getCampoInstanciadoByNomeOuAnotacao(CPUsuarioCrmCliente.chavesecretarc).getValor();

                UsuarioCrmCliente usuarioAtualizado = atualizarEntidade(usuario, true);
                usuario.getContatoClienteVinculado().setUsuarioVinculado(usuarioAtualizado);
                atualizarEntidade(usuario.getContatoClienteVinculado(), true);
            }
        }.getResposta();
    }

    @InfoAcaoCRMCliente(acao = FabAcaoCRMCliente.CHAMADO_CTR_SALVAR_MERGE)
    public static ItfRespostaAcaoDoSistema chamadoSalvarMerge(ChamadoCliente pChamado) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(ChamadoCliente.class), pChamado) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                if (pChamado.getStatus() == null) {
                    try {
                        // pChamado.setStatus(FabStatusChamado.RASCUNHO.getRegistro());
                        pChamado.prepararNovoObjeto(CarameloCode.getUsuarioLogado());
                    } catch (ErroPreparandoObjeto ex) {
                        throw new ErroRegraDeNegocio("O status do chamado não pode ser nulo");
                    }
                    throw new ErroRegraDeNegocio("O status do chamado não pode ser nulo");
                }

                if (!pChamado.getStatus().equals(FabStatusChamado.RASCUNHO.getRegistro())) {
                    throw new ErroRegraDeNegocio("O status do chamado não permite alteração");
                }
                if (pChamado.getPessoa() != null) {
                    pChamado.setPessoa(loadEntidade(pChamado.getPessoa()));
                }
                pChamado.setDataHoraCriacao(new Date());
                // Um único merge: com o chamado ainda sem id, dois merges do mesmo objeto
                // gravavam dois rascunhos, e a tela podia reabrir o rascunho desatualizado.
                ChamadoCliente chamadoSalvo = atualizarEntidade(pChamado);
                setProximoFormulario(FabAcaoCRMCliente.CHAMADO_FRM_NOVO.getRegistro().getComoFormulario());
                setRetorno(chamadoSalvo);

            }
        }.getResposta();
    }

    /**
     * O cliente reabre um chamado finalizado.
     *
     * Quando há um atendente anterior (ou o último responsável), o chamado
     * volta direto para EM_ATENDIMENTO com ele; senão volta para
     * AGUARDANDO_ATENDIMENTO. Os atendentes recebem a mesma notificação da
     * abertura de chamado, e a sala Matrix já criada é reaproveitada
     * (gerarSalaChamado localiza a sala pelo alias do chamado e só adiciona os
     * membros), recolocando o atendente responsável removido na finalização.
     */
    @InfoAcaoCRMCliente(acao = FabAcaoCRMCliente.CHAMADO_CTR_RE_ABRIR_CHAMADO)
    public static ItfRespostaAcaoDoSistema chamadoReAbrirChamado(ChamadoCliente pChamado) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(ChamadoCliente.class), pChamado) {

            // Sem inicializador: a regraDeNegocio roda dentro do construtor da superclasse e o valor seria zerado depois.
            private boolean voltouParaAtendente;

            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();
                if (isSucesso() && voltouParaAtendente) {
                    try {
                        // A sala já existe (alias do chamado): apenas readiciona o atendente responsável e os convidados.
                        UtilCRMChat.gerarSalaChamado(pChamado);
                    } catch (ErroConexaoServicoChat | ErroRegraDeNEgocioChat ex) {
                        Logger.getLogger(ModuloCRMCliente.class.getName()).log(Level.SEVERE, "Falha readicionando atendente na sala do chamado " + pChamado.getId(), ex);
                        addAviso("O chamado foi reaberto, mas houve falha ao reativar o canal de conversa com o atendente.");
                    }
                }
            }

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                ChamadoCliente chamado = loadEntidade(pChamado);
                if (chamado.getStatus() == null
                        || !chamado.getStatus().equals(FabStatusChamado.FINALIZADO.getRegistro())) {
                    throw new ErroRegraDeNegocio("Somente chamados finalizados podem ser reabertos");
                }

                UsuarioCRM atendente = chamado.getAtendenteAnterior();
                if (atendente == null || atendente instanceof UsuarioCrmCliente) {
                    atendente = chamado.getAtendenteResponsavel();
                }
                if (atendente instanceof UsuarioCrmCliente) {
                    atendente = null;
                }

                if (atendente != null) {
                    chamado.setAtendenteResponsavel(atendente);
                    chamado.setStatus(FabStatusChamado.EM_ATENDIMENTO.getRegistro());
                    voltouParaAtendente = true;
                } else {
                    chamado.setAtendenteResponsavel(null);
                    chamado.setStatus(FabStatusChamado.AGUARDANDO_ATENDIMENTO.getRegistro());
                }
                ChamadoCliente chamadoReaberto = atualizarEntidade(chamado);

                EventoChamado novoEvento = new EventoChamado();
                novoEvento.setChamado(chamadoReaberto);
                novoEvento.setAgente((UsuarioCRM) SBCore.getUsuarioLogado());
                novoEvento.setDataHora(new Date());
                if (voltouParaAtendente) {
                    novoEvento.setDescricao(SBCore.getUsuarioLogado().getNome() + " reabriu o chamado, retornando para " + atendente.getNome());
                } else {
                    novoEvento.setDescricao(SBCore.getUsuarioLogado().getNome() + " reabriu o chamado");
                }
                atualizarEntidade(novoEvento);

                List<ComoUsuario> atendentesNotificar = new ArrayList<>();
                if (voltouParaAtendente) {
                    atendentesNotificar.add(atendente);
                    atendentesNotificar.addAll(chamadoReaberto.getAtendentesConvidados());
                    atendentesNotificar.addAll(ServicoNotificacao.getEquipeDoChamado(chamadoReaberto));
                } else {
                    atendentesNotificar.addAll(ServicoNotificacao.getResponsaveisAtendimentoDaPessoaDoChamado(chamadoReaberto));
                }
                ServicoNotificacao.notificar(this, FabTipoNotificacao.NOTIFICACAO_RESPONSAVEIS_CHAMADO_ABERTO, chamadoReaberto,
                        atendentesNotificar);

                setRetorno(chamadoReaberto);
                setProximoFormulario(FabAcaoCRMCliente.CHAMADO_FRM_LISTAR.getRegistro().getComoFormulario());
            }
        }.getResposta();
    }

    @InfoAcaoCRMCliente(acao = FabAcaoCRMCliente.CHAMADO_CTR_ABRIR_CHAMADO)
    public static ItfRespostaAcaoDoSistema chamadoAbrirChamado(ChamadoCliente pChamado) {

        // O merge de rascunho recusa chamados fora do status RASCUNHO; um finalizado é reaberto antes dele.
        if (pChamado.getStatus() != null && pChamado.getStatus().equals(FabStatusChamado.FINALIZADO.getRegistro())) {
            return chamadoReAbrirChamado(pChamado);
        }

        ChamadoCliente chamadoAtualizado;
        ItfRespostaAcaoDoSistema resposataChamado = chamadoSalvarMerge(pChamado);
        if (resposataChamado.isSucesso()) {
            chamadoAtualizado = (ChamadoCliente) resposataChamado.getRetorno();
        } else {
            return resposataChamado;
        }

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(UsuarioCrmCliente.class), chamadoAtualizado) {
            private ComoChatSalaBean sala;

            @Override
            public void executarAcoesIniciais() throws ErroEmBancoDeDados {
                super.executarAcoesIniciais();

            }

            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();

                if (isSucesso()) {
                    try {
                        ComoChatSalaBean sala = UtilCRMChat.gerarSalaChamado(chamadoAtualizado);

                    } catch (ErroConexaoServicoChat | ErroRegraDeNEgocioChat ex) {
                        addErro("Falha criando canal de comunicação");
                        EntityManager emCriacaoSala = UtilSBPersistencia.getEntyManagerPadraoNovo();
                        try {
                            ChamadoCliente chamadoReversaoFalhaMatrix = UtilSBPersistencia.loadEntidade(pChamado, emCriacaoSala);
                            chamadoReversaoFalhaMatrix.setStatus(FabStatusChamado.RASCUNHO.getRegistro());

                            UtilSBPersistencia.mergeRegistro(chamadoReversaoFalhaMatrix, emCriacaoSala);
                        } finally {
                            UtilSBPersistencia.fecharEM(emCriacaoSala);
                        }
                    }

                }

                if (!isSucesso()) {
                    if (sala != null) {
                        try {
                            UtilCRMChat.chatService.salaExcluir(sala);
                        } catch (ErroConexaoServicoChat ex) {
                            try {
                                for (ComoUsuarioChat usuario : sala.getUsuarios()) {
                                    try {
                                        UtilCRMChat.chatService.salaRemoverMembro(sala, usuario.getCodigoUsuario());
                                    } catch (ErroConexaoServicoChat ex1) {
                                        Logger.getLogger(ModuloCRMCliente.class.getName()).log(Level.SEVERE, null, ex1);
                                    }
                                }
                                UtilCRMChat.chatService.salaExcluir(sala);
                            } catch (ErroConexaoServicoChat ex1) {
                                Logger.getLogger(ModuloCRMCliente.class.getName()).log(Level.SEVERE, null, ex1);
                            }
                        }
                    }
                }
            }

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                loadEntidade(chamadoAtualizado);
                if (chamadoAtualizado.getStatus().equals(FabStatusChamado.RASCUNHO.getRegistro())) {

                } else {
                    throw new ErroRegraDeNegocio("O status do chamado não permite reabertura");
                }
                if (chamadoAtualizado.getStatus().equals(FabStatusChamado.FINALIZADO.getRegistro())) {

                    return;
                }
                if (chamadoAtualizado.getDescricao().length() < 30) {
                    throw new ErroRegraDeNegocio("Fale mais sobre sua dor ou desejo");
                }
                if (chamadoAtualizado.getPessoa() == null) {
                    UsuarioCrmCliente usuario = (UsuarioCrmCliente) SBCore.getUsuarioLogado();
                    chamadoAtualizado.setPessoa(usuario.getRepresentanteLegal());

                }

                if (chamadoAtualizado.getPessoa() == null) {
                    throw new ErroRegraDeNegocio("Pessoa associada ao contato não encontrada para abertura do chamado");
                }
                chamadoAtualizado.setStatus(FabStatusChamado.AGUARDANDO_ATENDIMENTO.getRegistro());
                pChamado.setDataHoraCriacao(new Date());
                if (chamadoAtualizado.getTipoChamado() == null) {
                    throw new ErroRegraDeNegocio("O tipo de chamado é obrigatorio");
                }

                ChamadoCliente chamadoAberto = atualizarEntidade(chamadoAtualizado, true);
                chamadoAberto.setStatus(FabStatusChamado.AGUARDANDO_ATENDIMENTO.getRegistro());
                setRetorno(chamadoAberto);

                ServicoNotificacao.notificar(this, FabTipoNotificacao.NOTIFICACAO_CLIENTE_PROTOCOLO_DE_CHAMADO, chamadoAberto,
                        ServicoNotificacao.getUsuariosClienteDoChamado(chamadoAberto));
                ServicoNotificacao.notificar(this, FabTipoNotificacao.NOTIFICACAO_RESPONSAVEIS_CHAMADO_ABERTO, chamadoAberto,
                        ServicoNotificacao.getResponsaveisAtendimentoDaPessoaDoChamado(chamadoAberto));

                setProximoFormulario(FabAcaoCRMCliente.DASHBOARD_MB_GESTAO.getRegistro().getComoFormulario());
            }
        }.getResposta();
    }

    @InfoAcaoCRMCliente(acao = FabAcaoCRMCliente.CHAMADO_CTR_FINALIZAR)
    public static ItfRespostaAcaoDoSistema chamadoFinalizar(ChamadoCliente pChamado) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(UsuarioCrmCliente.class), pChamado) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                ChamadoCliente chamado = loadEntidade(pChamado);
                if (pChamado.getStatus().equals(FabStatusChamado.RASCUNHO.getRegistro())
                        || pChamado.getStatus().equals(FabStatusChamado.FINALIZADO.getRegistro())) {
                    throw new ErroRegraDeNegocio("O status do chamado não permite alteração");
                }
                chamado.setStatus(FabStatusChamado.FINALIZADO.getRegistro());
                atualizarEntidade(chamado);
                EventoChamado novoEvento = new EventoChamado();
                novoEvento.setChamado(chamado);
                novoEvento.setAgente((UsuarioCRM) SBCore.getUsuarioLogado());
                novoEvento.setDescricao("Chamado Finalizado");
                atualizarEntidade(novoEvento);
                ServicoNotificacao.notificar(this, FabTipoNotificacao.NOTIFICACAO_RESPONSAVEIS_CHAMADO_FINALIZADO, chamado,
                        ServicoNotificacao.getEquipeDoChamado(chamado));
                setProximoFormulario(FabAcaoCRMCliente.CHAMADO_FRM_LISTAR.getRegistro().getComoFormulario());

            }
        }.getResposta();
    }

    @InfoAcaoCRMCliente(acao = FabAcaoCRMCliente.CHAMADO_CTR_CANCELAR)
    public static ItfRespostaAcaoDoSistema chamadoCancelar(ChamadoCliente pChamado) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(UsuarioCrmCliente.class), pChamado) {
            // sem inicializador: a regraDeNegocio roda dentro do construtor da superclasse
            private List<String> codigosMatrixEquipe;
            private String mensagemEquipe;

            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();
                if (isSucesso() && codigosMatrixEquipe != null) {
                    // Não há tipo de notificação para cancelamento de chamado: segue por mensagem direta
                    for (String codigoMatrix : codigosMatrixEquipe) {
                        try {
                            ERPChat.MATRIX_ORG.getImplementacaoDoContexto().enviarDirect(codigoMatrix, mensagemEquipe);
                        } catch (Throwable t) {
                            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha avisando a equipe sobre o cancelamento do chamado " + pChamado.getId(), t);
                        }
                    }
                }
            }

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                ChamadoCliente chamado = loadEntidade(pChamado);
                if (pChamado.getStatus().equals(FabStatusChamado.FINALIZADO.getRegistro())) {
                    throw new ErroRegraDeNegocio("O status do chamado não permite alteração");
                }
                codigosMatrixEquipe = new ArrayList<>();
                for (UsuarioCRM usuario : ServicoNotificacao.getEquipeDoChamado(chamado)) {
                    codigosMatrixEquipe.add(usuario.getCodigoMatrix());
                }
                mensagemEquipe = SBCore.getUsuarioLogado().getNome() + " CANCELOU o chamado Cod.:" + chamado.getId()
                        + (chamado.getPessoa() == null ? "" : " de " + chamado.getPessoa().getNome())
                        + (chamado.getTipoChamado() == null ? "" : " do tipo " + chamado.getTipoChamado().getNome());
                removerEntidade(chamado);
                setProximoFormulario(FabAcaoCRMCliente.CHAMADO_FRM_LISTAR.getRegistro().getComoFormulario());
            }
        }.getResposta();
    }

    @InfoAcaoCRMCliente(acao = FabAcaoCRMCliente.CHAMADO_CTR_NOTIFICAR_RESONSAVEIS)
    public static ItfRespostaAcaoDoSistema chamadoNotificar(ChamadoCliente pChamado) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(UsuarioCrmCliente.class), pChamado) {
            // sem inicializador: a regraDeNegocio roda dentro do construtor da superclasse
            private String mensagemSala;

            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();
                if (isSucesso() && mensagemSala != null) {
                    try {
                        UtilCRMChat.enviarMensagemAdminSalaChamado(pChamado, mensagemSala);
                    } catch (Throwable t) {
                        SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha registrando a notificação na sala do chamado " + pChamado.getId(), t);
                        addAlerta("A notificação foi registrada, mas não foi possível avisar na sala do chamado");
                    }
                }
            }

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                ChamadoCliente chamado = loadEntidade(pChamado);
                chamado.getCPinst("pessoa").getValor();
                UsuarioCRM solicitante = loadEntidade((UsuarioCRM) SBCore.getUsuarioLogado());

                List<UsuarioCRM> equipe = ServicoNotificacao.getEquipeDoChamado(chamado);
                if (equipe.isEmpty()) {
                    throw new ErroRegraDeNegocio("Nenhum responsável encontrado");
                }

                List<String> notificados = new ArrayList<>();
                for (UsuarioCRM usuario : equipe) {
                    // a entidade deste tipo de notificação é a solicitação, uma por destinatário
                    SolicitacaoChamado solicitacao = atualizarEntidade(getSolicitacaoInteracao(chamado, solicitante, usuario, getEm()));
                    if (ServicoNotificacao.notificar(this, FabTipoNotificacao.NOTIFICACAO_SOLICITACAO_EQUIPE_CHAMADO, solicitacao, usuario) > 0) {
                        notificados.add(usuario.getNome());
                    }
                }
                if (notificados.isEmpty()) {
                    throw new ErroRegraDeNegocio("Não foi possível notificar a equipe do chamado");
                }

                NotificacaoResponsaveisChamado novaNotificacao = new NotificacaoResponsaveisChamado();
                novaNotificacao.setChamado(chamado);
                novaNotificacao.setDataHoraNotificacao(new Date());
                atualizarEntidade(novaNotificacao);

                mensagemSala = solicitante.getNome() + " notificou " + String.join(" e ", notificados)
                        + ", solicitando atenção neste chamado.";
                addAviso("Notificação enviada para " + String.join(" e ", notificados));
            }
        }.getResposta();
    }

    /**
     * Solicitação de interação no chamado. Reaproveita a que ainda estiver
     * aberta, para que notificar de novo não acumule pendências ao atendente.
     */
    private static SolicitacaoChamado getSolicitacaoInteracao(ChamadoCliente pChamado, UsuarioCRM pSolicitante, UsuarioCRM pSolicitado, EntityManager pEm) {
        ConsultaDinamicaDeEntidade consulta = new ConsultaDinamicaDeEntidade(SolicitacaoChamado.class, pEm);
        consulta.addCondicaoManyToOneIgualA("chamado", pChamado);
        consulta.addCondicaoManyToOneIgualA(CPSolicitacao.usuariosolicitante, pSolicitante);
        consulta.addCondicaoManyToOneIgualA(CPSolicitacao.usuariosolicitado, pSolicitado);
        consulta.addCondicaoNegativo(CPSolicitacao.foifinalizada);
        List<SolicitacaoChamado> abertas = consulta.resultadoRegistros();

        SolicitacaoChamado solicitacao;
        if (abertas.isEmpty()) {
            solicitacao = new SolicitacaoChamado();
            solicitacao.setChamado(pChamado);
            solicitacao.setTipoChamado(pChamado.getTipoChamado());
            solicitacao.setPessoa(pChamado.getPessoa());
            solicitacao.setUsuarioSolicitante(pSolicitante);
            solicitacao.setUsuarioSolicitado(pSolicitado);
            solicitacao.setObservacao("O cliente solicita atenção no chamado " + pChamado.getId());
        } else {
            solicitacao = abertas.get(0);
        }
        solicitacao.setDataHoraSolicitacao(new Date());
        solicitacao.setDataHoraDataProgramada(UtilCRCDataHora.incrementaDias(new Date(), 1));
        return solicitacao;
    }

    @InfoAcaoCRMCliente(acao = FabAcaoCRMCliente.DASHBOARD_CTR_SATISFEITO)
    public static ItfRespostaAcaoDoSistema satisfacaoDeclararSatisfeito(UsuarioCrmCliente pUsuario) {
        final SatisfacaoCliente satisfacao = pUsuario.getSatisfacao();
        final Pessoa pessoa = pUsuario.getRepresentanteLegal();
        pessoa.getUsuariosResponsaveis().size();

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(UsuarioCrmCliente.class), pUsuario) {
            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();
                if (isSucesso()) {
                    List<UsuarioCRM> usuariosNTF = new ArrayList<>();
                    if (pessoa.getUsuarioAtendimento() != null) {
                        usuariosNTF.add(pessoa.getUsuarioAtendimento());
                    }
                    if (pessoa.getUsuarioResponsavel() != null) {
                        if (!usuariosNTF.contains(pessoa.getUsuarioResponsavel())) {
                            usuariosNTF.add(pessoa.getUsuarioResponsavel());
                        }

                    }
                    for (UsuarioCRM usr : pessoa.getUsuariosResponsaveis()) {
                        if (!usuariosNTF.contains(usr)) {
                            usuariosNTF.add(usr);
                        }
                    }
                    for (UsuarioCRM usrNtf : usuariosNTF) {
                        try {
                            ERPChat.MATRIX_ORG.getImplementacaoDoContexto().enviarDirect(usrNtf.getCodigoMatrix(), "Parábens! "
                                    + pUsuario.getNome() + " de " + pessoa.getNome() + " alterou o nível de satisfação de  " + satisfacao.getNome() + " para satisfeito"
                            );
                        } catch (Throwable t) {

                        }
                    }
                }
            }

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                UsuarioCrmCliente usuario = loadEntidade(pUsuario);
                if (usuario.getSatisfacao().equals(FabSatisfacaoCliente.SATISFEITO.getRegistro())) {
                    throw new ErroRegraDeNegocio("Nenhuma modificação realizada.");
                }
                usuario.setSatisfacao(FabSatisfacaoCliente.SATISFEITO.getRegistro());
                Pessoa pessoaresponsavel = loadEntidade(usuario.getRepresentanteLegal());
                pessoaresponsavel.setSatisfacao(FabSatisfacaoCliente.SATISFEITO.getRegistro());
                UtilSBPersistencia.mergeRegistro(pessoaresponsavel);
                UsuarioCRM responsavel = (UsuarioCRM) usuario.getRepresentanteLegal().getCampoInstanciadoByNomeOuAnotacao(CPPessoa.usuarioresponsavel).getValor();
                addAviso("Obrigado, nós notificamos " + responsavel.getNome() + " sobre sua satisfação atual, nos informe sobre como podemos te deixar muito satisfeito abrindo chamados em nossa ouvidoria.");
            }
        }.getResposta();
    }

    @InfoAcaoCRMCliente(acao = FabAcaoCRMCliente.DASHBOARD_CTR_MUITO_SATISFEITO)
    public static ItfRespostaAcaoDoSistema satisfacaoDeclararMuitoSatisfeito(UsuarioCrmCliente pUsuario) {
        EntityManager em = UtilSBPersistencia.getEMPadraoNovo();
        UsuarioCrmCliente usuario = UtilSBPersistencia.loadEntidade(pUsuario, em);

        try {
            final SatisfacaoCliente satisfacao = usuario.getSatisfacao();
            final Pessoa pessoa = usuario.getRepresentanteLegal();
            pessoa.getUsuariosResponsaveis().size();
            return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(UsuarioCrmCliente.class), pUsuario) {
                @Override
                public void executarAcoesFinais() throws ErroEmBancoDeDados {
                    super.executarAcoesFinais();
                    if (isSucesso()) {
                        List<UsuarioCRM> usuariosNTF = new ArrayList<>();
                        if (pessoa.getUsuarioAtendimento() != null) {
                            usuariosNTF.add(pessoa.getUsuarioAtendimento());
                        }
                        if (pessoa.getUsuarioResponsavel() != null) {
                            if (!usuariosNTF.contains(pessoa.getUsuarioResponsavel())) {
                                usuariosNTF.add(pessoa.getUsuarioResponsavel());
                            }

                        }
                        for (UsuarioCRM usr : pessoa.getUsuariosResponsaveis()) {
                            if (!usuariosNTF.contains(usr)) {
                                usuariosNTF.add(usr);
                            }
                        }
                        for (UsuarioCRM usrNtf : usuariosNTF) {
                            try {
                                ERPChat.MATRIX_ORG.getImplementacaoDoContexto().enviarDirect(usrNtf.getCodigoMatrix(), "Parábens! "
                                        + pUsuario.getNome() + " de " + pessoa.getNome() + " alterou o nível de satisfação de  " + satisfacao.getNome() + " para MUITO SATISFEITO "
                                );
                            } catch (Throwable t) {

                            }
                        }
                    }
                }

                @Override
                public void regraDeNegocio() throws ErroRegraDeNegocio {
                    UsuarioCrmCliente usuario = loadEntidade(pUsuario);
                    if (usuario.getSatisfacao().equals(FabSatisfacaoCliente.MUITOSATISFEITO.getRegistro())) {
                        throw new ErroRegraDeNegocio("Nenhuma modificação realizada.");
                    }
                    usuario.setSatisfacao(FabSatisfacaoCliente.MUITOSATISFEITO.getRegistro());
                    UtilSBPersistencia.mergeRegistro(usuario, getEm());
                    Pessoa pessoaresponsavel = loadEntidade(usuario.getRepresentanteLegal());
                    pessoaresponsavel.setSatisfacao(FabSatisfacaoCliente.MUITOSATISFEITO.getRegistro());
                    UtilSBPersistencia.mergeRegistro(pessoaresponsavel);
                    UsuarioCRM responsavel = (UsuarioCRM) usuario.getRepresentanteLegal().getCampoInstanciadoByNomeOuAnotacao(CPPessoa.usuarioresponsavel).getValor();
                    addAviso("Obrigado, nós notificamos " + responsavel.getNome() + " sobre sua satisfação atual, você também já está em nossos corações, e na lista de ofertas exclusivas ;)");
                }
            }.getResposta();
        } finally {
            UtilSBPersistencia.fecharEM(em);
        }
    }

    @InfoAcaoCRMCliente(acao = FabAcaoCRMCliente.DASHBOARD_CTR_INSATISFEITO)
    public static ItfRespostaAcaoDoSistema satisfacaoDeclararInsatisfeito(UsuarioCrmCliente pUsuario) {

        final SatisfacaoCliente satisfacao = pUsuario.getSatisfacao();
        final Pessoa pessoa = pUsuario.getRepresentanteLegal();
        pessoa.getUsuariosResponsaveis().size();

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(UsuarioCrmCliente.class), pUsuario) {
            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();
                if (isSucesso()) {
                    List<UsuarioCRM> usuariosNTF = new ArrayList<>();
                    if (pessoa.getUsuarioAtendimento() != null) {
                        usuariosNTF.add(pessoa.getUsuarioAtendimento());
                    }
                    if (pessoa.getUsuarioResponsavel() != null) {
                        if (!usuariosNTF.contains(pessoa.getUsuarioResponsavel())) {
                            usuariosNTF.add(pessoa.getUsuarioResponsavel());
                        }

                    }
                    for (UsuarioCRM usr : pessoa.getUsuariosResponsaveis()) {
                        if (!usuariosNTF.contains(usr)) {
                            usuariosNTF.add(usr);
                        }
                    }
                    for (UsuarioCRM usrNtf : usuariosNTF) {
                        try {
                            ERPChat.MATRIX_ORG.getImplementacaoDoContexto().enviarDirect(usrNtf.getCodigoMatrix(),
                                    pUsuario.getNome() + " de " + pessoa.getNome() + " alterou o nível de satisfação de  " + satisfacao.getNome() + " para Insatisfeito"
                            );
                        } catch (Throwable t) {

                        }
                    }
                }
            }

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                UsuarioCrmCliente usuario = loadEntidade(pUsuario);
                if (usuario.getSatisfacao().equals(FabSatisfacaoCliente.INSATISFEITO.getRegistro())) {
                    throw new ErroRegraDeNegocio("Nenhuma modificação realizada.");
                }

                UsuarioCRM responsavel = (UsuarioCRM) usuario.getRepresentanteLegal().getCampoInstanciadoByNomeOuAnotacao(CPPessoa.usuarioresponsavel).getValor();
                List<StatusChamado> statusDosChamadosAtivos = new ArrayList<>();
                statusDosChamadosAtivos.add(FabStatusChamado.AGUARDANDO_ATENDIMENTO.getRegistro());
                statusDosChamadosAtivos.add(FabStatusChamado.EM_ATENDIMENTO.getRegistro());
                statusDosChamadosAtivos.add(FabStatusChamado.ATRAZADO.getRegistro());
                ConsultaDinamicaDeEntidade consulta = new ConsultaDinamicaDeEntidade(ChamadoCliente.class, getEMResposta());
                consulta.addCondicaoManyToOneContemNoIntervalo("status", statusDosChamadosAtivos);
                long chamadosAbertos = consulta.resultadoSomarQuantidade();
                if (chamadosAbertos > 0) {
                    addAviso("Obrigado, nós notificamos " + responsavel.getNome() + " sobre sua insatisfação. O setor de qualidade acompanhará a solução dos seus problemas.");
                } else {
                    addAviso("Obrigado, nós notificamos " + responsavel.getNome() + " sobre sua insatisfação, "
                            + "não existe nenhum chamado ativo no momento, se fizer sentido você pode criar chamados, clicando em meus chamados");
                }

                usuario.setSatisfacao(FabSatisfacaoCliente.INSATISFEITO.getRegistro());
                Pessoa pessoaresponsavel = loadEntidade(usuario.getRepresentanteLegal());
                pessoaresponsavel.setSatisfacao(FabSatisfacaoCliente.INSATISFEITO.getRegistro());
                UtilSBPersistencia.mergeRegistro(pessoaresponsavel);
                UtilSBPersistencia.mergeRegistro(usuario, getEm());

            }
        }.getResposta();
    }

    @InfoAcaoCRMCliente(acao = FabAcaoCRMCliente.RESERVAS_CTR_RESERVAR)
    public static ItfRespostaAcaoDoSistema reservaHorario(ReservaHorarioCRM pReserva) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pReserva), pReserva) {
            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();
                if (isSucesso()) {
                    MapaHorariosDisponiveis.adicionarReservaAtendente((ReservaHorario) getRetorno());
                    MapaHorariosDisponiveis.loadReservasEDisponibilidadesPersistidos();
                }
            }

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                if (pReserva.getId() != null && pReserva.getId() > 0) {
                    throw new ErroRegraDeNegocio("A reserva já foi registrada");
                }
                pReserva.setStatus(FabStatusReservaHorario.AGENDADO.getRegistro());

                ReservaHorarioCRM reservaAtualizada = atualizarEntidade(pReserva);
                setRetorno(reservaAtualizada);

                ServicoNotificacao.notificar(this, FabTipoNotificacao.NOTIFICAR_CLIENTE_AGENDA_REUNIAO, reservaAtualizada,
                        ServicoNotificacao.getUsuariosClienteDaReserva(reservaAtualizada));
                ServicoNotificacao.notificar(this, FabTipoNotificacao.NOTIFICAR_ATENDENTE_CLIENTE_MARCOU_NA_AGENDA, reservaAtualizada,
                        ServicoNotificacao.getEquipeDaReserva(reservaAtualizada));

                setProximoFormulario(FabAcaoCRMCliente.DASHBOARD_MB_GESTAO.getRegistro().getComoFormulario());
            }

        }.getResposta();

    }

    @InfoAcaoCRMCliente(acao = FabAcaoCRMCliente.RESERVAS_CTR_CONFIRMAR)
    public static ItfRespostaAcaoDoSistema reservaHorarioConfirmar(ReservaHorarioCRM pReserva) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pReserva), pReserva) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                ReservaHorario reserva = loadEntidade(pReserva);
                if (!reserva.getStatus().equals(FabStatusReservaHorario.AGENDADO.getRegistro())) {
                    throw new ErroRegraDeNegocio("O status não é compatível");
                }
                reserva.setStatus((StatusReserva) FabStatusReservaHorario.CONFIRMADO.getRegistro());
                ReservaHorario reservaAtualizada = atualizarEntidade(reserva);
                setRetorno(reservaAtualizada);

                ServicoNotificacao.notificar(this, FabTipoNotificacao.NOTIFICAR_ATENDENTE_CLIENTE_CONFIRMOU_AGENDA, reservaAtualizada,
                        ServicoNotificacao.getEquipeDaReserva(reservaAtualizada));
                setProximoFormulario(FabAcaoCRMCliente.DASHBOARD_MB_GESTAO.getRegistro().getComoFormulario());

            }

        }.getResposta();

    }

    @InfoAcaoCRMCliente(acao = FabAcaoCRMCliente.RESERVAS_CTR_CANCELAR)
    public static ItfRespostaAcaoDoSistema reservaHorarioCancelar(ReservaHorarioCRM pReserva) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pReserva), pReserva) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {

                ReservaHorario reserva = loadEntidade(pReserva);

                if (reserva.getStatus().equals(FabStatusReservaHorario.REALIZADO.getRegistro())) {
                    throw new ErroRegraDeNegocio("O status não é compatível");
                }
                if (reserva.getStatus().equals(FabStatusReservaHorario.CONFIRMADO.getRegistro())) {
                    addAlerta("Esta reserva já foi confirmada, por favor clique em cancelar novamente, para confirmar sua ação.");
                    reserva.setStatus((StatusReserva) FabStatusReservaHorario.AGENDADO.getRegistro());
                } else {
                    setRetorno(reserva);
                    ServicoNotificacao.notificarAntesDeRemover(this, FabTipoNotificacao.NOTIFICAR_ATENDENTE_CLIENTE_CANCELOU, reserva,
                            ServicoNotificacao.getEquipeDaReserva(reserva));
                    removerEntidade(reserva);
                    setProximoFormulario(FabAcaoCRMCliente.DASHBOARD_MB_GESTAO.getRegistro().getComoFormulario());

                }

            }
        }.getResposta();

    }

    @InfoAcaoCRMCliente(acao = FabAcaoCRMCliente.SOLICITACAO_CTR_ABRIR_FORMULARIO_RESOLUCAO)
    public static ItfRespostaAcaoDoSistema solicitacaoAbrir(Solicitacao pSolicitacao) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pSolicitacao), pSolicitacao) {

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                Solicitacao solicitacao = loadEntidade(pSolicitacao);
                if (solicitacao instanceof SolicitacaoArquivoCliente) {
                    setUrlDestinoSucesso(CarameloCode.getServicoVisualizacao().getEndrRemotoFormulario(FabAcaoCRMCliente.SOLICITACAO_FRM_ENVIAR_ARQUIVO, solicitacao).replaceAll("crm.", "atendimento."));
                }
                if (solicitacao instanceof SolicitacaoAtividadeCliente) {
                    setUrlDestinoSucesso(CarameloCode.getServicoVisualizacao().getEndrRemotoFormulario(FabAcaoCRMCliente.SOLICITACAO_FRM_ACEITE, solicitacao).replaceAll("crm.", "atendimento."));
                }
                if (solicitacao instanceof SolicitacaoConfirmacaoCliente) {
                    setUrlDestinoSucesso(CarameloCode.getServicoVisualizacao().getEndrRemotoFormulario(FabAcaoCRMCliente.SOLICITACAO_FRM_ACEITE, solicitacao).replaceAll("crm.", "atendimento."));
                }
            }

        }.getResposta();

    }

    @InfoAcaoCRMCliente(acao = FabAcaoCRMCliente.SOLICITACAO_CTR_RESPONDER_ACEITE)
    public static ItfRespostaAcaoDoSistema solicitacaoResponder(SolicitacaoConfirmacaoCliente pSOlicitacao) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pSOlicitacao), pSOlicitacao) {
            ComoDialogo dialogo;

            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();
                if (isSucesso()) {
                    if (dialogo != null) {
                        CarameloCode.getServicoComunicacao().getArmazenamento().removerDialogoAtivo(dialogo.getCodigoSelo());
                    }
                }
            }

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {

                if (pSOlicitacao.getTipoRespostaSelecionada() == null) {
                    throw new ErroRegraDeNegocio("o tipo de resposta é obrigatório");
                }

                pSOlicitacao.setFoiFinalizada(true);
                pSOlicitacao.setFoiAtendida(true);
                pSOlicitacao.setStatus(FabStatusSolicitacao.FINALIZADO.getRegistro());
                SolicitacaoConfirmacaoCliente solicitacao = atualizarEntidade(pSOlicitacao);

                ServicoNotificacao.notificarObrigatorio(this, FabTipoNotificacao.NOTIFICAR_SOLICITACAO_CONFIRMADA_CLIENTE, solicitacao,
                        CarameloCode.getUsuarioLogado(), pSOlicitacao.getUsuarioSolicitante());
                solicitacao = atualizarEntidade(solicitacao);
                dialogo = CarameloCode.getServicoComunicacao().getArmazenamento().getDialogoAtivoByCodigoSelo(solicitacao.getCodigoSelo());

                NotificacaoSB ntf = (NotificacaoSB) solicitacao.getCPinst(CPSolicitacao.notificacao).getValor();
                if (ntf != null && !ntf.getDisparos().isEmpty()) {
                    ERPNotificacoes.NOTIFICACAO_PADRAO.getImplementacaoDoContexto().registrarReciboLeitura(ntf.getDisparos().get(0).getCodigoRegistroEnvio(), UtilCRCStringGerador.getStringRandomicaUUID());
                }
                setUrlDestinoSucesso(CarameloCode.getServicoVisualizacao().getEndrRemotoFormulario(FabAcaoCRMCliente.DASHBOARD_MB_GESTAO));

            }

        }.getResposta();

    }

    @InfoAcaoCRMCliente(acao = FabAcaoCRMCliente.SOLICITACAO_CTR_ENVIAR_ARQUIVO)
    public static ItfRespostaAcaoDoSistema solicitacaoEnvioArquivo(SolicitacaoArquivoCliente pSolicitacao) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pSolicitacao), pSolicitacao) {
            ComoDialogo dialogo;

            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais(); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
                if (isSucesso()) {
                    if (dialogo != null) {
                        CarameloCode.getServicoComunicacao().getArmazenamento().removerDialogoAtivo(dialogo.getCodigoSelo());
                    }
                }
            }

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {

                SolicitacaoArquivoCliente solicitacao = loadEntidade(pSolicitacao);

                ServicoNotificacao.notificarObrigatorio(this, FabTipoNotificacao.NOTIFICACAO_SOLICITACAO_CLIENTE_ARQUIVO_ENVIO, solicitacao,
                        CarameloCode.getUsuarioLogado(), pSolicitacao.getUsuarioSolicitante());

                solicitacao.setFoiFinalizada(true);
                solicitacao.setFoiAtendida(true);
                solicitacao.setStatus(FabStatusSolicitacao.FINALIZADO.getRegistro());
                atualizarEntidade(solicitacao);
                dialogo = CarameloCode.getServicoComunicacao().getArmazenamento().getDialogoAtivoByCodigoSelo(solicitacao.getCodigoSelo());

                NotificacaoSB ntf = (NotificacaoSB) solicitacao.getCPinst(CPSolicitacao.notificacao).getValor();
                if (ntf != null && !ntf.getDisparos().isEmpty()) {
                    ERPNotificacoes.NOTIFICACAO_PADRAO.getImplementacaoDoContexto().registrarReciboLeitura(ntf.getDisparos().get(0).getCodigoRegistroEnvio(), UtilCRCStringGerador.getStringRandomicaUUID());
                }
                setUrlDestinoSucesso(CarameloCode.getServicoVisualizacao().getEndrRemotoFormulario(FabAcaoCRMAtendimento.SOLICITACAO_FRM_LISTAR_MEUS_PEDIDOS_ABERTOS_EQUIPE, CarameloCode.getUsuarioLogado()));

            }
        }.getResposta();

    }

    @InfoAcaoCRMCliente(acao = FabAcaoCRMCliente.DOCUMENTOS_CTR_ENVIAR_ARQUIVO)
    public static ItfRespostaAcaoDoSistema arquivoUpload(ArquivoCliente pArquivo) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(ArquivoCliente.class), pArquivo) {

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                ArquivoCliente arquivoCLiente = atualizarEntidade(pArquivo);
                Pessoa p = loadEntidade(arquivoCLiente.getProspecto());
                if (p.getUsuarioAtendimento() != null) {
                    String telefone = UtilCRCStringTelefone.gerarNumeroTelefoneInternacional(p.getUsuarioAtendimento().getTelefone());
                    if (telefone != null) {
                        //   ItfRespostaWebServiceSimples resposta = FabIntegracaoSMS.ENVIAR_MENSAGEM.getAcao(telefone, p.getNome() + " enviou um arquivo" + pArquivo.getNome()).getResposta();
                    }
                }
                if (p.getResponsavel() != null) {
                    String telefone = UtilCRCStringTelefone.gerarNumeroTelefoneInternacional(p.getUsuarioResponsavel().getTelefone());
                    if (telefone != null) {
                        ItfRespostaWebServiceSimples resposta = FabIntegracaoSMS.ENVIAR_MENSAGEM.getAcao(telefone, p.getNome() + " enviou um arquivo" + pArquivo.getNome()).getResposta();
                    }
                }

            }
        }
                .getResposta();
    }

}
