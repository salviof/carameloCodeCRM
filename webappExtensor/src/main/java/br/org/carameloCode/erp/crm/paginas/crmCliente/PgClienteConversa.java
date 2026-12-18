/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.carameloCode.erp.crm.paginas.crmCliente;

import br.org.carameloCode.erp.crm.paginas.servico.ServicoChatView;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuario.UsuarioCRM;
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
import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import br.org.coletivoJava.fw.api.erp.chat.model.ComoChatSalaBean;

/**
 *
 * @author salvio
 */
@ViewScoped
@Named
@InfoAcaoCRMCliente(acao = FabAcaoCRMCliente.CONVERSA_MB)
@InfoPagina(nomeCurto = "CONVCLI", tags = {"meu time"})
public class PgClienteConversa extends MB_paginaCadastroEntidades<UsuarioCrmCliente> {

    @InfoParametroURL(tipoEntidade = UsuarioCrmCliente.class, obrigatorio = false, tipoParametro = TIPO_PARTE_URL.ENTIDADE, nome = "prUsuario")
    private ParametroURL prUsuario;

    @Inject
    private ServicoChatView servicoMatrix;

    /**
     * Atendentes do cliente (mesma origem de PgReservasCliente): o
     * representante comercial é o usuarioResponsavel da pessoa, e o gestor
     * de sucesso é o usuarioAtendimento.
     */
    private UsuarioCRM usrRepComercial;
    private UsuarioCRM usrGestaoSucesso;
    private boolean temRepresentanteComercial;
    private boolean temGestorDeSucesso;

    @PostConstruct
    public void inicio() {
        setEntidadeSelecionada(UtilSBPersistencia.loadEntidade(SBCore.getUsuarioLogado(), getEMPagina()));
        carregarAtendentes();
    }

    private void carregarAtendentes() {
        UsuarioCrmCliente usuarioLogado = getEntidadeSelecionada();
        if (usuarioLogado == null || usuarioLogado.getRepresentanteLegal() == null) {
            return;
        }
        if (usuarioLogado.getRepresentanteLegal().getUsuarioResponsavel() != null) {
            usrRepComercial = UtilSBPersistencia.loadEntidade((UsuarioCRM) usuarioLogado.getRepresentanteLegal().getUsuarioResponsavel(), getEMPagina());
        }
        if (usuarioLogado.getRepresentanteLegal().getUsuarioAtendimento() != null) {
            usrGestaoSucesso = UtilSBPersistencia.loadEntidade((UsuarioCRM) usuarioLogado.getRepresentanteLegal().getUsuarioAtendimento(), getEMPagina());
        }
        temRepresentanteComercial = usrRepComercial != null;
        temGestorDeSucesso = usrGestaoSucesso != null;
    }

    public UsuarioCRM getUsrRepComercial() {
        return usrRepComercial;
    }

    public UsuarioCRM getUsrGestaoSucesso() {
        return usrGestaoSucesso;
    }

    public boolean isTemRepresentanteComercial() {
        return temRepresentanteComercial;
    }

    public boolean isTemGestorDeSucesso() {
        return temGestorDeSucesso;
    }

    public ComoChatSalaBean getCanalVendas() {
        return servicoMatrix.getSalaVendasAtendimento(getEntidadeSelecionada().getRepresentanteLegal());
    }

    public ComoChatSalaBean getCanalAtendimento() {
        return servicoMatrix.getSalaAtendimento(getEntidadeSelecionada().getRepresentanteLegal());
    }

    public ComoChatSalaBean getCanalRocketChat() {

        return servicoMatrix.getSalaAtendimento(getEntidadeSelecionada().getRepresentanteLegal());

    }

    public boolean isVendoCanalAtendimento() {
        if (getEnumAcaoAtual() == null) {
            return false;
        }
        return getEnumAcaoAtual().equals(FabAcaoCRMCliente.CONVERSA_FRM_CHAT);
    }

    public boolean isVendoCanalVendas() {
        if (getEnumAcaoAtual() == null) {
            return false;
        }
        return getEnumAcaoAtual().equals(FabAcaoCRMCliente.CONVERSA_FRM_CHAT_CONSULTOR);
    }

}
