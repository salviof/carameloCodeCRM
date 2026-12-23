/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmAgenda;

import br.org.carameloCode.erp.modulo.agenda.api.model.reservahorario.CPReservaHorario;
import com.google.common.collect.Lists;

import com.super_bits.modulos.SBAcessosModel.controller.resposta.RespostaComGestaoEMRegraDeNegocioPadrao;
import com.super_bits.modulosSB.Persistencia.dao.ControllerAbstratoSBPersistencia;
import com.super_bits.modulosSB.Persistencia.dao.ErroEmBancoDeDados;
import com.super_bits.modulosSB.Persistencia.dao.consultaDinamica.ConsultaDinamicaDeEntidade;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringValidador;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.ItfRespostaAcaoDoSistema;
import com.super_bits.modulosSB.SBCore.modulos.TratamentoDeErros.ErroRegraDeNegocio;
import java.util.Date;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.FlushModeType;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.disponibilidade.DisponibilidadeAtdmtPublico;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.escopoPesquisa.EscopoPesquisaMelhorHorario;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.tipoAgendamentoPublico.TipoAgendamentoAtdmPublico;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.adminAgenda.FabAcaoAdminAgenda;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.disponibilidades.FabAcaoAgendaMentoPublico;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.disponibilidades.InfoAcaoAgendamentoPublico;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.adminAgenda.InfoAgendaAdmin;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.mapeamentoAgenda.MapaHorariosDisponiveis;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.mapeamentoAgenda.UtilSBAgendaHorariosDisponiveis;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.reserva.FabStatusReservaHorario;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.reserva.ReservaHorario;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.agenda.ReservaHoraRemotoVideo;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.agenda.ReservaHorarioCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.tipoNotificacao.FabTipoNotificacao;
import com.super_bits.Casa_Nova.Intranet_Marketing_Digital.regras_de_negocio_e_controller.intranetMarketingDigital.controller.ServicoNotificacao;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuario.UsuarioCRM;

/**
 *
 * @author sfurbino
 */
public class ModuloCrmAgenda extends ControllerAbstratoSBPersistencia {

