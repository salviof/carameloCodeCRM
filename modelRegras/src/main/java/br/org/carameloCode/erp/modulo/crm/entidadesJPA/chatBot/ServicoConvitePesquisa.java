/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot;

import br.org.carameloCode.erp.modulo.crm.api.model.contatoprospecto.CPContatoProspecto;
import br.org.carameloCode.erp.modulo.crm.api.model.convitepesquisa.CPConvitePesquisa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.Atividade.AtividadeCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.formulario.TipoFormulario;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.Pessoa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.contatoProspecto.ContatoProspecto;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.wtzpModeloMKT.MensagemMktWhatsapp;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.wtzpModeloMKT.TipoMensagemMktWhatsApp;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.Persistencia.dao.consultaDinamica.ConsultaDinamicaDeEntidade;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringTelefone;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringValidador;
import com.super_bits.modulosSB.SBCore.modulos.TratamentoDeErros.ErroRegraDeNegocio;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Map;
import javax.persistence.EntityManager;
import org.coletivojava.fw.api.tratamentoErros.ErroPreparandoObjeto;

/**
 * Emissão dos convites de pesquisa: cada pessoa tem um único convite por tipo
 * de pesquisa, seja ele emitido por atividade ou por mensagem de WhatsApp. A
 * cada emissão o convite passa a ser do contato que está sendo atendido.
 *
 * Os métodos criam o convite quando não existe e devolvem a instância
 * gerenciada pelo EntityManager enviado, que deve estar com a transação aberta:
 * as alterações são gravadas no commit de quem chamou.
 *
 * @author salvio
 */
public class ServicoConvitePesquisa {

    private static ConvitePesquisa getConvite(TipoPesquisaChatBot pTipoPesquisa, Pessoa pPessoa, AtividadeCRM pAtividade, ContatoProspecto pContato, EntityManager pEm) throws ErroRegraDeNegocio {
        if (pTipoPesquisa == null) {
            throw new ErroRegraDeNegocio("O tipo de pesquisa do convite não foi definido");
        }
        if (pPessoa == null) {
            throw new ErroRegraDeNegocio("A pessoa do convite de pesquisa não foi definida");
        }
        TipoPesquisaChatBot tipo = UtilSBPersistencia.loadEntidade(pTipoPesquisa, pEm);
        Pessoa pessoa = UtilSBPersistencia.loadEntidade(pPessoa, pEm);
        if (tipo == null || pessoa == null) {
            throw new ErroRegraDeNegocio("Falha carregando os dados do convite de pesquisa");
        }
        ContatoProspecto contato = pContato == null ? getContatoPrincipal(pessoa) : UtilSBPersistencia.loadEntidade(pContato, pEm);

        // convites anteriores à regra podem estar repetidos: vale o mais recente
        ConsultaDinamicaDeEntidade consulta = new ConsultaDinamicaDeEntidade(ConvitePesquisa.class, pEm);
        consulta.addCondicaoManyToOneIgualA("pessoa", pessoa);
        consulta.addCondicaoManyToOneIgualA(CPConvitePesquisa.tipo, tipo);
        List<ConvitePesquisa> convites = consulta.resultadoRegistros();
        ConvitePesquisa existente = null;
        for (ConvitePesquisa convite : convites) {
            if (existente == null || convite.getId() > existente.getId()) {
                existente = convite;
            }
        }
        if (existente != null) {
            vincularAtividade(existente, pAtividade, pEm);
            vincularContato(existente, contato);
            return existente;
        }

        ConvitePesquisa novoConvite = new ConvitePesquisa();
        List<Object> parametros = new ArrayList<>();
        parametros.add(tipo);
        parametros.add(pessoa);
        if (pAtividade != null && pAtividade.getId() != null) {
            parametros.add(UtilSBPersistencia.loadEntidade(pAtividade, pEm));
        }
        if (contato != null) {
            parametros.add(contato);
        }
        try {
            novoConvite.prepararNovoObjeto(parametros.toArray());
        } catch (ErroPreparandoObjeto ex) {
            throw new ErroRegraDeNegocio("Falha criando o convite de pesquisa");
        }

        novoConvite = UtilSBPersistencia.mergeRegistro(novoConvite, pEm);
        if (novoConvite == null || novoConvite.getId() == null) {
            throw new ErroRegraDeNegocio("Falha gravando o convite de pesquisa");
        }
        return novoConvite;
    }

