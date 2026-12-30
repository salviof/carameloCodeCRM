package org.coletivoJava.fw.projetos.carameloCodeCRM.implementacao.cucumber.sincronizacaomautic.etapas;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.Pessoa;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringValidador;
import org.coletivoJava.fw.projetos.carameloCodeCRM.api.cucumber.sincronizacaomautic.EtapasSincronizacaoMautic;
import cucumber.api.java.pt.Dado;
import org.coletivoJava.fw.projetos.carameloCodeCRM.implementacao.cucumber.sincronizacaomautic.FluxoSincronizacaoMautic;
import org.junit.Assert;

public class A_Dado_Uma_Pessoa_cheio_de_dado_dinamico_cadastrada {

    @Dado(EtapasSincronizacaoMautic.DADO_UMA_PESSOA_CHEIO_DE_DADO_DINAMICO_CADASTRADA)
    public void implementacaoEtapa() {
        FluxoSincronizacaoMautic.PESSOA = UtilSBPersistencia.getRegistroByID(Pessoa.class, 2031l, FluxoSincronizacaoMautic.getEM());
        Assert.assertNotNull("A pessoa 2031 não existe no banco de testes", FluxoSincronizacaoMautic.PESSOA);
        String email = FluxoSincronizacaoMautic.PESSOA.getEmail();
        // sem e-mail válido o MauticSincPessoa não envia a empresa
        Assert.assertTrue("A pessoa precisa de um e-mail válido para ser enviada ao Mautic: " + email,
                UtilCRCStringValidador.isNAO_NuloNemBranco(email) && !email.contains("informado"));
        Assert.assertFalse("A pessoa não tem dados dinâmicos preenchidos",
                FluxoSincronizacaoMautic.PESSOA.getDadosColetados().isEmpty());
    }
}