    @InfoAcaoCRMAgenda(acao = FabAcaoCrmAtendimentoAgenda.MINHA_AGENDA_CTR_ENVIAR_LINK_REUNIAO)
    public static ItfRespostaAcaoDoSistema pessoaConverter(ReservaHoraRemotoVideo pReserval) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pReserval), pReserval) {

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {

                ReservaHoraRemotoVideo reserva = loadEntidade(pReserval);
                reserva.setLinkConferencia(pReserval.getComoReservaVideoConferencia().getLinkConferencia());

                if (!reserva.getTipoAgendamento().isUmAtendimentoRemoto()) {
                    throw new ErroRegraDeNegocio("O compromisso não é do tipo Remoto");
                }
                if (UtilCRCStringValidador.isNuloOuEmbranco(reserva.getComoReservaVideoConferencia().getLinkConferencia())) {
                    throw new ErroRegraDeNegocio("Insira o link da conferência");
                }
                reserva.setStatus(FabStatusReservaHorario.CONFIRMADO.getRegistro());
                reserva = atualizarEntidade(reserva);
                int notificacoesAgendadas = ServicoNotificacao.notificar(this, FabTipoNotificacao.NOTIFICAR_CLIENTE_AGENDA_REUNIAO_LINK_REUNIAO, reserva,
                        ServicoNotificacao.getUsuariosClienteDaReserva(reserva));
                if (notificacoesAgendadas == 0) {
                    throw new ErroRegraDeNegocio("Não foi possível notificar o cliente com o link da reunião");
                }

                setProximoFormulario(FabAcaoCrmAtendimentoAgenda.MINHA_AGENDA_FRM_VER_RESERVA.getRegistro().getComoFormulario());

            }
        }.getResposta();
    }

    /**
     * Altera o início da reserva, mantendo a duração, e notifica o cliente.
     */
    @InfoAcaoCRMAgenda(acao = FabAcaoCrmAtendimentoAgenda.MINHA_AGENDA_CTR_ALTERAR_HORARIO)
    public static ItfRespostaAcaoDoSistema reservaAlterarHorario(ReservaHorarioCRM pReserva) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pReserva), pReserva) {
            // sem inicializador: a regraDeNegocio roda dentro do construtor da superclasse
            private Date inicioGravado;
            private Date finalGravado;

            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();

                if (isSucesso()) {
                    // O listener da reserva atualiza a memória antes do commit, ainda com o horário antigo
                    UtilSBAgendaHorariosDisponiveis.atualizarReservas();
                } else if (inicioGravado != null) {
                    // A tela edita a própria reserva: sem isso ela seguiria exibindo o horário recusado
                    pReserva.setInicioReservaAtendente(inicioGravado);
                    pReserva.setFinalReservaAtendente(finalGravado);
                }
            }

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                ReservaHorarioCRM reserva = loadEntidade(pReserva);
                inicioGravado = reserva.getInicioReservaAtendente();
                finalGravado = reserva.getFinalReservaAtendente();
                Date novoInicio = pReserva.getInicioReservaAtendente();
                Date novoFinal = pReserva.getFinalReservaAtendente();
                if (novoInicio == null || novoFinal == null) {
                    throw new ErroRegraDeNegocio("Informe o início e o fim da reunião");
                }
                if (!novoFinal.after(novoInicio)) {
                    throw new ErroRegraDeNegocio("O fim da reunião precisa ser depois do início");
                }
                if (!novoInicio.after(new Date())) {
                    throw new ErroRegraDeNegocio("Não é possível agendar no passado");
                }
                boolean finalAlterado = finalGravado == null || Math.abs(finalGravado.getTime() - novoFinal.getTime()) >= 60000;
                if (!finalAlterado && !isHorarioAlterado(pReserva, getEMResposta())) {
                    throw new ErroRegraDeNegocio("Escolha um horário diferente do atual");
                }
                if (reserva.getStatus().equals(FabStatusReservaHorario.REALIZADO.getRegistro())) {
                    throw new ErroRegraDeNegocio("A reunião já foi realizada");
                }

                List<ReservaHorario> conflitos = getEMResposta().createQuery("select r from ReservaHorario r"
                        + " where r.atendenteResponsavel.id = :atendente and r.id <> :id and r.status.id <> :realizado"
                        + " and r.inicioReservaAtendente < :final and r.finalReservaAtendente > :inicio", ReservaHorario.class)
                        .setParameter("atendente", reserva.getAtendenteResponsavel().getId())
                        .setParameter("id", reserva.getId())
                        .setParameter("realizado", FabStatusReservaHorario.REALIZADO.getRegistro().getId())
                        .setParameter("inicio", novoInicio)
                        .setParameter("final", novoFinal)
                        .setMaxResults(1).getResultList();
                if (!conflitos.isEmpty()) {
                    throw new ErroRegraDeNegocio(reserva.getAtendenteResponsavel().getNome() + " já tem uma reunião nesse horário");
                }

                reserva.setInicioReservaAtendente(novoInicio);
                reserva.setFinalReservaAtendente(novoFinal);
                reserva = atualizarEntidade(reserva);
                setRetorno(reserva);

                int notificacoesAgendadas = ServicoNotificacao.notificar(this, FabTipoNotificacao.NOTIFICAR_CLIENTE_AGENDA_REUNIAO_ALTERACAO_HORARIO, reserva,
                        ServicoNotificacao.getUsuariosClienteDaReserva(reserva));
                if (notificacoesAgendadas == 0) {
                    throw new ErroRegraDeNegocio("Não foi possível notificar o cliente sobre o novo horário");
                }

                setProximoFormulario(FabAcaoCrmAtendimentoAgenda.MINHA_AGENDA_FRM_VER_RESERVA.getRegistro().getComoFormulario());
            }
        }.getResposta();

    }

    @InfoAcaoCRMAgenda(acao = FabAcaoCrmAtendimentoAgenda.MINHA_AGENDA_CTR_SALVAR_RESERVA_MERGE)
    public static ItfRespostaAcaoDoSistema reservaAtendimento(ReservaHorario pReserva) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pReserva), pReserva) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                boolean novaReserva = pReserva.getId() == null || pReserva.getId() == 0;
                if (novaReserva) {
                    if (pReserva.getTipoAgendamento() != null && pReserva.getTipoAgendamento().isUmAtendimentoRemoto()
                            && UtilCRCStringValidador.isNuloOuEmbranco(pReserva.getComoReservaVideoConferencia().getLinkConferencia())) {
                        throw new ErroRegraDeNegocio("Informe o link do Meet da reunião");
                    }
                    pReserva.setStatus(FabStatusReservaHorario.AGENDADO.getRegistro());
                }
                boolean horarioAlterado = !novaReserva && isHorarioAlterado(pReserva, getEMResposta());
                ReservaHorario reserva = (ReservaHorario) atualizarEntidadeConfigRetorno(pReserva);
                if (novaReserva) {
                    ServicoNotificacao.notificar(this, FabTipoNotificacao.NOTIFICAR_CLIENTE_AGENDA_REUNIAO, reserva,
                            ServicoNotificacao.getUsuariosClienteDaReserva(reserva));
                } else if (horarioAlterado) {
                    ServicoNotificacao.notificar(this, FabTipoNotificacao.NOTIFICAR_CLIENTE_AGENDA_REUNIAO_ALTERACAO_HORARIO, reserva,
                            ServicoNotificacao.getUsuariosClienteDaReserva(reserva));
                }

                MapaHorariosDisponiveis.adicionarReservaAtendente(reserva);
                setProximoFormulario(FabAcaoCrmAtendimentoAgenda.MINHA_AGENDA_FRM_VER_RESERVA.getRegistro().getComoFormulario());
            }
        }.getResposta();

    }

    @InfoAcaoCRMAgenda(acao = FabAcaoCrmAtendimentoAgenda.MINHA_AGENDA_CTR_ESCOPO_RESERVA_CLIENTE_SALVAR_MERGE)
    public static ItfRespostaAcaoDoSistema atualizarMeuEscopoClientePadrao(UsuarioCRM pUsuario) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pUsuario), pUsuario) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {

                UsuarioCRM usuarioLogado = loadEntidade((UsuarioCRM) SBCore.getUsuarioLogado());
                if (!usuarioLogado.equals(pUsuario)) {
                    throw new ErroRegraDeNegocio("Somente o usuário " + pUsuario.getNome() + " pode alterar este escopo");
                }
                EscopoPesquisaMelhorHorario escopo = atualizarEntidade(pUsuario.getEscopoAgendaClientes());
                usuarioLogado.setEscopoAgendaClientes(escopo);
                atualizarEntidade(usuarioLogado);
            }
        }.getResposta();

    }

    @InfoAcaoCRMAgenda(acao = FabAcaoCrmAtendimentoAgenda.MINHA_AGENDA_CTR_REMOVER)
    public static ItfRespostaAcaoDoSistema reservaREmover(ReservaHorario pReserva) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pReserva), pReserva) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                if (pReserva.getId() == null) {
                    pReserva.setStatus(FabStatusReservaHorario.AGENDADO.getRegistro());
                }
                removerEntidade(pReserva);

                MapaHorariosDisponiveis.loadReservasEDisponibilidadesPersistidos();
                setProximoFormulario(FabAcaoCrmAtendimentoAgenda.MINHA_AGENDA_FRM_VISAO_GERAL.getRegistro().getComoFormulario());
            }
        }.getResposta();

    }

    @InfoAcaoCRMAgenda(acao = FabAcaoCrmAtendimentoAgenda.MINHA_AGENDA_CTR_AGENDAR)
    public static ItfRespostaAcaoDoSistema reservaCriarNova(ReservaHorarioCRM pReserva) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pReserva), pReserva) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                boolean novaReserva = pReserva.getId() == null || pReserva.getId() == 0;
                if (novaReserva) {
                    if (pReserva.getTipoAgendamento() != null && pReserva.getTipoAgendamento().isUmAtendimentoRemoto()
                            && UtilCRCStringValidador.isNuloOuEmbranco(pReserva.getComoReservaVideoConferencia().getLinkConferencia())) {
                        throw new ErroRegraDeNegocio("Informe o link do Meet da reunião");
                    }
                    pReserva.setStatus(FabStatusReservaHorario.AGENDADO.getRegistro());
                }
                if (pReserva.getInicioReservaAtendente().getTime() <= new Date().getTime()) {
                    throw new ErroRegraDeNegocio("Não é possível agendar no passado");
                }
                if (pReserva.getInicioReservaAtendente().getTime() >= pReserva.getFinalReservaAtendente().getTime()) {
                    throw new ErroRegraDeNegocio("A data final precia ser menor que a data inicial");
                }

                ConsultaDinamicaDeEntidade novaconsulta = new ConsultaDinamicaDeEntidade(ReservaHorarioCRM.class, getEm());
                novaconsulta.addCondicaoManyToOneIgualA(CPReservaHorario.atendenteresponsavel, pReserva.getAtendenteResponsavel());
                novaconsulta.addCondicaoDataHoraMaiorOuIgualA(CPReservaHorario.inicioreservaatendente, new Date());
                novaconsulta.addCondicaoManyToOneContemNoIntervalo(CPReservaHorario.status, Lists.newArrayList(FabStatusReservaHorario.AGENDADO.getRegistro(), FabStatusReservaHorario.CONFIRMADO.getRegistro()));

                List<ReservaHorarioCRM> reservasPossivelConflito = novaconsulta.resultadoRegistros();
                for (ReservaHorarioCRM reservaElegivel : reservasPossivelConflito) {
                    if (MapaHorariosDisponiveis.isReservaBloqueadoPorOutraReserva(pReserva, reservaElegivel)) {
                        throw new ErroRegraDeNegocio("Já existe uma reunião para " + pReserva.getAtendenteResponsavel().getNome() + " com " + reservaElegivel.getPessoaRelacionada().getNome());
                    }
                }

                boolean horarioAlterado = !novaReserva && isHorarioAlterado(pReserva, getEMResposta());
                ReservaHorario reserva = (ReservaHorario) atualizarEntidadeConfigRetorno(pReserva);
                if (novaReserva) {
                    ServicoNotificacao.notificar(this, FabTipoNotificacao.NOTIFICAR_CLIENTE_AGENDA_REUNIAO, reserva,
                            ServicoNotificacao.getUsuariosClienteDaReserva(reserva));
                } else if (horarioAlterado) {
                    ServicoNotificacao.notificar(this, FabTipoNotificacao.NOTIFICAR_CLIENTE_AGENDA_REUNIAO_ALTERACAO_HORARIO, reserva,
                            ServicoNotificacao.getUsuariosClienteDaReserva(reserva));
                }
                setProximoFormulario(FabAcaoCrmAtendimentoAgenda.MINHA_AGENDA_FRM_VER_RESERVA.getRegistro().getComoFormulario());
                MapaHorariosDisponiveis.adicionarReservaAtendente(reserva);
            }
        }.getResposta();

    }

    @InfoAgendaAdmin(acao = FabAcaoAdminAgenda.AGENDA_ADMIN_DIPONIBILIDADES_CTR_SALVAR_MERGE)
    public static ItfRespostaAcaoDoSistema disponibilidadeAdminSalvarMerge(DisponibilidadeAtdmtPublico pDisponibilidade) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pDisponibilidade), pDisponibilidade) {
            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();

                if (isSucesso()) {
                    MapaHorariosDisponiveis.loadReservasEDisponibilidadesPersistidos();
                }
            }

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                if (pDisponibilidade.getUsuarioResponsavel() == null) {
                    throw new ErroRegraDeNegocio("Informe o usuário responsável pela disponibilidade");
                }
                // O formulário não tem o campo atendentes, e sem atendente a disponibilidade não gera horários
                if (pDisponibilidade.getAtendentesDisponiveis() == null || pDisponibilidade.getAtendentesDisponiveis().isEmpty()) {
                    pDisponibilidade.adicionarAtendenteDisponivel(pDisponibilidade.getUsuarioResponsavel());
                }
                setRetorno(atualizarEntidade(pDisponibilidade));
            }
        }.getResposta();

    }

    @InfoAcaoAgendamentoPublico(acao = FabAcaoAgendaMentoPublico.TIPO_RESERVA_CTR_ALTERAR_STATUS)
    public static ItfRespostaAcaoDoSistema tipoReservaAlterarStatus(TipoAgendamentoAtdmPublico pTipoReserva) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pTipoReserva), pTipoReserva) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                if (pTipoReserva.getId() == null) {
                    throw new ErroRegraDeNegocio("Salve o tipo de reserva antes de alterar o status");
                }
                List<Boolean> statusAtual = getEMResposta()
                        .createQuery("select t.ativo from TipoAgendamentoAtdmPublico t where t.id = :id", Boolean.class)
                        .setParameter("id", pTipoReserva.getId()).getResultList();
                if (statusAtual.isEmpty()) {
                    throw new ErroRegraDeNegocio("O tipo de reserva não foi encontrado");
                }
                boolean novoStatus = !statusAtual.get(0);
                getEMResposta().createQuery("update TipoAgendamentoAtdmPublico t set t.ativo = :ativo where t.id = :id")
                        .setParameter("ativo", novoStatus)
                        .setParameter("id", pTipoReserva.getId()).executeUpdate();
                TipoAgendamentoAtdmPublico tipoReserva = loadEntidade(pTipoReserva);
                setRetorno(tipoReserva);
                addAviso("O tipo de reserva " + tipoReserva.getNome() + " foi " + (novoStatus ? "ativado" : "desativado"));
                setProximoFormulario(FabAcaoAgendaMentoPublico.TIPO_RESERVA_FRM_LISTAR.getRegistro().getComoFormulario());
            }
        }.getResposta();

    }

    @InfoAcaoAgendamentoPublico(acao = FabAcaoAgendaMentoPublico.TIPO_RESERVA_CTR_EXCLUIR)
    public static ItfRespostaAcaoDoSistema tipoReservaExcluir(TipoAgendamentoAtdmPublico pTipoReserva) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pTipoReserva), pTipoReserva) {
            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();

                if (isSucesso()) {
                    MapaHorariosDisponiveis.loadReservasEDisponibilidadesPersistidos();
                }
            }

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                Long idTipoReserva = pTipoReserva.getId();
                if (idTipoReserva == null) {
                    throw new ErroRegraDeNegocio("O tipo de reserva ainda não foi salvo");
                }

                List<String> tiposDeChamado = getEMResposta()
                        .createQuery("select c.nome from TipoChamado c where c.tipoAgendamentoVinculado.id = :id", String.class)
                        .setParameter("id", idTipoReserva).getResultList();
                if (!tiposDeChamado.isEmpty()) {
                    throw new ErroRegraDeNegocio("Este tipo de reserva é usado pelos tipos de chamado: " + String.join(", ", tiposDeChamado)
                            + ". Altere-os antes de excluir, ou apenas desative o tipo de reserva");
                }

                // Os vínculos saem antes de carregar a entidade: os filtros têm cascade ALL,
                // e com eles preenchidos a exclusão apagaria também as metas e os relacionamentos
                String[][] vinculos = {
                    {"filtro_tipoAgenda_meta", "tipochamado_id"},
                    {"filtro_tipoAgenda_relacionamento", "tipochamado_id"},
                    {"diponibilidade_tipoAtendimento", "tipoAtendimento_id"},
                    {"escopo_disponivel", "tipoReserva_id"},
                    {"metas_tipo_agendamento", "tipoAgendamento_id"}
                };
                for (String[] vinculo : vinculos) {
                    getEMResposta().createNativeQuery("delete from " + vinculo[0] + " where " + vinculo[1] + " = :id")
                            .setParameter("id", idTipoReserva).executeUpdate();
                }

                List<ReservaHorario> reservas = getEMResposta()
                        .createQuery("select r from ReservaHorario r where r.tipoAgendamento.id = :id", ReservaHorario.class)
                        .setParameter("id", idTipoReserva).getResultList();
                for (ReservaHorario reserva : reservas) {
                    if (!removerEntidade(reserva)) {
                        throw new ErroRegraDeNegocio("Não foi possível excluir a reserva " + reserva.getId() + " deste tipo");
                    }
                }

                if (!removerEntidade(pTipoReserva)) {
                    throw new ErroRegraDeNegocio("Não foi possível excluir o tipo de reserva");
                }
                setProximoFormulario(FabAcaoAgendaMentoPublico.TIPO_RESERVA_FRM_LISTAR.getRegistro().getComoFormulario());
            }
        }.getResposta();

    }

    /**
     * Compara o início informado com o gravado. Chame antes do merge da reserva.
     */
    private static boolean isHorarioAlterado(ReservaHorario pReserva, EntityManager pEm) {
        // Sem flush: a reserva pode já estar gerenciada, e o flush gravaria o novo horário antes da leitura
        List<Date> inicioGravado = pEm.createQuery("select r.inicioReservaAtendente from ReservaHorario r where r.id = :id", Date.class)
                .setParameter("id", pReserva.getId()).setFlushMode(FlushModeType.COMMIT).getResultList();
        if (inicioGravado.isEmpty() || inicioGravado.get(0) == null || pReserva.getInicioReservaAtendente() == null) {
            return false;
        }
        // O banco não guarda os milissegundos
        return Math.abs(inicioGravado.get(0).getTime() - pReserva.getInicioReservaAtendente().getTime()) >= 60000;
    }

}
