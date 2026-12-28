package br.org.carameloCode.erp.modulo.crm.implemetation.model.tipoatividadelogacao;

import com.super_bits.modulosSB.SBCore.modulos.objetos.calculos.ValorLogicoCalculoGenerico;
import br.org.carameloCode.erp.modulo.crm.api.model.tipoatividadelogacao.ValorLogicoTipoAtividadeLogAcao;
import br.org.carameloCode.erp.modulo.crm.api.model.tipoatividadelogacao.ValoresLogicosTipoAtividadeLogAcao;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.Atividade.tipoAtividade.TipoAtividadeLogAcao;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;

@ValorLogicoTipoAtividadeLogAcao(calculo = ValoresLogicosTipoAtividadeLogAcao.ATIVIDADEABERTAPELOUSUARIOLOGADO)
public class ValorLogicoTipoAtividadeLogAcaoAtividadeAbertaPeloUsuarioLogado
		extends
			ValorLogicoCalculoGenerico {

	public ValorLogicoTipoAtividadeLogAcaoAtividadeAbertaPeloUsuarioLogado(
			ItfCampoInstanciado pCampo) {
		super(pCampo);
	}

	public TipoAtividadeLogAcao getTipoAtividadeLogAcao() {
		return (TipoAtividadeLogAcao) getCampoInst().getObjetoRaizDoAtributo();
	}
}