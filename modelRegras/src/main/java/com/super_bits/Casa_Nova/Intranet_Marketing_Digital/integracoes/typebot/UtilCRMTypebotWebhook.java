package com.super_bits.Casa_Nova.Intranet_Marketing_Digital.integracoes.typebot;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.FabConfigModuloIntranet;
import br.org.coletivoJava.integracoes.matrixChat.config.FabConfigApiMatrixChat;
import br.org.coletivoJava.integracoes.restTypebot.api.FabApiRestTypebotBots;
import br.org.coletivoJava.integracoes.restTypebot.implementacao.util.UtilIntegracaoTypebot;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.WS.conexaoWebServiceClient.ItfRespostaWebServiceSimples;
import com.super_bits.modulosSB.SBCore.modulos.TratamentoDeErros.ErroRegraDeNegocio;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot.TipoPesquisaChatBot;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.dadosDinamicos.TipoDadoCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.formulario.TipoFormulario;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonValue;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.persistence.EntityManager;

/**
 * Webhook de volta para o CRM (/leadAdd) nos finais do fluxo de um Typebot
 * monitorado, e as variáveis que o link do convite de pesquisa envia.
 *
 * @author salvio
 */
public class UtilCRMTypebotWebhook {

    private static final String CABECALHO_CODIGO_ACESSO = "CODIGO_ACESSO";

    private static final String PREFIXO_DADO_DINAMICO = "dados.";

    /**
     * Parâmetros fixos do link de publicação do convite
     */
    private static final String[] VARIAVEIS_LINK_CONVITE = {"NOME", "EMPRESA", "SUCESSO", "REPRESENTANTE", "EMAIL"};

    private static final String CARACTERES_ID = "abcdefghijklmnopqrstuvwxyz0123456789";

