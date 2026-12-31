package br.org.coletivoJava.fw.projetos.carameloCodeCRM.implemetation.model.execucaoiapesquisatypebot;

import br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucaoAtividade.ExecucaoIAPesquisaTypebot;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.api.model.execucaoiapesquisatypebot.ValorLogicoExecucaoIAPesquisaTypebot;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.api.model.execucaoiapesquisatypebot.ValoresLogicosExecucaoIAPesquisaTypebot;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.implemetation.model.execucaoia.ValorLogicoExtErpcaramExecucaoIAPersona;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;

@ValorLogicoExecucaoIAPesquisaTypebot(calculo = ValoresLogicosExecucaoIAPesquisaTypebot.PERSONA)
public class ValorLogicoExtErpcaramExecucaoIAPesquisaTypebotPersona
        extends
        ValorLogicoExtErpcaramExecucaoIAPersona {

    public ValorLogicoExtErpcaramExecucaoIAPesquisaTypebotPersona(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    /**
     * A persona vem da persona de coautoria da pesquisa, como na atividade vem
     * do tipo de atividade.
     */
    @Override
    public Object getValor(Object... pEntidade) {
        ExecucaoIAPesquisaTypebot execucao = getExecucao();
        if (execucao.getTipoPesquisa() != null && execucao.getTipoPesquisa().getPersonaCoautoria() != null) {
            execucao.setPersona(execucao.getTipoPesquisa().getPersonaCoautoria());
            return execucao.getPersona();
        }
        return super.getValor(pEntidade);
    }

    public ExecucaoIAPesquisaTypebot getExecucao() {
        return (ExecucaoIAPesquisaTypebot) getCampoInst().getObjetoRaizDoAtributo();
    }
}
