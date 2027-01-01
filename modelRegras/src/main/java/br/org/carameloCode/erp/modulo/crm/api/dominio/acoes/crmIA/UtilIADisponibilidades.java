package br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmIA;

import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.disponibilidade.DisponibilidadeAtdmtPublico;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.escopoPesquisa.EscopoPesquisaMelhorHorario;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.tipoAgendamentoPublico.TipoAgendamentoAtdmPublico;
import br.org.carameloCode.erp.modulo.crm.api.model.disponibilidadeatdmtpublico.CPDisponibilidadeAtdmtPublico;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuario.UsuarioCRM;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucaoAtividade.ExecucaoIADisponibilidades;
import com.super_bits.modulosSB.Persistencia.dao.consultaDinamica.ConsultaDinamicaDeEntidade;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCJson;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringValidador;
import com.super_bits.modulosSB.SBCore.modulos.TratamentoDeErros.ErroRegraDeNegocio;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import java.io.Serializable;
import java.sql.Time;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.persistence.EntityManager;

/**
 * Regras da configuração de disponibilidades com IA: o escopo geral que tem de
 * estar pronto antes, o texto enviado à IA (respostas e rodapé com o estado
 * atual) e a leitura e validação da proposta que a IA devolve.
 *
 * A proposta é sempre validada aqui, ao gerar e de novo ao aplicar, para que
 * nada fora do escopo geral, com id inventado ou de outro atendente chegue às
 * disponibilidades.
 *
 * @author salvio
 */
public final class UtilIADisponibilidades {

    public static final ZoneId FUSO_AGENDA = ZoneId.of("America/Sao_Paulo");

    public static final String OPERACAO_CRIAR = "CRIAR";
    public static final String OPERACAO_ALTERAR = "ALTERAR";
    public static final String OPERACAO_ENCERRAR = "ENCERRAR";

    private static final DateTimeFormatter FORMATO_DATA_IA = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter FORMATO_HORA_IA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FORMATO_DATA_USUARIO = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Locale PT_BR = new Locale("pt", "BR");

    private UtilIADisponibilidades() {
    }

    public static LocalDate getHoje() {
        return LocalDate.now(FUSO_AGENDA);
    }

    // ---------------------------------------------------------------- escopo geral
    /**
     * O escopo geral (escopoAgendaClientes do atendente) é o filtro que vale
     * quando o cliente procura um horário na agenda. Ele tem de estar
     * configurado antes de a IA montar as disponibilidades, que ficam dentro
     * dele.
     *
     * @param pUsuario atendente
     * @return null se o escopo está pronto, senão o que falta, para mostrar ao
     * atendente
     */
    public static String getPendenciaEscopoGeral(UsuarioCRM pUsuario) {
        if (pUsuario == null) {
            return "Atendente não informado";
        }
        EscopoPesquisaMelhorHorario escopo = pUsuario.getEscopoAgendaClientes();
        if (escopo == null) {
            return "Antes de configurar suas disponibilidades, configure o escopo geral da sua agenda. "
                    + "Ele é o filtro que vale quando o cliente procura um horário: seu horário comercial, se a agenda está ativa e a partir de quando ela vale.";
        }
        if (!escopo.isAtivo()) {
            return "O escopo geral da sua agenda está inativo, então nenhum cliente encontra horário. Ative o escopo geral antes de configurar as disponibilidades.";
        }
        //o escopo não tem data final: ativo ou inativo é o que diz se ele vale
        return null;
    }

    public static void validarEscopoGeral(UsuarioCRM pUsuario) throws ErroRegraDeNegocio {
        String pendencia = getPendenciaEscopoGeral(pUsuario);
        if (pendencia != null) {
            throw new ErroRegraDeNegocio(pendencia);
        }
    }

