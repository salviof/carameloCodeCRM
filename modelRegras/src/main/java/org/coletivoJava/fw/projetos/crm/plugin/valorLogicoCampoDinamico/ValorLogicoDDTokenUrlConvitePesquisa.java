/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.coletivoJava.fw.projetos.crm.plugin.valorLogicoCampoDinamico;

import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmCliente.FabAcaoCRMCliente;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot.ConvitePesquisa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.dadosDinamicos.DadoCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.wtzpModeloMKT.MensagemMktWhatsapp;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.permissoes.token.ItfTokenAcessoDinamico;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.calculos.ValorLogicoCalculoGenerico;

/**
 *
 * @author salvio
 */
public class ValorLogicoDDTokenUrlConvitePesquisa extends
        ValorLogicoCalculoGenerico {

    public ValorLogicoDDTokenUrlConvitePesquisa(ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    private boolean valordefinido = false;

    /**
     * O convite e a mensagem são informados por quem envia (ver
     * ModuloCRMAtendimento.contatoProspectoEnviarWhatsAppMtk). Sem eles,
     * devolve o último link gravado no dado, se houver.
     */
    @Override
    public Object getValor(Object... pEntidade) {
        if (getConvitePesquisa() == null || getMensagem() == null) {
            // dado novo começa com o nome desta classe (valor padrão do tipo)
            String gravado = getDadoDinamico().getValorEnpacotado();
            return gravado != null && gravado.startsWith("http") ? gravado : null;
        }
        if (!valordefinido) {
            ItfTokenAcessoDinamico token = SBCore.getServicoPermissao()
                    .gerarTokenDinamico(FabAcaoCRMCliente.FORM_CHAT_INTERATIVO_FRM_INTERACAO, getConvitePesquisa(), getMensagem().getContato().getEmail());
            String url = SBCore.getServicoVisualizacao().getEndrRemotoFormularioTokenAcesso(token);

            getConvitePesquisa().setLink(url);
            valordefinido = true;
        }
        return getConvitePesquisa().getLink();
    }

    public DadoCRM getDadoDinamico() {
        return (DadoCRM) getCampoInst().getObjetoDoAtributo();
    }

    private ConvitePesquisa convitePesquisa;
    private MensagemMktWhatsapp mensagem;

    public MensagemMktWhatsapp getMensagem() {
        return mensagem;
    }

    public void setMensagem(MensagemMktWhatsapp mensagem) {
        this.mensagem = mensagem;
    }

    public ConvitePesquisa getConvitePesquisa() {
        return convitePesquisa;
    }

    public void setConvitePesquisa(ConvitePesquisa convitePesquisa) {
        this.convitePesquisa = convitePesquisa;
        valordefinido = false;
    }

}
