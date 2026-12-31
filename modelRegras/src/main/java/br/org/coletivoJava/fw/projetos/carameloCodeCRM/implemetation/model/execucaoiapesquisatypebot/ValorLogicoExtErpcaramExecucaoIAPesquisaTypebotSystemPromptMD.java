package br.org.coletivoJava.fw.projetos.carameloCodeCRM.implemetation.model.execucaoiapesquisatypebot;

import com.super_bits.modulosSB.SBCore.modulos.objetos.calculos.ValorLogicoCalculoGenerico;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.api.model.execucaoiapesquisatypebot.ValorLogicoExecucaoIAPesquisaTypebot;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.api.model.execucaoiapesquisatypebot.ValoresLogicosExecucaoIAPesquisaTypebot;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucaoAtividade.ExecucaoIAPesquisaTypebot;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;

@ValorLogicoExecucaoIAPesquisaTypebot(calculo = ValoresLogicosExecucaoIAPesquisaTypebot.SYSTEMPROMPTMD)
public class ValorLogicoExtErpcaramExecucaoIAPesquisaTypebotSystemPromptMD
		extends
			ValorLogicoCalculoGenerico {

	public ValorLogicoExtErpcaramExecucaoIAPesquisaTypebotSystemPromptMD(
			ItfCampoInstanciado pCampo) {
		super(pCampo);
	}

	@Override
	public Object getValor(Object... pEntidade) {
		return super.getValor(pEntidade);
	}
}