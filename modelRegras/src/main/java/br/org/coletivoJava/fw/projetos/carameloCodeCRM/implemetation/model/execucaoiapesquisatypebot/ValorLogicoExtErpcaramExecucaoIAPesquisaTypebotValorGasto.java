package br.org.coletivoJava.fw.projetos.carameloCodeCRM.implemetation.model.execucaoiapesquisatypebot;

import br.org.coletivoJava.fw.projetos.carameloCodeCRM.api.model.execucaoiapesquisatypebot.ValorLogicoExecucaoIAPesquisaTypebot;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.api.model.execucaoiapesquisatypebot.ValoresLogicosExecucaoIAPesquisaTypebot;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.implemetation.model.execucaoia.ValorLogicoExtErpcaramExecucaoIAValorGasto;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;

@ValorLogicoExecucaoIAPesquisaTypebot(calculo = ValoresLogicosExecucaoIAPesquisaTypebot.VALORGASTO)
public class ValorLogicoExtErpcaramExecucaoIAPesquisaTypebotValorGasto
        extends
        ValorLogicoExtErpcaramExecucaoIAValorGasto {

    public ValorLogicoExtErpcaramExecucaoIAPesquisaTypebotValorGasto(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    @Override
    public Object getValor(Object... pEntidade) {
        return super.getValor(pEntidade);
    }
}
