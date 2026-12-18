package org.coletivoJava.superBitsFW.webPaginas.config;

import javax.inject.Named;
import javax.enterprise.context.ApplicationScoped;
import java.io.Serializable;
import com.super_bits.modulosSB.SBCore.UtilGeral.MapaAcoesSistema;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.permissoes.ItfAcaoFormulario;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.permissoes.ItfAcaoFormularioEntidade;

@Named
@ApplicationScoped
public class AcoesClienteContato_ConversaMb implements Serializable {

	public ItfAcaoFormulario getConversaMb() {
		return (ItfAcaoFormulario) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMCliente.CONVERSA_MB");
	}

	public ItfAcaoFormularioEntidade getConversaFrmEscolhaAtendimento() {
		return (ItfAcaoFormularioEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMCliente.CONVERSA_FRM_ESCOLHA_ATENDIMENTO");
	}

	public ItfAcaoFormularioEntidade getConversaFrmChat() {
		return (ItfAcaoFormularioEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMCliente.CONVERSA_FRM_CHAT");
	}

	public ItfAcaoFormularioEntidade getConversaFrmChatConsultor() {
		return (ItfAcaoFormularioEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMCliente.CONVERSA_FRM_CHAT_CONSULTOR");
	}
}