    private static final SecureRandom ALEATORIO = new SecureRandom();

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
        return garantirWebhookCRM(pCodigoTypebot, pTypebot, null);
    }

    /**
     * Como garantirWebhookCRM, e também cria no fluxo as variáveis enviadas
     * que ainda não existem: o Typebot descarta um parâmetro do link sem
     * variável com o mesmo nome.
     *
     * @param pVariaveis nomes das variáveis que o fluxo precisa ter (ex.:
     * getVariaveisLinkConvite); nulo ou vazio, só o webhook
     * @return true se o fluxo foi alterado e publicado agora
     * @throws ErroRegraDeNegocio falha lendo, gravando ou publicando
     */
    public static boolean garantirWebhookCRM(String pCodigoTypebot, JsonObject pTypebot, List<String> pVariaveis) throws ErroRegraDeNegocio {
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

        boolean alterado = false;
        JsonObject typebotComWebhook = UtilIntegracaoTypebot.adicionarWebhookNosFinais(typebot, getUrlWebhookCRM(pCodigoTypebot), cabecalhos);
        if (typebotComWebhook != null) {
            typebot = typebotComWebhook;
            alterado = true;
        }
        JsonObject typebotComVariaveis = adicionarVariaveisFaltantes(typebot, pVariaveis);
        if (typebotComVariaveis != null) {
            typebot = typebotComVariaveis;
            alterado = true;
        }
        if (!alterado) {
            return false;
        }

        //Só o fluxo, como na revisão com IA
        JsonObjectBuilder fluxo = Json.createObjectBuilder();
        for (String chave : new String[]{"groups", "edges", "events", "variables"}) {
            if (typebot.containsKey(chave)) {
                fluxo.add(chave, typebot.get(chave));
            }
        }

        ItfRespostaWebServiceSimples respostaGravacao = FabApiRestTypebotBots.ATUALIZAR_TYPEBOT.getAcao(pCodigoTypebot, fluxo.build()).getResposta();
        if (respostaGravacao == null || !respostaGravacao.isSucesso()) {
            throw new ErroRegraDeNegocio("Falha gravando o webhook e as variáveis do CRM no typebot " + pCodigoTypebot);
        }
        ItfRespostaWebServiceSimples respostaPublicacao = FabApiRestTypebotBots.PUBLICAR_TYPEBOT.getAcao(pCodigoTypebot).getResposta();
        if (respostaPublicacao == null || !respostaPublicacao.isSucesso()) {
            throw new ErroRegraDeNegocio("O webhook e as variáveis do CRM foram gravados no typebot " + pCodigoTypebot + ", mas a publicação falhou");
        }
        return true;
    }

    /**
     * Variáveis que o link de publicação do convite (ValorLogicoConvitePesquisaLinkPublicacao)
     * manda para um formulário de pesquisa: NOME, EMPRESA, SUCESSO,
     * REPRESENTANTE, EMAIL e dados.+nome de cada dado extra dos tipos de
     * pesquisa com o link igual à URL pública do formulário.
     *
     * @return lista vazia se nenhum tipo de pesquisa usa o formulário (lead):
     * formulário de lead não recebe esses parâmetros
     */
    public static List<String> getVariaveisLinkConvite(TipoFormulario pFormulario, EntityManager pEm) {
        List<String> variaveis = new ArrayList<>();
        String urlFormulario = pFormulario == null ? null : normalizarLink(pFormulario.getUrlPublica());
        if (urlFormulario == null) {
            return variaveis;
        }
        for (TipoPesquisaChatBot tipo : UtilSBPersistencia.getListaTodos(TipoPesquisaChatBot.class, pEm)) {
            if (!urlFormulario.equals(normalizarLink(tipo.getLink()))) {
                continue;
            }
            for (String fixa : VARIAVEIS_LINK_CONVITE) {
                if (!variaveis.contains(fixa)) {
                    variaveis.add(fixa);
                }
            }
            if (tipo.getDadosExtras() != null) {
                for (TipoDadoCRM tipoDado : tipo.getDadosExtras()) {
                    String nome = PREFIXO_DADO_DINAMICO + tipoDado.getNome();
                    if (!variaveis.contains(nome)) {
                        variaveis.add(nome);
                    }
                }
            }
        }
        return variaveis;
    }

    /**
     * @return o typebot com as variáveis que faltavam (de sessão, como as
     * criadas no editor), ou null se já tinha todas
     */
    public static JsonObject adicionarVariaveisFaltantes(JsonObject pTypebot, List<String> pVariaveis) {
        if (pTypebot == null || pVariaveis == null || pVariaveis.isEmpty()) {
            return null;
        }
        JsonArray existentes = pTypebot.containsKey("variables") && !pTypebot.isNull("variables")
                ? pTypebot.getJsonArray("variables") : JsonValue.EMPTY_JSON_ARRAY;
        Set<String> nomes = new HashSet<>();
        Set<String> ids = new HashSet<>();
        for (JsonObject variavel : existentes.getValuesAs(JsonObject.class)) {
            nomes.add(variavel.getString("name", ""));
            ids.add(variavel.getString("id", ""));
        }
        JsonArrayBuilder novas = Json.createArrayBuilder(existentes);
        boolean adicionou = false;
        for (String nome : pVariaveis) {
            if (nome == null || nome.trim().isEmpty() || nomes.contains(nome)) {
                continue;
            }
            String id;
            do {
                id = gerarIdVariavel();
            } while (ids.contains(id));
            ids.add(id);
            nomes.add(nome);
            novas.add(Json.createObjectBuilder()
                    .add("id", id)
                    .add("name", nome)
                    .add("isSessionVariable", true));
            adicionou = true;
        }
        if (!adicionou) {
            return null;
        }
        return Json.createObjectBuilder(pTypebot).add("variables", novas).build();
    }

    /**
     * id no formato do editor do Typebot: v + 24 letras minúsculas e dígitos
     */
    private static String gerarIdVariavel() {
        StringBuilder id = new StringBuilder("v");
        for (int i = 0; i < 24; i++) {
            id.append(CARACTERES_ID.charAt(ALEATORIO.nextInt(CARACTERES_ID.length())));
        }
        return id.toString();
    }

    /**
     * Link sem parâmetros, barra final e diferença de maiúsculas.
     */
    private static String normalizarLink(String pLink) {
        if (pLink == null || pLink.trim().isEmpty()) {
            return null;
        }
        String link = pLink.trim().toLowerCase();
        int corte = link.indexOf('?');
        if (corte < 0) {
            corte = link.indexOf('#');
        }
        if (corte >= 0) {
            link = link.substring(0, corte);
        }
        while (link.endsWith("/")) {
            link = link.substring(0, link.length() - 1);
        }
        return link;
    }

}
