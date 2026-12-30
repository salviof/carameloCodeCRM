/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.super_bits.Casa_Nova.Intranet_Marketing_Digital.regras_de_negocio_e_controller.intranetMarketingDigital.controller;

import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.reserva.ReservaHorario;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.agenda.ReservaHorarioCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chamado.ChamadoCliente;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.Pessoa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.contatoProspecto.ContatoProspecto;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.tipoNotificacao.FabTipoNotificacao;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuario.UsuarioCRM;
import br.org.carameloCode.erp.modulo.notificacao.api.ERPNotificacoes;
import br.org.carameloCode.erp.modulo.notificacao.api.ErroGerandoNotificacao;
import br.org.carameloCode.erp.modulo.notificacao.api.ItfERPNotificacao;
import br.org.carameloCode.erp.modulo.notificacao.api.model.notificacaosb.CPNotificacaoSB;
import br.org.carameloCode.erp.modulo.notificacao.entidadesJPA.notificacao.NotificacaoSB;
import br.org.carameloCode.erp.modulo.notificacao.entidadesJPA.tipoNotificacao.TipoNotificacao;
import br.org.carameloCode.erp.modulo.notificacao.entidadesJPA.tipoNotificacao.TipoNotificacaoUsrComUsr;
import com.super_bits.modulos.SBAcessosModel.controller.resposta.RespostaComGestaoEMRegraDeNegocioPadrao;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.modulos.TratamentoDeErros.ErroRegraDeNegocio;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoEntidadeSimples;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoUsuario;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.coletivojava.fw.api.tratamentoErros.FabErro;

/**
 * Geração das notificações do CRM.
 *
 * Padrão atual: dentro da regraDeNegocio de uma ação, use
 * {@link #notificar(RespostaComGestaoEMRegraDeNegocioPadrao, FabTipoNotificacao, ComoEntidadeSimples, Collection)}.
 * As notificações são registradas via
 * {@link RespostaComGestaoEMRegraDeNegocioPadrao#adicionarNotificacoesSucesso}
 * e só são disparadas depois do commit da ação. Falhas aparecem como aviso na
 * resposta, em vez de serem descartadas em silêncio.
 *
 * @author salvio
 */
public class ServicoNotificacao {

    public static ItfERPNotificacao NOTIFICACAO_SRV = ERPNotificacoes.NOTIFICACAO_PADRAO.getImplementacaoDoContexto();

    // ─── Padrão atual: notificação registrada ao final da ação ───────────────
    public static int notificar(RespostaComGestaoEMRegraDeNegocioPadrao pResposta, FabTipoNotificacao pTipo,
            ComoEntidadeSimples pEntidade, ComoUsuario... pDestinatarios) {
        return notificar(pResposta, pTipo, pEntidade, pDestinatarios == null ? new ArrayList<>() : Arrays.asList(pDestinatarios));
    }

    /**
     * Gera uma notificação do tipo informado para cada destinatário (nulos e
     * repetidos são ignorados) e agenda o registro para o final da ação. Nos
     * tipos entre usuários, o remetente é o usuário logado.
     *
     * @return quantidade de notificações agendadas
     */
    public static int notificar(RespostaComGestaoEMRegraDeNegocioPadrao pResposta, FabTipoNotificacao pTipo,
            ComoEntidadeSimples pEntidade, Collection<? extends ComoUsuario> pDestinatarios) {

        Collection<ComoUsuario> destinatarios = getDestinatariosUnicos(pDestinatarios);
        if (destinatarios.isEmpty()) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Nenhum destinatário encontrado para a notificação " + pTipo, null);
            return 0;
        }
        TipoNotificacao tipo;
        try {
            tipo = (TipoNotificacao) pTipo.getRegistro(pResposta.getEm());
        } catch (Throwable t) {
            tipo = null;
        }
        if (tipo == null) {
            pResposta.addAviso("Tipo de notificação " + pTipo + " não encontrado, notificação não enviada");
            return 0;
        }