    /**
     * Tipos de reserva que a IA pode usar: os do escopo geral, se ele restringe,
     * ou todos os ativos.
     */
    public static List<TipoAgendamentoAtdmPublico> getTiposPermitidos(UsuarioCRM pUsuario, EntityManager pEm) {
        EscopoPesquisaMelhorHorario escopo = pUsuario.getEscopoAgendaClientes();
        if (escopo != null && escopo.getTiposAgendamentosDisponiveis() != null && !escopo.getTiposAgendamentosDisponiveis().isEmpty()) {
            return new ArrayList<>(escopo.getTiposAgendamentosDisponiveis());
        }
        ConsultaDinamicaDeEntidade consulta = new ConsultaDinamicaDeEntidade(TipoAgendamentoAtdmPublico.class, pEm);
        consulta.addCondicaoPositivo("ativo");
        List<TipoAgendamentoAtdmPublico> tipos = consulta.gerarResultados();
        return tipos == null ? new ArrayList<>() : tipos;
    }

    /**
     * Disponibilidades do atendente que ainda valem (diaFinal de hoje em
     * diante). As vencidas ficam fora: a IA não precisa delas.
     */
    public static List<DisponibilidadeAtdmtPublico> getDisponibilidadesVigentes(UsuarioCRM pUsuario, EntityManager pEm) {
        ConsultaDinamicaDeEntidade consulta = new ConsultaDinamicaDeEntidade(DisponibilidadeAtdmtPublico.class, pEm)
                .addCondicaoManyToOneIgualA(CPDisponibilidadeAtdmtPublico.usuarioresponsavel, pUsuario);
        List<DisponibilidadeAtdmtPublico> todas = consulta.gerarResultados();
        List<DisponibilidadeAtdmtPublico> vigentes = new ArrayList<>();
        if (todas == null) {
            return vigentes;
        }
        LocalDate hoje = getHoje();
        for (DisponibilidadeAtdmtPublico disponibilidade : todas) {
            if (disponibilidade.getDiaFinal() != null && !toLocalDate(disponibilidade.getDiaFinal()).isBefore(hoje)) {
                vigentes.add(disponibilidade);
            }
        }
        return vigentes;
    }

    // ---------------------------------------------------------------- texto para a IA
    /**
     * Mensagem do atendente: as respostas das perguntas prontas.
     */
    public static String gerarMensagem(ExecucaoIADisponibilidades pExecucao) {
        StringBuilder texto = new StringBuilder();
        texto.append("Configure minhas disponibilidades de agenda a partir destas respostas.\n\n");
        if (pExecucao.isModoAjustar()) {
            texto.append("**Modo:** AJUSTAR. Quero manter o que já está cadastrado e mudar só o que conto abaixo.\n\n");
            adicionarResposta(texto, "O que manter do que já está cadastrado", pExecucao.getRespostaManter());
        } else {
            texto.append("**Modo:** DO_ZERO. As respostas abaixo descrevem minha agenda inteira.\n\n");
            if (!UtilCRCStringValidador.isNuloOuEmbranco(pExecucao.getRespostaManter())) {
                adicionarResposta(texto, "O que manter do que já está cadastrado", pExecucao.getRespostaManter());
            }
        }
        adicionarResposta(texto, pExecucao.isModoAjustar() ? "Dias e horários que entram ou mudam" : "Dias e horários em que vou atender",
                pExecucao.getRespostaHorariosTrabalho());
        adicionarResposta(texto, "Separação por tipo de reserva", pExecucao.getRespostaSeparacaoPorServico());
        adicionarResposta(texto, "Pausas e dias sem atendimento", pExecucao.getRespostaPausas());
        adicionarResposta(texto, "Período em que vale", pExecucao.getRespostaPeriodo());
        adicionarResposta(texto, "Observações", pExecucao.getRespostaObservacoes());
        return texto.toString();
    }

    /**
     * Modo da configuração: sem escolha gravada, ajusta quando já há
     * disponibilidades que valem e configura do zero quando não há.
     */
    public static String getModoEfetivo(ExecucaoIADisponibilidades pExecucao, UsuarioCRM pUsuario, EntityManager pEm) {
        if (ExecucaoIADisponibilidades.MODO_AJUSTAR.equals(pExecucao.getModoConfiguracao())
                || ExecucaoIADisponibilidades.MODO_DO_ZERO.equals(pExecucao.getModoConfiguracao())) {
            return pExecucao.getModoConfiguracao();
        }
        return getDisponibilidadesVigentes(pUsuario, pEm).isEmpty() ? ExecucaoIADisponibilidades.MODO_DO_ZERO : ExecucaoIADisponibilidades.MODO_AJUSTAR;
    }

