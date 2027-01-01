package br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucaoAtividade;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.Atividade.AtividadeCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot.TipoPesquisaChatBot;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.mail.templates.ModeloEmailMarketing;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.modeloEmail.ModeloEmail;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuario.UsuarioCRM;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucao.TipoExecucaoIA;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.ia.ComoExecucaoIA;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.ia.ComoFabricaExecucaoIA;
import br.org.coletivoJava.fw.api.erp.ia.escopo.UtilCRCIAJson;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoObjetoDaFabrica;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoEntidadeSimples;

/**
 * Tipos de execução de IA criados por padrão. Outros tipos podem ser
 * cadastrados pelo usuário diretamente em {@link TipoExecucaoIA}.
 *
 * @author salvio
 */
public enum FabTipoExecucaoIA implements ComoFabricaExecucaoIA {

    @InfoObjetoDaFabrica(classeObjeto = TipoExecucaoIA.class, id = 1, icone = "fa fa-envelope-circle-check", nomeObjeto = "E-mail transacional")
    EMAIL_TRANSACIONAL,
    @InfoObjetoDaFabrica(classeObjeto = TipoExecucaoIA.class, id = 2, icone = "fa fa-envelope-open-text", nomeObjeto = "E-mail marketing")
    EMAIL_MARKETING,
    @InfoObjetoDaFabrica(classeObjeto = TipoExecucaoIA.class, id = 3, icone = "fa fa-chess", nomeObjeto = "Estratégia de marketing")
    ESTRATEGIA_MARKETING,
    @InfoObjetoDaFabrica(classeObjeto = TipoExecucaoIA.class, id = 4, icone = "fa fa-bullseye", nomeObjeto = "Análise de posicionamento de marketing")
    ANALISE_POSICIONAMENTO_MARKETING,
    @InfoObjetoDaFabrica(classeObjeto = TipoExecucaoIA.class, id = 5, icone = "fa fa-bullseye", nomeObjeto = "Análise de posicionamento de marketing")
    EXECUCAO_ATIVIDADE,
    @InfoObjetoDaFabrica(classeObjeto = TipoExecucaoIA.class, id = 6, icone = "fa fa-comments", nomeObjeto = "Pesquisa Typebot")
    PESQUISA_TYPEBOT,
    @InfoObjetoDaFabrica(classeObjeto = TipoExecucaoIA.class, id = 7, icone = "fa fa-calendar-check", nomeObjeto = "Configuração de disponibilidades")
    CONFIGURAR_DISPONIBILIDADES;

