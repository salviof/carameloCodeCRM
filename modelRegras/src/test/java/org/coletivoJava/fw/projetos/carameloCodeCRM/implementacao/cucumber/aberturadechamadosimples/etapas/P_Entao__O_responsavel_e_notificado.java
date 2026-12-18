package org.coletivoJava.fw.projetos.carameloCodeCRM.implementacao.cucumber.aberturadechamadosimples.etapas;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.tipoNotificacao.FabTipoNotificacao;
import br.org.carameloCode.erp.modulo.notificacao.api.model.notificacaosb.CPNotificacaoSB;
import br.org.carameloCode.erp.modulo.notificacao.entidadesJPA.notificacao.NotificacaoSB;
import br.org.carameloCode.erp.modulo.notificacao.entidadesJPA.tipoNotificacao.TipoNotificacao;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.Persistencia.dao.consultaDinamica.ConsultaDinamicaDeEntidade;
import com.super_bits.modulosSB.SBCore.ConfigGeral.CarameloCode;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoEntidadeSimples;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoUsuario;
import cucumber.api.java.pt.Entao;
import java.util.List;
import javax.persistence.EntityManager;
import org.coletivoJava.fw.projetos.Intranet_Marketing_Digital.api.cucumber.aberturadechamadosimples.EtapasAberturaDeChamadoSimples;
import org.coletivoJava.fw.projetos.carameloCodeCRM.implementacao.cucumber.aberturadechamadosimples.FluxoChamadoSimples;
import org.junit.Assert;

public class P_Entao__O_responsavel_e_notificado {

    @Entao(EtapasAberturaDeChamadoSimples.ENTAO_O_RESPONSAVEL_E_NOTIFICADO)
    public void implementacaoEtapa() {
        // As notificações são do destinatário, não do usuário logado (atendimento@):
        // getNotificacoesAtivasMenu() lê só as da sessão atual, por isso a consulta vai direto ao banco.
        EntityManager em = UtilSBPersistencia.getEMPadraoNovo();
        try {
            ComoUsuario novoResponsavel = CarameloCode.getServicoPermissao().getUsuarioByEmail("salvio@casanovadigital.com.br");
            ComoUsuario responsavelAnterior = CarameloCode.getServicoPermissao().getUsuarioByEmail(FluxoChamadoSimples.EMAIL_USUARIO_VENDEDOR);

            Assert.assertFalse("O novo responsável não recebeu a notificação 'transferido para você'",
                    getNotificacoes(em, FabTipoNotificacao.NOTIFICACAO_RESPONSAVEIS_CHAMADO_TRANSFERIDO_PARA_VOCE, novoResponsavel).isEmpty());
            Assert.assertFalse("O responsável anterior não recebeu a notificação 'transferido para outro'",
                    getNotificacoes(em, FabTipoNotificacao.NOTIFICACAO_RESPONSAVEIS_CHAMADO_TRANSFERIDO_PARA_OUTRO, responsavelAnterior).isEmpty());
        } finally {
            UtilSBPersistencia.fecharEM(em);
        }
    }

    private List<NotificacaoSB> getNotificacoes(EntityManager pEm, FabTipoNotificacao pTipo, ComoUsuario pUsuario) {
        TipoNotificacao tipo = (TipoNotificacao) pTipo.getRegistro(pEm);
        return new ConsultaDinamicaDeEntidade(NotificacaoSB.class, pEm)
                .addCondicaoManyToOneIgualA(CPNotificacaoSB.tiponotificacao, tipo)
                .addCondicaoManyToOneIgualA(CPNotificacaoSB.usuario, (ComoEntidadeSimples) pUsuario)
                .addcondicaoCampoIgualA(CPNotificacaoSB.codigoentidaderelacionada, String.valueOf(FluxoChamadoSimples.chamado.getId()))
                .gerarResultados();
    }
}