    /**
     * @return o que falta responder para pedir a proposta, ou null
     */
    public static String getPendenciaRespostas(ExecucaoIADisponibilidades pExecucao) {
        if (!pExecucao.isModoAjustar()) {
            if (UtilCRCStringValidador.isNuloOuEmbranco(pExecucao.getRespostaHorariosTrabalho())) {
                return "Conte em quais dias e horários você vai atender";
            }
            return null;
        }
        if (UtilCRCStringValidador.isNuloOuEmbranco(pExecucao.getRespostaHorariosTrabalho())
                && UtilCRCStringValidador.isNuloOuEmbranco(pExecucao.getRespostaSeparacaoPorServico())
                && UtilCRCStringValidador.isNuloOuEmbranco(pExecucao.getRespostaPausas())
                && UtilCRCStringValidador.isNuloOuEmbranco(pExecucao.getRespostaPeriodo())
                && UtilCRCStringValidador.isNuloOuEmbranco(pExecucao.getRespostaObservacoes())) {
            return "Conte o que você quer acrescentar ou mudar na sua agenda";
        }
        return null;
    }

    private static void adicionarResposta(StringBuilder pTexto, String pPergunta, String pResposta) {
        pTexto.append("**").append(pPergunta).append(":** ");
        pTexto.append(UtilCRCStringValidador.isNuloOuEmbranco(pResposta) ? "(sem resposta)" : pResposta.trim());
        pTexto.append("\n\n");
    }

    /**
     * Estado atual que vai no rodapé do diálogo (e não na mensagem, para não
     * repetir no histórico): hoje, escopo geral, tipos de reserva e
     * disponibilidades vigentes, com os ids que a IA pode usar.
     */
    public static String gerarRodape(UsuarioCRM pUsuario, EntityManager pEm) {
        EscopoPesquisaMelhorHorario escopo = pUsuario.getEscopoAgendaClientes();
        StringBuilder texto = new StringBuilder();
        texto.append("Hoje é ").append(getHoje().format(FORMATO_DATA_IA)).append(" (")
                .append(getHoje().getDayOfWeek().getDisplayName(TextStyle.FULL, PT_BR)).append(").\n\n");

        texto.append("Escopo geral do atendente, o filtro que vale quando o cliente procura um horário:\n");
        if (isEscopoComHorario(escopo)) {
            texto.append("- Horário: ").append(formatarHora(escopo.getHorarioinicio())).append(" às ").append(formatarHora(escopo.getHorarioFinal())).append("\n");
        } else {
            texto.append("- Horário: sem limite de horário\n");
        }
        texto.append("- Dias da semana (segunda a domingo): ").append(getDiasEscopo(escopo)).append(" (").append(descreverDias(getDiasEscopo(escopo))).append(")\n");
        if (escopo.getDataInicial() != null) {
            texto.append("- Vale a partir de: ").append(toLocalDate(escopo.getDataInicial()).format(FORMATO_DATA_IA)).append("\n");
        }
        texto.append("\n");

        texto.append("Tipos de reserva que podem ser usados:\n\n");
        texto.append("| id | nome | minutos | modo |\n");
        texto.append("| --- | --- | --- | --- |\n");
        for (TipoAgendamentoAtdmPublico tipo : getTiposPermitidos(pUsuario, pEm)) {
            texto.append("| ").append(tipo.getId())
                    .append(" | ").append(limparCelula(tipo.getNome()))
                    .append(" | ").append(tipo.getMinutosProgramadosAtendimento())
                    .append(" | ").append(tipo.isUmAtendimentoRemoto() ? "remoto" : "presencial")
                    .append(" |\n");
        }
        texto.append("\n");

        List<DisponibilidadeAtdmtPublico> vigentes = getDisponibilidadesVigentes(pUsuario, pEm);
        if (vigentes.isEmpty()) {
            texto.append("O atendente não tem disponibilidades que ainda valem.\n");
            return texto.toString();
        }
        texto.append("Disponibilidades do atendente que ainda valem:\n\n");
        texto.append("| id | diaInicial | diaFinal | horário | diasDaSemana | ids dos tipos |\n");
        texto.append("| --- | --- | --- | --- | --- | --- |\n");
        for (DisponibilidadeAtdmtPublico disponibilidade : vigentes) {
            texto.append("| ").append(disponibilidade.getId())
                    .append(" | ").append(toLocalDate(disponibilidade.getDiaInicial()).format(FORMATO_DATA_IA))
                    .append(" | ").append(toLocalDate(disponibilidade.getDiaFinal()).format(FORMATO_DATA_IA))
                    .append(" | ").append(formatarHora(disponibilidade.getHorarioInicio())).append(" às ").append(formatarHora(disponibilidade.getHorarioFim()))
                    .append(" | ").append(disponibilidade.getDiasDaSemana())
                    .append(" | ").append(getIdsTipos(disponibilidade.getTiposAgendamentosPublicos()))
                    .append(" |\n");
        }
        return texto.toString();
    }

