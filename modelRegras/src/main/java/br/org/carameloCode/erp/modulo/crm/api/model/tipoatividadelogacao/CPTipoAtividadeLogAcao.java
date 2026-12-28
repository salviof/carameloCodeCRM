package br.org.carameloCode.erp.modulo.crm.api.model.tipoatividadelogacao;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.Atividade.tipoAtividade.TipoAtividadeLogAcao;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoReferenciaEntidade;

@InfoReferenciaEntidade(tipoObjeto = TipoAtividadeLogAcao.class)
public enum CPTipoAtividadeLogAcao {
	_NOMEUNICOACAO;

	public static final String nomeunicoacao = "nomeUnicoAcao";
}