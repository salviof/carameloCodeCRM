package com.super_bits.Casa_Nova.Intranet_Marketing_Digital.integracoes.typebot;

import br.org.carameloCode.erp.modulo.crm.api.model.respostaformulario.CPRespostaFormulario;
import br.org.carameloCode.erp.modulo.crm.api.model.tipodadocrm.CPTipoDadoCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.Atividade.AtividadeCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot.ConvitePesquisa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot.ServicoConvitePesquisa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot.TipoPesquisaChatBot;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.dadosDinamicos.DadoCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.dadosDinamicos.FabDadoCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.dadosDinamicos.TipoDadoCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.formulario.TipoFormulario;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.formulario.resposta.RespostaFormulario;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.Pessoa;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.Persistencia.dao.consultaDinamica.ConsultaDinamicaDeEntidade;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCJson;
import com.super_bits.modulosSB.SBCore.modulos.TratamentoDeErros.ErroRegraDeNegocio;
import jakarta.json.JsonObject;
import java.util.List;
import java.util.Map;
import javax.persistence.EntityManager;
import org.coletivojava.fw.api.tratamentoErros.FabErro;

/**
 * Respostas de um formulário do Typebot que é de pesquisa: existe um
 * TipoPesquisaChatBot com a URL pública do formulário. O lead já existe, então
 * a resposta é ligada ao convite de pesquisa de quem respondeu, e não gera um
 * lead novo.
 *
 * @author salvio
 */
public class UtilCRMTypeBotPesquisa {

    private static final String PREFIXO_DADO_DINAMICO = "dados.";

    /**
     * Registra a resposta no lead do convite: atualiza a situação do convite,
     * grava a RespostaFormulario na pessoa do convite (com a atividade dele),
     * aplica os dados dinâmicos (dados.) e a satisfação.
     *
     * @param pResposta resposta do Typebot (results)
     * @param pFormulario formulário da resposta
     * @param pTipos tipos de pesquisa do formulário
     * @param pJaProcessadas códigos de respostas já processadas com sucesso:
     * nelas só a situação do convite é atualizada
     * @return false se não há convite de quem respondeu (a resposta segue como
     * lead); true se a resposta foi tratada como pesquisa
     * @throws ErroRegraDeNegocio resposta sem id ou falha gravando
     */
    public static synchronized boolean processarResposta(JsonObject pResposta, TipoFormulario pFormulario, List<TipoPesquisaChatBot> pTipos, List<String> pJaProcessadas) throws ErroRegraDeNegocio {
        if (pResposta == null || !pResposta.containsKey("id") || pResposta.isNull("id")) {
            throw new ErroRegraDeNegocio("id da conversa não foi enviado");
        }
        String codigoResposta = pResposta.getString("id");
        Map<String, String> variaveis = UtilCRMTypeBot.parseVariablesWithJakarta(pResposta.getJsonArray("variables"));

        EntityManager em = UtilSBPersistencia.getEMPadraoNovo();
        try {
            ConvitePesquisa convite = ServicoConvitePesquisa.getConviteDaResposta(variaveis, pTipos, em);
            if (convite == null) {
                return false;
            }
            // antes do filtro de já processadas: a resposta pode ter sido lida incompleta antes
            if (ServicoConvitePesquisa.atualizarSituacaoPelaResposta(convite, pResposta.getBoolean("isCompleted", false))) {
                convite = UtilSBPersistencia.mergeRegistro(convite, em);
                if (convite == null) {
                    throw new ErroRegraDeNegocio("Falha atualizando o convite de pesquisa da resposta " + codigoResposta);
                }
            }
            if (pJaProcessadas != null && pJaProcessadas.contains(codigoResposta)) {
                return true;
            }

            Pessoa pessoa = UtilSBPersistencia.loadEntidade(convite.getPessoa(), em);
            AtividadeCRM atividade = convite.getAtividade() == null ? null : UtilSBPersistencia.loadEntidade(convite.getAtividade(), em);
            if (pessoa == null) {
                throw new ErroRegraDeNegocio("O convite de pesquisa " + convite.getId() + " não tem pessoa");
            }

            RespostaFormulario respostaForm = new ConsultaDinamicaDeEntidade(RespostaFormulario.class, em)
                    .addcondicaoCampoIgualA(CPRespostaFormulario.codigoresposta, codigoResposta)
                    .getPrimeiroRegistro();
            boolean respostaNova = respostaForm == null;
            if (respostaNova) {
                respostaForm = new RespostaFormulario();
                respostaForm.setNome("Resp Cod" + codigoResposta);
                respostaForm.setCodigoResposta(codigoResposta);
                respostaForm.setJsonResposta(UtilCRCJson.getTextoByJsonObjeect(pResposta));
            }
            respostaForm.setPessoa(pessoa);
            respostaForm.setPessoaExistente(true);
            respostaForm.setTipoFormulario(UtilSBPersistencia.loadEntidade(pFormulario, em));
            if (atividade != null) {
                respostaForm.setAtividadeExecutada(atividade);
            }

            boolean dadosProcessadosSucesso = true;
            for (Map.Entry<String, String> variavel : variaveis.entrySet()) {
                if (!variavel.getKey().toLowerCase().startsWith(PREFIXO_DADO_DINAMICO)) {
                    continue;
                }
                String nomeTipoDado = variavel.getKey().substring(PREFIXO_DADO_DINAMICO.length());
                try {
                    TipoDadoCRM tipoDado = (TipoDadoCRM) new ConsultaDinamicaDeEntidade(TipoDadoCRM.class, em)
                            .addcondicaoCampoIgualA(CPTipoDadoCRM.nome, nomeTipoDado)
                            .getPrimeiroRegistro();
                    if (tipoDado == null) {
                        continue;
                    }
                    // como no link de publicação: com atividade no convite, o dado é da atividade
                    DadoCRM dado = atividade == null
                            ? FabDadoCRM.getDadoNovoSeNaoExistir(pessoa, tipoDado)
                            : FabDadoCRM.getDadoNovoSeNaoExistir(atividade, tipoDado);
                    dado.setValorEmpacotado(variavel.getValue());
                    if (UtilSBPersistencia.mergeRegistro(dado) == null) {
                        throw new UnsupportedOperationException("Falha atualizando dados");
                    }
                } catch (Throwable t) {
                    SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha processando " + variavel.getKey() + " da resposta de pesquisa " + codigoResposta, t);
                    dadosProcessadosSucesso = false;
                }
            }
            respostaForm.setDadosProcessadosSucesso(dadosProcessadosSucesso);

            try {
                UtilCRMTypeBotSatisfacao.aplicarSatisfacaoDaResposta(pResposta, respostaForm, respostaNova);
            } catch (Throwable t) {
                SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha aplicando a satisfação da resposta de pesquisa " + codigoResposta, t);
            }

            if (UtilSBPersistencia.mergeRegistro(respostaForm, em) == null) {
                throw new ErroRegraDeNegocio("Falha gravando a resposta de pesquisa " + codigoResposta);
            }
            return true;
        } finally {
            UtilSBPersistencia.fecharEM(em);
        }
    }

}
