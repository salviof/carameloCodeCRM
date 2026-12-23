package org.coletivoJava.superBitsFW.webPaginas.config;

import javax.inject.Named;
import javax.enterprise.context.ApplicationScoped;
import java.io.Serializable;
import com.super_bits.modulosSB.SBCore.UtilGeral.MapaAcoesSistema;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.permissoes.ItfAcaoFormulario;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.acoes.ComoAcaoControllerEntidade;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.permissoes.ItfAcaoFormularioEntidade;

@Named
@ApplicationScoped
public class AcoesAtendimentoCrm_MeusChamadosMbGestao implements Serializable {

	public ItfAcaoFormulario getMeusChamadosMbGestao() {
		return (ItfAcaoFormulario) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMAtendimento.MEUS_CHAMADOS_MB_GESTAO");
	}

	public ComoAcaoControllerEntidade getMeusChamadosCtrAtivarDesativarEncaminhamento() {
		return (ComoAcaoControllerEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMAtendimento.MEUS_CHAMADOS_CTR_ATIVAR_DESATIVAR_ENCAMINHAMENTO");
	}

	public ItfAcaoFormularioEntidade getMeusChamadosFrmNovo() {
		return (ItfAcaoFormularioEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMAtendimento.MEUS_CHAMADOS_FRM_NOVO");
	}

	public ComoAcaoControllerEntidade getMeusChamadosCtrSalvarMerge() {
		return (ComoAcaoControllerEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMAtendimento.MEUS_CHAMADOS_CTR_SALVAR_MERGE");
	}

	public ComoAcaoControllerEntidade getMeusChamadosCtrCriarChamado() {
		return (ComoAcaoControllerEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMAtendimento.MEUS_CHAMADOS_CTR_CRIAR_CHAMADO");
	}

	public ComoAcaoControllerEntidade getMeusChamadosCtrFecharChamado() {
		return (ComoAcaoControllerEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMAtendimento.MEUS_CHAMADOS_CTR_FECHAR_CHAMADO");
	}

	public ItfAcaoFormularioEntidade getMeusChamadosFrmListarTodosStatus() {
		return (ItfAcaoFormularioEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMAtendimento.MEUS_CHAMADOS_FRM_LISTAR_TODOS_STATUS");
	}

	public ItfAcaoFormularioEntidade getMeusChamadosFrmListarChamadosEmAtendimento() {
		return (ItfAcaoFormularioEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMAtendimento.MEUS_CHAMADOS_FRM_LISTAR_CHAMADOS_EM_ATENDIMENTO");
	}

	public ItfAcaoFormularioEntidade getMeusChamadosFrmListarChamadosAguardandoAtendimento() {
		return (ItfAcaoFormularioEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMAtendimento.MEUS_CHAMADOS_FRM_LISTAR_CHAMADOS_AGUARDANDO_ATENDIMENTO");
	}

	public ItfAcaoFormularioEntidade getMeusChamadosFrmChamadosAtender() {
		return (ItfAcaoFormularioEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMAtendimento.MEUS_CHAMADOS_FRM_CHAMADOS_ATENDER");
	}

	public ItfAcaoFormularioEntidade getMeusChamadosFrmChamadosDefinirAtendimento() {
		return (ItfAcaoFormularioEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMAtendimento.MEUS_CHAMADOS_FRM_CHAMADOS_DEFINIR_ATENDIMENTO");
	}

	public ItfAcaoFormularioEntidade getMeusChamadosFrmChamadosAtenderSolicitacaoAbrir() {
		return (ItfAcaoFormularioEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMAtendimento.MEUS_CHAMADOS_FRM_CHAMADOS_ATENDER_SOLICITACAO_ABRIR");
	}

	public ComoAcaoControllerEntidade getMeusChamadosCtrDefinirResponsavel() {
		return (ComoAcaoControllerEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMAtendimento.MEUS_CHAMADOS_CTR_DEFINIR_RESPONSAVEL");
	}

	public ComoAcaoControllerEntidade getMeusChamadosCtrAssumirChamado() {
		return (ComoAcaoControllerEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMAtendimento.MEUS_CHAMADOS_CTR_ASSUMIR_CHAMADO");
	}

	public ComoAcaoControllerEntidade getMeusChamadosCtrValidarChamado() {
		return (ComoAcaoControllerEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMAtendimento.MEUS_CHAMADOS_CTR_VALIDAR_CHAMADO");
	}

	public ComoAcaoControllerEntidade getMeusChamadosCtrAbandonarChamado() {
		return (ComoAcaoControllerEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMAtendimento.MEUS_CHAMADOS_CTR_ABANDONAR_CHAMADO");
	}

	public ComoAcaoControllerEntidade getMeusChamadosCtrNotificarCliente() {
		return (ComoAcaoControllerEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMAtendimento.MEUS_CHAMADOS_CTR_NOTIFICAR_CLIENTE");
	}

	public ComoAcaoControllerEntidade getMeusChamadosCtrGerarCodigoAcesso() {
		return (ComoAcaoControllerEntidade) MapaAcoesSistema
				.getAcaoDoSistemaByNomeUnico("FabAcaoCRMAtendimento.MEUS_CHAMADOS_CTR_GERAR_CODIGO_ACESSO");
	}
}