    /**
     * Convite da pessoa da mensagem, para a pesquisa definida no tipo da
     * mensagem, em nome do contato que vai recebê-la. A atividade do convite só
     * muda se a mensagem partiu de uma.
     */
    public static ConvitePesquisa getConvite(MensagemMktWhatsapp pMensagem, EntityManager pEm) throws ErroRegraDeNegocio {
        ContatoProspecto contato = pMensagem.getContato();
        if (contato == null) {
            throw new ErroRegraDeNegocio("O contato da mensagem não foi definido");
        }
        // sem e-mail, gerarTokenDinamico reaproveita o token de qualquer contato do convite
        if (UtilCRCStringValidador.isNuloOuEmbranco(contato.getEmail())) {
            throw new ErroRegraDeNegocio("O contato " + contato.getNome() + " não tem e-mail, necessário para gerar o link de acesso à pesquisa");
        }
        TipoMensagemMktWhatsApp tipoMensagem = UtilSBPersistencia.loadEntidade(pMensagem.getTipo(), pEm);
        Pessoa pessoa = pMensagem.getPessoa();
        if (pessoa == null) {
            pessoa = contato.getProspecto();
        }
        ConvitePesquisa convite = getConvite(tipoMensagem.getTipoPesquisa(), pessoa, pMensagem.getAtividade(), contato, pEm);
        atualizarLinks(convite);
        return convite;
    }

    /**
     * Convite da pessoa da atividade, para a pesquisa definida no tipo da
     * atividade. O convite existente é reaproveitado e passa a apontar para
     * esta atividade e para o contato principal da pessoa.
     */
    public static ConvitePesquisa getConvite(AtividadeCRM pAtividade, EntityManager pEm) throws ErroRegraDeNegocio {
        ConvitePesquisa convite = getConvite(pAtividade.getTipoAtividade().getTipoChatBot(), pAtividade.getProspectoEmpresa(), pAtividade, null, pEm);
        atualizarLinks(convite);
        return convite;
    }

    private static void vincularAtividade(ConvitePesquisa pConvite, AtividadeCRM pAtividade, EntityManager pEm) {
        if (pAtividade == null || pAtividade.getId() == null) {
            return;
        }
        if (pConvite.getAtividade() != null && Objects.equals(pConvite.getAtividade().getId(), pAtividade.getId())) {
            return;
        }
        pConvite.setAtividade(UtilSBPersistencia.loadEntidade(pAtividade, pEm));
        // leva dados coletados na atividade: precisa ser montado de novo
        pConvite.setLinkPublicacao(null);
    }

    private static void vincularContato(ConvitePesquisa pConvite, ContatoProspecto pContato) {
        ContatoProspecto anterior = pConvite.getContatoAtendidoResponsavel();
        if (Objects.equals(anterior == null ? null : anterior.getId(), pContato == null ? null : pContato.getId())) {
            return;
        }
        pConvite.setContatoAtendidoResponsavel(pContato);
        // leva o nome do contato: precisa ser montado de novo
        pConvite.setLinkPublicacao(null);
    }

    /**
     * Nulo se a pessoa não tem contato gravado: o cálculo do contato principal
     * pode devolver um novo, ainda sem id, que não pode ser referenciado.
     */
    private static ContatoProspecto getContatoPrincipal(Pessoa pPessoa) {
        ContatoProspecto principal = (ContatoProspecto) pPessoa.getCPinst("contatoPrincipal").getValor();
        return principal == null || principal.getId() == null ? null : principal;
    }

    /**
     * Os links dependem do id do convite, por isso são calculados depois de
     * gravar. O link de acesso é sempre refeito, pois o token expira.
     */
    private static void atualizarLinks(ConvitePesquisa pConvite) {
        pConvite.getCPinst(CPConvitePesquisa.link).getValor();
        pConvite.getCPinst(CPConvitePesquisa.codigoacesso).getValor();
        pConvite.getCPinst(CPConvitePesquisa.linkpublicacao).getValor();
    }


    /**
     * Tipos de pesquisa cujo link é a URL pública do formulário. Com algum, as
     * respostas do formulário são de pesquisa (convite), e não de lead novo.
     *
     * @return lista vazia se o formulário não é de pesquisa
     */
    public static List<TipoPesquisaChatBot> getTiposPesquisaDoFormulario(TipoFormulario pFormulario, EntityManager pEm) {
        List<TipoPesquisaChatBot> tipos = new ArrayList<>();
        String urlFormulario = pFormulario == null ? null : normalizarLink(pFormulario.getUrlPublica());
        if (urlFormulario == null) {
            return tipos;
        }
        for (TipoPesquisaChatBot tipo : UtilSBPersistencia.getListaTodos(TipoPesquisaChatBot.class, pEm)) {
            if (urlFormulario.equals(normalizarLink(tipo.getLink()))) {
                tipos.add(tipo);
            }
        }
        return tipos;
    }

