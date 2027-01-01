package br.org.carameloCode.erp.crm.paginas.crmAgenda;

import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.disponibilidade.DisponibilidadeAtdmtPublico;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.escopoPesquisa.EscopoPesquisaMelhorHorario;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.tipoAgendamentoPublico.TipoAgendamentoAtdmPublico;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmIA.FabAcaoCRMIA;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmIA.UtilIADisponibilidades;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmIA.UtilIADisponibilidades.PropostaDisponibilidades;
import br.org.carameloCode.erp.modulo.crm.api.model.execucaoia.CPExecucaoIA;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuario.UsuarioCRM;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucaoAtividade.ExecucaoIADisponibilidades;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucaoAtividade.FabTipoExecucaoIA;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.Persistencia.dao.consultaDinamica.ConsultaDinamicaDeEntidade;
import com.super_bits.modulosSB.SBCore.ConfigGeral.CarameloCode;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.modulos.Controller.ErroChamadaController;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.ItfRespostaAcaoDoSistema;
import com.super_bits.modulosSB.SBCore.modulos.TratamentoDeErros.ErroRegraDeNegocio;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringValidador;
import com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios.interfaces.ItfPaginaAtual;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import org.coletivojava.fw.api.tratamentoErros.ErroPreparandoObjeto;

/**
 * Conduz a configuração das disponibilidades com IA, usada pelo componente
 * iaDialogos/iaAssistenteDisponibilidades.
 *
 * Como ainda não há conversa de ida e volta com a IA, o atendente passa por
 * etapas fixas: confere o escopo geral e a visão geral da agenda, diz se quer
 * ajustar o que existe ou configurar do zero (e o que manter), responde às
 * perguntas prontas (campos da {@link ExecucaoIADisponibilidades}), revisa as
 * respostas, vê a proposta da IA e decide se aplica.
 *
 * Diferente do ServicoIA, a execução não vem da entidade selecionada na
 * página: ela é do atendente logado.
 *
 * @author salvio
 */
@ViewScoped
@Named
public class ServicoIADisponibilidades implements Serializable {

    public static final String ETAPA_INICIO = "INICIO";
    public static final String ETAPA_MODO = "MODO";
    public static final String ETAPA_MANTER = "MANTER";
    public static final String ETAPA_HORARIOS = "HORARIOS";
    public static final String ETAPA_SEPARACAO = "SEPARACAO";
    public static final String ETAPA_PAUSAS = "PAUSAS";
    public static final String ETAPA_PERIODO = "PERIODO";
    public static final String ETAPA_OBSERVACOES = "OBSERVACOES";
    public static final String ETAPA_REVISAO = "REVISAO";
    public static final String ETAPA_PROPOSTA = "PROPOSTA";
    public static final String ETAPA_CONCLUIDO = "CONCLUIDO";

    @Inject
    private ItfPaginaAtual paginaAtual;

    private UsuarioCRM usuario;
    private ExecucaoIADisponibilidades execucao;
    private List<DisponibilidadeAtdmtPublico> disponibilidadesVigentes;
    private VisaoGeralDisponibilidades visaoGeral;
    private PropostaDisponibilidades proposta;
    private String erroProposta;
    private String etapa;

    private EntityManager getEM() {
        return paginaAtual.getInfoPagina().getComoPaginaComEntityManager().getEMPagina();
    }

    public UsuarioCRM getUsuario() {
        if (usuario == null && SBCore.getUsuarioLogado() != null) {
            Object usuarioCarregado = UtilSBPersistencia.loadEntidade(SBCore.getUsuarioLogado(), getEM());
            if (usuarioCarregado instanceof UsuarioCRM) {
                usuario = (UsuarioCRM) usuarioCarregado;
            }
        }
        return usuario;
    }

    // ---------------------------------------------------------------- escopo geral e agenda atual
    public EscopoPesquisaMelhorHorario getEscopoGeral() {
        return getUsuario() == null ? null : getUsuario().getEscopoAgendaClientes();
    }

    /**
     * @return o que falta no escopo geral, ou null se ele está pronto
     */
    public String getPendenciaEscopoGeral() {
        if (getUsuario() == null) {
            return "Só atendentes do CRM configuram disponibilidades.";
        }
        return UtilIADisponibilidades.getPendenciaEscopoGeral(getUsuario());
    }

    public boolean isEscopoGeralPronto() {
        return getPendenciaEscopoGeral() == null;
    }

