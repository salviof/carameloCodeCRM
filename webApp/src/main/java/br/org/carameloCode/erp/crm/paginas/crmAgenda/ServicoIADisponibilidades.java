package br.org.carameloCode.erp.crm.paginas.crmAgenda;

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
 * etapas fixas: confere o escopo geral, responde às perguntas prontas (campos
 * da {@link ExecucaoIADisponibilidades}), revisa as respostas, vê a proposta
 * da IA e decide se aplica.
 *
 * Diferente do ServicoIA, a execução não vem da entidade selecionada na
 * página: ela é do atendente logado.
 *
 * @author salvio
 */
@ViewScoped
@Named
public class ServicoIADisponibilidades implements Serializable {

    public static final int ETAPA_ESCOPO = 0;
    public static final int ETAPA_PRIMEIRA_PERGUNTA = 1;
    public static final int ETAPA_REVISAO = 6;
    public static final int ETAPA_PROPOSTA = 7;
    public static final int ETAPA_CONCLUIDO = 8;

    /**
     * Campos da execução, na ordem em que as perguntas aparecem.
     */
    private static final String[] CAMPOS_PERGUNTAS = {
        "respostaHorariosTrabalho",
        "respostaSeparacaoPorServico",
        "respostaPausas",
        "respostaPeriodo",
        "respostaObservacoes"
    };

    @Inject
    private ItfPaginaAtual paginaAtual;

    private UsuarioCRM usuario;
    private ExecucaoIADisponibilidades execucao;
    private PropostaDisponibilidades proposta;
    private String erroProposta;
    private Integer etapa;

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

    public int getEtapa() {
        if (etapa == null) {
            etapa = isEscopoGeralPronto() ? ETAPA_PRIMEIRA_PERGUNTA : ETAPA_ESCOPO;
            if (etapa == ETAPA_PRIMEIRA_PERGUNTA && getExecucao() == null) {
                //sem execução, a primeira tela é a de apresentação, com o botão de começar
                etapa = ETAPA_ESCOPO;
            }
        }
        return etapa;
    }

    public boolean isEtapaPergunta() {
        return getEtapa() >= ETAPA_PRIMEIRA_PERGUNTA && getEtapa() < ETAPA_REVISAO;
    }

    /**
     * @return número da pergunta atual, de 1 a 5
     */
    public int getNumeroPergunta() {
        return getEtapa() - ETAPA_PRIMEIRA_PERGUNTA + 1;
    }

    public List<String> getCamposPerguntas() {
        return java.util.Arrays.asList(CAMPOS_PERGUNTAS);
    }

    public int getTotalPerguntas() {
        return CAMPOS_PERGUNTAS.length;
    }

    public String getCampoPerguntaAtual() {
        if (!isEtapaPergunta()) {
            return null;
        }
        return CAMPOS_PERGUNTAS[getEtapa() - ETAPA_PRIMEIRA_PERGUNTA];
    }

    public int getProgresso() {
        if (getEtapa() <= ETAPA_ESCOPO) {
            return 0;
        }
        if (getEtapa() >= ETAPA_PROPOSTA) {
            return 100;
        }
        return (getEtapa() - ETAPA_ESCOPO) * 100 / (ETAPA_PROPOSTA - ETAPA_ESCOPO);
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
     * Cria a execução, se ainda não existe, e vai para a primeira pergunta.
     */
    public void comecar() {
        if (!isEscopoGeralPronto()) {
            CarameloCode.getServicoMensagemFireForget().enviarMsgAlertaAoUsuario(getPendenciaEscopoGeral());
            etapa = ETAPA_ESCOPO;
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
        etapa = ETAPA_PRIMEIRA_PERGUNTA;
    }

    public void proxima() {
        if (getEtapa() == ETAPA_PRIMEIRA_PERGUNTA
                && UtilCRCStringValidador.isNuloOuEmbranco(getExecucao().getRespostaHorariosTrabalho())) {
            CarameloCode.getServicoMensagemFireForget().enviarMsgAlertaAoUsuario("Conte em quais dias e horários você vai atender para seguir.");
            return;
        }
        if (getEtapa() < ETAPA_REVISAO) {
            etapa = getEtapa() + 1;
        }
    }

    public void anterior() {
        if (getEtapa() > ETAPA_PRIMEIRA_PERGUNTA && getEtapa() <= ETAPA_REVISAO) {
            etapa = getEtapa() - 1;
        }
    }

    public void irParaPergunta(int pNumero) {
        if (pNumero >= 1 && pNumero <= CAMPOS_PERGUNTAS.length) {
            etapa = ETAPA_PRIMEIRA_PERGUNTA + pNumero - 1;
        }
    }

    public void voltarParaPerguntas() {
        proposta = null;
        erroProposta = null;
        etapa = ETAPA_PRIMEIRA_PERGUNTA;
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
