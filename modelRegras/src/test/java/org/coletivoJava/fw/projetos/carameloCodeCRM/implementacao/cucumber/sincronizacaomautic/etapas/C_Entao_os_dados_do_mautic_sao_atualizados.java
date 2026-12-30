package org.coletivoJava.fw.projetos.carameloCodeCRM.implementacao.cucumber.sincronizacaomautic.etapas;

import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmMauticInt.FabTypesMauticDadoDInamico;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmMauticInt.UtilMauticSinc;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.dadosDinamicos.DadoCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.Pessoa;
import br.org.coletivoJava.fw.erp.implementacao.erpintegracao.model.LinkEntidadesSistemasERP;
import com.super_bits.Super_Bits.mktMauticIntegracao.regras_de_negocio_e_controller.FabMauticContatoRest;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCReflexaoObjeto;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.WS.conexaoWebServiceClient.ItfRespostaWebServiceSimples;
import org.coletivoJava.fw.projetos.carameloCodeCRM.api.cucumber.sincronizacaomautic.EtapasSincronizacaoMautic;
import cucumber.api.java.pt.Entao;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;
import jakarta.json.JsonValue;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.persistence.EntityManager;
import org.coletivoJava.fw.projetos.carameloCodeCRM.implementacao.cucumber.sincronizacaomautic.FluxoSincronizacaoMautic;
import org.junit.Assert;

public class C_Entao_os_dados_do_mautic_sao_atualizados {

    /**
     * Lê a empresa no Mautic e compara cada dado dinâmico da pessoa com o valor
     * gravado lá. Todas as divergências são listadas na mesma falha.
     */
    @Entao(EtapasSincronizacaoMautic.ENTAO_OS_DADOS_DO_MAUTIC_SAO_ATUALIZADOS)
    public void implementacaoEtapa() {
        EntityManager em = UtilSBPersistencia.getEMPadraoNovo();
        try {
            Pessoa pessoa = UtilSBPersistencia.getRegistroByID(Pessoa.class, FluxoSincronizacaoMautic.PESSOA.getId(), em);
            JsonObject campos = getCamposEmpresaMautic(getCodigoEmpresaMautic(pessoa, em));

            // dado sem valor não é enviado; com mais de um do mesmo tipo, vale o último
            Map<String, DadoCRM> dadosPorAlias = new LinkedHashMap<>();
            for (DadoCRM dado : pessoa.getDadosColetados()) {
                if (dado.getTipoDadoCRM() != null
                        && FabTypesMauticDadoDInamico.getTypeByTipoDado(dado.getTipoDadoCRM()).getValor(dado) != null) {
                    dadosPorAlias.put(UtilMauticSinc.gerarAlias(dado.getTipoDadoCRM()), dado);
                }
            }
            Assert.assertFalse("Nenhum dado dinâmico para conferir", dadosPorAlias.isEmpty());

            List<String> divergencias = new ArrayList<>();
            for (Map.Entry<String, DadoCRM> item : dadosPorAlias.entrySet()) {
                String alias = item.getKey();
                FabTypesMauticDadoDInamico tipo = FabTypesMauticDadoDInamico.getTypeByTipoDado(item.getValue().getTipoDadoCRM());
                String esperado = tipo.getValor(item.getValue()).toString();
                if (!campos.containsKey(alias)) {
                    divergencias.add(alias + ": o campo não existe na empresa do Mautic, esperado [" + esperado + "]");
                    continue;
                }
                String recebido = getTexto(campos.get(alias));
                if (!isMesmoValor(tipo, esperado, recebido)) {
                    divergencias.add(alias + " (" + tipo + "): esperado [" + esperado + "], no Mautic [" + recebido + "]");
                }
            }
            Assert.assertTrue(divergencias.size() + " de " + dadosPorAlias.size() + " dados dinâmicos divergentes no Mautic:\n"
                    + String.join("\n", divergencias), divergencias.isEmpty());
            System.out.println(dadosPorAlias.size() + " dados dinâmicos conferidos no Mautic: " + dadosPorAlias.keySet());
        } finally {
            UtilSBPersistencia.fecharEM(em);
        }
    }

