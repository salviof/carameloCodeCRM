package br.org.carameloCode.erp.crm.paginas.servico;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chamado.ChamadoCliente;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.Pessoa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.grupo.FabGruposCRMCaramelo;

import br.org.coletivoJava.fw.api.erp.chat.ItfErpChatService;
import java.io.Serializable;
import javax.annotation.PostConstruct;
import javax.inject.Named;

import com.super_bits.Casa_Nova.Intranet_Marketing_Digital.integracoes.chat.UtilCRMChat;
import com.super_bits.modulosSB.SBCore.modulos.Controller.qualificadoresCDI.sessao.QlSessaoFacesContext;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.inject.Inject;
import javax.faces.view.ViewScoped;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoSessao;
import br.org.coletivoJava.fw.api.erp.chat.model.ComoChatSalaBean;
import br.org.coletivoJava.fw.erp.implementacao.chat.ChatMatrixOrgimpl;
import br.org.coletivoJava.fw.erp.implementacao.chat.atendente.RepositorioJanelasChatAtendimento;

/**
 *
 * @author salvio
 */
@Named
@ViewScoped
public class ServicoChatView implements Serializable {

    /**
     * Sala pedida por esta view. A geração roda em outra thread
     * (CarregamentoSalaChat); os getSala* devolvem null enquanto carrega e o
     * componente matrix/salaDebate consulta por p:poll até ficar pronta.
     */
    private CarregamentoSalaChat carregamento;

    private String urlClientChat;

    @Inject
    @QlSessaoFacesContext
    private ComoSessao sessao;

    @PostConstruct
    public void inicio() {

        urlClientChat = RepositorioJanelasChatAtendimento.getServico().getServicoUrlCliente().getUrlChatBaseUsuario(sessao.getUsuario());

    }

    /**
     * Devolve a sala da chave, se já estiver pronta; senão dispara (uma vez por
     * chave) a geração em segundo plano e devolve null.
     */
    private synchronized ComoChatSalaBean carregarSala(String pChave, String pDescricao, CarregamentoSalaChat.GeradorSala pGerador) {
        if (carregamento == null || !carregamento.getChave().equals(pChave)) {
            if (carregamento != null) {
                carregamento.cancelar();
            }
            carregamento = new CarregamentoSalaChat(pChave, pDescricao, pGerador);
        }
        return carregamento.getSala();
    }

    public ComoChatSalaBean getSala() {
        return carregamento == null ? null : carregamento.getSala();
    }

    public String getCodigoSala() {
        ComoChatSalaBean salaAtual = getSala();
        if (salaAtual == null) {
            return null;
        }
        return salaAtual.getCodigoChat();
    }

    public ComoChatSalaBean getSalaDebate(Pessoa pPessoa) {
        if (pPessoa == null) {
            return null;
        }
        return carregarSala("debate:" + pPessoa.getId(), "debate interno de " + pPessoa.getNome(),
                () -> UtilCRMChat.gerarSalaDebate(pPessoa));
    }

    public ComoChatSalaBean getSalaAtendimento(Pessoa pPessoa) {
        if (pPessoa == null) {
            return null;
        }
        return carregarSala("atendimento:" + pPessoa.getId(), "atendimento de " + pPessoa.getNome(),
                () -> UtilCRMChat.gerarSalaContatoPrincipal(pPessoa));
    }

    public ComoChatSalaBean getSalaVendasAtendimento(Pessoa pPessoa) {
        if (pPessoa == null) {
            return null;
        }
        return carregarSala("vendas:" + pPessoa.getId(), "vendas de " + pPessoa.getNome(),
                () -> UtilCRMChat.gerarSalaVendasContatoPrincipal(pPessoa));
    }

    public ComoChatSalaBean getSalaChamado(ChamadoCliente pChamado) {
        if (pChamado == null) {
            return null;
        }
        return carregarSala("chamado:" + pChamado.getId(), "chamado " + pChamado.getId(),
                () -> UtilCRMChat.gerarSalaChamado(pChamado));
    }

    /**
     * A sala pedida ainda não tem URL: está sendo gerada ou a geração falhou.
     * O componente matrix/salaDebate mostra a tela de espera (ou a falha).
     */
    public boolean isSalaPendente() {
        return isCarregandoSala() || isFalhaSala();
    }

    public boolean isCarregandoSala() {
        return carregamento != null && carregamento.isCarregando();
    }

    public boolean isFalhaSala() {
        return carregamento != null && carregamento.isFalhou();
    }

    public String getMensagemErroSala() {
        return carregamento == null ? null : carregamento.getMensagemErro();
    }

    /**
     * Descarta a falha: o próximo getSala* da tela dispara a geração de novo.
     */
    public synchronized void tentarNovamenteSala() {
        if (carregamento != null) {
            carregamento.cancelar();
        }
        carregamento = null;
    }

    private Thread adduser;

    public ItfErpChatService getServicoChatERP() {
        return UtilCRMChat.chatService;
    }

    public String getUrlSala() {
        ComoChatSalaBean sala = getSala();
        if (sala == null) {
            return null;
        }
        StringBuilder salaUrlPatchBuilder = new StringBuilder();
        salaUrlPatchBuilder.append("&salaConversa=");
        try {
            salaUrlPatchBuilder.append(URLEncoder.encode(sala.getApelido(), StandardCharsets.UTF_8.toString()));

        } catch (UnsupportedEncodingException ex) {
            Logger.getLogger(ServicoChatView.class.getName()).log(Level.SEVERE, null, ex);
        }

        return urlClientChat + salaUrlPatchBuilder.toString();
    }

    public boolean isExisteSala() {
        return getSala() != null;
    }

}
