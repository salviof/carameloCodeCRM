package com.super_bits.Casa_Nova.Intranet_Marketing_Digital.integracoes.typebot;

import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmAplicacao.ModuloCRMAplicacao;
import br.org.carameloCode.erp.modulo.crm.api.model.contatoprospecto.CPContatoProspecto;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.cliente.satisfacao.FabSatisfacaoCliente;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.formulario.resposta.RespostaFormulario;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.Pessoa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.contatoProspecto.ContatoProspecto;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.Persistencia.dao.consultaDinamica.ConsultaDinamicaDeEntidade;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCJson;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringTelefone;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.ItfRespostaAcaoDoSistema;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import java.io.StringReader;
import java.text.Normalizer;
import java.util.Map;
import javax.persistence.EntityManager;

/**
 * Satisfação do cliente declarada numa resposta do Typebot (variável
 * satisfacao, com opções como "🤩 Muito satisfeito", "🙂 Satisfeito" e "😕
 * Insatisfeito").
 *
 * @author salvio
 */
public class UtilCRMTypeBotSatisfacao {

    private static final String NOME_VARIAVEL_SATISFACAO = "satisfacao";

    /**
     * Aplica a satisfação da resposta com a ação
     * ACOES_PROGRAMADAS_CTR_NOTIFICAR_MUDANCA_SATISFACAO_CLIENTE.
     *
     * A sincronização relê as respostas dos últimos dias: numa resposta já
     * registrada, a satisfação só é aplicada se mudou desde a última leitura,
     * para não desfazer o que o cliente declarar depois em outro lugar. O JSON
     * guardado na resposta é atualizado; quem chama grava a resposta.
     *
     * @param pResposta resposta do Typebot (results)
     * @param pRespostaForm resposta registrada no CRM
     * @param pRespostaNova true se a resposta acabou de ser registrada
     * @return resposta da ação, ou null quando nada foi aplicado
     */
    public static ItfRespostaAcaoDoSistema aplicarSatisfacaoDaResposta(JsonObject pResposta, RespostaFormulario pRespostaForm, boolean pRespostaNova) {
        if (pResposta == null || pRespostaForm == null || pRespostaForm.getPessoa() == null) {
            return null;
        }
        Map<String, String> variaveis = UtilCRMTypeBot.parseVariablesWithJakarta(pResposta.getJsonArray("variables"));
        FabSatisfacaoCliente satisfacao = getSatisfacao(variaveis);
        if (satisfacao == null) {
            return null;
        }
        if (!pRespostaNova && satisfacao.equals(getSatisfacao(pRespostaForm.getJsonResposta()))) {
            return null;
        }
        pRespostaForm.setJsonResposta(UtilCRCJson.getTextoByJsonObjeect(pResposta));
        ContatoProspecto contato = getContatoDaResposta(variaveis, pRespostaForm.getPessoa());
        return ModuloCRMAplicacao.satisfacaoClienteNotificarMudanca(pRespostaForm.getPessoa(), satisfacao.getRegistro(), contato);
    }

    /**
     * @param pVariaveis variáveis da resposta
     * @return a satisfação da variável satisfacao (aceita também SATISFACAO,
     * satisfação e dados.satisfacao), ou null se não houver ou não for
     * reconhecida
     */
    public static FabSatisfacaoCliente getSatisfacao(Map<String, String> pVariaveis) {
        if (pVariaveis == null) {
            return null;
        }
        for (Map.Entry<String, String> variavel : pVariaveis.entrySet()) {
            String nome = normalizar(variavel.getKey());
            if (nome.startsWith("dados.")) {
                nome = nome.substring(6);
            }
            if (NOME_VARIAVEL_SATISFACAO.equals(nome)) {
                return getSatisfacaoPorTexto(variavel.getValue());
            }
        }
        return null;
    }

    /**
     * @param pJsonResposta JSON guardado na resposta do CRM
     * @return a satisfação que ele registrava, ou null
     */
    public static FabSatisfacaoCliente getSatisfacao(String pJsonResposta) {
        if (pJsonResposta == null || pJsonResposta.trim().isEmpty()) {
            return null;
        }
        try (JsonReader leitor = Json.createReader(new StringReader(pJsonResposta))) {
            JsonObject json = leitor.readObject();
            return getSatisfacao(UtilCRMTypeBot.parseVariablesWithJakarta(json.getJsonArray("variables")));
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * "🤩 Muito satisfeito" → MUITOSATISFEITO, "Satisfeito" → SATISFEITO,
     * "Insatisfeito" ou "Não satisfeito" → INSATISFEITO; também aceita os ids
     * 1, 2 e 3.
     */
    public static FabSatisfacaoCliente getSatisfacaoPorTexto(String pTexto) {
        if (pTexto == null) {
            return null;
        }
        String texto = normalizar(pTexto).replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim();
        switch (texto) {
            case "1":
                return FabSatisfacaoCliente.INSATISFEITO;
            case "2":
                return FabSatisfacaoCliente.SATISFEITO;
            case "3":
                return FabSatisfacaoCliente.MUITOSATISFEITO;
            default:
                break;
        }
        if (texto.contains("muito satisfeito")) {
            return FabSatisfacaoCliente.MUITOSATISFEITO;
        }
        if (texto.contains("insatisfeito") || texto.contains("nao satisfeito")) {
            return FabSatisfacaoCliente.INSATISFEITO;
        }
        if (texto.contains("satisfeito")) {
            return FabSatisfacaoCliente.SATISFEITO;
        }
        return null;
    }

    /**
     * Contato da pessoa que respondeu, pelo EMAIL ou pelo TELEFONE da
     * resposta.
     *
     * @return o contato, ou null se não houver um dessa pessoa
     */
    private static ContatoProspecto getContatoDaResposta(Map<String, String> pVariaveis, Pessoa pPessoa) {
        EntityManager em = UtilSBPersistencia.getEMPadraoNovo();
        try {
            ContatoProspecto contato = null;
            String email = pVariaveis.get("EMAIL");
            if (email != null && !email.trim().isEmpty()) {
                contato = new ConsultaDinamicaDeEntidade(ContatoProspecto.class, em)
                        .addcondicaoCampoIgualA(CPContatoProspecto.email, email.trim())
                        .getPrimeiroRegistro();
            }
            String telefone = pVariaveis.get("TELEFONE");
            if (!isDaPessoa(contato, pPessoa) && telefone != null && !telefone.trim().isEmpty()) {
                contato = new ConsultaDinamicaDeEntidade(ContatoProspecto.class, em)
                        .addcondicaoCampoIgualA(CPContatoProspecto.celularformatointernacional, UtilCRCStringTelefone.gerarNumeroTelefoneInternacional(telefone))
                        .getPrimeiroRegistro();
            }
            return isDaPessoa(contato, pPessoa) ? contato : null;
        } catch (Throwable t) {
            return null;
        } finally {
            UtilSBPersistencia.fecharEM(em);
        }
    }

    private static boolean isDaPessoa(ContatoProspecto pContato, Pessoa pPessoa) {
        return pContato != null && pContato.getProspecto() != null && pPessoa != null
                && pContato.getProspecto().getId().equals(pPessoa.getId());
    }

    private static String normalizar(String pTexto) {
        if (pTexto == null) {
            return "";
        }
        return Normalizer.normalize(pTexto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .trim();
    }

}
