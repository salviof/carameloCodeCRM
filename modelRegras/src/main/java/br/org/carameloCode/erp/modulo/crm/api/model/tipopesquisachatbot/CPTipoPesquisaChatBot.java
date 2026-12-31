package br.org.carameloCode.erp.modulo.crm.api.model.tipopesquisachatbot;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot.TipoPesquisaChatBot;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoReferenciaEntidade;

@InfoReferenciaEntidade(tipoObjeto = TipoPesquisaChatBot.class)
public enum CPTipoPesquisaChatBot {
	_ID, _NOME, _LINK, _DADOSEXTRAS, _PERSONACOAUTORIA;

	public static final String id = "id";
	public static final String nome = "nome";
	public static final String link = "link";
	public static final String dadosextras = "dadosExtras";
	public static final String personacoautoria = "personaCoautoria";
}