    // ---------------------------------------------------------------- proposta da IA
    /**
     * Lê e valida a proposta da última resposta estruturada do diálogo.
     *
     * @throws ErroRegraDeNegocio com o primeiro problema encontrado, numerado
     * pela posição da mudança na proposta
     */
    public static PropostaDisponibilidades lerProposta(String pDialogoJson, UsuarioCRM pUsuario, EntityManager pEm) throws ErroRegraDeNegocio {
        JsonObject conteudo = getUltimaRespostaEstruturada(pDialogoJson);
        PropostaDisponibilidades proposta = new PropostaDisponibilidades();
        proposta.setResumo(conteudo.getString("resumoAlteracoes", ""));
        JsonArray alteracoes;
        try {
            alteracoes = conteudo.getJsonArray("alteracoes");
        } catch (ClassCastException ex) {
            throw new ErroRegraDeNegocio("A IA devolveu a lista de mudanças num formato inválido");
        }
        if (alteracoes == null) {
            throw new ErroRegraDeNegocio("A IA não devolveu a lista de mudanças");
        }

        EscopoPesquisaMelhorHorario escopo = pUsuario.getEscopoAgendaClientes();
        List<TipoAgendamentoAtdmPublico> tiposPermitidos = getTiposPermitidos(pUsuario, pEm);
        List<DisponibilidadeAtdmtPublico> vigentes = getDisponibilidadesVigentes(pUsuario, pEm);
        List<Long> idsJaAlterados = new ArrayList<>();

        int posicao = 0;
        for (JsonValue valor : alteracoes) {
            posicao++;
            if (valor.getValueType() != JsonValue.ValueType.OBJECT) {
                throw new ErroRegraDeNegocio("Mudança " + posicao + ": formato inválido");
            }
            AlteracaoDisponibilidade alteracao = lerAlteracao(valor.asJsonObject(), posicao, escopo, tiposPermitidos, vigentes);
            if (alteracao.getDisponibilidade() != null) {
                if (idsJaAlterados.contains(alteracao.getDisponibilidade().getId())) {
                    throw new ErroRegraDeNegocio("Mudança " + posicao + ": a disponibilidade " + alteracao.getDisponibilidade().getId() + " aparece mais de uma vez");
                }
                idsJaAlterados.add(alteracao.getDisponibilidade().getId());
            }
            proposta.getAlteracoes().add(alteracao);
        }
        return proposta;
    }

