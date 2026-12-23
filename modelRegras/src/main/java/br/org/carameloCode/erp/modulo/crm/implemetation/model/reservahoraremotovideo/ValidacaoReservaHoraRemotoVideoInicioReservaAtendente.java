package br.org.carameloCode.erp.modulo.crm.implemetation.model.reservahoraremotovideo;

import br.org.carameloCode.erp.modulo.crm.api.model.reservahoraremotovideo.ValidadorReservaHoraRemotoVideo;
import br.org.carameloCode.erp.modulo.crm.api.model.reservahoraremotovideo.ValidadoresReservaHoraRemotoVideo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.validador.ErroValidacao;
import com.super_bits.modulosSB.SBCore.modulos.view.widgetsFormulario.WidgetsFormulario;
import java.util.ArrayList;
import java.util.List;
import br.org.carameloCode.erp.modulo.agenda.implemetation.model.reservahorario.ValidacaoReservaHorarioInicioReservaAtendente;

@ValidadorReservaHoraRemotoVideo(validador = ValidadoresReservaHoraRemotoVideo.INICIORESERVAATENDENTE)
public class ValidacaoReservaHoraRemotoVideoInicioReservaAtendente extends ValidacaoReservaHorarioInicioReservaAtendente {

    public ValidacaoReservaHoraRemotoVideoInicioReservaAtendente(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    @Override
    public List<WidgetsFormulario> validar(Object pValor) throws ErroValidacao {
        // Sem comparar início e fim aqui: a validação roda antes de os dois valores chegarem à reserva, e o novo
        // início seria comparado com o fim antigo. A ordem é conferida em ModuloCrmAgenda.reservaAlterarHorario.
        return new ArrayList<>();
    }

}
