package br.org.carameloCode.erp.modulo.crm.implemetation.model.convitepesquisa;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot.ConvitePesquisa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.contatoProspecto.ContatoProspecto;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmCliente.FabAcaoCRMCliente;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.permissoes.token.ItfTokenAcessoDinamico;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.calculos.ValorLogicoCalculoGenerico;
import br.org.carameloCode.erp.modulo.crm.api.model.convitepesquisa.ValorLogicoConvitePesquisa;
import br.org.carameloCode.erp.modulo.crm.api.model.convitepesquisa.ValoresLogicosConvitePesquisa;

@ValorLogicoConvitePesquisa(calculo = ValoresLogicosConvitePesquisa.LINK)
public class ValorLogicoConvitePesquisaLink extends ValorLogicoCalculoGenerico {

    public ValorLogicoConvitePesquisaLink(ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    private boolean valordefinido = false;

    @Override
    public Object getValor(Object... pEntidade) {

        // sem id (convite ainda não gravado) o token apontaria para "null"
        if (!valordefinido && getConvitePesquisa().getId() != null && getConvitePesquisa().getPessoa() != null) {

            ContatoProspecto contato = null;
            if (getConvitePesquisa().getContatoAtendidoResponsavel() != null) {
                contato = getConvitePesquisa().getContatoAtendidoResponsavel();
            } else {
                contato = (ContatoProspecto) getConvitePesquisa().getPessoa().getCPinst("contatoPrincipal").getValor();
            }

            if (contato != null) {
                ItfTokenAcessoDinamico token = SBCore.getServicoPermissao()
                        .gerarTokenDinamico(FabAcaoCRMCliente.FORM_CHAT_INTERATIVO_FRM_INTERACAO, getConvitePesquisa(), contato.getEmail());
                String url = SBCore.getServicoVisualizacao().getEndrRemotoFormularioTokenAcesso(token);
                getConvitePesquisa().setLink(url);
                valordefinido = true;
            }
        }

        return getConvitePesquisa().getLink();
    }

    public ConvitePesquisa getConvitePesquisa() {
        return (ConvitePesquisa) getCampoInst().getObjetoDoAtributo();
    }
}