    private static AlteracaoDisponibilidade lerAlteracao(JsonObject pJson, int pPosicao, EscopoPesquisaMelhorHorario pEscopo,
            List<TipoAgendamentoAtdmPublico> pTiposPermitidos, List<DisponibilidadeAtdmtPublico> pVigentes) throws ErroRegraDeNegocio {
        String prefixo = "Mudança " + pPosicao + ": ";
        AlteracaoDisponibilidade alteracao = new AlteracaoDisponibilidade();
        alteracao.setMotivo(pJson.getString("motivo", ""));
        String operacao = pJson.getString("operacao", "").trim().toUpperCase();
        if (!OPERACAO_CRIAR.equals(operacao) && !OPERACAO_ALTERAR.equals(operacao) && !OPERACAO_ENCERRAR.equals(operacao)) {
            throw new ErroRegraDeNegocio(prefixo + "operação desconhecida \"" + operacao + "\"");
        }
        alteracao.setOperacao(operacao);

        if (!OPERACAO_CRIAR.equals(operacao)) {
            String textoId = pJson.getString("idDisponibilidade", "").trim();
            DisponibilidadeAtdmtPublico existente = null;
            for (DisponibilidadeAtdmtPublico disponibilidade : pVigentes) {
                if (disponibilidade.getId().toString().equals(textoId)) {
                    existente = disponibilidade;
                    break;
                }
            }
            if (existente == null) {
                throw new ErroRegraDeNegocio(prefixo + "a disponibilidade \"" + textoId + "\" não é uma das suas que ainda valem");
            }
            alteracao.setDisponibilidade(existente);
        }
        if (OPERACAO_ENCERRAR.equals(operacao)) {
            return alteracao;
        }

        LocalDate hoje = getHoje();
        LocalDate diaInicial = lerData(pJson.getString("diaInicial", ""), prefixo + "dia inicial");
        LocalDate diaFinal = lerData(pJson.getString("diaFinal", ""), prefixo + "dia final");
        if (diaFinal.isBefore(diaInicial)) {
            throw new ErroRegraDeNegocio(prefixo + "o dia final é antes do inicial");
        }
        if (diaFinal.isBefore(hoje)) {
            throw new ErroRegraDeNegocio(prefixo + "o dia final já passou");
        }
        boolean mantemInicioOriginal = alteracao.getDisponibilidade() != null
                && diaInicial.equals(toLocalDate(alteracao.getDisponibilidade().getDiaInicial()));
        if (diaInicial.isBefore(hoje) && !mantemInicioOriginal) {
            throw new ErroRegraDeNegocio(prefixo + "o dia inicial já passou");
        }
        if (pEscopo.getDataInicial() != null && diaInicial.isBefore(toLocalDate(pEscopo.getDataInicial())) && !mantemInicioOriginal) {
            throw new ErroRegraDeNegocio(prefixo + "começa antes da data inicial do escopo geral");
        }
        alteracao.setDiaInicial(diaInicial);
        alteracao.setDiaFinal(diaFinal);

        LocalTime horarioInicio = lerHora(pJson.getString("horarioInicio", ""), prefixo + "horário inicial");
        LocalTime horarioFim = lerHora(pJson.getString("horarioFim", ""), prefixo + "horário final");
        if (!horarioFim.isAfter(horarioInicio)) {
            throw new ErroRegraDeNegocio(prefixo + "o horário final precisa ser depois do inicial");
        }
        if (isEscopoComHorario(pEscopo)
                && (horarioInicio.isBefore(toLocalTime(pEscopo.getHorarioinicio())) || horarioFim.isAfter(toLocalTime(pEscopo.getHorarioFinal())))) {
            throw new ErroRegraDeNegocio(prefixo + "o horário " + horarioInicio.format(FORMATO_HORA_IA) + " às " + horarioFim.format(FORMATO_HORA_IA)
                    + " sai do escopo geral (" + formatarHora(pEscopo.getHorarioinicio()) + " às " + formatarHora(pEscopo.getHorarioFinal()) + ")");
        }
        alteracao.setHorarioInicio(horarioInicio);
        alteracao.setHorarioFim(horarioFim);

        String dias = pJson.getString("diasDaSemana", "").trim();
        if (!dias.matches("[01]{7}") || dias.equals("0000000")) {
            throw new ErroRegraDeNegocio(prefixo + "dias da semana inválidos \"" + dias + "\"");
        }
        String diasEscopo = getDiasEscopo(pEscopo);
        for (int i = 0; i < 7; i++) {
            if (dias.charAt(i) == '1' && diasEscopo.charAt(i) != '1') {
                throw new ErroRegraDeNegocio(prefixo + DayOfWeek.of(i + 1).getDisplayName(TextStyle.FULL, PT_BR) + " está fora dos dias do escopo geral");
            }
        }
        alteracao.setDiasDaSemana(dias);

        String idsTipos = pJson.getString("idsTiposReserva", "").trim();
        if (idsTipos.isEmpty()) {
            throw new ErroRegraDeNegocio(prefixo + "nenhum tipo de reserva informado");
        }
        for (String textoId : idsTipos.split(",")) {
            String id = textoId.trim();
            if (id.isEmpty()) {
                continue;
            }
            TipoAgendamentoAtdmPublico tipoEncontrado = null;
            for (TipoAgendamentoAtdmPublico tipo : pTiposPermitidos) {
                if (tipo.getId().toString().equals(id)) {
                    tipoEncontrado = tipo;
                    break;
                }
            }
            if (tipoEncontrado == null) {
                throw new ErroRegraDeNegocio(prefixo + "o tipo de reserva \"" + id + "\" não pode ser usado");
            }
            if (!alteracao.getTiposReserva().contains(tipoEncontrado)) {
                alteracao.getTiposReserva().add(tipoEncontrado);
            }
        }
        if (alteracao.getTiposReserva().isEmpty()) {
            throw new ErroRegraDeNegocio(prefixo + "nenhum tipo de reserva informado");
        }
        return alteracao;
    }