    public String getResumoEscopoGeral() {
        EscopoPesquisaMelhorHorario escopo = getEscopoGeral();
        if (escopo == null || !isEscopoGeralPronto()) {
            return "";
        }
        StringBuilder texto = new StringBuilder();
        if (UtilIADisponibilidades.isEscopoComHorario(escopo)) {
            texto.append(UtilIADisponibilidades.formatarHora(escopo.getHorarioinicio())).append(" às ")
                    .append(UtilIADisponibilidades.formatarHora(escopo.getHorarioFinal()));
        } else {
            texto.append("sem limite de horário");
        }
        String dias = UtilIADisponibilidades.descreverDias(escopo.getDiasDaSemana());
        if (!dias.isEmpty()) {
            texto.append(", ").append(dias);
        }
        if (escopo.getDataInicial() != null) {
            texto.append(", a partir de ").append(UtilIADisponibilidades.formatarData(UtilIADisponibilidades.toLocalDate(escopo.getDataInicial())));
        }
        return texto.toString();
    }

    public List<TipoAgendamentoAtdmPublico> getTiposPermitidos() {
        if (getUsuario() == null) {
            return new ArrayList<>();
        }
        return UtilIADisponibilidades.getTiposPermitidos(getUsuario(), getEM());
    }

    public List<DisponibilidadeAtdmtPublico> getDisponibilidadesVigentes() {
        if (disponibilidadesVigentes == null) {
            disponibilidadesVigentes = getUsuario() == null
                    ? new ArrayList<>()
                    : UtilIADisponibilidades.getDisponibilidadesVigentes(getUsuario(), getEM());
        }
        return disponibilidadesVigentes;
    }

    public boolean isTemDisponibilidadesVigentes() {
        return !getDisponibilidadesVigentes().isEmpty();
    }

    /**
     * Visão geral da agenda atual, para o componente
     * crmAgenda/visaoGeralDisponibilidades.
     */
    public VisaoGeralDisponibilidades getVisaoGeral() {
        if (visaoGeral == null) {
            visaoGeral = new VisaoGeralDisponibilidades(getDisponibilidadesVigentes());
        }
        return visaoGeral;
    }

    // ---------------------------------------------------------------- execução
    /**
     * Execução de disponibilidades do atendente logado, se já existe.
     */
    public ExecucaoIADisponibilidades getExecucao() {
        if (execucao == null && getUsuario() != null) {
            ConsultaDinamicaDeEntidade consulta = new ConsultaDinamicaDeEntidade(ExecucaoIADisponibilidades.class, getEM());
            consulta.addcondicaoCampoIgualA(CPExecucaoIA.entidadealvonome, UsuarioCRM.class.getSimpleName());
            consulta.addcondicaoCampoIgualA(CPExecucaoIA.entidadealvocodigo, getUsuario().getId().toString());
            execucao = (ExecucaoIADisponibilidades) consulta.getPrimeiroRegistro();
        }
        return execucao;
    }

    public boolean isModoAjustar() {
        return getExecucao() != null && getExecucao().isModoAjustar();
    }

    // ---------------------------------------------------------------- etapas
    /**
     * Etapas de perguntas, na ordem. O modo e o que manter só aparecem quando
     * já há disponibilidades valendo, e o que manter só no modo ajustar.
     */
    public List<String> getEtapasPerguntas() {
        List<String> etapas = new ArrayList<>();
        if (isTemDisponibilidadesVigentes()) {
            etapas.add(ETAPA_MODO);
            if (isModoAjustar()) {
                etapas.add(ETAPA_MANTER);
            }
        }
        etapas.add(ETAPA_HORARIOS);
        etapas.add(ETAPA_SEPARACAO);
        etapas.add(ETAPA_PAUSAS);
        etapas.add(ETAPA_PERIODO);
        etapas.add(ETAPA_OBSERVACOES);
        return etapas;
    }

    /**
     * Campo da execução de cada etapa de pergunta, para a revisão das
     * respostas.
     */
    public String getCampoDaEtapa(String pEtapa) {
        if (pEtapa == null) {
            return null;
        }
        switch (pEtapa) {
            case ETAPA_MODO:
                return "modoConfiguracao";
            case ETAPA_MANTER:
                return "respostaManter";
            case ETAPA_HORARIOS:
                return "respostaHorariosTrabalho";
            case ETAPA_SEPARACAO:
                return "respostaSeparacaoPorServico";
            case ETAPA_PAUSAS:
                return "respostaPausas";
            case ETAPA_PERIODO:
                return "respostaPeriodo";
            case ETAPA_OBSERVACOES:
                return "respostaObservacoes";
            default:
                return null;
        }
    }

    public String getLabelDaEtapa(String pEtapa) {
        String campo = getCampoDaEtapa(pEtapa);
        if (campo == null || getExecucao() == null) {
            return "";
        }
        return getExecucao().getCampoInstanciadoByNomeOuAnotacao(campo).getLabel();
    }