        int agendadas = 0;
        for (ComoUsuario usr : destinatarios) {
            try {
                NotificacaoSB notificacao = gerar(tipo, SBCore.getUsuarioLogado(), usr, pEntidade);
                pResposta.adicionarNotificacoesSucesso(notificacao);
                agendadas++;
            } catch (ErroGerandoNotificacao ex) {
                pResposta.addAviso("Falha registrando notificação '" + tipo.getNome() + "' para " + usr.getNome());
            }
        }
        return agendadas;
    }

    /**
     * Notifica um único usuário, com remetente explícito, nos fluxos em que a
     * notificação é obrigatória (solicitações): qualquer falha na geração
     * interrompe a ação.
     *
     * @param pRemetente usado apenas nos tipos entre usuários
     * @return a notificação agendada, para vincular o código selo à entidade
     */
    public static NotificacaoSB notificarObrigatorio(RespostaComGestaoEMRegraDeNegocioPadrao pResposta, FabTipoNotificacao pTipo,
            ComoEntidadeSimples pEntidade, ComoUsuario pRemetente, ComoUsuario pDestinatario) throws ErroRegraDeNegocio {
        try {
            NotificacaoSB notificacao = gerar((TipoNotificacao) pTipo.getRegistro(pResposta.getEm()), pRemetente, pDestinatario, pEntidade);
            pResposta.adicionarNotificacoesSucesso(notificacao);
            return notificacao;
        } catch (ErroGerandoNotificacao ex) {
            throw new ErroRegraDeNegocio("Falha gerando a notificação: " + ex.getMessage());
        }
    }

    /**
     * Para ações que excluem a entidade: agenda as notificações como em
     * {@link #notificar}, mas monta o assunto e o conteúdo na hora. O registro só
     * acontece depois do commit, quando a entidade já não existe para resolver os
     * campos do texto. Chame antes de remover a entidade.
     */
    public static int notificarAntesDeRemover(RespostaComGestaoEMRegraDeNegocioPadrao pResposta, FabTipoNotificacao pTipo,
            ComoEntidadeSimples pEntidade, Collection<? extends ComoUsuario> pDestinatarios) {
        int agendadas = 0;
        for (ComoUsuario usr : getDestinatariosUnicos(pDestinatarios)) {
            try {
                NotificacaoSB notificacao = gerar((TipoNotificacao) pTipo.getRegistro(pResposta.getEm()), SBCore.getUsuarioLogado(), usr, pEntidade);
                notificacao.getCPinst(CPNotificacaoSB.assunto).getValor();
                notificacao.getCPinst(CPNotificacaoSB.conteudohtml).getValor();
                pResposta.adicionarNotificacoesSucesso(notificacao);
                agendadas++;
            } catch (Throwable t) {
                SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha gerando notificação " + pTipo + " para " + usr.getNome(), t);
                pResposta.addAviso("Falha registrando notificação para " + usr.getNome());
            }
        }
        return agendadas;
    }

    private static NotificacaoSB gerar(TipoNotificacao pTipo, ComoUsuario pRemetente, ComoUsuario pDestinatario,
            ComoEntidadeSimples pEntidade) throws ErroGerandoNotificacao {
        if (pTipo instanceof TipoNotificacaoUsrComUsr) {
            return NOTIFICACAO_SRV.gerarNotificacaoEntreUsuarios((TipoNotificacaoUsrComUsr) pTipo, pRemetente, pDestinatario, pEntidade);
        }
        return NOTIFICACAO_SRV.gerarNotificacao(pTipo, pDestinatario, pEntidade);
    }

    private static Collection<ComoUsuario> getDestinatariosUnicos(Collection<? extends ComoUsuario> pDestinatarios) {
        Map<Long, ComoUsuario> destinatarios = new LinkedHashMap<>();
        if (pDestinatarios != null) {
            for (ComoUsuario usr : pDestinatarios) {
                if (usr != null) {
                    destinatarios.putIfAbsent(usr.getId(), usr);
                }
            }
        }
        return destinatarios.values();
    }

    // ─── Destinatários ────────────────────────────────────────────────────────
    /**
     * Quem acompanha a pessoa, além do atendente do chamado ou da reserva: o
     * usuário de atendimento ou, na falta dele, o responsável comercial.
     *
     * @return o usuário, ou null quando nenhum dos dois está definido
     */
    public static UsuarioCRM getUsuarioAcompanhamento(Pessoa pPessoa) {
        if (pPessoa == null) {
            return null;
        }
        return pPessoa.getUsuarioAtendimento() != null ? pPessoa.getUsuarioAtendimento() : pPessoa.getUsuarioResponsavel();
    }

    /**
     * Quem responde pela pessoa na equipe: o usuário de atendimento e o
     * responsável comercial (representante). Com os dois, os dois; com um,
     * só ele; sem nenhum, lista vazia.
     */
    public static List<ComoUsuario> getAtendimentoEComercialDaPessoa(Pessoa pPessoa) {
        List<ComoUsuario> usuarios = new ArrayList<>();
        if (pPessoa == null) {
            return usuarios;
        }
        adicionarSeAusente(usuarios, pPessoa.getUsuarioAtendimento());
        adicionarSeAusente(usuarios, pPessoa.getUsuarioResponsavel());
        return usuarios;
    }

    /**
     * Usuário cliente que abriu o chamado; quando não houver (chamado aberto
     * pelo atendimento), os usuários vinculados aos contatos da pessoa.
     */
    public static List<ComoUsuario> getUsuariosClienteDoChamado(ChamadoCliente pChamado) {
        List<ComoUsuario> usuarios = new ArrayList<>();
        if (pChamado == null) {
            return usuarios;
        }
        if (pChamado.getUsuarioCliente() != null) {
            usuarios.add(pChamado.getUsuarioCliente());
            return usuarios;
        }
        adicionarUsuariosVinculadosContatos(usuarios, pChamado.getPessoa());
        return usuarios;
    }

    /**
     * Usuários responsáveis pela pessoa do chamado, incluindo sempre
     * {@link #getUsuarioAcompanhamento}.
     */
    public static List<ComoUsuario> getResponsaveisAtendimentoDaPessoaDoChamado(ChamadoCliente pChamado) {
        List<ComoUsuario> usuarios = new ArrayList<>();
        if (pChamado == null || pChamado.getPessoa() == null) {
            return usuarios;
        }
        Pessoa pessoa = pChamado.getPessoa();
        if (pessoa.getUsuariosResponsaveis() != null) {
            usuarios.addAll(pessoa.getUsuariosResponsaveis());
        }
        adicionarSeAusente(usuarios, getUsuarioAcompanhamento(pessoa));
        return usuarios;
    }

    /**
     * Equipe do chamado: o atendente responsável e
     * {@link #getUsuarioAcompanhamento}, quando for outro usuário. Sem nenhum dos
     * dois, quem cadastrou a pessoa.
     */
    public static List<UsuarioCRM> getEquipeDoChamado(ChamadoCliente pChamado) {
        List<UsuarioCRM> usuarios = new ArrayList<>();
        if (pChamado == null) {
            return usuarios;
        }
        adicionarSeAusente(usuarios, pChamado.getAtendenteResponsavel());
        adicionarSeAusente(usuarios, getUsuarioAcompanhamento(pChamado.getPessoa()));
        if (usuarios.isEmpty() && pChamado.getPessoa() != null) {
            adicionarSeAusente(usuarios, pChamado.getPessoa().getUsuarioCriou());
        }
        return usuarios;
    }

    /**
     * Avisados de que o chamado mudou de atendente: o atendente anterior e
     * {@link #getUsuarioAcompanhamento}, exceto quem está assumindo, que recebe
     * a notificação própria.
     */
    public static List<UsuarioCRM> getEquipeAvisadaDaTransferencia(ChamadoCliente pChamado, UsuarioCRM pAnterior, UsuarioCRM pNovo) {
        List<UsuarioCRM> usuarios = new ArrayList<>();
        adicionarSeAusente(usuarios, pAnterior);
        adicionarSeAusente(usuarios, getUsuarioAcompanhamento(pChamado.getPessoa()));
        usuarios.removeIf(usr -> pNovo != null && usr.getId().equals(pNovo.getId()));
        return usuarios;
    }

    /**
     * Equipe da reserva: o atendente responsável e
     * {@link #getUsuarioAcompanhamento} da pessoa relacionada, quando for outro
     * usuário.
     */
    public static List<ComoUsuario> getEquipeDaReserva(ReservaHorario pReserva) {
        List<ComoUsuario> usuarios = new ArrayList<>();
        if (pReserva == null) {
            return usuarios;
        }
        adicionarSeAusente(usuarios, pReserva.getAtendenteResponsavel());
        if (pReserva instanceof ReservaHorarioCRM) {
            adicionarSeAusente(usuarios, getUsuarioAcompanhamento(((ReservaHorarioCRM) pReserva).getPessoaRelacionada()));
        }
        return usuarios;
    }

    private static <T extends ComoUsuario> void adicionarSeAusente(List<T> pUsuarios, T pUsuario) {
        if (pUsuario != null && pUsuarios.stream().noneMatch(usr -> usr.getId().equals(pUsuario.getId()))) {
            pUsuarios.add(pUsuario);
        }
    }

    /**
     * Cliente atendido na reserva; quando não definido, os usuários vinculados
     * aos contatos atendidos ou aos contatos da pessoa relacionada.
     */
    public static List<ComoUsuario> getUsuariosClienteDaReserva(ReservaHorario pReserva) {
        List<ComoUsuario> usuarios = new ArrayList<>();
        if (pReserva == null) {
            return usuarios;
        }
        if (pReserva.getAtendidoResponsavel() != null) {
            usuarios.add(pReserva.getAtendidoResponsavel());
            return usuarios;
        }
        if (pReserva instanceof ReservaHorarioCRM) {
            ReservaHorarioCRM reservaCRM = (ReservaHorarioCRM) pReserva;
            if (reservaCRM.getContatosAtendidos() != null) {
                for (ContatoProspecto contato : reservaCRM.getContatosAtendidos()) {
                    if (contato != null && contato.getUsuarioVinculado() != null) {
                        usuarios.add(contato.getUsuarioVinculado());
                    }
                }
            }
            if (usuarios.isEmpty()) {
                adicionarUsuariosVinculadosContatos(usuarios, reservaCRM.getPessoaRelacionada());
            }
        }
        return usuarios;
    }

    private static void adicionarUsuariosVinculadosContatos(List<ComoUsuario> pUsuarios, Pessoa pPessoa) {
        if (pPessoa == null) {
            return;
        }
        List<ContatoProspecto> contatos = new ArrayList<>();
        if (pPessoa.getContatoPrincipal() != null) {
            contatos.add(pPessoa.getContatoPrincipal());
        }
        if (pPessoa.getContatosProspecto() != null) {
            contatos.addAll(pPessoa.getContatosProspecto());
        }
        for (ContatoProspecto contato : contatos) {
            if (contato != null && contato.getUsuarioVinculado() != null && !pUsuarios.contains(contato.getUsuarioVinculado())) {
                pUsuarios.add(contato.getUsuarioVinculado());
            }
        }
    }

}
