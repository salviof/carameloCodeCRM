package br.org.carameloCode.erp.modulo.crm.implemetation.model.emailrecebido;

import com.super_bits.marketing.Util.UtilCRCEmailAvancado;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringValidador;
import com.super_bits.modulosSB.SBCore.modulos.objetos.calculos.ValorLogicoCalculoGenerico;
import br.org.carameloCode.erp.modulo.crm.api.model.emailrecebido.ValorLogicoEmailRecebido;
import br.org.carameloCode.erp.modulo.crm.api.model.emailrecebido.ValoresLogicosEmailRecebido;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.mail.emailRecebido.EmailRecebido;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;

@ValorLogicoEmailRecebido(calculo = ValoresLogicosEmailRecebido.LINKWEBMAIL)
public class ValorLogicoEmailRecebidoLinkWebmail
        extends
        ValorLogicoCalculoGenerico {

    public ValorLogicoEmailRecebidoLinkWebmail(ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    /**
     * Link da mensagem no webmail da caixa que a recebeu
     *
     * @see UtilCRCEmailAvancado#getLinkWebmail
     */
    @Override
    public Object getValor(Object... pEntidade) {
        EmailRecebido email = getEmailRecebido();
        if (UtilCRCStringValidador.isNuloOuEmbranco(email.getLinkWebmail()) && email.getCaixaPostal() != null) {
            email.setLinkWebmail(UtilCRCEmailAvancado.getLinkWebmail(email.getCaixaPostal().getUsuarioRecepcao(),
                    email.getPastaImap(), email.getIdImap()));
        }
        return email.getLinkWebmail();
    }

    public EmailRecebido getEmailRecebido() {
        return (EmailRecebido) getCampoInst().getObjetoRaizDoAtributo();
    }
}
