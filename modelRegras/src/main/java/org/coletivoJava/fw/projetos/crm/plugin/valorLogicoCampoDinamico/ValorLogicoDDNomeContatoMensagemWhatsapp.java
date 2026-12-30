/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.coletivoJava.fw.projetos.crm.plugin.valorLogicoCampoDinamico;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.dadosDinamicos.DadoCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.wtzpModeloMKT.MensagemMktWhatsapp;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.calculos.ValorLogicoCalculoGenerico;

/**
 * Nome do contato que está recebendo a mensagem de WhatsApp.
 *
 * O nome da classe precisa começar com ValorLogicoDD: é assim que
 * UtilCRCReflexaoCampoLogicoDinamico a localiza pelo valor padrão do tipo de
 * dado.
 *
 * @author salvio
 */
public class ValorLogicoDDNomeContatoMensagemWhatsapp extends
        ValorLogicoCalculoGenerico {

    private MensagemMktWhatsapp mensagem;

    public ValorLogicoDDNomeContatoMensagemWhatsapp(ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    /**
     * A mensagem é informada por quem envia (ver
     * ModuloCRMAtendimento.contatoProspectoEnviarWhatsAppMtk). Sem ela, devolve
     * o nome gravado no último envio, se houver.
     */
    @Override
    public Object getValor(Object... pEntidade) {
        if (mensagem == null) {
            // dado novo começa com o nome desta classe (valor padrão do tipo)
            String gravado = getDadoDinamico().getValorEnpacotado();
            return gravado == null || gravado.contains(getClass().getSimpleName()) ? null : gravado;
        }
        return mensagem.getContato() == null ? null : mensagem.getContato().getNome();
    }

    public DadoCRM getDadoDinamico() {
        return (DadoCRM) getCampoInst().getObjetoDoAtributo();
    }

    public MensagemMktWhatsapp getMensagem() {
        return mensagem;
    }

    public void setMensagem(MensagemMktWhatsapp mensagem) {
        this.mensagem = mensagem;
    }

}
