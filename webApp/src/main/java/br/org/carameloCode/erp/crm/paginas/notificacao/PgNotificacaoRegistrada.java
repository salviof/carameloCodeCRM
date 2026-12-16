/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.carameloCode.erp.crm.paginas.notificacao;

import br.org.carameloCode.erp.modulo.notificacao.api.FabAcaoNotificacaoPadraoSB;
import br.org.carameloCode.erp.modulo.notificacao.api.InfoAcaoNotificacao;
import br.org.carameloCode.erp.modulo.notificacao.entidadesJPA.notificacao.NotificacaoSB;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuarioCliente.UsuarioCrmCliente;
import br.org.carameloCode.erp.modulo.notificacao.api.model.notificacaosb.CPNotificacaoSB;
import br.org.carameloCode.erp.modulo.notificacao.entidadesJPA.statusNotificacao.FabStatusNotificacao;
import com.super_bits.modulosSB.Persistencia.dao.consultaDinamica.ConsultaDinamicaDeEntidade;
import java.util.Comparator;
import java.util.List;
import com.super_bits.modulosSB.SBCore.ConfigGeral.CarameloCode;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios.MB_paginaCadastroEntidades;
import com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios.reflexao.anotacoes.InfoPagina;
import javax.faces.view.ViewScoped;
import javax.inject.Named;

/**
 *
 * @author salvio
 */
@Named
@ViewScoped
@InfoAcaoNotificacao(acao = FabAcaoNotificacaoPadraoSB.NOTIFICACAO_MB_GESTAO)
@InfoPagina(nomeCurto = "ntfr", tags = "Notificação registrada")
public class PgNotificacaoRegistrada extends MB_paginaCadastroEntidades<NotificacaoSB> {

    @Override
    public void executarAcao(NotificacaoSB pEntidadeSelecionada) {
        super.executarAcao(pEntidadeSelecionada); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
    }

    /**
     * Cliente vê apenas as próprias notificações, da mais recente para a mais
     * antiga. Demais usuários mantêm a listagem padrão.
     */
    public boolean isUmUsuarioCliente() {
        return SBCore.getUsuarioLogado() instanceof UsuarioCrmCliente;
    }

    @Override
    protected void listarDados(boolean mostrarInativos) {
        if (!isUmUsuarioCliente()) {
            super.listarDados(mostrarInativos);
            return;
        }
        ConsultaDinamicaDeEntidade consulta = new ConsultaDinamicaDeEntidade(NotificacaoSB.class, getEMPagina());
        consulta.addCondicaoManyToOneIgualA(CPNotificacaoSB.usuario, SBCore.getUsuarioLogado());
        List<NotificacaoSB> notificacoes = consulta.gerarResultados(50);

        notificacoes.sort(Comparator.comparing(NotificacaoSB::getDataRegistroNotificacao,
                Comparator.nullsLast(Comparator.reverseOrder())));
        setEntidadesListadas(notificacoes);
    }

    public boolean isNotificacaoLida(NotificacaoSB pNotificacao) {
        return pNotificacao != null && pNotificacao.getStatus() != null
                && pNotificacao.getStatus().getStatusEnum() == FabStatusNotificacao.LIDA;
    }

}
