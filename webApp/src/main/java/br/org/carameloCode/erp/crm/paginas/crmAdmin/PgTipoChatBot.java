/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.carameloCode.erp.crm.paginas.crmAdmin;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot.TipoPesquisaChatBot;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmAdmin.FabAcaoCrmAdmin;
import com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios.MB_paginaCadastroEntidades;
import com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios.reflexao.anotacoes.InfoPagina;
import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmAdmin.InfoAcaoCRMAdmin;

/**
 *
 * @author salvio
 */
@ViewScoped
@InfoAcaoCRMAdmin(acao = FabAcaoCrmAdmin.FORM_CHAT_MB_GESTAO)
@InfoPagina(nomeCurto = "TipoChatbot", tags = {"Tipo chatbot"})
@Named
public class PgTipoChatBot extends MB_paginaCadastroEntidades<TipoPesquisaChatBot> {

    @PostConstruct
    public void inicio() {
        adicionarAcaoDeEntidade(FabAcaoCrmAdmin.FORM_CHAT_FRM_EDITAR_COM_IA);
    }

}
