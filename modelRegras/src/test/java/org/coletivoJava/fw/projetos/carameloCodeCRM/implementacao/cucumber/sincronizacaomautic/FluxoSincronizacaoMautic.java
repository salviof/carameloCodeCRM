
/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.coletivoJava.fw.projetos.carameloCodeCRM.implementacao.cucumber.sincronizacaomautic;

import com.super_bits.Casa_Nova.Intranet_Marketing_Digital.configAppp.ConfiguradorCoreCRMTestes;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.Pessoa;
import br.org.coletivoJava.fw.erp.implementacao.erpintegracao.model.DemandaSinc;
import com.super_bits.modulosSB.Persistencia.ConfigGeral.SBPersistencia;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import cucumber.api.CucumberOptions;
import org.coletivoJava.fw.projetos.Intranet_Marketing_Digital.implementacao.cucumber.ConfigPersistCRMDemostracao;
import org.junit.runner.RunWith;
import testesFW.cucumber.CucumberSBTestes;
import testesFW.cucumber.TesteIntegracaoFuncionalidadeCucumber;

/**
 *
 * @author sfurbino
 */
@RunWith(CucumberSBTestes.class)
@CucumberOptions(features = "classpath:caracteristicas/sincronizacaoMautic", tags = "@SincronizacaoMautic",
        glue = "org.coletivoJava.fw.projetos.carameloCodeCRM.implementacao.cucumber.sincronizacaomautic.etapas",
        monochrome = false, dryRun = false)
public class FluxoSincronizacaoMautic extends TesteIntegracaoFuncionalidadeCucumber {

    public static final String EMAIL_USUARIO_VENDEDOR = "atendimento@casanovadigital.com.br";
    public static final String SENHA_VENDEDOR = "123";
    public static Pessoa PESSOA;
    public static DemandaSinc sincronizacao;

    @Override
    protected void configAmbienteDesevolvimento() {
        SBCore.configurar(new ConfiguradorCoreCRMTestes(), SBCore.ESTADO_APP.DESENVOLVIMENTO);
        SBPersistencia.configuraJPA(new ConfigPersistCRMDemostracao(), true, false);

    }

}
