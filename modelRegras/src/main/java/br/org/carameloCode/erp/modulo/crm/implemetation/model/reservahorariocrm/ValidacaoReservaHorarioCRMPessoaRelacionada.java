package br.org.carameloCode.erp.modulo.crm.implemetation.model.reservahorariocrm;

import com.super_bits.modulosSB.SBCore.modulos.objetos.validador.ValidacaoGenerica;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.agenda.ReservaHorarioCRM;
import br.org.carameloCode.erp.modulo.crm.api.model.reservahorariocrm.ValidadorReservaHorarioCRM;
import br.org.carameloCode.erp.modulo.crm.api.model.reservahorariocrm.ValidadoresReservaHorarioCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.Pessoa;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import java.util.ArrayList;
import com.super_bits.modulosSB.SBCore.ConfigGeral.CarameloCode;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import java.util.List;
import com.super_bits.modulosSB.SBCore.modulos.objetos.validador.ErroValidacao;

@ValidadorReservaHorarioCRM(validador = ValidadoresReservaHorarioCRM.PESSOARELACIONADA)
public class ValidacaoReservaHorarioCRMPessoaRelacionada
        extends
        ValidacaoGenerica<ReservaHorarioCRM> {

    public ValidacaoReservaHorarioCRMPessoaRelacionada(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    @Override
    public List validar(java.lang.Object o) throws ErroValidacao {
        if (o != null) {
            Pessoa p = (Pessoa) o;
            if (getReservaHorarioCRM().getAtendidoResponsavel() == null) {
                if (p.getCPinst("contatoPrincipal").getValor() != null) {
                    getReservaHorarioCRM().setAtendidoResponsavel(p.getContatoPrincipal().getUsuarioVinculado());
                }
            }
        }
        return new ArrayList<>();
    }

    public ReservaHorarioCRM getReservaHorarioCRM() {
        return getObjetoDoAtributo();
    }
}
