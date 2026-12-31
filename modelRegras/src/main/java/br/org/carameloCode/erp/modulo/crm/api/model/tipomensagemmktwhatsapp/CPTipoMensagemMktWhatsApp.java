package br.org.carameloCode.erp.modulo.crm.api.model.tipomensagemmktwhatsapp;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.wtzpModeloMKT.TipoMensagemMktWhatsApp;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoReferenciaEntidade;

@InfoReferenciaEntidade(tipoObjeto = TipoMensagemMktWhatsApp.class)
public enum CPTipoMensagemMktWhatsApp {
	_ID, _NOME, _TELEFONEPADRAO, _SLUGTEMPLATE, _ENVIOUNICO, _PARAMETROS, _ATIVO, _URLMENSAGEMPREVIEW, _TIPOPESQUISA;

	public static final String id = "id";
	public static final String nome = "nome";
	public static final String telefonepadrao = "telefonePadrao";
	public static final String slugtemplate = "slugTemplate";
	public static final String enviounico = "envioUnico";
	public static final String parametros = "parametros";
	public static final String ativo = "ativo";
	public static final String urlmensagempreview = "urlMensagemPreview";
	public static final String tipopesquisa = "tipoPesquisa";
}