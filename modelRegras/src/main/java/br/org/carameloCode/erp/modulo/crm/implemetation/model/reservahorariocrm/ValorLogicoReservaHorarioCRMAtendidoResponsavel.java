package br.org.carameloCode.erp.modulo.crm.implemetation.model.reservahorariocrm;

import com.super_bits.modulosSB.SBCore.modulos.objetos.calculos.ValorLogicoCalculoGenerico;
import br.org.carameloCode.erp.modulo.crm.api.model.reservahorariocrm.ValorLogicoReservaHorarioCRM;
import br.org.carameloCode.erp.modulo.crm.api.model.reservahorariocrm.ValoresLogicosReservaHorarioCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.agenda.ReservaHorarioCRM;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;

@ValorLogicoReservaHorarioCRM(calculo = ValoresLogicosReservaHorarioCRM.ATENDIDORESPONSAVEL)
public class ValorLogicoReservaHorarioCRMAtendidoResponsavel
        extends
        ValorLogicoCalculoGenerico {

    public ValorLogicoReservaHorarioCRMAtendidoResponsavel(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    @Override
    public Object getValor(Object... pEntidade) {
        if (getReservaHorarioCRM().getAtendidoResponsavel() == null) {
            if (getReservaHorarioCRM().getPessoaRelacionada() == null) {
                return getReservaHorarioCRM().getAtendidoResponsavel();
            }
            if (!getReservaHorarioCRM().getContatosAtendidos().isEmpty()) {
                if (getReservaHorarioCRM().getAtendidoResponsavel() == null) {
                    if (getReservaHorarioCRM().getContatosAtendidos().size() == 1) {
                        getReservaHorarioCRM().setAtendidoResponsavel(getReservaHorarioCRM().getContatosAtendidos().get(0).getUsuarioVinculado());
                    }
                }
            }

        } else {
            if (!getReservaHorarioCRM().getContatosAtendidos().isEmpty()) {
                if (getReservaHorarioCRM().getContatosAtendidos().size() == 1) {
                    getReservaHorarioCRM().setAtendidoResponsavel(getReservaHorarioCRM().getContatosAtendidos().get(0).getUsuarioVinculado());
                }
            }
        }
        return getReservaHorarioCRM().getAtendidoResponsavel();
    }

    public ReservaHorarioCRM getReservaHorarioCRM() {
        return (ReservaHorarioCRM) getCampoInst().getObjetoRaizDoAtributo();
    }
}