    @Override
    public TipoExecucaoIA getRegistro() {
        TipoExecucaoIA tipo = (TipoExecucaoIA) ComoFabricaExecucaoIA.super.getRegistro();

        switch (this) {
            case EMAIL_TRANSACIONAL:
                tipo.setDescricao("E-mail de comunicação operacional com o cliente (confirmação, aviso, lembrete), direto e sem apelo comercial.");
                tipo.setStructuredOutputConfig(UtilCRCIAJson.formato(
                        UtilCRCIAJson.texto("assunto"), UtilCRCIAJson.texto("preheader"), UtilCRCIAJson.texto("corpoHtml"), UtilCRCIAJson.texto("corpoTexto")));
                tipo.setHabilitarPLaceHolders(true);
                break;
            case EMAIL_MARKETING:
                tipo.setInstrucaoPrincipal("Assunto :\n"
                        + "Entre 30 e 50 caracteres; nunca mais de 60.\n"
                        + "Específico e honesto: diga o que o e-mail entrega. O conteúdo precisa cumprir o que o assunto promete.\n"
                        + "Pode personalizar com {contactfield=firstname|} quando soar natural, no máximo uma vez.\n"
                        + "Sem CAIXA ALTA, sem mais de um ponto de exclamação, sem emojis em excesso (no máximo um, e só se combinar com o tom).\n"
                        + "\n"
                        + "Conteúdo:\n"
                        + "Uma ideia central por e-mail e uma única chamada para ação principal.\n"
                        + "Estrutura: saudação curta, contexto (1 a 2 parágrafos), benefício, chamada para ação e fechamento.\n"
                        + "Parágrafos de 1 a 3 frases. Frases curtas e diretas.\n"
                        + "Escreva para o leitor (\"você\"), com foco no benefício dele, não nas características do produto.\n"
                        + "O e-mail completo deve ser lido em menos de 1 minuto: entre 80 e 200 palavras na maioria dos casos.\n"
                        + "Português do Brasil, tom profissional e próximo. Sem jargão.\n"
                        + "\n");

                tipo.setDescricao("E-mail de divulgação ou relacionamento, com foco em engajamento e chamada para ação.");
                tipo.setStructuredOutputConfig(UtilCRCIAJson.formato(
                        UtilCRCIAJson.texto("assunto"), UtilCRCIAJson.texto("preheader"), UtilCRCIAJson.texto("corpoHtml"), UtilCRCIAJson.texto("corpoTexto"),
                        UtilCRCIAJson.texto("chamadaParaAcao")));
                tipo.setHabilitarPLaceHolders(true);
                break;
            case ESTRATEGIA_MARKETING:
                tipo.setDescricao("Plano de marketing com objetivos, público, canais, ações e indicadores.");
                tipo.setStructuredOutputConfig(UtilCRCIAJson.formato(
                        UtilCRCIAJson.texto("resumo"), UtilCRCIAJson.listaTexto("objetivos"), UtilCRCIAJson.texto("publicoAlvo"), UtilCRCIAJson.listaTexto("canais"),
                        UtilCRCIAJson.listaObjetos("acoes", UtilCRCIAJson.texto("titulo"), UtilCRCIAJson.texto("descricao"), UtilCRCIAJson.texto("prazo")),
                        UtilCRCIAJson.listaTexto("indicadores")));
                break;
            case ANALISE_POSICIONAMENTO_MARKETING:
                tipo.setDescricao("Análise do posicionamento da marca frente ao mercado e concorrentes, com recomendações.");
                tipo.setStructuredOutputConfig(UtilCRCIAJson.formato(
                        UtilCRCIAJson.texto("resumo"), UtilCRCIAJson.listaTexto("pontosFortes"), UtilCRCIAJson.listaTexto("pontosFracos"),
                        UtilCRCIAJson.listaTexto("oportunidades"), UtilCRCIAJson.listaTexto("ameacas"), UtilCRCIAJson.listaTexto("diferenciais"),
                        UtilCRCIAJson.listaTexto("recomendacoes")));
                tipo.setHabilitarPLaceHolders(true);
                break;
            case EXECUCAO_ATIVIDADE:
                tipo.setDescricao("Apoio para execução de atividades");
                tipo.setStructuredOutputConfig(UtilCRCIAJson.formato(
                        UtilCRCIAJson.texto("assunto"),
                        UtilCRCIAJson.texto("preheader"),
                        UtilCRCIAJson.texto("corpoHtml"),
                        UtilCRCIAJson.texto("corpoTexto")
                ));
                tipo.setHabilitarPLaceHolders(false);
                break;
            case PESQUISA_TYPEBOT:
                tipo.setInstrucaoPrincipal("Você cria e revisa o fluxo de uma pesquisa feita no Typebot.\n"
                        + "O fluxo atual vem no fim do diálogo, em JSON do Typebot (versão 6), com groups, edges, events e variables. Ele é sempre a versão salva agora no Typebot e pode ter sido alterado direto lá.\n"
                        + "Aplique só o que a pessoa pediu e mantenha o resto como está.\n"
                        + "Devolva em typebotJson o JSON completo, com as mesmas chaves (groups, edges, events, variables).\n"
                        + "Mantenha os ids que já existem. Para itens novos, crie ids únicos com a letra c seguida de 23 letras minúsculas ou números.\n"
                        + "Toda edge precisa apontar para um bloco, item, evento ou grupo que exista.\n"
                        + "\n"
                        + "Dados padrão, que o CRM usa para achar ou cadastrar o contato: NOME, EMPRESA, TELEFONE, EMAIL e REFERENCIA, em letras maiúsculas, e porte, em letras minúsculas. "
                        + "Use esses nomes exatos e não os renomeie nem remova: o Typebot e o CRM diferenciam maiúsculas de minúsculas. A resposta só é gravada no CRM se tiver TELEFONE ou EMAIL.\n"
                        + "A variável porte guarda o id numérico do porte da empresa cadastrado no CRM, nunca o texto da opção.\n"
                        + "Dado dinâmico do CRM: crie a variável com o prefixo dados. (em minúsculas) seguido do nome do tipo de dado exatamente como está cadastrado, letra por letra, com as mesmas maiúsculas, espaços e acentos, por exemplo dados.satisfacao. "
                        + "Variável sem esse prefixo não é gravada no CRM.\n"
                        + "Não altere nem remova os blocos Webhook que já existem: o CRM coloca e mantém o webhook no fim do fluxo.\n"
                        + "\n"
                        + "Em resumoAlteracoes, explique em poucas frases o que mudou.\n"
                        + "Português do Brasil, frases curtas e tom próximo.\n");
                tipo.setDescricao("Criação e revisão do fluxo de uma pesquisa no Typebot a partir do pedido da pessoa.");
                tipo.setStructuredOutputConfig(UtilCRCIAJson.formato(
                        UtilCRCIAJson.texto("resumoAlteracoes"), UtilCRCIAJson.texto("typebotJson")));
                tipo.setHabilitarPLaceHolders(true);
                break;
            case CONFIGURAR_DISPONIBILIDADES:
                tipo.setInstrucaoPrincipal("Você configura as disponibilidades de agenda de um atendente do CRM.\n"
                        + "Cada disponibilidade é uma janela só: um período de validade (diaInicial e diaFinal), uma faixa de horário por dia (horarioInicio e horarioFim), os dias da semana em que vale e a lista de tipos de reserva atendidos nela. "
                        + "Quando dois tipos de reserva têm dias ou horários diferentes, eles ficam em disponibilidades separadas. Um intervalo no meio do dia, como o almoço, também separa a janela em duas.\n"
                        + "As respostas do atendente vêm na mensagem. No fim do diálogo vêm o escopo geral, os tipos de reserva que podem ser usados e as disponibilidades que ainda valem, com os ids.\n"
                        + "\n"
                        + "Regras:\n"
                        + "- Use o menor número de disponibilidades que cubra o que o atendente pediu.\n"
                        + "- Prefira ALTERAR uma disponibilidade existente (por exemplo, estender o diaFinal) a CRIAR outra igual.\n"
                        + "- Use ENCERRAR para disponibilidades repetidas, sobrepostas ou que o atendente não quer mais. Não deixe duas disponibilidades cobrindo o mesmo tipo de reserva no mesmo dia e horário.\n"
                        + "- Toda disponibilidade fica dentro do escopo geral: horário dentro do horário do escopo (quando ele tem horário), dias só entre os dias do escopo e diaInicial a partir da data inicial do escopo. O escopo não tem data final.\n"
                        + "- Use só os ids de tipos de reserva e de disponibilidades que estão nas listas. Nunca invente ids.\n"
                        + "- Sem período informado, use de hoje até 6 meses à frente.\n"
                        + "\n"
                        + "O modo vem na mensagem e decide o que fazer com as disponibilidades que já valem:\n"
                        + "- Modo AJUSTAR: as respostas dizem só o que entra ou muda, não a agenda inteira. Um horário novo é acréscimo e não substitui os que já existem. "
                        + "Mantenha tudo o que o atendente pediu para manter e tudo o que ele não citou: não inclua essas disponibilidades em alteracoes. "
                        + "Use ENCERRAR só quando ele pedir para tirar algo, ou para uma disponibilidade repetida.\n"
                        + "- Modo DO_ZERO: as respostas descrevem a agenda inteira. Reaproveite com ALTERAR as disponibilidades que batem com ela e use ENCERRAR nas que não cabem mais, "
                        + "exceto as que o atendente pediu para manter.\n"
                        + "Em qualquer modo, se o pedido de manter algo conflitar com outra resposta, mantenha e explique em resumoAlteracoes.\n"
                        + "\n"
                        + "Formato de cada item de alteracoes:\n"
                        + "- operacao: CRIAR, ALTERAR ou ENCERRAR.\n"
                        + "- idDisponibilidade: o id da disponibilidade em ALTERAR e ENCERRAR; vazio em CRIAR.\n"
                        + "- diaInicial e diaFinal: datas no formato AAAA-MM-DD.\n"
                        + "- horarioInicio e horarioFim: horas no formato HH:mm, de 24 horas.\n"
                        + "- diasDaSemana: sete caracteres 0 ou 1, de segunda a domingo. Exemplo: 1111100 é de segunda a sexta.\n"
                        + "- idsTiposReserva: ids dos tipos de reserva separados por vírgula, como 3,5.\n"
                        + "- motivo: uma frase curta explicando a mudança.\n"
                        + "Em ENCERRAR, só operacao, idDisponibilidade e motivo importam; deixe os outros campos vazios.\n"
                        + "\n"
                        + "Em resumoAlteracoes, explique em poucas frases, para o atendente, como a agenda vai ficar. Se alguma resposta foi ambígua, diga o que você entendeu.\n"
                        + "Português do Brasil, frases curtas e tom próximo.\n");
                tipo.setDescricao("Configuração das disponibilidades de agenda do atendente a partir de perguntas prontas, respeitando o escopo geral.");
                tipo.setStructuredOutputConfig(UtilCRCIAJson.formato(
                        UtilCRCIAJson.texto("resumoAlteracoes"),
                        UtilCRCIAJson.listaObjetos("alteracoes",
                                UtilCRCIAJson.texto("operacao"),
                                UtilCRCIAJson.texto("idDisponibilidade"),
                                UtilCRCIAJson.texto("diaInicial"),
                                UtilCRCIAJson.texto("diaFinal"),
                                UtilCRCIAJson.texto("horarioInicio"),
                                UtilCRCIAJson.texto("horarioFim"),
                                UtilCRCIAJson.texto("diasDaSemana"),
                                UtilCRCIAJson.texto("idsTiposReserva"),
                                UtilCRCIAJson.texto("motivo"))));
                tipo.setHabilitarPLaceHolders(false);
                break;
            default:
                throw new AssertionError(this.name());
        }
        return tipo;
    }

    @Override
    public Class<? extends ComoExecucaoIA> getClasseExecucaoPorEntidade(ComoEntidadeSimples pEntidade) {
        if (pEntidade instanceof ModeloEmailMarketing) {
            return ExecucaoIAModeloEmailMkt.class;
        }
        if (pEntidade instanceof AtividadeCRM) {
            return ExecucaoIAAtividade.class;
        }
        if (pEntidade instanceof ModeloEmail) {
            return ExecucaoIAModeloEmailAtividade.class;
        }
        if (pEntidade instanceof TipoPesquisaChatBot) {
            return ExecucaoIAPesquisaTypebot.class;
        }
        if (pEntidade instanceof UsuarioCRM) {
            return ExecucaoIADisponibilidades.class;
        }

        return null;
    }

}
