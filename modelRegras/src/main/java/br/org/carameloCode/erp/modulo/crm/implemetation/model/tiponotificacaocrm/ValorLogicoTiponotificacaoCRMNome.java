package br.org.carameloCode.erp.modulo.crm.implemetation.model.tiponotificacaocrm;

import br.org.carameloCode.erp.modulo.crm.api.model.tiponotificacaocrm.ValorLogicoTiponotificacaoCRM;
import br.org.carameloCode.erp.modulo.crm.api.model.tiponotificacaocrm.ValoresLogicosTiponotificacaoCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.tipoNotificacao.FabTipoNotificacao;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.tipoNotificacao.TiponotificacaoCRM;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.implemetation.model.tiponotificacao.ValorLogicoExtErpcaramTipoNotificacaoNome;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import java.util.Arrays;
import java.util.Optional;

@ValorLogicoTiponotificacaoCRM(calculo = ValoresLogicosTiponotificacaoCRM.NOME)
public class ValorLogicoTiponotificacaoCRMNome
        extends
        ValorLogicoExtErpcaramTipoNotificacaoNome {

    public ValorLogicoTiponotificacaoCRMNome(ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    @Override
    public Object getValor(Object... pEntidade) {
        if (getTiponotificacaoCRM().getId() != null) {
            if (getTiponotificacaoCRM().getId() >= 1000000) {
                Optional<FabTipoNotificacao> pesquisTipo = Arrays.stream(FabTipoNotificacao.values()).filter(tp -> tp.getRegistro().getId().equals(getTipoNotificacao().getId())).findFirst();
                if (pesquisTipo.isPresent()) {
                    getTiponotificacaoCRM().setNome(pesquisTipo.get().getRegistro().getNome());
                }
            }
        }

        return super.getValor(pEntidade); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
    }

    public TiponotificacaoCRM getTiponotificacaoCRM() {
        return (TiponotificacaoCRM) getCampoInst().getObjetoRaizDoAtributo();
    }
}
