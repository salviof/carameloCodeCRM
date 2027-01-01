/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmIA;

import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmMauticInt.ModuloCRMMauticSync;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.dadosDinamicos.TipoDadoIA;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.Atividade.AtividadeCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.mail.EmailCrm;
import javax.persistence.EntityManager;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.mail.envioEmail.envioEmail.EnvioEmail;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.modeloEmail.ModeloEmail;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucaoAtividade.ExecucaoIAAtividade;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucaoAtividade.ExecucaoIAModeloEmailAtividade;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucaoAtividade.ExecucaoIAModeloEmailMkt;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucaoAtividade.ExecucaoIAPesquisaTypebot;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucaoAtividade.ExecucaoIADisponibilidades;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.disponibilidade.DisponibilidadeAtdmtPublico;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuario.UsuarioCRM;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmIA.UtilIADisponibilidades.AlteracaoDisponibilidade;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmIA.UtilIADisponibilidades.PropostaDisponibilidades;
import com.super_bits.modulos.SBAcessosModel.model.UsuarioSB;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import java.util.ArrayList;
import java.util.List;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot.TipoPesquisaChatBot;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.formulario.TipoFormulario;
import br.org.coletivoJava.integracoes.restTypebot.api.FabApiRestTypebotBots;
import com.super_bits.modulosSB.Persistencia.dao.consultaDinamica.ConsultaDinamicaDeEntidade;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.WS.conexaoWebServiceClient.ItfRespostaWebServiceSimples;
import jakarta.json.Json;
import jakarta.json.JsonObjectBuilder;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucaoAtividade.FabTipoExecucaoIA;
import com.super_bits.modulos.SBAcessosModel.controller.resposta.RespostaComGestaoEMRegraDeNegocioPadrao;
import com.super_bits.modulosSB.Persistencia.dao.ControllerAbstratoSBPersistencia;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCJson;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.ItfRespostaAcaoDoSistema;
import com.super_bits.modulosSB.SBCore.modulos.TratamentoDeErros.ErroRegraDeNegocio;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.mail.templates.ModeloEmailMarketing;
import br.org.carameloCode.erp.modulo.ia.controller.ModuloExecucaoAcao;
import com.super_bits.modulosSB.Persistencia.dao.ErroEmBancoDeDados;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringValidador;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;

/**
 *
 * @author salvio
 */
public class ModuloCRM_IA extends ControllerAbstratoSBPersistencia {