    public String getRespostaDaEtapa(String pEtapa) {
        if (getExecucao() == null) {
            return "";
        }
        if (ETAPA_MODO.equals(pEtapa)) {
            return isModoAjustar() ? "Ajustar o que já existe" : "Configurar do zero";
        }
        String campo = getCampoDaEtapa(pEtapa);
        Object valor = campo == null ? null : getExecucao().getCampoInstanciadoByNomeOuAnotacao(campo).getValor();
        return valor == null || UtilCRCStringValidador.isNuloOuEmbranco(valor.toString()) ? "Sem resposta" : valor.toString();
    }

    public String getEtapa() {
        if (etapa == null) {
            etapa = ETAPA_INICIO;
        }
        return etapa;
    }

    public boolean isEtapaPergunta() {
        return getEtapasPerguntas().contains(getEtapa());
    }

    public int getNumeroPergunta() {
        return getEtapasPerguntas().indexOf(getEtapa()) + 1;
    }

    public int getTotalPerguntas() {
        return getEtapasPerguntas().size();
    }

    public boolean isUltimaPergunta() {
        List<String> etapas = getEtapasPerguntas();
        return etapas.indexOf(getEtapa()) == etapas.size() - 1;
    }

    public boolean isPrimeiraPergunta() {
        return getEtapasPerguntas().indexOf(getEtapa()) == 0;
    }

    public int getProgresso() {
        if (ETAPA_INICIO.equals(getEtapa())) {
            return 0;
        }
        if (ETAPA_PROPOSTA.equals(getEtapa()) || ETAPA_CONCLUIDO.equals(getEtapa())) {
            return 100;
        }
        if (ETAPA_REVISAO.equals(getEtapa())) {
            return 90;
        }
        return getNumeroPergunta() * 80 / getTotalPerguntas();
    }

    /**
     * Há uma proposta gerada que ainda não foi aplicada?
     */
    public boolean isTemPropostaPendente() {
        ExecucaoIADisponibilidades exec = getExecucao();
        if (exec == null || UtilCRCStringValidador.isNuloOuEmbranco(exec.getDialogoJson())) {
            return false;
        }
        String hash = UtilIADisponibilidades.getHashDialogo(exec.getDialogoJson());
        if (hash.equals(exec.getHashPropostaAplicada())) {
            return false;
        }
        try {
            UtilIADisponibilidades.getUltimaRespostaEstruturada(exec.getDialogoJson());
            return true;
        } catch (ErroRegraDeNegocio ex) {
            return false;
        }
    }

    // ---------------------------------------------------------------- navegação
    /**
     * Cria a execução, se ainda não existe, define o modo inicial e vai para a
     * primeira pergunta.
     */
    public void comecar() {
        if (!isEscopoGeralPronto()) {
            CarameloCode.getServicoMensagemFireForget().enviarMsgAlertaAoUsuario(getPendenciaEscopoGeral());
            etapa = ETAPA_INICIO;
            return;
        }
        if (getExecucao() == null) {
            ExecucaoIADisponibilidades nova;
            try {
                nova = (ExecucaoIADisponibilidades) FabTipoExecucaoIA.CONFIGURAR_DISPONIBILIDADES.getExecucaoIAByEntidade(getUsuario());
            } catch (ErroPreparandoObjeto ex) {
                CarameloCode.getServicoMensagemFireForget().enviarMsgAlertaAoUsuario(ex.getMessage());
                return;
            }
            ItfRespostaAcaoDoSistema resposta = executarAcao(FabAcaoCRMIA.EXECUCAO_IA_CTR_CRIAR_DIALOGO_DISPONIBILIDADES, nova);
            if (resposta == null || !resposta.isSucesso()) {
                return;
            }
            recarregarExecucao();
        }
        //com agenda valendo, o padrão é ajustar, para um horário novo não apagar os antigos
        getExecucao().setModoConfiguracao(isTemDisponibilidadesVigentes()
                ? ExecucaoIADisponibilidades.MODO_AJUSTAR : ExecucaoIADisponibilidades.MODO_DO_ZERO);
        etapa = getEtapasPerguntas().get(0);
    }

