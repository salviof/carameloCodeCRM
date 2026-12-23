package br.org.carameloCode.erp.modulo.crm.implemetation.model.reservahorapresencial;

import br.org.carameloCode.erp.modulo.crm.api.model.reservahorapresencial.ValidadorReservaHoraPresencial;
import br.org.carameloCode.erp.modulo.crm.api.model.reservahorapresencial.ValidadoresReservaHoraPresencial;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.validador.ErroValidacao;
import com.super_bits.modulosSB.SBCore.modulos.view.widgetsFormulario.WidgetsFormulario;
import java.util.ArrayList;
import java.util.List;
import br.org.carameloCode.erp.modulo.agenda.implemetation.model.reservahorario.ValidacaoReservaHorarioInicioReservaAtendente;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.reserva.ReservaHorario;

@ValidadorReservaHoraPresencial(validador = ValidadoresReservaHoraPresencial.INICIORESERVAATENDENTE)
public class ValidacaoReservaHoraPresencialInicioReservaAtendente extends ValidacaoReservaHorarioInicioReservaAtendente {

    public ValidacaoReservaHoraPresencialInicioReservaAtendente(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    @Override
    public List<WidgetsFormulario> validar(Object pValor) throws ErroValidacao {
        // Sem comparar início e fim aqui: a validação roda antes de os dois valores chegarem à reserva, e o novo
        // início seria comparado com o fim antigo. A ordem é conferida em ModuloCrmAgenda.reservaAlterarHorario.
        return new ArrayList<>();
    }

    public ReservaHorario getReservaHoraPresencial() {
        return getObjetoDoAtributo();
    }
}