    @InfoAcaoCRM_IA(acao = FabAcaoCRMIA.TIPO_DADO_IA_CTR_SALVAR_MERG)
    public static ItfRespostaAcaoDoSistema cadastrarNovaSenhaUsuario(TipoDadoIA pTipoDadoIA) {

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaResposta(TipoDadoIA.class), pTipoDadoIA) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                atualizarEntidade(pTipoDadoIA);
            }
        }.getResposta();
    }

    /**
     * Executa o diálogo e aplica no modelo de e-mail marketing o assunto e o
     * corpoHtml da última resposta estruturada da IA.
     */
    @InfoAcaoCRM_IA(acao = FabAcaoCRMIA.EXECUCAO_IA_CTR_ATUALIZAR_MODELO_DOCUMENTO)
    public static ItfRespostaAcaoDoSistema modeloDocumentoAtualizar(ExecucaoIAModeloEmailMkt pDialogo) {

        ItfRespostaAcaoDoSistema respostaConsultaIA = ModuloExecucaoAcao.executarDialogo(pDialogo);

        if (!respostaConsultaIA.isSucesso()) {
            return getNovaResposta(ExecucaoIAModeloEmailMkt.class).addErro(respostaConsultaIA.getMensagens().get(0).getMenssagem());
        }

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pDialogo), pDialogo) {
            @Override
            public void executarAcoesFinais() throws ErroEmBancoDeDados {
                super.executarAcoesFinais();

                if (isSucesso()) {
                    ModuloCRMMauticSync.enviarModeloEmailMktParaMautic(pDialogo.getModeloEmailMarketing());
                }
            }

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                ExecucaoIAModeloEmailMkt execucao = loadEntidade((ExecucaoIAModeloEmailMkt) respostaConsultaIA.getRetorno());
                execucao.setNovaMensagem(pDialogo.getNovaMensagem());
                if (execucao.getModeloEmailMarketing() == null) {
                    throw new ErroRegraDeNegocio("A execução não possui modelo de e-mail marketing");
                }
                JsonObject conteudo = getUltimaRespostaEstruturada(execucao.getDialogoJson());
                String novoTexto = conteudo.getString("corpoHtml", null);
                String novoAssunto = conteudo.getString("assunto", null);
                if (UtilCRCStringValidador.isNuloOuEmbranco(novoTexto)) {
                    throw new ErroRegraDeNegocio("A IA não retornou o conteúdo do e-mail");
                }
                ModeloEmailMarketing modelo = loadEntidade(execucao.getModeloEmailMarketing());
                modelo.setTextoModelo(novoTexto);
                if (!UtilCRCStringValidador.isNuloOuEmbranco(novoAssunto)) {
                    modelo.setAssunto(novoAssunto);
                }
                atualizarEntidade(modelo);
                //retorna a execução atualizada (diálogo com a resposta da IA e tokens)
                setRetorno(execucao);
            }
        }.getResposta();
    }

    @InfoAcaoCRM_IA(acao = FabAcaoCRMIA.EXECUCAO_IA_CTR_CRIAR_DIALOGO_MODELO_EMAIL_MARKETING)
    public static ItfRespostaAcaoDoSistema criarDialogoModeloEmailMarketing(ExecucaoIAModeloEmailMkt pDialogo) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pDialogo), pDialogo) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                if (pDialogo.getModeloEmailMarketing() == null) {

                    throw new ErroRegraDeNegocio("Informe o modelo de e-mail marketing");
                }
                pDialogo.setTipoExecucao(FabTipoExecucaoIA.EMAIL_MARKETING.getRegistro());
                if (pDialogo.getPersona() == null) {
                    pDialogo.setPersona(pDialogo.getModeloEmailMarketing().getPersonaCoautoria());
                }

                setRetorno(atualizarEntidade(pDialogo));
            }
        }.getResposta();
    }

    @InfoAcaoCRM_IA(acao = FabAcaoCRMIA.EXECUCAO_IA_CTR_CRIAR_DIALOGO_ATIVIDADE)
    public static ItfRespostaAcaoDoSistema criarDialogoAtividade(ExecucaoIAAtividade pDialogo) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pDialogo), pDialogo) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                if (pDialogo.getAtividade() == null) {
                    throw new ErroRegraDeNegocio("Informe a atividade");
                }
                pDialogo.setTipoExecucao(FabTipoExecucaoIA.EXECUCAO_ATIVIDADE.getRegistro());
                if (pDialogo.getPersona() == null && pDialogo.getAtividade().getTipoAtividade() != null) {
                    pDialogo.setPersona(pDialogo.getAtividade().getTipoAtividade().getPersona());
                }

                setRetorno(atualizarEntidade(pDialogo));
            }
        }.getResposta();
    }

    /**
     * Executa o diálogo e aplica no e-mail vinculado à atividade o assunto e o
     * corpoHtml da última resposta estruturada da IA.
     */
    @InfoAcaoCRM_IA(acao = FabAcaoCRMIA.EXECUCAO_IA_CTR_ATUALIZAR_EMAIL_ATIVIDADE)
    public static ItfRespostaAcaoDoSistema emailAtividadeAtualizar(ExecucaoIAAtividade pDialogo) {
        String statusEmail = null;
        EntityManager em = UtilSBPersistencia.getEMPadraoNovo();
        try {
            AtividadeCRM atividadeAtual = UtilSBPersistencia.loadEntidade(pDialogo.getAtividade(), em);
            if (atividadeAtual != null && atividadeAtual.getEmailVinculado() instanceof EnvioEmail) {
                statusEmail = UtilCRMIA.getStatusEmailAtual((EnvioEmail) atividadeAtual.getEmailVinculado());
            }
        } finally {
            UtilSBPersistencia.fecharEM(em);
        }
        //o status vai no rodapé do diálogo, e não na novaMensagem, para não repetir no histórico a cada pedido
        pDialogo.setComentarioRodaPeDialogo(statusEmail == null ? null : "O status atual deste email é: " + statusEmail);
        ItfRespostaAcaoDoSistema respostaConsultaIA = ModuloExecucaoAcao.executarDialogo(pDialogo);

        if (!respostaConsultaIA.isSucesso()) {
            return getNovaResposta(ExecucaoIAAtividade.class).addErro(respostaConsultaIA.getMensagens().get(0).getMenssagem());
        }

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pDialogo), pDialogo) {

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                ExecucaoIAAtividade execucao = loadEntidade((ExecucaoIAAtividade) respostaConsultaIA.getRetorno());
                if (execucao.getAtividade() == null) {
                    throw new ErroRegraDeNegocio("A execução não possui atividade");
                }
                JsonObject conteudo = getUltimaRespostaEstruturada(execucao.getDialogoJson());
                String novoTexto = conteudo.getString("corpoHtml", null);
                String novoAssunto = conteudo.getString("assunto", null);
                if (UtilCRCStringValidador.isNuloOuEmbranco(novoTexto)) {
                    throw new ErroRegraDeNegocio("A IA não retornou o conteúdo do e-mail");
                }
                AtividadeCRM atividade = loadEntidade(execucao.getAtividade());
                EmailCrm email = atividade.getEmailVinculado();
                if (email == null) {
                    throw new ErroRegraDeNegocio("A atividade não possui e-mail vinculado");
                }
                email.setTexto(novoTexto);
                if (!UtilCRCStringValidador.isNuloOuEmbranco(novoAssunto)) {
                    email.setAssunto(novoAssunto);
                }
                atualizarEntidade(email);
                //retorna a execução atualizada (diálogo com a resposta da IA e tokens)
                execucao.setNovaMensagem(null);
                setRetorno(execucao);
            }
        }.getResposta();
    }

    @InfoAcaoCRM_IA(acao = FabAcaoCRMIA.EXECUCAO_IA_CTR_CRIAR_DIALOGO_MODELO_EMAIL)
    public static ItfRespostaAcaoDoSistema criarDialogoModeloEmail(ExecucaoIAModeloEmailAtividade pDialogo) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pDialogo), pDialogo) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                if (pDialogo.getModeloEmail() == null) {
                    throw new ErroRegraDeNegocio("Informe o modelo de e-mail");
                }
                pDialogo.setTipoExecucao(FabTipoExecucaoIA.EMAIL_TRANSACIONAL.getRegistro());
                if (pDialogo.getPersona() == null) {
                    pDialogo.setPersona(pDialogo.getModeloEmail().getPersonaCoautoria());
                }

                setRetorno(atualizarEntidade(pDialogo));
            }
        }.getResposta();
    }

    /**
     * Executa o diálogo e aplica o assunto e o corpoHtml da última resposta
     * estruturada da IA no modelo de e-mail em edição, sem gravar no banco: o
     * modelo alterado é o recebido em
     * {@link ExecucaoIAModeloEmailAtividade#getEntidadeVinculada()} (a
     * instância da página) e o usuário confirma salvando o formulário.
     */
    @InfoAcaoCRM_IA(acao = FabAcaoCRMIA.EXECUCAO_IA_CTR_ATUALIZAR_MODELO_EMAIL_TRANSITORIO)
    public static ItfRespostaAcaoDoSistema modeloEmailTransitorioAtualizar(ExecucaoIAModeloEmailAtividade pDialogo) {

        ItfRespostaAcaoDoSistema respostaConsultaIA = ModuloExecucaoAcao.executarDialogo(pDialogo);

        if (!respostaConsultaIA.isSucesso()) {
            return getNovaResposta(ExecucaoIAModeloEmailAtividade.class).addErro(respostaConsultaIA.getMensagens().get(0).getMenssagem());
        }

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pDialogo), pDialogo) {

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                ExecucaoIAModeloEmailAtividade execucao = loadEntidade((ExecucaoIAModeloEmailAtividade) respostaConsultaIA.getRetorno());
                if (execucao.getModeloEmail() == null) {
                    throw new ErroRegraDeNegocio("A execução não possui modelo de e-mail");
                }
                if (!(pDialogo.getEntidadeVinculada() instanceof ModeloEmail)
                        || !execucao.getModeloEmail().getId().equals(pDialogo.getEntidadeVinculada().getId())) {
                    throw new ErroRegraDeNegocio("O modelo de e-mail em edição não foi informado");
                }
                JsonObject conteudo = getUltimaRespostaEstruturada(execucao.getDialogoJson());
                String novoTexto = conteudo.getString("corpoHtml", null);
                String novoAssunto = conteudo.getString("assunto", null);
                if (UtilCRCStringValidador.isNuloOuEmbranco(novoTexto)) {
                    throw new ErroRegraDeNegocio("A IA não retornou o conteúdo do e-mail");
                }
                //Transitório: altera somente a instância em edição, a gravação fica a cargo do formulário
                ModeloEmail modelo = (ModeloEmail) pDialogo.getEntidadeVinculada();
                modelo.setTextoModelo(novoTexto);
                if (!UtilCRCStringValidador.isNuloOuEmbranco(novoAssunto)) {
                    modelo.setAssunto(novoAssunto);
                }
                execucao.setEntidadeVinculada(modelo);
                //retorna a execução atualizada (diálogo com a resposta da IA e tokens)
                setRetorno(execucao);
            }
        }.getResposta();
    }

    @InfoAcaoCRM_IA(acao = FabAcaoCRMIA.EXECUCAO_IA_CTR_CRIAR_DIALOGO_PESQUISA_TYPEBOT)
    public static ItfRespostaAcaoDoSistema criarDialogoPesquisaTypebot(ExecucaoIAPesquisaTypebot pDialogo) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pDialogo), pDialogo) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                if (pDialogo.getTipoPesquisa() == null) {
                    throw new ErroRegraDeNegocio("Informe a pesquisa");
                }
                pDialogo.setTipoExecucao(FabTipoExecucaoIA.PESQUISA_TYPEBOT.getRegistro());
                if (pDialogo.getPersona() == null) {
                    pDialogo.setPersona(pDialogo.getTipoPesquisa().getPersonaCoautoria());
                }

                setRetorno(atualizarEntidade(pDialogo));
            }
        }.getResposta();
    }

    /**
     * Lê no Typebot o fluxo atual da pesquisa, executa o diálogo e grava e
     * publica no Typebot o fluxo revisado (typebotJson). Devolve a execução com
     * a resposta da IA.
     */
    @InfoAcaoCRM_IA(acao = FabAcaoCRMIA.EXECUCAO_IA_CTR_REVISAR_PESQUISA_TYPEBOT)
    public static ItfRespostaAcaoDoSistema pesquisaTypebotRevisar(ExecucaoIAPesquisaTypebot pDialogo) {
        JsonObject fluxoAtual;
        try {
            fluxoAtual = getFluxoAtualTypebot(pDialogo.getTipoPesquisa());
        } catch (ErroRegraDeNegocio ex) {
            return getNovaResposta(ExecucaoIAPesquisaTypebot.class).addErro(ex.getMessage());
        }
        //o fluxo vai no rodapé do diálogo, e não na novaMensagem, para não repetir no histórico a cada pedido
        pDialogo.setComentarioRodaPeDialogo("O fluxo atual desta pesquisa no Typebot é:\n" + fluxoAtual.toString());
        ItfRespostaAcaoDoSistema respostaConsultaIA = ModuloExecucaoAcao.executarDialogo(pDialogo);

        if (!respostaConsultaIA.isSucesso()) {
            return getNovaResposta(ExecucaoIAPesquisaTypebot.class).addErro(respostaConsultaIA.getMensagens().get(0).getMenssagem());
        }

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pDialogo), pDialogo) {

            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                ExecucaoIAPesquisaTypebot execucao = loadEntidade((ExecucaoIAPesquisaTypebot) respostaConsultaIA.getRetorno());
                if (execucao.getTipoPesquisa() == null) {
                    throw new ErroRegraDeNegocio("A execução não possui pesquisa");
                }
                JsonObject conteudo = getUltimaRespostaEstruturada(execucao.getDialogoJson());
                String novoFluxo = conteudo.getString("typebotJson", null);
                if (UtilCRCStringValidador.isNuloOuEmbranco(novoFluxo)) {
                    throw new ErroRegraDeNegocio("A IA não retornou o fluxo da pesquisa");
                }
                JsonObject fluxo;
                try {
                    fluxo = UtilCRCJson.getJsonObjectByTexto(novoFluxo);
                    fluxo.getJsonArray("groups").size();
                } catch (Throwable t) {
                    throw new ErroRegraDeNegocio("A IA retornou um fluxo inválido");
                }
                String codigoTypebot = getFormularioTypebot(execucao.getTipoPesquisa()).getCodigoTypebot();
                ItfRespostaWebServiceSimples respostaGravacao = FabApiRestTypebotBots.ATUALIZAR_TYPEBOT.getAcao(codigoTypebot, fluxo).getResposta();
                if (respostaGravacao == null || !respostaGravacao.isSucesso()) {
                    throw new ErroRegraDeNegocio("Falha gravando o fluxo revisado no Typebot");
                }
                ItfRespostaWebServiceSimples respostaPublicacao = FabApiRestTypebotBots.PUBLICAR_TYPEBOT.getAcao(codigoTypebot).getResposta();
                if (respostaPublicacao == null || !respostaPublicacao.isSucesso()) {
                    throw new ErroRegraDeNegocio("O fluxo foi gravado no Typebot, mas a publicação falhou");
                }
                //retorna a execução atualizada (diálogo com a resposta da IA e tokens)
                execucao.setNovaMensagem(null);
                setRetorno(execucao);
            }
        }.getResposta();
    }

    /**
     * Fluxo da pesquisa como está agora no Typebot, só com o que a IA precisa
     * para revisar (groups, edges, events e variables). O formulário é achado
     * pela URL pública, que é o link do tipo de pesquisa.
     */
    private static JsonObject getFluxoAtualTypebot(TipoPesquisaChatBot pTipoPesquisa) throws ErroRegraDeNegocio {
        TipoFormulario formulario = getFormularioTypebot(pTipoPesquisa);
        ItfRespostaWebServiceSimples resposta = FabApiRestTypebotBots.OBTER_TYPEBOT_BY_ID.getAcao(formulario.getCodigoTypebot()).getResposta();
        if (resposta == null || !resposta.isSucesso() || resposta.getRespostaComoObjetoJson() == null
                || resposta.getRespostaComoObjetoJson().getJsonObject("typebot") == null) {
            throw new ErroRegraDeNegocio("Falha lendo o fluxo da pesquisa no Typebot");
        }
        JsonObject typebot = resposta.getRespostaComoObjetoJson().getJsonObject("typebot");
        JsonObjectBuilder fluxo = Json.createObjectBuilder();
        for (String chave : new String[]{"groups", "edges", "events", "variables"}) {
            if (typebot.containsKey(chave)) {
                fluxo.add(chave, typebot.get(chave));
            }
        }
        return fluxo.build();
    }

    /**
     * Formulário do Typebot da pesquisa, achado pela URL pública, que é o link
     * do tipo de pesquisa.
     */
    private static TipoFormulario getFormularioTypebot(TipoPesquisaChatBot pTipoPesquisa) throws ErroRegraDeNegocio {
        if (pTipoPesquisa == null || UtilCRCStringValidador.isNuloOuEmbranco(pTipoPesquisa.getLink())) {
            throw new ErroRegraDeNegocio("A pesquisa não tem link do Typebot");
        }
        String link = pTipoPesquisa.getLink().trim().replaceAll("/+$", "");
        TipoFormulario formulario = null;
        EntityManager em = UtilSBPersistencia.getEMPadraoNovo();
        try {
            // a URL pública pode ter sido gravada com barra no final
            for (String url : new String[]{link, link + "/"}) {
                formulario = new ConsultaDinamicaDeEntidade(TipoFormulario.class, em)
                        .addcondicaoCampoIgualA("urlPublica", url)
                        .getPrimeiroRegistro();
                if (formulario != null) {
                    break;
                }
            }
        } finally {
            UtilSBPersistencia.fecharEM(em);
        }
        if (formulario == null || UtilCRCStringValidador.isNuloOuEmbranco(formulario.getCodigoTypebot())) {
            throw new ErroRegraDeNegocio("Nenhum formulário do Typebot com a URL pública " + link);
        }
        return formulario;
    }

    /**
     * Com structured output a IA devolve o JSON no texto do bloco "text" da
     * última mensagem do assistente
     */
    private static JsonObject getUltimaRespostaEstruturada(String pDialogoJson) throws ErroRegraDeNegocio {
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


    // ------------------------------------------------------------ disponibilidades da agenda
    /**
     * Cria a execução de IA de disponibilidades do atendente. O escopo geral
     * da agenda tem de estar pronto antes, porque as disponibilidades ficam
     * dentro dele.
     */
    @InfoAcaoCRM_IA(acao = FabAcaoCRMIA.EXECUCAO_IA_CTR_CRIAR_DIALOGO_DISPONIBILIDADES)
    public static ItfRespostaAcaoDoSistema criarDialogoDisponibilidades(ExecucaoIADisponibilidades pDialogo) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pDialogo), pDialogo) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                UsuarioCRM usuario = getAtendenteDaExecucao(pDialogo, getEMResposta());
                UtilIADisponibilidades.validarEscopoGeral(usuario);
                pDialogo.setTipoExecucao(FabTipoExecucaoIA.CONFIGURAR_DISPONIBILIDADES.getRegistro());
                if (pDialogo.getPersona() == null) {
                    pDialogo.setPersona(ExecucaoIADisponibilidades.getPersonaAgenda());
                }
                if (pDialogo.getPersona() == null) {
                    throw new ErroRegraDeNegocio("Cadastre uma persona ativa com o tipo de persona \"" + ExecucaoIADisponibilidades.TIPO_PERSONA_AGENDA + "\"");
                }
                setRetorno(atualizarEntidade(pDialogo));
            }
        }.getResposta();
    }

    /**
     * Grava as respostas das perguntas prontas, manda para a IA as respostas
     * (na mensagem) e o escopo geral, os tipos de reserva e as disponibilidades
     * vigentes (no rodapé), e valida a proposta devolvida. Nada é alterado nas
     * disponibilidades: isso fica para a ação de aplicar, depois que o
     * atendente vê a proposta.
     */
    @InfoAcaoCRM_IA(acao = FabAcaoCRMIA.EXECUCAO_IA_CTR_PROPOR_DISPONIBILIDADES)
    public static ItfRespostaAcaoDoSistema disponibilidadesPropor(ExecucaoIADisponibilidades pDialogo) {
        ItfRespostaAcaoDoSistema respostaGravacao = new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pDialogo), pDialogo) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                if (pDialogo.getId() == null) {
                    throw new ErroRegraDeNegocio("Inicie primeiro a configuração da agenda com IA");
                }
                UsuarioCRM usuario = getAtendenteDaExecucao(pDialogo, getEMResposta());
                UtilIADisponibilidades.validarEscopoGeral(usuario);
                pDialogo.setModoConfiguracao(UtilIADisponibilidades.getModoEfetivo(pDialogo, usuario, getEMResposta()));
                String pendenciaRespostas = UtilIADisponibilidades.getPendenciaRespostas(pDialogo);
                if (pendenciaRespostas != null) {
                    throw new ErroRegraDeNegocio(pendenciaRespostas);
                }
                String rodape = UtilIADisponibilidades.gerarRodape(usuario, getEMResposta());
                ExecucaoIADisponibilidades execucao = atualizarEntidade(pDialogo);
                execucao.setNovaMensagem(UtilIADisponibilidades.gerarMensagem(execucao));
                //o estado atual vai no rodapé do diálogo, e não na novaMensagem, para não repetir no histórico a cada pedido
                execucao.setComentarioRodaPeDialogo(rodape);
                setRetorno(execucao);
            }
        }.getResposta();
        if (!respostaGravacao.isSucesso()) {
            return respostaGravacao;
        }

        ItfRespostaAcaoDoSistema respostaConsultaIA = ModuloExecucaoAcao.executarDialogo((ExecucaoIADisponibilidades) respostaGravacao.getRetorno());
        if (!respostaConsultaIA.isSucesso()) {
            return getNovaResposta(ExecucaoIADisponibilidades.class).addErro(respostaConsultaIA.getMensagens().get(0).getMenssagem());
        }

        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pDialogo), pDialogo) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                ExecucaoIADisponibilidades execucao = loadEntidade((ExecucaoIADisponibilidades) respostaConsultaIA.getRetorno());
                UsuarioCRM usuario = getAtendenteDaExecucao(execucao, getEMResposta());
                //valida já aqui, para o atendente ver o problema antes de tentar aplicar
                UtilIADisponibilidades.lerProposta(execucao.getDialogoJson(), usuario, getEMResposta());
                execucao.setNovaMensagem(null);
                setRetorno(execucao);
            }
        }.getResposta();
    }

    /**
     * Aplica nas disponibilidades do atendente a proposta da última resposta
     * da IA: cria, altera ou encerra (o diaFinal passa a ser ontem; nada é
     * apagado). A proposta é validada de novo contra o estado atual, e a mesma
     * proposta não é aplicada duas vezes.
     */
    @InfoAcaoCRM_IA(acao = FabAcaoCRMIA.EXECUCAO_IA_CTR_APLICAR_DISPONIBILIDADES)
    public static ItfRespostaAcaoDoSistema disponibilidadesAplicar(ExecucaoIADisponibilidades pDialogo) {
        return new RespostaComGestaoEMRegraDeNegocioPadrao(getNovaRespostaAutorizaChecaNulo(pDialogo), pDialogo) {
            @Override
            public void regraDeNegocio() throws ErroRegraDeNegocio {
                ExecucaoIADisponibilidades execucao = loadEntidade(pDialogo);
                if (execucao == null) {
                    throw new ErroRegraDeNegocio("Execução não encontrada");
                }
                UsuarioCRM usuario = getAtendenteDaExecucao(execucao, getEMResposta());
                UtilIADisponibilidades.validarEscopoGeral(usuario);
                String hashDialogo = UtilIADisponibilidades.getHashDialogo(execucao.getDialogoJson());
                if (hashDialogo != null && hashDialogo.equals(execucao.getHashPropostaAplicada())) {
                    throw new ErroRegraDeNegocio("Esta proposta já foi aplicada. Gere uma nova proposta para mudar de novo.");
                }
                PropostaDisponibilidades proposta = UtilIADisponibilidades.lerProposta(execucao.getDialogoJson(), usuario, getEMResposta());
                if (proposta.isSemAlteracoes()) {
                    throw new ErroRegraDeNegocio("A proposta não tem mudanças para aplicar");
                }
                for (AlteracaoDisponibilidade alteracao : proposta.getAlteracoes()) {
                    switch (alteracao.getOperacao()) {
                        case UtilIADisponibilidades.OPERACAO_CRIAR:
                            DisponibilidadeAtdmtPublico nova = new DisponibilidadeAtdmtPublico();
                            nova.setUsuarioResponsavel(usuario);
                            List<UsuarioSB> atendentes = new ArrayList<>();
                            atendentes.add(usuario);
                            nova.setAtendentesDisponiveis(atendentes);
                            UtilIADisponibilidades.preencherDisponibilidade(nova, alteracao);
                            atualizarEntidade(nova);
                            break;
                        case UtilIADisponibilidades.OPERACAO_ALTERAR:
                            DisponibilidadeAtdmtPublico alterada = loadEntidade(alteracao.getDisponibilidade());
                            UtilIADisponibilidades.preencherDisponibilidade(alterada, alteracao);
                            atualizarEntidade(alterada);
                            break;
                        case UtilIADisponibilidades.OPERACAO_ENCERRAR:
                            DisponibilidadeAtdmtPublico encerrada = loadEntidade(alteracao.getDisponibilidade());
                            UtilIADisponibilidades.encerrarDisponibilidade(encerrada);
                            atualizarEntidade(encerrada);
                            break;
                        default:
                            throw new ErroRegraDeNegocio("Operação desconhecida " + alteracao.getOperacao());
                    }
                }
                execucao.setHashPropostaAplicada(hashDialogo);
                setRetorno(atualizarEntidade(execucao));
                addAviso(proposta.getAlteracoes().size() + " mudança(s) aplicada(s) nas suas disponibilidades");
            }
        }.getResposta();
    }

    /**
     * Atendente da execução, carregado no EntityManager da resposta. Só o
     * próprio atendente configura a agenda dele.
     */
    private static UsuarioCRM getAtendenteDaExecucao(ExecucaoIADisponibilidades pExecucao, EntityManager pEm) throws ErroRegraDeNegocio {
        if (pExecucao.getUsuarioAgenda() == null) {
            throw new ErroRegraDeNegocio("A execução não possui atendente");
        }
        UsuarioCRM usuario = UtilSBPersistencia.loadEntidade(pExecucao.getUsuarioAgenda(), pEm);
        if (usuario == null) {
            throw new ErroRegraDeNegocio("Atendente não encontrado");
        }
        if (SBCore.getUsuarioLogado() == null || SBCore.getUsuarioLogado().getId() == null
                || !SBCore.getUsuarioLogado().getId().equals(usuario.getId())) {
            throw new ErroRegraDeNegocio("Só o próprio atendente configura a agenda dele com IA");
        }
        return usuario;
    }

}