    public void proxima() {
        if (ETAPA_MODO.equals(getEtapa()) && !ExecucaoIADisponibilidades.MODO_AJUSTAR.equals(getExecucao().getModoConfiguracao())
                && !ExecucaoIADisponibilidades.MODO_DO_ZERO.equals(getExecucao().getModoConfiguracao())) {
            CarameloCode.getServicoMensagemFireForget().enviarMsgAlertaAoUsuario("Escolha se quer ajustar o que já existe ou configurar do zero.");
            return;
        }
        if (ETAPA_HORARIOS.equals(getEtapa()) && !isModoAjustar()
                && UtilCRCStringValidador.isNuloOuEmbranco(getExecucao().getRespostaHorariosTrabalho())) {
            CarameloCode.getServicoMensagemFireForget().enviarMsgAlertaAoUsuario("Conte em quais dias e horários você vai atender para seguir.");
            return;
        }
        List<String> etapas = getEtapasPerguntas();
        int indice = etapas.indexOf(getEtapa());
        if (indice < 0) {
            return;
        }
        if (indice == etapas.size() - 1) {
            String pendencia = UtilIADisponibilidades.getPendenciaRespostas(getExecucao());
            if (pendencia != null) {
                CarameloCode.getServicoMensagemFireForget().enviarMsgAlertaAoUsuario(pendencia + " para seguir.");
                return;
            }
            etapa = ETAPA_REVISAO;
        } else {
            etapa = etapas.get(indice + 1);
        }
    }

    public void anterior() {
        List<String> etapas = getEtapasPerguntas();
        if (ETAPA_REVISAO.equals(getEtapa())) {
            etapa = etapas.get(etapas.size() - 1);
            return;
        }
        int indice = etapas.indexOf(getEtapa());
        if (indice > 0) {
            etapa = etapas.get(indice - 1);
        }
    }

    public void irParaEtapa(String pEtapa) {
        if (getEtapasPerguntas().contains(pEtapa)) {
            etapa = pEtapa;
        }
    }

    public void voltarParaPerguntas() {
        proposta = null;
        erroProposta = null;
        etapa = getEtapasPerguntas().get(0);
    }

    public void verPropostaPendente() {
        carregarProposta();
        etapa = ETAPA_PROPOSTA;
    }

    // ---------------------------------------------------------------- IA
    /**
     * Grava as respostas e pede a proposta à IA.
     */
    public void gerarProposta() {
        String hashAntes = UtilIADisponibilidades.getHashDialogo(getExecucao().getDialogoJson());
        ItfRespostaAcaoDoSistema resposta = executarAcao(FabAcaoCRMIA.EXECUCAO_IA_CTR_PROPOR_DISPONIBILIDADES, getExecucao());
        if (resposta == null) {
            return;
        }
        //a IA pode ter respondido mesmo com proposta inválida: recarrega e mostra o problema na etapa da proposta
        recarregarExecucao();
        boolean iaRespondeu = getExecucao() != null
                && !String.valueOf(hashAntes).equals(String.valueOf(UtilIADisponibilidades.getHashDialogo(getExecucao().getDialogoJson())));
        if (!resposta.isSucesso() && (!iaRespondeu || !isTemPropostaPendente())) {
            return;
        }
        carregarProposta();
        etapa = ETAPA_PROPOSTA;
    }

    public void aplicarProposta() {
        ItfRespostaAcaoDoSistema resposta = executarAcao(FabAcaoCRMIA.EXECUCAO_IA_CTR_APLICAR_DISPONIBILIDADES, getExecucao());
        if (resposta == null || !resposta.isSucesso()) {
            return;
        }
        resposta.dispararMensagens();
        execucao = null;
        proposta = null;
        disponibilidadesVigentes = null;
        visaoGeral = null;
        etapa = ETAPA_CONCLUIDO;
    }

    /**
     * As ações gravam em outro EntityManager: lê de novo do banco, sem o cache
     * da página.
     */
    private void recarregarExecucao() {
        execucao = null;
        if (getExecucao() != null) {
            try {
                getEM().refresh(execucao);
            } catch (RuntimeException ex) {
                execucao = null;
            }
        }
    }

    private void carregarProposta() {
        proposta = null;
        erroProposta = null;
        try {
            proposta = UtilIADisponibilidades.lerProposta(getExecucao().getDialogoJson(), getUsuario(), getEM());
        } catch (ErroRegraDeNegocio ex) {
            erroProposta = ex.getMessage();
        }
    }

    private ItfRespostaAcaoDoSistema executarAcao(FabAcaoCRMIA pAcao, ExecucaoIADisponibilidades pExecucao) {
        try {
            ItfRespostaAcaoDoSistema resposta = CarameloCode.getServicoController().getResposta(pAcao, pExecucao);
            if (!resposta.isSucesso()) {
                resposta.dispararMensagens();
            }
            return resposta;
        } catch (ErroChamadaController ex) {
            CarameloCode.getServicoMensagemFireForget().enviarMsgAlertaAoUsuario("Impossível executar " + pAcao.getRegistro().getNomeAcao());
            return null;
        }
    }

    public PropostaDisponibilidades getProposta() {
        return proposta;
    }

    public String getErroProposta() {
        return erroProposta;
    }

}
