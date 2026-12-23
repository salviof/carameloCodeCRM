package br.org.carameloCode.erp.modulo.crm.implemetation.model.reservahorariocrm;

import com.super_bits.modulosSB.SBCore.modulos.objetos.validador.ValidacaoGenerica;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.agenda.ReservaHorarioCRM;
import br.org.carameloCode.erp.modulo.crm.api.model.reservahorariocrm.ValidadorReservaHorarioCRM;
import br.org.carameloCode.erp.modulo.crm.api.model.reservahorariocrm.ValidadoresReservaHorarioCRM;
import java.util.ArrayList;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import java.util.List;
import com.super_bits.modulosSB.SBCore.modulos.objetos.validador.ErroValidacao;

@ValidadorReservaHorarioCRM(validador = ValidadoresReservaHorarioCRM.INICIORESERVAATENDENTE)
public class ValidacaoReservaHorarioCRMInicioReservaAtendente
		extends
			ValidacaoGenerica<ReservaHorarioCRM> {

	public ValidacaoReservaHorarioCRMInicioReservaAtendente(
			ItfCampoInstanciado pCampo) {
		super(pCampo);
	}

	@Override
	public List validar(java.lang.Object o) throws ErroValidacao {
        // Sem comparar início e fim aqui: a validação roda antes de os dois valores chegarem à reserva, e o novo
        // início seria comparado com o fim antigo. A ordem é conferida em ModuloCrmAgenda.reservaAlterarHorario.
        return new ArrayList<>();
	}

	public ReservaHorarioCRM getReservaHorarioCRM() {
		return getObjetoDoAtributo();
	}
}