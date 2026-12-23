/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package br.org.carameloCode.erp.crm.paginas.crmAgenda;

import br.org.carameloCode.erp.modulo.agenda.api.model.reservahorario.CPReservaHorario;
import br.org.carameloCode.erp.modulo.crm.api.model.escopopesquisamelhorhorario.CPEscopoPesquisaMelhorHorario;
import br.org.carameloCode.erp.modulo.crm.api.model.usuariocrm.CPUsuarioCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuario.UsuarioCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuarioCliente.UsuarioCrmCliente;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmAgenda.FabAcaoCrmAtendimentoAgenda;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmAgenda.InfoAcaoCRMAgenda;
import com.super_bits.modulos.SBAcessosModel.model.UsuarioSB;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.Persistencia.dao.consultaDinamica.ConsultaDinamicaDeEntidade;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCDataHora;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.TIPO_PARTE_URL;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.permissoes.ItfAcaoFormulario;
import com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios.MB_paginaCadastroEntidades;
import com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios.reflexao.anotacoes.InfoPagina;
import com.super_bits.modulosSB.webPaginas.controller.servletes.urls.parametrosURL.InfoParametroURL;
import com.super_bits.modulosSB.webPaginas.controller.servletes.urls.parametrosURL.ParametroURL;
import com.super_bits.modulosSB.webPaginas.util.UtilSBWP_JSFTools;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.disponibilidade.HorarioDisponivelAtendimentoPublico;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.escopoPesquisa.AgendaDisponibilidade;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.escopoPesquisa.EscopoPesquisaMelhorHorario;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.reserva.FabStatusReservaHorario;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.reserva.ReservaHorario;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.tipoAgendamentoPublico.TipoAgendamentoAtdmPublico;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.agenda.ReservaHoraPresencial;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.agenda.ReservaHoraRemotoVideo;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.agenda.ReservaHorarioCRM;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCGravatar;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.FabTipoAtributoObjeto;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoUsuario;
import com.super_bits.modulosSB.webPaginas.JSFManagedBeans.declarados.Paginas.PgAcessoViaTokenDinamico;
import org.coletivojava.fw.api.tratamentoErros.ErroPreparandoObjeto;
import org.coletivojava.fw.api.tratamentoErros.FabErro;
import org.primefaces.model.DefaultScheduleEvent;
import org.primefaces.model.DefaultScheduleModel;
import org.primefaces.model.ScheduleModel;

/**
 *
 * @author sfurbino
 */
