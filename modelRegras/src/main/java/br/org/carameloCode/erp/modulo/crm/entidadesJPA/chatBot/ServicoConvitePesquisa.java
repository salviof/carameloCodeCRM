/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot;

import br.org.carameloCode.erp.modulo.crm.api.model.convitepesquisa.CPConvitePesquisa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.Atividade.AtividadeCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.Pessoa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.wtzpModeloMKT.MensagemMktWhatsapp;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.wtzpModeloMKT.TipoMensagemMktWhatsApp;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.Persistencia.dao.consultaDinamica.ConsultaDinamicaDeEntidade;
import com.super_bits.modulosSB.SBCore.modulos.TratamentoDeErros.ErroRegraDeNegocio;
import java.util.List;
import java.util.Objects;
import javax.persistence.EntityManager;
import org.coletivojava.fw.api.tratamentoErros.ErroPreparandoObjeto;

/**
 * Emissão dos convites de pesquisa: cada pessoa tem um único convite por tipo
 * de pesquisa, seja ele emitido por atividade ou por mensagem de WhatsApp.
 *
 * Os métodos criam o convite quando não existe e devolvem a instância
 * gerenciada pelo EntityManager enviado, que deve estar com a transação aberta:
 * as alterações são gravadas no commit de quem chamou.
 *
 * @author salvio
 */
public class ServicoConvitePesquisa {

    private static ConvitePesquisa getConvite(TipoPesquisaChatBot pTipoPesquisa, Pessoa pPessoa, AtividadeCRM pAtividade, EntityManager pEm) throws ErroRegraDeNegocio {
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
            return existente;
        }

        ConvitePesquisa novoConvite = new ConvitePesquisa();
        try {
            if (pAtividade == null || pAtividade.getId() == null) {
                novoConvite.prepararNovoObjeto(tipo, pessoa);
            } else {
                AtividadeCRM atividade = UtilSBPersistencia.loadEntidade(pAtividade, pEm);
                novoConvite.prepararNovoObjeto(tipo, pessoa, atividade);
            }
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
     * mensagem. A atividade do convite só muda se a mensagem partiu de uma.
     */
    public static ConvitePesquisa getConvite(MensagemMktWhatsapp pMensagem, EntityManager pEm) throws ErroRegraDeNegocio {
        TipoMensagemMktWhatsApp tipoMensagem = UtilSBPersistencia.loadEntidade(pMensagem.getTipo(), pEm);
        Pessoa pessoa = pMensagem.getPessoa();
        if (pessoa == null && pMensagem.getContato() != null) {
            pessoa = pMensagem.getContato().getProspecto();
        }
        ConvitePesquisa convite = getConvite(tipoMensagem.getTipoPesquisa(), pessoa, pMensagem.getAtividade(), pEm);
        atualizarLinks(convite);
        return convite;
    }

    /**
     * Convite da pessoa da atividade, para a pesquisa definida no tipo da
     * atividade. O convite existente é reaproveitado e passa a apontar para
     * esta atividade.
     */
    public static ConvitePesquisa getConvite(AtividadeCRM pAtividade, EntityManager pEm) throws ErroRegraDeNegocio {
        ConvitePesquisa convite = getConvite(pAtividade.getTipoAtividade().getTipoChatBot(), pAtividade.getProspectoEmpresa(), pAtividade, pEm);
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

    /**
     * Os links dependem do id do convite, por isso são calculados depois de
     * gravar. O link de acesso é sempre refeito, pois o token expira.
     */
    private static void atualizarLinks(ConvitePesquisa pConvite) {
        pConvite.getCPinst(CPConvitePesquisa.link).getValor();
        pConvite.getCPinst(CPConvitePesquisa.codigoacesso).getValor();
        pConvite.getCPinst(CPConvitePesquisa.linkpublicacao).getValor();
    }

}
