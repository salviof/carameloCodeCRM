/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.coletivoJava.fw.projetos.crm.plugin.valorLogicoCampoDinamico;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.dadosDinamicos.DadoCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.contatoProspecto.ContatoProspecto;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuario.UsuarioCRM;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmCliente.FabAcaoCRMCliente;
import com.super_bits.modulos.SBAcessosModel.model.tokens.tokenLoginDinamico.TokenAcessoDinamico;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.marketing.Util.UtilCRMUrlTokenAcesso;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.calculos.ValorLogicoCalculoGenerico;

/**
 *
 * @author salvio
 */
public class ValorLogicoDDTokenAgendaAtendimento extends
        ValorLogicoCalculoGenerico {

    public ValorLogicoDDTokenAgendaAtendimento(ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    public Object getValor(Object... pEntidade) {

        UsuarioCRM usuarioAtendimento = null;

        ContatoProspecto contato = (ContatoProspecto) getDadoDinamico().getProspectoEmpresa().getCPinst("contatoPrincipal").getValorComoEntidadeSimples();
        if (contato == null) {
            getDadoDinamico().setValorEmpacotado(null);
            return null;
        }
        usuarioAtendimento = contato.getProspecto().getUsuarioAtendimento();
        if (usuarioAtendimento == null) {
            usuarioAtendimento = contato.getProspecto().getUsuarioResponsavel();
        }
        if (usuarioAtendimento == null) {
            // sem agenda para abrir, leva ao painel do cliente
            String urlPainel = UtilCRMUrlTokenAcesso.getUrlPainelCliente(contato);
            getDadoDinamico().setValorEmpacotado(urlPainel);
            return urlPainel;
        }
        TokenAcessoDinamico token = (TokenAcessoDinamico) SBCore.getServicoPermissao().gerarTokenDinamico(FabAcaoCRMCliente.RESERVAS_MB_GESTAO,
                usuarioAtendimento, contato.getEmail());

        String url = UtilCRMUrlTokenAcesso.getUrl(token);
        getDadoDinamico().setValorEmpacotado(url);
        return url;

    }

    public DadoCRM getDadoDinamico() {
        return (DadoCRM) getCampoInst().getObjetoDoAtributo();
    }

}