@InfoPagina(nomeCurto = "mreservas", tags = "Minhas reservas")
@ViewScoped
@Named
@InfoAcaoCRMAgenda(acao = FabAcaoCrmAtendimentoAgenda.MINHA_AGENDA_MB_GESTAO)
public class PgMinhasReservas
        extends MB_paginaCadastroEntidades<ReservaHorarioCRM> implements ItfPaginaListaDeHorariosDisponiveis {

    @InfoParametroURL(nome = "Usuarário usuario cliente", tipoParametro = TIPO_PARTE_URL.ENTIDADE, tipoEntidade = UsuarioCrmCliente.class, obrigatorio = false)
    private ParametroURL prUsuarioCLiente;

    @InfoParametroURL(nome = "Usuarário usuario Atendimento", tipoParametro = TIPO_PARTE_URL.ENTIDADE, tipoEntidade = UsuarioCRM.class, obrigatorio = false)
    private ParametroURL prUsuarioAtendimento;

    @InfoParametroURL(nome = "reserva", tipoParametro = TIPO_PARTE_URL.ENTIDADE, tipoEntidade = ReservaHorario.class, obrigatorio = false, representaEntidadePrincipalMB = true)
    private ParametroURL prReserva;

    @InfoParametroURL(nome = "tipoReserva", tipoParametro = TIPO_PARTE_URL.ENTIDADE, tipoEntidade = TipoAgendamentoAtdmPublico.class, obrigatorio = false)
    private ParametroURL prTipoReserva;

    private UsuarioCRM usuario;
    private UsuarioCrmCliente usuarioCliente;

    private ScheduleModel agendaReservas;

    private List<HorarioDisponivelAtendimentoPublico> horariosDisponiveis;
    private HorarioDisponivelAtendimentoPublico horarioDisponivelSelecionado;

    private TipoAgendamentoAtdmPublico tipoReserva;
    private List<TipoAgendamentoAtdmPublico> tiposReserva;

    public TipoAgendamentoAtdmPublico getTipoReserva() {

        if (tipoReserva == null) {

            if (getHorarioDisponivelSelecionado() != null) {
                if (getHorarioDisponivelSelecionado().getTipoAgendamento() != null) {
                    tipoReserva = getHorarioDisponivelSelecionado().getTipoAgendamento();
                }
            }
            if (tipoReserva == null) {
                if (getParametroInstanciado(prTipoReserva).isValorDoParametroFoiConfigurado()) {
                    tipoReserva = (TipoAgendamentoAtdmPublico) getParametroInstanciado(prTipoReserva).getValor();
                }
            }

        }
        return tipoReserva;
    }

    public List<TipoAgendamentoAtdmPublico> getTiposReserva() {
        if (tiposReserva == null || tiposReserva.isEmpty()) {
            ConsultaDinamicaDeEntidade novaConsulta = new ConsultaDinamicaDeEntidade(TipoAgendamentoAtdmPublico.class, getEMPagina());
            novaConsulta.addCondicaoPositivo("ativo");
            tiposReserva = novaConsulta.gerarResultados();
        }
        return tiposReserva;
    }

    @Override
    public ReservaHorarioCRM getEntidadeSelecionada() {
        if (super.getEntidadeSelecionada() == null) {
            if (getHorarioDisponivelSelecionado() != null) {
                autoexecEntidadeNova();
            }
        }
        return super.getEntidadeSelecionada(); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    protected void renovarEMPagina() {
        super.renovarEMPagina(); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    protected void autoexecEntidadeNova() {
        if (getTipoReserva() != null) {
            if (getTipoReserva().isUmAtendimentoRemoto()) {
                setEntidadeSelecionada(new ReservaHoraRemotoVideo());
            } else {
                setEntidadeSelecionada(new ReservaHoraPresencial());
            }
            getEntidadeSelecionada().setTipoAgendamento(getTipoReserva());
            getEntidadeSelecionada().setAtendenteResponsavel(getUsuario());
            if (getUsuarioCliente() != null) {
                getEntidadeSelecionada().setPessoaRelacionada(usuarioCliente.getRepresentanteLegal());

            }

            try {
                if (getHorarioDisponivelSelecionado() != null) {
                    getEntidadeSelecionada().prepararNovoObjeto(getHorarioDisponivelSelecionado());
                }

            } catch (ErroPreparandoObjeto ex) {
                SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha definindo parametros iniciais da reserva a partir dos horarios disponíveis", ex);
            }
        }

    }

    public UsuarioCrmCliente getUsuarioCliente() {

        if (getParametroInstanciado(prUsuarioCLiente).isValorDoParametroFoiConfigurado()) {
            usuarioCliente = (UsuarioCrmCliente) getParametroInstanciado(prUsuarioCLiente).getValor();
        }
        return usuarioCliente;
    }

    public UsuarioCRM getUsuario() {

        UsuarioCRM usuarioLogado = UtilSBPersistencia.loadEntidade(SBCore.getUsuarioLogado(), getEMPagina());
        usuario = usuarioLogado;

        if (getParametroInstanciado(prUsuarioAtendimento).isValorDoParametroFoiConfigurado()) {
            usuario = UtilSBPersistencia.loadEntidade((UsuarioCRM) getParametroInstanciado(prUsuarioAtendimento).getValor(), getEMPagina());
        }
        return usuario;
    }

    @PostConstruct
    public void inicio() {
        if (isAcaoSelecionadaIgualA(FabAcaoCrmAtendimentoAgenda.MINHA_AGENDA_FRM_NOVA_RESERVA)) {
            if (getTipoAgendamento() != null) {
                if (getTipoAgendamento().isUmAtendimentoRemoto()) {
                    executaAcaoSelecionadaPorEnum(FabAcaoCrmAtendimentoAgenda.MINHA_AGENDA_FRM_NOVA_RESERVA_CONFERENCIA);
                } else {
                    executaAcaoSelecionadaPorEnum(FabAcaoCrmAtendimentoAgenda.MINHA_AGENDA_FRM_NOVA_RESERVA_NO_LOCAL);
                }
            }

        }
    }

    private void buildAgenda() {

    }

    public ScheduleModel getAgendaReservas() {
        if (agendaReservas == null) {
            agendaReservas = new DefaultScheduleModel();
            ConsultaDinamicaDeEntidade consulta = new ConsultaDinamicaDeEntidade(ReservaHorario.class, getEMPagina());
            consulta.addCondicaoManyToOneIgualA(CPReservaHorario.atendenteresponsavel, getUsuario());
            consulta.addCondicaoDataHoraMaiorOuIgualA(CPReservaHorario.inicioreservaatendente, UtilCRCDataHora.decrementarDias(new Date(), 1));

            List<ReservaHorarioCRM> reservas = consulta.gerarResultados();

            reservas.stream().forEach(reserva -> {

                DefaultScheduleEvent<?> novoEvento = DefaultScheduleEvent.builder()
                        .title(reserva.getPessoaRelacionada().getNome()
                                + " com " + reserva.getAtendidoResponsavel().getNome()
                                + " Tipo:" + reserva.getTipoAgendamento().getNome()
                        ).dynamicProperty("fotoUsuarioCliente", UtilCRCGravatar.getGravatarUrl(reserva.getAtendidoResponsavel().getEmail(), 40))
                        .dynamicProperty("fotoEmpresa", reserva.getPessoaRelacionada().getImgPequena())
                        .startDate(LocalDateTime.ofInstant(reserva.getInicioReservaAtendente().toInstant(),
                                ZoneId.systemDefault()))
                        .endDate(LocalDateTime.ofInstant(reserva.getFinalReservaAtendente().toInstant(),
                                ZoneId.systemDefault()))
                        .description(reserva.getDescricao())
                        .url(SBCore.getServicoVisualizacao().getEndrRemotoFormulario(FabAcaoCrmAtendimentoAgenda.MINHA_AGENDA_FRM_VER_RESERVA, reserva, usuario))
                        .borderColor("orange")
                        .build();
                agendaReservas.addEvent(novoEvento);

            });

            buildAgenda();
        }
        return agendaReservas;
    }

    public List<HorarioDisponivelAtendimentoPublico> getHorariosDisponiveisAtendimentoPublico() {
        if (horariosDisponiveis == null || horariosDisponiveis.isEmpty()) {
            atualizarListaHorariosDisponiveis();
        }
        return horariosDisponiveis;
    }
    private EscopoPesquisaMelhorHorario escopoPesquisa;

    public EscopoPesquisaMelhorHorario getEscopoPesquisa() {

        if (escopoPesquisa == null) {
            if (getUsuario() != null) {
                escopoPesquisa = (EscopoPesquisaMelhorHorario) getUsuario().getCampoInstanciadoByNomeOuAnotacao(CPUsuarioCRM.escopoagendaclientes).getValor();

            } else {
                escopoPesquisa = new EscopoPesquisaMelhorHorario();
                escopoPesquisa.adicionarAtendente(usuario);
                escopoPesquisa.setDiasDaSemana("1111111");
                escopoPesquisa.adicionarAtendente((UsuarioSB) SBCore.getUsuarioLogado());
                try {
                    escopoPesquisa.setHorarioinicio(new SimpleDateFormat("hh:mm").parse("5:00"));
                    escopoPesquisa.setHorarioFinal(new SimpleDateFormat("hh:mm").parse("23:00"));
                } catch (ParseException t) {
                    System.out.println("Para de show velhinho");
                }
                escopoPesquisa.setDataInicial(new Date());
            }

        }

        return escopoPesquisa;
    }

    public void atualizarListaHorariosDisponiveis() {
        horariosDisponiveis = (List) escopoPesquisa.getCPinst(CPEscopoPesquisaMelhorHorario.listahorariosdisponiveis).getValor();
    }

    @Override
    public HorarioDisponivelAtendimentoPublico getHorarioDisponivelSelecionado() {
        return horarioDisponivelSelecionado;
    }

    @Override
    public void setHorarioDisponivelSelecionado(HorarioDisponivelAtendimentoPublico pHorarioDisponivel) {
        this.horarioDisponivelSelecionado = pHorarioDisponivel;
        if (getEntidadeSelecionada() != null) {
            if (getEntidadeSelecionada().getTipoAgendamento() == null || !getEntidadeSelecionada().equals(pHorarioDisponivel.getTipoAgendamento())) {
                if (pHorarioDisponivel.getTipoAgendamento().isUmAtendimentoRemoto()) {
                    setEntidadeSelecionada(new ReservaHoraRemotoVideo());
                } else {
                    setEntidadeSelecionada(new ReservaHoraPresencial());
                }
            }
        } else {
            if (pHorarioDisponivel.getTipoAgendamento().isUmAtendimentoRemoto()) {
                setEntidadeSelecionada(new ReservaHoraRemotoVideo());
            } else {
                setEntidadeSelecionada(new ReservaHoraPresencial());
            }
        }
        getEntidadeSelecionada().setTipoAgendamento(pHorarioDisponivel.getTipoAgendamento());
        if (getUsuarioAtendedido() != null) {
            getEntidadeSelecionada().setPessoaRelacionada(((UsuarioCrmCliente) getUsuarioAtendedido()).getRepresentanteLegal());
            getEntidadeSelecionada().setAtendidoResponsavel(getUsuarioCliente());
        }
        getEntidadeSelecionada().setAtendenteResponsavel(pHorarioDisponivel.getUsuarioResponsavel());
        getEntidadeSelecionada().setStatus(FabStatusReservaHorario.AGENDADO.getRegistro());
        getEntidadeSelecionada().setInicioReservaAtendente(pHorarioDisponivel.getDataHoraIicialAtendente());
        getEntidadeSelecionada().setFinalReservaAtendente(pHorarioDisponivel.getDatahoraFinalAtendente());

    }

    @Override
    public ItfAcaoFormulario getAcaoFormularioNovaReservaConferenciaRemota() {
        return FabAcaoCrmAtendimentoAgenda.MINHA_AGENDA_FRM_NOVA_RESERVA_CONFERENCIA.getRegistro().getComoFormulario();
    }

    @Override
    public ItfAcaoFormulario getAcaoFormularioNovaReservaVisitaLocal() {
        return FabAcaoCrmAtendimentoAgenda.MINHA_AGENDA_FRM_NOVA_RESERVA_NO_LOCAL.getRegistro().getComoFormulario();
    }

    public LocalDate getHojeDataLocal() {
        return LocalDate.now();
    }

    public EscopoPesquisaMelhorHorario getEscopoAgendaCliente() {
        return getEscopoPesquisa();
    }

    public void salvarEscopoReservaCliente() {
        EscopoPesquisaMelhorHorario escopo = getEscopoAgendaCliente();
        escopo = UtilSBPersistencia.mergeRegistro(escopo);
        if (escopo != null) {
            usuario.setEscopoAgendaClientes(escopoPesquisa);
            UtilSBPersistencia.executaSQL("update UsuarioSB set escopoAgendaClientes_id = " + escopo.getId() + " where id = " + usuario.getId());
            UtilSBWP_JSFTools.vaParaPaginaInicial();
        } else {
            executaAcaoSelecionadaPorEnum(FabAcaoCrmAtendimentoAgenda.MINHA_AGENDA_FRM_ESCOPO_RESERVA_CLIENTE);
        }
    }

    public synchronized ReservaHorario getNovaReserva() {
        if (getEntidadeSelecionada() == null) {
            setEntidadeSelecionada(new ReservaHoraRemotoVideo());
            getEntidadeSelecionada().setStatus(FabStatusReservaHorario.AGENDADO.getRegistro());
            getEntidadeSelecionada().setAtendidoResponsavel((UsuarioCrmCliente) getUsuario());

            getEntidadeSelecionada().setPessoaRelacionada(((UsuarioCrmCliente) getUsuario()).getContatoClienteVinculado().getProspecto());
            //setTipoAgendamento(pHorario.getTipoAgendamento());
            getEntidadeSelecionada().setAtendenteResponsavel((UsuarioSB) SBCore.getUsuarioLogado());
            //setInicioReservaAtendente(pHorario.getDataHoraIicialAtendente());
            //setFinalReservaAtendente(pHorario.getDatahoraFinalAtendente());
        }
        return getEntidadeSelecionada();
    }

    @Override
    public ComoUsuario getUsuarioAtendente() {
        return getUsuario();
    }

    @Override
    public ComoUsuario getUsuarioAtendedido() {
        return getUsuarioCliente();
    }

    @Override
    public TipoAgendamentoAtdmPublico getTipoAgendamento() {
        return getTipoReserva();
    }
    private AgendaDisponibilidade agendaDisponibilidade;

    public AgendaDisponibilidade getAgendaDisponibilidade() {
        return agendaDisponibilidade;
    }

    public void setAgendaDisponibilidade(AgendaDisponibilidade agendaDisponibilidade) {
        this.agendaDisponibilidade = agendaDisponibilidade;
    }

}
