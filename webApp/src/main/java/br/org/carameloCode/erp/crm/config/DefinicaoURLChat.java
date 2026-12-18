/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package br.org.carameloCode.erp.crm.config;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.grupo.FabGruposCRMCaramelo;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuario.UsuarioCRM;
import br.org.coletivoJava.fw.api.erp.chat.model.ComoGestorUrlClienteChat;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCObjetoSB;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCReflexaoEntidade;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCReflexaoObjeto;
import com.super_bits.modulosSB.SBCore.modulos.ManipulaArquivo.UtilCRCArquivos;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoUsuario;
import com.super_bits.modulosSB.webPaginas.ConfigGeral.FabConfigModuloWebAppGenerico;
import org.coletivojava.fw.utilCoreBase.UtilCRCReflexaoObjetoSimples;
import org.coletivojava.fw.api.tratamentoErros.FabErro;
import java.net.URI;
import java.net.URISyntaxException;

/**
 *
 * @author salvio
 */
public class DefinicaoURLChat implements ComoGestorUrlClienteChat {

    private final String SUBDOMINIO_PADRAO_ATENDIMENTO = "chatatendimento";
    private final String SUBDOMINIO_PADRAO_FORNECEDOR = "chatcomunidade";
    private final String SUBDOMINIO_PADRAO_CLIENTE = "chatcliente";
    private final String SUBDOMINIO_PADRAO_FULL_CHAT = "chat";

    private String dominioPrincipal;

    private String urlChatFull;

    /**
     * URL base do kiosk do chat (Element) para o usuário, sem a sala:
     * https://&lt;subdomínio do grupo&gt;.&lt;domínio principal&gt;/?modo=kiosk&amp;incorporado=crm&amp;sso=Casanova
     *
     * O subdomínio vem do grupo do usuário recebido (não do usuário logado:
     * ServicoComunicacaoCRM pede a URL de um atendente pelo e-mail).
     */
    @Override
    public String getUrlChatBaseUsuario(ComoUsuario pUsuario) {
        StringBuilder urlChat = new StringBuilder();
        urlChat.append("https://");
        urlChat.append(getSubdominio(pUsuario));
        urlChat.append(".");
        urlChat.append(getDominioPrincipal());
        // incorporado=crm: o kiosk avisa o CRM (postMessage) quando a sala fica pronta (matrix/salaDebate)
        urlChat.append("/?modo=kiosk&incorporado=crm&sso=Casanova");
        //https://chatatendimento.casanovadigital.com.br/?modo=kiosk&incorporado=crm&sso=Casanova&salaConversa=%23chamadocliente214_ct%3Acasanovadigital.com.br

        return urlChat.toString();
    }

    private String getSubdominio(ComoUsuario pUsuario) {
        if (pUsuario == null || pUsuario.getGrupo() == null || pUsuario.getGrupo().getId() == null) {
            return SUBDOMINIO_PADRAO_FULL_CHAT;
        }
        Object idGrupo = pUsuario.getGrupo().getId();
        if (idGrupo.equals(FabGruposCRMCaramelo.CRM_CLIENTE.getRegistro().getId())) {
            return SUBDOMINIO_PADRAO_CLIENTE;
        }
        if (idGrupo.equals(FabGruposCRMCaramelo.CRM_ATENDIMENTO.getRegistro().getId())) {
            return SUBDOMINIO_PADRAO_ATENDIMENTO;
        }
        if (idGrupo.equals(FabGruposCRMCaramelo.CRM_CONVIDADO.getRegistro().getId())) {
            return SUBDOMINIO_PADRAO_FORNECEDOR;
        }
        if (UsuarioCRM.class.equals(UtilCRCReflexaoObjeto.getClassExtraindoProxy(pUsuario.getClass().getSimpleName()))) {
            return SUBDOMINIO_PADRAO_ATENDIMENTO;
        }
        return SUBDOMINIO_PADRAO_FULL_CHAT;
    }

    /**
     * Domínio principal a partir do domínio da aplicação, tirando o primeiro
     * nível: https://crm.casanovadigital.com.br/ → casanovadigital.com.br.
     */
    private String getDominioPrincipal() {
        if (dominioPrincipal == null) {
            String urlAplicacao = FabConfigModuloWebAppGenerico.URL_DOMINIO_APLICACAO.getValorParametroSistema();
            String host = null;
            try {
                host = new URI(urlAplicacao.trim()).getHost();
            } catch (URISyntaxException | NullPointerException ex) {
                SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "URL_DOMINIO_APLICACAO inválida para montar a URL do chat: " + urlAplicacao, ex);
            }
            if (host == null) {
                return "";
            }
            String[] partes = host.split("\\.");
            if (partes.length > 2) {
                host = host.substring(host.indexOf('.') + 1);
            }
            dominioPrincipal = host;
        }
        return dominioPrincipal;
    }

}