    /**
     * Convite de quem respondeu: o contato é achado pelo EMAIL (que vai no
     * link de publicação) ou, na falta dele, pelo TELEFONE. Vale o convite
     * mais recente da pessoa do contato entre os tipos de pesquisa enviados.
     *
     * @param pVariaveis variáveis da resposta do Typebot
     * @param pTipos tipos de pesquisa do formulário
     * @return o convite, ou null se o contato ou o convite não existem
     */
    public static ConvitePesquisa getConviteDaResposta(Map<String, String> pVariaveis, List<TipoPesquisaChatBot> pTipos, EntityManager pEm) {
        if (pVariaveis == null || pTipos == null || pTipos.isEmpty()) {
            return null;
        }
        ContatoProspecto contato = null;
        String email = pVariaveis.get("EMAIL");
        if (!UtilCRCStringValidador.isNuloOuEmbranco(email)) {
            // o e-mail é único no ContatoProspecto
            contato = new ConsultaDinamicaDeEntidade(ContatoProspecto.class, pEm)
                    .addcondicaoCampoIgualA(CPContatoProspecto.email, email.trim())
                    .getPrimeiroRegistro();
        }
        String telefone = pVariaveis.get("TELEFONE");
        if (contato == null && !UtilCRCStringValidador.isNuloOuEmbranco(telefone)) {
            contato = new ConsultaDinamicaDeEntidade(ContatoProspecto.class, pEm)
                    .addcondicaoCampoIgualA(CPContatoProspecto.celularformatointernacional, UtilCRCStringTelefone.gerarNumeroTelefoneInternacional(telefone))
                    .getPrimeiroRegistro();
        }
        if (contato == null || contato.getProspecto() == null) {
            return null;
        }
        ConvitePesquisa maisRecente = null;
        for (TipoPesquisaChatBot tipo : pTipos) {
            List<ConvitePesquisa> convites = new ConsultaDinamicaDeEntidade(ConvitePesquisa.class, pEm)
                    .addCondicaoManyToOneIgualA("pessoa", contato.getProspecto())
                    .addCondicaoManyToOneIgualA(CPConvitePesquisa.tipo, tipo)
                    .resultadoRegistros();
            for (ConvitePesquisa convite : convites) {
                if (maisRecente == null || convite.getId() > maisRecente.getId()) {
                    maisRecente = convite;
                }
            }
        }
        return maisRecente;
    }

    /**
     * Situação do convite depois de uma resposta: concluída (isCompleted do
     * Typebot) marca pesquisa realizada e Finalizado; incompleta passa de
     * Enviado para Acessado. Não volta um convite já finalizado.
     *
     * @return true se o convite mudou e precisa ser gravado
     */
    public static boolean atualizarSituacaoPelaResposta(ConvitePesquisa pConvite, boolean pRespostaConcluida) {
        if (pConvite == null) {
            return false;
        }
        Long idStatus = pConvite.getStatusPrincipal() == null ? null : ((StatusChatBot) pConvite.getStatusPrincipal()).getId();
        if (pRespostaConcluida) {
            StatusChatBot finalizado = (StatusChatBot) FabStatusChatBot.FINALIZADO.getRegistro();
            if (pConvite.isPesquisaRealizada() && finalizado.getId().equals(idStatus)) {
                return false;
            }
            pConvite.setPesquisaRealizada(true);
            pConvite.setStatusPrincipal(finalizado);
            return true;
        }
        StatusChatBot enviado = (StatusChatBot) FabStatusChatBot.ENVIADO.getRegistro();
        if (idStatus == null || enviado.getId().equals(idStatus)) {
            pConvite.setStatusPrincipal((StatusChatBot) FabStatusChatBot.ACESSADO.getRegistro());
            return true;
        }
        return false;
    }

    /**
     * Link sem parâmetros, barra final e diferença de maiúsculas, para comparar
     * o link do tipo de pesquisa com a URL pública do formulário.
     */
    private static String normalizarLink(String pLink) {
        if (UtilCRCStringValidador.isNuloOuEmbranco(pLink)) {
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
