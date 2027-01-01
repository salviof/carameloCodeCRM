package br.org.carameloCode.erp.crm.paginas.crmCliente;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.Atividade.AtividadeCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot.ConvitePesquisa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuarioCliente.UsuarioCrmCliente;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmCliente.FabAcaoCRMCliente;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmCliente.InfoAcaoCRMCliente;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.TIPO_PARTE_URL;
import com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios.MB_paginaCadastroEntidades;
import com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios.reflexao.anotacoes.InfoPagina;
import com.super_bits.modulosSB.webPaginas.controller.servletes.urls.parametrosURL.InfoParametroURL;
import com.super_bits.modulosSB.webPaginas.controller.servletes.urls.parametrosURL.ParametroURL;
import br.org.carameloCode.erp.modulo.crm.implemetation.model.convitepesquisa.ValorLogicoConvitePesquisaLinkPublicacao;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringUrl;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringValidador;
import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import com.super_bits.modulos.SBAcessosModel.view.FabAcaoPaginasDoSistema;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoEntidadeSimplesSomenteLeitura;

/**
 *
 * @author salvio
 */
@ViewScoped
@Named
@InfoAcaoCRMCliente(acao = FabAcaoCRMCliente.FORM_CHAT_INTERATIVO_MB)
@InfoPagina(nomeCurto = "FormularioInterativo", tags = {"FormularioInterativo"})
public class PgChatbotCliente extends MB_paginaCadastroEntidades {

    // os parâmetros são lidos pela posição na URL: o convite vem primeiro
    @InfoParametroURL(nome = "convitePessoa", tipoParametro = TIPO_PARTE_URL.ENTIDADE,
            representaEntidadePrincipalMB = false, tipoEntidade = ConvitePesquisa.class,
            obrigatorio = false)
    private ParametroURL prConvitePesquisa;

    @InfoParametroURL(nome = "Atividade", tipoParametro = TIPO_PARTE_URL.ENTIDADE,
            representaEntidadePrincipalMB = false, tipoEntidade = AtividadeCRM.class,
            obrigatorio = false)
    private ParametroURL prAtividade;

    private UsuarioCrmCliente usuarioLogado;
    private AtividadeCRM atividade;
    private ConvitePesquisa convite;

    @PostConstruct
    public void inicio() {

        ComoEntidadeSimplesSomenteLeitura usuario = UtilSBPersistencia.loadEntidade(SBCore.getUsuarioLogado(), getEMPagina());
        if (!(usuario instanceof UsuarioCrmCliente)) {
            acessoNegado();
            return;
        }
        usuarioLogado = (UsuarioCrmCliente) usuario;

        if (getParametroInstanciado(prConvitePesquisa).isValorDoParametroFoiConfigurado()) {
            convite = UtilSBPersistencia.loadEntidade((ComoEntidadeSimplesSomenteLeitura) getParametroInstanciado(prConvitePesquisa).getValor(), getEMPagina());
        } else if (getParametroInstanciado(prAtividade).isValorDoParametroFoiConfigurado()) {
            // links emitidos antes do convite por pessoa
            atividade = UtilSBPersistencia.loadEntidade((ComoEntidadeSimplesSomenteLeitura) getParametroInstanciado(prAtividade).getValor(), getEMPagina());
            convite = atividade == null ? null : atividade.getChatBot();
        }

        // a atividade do convite pode ser nula: o dono é a pessoa
        if (convite == null || convite.getPessoa() == null
                || !convite.getPessoa().equals(usuarioLogado.getRepresentanteLegal())) {
            convite = null;
            acessoNegado();
            return;
        }
        convite.getCPinst("linkPublicacao").getValor();

    }

    private void acessoNegado() {
        executaAcaoSelecionadaPorEnum(FabAcaoPaginasDoSistema.PAGINA_NATIVA_ACESSO_NEGADO_FRM_SUB_FORM);
    }

    public ConvitePesquisa getChatBot() {
        return convite;
    }

    public String getLinkChat() {
        return convite == null ? null : convite.getLink();
    }

    /**
     * Link do Typebot sempre com EMAIL: sem e-mail no contato do convite, vai
     * o do cliente logado, para a resposta achar o convite.
     */
    public String getLinkPublicacao() {
        if (convite == null) {
            return null;
        }
        String link = convite.getLinkPublicacao();
        if (link == null || ValorLogicoConvitePesquisaLinkPublicacao.isTemParametroEmail(link)
                || usuarioLogado == null || UtilCRCStringValidador.isNuloOuEmbranco(usuarioLogado.getEmail())) {
            return link;
        }
        return link + (link.contains("?") ? "&" : "?") + "EMAIL=" + UtilCRCStringUrl.gerarUrlCodificada(usuarioLogado.getEmail().trim());
    }

}
