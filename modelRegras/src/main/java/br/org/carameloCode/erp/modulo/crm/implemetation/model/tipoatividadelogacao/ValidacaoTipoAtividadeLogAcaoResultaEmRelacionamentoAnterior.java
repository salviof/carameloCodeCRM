package br.org.carameloCode.erp.modulo.crm.implemetation.model.tipoatividadelogacao;

import com.super_bits.modulosSB.SBCore.modulos.objetos.validador.ValidacaoGenerica;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.Atividade.tipoAtividade.TipoAtividadeLogAcao;
import br.org.carameloCode.erp.modulo.crm.api.model.tipoatividadelogacao.ValidadorTipoAtividadeLogAcao;
import br.org.carameloCode.erp.modulo.crm.api.model.tipoatividadelogacao.ValidadoresTipoAtividadeLogAcao;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import java.util.ArrayList;
import com.super_bits.modulosSB.SBCore.ConfigGeral.CarameloCode;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import java.util.List;
import com.super_bits.modulosSB.SBCore.modulos.objetos.validador.ErroValidacao;

@ValidadorTipoAtividadeLogAcao(validador = ValidadoresTipoAtividadeLogAcao.RESULTAEMRELACIONAMENTOANTERIOR)
public class ValidacaoTipoAtividadeLogAcaoResultaEmRelacionamentoAnterior
		extends
			ValidacaoGenerica<TipoAtividadeLogAcao> {

	public ValidacaoTipoAtividadeLogAcaoResultaEmRelacionamentoAnterior(
			ItfCampoInstanciado pCampo) {
		super(pCampo);
	}

	@Override
	public List validar(java.lang.Object o) throws ErroValidacao {
		CarameloCode
				.getServicoMensagemFireForget()
				.enviarMsgErroAoUsuario(
						"A Validação do campo  Gera Retorno a Relacionamento Anterior não foi implementada");
		return new ArrayList<>();
	}

	public TipoAtividadeLogAcao getTipoAtividadeLogAcao() {
		return getObjetoDoAtributo();
	}
}