    /**
     * Copia para a disponibilidade os dados de uma mudança CRIAR ou ALTERAR.
     */
    public static void preencherDisponibilidade(DisponibilidadeAtdmtPublico pDisponibilidade, AlteracaoDisponibilidade pAlteracao) {
        pDisponibilidade.setDiaInicial(toDate(pAlteracao.getDiaInicial()));
        pDisponibilidade.setDiaFinal(toDate(pAlteracao.getDiaFinal()));
        pDisponibilidade.setHorarioInicio(Time.valueOf(pAlteracao.getHorarioInicio()));
        pDisponibilidade.setHorarioFim(Time.valueOf(pAlteracao.getHorarioFim()));
        pDisponibilidade.setDiasDaSemana(pAlteracao.getDiasDaSemana());
        pDisponibilidade.setTiposAgendamentosPublicos(new ArrayList<>(pAlteracao.getTiposReserva()));
    }

    /**
     * Encerrar é fazer a disponibilidade terminar ontem, sem apagar: as
     * reservas já feitas nela continuam com a referência.
     */
    public static void encerrarDisponibilidade(DisponibilidadeAtdmtPublico pDisponibilidade) {
        LocalDate ontem = getHoje().minusDays(1);
        if (toLocalDate(pDisponibilidade.getDiaInicial()).isAfter(ontem)) {
            pDisponibilidade.setDiaInicial(toDate(ontem));
        }
        pDisponibilidade.setDiaFinal(toDate(ontem));
    }

    /**
     * Mesmo critério do ModuloCRM_IA: o texto do primeiro bloco da última
     * mensagem do assistente, que é a saída estruturada.
     */
    public static JsonObject getUltimaRespostaEstruturada(String pDialogoJson) throws ErroRegraDeNegocio {
        if (UtilCRCStringValidador.isNuloOuEmbranco(pDialogoJson)) {
            throw new ErroRegraDeNegocio("Nenhuma resposta da IA encontrada no diálogo");
        }
        JsonArray dialogo = UtilCRCJson.getJsonArrayByTexto(pDialogoJson);
        for (int i = dialogo.size() - 1; i >= 0; i--) {
            JsonObject mensagem = dialogo.getJsonObject(i);
            if (!"assistant".equals(mensagem.getString("role", null))) {
                continue;
            }
            JsonValue conteudo = mensagem.get("content");
            if (conteudo != null && conteudo.getValueType() == JsonValue.ValueType.ARRAY) {
                for (JsonValue bloco : conteudo.asJsonArray()) {
                    if (bloco.getValueType() == JsonValue.ValueType.OBJECT
                            && "text".equals(bloco.asJsonObject().getString("type", null))) {
                        return UtilCRCJson.getJsonObjectByTexto(bloco.asJsonObject().getString("text"));
                    }
                }
            } else if (conteudo != null && conteudo.getValueType() == JsonValue.ValueType.STRING) {
                return UtilCRCJson.getJsonObjectByTexto(mensagem.getString("content"));
            }
            break;
        }
        throw new ErroRegraDeNegocio("Nenhuma resposta da IA encontrada no diálogo");
    }

    /**
     * Hash do diálogo, para saber se a proposta dele já foi aplicada.
     */
    public static String getHashDialogo(String pDialogoJson) {
        return pDialogoJson == null ? null : String.valueOf(pDialogoJson.hashCode());
    }

