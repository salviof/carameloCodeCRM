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
import br.org.carameloCode.erp.modulo.notificacao.api.ERPNotificacoes;
import br.org.carameloCode.erp.modulo.notificacao.api.ErroGerandoNotificacao;
import br.org.carameloCode.erp.modulo.notificacao.api.ItfERPNotificacao;
import br.org.carameloCode.erp.modulo.notificacao.controller.ModuloNotificacao;
import br.org.carameloCode.erp.modulo.notificacao.entidadesJPA.notificacao.NotificacaoSB;
import br.org.carameloCode.erp.modulo.notificacao.entidadesJPA.tipoNotificacao.TipoNotificacao;
import com.super_bits.modulos.SBAcessosModel.controller.resposta.RespostaComGestaoEMRegraDeNegocioPadrao;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.ItfRespostaAcaoDoSistema;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoEntidadeSimples;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoUsuario;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.persistence.EntityManager;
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
     * repetidos são ignorados) e agenda o registro para o final da ação.
     *
     * @return quantidade de notificações agendadas
     */
    public static int notificar(RespostaComGestaoEMRegraDeNegocioPadrao pResposta, FabTipoNotificacao pTipo,
            ComoEntidadeSimples pEntidade, Collection<? extends ComoUsuario> pDestinatarios) {

        Set<ComoUsuario> destinatarios = new LinkedHashSet<>();
        if (pDestinatarios != null) {
            for (ComoUsuario usr : pDestinatarios) {
                if (usr != null) {
                    destinatarios.add(usr);
                }
            }
        }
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
                NotificacaoSB notificacao = NOTIFICACAO_SRV.gerarNotificacao(tipo, usr, pEntidade);
                pResposta.adicionarNotificacoesSucesso(notificacao);
                agendadas++;
            } catch (ErroGerandoNotificacao ex) {
                pResposta.addAviso("Falha registrando notificação '" + tipo.getNome() + "' para " + usr.getNome());
            }
        }
        return agendadas;
    }

    // ─── Destinatários ────────────────────────────────────────────────────────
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
     * Usuários responsáveis pela pessoa do chamado.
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
        if (usuarios.isEmpty()) {
            if (pessoa.getUsuarioAtendimento() != null) {
                usuarios.add(pessoa.getUsuarioAtendimento());
            } else if (pessoa.getUsuarioResponsavel() != null) {
                usuarios.add(pessoa.getUsuarioResponsavel());
            }
        }
        return usuarios;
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

    // ─── Envio imediato (fluxos legados, fora de uma regraDeNegocio) ──────────
    public static boolean notificarReservaCliente(FabTipoNotificacao pTipo, ReservaHorarioCRM pReserva) {
        EntityManager em = UtilSBPersistencia.getEMPadraoNovo();
        try {
            ReservaHorarioCRM reserva = UtilSBPersistencia.loadEntidade(pReserva, em);
            return registrarImediatamente(pTipo, reserva, getUsuariosClienteDaReserva(reserva), em);
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha notificando cliente da reserva " + pTipo, t);
            return false;
        } finally {
            UtilSBPersistencia.fecharEM(em);
        }
    }

    public static boolean notificarReservaAtendente(FabTipoNotificacao pTipo, ReservaHorarioCRM pReserva) {
        EntityManager em = UtilSBPersistencia.getEMPadraoNovo();
        try {
            ReservaHorarioCRM reserva = UtilSBPersistencia.loadEntidade(pReserva, em);
            List<ComoUsuario> destinatarios = new ArrayList<>();
            destinatarios.add(reserva.getAtendenteResponsavel());
            return registrarImediatamente(pTipo, reserva, destinatarios, em);
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha notificando atendente da reserva " + pTipo, t);
            return false;
        } finally {
            UtilSBPersistencia.fecharEM(em);
        }
    }

    public static boolean notificarChamadoCliente(FabTipoNotificacao pTipo, ChamadoCliente pChamado) {
        EntityManager em = UtilSBPersistencia.getEMPadraoNovo();
        try {
            ChamadoCliente chamado = UtilSBPersistencia.loadEntidade(pChamado, em);
            return registrarImediatamente(pTipo, chamado, getUsuariosClienteDoChamado(chamado), em);
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha notificando cliente do chamado " + pTipo, t);
            return false;
        } finally {
            UtilSBPersistencia.fecharEM(em);
        }
    }

    private static boolean registrarImediatamente(FabTipoNotificacao pTipo, ComoEntidadeSimples pEntidade,
            List<ComoUsuario> pDestinatarios, EntityManager pEm) throws ErroGerandoNotificacao {
        if (pEntidade == null) {
            throw new ErroGerandoNotificacao("Entidade da notificação " + pTipo + " não encontrada");
        }
        TipoNotificacao tipo = (TipoNotificacao) pTipo.getRegistro(pEm);
        if (tipo == null) {
            throw new ErroGerandoNotificacao("Tipo de notificação " + pTipo + " não encontrado");
        }
        boolean notificado = false;
        Set<ComoUsuario> destinatarios = new LinkedHashSet<>(pDestinatarios);
        destinatarios.remove(null);
        for (ComoUsuario usr : destinatarios) {
            NotificacaoSB notificacao = NOTIFICACAO_SRV.gerarNotificacao(tipo, usr, pEntidade);
            ItfRespostaAcaoDoSistema resp = ModuloNotificacao.notificacaoRegistrar(notificacao);
            if (resp.isSucesso()) {
                notificado = true;
            } else {
                SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha registrando notificação " + pTipo + " para " + usr.getNome()
                        + (resp.getMensagens().isEmpty() ? "" : ": " + resp.getMensagens().get(0).getMenssagem()), null);
            }
        }
        return notificado;
    }

}
