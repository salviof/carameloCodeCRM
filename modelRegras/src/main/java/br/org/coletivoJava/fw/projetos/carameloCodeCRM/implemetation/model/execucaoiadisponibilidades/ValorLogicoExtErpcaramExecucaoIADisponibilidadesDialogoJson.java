package br.org.coletivoJava.fw.projetos.carameloCodeCRM.implemetation.model.execucaoiadisponibilidades;

import br.org.coletivoJava.fw.projetos.carameloCodeCRM.api.model.execucaoiadisponibilidades.ValorLogicoExecucaoIADisponibilidades;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.api.model.execucaoiadisponibilidades.ValoresLogicosExecucaoIADisponibilidades;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.implemetation.model.execucaoia.ValorLogicoExtErpcaramExecucaoIADialogoJson;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;

@ValorLogicoExecucaoIADisponibilidades(calculo = ValoresLogicosExecucaoIADisponibilidades.DIALOGOJSON)
public class ValorLogicoExtErpcaramExecucaoIADisponibilidadesDialogoJson
        extends
        ValorLogicoExtErpcaramExecucaoIADialogoJson {

    public ValorLogicoExtErpcaramExecucaoIADisponibilidadesDialogoJson(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    @Override
    public Object getValor(Object... pEntidade) {
        return super.getValor(pEntidade);
    }
}