    // ---------------------------------------------------------------- conversões
    public static LocalDate toLocalDate(Date pData) {
        if (pData == null) {
            return null;
        }
        if (pData instanceof java.sql.Date) {
            return ((java.sql.Date) pData).toLocalDate();
        }
        return pData.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static Date toDate(LocalDate pData) {
        return Date.from(pData.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    public static LocalTime toLocalTime(Date pHora) {
        if (pHora == null) {
            return null;
        }
        return new Time(pHora.getTime()).toLocalTime();
    }

    public static String formatarHora(Date pHora) {
        return pHora == null ? "--:--" : toLocalTime(pHora).format(FORMATO_HORA_IA);
    }

    public static String formatarData(LocalDate pData) {
        return pData == null ? "" : pData.format(FORMATO_DATA_USUARIO);
    }

    /**
     * O escopo só limita o horário quando tem início e fim preenchidos, com o
     * fim depois do início.
     */
    public static boolean isEscopoComHorario(EscopoPesquisaMelhorHorario pEscopo) {
        return pEscopo != null && pEscopo.getHorarioinicio() != null && pEscopo.getHorarioFinal() != null
                && toLocalTime(pEscopo.getHorarioFinal()).isAfter(toLocalTime(pEscopo.getHorarioinicio()));
    }

    private static String getDiasEscopo(EscopoPesquisaMelhorHorario pEscopo) {
        String dias = pEscopo.getDiasDaSemana();
        return dias == null || !dias.matches("[01]{7}") || dias.equals("0000000") ? "1111111" : dias;
    }

    /**
     * "1111100" vira "segunda a sexta"; dias soltos viram uma lista.
     */
    public static String descreverDias(String pDias) {
        if (pDias == null || !pDias.matches("[01]{7}")) {
            return "";
        }
        if (pDias.equals("1111111")) {
            return "todos os dias";
        }
        int primeiro = pDias.indexOf('1');
        int ultimo = pDias.lastIndexOf('1');
        if (primeiro >= 0 && ultimo - primeiro >= 2 && pDias.substring(primeiro, ultimo + 1).matches("1+")) {
            return nomeDia(primeiro) + " a " + nomeDia(ultimo);
        }
        List<String> nomes = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            if (pDias.charAt(i) == '1') {
                nomes.add(nomeDia(i));
            }
        }
        return String.join(", ", nomes);
    }

    private static String nomeDia(int pIndice) {
        return DayOfWeek.of(pIndice + 1).getDisplayName(TextStyle.FULL, PT_BR).replace("-feira", "");
    }

    private static String getIdsTipos(List<TipoAgendamentoAtdmPublico> pTipos) {
        if (pTipos == null || pTipos.isEmpty()) {
            return "";
        }
        List<String> ids = new ArrayList<>();
        for (TipoAgendamentoAtdmPublico tipo : pTipos) {
            ids.add(String.valueOf(tipo.getId()));
        }
        return String.join(",", ids);
    }

    private static LocalDate lerData(String pTexto, String pCampo) throws ErroRegraDeNegocio {
        try {
            return LocalDate.parse(pTexto.trim(), FORMATO_DATA_IA);
        } catch (RuntimeException ex) {
            throw new ErroRegraDeNegocio(pCampo + " inválido \"" + pTexto + "\"");
        }
    }

    private static LocalTime lerHora(String pTexto, String pCampo) throws ErroRegraDeNegocio {
        try {
            return LocalTime.parse(pTexto.trim(), FORMATO_HORA_IA);
        } catch (RuntimeException ex) {
            throw new ErroRegraDeNegocio(pCampo + " inválido \"" + pTexto + "\"");
        }
    }

    private static String limparCelula(String pTexto) {
        if (pTexto == null) {
            return "";
        }
        return pTexto.replace("|", "/").replace("\n", " ").trim();
    }

    // ---------------------------------------------------------------- proposta
    /**
     * Proposta lida da resposta da IA, já validada.
     */
    public static class PropostaDisponibilidades implements Serializable {

        private String resumo;
        private final List<AlteracaoDisponibilidade> alteracoes = new ArrayList<>();

        public String getResumo() {
            return resumo;
        }

        public void setResumo(String resumo) {
            this.resumo = resumo;
        }

        public List<AlteracaoDisponibilidade> getAlteracoes() {
            return alteracoes;
        }

        public boolean isSemAlteracoes() {
            return alteracoes.isEmpty();
        }
    }

    /**
     * Uma mudança da proposta. Os getters de descrição servem à tela que mostra
     * a proposta antes de aplicar.
     */
    public static class AlteracaoDisponibilidade implements Serializable {

        private String operacao;
        private DisponibilidadeAtdmtPublico disponibilidade;
        private LocalDate diaInicial;
        private LocalDate diaFinal;
        private LocalTime horarioInicio;
        private LocalTime horarioFim;
        private String diasDaSemana;
        private final List<TipoAgendamentoAtdmPublico> tiposReserva = new ArrayList<>();
        private String motivo;

        public String getOperacao() {
            return operacao;
        }

        public void setOperacao(String operacao) {
            this.operacao = operacao;
        }

        public String getOperacaoLabel() {
            switch (operacao) {
                case OPERACAO_CRIAR:
                    return "Nova";
                case OPERACAO_ALTERAR:
                    return "Alterar";
                default:
                    return "Encerrar";
            }
        }

        public boolean isEncerrar() {
            return OPERACAO_ENCERRAR.equals(operacao);
        }

        public DisponibilidadeAtdmtPublico getDisponibilidade() {
            return disponibilidade;
        }

        public void setDisponibilidade(DisponibilidadeAtdmtPublico disponibilidade) {
            this.disponibilidade = disponibilidade;
        }

        public LocalDate getDiaInicial() {
            return diaInicial;
        }

        public void setDiaInicial(LocalDate diaInicial) {
            this.diaInicial = diaInicial;
        }

        public LocalDate getDiaFinal() {
            return diaFinal;
        }

        public void setDiaFinal(LocalDate diaFinal) {
            this.diaFinal = diaFinal;
        }

        public LocalTime getHorarioInicio() {
            return horarioInicio;
        }

        public void setHorarioInicio(LocalTime horarioInicio) {
            this.horarioInicio = horarioInicio;
        }

        public LocalTime getHorarioFim() {
            return horarioFim;
        }

        public void setHorarioFim(LocalTime horarioFim) {
            this.horarioFim = horarioFim;
        }

        public String getDiasDaSemana() {
            return diasDaSemana;
        }

        public void setDiasDaSemana(String diasDaSemana) {
            this.diasDaSemana = diasDaSemana;
        }

        public List<TipoAgendamentoAtdmPublico> getTiposReserva() {
            return tiposReserva;
        }

        public String getMotivo() {
            return motivo;
        }

        public void setMotivo(String motivo) {
            this.motivo = motivo;
        }

        public String getDescricaoPeriodo() {
            if (isEncerrar()) {
                return "de " + formatarData(toLocalDate(disponibilidade.getDiaInicial())) + " a " + formatarData(toLocalDate(disponibilidade.getDiaFinal()));
            }
            return "de " + formatarData(diaInicial) + " a " + formatarData(diaFinal);
        }

        public String getDescricaoHorario() {
            if (isEncerrar()) {
                return formatarHora(disponibilidade.getHorarioInicio()) + " às " + formatarHora(disponibilidade.getHorarioFim());
            }
            return horarioInicio.format(FORMATO_HORA_IA) + " às " + horarioFim.format(FORMATO_HORA_IA);
        }

        public String getDescricaoDias() {
            return descreverDias(isEncerrar() ? disponibilidade.getDiasDaSemana() : diasDaSemana);
        }

        public String getDescricaoTipos() {
            List<TipoAgendamentoAtdmPublico> tipos = isEncerrar() ? disponibilidade.getTiposAgendamentosPublicos() : tiposReserva;
            if (tipos == null || tipos.isEmpty()) {
                return "";
            }
            List<String> nomes = new ArrayList<>();
            for (TipoAgendamentoAtdmPublico tipo : tipos) {
                nomes.add(tipo.getNome());
            }
            return String.join(", ", nomes);
        }
    }

}
