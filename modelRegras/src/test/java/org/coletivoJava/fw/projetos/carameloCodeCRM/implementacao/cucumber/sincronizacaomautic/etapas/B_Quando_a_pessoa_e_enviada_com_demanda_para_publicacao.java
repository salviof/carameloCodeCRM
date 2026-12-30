package org.coletivoJava.fw.projetos.carameloCodeCRM.implementacao.cucumber.sincronizacaomautic.etapas;

import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmMauticInt.MauticSincPessoa;
import br.org.coletivoJava.fw.erp.implementacao.erpintegracao.acoes.ModuloDemandasSincronizacao;
import br.org.coletivoJava.fw.erp.implementacao.erpintegracao.acoes.UtilCRCDemandaSinc;
import br.org.coletivoJava.fw.erp.implementacao.erpintegracao.model.DemandaSinc;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.Persistencia.registro.persistidos.modulos.dinamico.DadoDinamico;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.ItfRespostaAcaoDoSistema;
import org.coletivoJava.fw.projetos.carameloCodeCRM.api.cucumber.sincronizacaomautic.EtapasSincronizacaoMautic;
import cucumber.api.java.pt.Quando;
import javax.persistence.EntityManager;
import org.coletivoJava.fw.projetos.carameloCodeCRM.implementacao.cucumber.sincronizacaomautic.FluxoSincronizacaoMautic;
import org.junit.Assert;

public class B_Quando_a_pessoa_e_enviada_com_demanda_para_publicacao {

    /**
     * Um pouco acima do timeout do MauticSincPessoa (300 segundos)
     */
    private static final int SEGUNDOS_LIMITE = 330;

    @Quando(EtapasSincronizacaoMautic.QUANDO_A_PESSOA_E_ENVIADA_COM_DEMANDA_PARA_PUBLICACAO)
    public void implementacaoEtapa() throws InterruptedException {
        // só demandas gravadas (com id) são processadas
        FluxoSincronizacaoMautic.sincronizacao = UtilSBPersistencia.mergeRegistro(
                UtilCRCDemandaSinc.gerarDemanda(FluxoSincronizacaoMautic.PESSOA, MauticSincPessoa.class));
        Assert.assertNotNull("A demanda não foi gravada", FluxoSincronizacaoMautic.sincronizacao);

        ItfRespostaAcaoDoSistema resp = ModuloDemandasSincronizacao.processarDemanda(FluxoSincronizacaoMautic.sincronizacao);
        FluxoSincronizacaoMautic.validaRespostaPositivo(resp);

        aguardarConclusao(FluxoSincronizacaoMautic.sincronizacao.getId());
    }

    /**
     * O processamento é feito em segundo plano: com sucesso a demanda é
     * excluída do banco, com falha ela permanece com a mensagem de erro
     */
    private void aguardarConclusao(Long pIdDemanda) throws InterruptedException {
        long limite = System.currentTimeMillis() + SEGUNDOS_LIMITE * 1000L;
        while (System.currentTimeMillis() < limite) {
            EntityManager em = UtilSBPersistencia.getEMPadraoNovo();
            try {
                DemandaSinc demanda = em.find(DemandaSinc.class, pIdDemanda);
                if (demanda == null) {
                    return;
                }
                if (demanda.isFinalizadoComErro()) {
                    Assert.fail("Falha na sincronização com o Mautic: " + demanda.getMensagemErro());
                }
            } finally {
                UtilSBPersistencia.fecharEM(em);
            }
            Thread.sleep(1000);
        }
        Assert.fail("A sincronização não terminou em " + SEGUNDOS_LIMITE + " segundos");
    }
}
