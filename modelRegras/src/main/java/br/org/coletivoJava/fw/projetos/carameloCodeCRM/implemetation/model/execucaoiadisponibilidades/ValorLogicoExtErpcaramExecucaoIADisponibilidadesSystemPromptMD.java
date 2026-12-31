package br.org.coletivoJava.fw.projetos.carameloCodeCRM.implemetation.model.execucaoiadisponibilidades;

import br.org.carameloCode.erp.modulo.ia.entidadesJPA.instrucao.InstrucaoIA;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.instrucao.InstrucaoIAPlaceHolders;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.api.model.execucaoiadisponibilidades.ValorLogicoExecucaoIADisponibilidades;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.api.model.execucaoiadisponibilidades.ValoresLogicosExecucaoIADisponibilidades;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.implemetation.model.execucaoia.ValorLogicoExtErpcaramExecucaoIASystemPromptMD;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import java.util.List;
import javax.persistence.EntityManager;

@ValorLogicoExecucaoIADisponibilidades(calculo = ValoresLogicosExecucaoIADisponibilidades.SYSTEMPROMPTMD)
public class ValorLogicoExtErpcaramExecucaoIADisponibilidadesSystemPromptMD
        extends
        ValorLogicoExtErpcaramExecucaoIASystemPromptMD {

    public ValorLogicoExtErpcaramExecucaoIADisponibilidadesSystemPromptMD(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    /**
     * Sem os marcadores do Mautic: a configuração da agenda não gera texto
     * para contatos.
     */
    @Override
    public InstrucaoIAPlaceHolders gerarPlaceHolder() {
        return null;
    }

    /**
     * O estado atual (escopo geral, tipos de reserva e disponibilidades) vai no
     * rodapé do diálogo, montado a cada proposta pelo ModuloCRM_IA, e não aqui:
     * assim a IA sempre recebe o que está gravado no momento do pedido.
     */
    @Override
    public List<InstrucaoIA> getInstrucoesExecucao(EntityManager em) {
        return super.getInstrucoesExecucao(em);
    }

}
