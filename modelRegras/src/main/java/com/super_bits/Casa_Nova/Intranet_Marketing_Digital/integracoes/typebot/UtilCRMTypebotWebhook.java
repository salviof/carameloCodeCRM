package com.super_bits.Casa_Nova.Intranet_Marketing_Digital.integracoes.typebot;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.FabConfigModuloIntranet;
import br.org.coletivoJava.integracoes.matrixChat.config.FabConfigApiMatrixChat;
import br.org.coletivoJava.integracoes.restTypebot.api.FabApiRestTypebotBots;
import br.org.coletivoJava.integracoes.restTypebot.implementacao.util.UtilIntegracaoTypebot;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.WS.conexaoWebServiceClient.ItfRespostaWebServiceSimples;
import com.super_bits.modulosSB.SBCore.modulos.TratamentoDeErros.ErroRegraDeNegocio;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import java.util.HashMap;
import java.util.Map;

/**
 * Webhook de volta para o CRM (/leadAdd) nos finais do fluxo de um Typebot
 * monitorado.
 *
 * @author salvio
 */
public class UtilCRMTypebotWebhook {

    private static final String CABECALHO_CODIGO_ACESSO = "CODIGO_ACESSO";

    /**
     * Endereço do webhook do CRM para o typebot, ex.:
     * https://crm.exemplo.com.br/leadAdd?formulario=cmhz5z...
     *
     * @param pCodigoTypebot id do typebot
     * @return url do servlet ServletNovoContato com o formulário
     */
    public static String getUrlWebhookCRM(String pCodigoTypebot) {
        String urlCRM = SBCore.getConfigModulo(FabConfigModuloIntranet.class).getPropriedade(FabConfigModuloIntranet.UTRL_PAGINA);
        if (urlCRM == null) {
            urlCRM = "";
        }
        urlCRM = urlCRM.trim();
        while (urlCRM.endsWith("/")) {
            urlCRM = urlCRM.substring(0, urlCRM.length() - 1);
        }
        return urlCRM + "/leadAdd?formulario=" + pCodigoTypebot;
    }

    /**
     * Garante que o typebot chama o CRM ao terminar. Se ainda não houver um
     * webhook para a url do CRM, coloca um em cada final do fluxo (com o
     * cabeçalho CODIGO_ACESSO), grava e publica. Um webhook que já existe com
     * a mesma url não é alterado.
     *
     * @param pCodigoTypebot id do typebot
     * @param pTypebot JSON do typebot (o objeto "typebot" de
     * OBTER_TYPEBOT_BY_ID); se nulo, é lido do Typebot
     * @return true se o webhook foi adicionado agora, false se já existia
     * @throws ErroRegraDeNegocio falha lendo, gravando ou publicando
     */
    public static boolean garantirWebhookCRM(String pCodigoTypebot, JsonObject pTypebot) throws ErroRegraDeNegocio {
        JsonObject typebot = pTypebot;
        if (typebot == null) {
            ItfRespostaWebServiceSimples resposta = FabApiRestTypebotBots.OBTER_TYPEBOT_BY_ID.getAcao(pCodigoTypebot).getResposta();
            if (resposta == null || !resposta.isSucesso() || resposta.getRespostaComoObjetoJson() == null
                    || resposta.getRespostaComoObjetoJson().getJsonObject("typebot") == null) {
                throw new ErroRegraDeNegocio("Falha lendo o typebot " + pCodigoTypebot);
            }
            typebot = resposta.getRespostaComoObjetoJson().getJsonObject("typebot");
        }

        Map<String, String> cabecalhos = new HashMap<>();
        String codigoAcesso = SBCore.getConfigModulo(FabConfigApiMatrixChat.class).getPropriedade(FabConfigApiMatrixChat.SEGREDO);
        if (codigoAcesso != null && !codigoAcesso.isEmpty()) {
            cabecalhos.put(CABECALHO_CODIGO_ACESSO, codigoAcesso);
        }

        JsonObject typebotComWebhook = UtilIntegracaoTypebot.adicionarWebhookNosFinais(typebot, getUrlWebhookCRM(pCodigoTypebot), cabecalhos);
        if (typebotComWebhook == null) {
            return false;
        }

        //Só o fluxo, como na revisão com IA
        JsonObjectBuilder fluxo = Json.createObjectBuilder();
        for (String chave : new String[]{"groups", "edges", "events", "variables"}) {
            if (typebotComWebhook.containsKey(chave)) {
                fluxo.add(chave, typebotComWebhook.get(chave));
            }
        }

        ItfRespostaWebServiceSimples respostaGravacao = FabApiRestTypebotBots.ATUALIZAR_TYPEBOT.getAcao(pCodigoTypebot, fluxo.build()).getResposta();
        if (respostaGravacao == null || !respostaGravacao.isSucesso()) {
            throw new ErroRegraDeNegocio("Falha gravando o webhook do CRM no typebot " + pCodigoTypebot);
        }
        ItfRespostaWebServiceSimples respostaPublicacao = FabApiRestTypebotBots.PUBLICAR_TYPEBOT.getAcao(pCodigoTypebot).getResposta();
        if (respostaPublicacao == null || !respostaPublicacao.isSucesso()) {
            throw new ErroRegraDeNegocio("O webhook do CRM foi gravado no typebot " + pCodigoTypebot + ", mas a publicação falhou");
        }
        return true;
    }

}
