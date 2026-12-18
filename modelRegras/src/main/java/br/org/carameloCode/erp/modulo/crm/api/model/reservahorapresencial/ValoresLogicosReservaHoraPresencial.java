package br.org.carameloCode.erp.modulo.crm.api.model.reservahorapresencial;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.agenda.ReservaHoraPresencial;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoReferenciaEntidade;

@InfoReferenciaEntidade(tipoObjeto = ReservaHoraPresencial.class)
public enum ValoresLogicosReservaHoraPresencial {
	TEXTOLOCALIZACAO, DESCRICAO, VALORRESERVA, CHAVEPIX, FOIPAGO, CODIGORESERVA, ATENDIDORESPONSAVEL, DISPONIVELPARACONFIRMACAO
}