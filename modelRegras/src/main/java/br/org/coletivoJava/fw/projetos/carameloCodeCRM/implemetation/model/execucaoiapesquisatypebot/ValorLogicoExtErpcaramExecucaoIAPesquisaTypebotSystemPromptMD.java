package br.org.coletivoJava.fw.projetos.carameloCodeCRM.implemetation.model.execucaoiapesquisatypebot;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.dadosDinamicos.TipoDadoCRM;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.instrucao.InstrucaoIA;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.instrucao.InstrucaoIAPlaceHolders;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.api.model.execucaoiapesquisatypebot.ValorLogicoExecucaoIAPesquisaTypebot;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.api.model.execucaoiapesquisatypebot.ValoresLogicosExecucaoIAPesquisaTypebot;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.implemetation.model.execucaoia.ValorLogicoExtErpcaramExecucaoIASystemPromptMD;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.FabTipoAtributoObjeto;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoEntidadeSimples;
import java.util.List;
import javax.persistence.EntityManager;

@ValorLogicoExecucaoIAPesquisaTypebot(calculo = ValoresLogicosExecucaoIAPesquisaTypebot.SYSTEMPROMPTMD)
public class ValorLogicoExtErpcaramExecucaoIAPesquisaTypebotSystemPromptMD
        extends
        ValorLogicoExtErpcaramExecucaoIASystemPromptMD {

    private static final int MAXIMO_OPCOES_LISTADAS = 20;

    public ValorLogicoExtErpcaramExecucaoIAPesquisaTypebotSystemPromptMD(
            ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    /**
     * Sem os marcadores do Mautic: na pesquisa os "placeholders" são as
     * variáveis do Typebot, que vão em getInstrucoesExecucao.
     */
    @Override
    public InstrucaoIAPlaceHolders gerarPlaceHolder() {
        return null;
    }

    /**
     * Com habilitarPLaceHolders no tipo de execução, acrescenta as variáveis
     * que o CRM lê da pesquisa: as padrão e os tipos de dado cadastrados.
     */
    @Override
    public List<InstrucaoIA> getInstrucoesExecucao(EntityManager em) {
        List<InstrucaoIA> instrucoes = super.getInstrucoesExecucao(em);
        if (getExecucaoIA().getTipoExecucao() == null || !getExecucaoIA().getTipoExecucao().isHabilitarPLaceHolders()) {
            return instrucoes;
        }
        InstrucaoIA instrucao = new InstrucaoIA();
        instrucao.setNome("Variáveis da pesquisa no CRM");
        instrucao.setConteudo(gerarTextoVariaveis(em));
        instrucao.setAtivo(true);
        instrucoes.add(instrucao);
        return instrucoes;
    }

    private String gerarTextoVariaveis(EntityManager em) {
        StringBuilder texto = new StringBuilder();
        texto.append("O CRM lê as respostas pelos nomes das variáveis do Typebot. O nome tem de bater letra por letra, com as mesmas maiúsculas e minúsculas.\n\n");
        texto.append("Variáveis padrão do contato:\n\n");
        texto.append("- NOME: nome da pessoa.\n");
        texto.append("- EMPRESA: nome da empresa.\n");
        texto.append("- EMAIL: e-mail do contato. Obrigatória: identifica o contato e marca o convite como pesquisa realizada.\n");
        texto.append("- TELEFONE: celular com DDD.\n");
        texto.append("- REFERENCIA: quem indicou.\n");
        texto.append("- porte (minúsculas): o id numérico do porte da empresa, nunca o texto da opção.\n");
        texto.append("- satisfacao (minúsculas, sem acento): opções Muito satisfeito, Satisfeito e Insatisfeito, com ou sem emoji antes do texto.\n\n");
        texto.append("A resposta só é gravada com EMAIL ou TELEFONE. O link do convite já preenche NOME, EMPRESA, EMAIL, SUCESSO, REPRESENTANTE e os dados extras da pesquisa: declare essas variáveis e só pergunte quando estiverem vazias.\n\n");

        List<TipoDadoCRM> tiposDado = UtilSBPersistencia.getListaTodos(TipoDadoCRM.class, em);
        if (tiposDado == null || tiposDado.isEmpty()) {
            texto.append("Não há tipos de dado cadastrados no CRM: não crie variáveis com o prefixo dados.\n");
            return texto.toString();
        }
        texto.append("Dados do CRM: para gravar uma resposta num tipo de dado, use a variável dados. seguida do nome exatamente como abaixo. Use só estes:\n\n");
        texto.append("| Variável | Descrição | Tipo | Opções |\n");
        texto.append("| --- | --- | --- | --- |\n");
        for (TipoDadoCRM tipoDado : tiposDado) {
            if (tipoDado.getNome() == null || tipoDado.getNome().trim().isEmpty()) {
                continue;
            }
            texto.append("| dados.").append(limparCelula(tipoDado.getNome()))
                    .append(" | ").append(limparCelula(tipoDado.getLabel()))
                    .append(" | ").append(tipoDado.getFabricaTipoAtributo() == null ? "" : tipoDado.getFabricaTipoAtributo().name())
                    .append(" | ").append(getOpcoes(tipoDado))
                    .append(" |\n");
        }
        return texto.toString();
    }

    private String getOpcoes(TipoDadoCRM pTipoDado) {
        if (pTipoDado.getFabricaTipoAtributo() != FabTipoAtributoObjeto.OBJETO_DE_UMA_LISTA) {
            return "";
        }
        try {
            List<ComoEntidadeSimples> opcoes = pTipoDado.getListaDeOpcoes();
            if (opcoes == null || opcoes.isEmpty()) {
                return "";
            }
            StringBuilder texto = new StringBuilder();
            int quantidade = 0;
            for (ComoEntidadeSimples opcao : opcoes) {
                if (quantidade == MAXIMO_OPCOES_LISTADAS) {
                    texto.append(", ...");
                    break;
                }
                if (quantidade > 0) {
                    texto.append(", ");
                }
                texto.append(limparCelula(opcao.getNome()));
                quantidade++;
            }
            return texto.toString();
        } catch (Throwable t) {
            return "";
        }
    }

    private String limparCelula(String pTexto) {
        if (pTexto == null) {
            return "";
        }
        return pTexto.replace("|", "/").replace("\n", " ").trim();
    }

}
