package br.org.carameloCode.erp.modulo.crm.api.model.convitepesquisa;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot.ConvitePesquisa;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoReferenciaEntidade;

@InfoReferenciaEntidade(tipoObjeto = ConvitePesquisa.class)
public enum ValoresLogicosConvitePesquisa {
	LINK, LINKPUBLICACAO, CODIGOACESSO
}