    private String getCodigoEmpresaMautic(Pessoa pPessoa, EntityManager pEm) {
        String entidade = UtilCRCReflexaoObjeto.getClassExtraindoProxy(pPessoa.getClass().getSimpleName()).getSimpleName();
        List<LinkEntidadesSistemasERP> links = pEm.createQuery("select l from LinkEntidadesSistemasERP l"
                + " where l.entidade = :entidade and l.codigoInterno = :codigo", LinkEntidadesSistemasERP.class)
                .setParameter("entidade", entidade)
                .setParameter("codigo", pPessoa.getId().toString())
                .getResultList();
        Assert.assertFalse("O vínculo da pessoa com a empresa do Mautic não foi gravado", links.isEmpty());
        return links.get(0).getCodigoSistemaRemoto();
    }

    /**
     * Valores da empresa no Mautic indexados pelo alias do campo. O Mautic
     * devolve os campos separados por grupo (core, professional...), cada um
     * com o atributo value
     */
    private JsonObject getCamposEmpresaMautic(String pIdEmpresa) {
        ItfRespostaWebServiceSimples resp = FabMauticContatoRest.EMPRESA_DETALHES.getAcao(pIdEmpresa).getResposta();
        Assert.assertNotNull("Sem resposta do Mautic consultando a empresa " + pIdEmpresa, resp);
        Assert.assertTrue("Falha consultando a empresa " + pIdEmpresa + ": " + resp.getRespostaTexto(), resp.isSucesso());
        JsonObject campos = resp.getRespostaComoObjetoJson().getJsonObject("company").getJsonObject("fields");
        jakarta.json.JsonObjectBuilder valores = jakarta.json.Json.createObjectBuilder();
        for (Map.Entry<String, JsonValue> grupo : campos.entrySet()) {
            // "all" repete os valores dos grupos; grupo vazio é devolvido como []
            if (grupo.getKey().equals("all") || grupo.getValue().getValueType() != JsonValue.ValueType.OBJECT) {
                continue;
            }
            for (Map.Entry<String, JsonValue> campo : grupo.getValue().asJsonObject().entrySet()) {
                if (campo.getValue().getValueType() == JsonValue.ValueType.OBJECT) {
                    valores.add(campo.getKey(), campo.getValue().asJsonObject().getOrDefault("value", JsonValue.NULL));
                }
            }
        }
        return valores.build();
    }

    private String getTexto(JsonValue pValor) {
        if (pValor == null || pValor.getValueType() == JsonValue.ValueType.NULL) {
            return "";
        }
        return pValor instanceof JsonString ? ((JsonString) pValor).getString() : pValor.toString();
    }

    /**
     * Compara o conteúdo, desconsiderando apenas a forma como o Mautic
     * representa cada tipo (ex.: 10 e 10.00, true e 1, 08:30 e 08:30:00)
     */
    private boolean isMesmoValor(FabTypesMauticDadoDInamico pTipo, String pEsperado, String pRecebido) {
        String esperado = pEsperado.trim().replaceAll("\\s+", " ");
        String recebido = pRecebido.trim().replaceAll("\\s+", " ");
        if (esperado.equals(recebido)) {
            return true;
        }
        if (esperado.isEmpty() || recebido.isEmpty()) {
            return false;
        }
        switch (pTipo) {
            case NUMBER:
                try {
                    return new BigDecimal(esperado).compareTo(new BigDecimal(recebido)) == 0;
                } catch (NumberFormatException e) {
                    return false;
                }
            case BOOLEAN:
                return esperado.equals(recebido.replace("true", "1").replace("false", "0"));
            case TIME:
                return recebido.equals(esperado + ":00");
            default:
                return false;
        }
    }
}
