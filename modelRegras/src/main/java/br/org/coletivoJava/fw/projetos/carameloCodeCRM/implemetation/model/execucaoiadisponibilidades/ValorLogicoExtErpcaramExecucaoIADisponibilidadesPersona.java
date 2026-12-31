package br.org.coletivoJava.fw.projetos.carameloCodeCRM.implemetation.model.execucaoiadisponibilidades;

import br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucaoAtividade.ExecucaoIADisponibilidades;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.api.model.execucaoiadisponibilidades.ValorLogicoExecucaoIADisponibilidades;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.api.model.execucaoiadisponibilidades.ValoresLogicosExecucaoIADisponibilidades;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.implemetation.model.execucaoia.ValorLogicoExtErpcaramExecucaoIAPersona;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;

@ValorLogicoExecucaoIADisponibilidades(calculo = ValoresLogicosExecucaoIADisponibilidades.PERSONA)
public class ValorLogicoExtErpcaramExecucaoIADisponibilidadesPersona
        extends
        ValorLogicoExtErpcaramExecucaoIAPersona {

    public ValorLogicoExtErpcaramExecucaoIADisponibilidadesPersona(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    /**
     * Sem persona gravada, usa a persona ativa com o tipo de persona "Agenda".
     */
    @Override
    public Object getValor(Object... pEntidade) {
        ExecucaoIADisponibilidades execucao = getExecucao();
        if (execucao.getPersona() == null) {
            execucao.setPersona(ExecucaoIADisponibilidades.getPersonaAgenda());
        }
        if (execucao.getPersona() != null) {
            return execucao.getPersona();
        }
        return super.getValor(pEntidade);
    }

    public ExecucaoIADisponibilidades getExecucao() {
        return (ExecucaoIADisponibilidades) getCampoInst().getObjetoRaizDoAtributo();
    }
}
