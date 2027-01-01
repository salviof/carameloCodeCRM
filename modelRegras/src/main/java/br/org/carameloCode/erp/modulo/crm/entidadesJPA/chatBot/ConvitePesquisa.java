/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot;

import br.org.carameloCode.erp.modulo.crm.api.ERPCrm;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.Atividade.AtividadeCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.Pessoa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.contatoProspecto.ContatoProspecto;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.wtzpModeloMKT.TipoMensagemMktWhatsApp;
import com.super_bits.modulosSB.Persistencia.registro.persistidos.EntidadeORMNormal;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoCampo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoCampoValorLogico;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoCampoVerdadeiroOuFalso;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoObjetoSB;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoPreparacaoObjeto;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.FabTipoAtributoObjeto;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoStatus;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoTemStatus;
import java.util.Date;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import org.coletivojava.fw.api.tratamentoErros.ErroPreparandoObjeto;

/**
 *
 * @author salvio
 */
@InfoObjetoSB(tags = {"Chat Bot "}, plural = "ChatBots", modulo = ERPCrm.NOME_MODULO_ERP)
@Entity
public class ConvitePesquisa extends EntidadeORMNormal implements ComoTemStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @InfoCampo(tipo = FabTipoAtributoObjeto.ID)
    private Long id;

    @InfoCampo(tipo = FabTipoAtributoObjeto.NOME)
    private String nome;

    @InfoCampo(tipo = FabTipoAtributoObjeto.URL)
    @InfoCampoValorLogico(nomeCalculo = "link")
    private String link;

    @InfoCampo(tipo = FabTipoAtributoObjeto.URL)
    @InfoCampoValorLogico(nomeCalculo = "Link publicação")
    private String linkPublicacao;

    /**
     * Dono do convite: existe um único convite por pessoa e tipo de pesquisa
     * (ver ServicoConvitePesquisa).
     */
    @ManyToOne(targetEntity = Pessoa.class, fetch = FetchType.LAZY)
    @InfoCampo(tipo = FabTipoAtributoObjeto.OBJETO_DE_UMA_LISTA)
    private Pessoa pessoa;

    /**
     * Contato que recebeu a última emissão do convite: o da mensagem de
     * WhatsApp ou, quando veio de uma atividade, o contato principal. Os links
     * são gerados para ele (ver ServicoConvitePesquisa).
     */
    @ManyToOne(targetEntity = ContatoProspecto.class, fetch = FetchType.LAZY)
    @InfoCampo(tipo = FabTipoAtributoObjeto.OBJETO_DE_UMA_LISTA)
    private ContatoProspecto contatoAtendidoResponsavel;

    /**
     * Última atividade que emitiu o convite. Nulo quando ele só foi emitido por
     * mensagem de WhatsApp: use getPessoa() para chegar ao cliente.
     */
    @ManyToOne(targetEntity = AtividadeCRM.class, optional = true, fetch = FetchType.LAZY)
    @InfoCampo(tipo = FabTipoAtributoObjeto.OBJETO_DE_UMA_LISTA)
    private AtividadeCRM atividade;

    @ManyToOne(targetEntity = TipoPesquisaChatBot.class)
    @InfoCampo(tipo = FabTipoAtributoObjeto.OBJETO_DE_UMA_LISTA)
    private TipoPesquisaChatBot tipo;

    @InfoCampo(tipo = FabTipoAtributoObjeto.TEXTO_SIMPLES)
    private String codigoSessao;

    @InfoCampo(tipo = FabTipoAtributoObjeto.TEXTO_SIMPLES)
    @InfoCampoValorLogico(nomeCalculo = "Codigo de acesso")
    private String codigoAcesso;

    @InfoCampo(tipo = FabTipoAtributoObjeto.REG_USUARIO_INSERCAO)
    @Temporal(TemporalType.TIMESTAMP)
    private Date dataHoraAcesso;

    @InfoCampo(tipo = FabTipoAtributoObjeto.REG_USUARIO_ALTERACAO)
    @Temporal(TemporalType.TIMESTAMP)
    private Date dataHoraAlteracao;

    @InfoCampo(tipo = FabTipoAtributoObjeto.OBJETO_DE_UMA_LISTA)
    @ManyToOne(targetEntity = StatusChatBot.class, optional = false)
    private StatusChatBot statusPrincipal;

    @InfoCampo(tipo = FabTipoAtributoObjeto.VERDADEIRO_FALSO)
    @InfoCampoVerdadeiroOuFalso()
    private boolean pesquisaRealizada;

    /**
     * Aceita, em qualquer ordem: AtividadeCRM, TipoMensagemMktWhatsApp,
     * TipoPesquisaChatBot, Pessoa e ContatoProspecto. A atividade já define
     * tipo e pessoa; quando enviados, o tipo de pesquisa e a pessoa prevalecem.
     */
    @Override
    @InfoPreparacaoObjeto(classesPrConstructorPrincipal = AtividadeCRM.class)
    public void prepararNovoObjeto(Object... parametros) throws ErroPreparandoObjeto {
        if (isTemParametroDesteTipo(AtividadeCRM.class, parametros)) {
            setAtividade(getParametroInicialEnviado(AtividadeCRM.class, parametros));
            tipo = getAtividade().getTipoAtividade().getTipoChatBot();
            pessoa = getAtividade().getProspectoEmpresa();
        }
        if (isTemParametroDesteTipo(TipoMensagemMktWhatsApp.class, parametros)) {
            TipoMensagemMktWhatsApp tp = getParametroInicialEnviado(TipoMensagemMktWhatsApp.class, parametros);
            tipo = tp.getTipoPesquisa();
        }
        if (isTemParametroDesteTipo(TipoPesquisaChatBot.class, parametros)) {
            tipo = getParametroInicialEnviado(TipoPesquisaChatBot.class, parametros);
        }
        if (isTemParametroDesteTipo(Pessoa.class, parametros)) {
            pessoa = getParametroInicialEnviado(Pessoa.class, parametros);
        }
        if (isTemParametroDesteTipo(ContatoProspecto.class, parametros)) {
            contatoAtendidoResponsavel = getParametroInicialEnviado(ContatoProspecto.class, parametros);
        }
        if (tipo != null) {
            nome = tipo.getNome();
        }

        statusPrincipal = (StatusChatBot) FabStatusChatBot.ENVIADO.getRegistro();
        dataHoraAlteracao = new Date();

    }

    @Override
    public ComoStatus getStatusPrincipal() {

        return statusPrincipal;
    }

    public void setStatusPrincipal(StatusChatBot statusPrincipal) {
        this.statusPrincipal = statusPrincipal;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public Pessoa getPessoa() {
        return pessoa;
    }

    public void setPessoa(Pessoa pessoa) {
        this.pessoa = pessoa;
    }

    public AtividadeCRM getAtividade() {
        return atividade;
    }

    public void setAtividade(AtividadeCRM atividade) {
        this.atividade = atividade;
    }

    public Date getDataHoraAcesso() {
        return dataHoraAcesso;
    }

    public void setDataHoraAcesso(Date dataHoraAcesso) {
        this.dataHoraAcesso = dataHoraAcesso;
    }

    public Date getDataHoraAlteracao() {
        return dataHoraAlteracao;
    }

    public void setDataHoraAlteracao(Date dataHoraAlteracao) {
        this.dataHoraAlteracao = dataHoraAlteracao;
    }

    public String getCodigoSessao() {
        return codigoSessao;
    }

    public void setCodigoSessao(String codigoSessao) {
        this.codigoSessao = codigoSessao;
    }

    public String getCodigoAcesso() {
        return codigoAcesso;
    }

    public void setCodigoAcesso(String codigoAcesso) {
        this.codigoAcesso = codigoAcesso;
    }

    public TipoPesquisaChatBot getTipo() {
        return tipo;
    }

    public void setTipo(TipoPesquisaChatBot tipo) {
        this.tipo = tipo;
    }

    public String getLinkPublicacao() {
        return linkPublicacao;
    }

    public void setLinkPublicacao(String linkPublicacao) {
        this.linkPublicacao = linkPublicacao;
    }

    public ContatoProspecto getContatoAtendidoResponsavel() {
        return contatoAtendidoResponsavel;
    }

    public void setContatoAtendidoResponsavel(ContatoProspecto contatoAtendidoResponsavel) {
        this.contatoAtendidoResponsavel = contatoAtendidoResponsavel;
    }

    public boolean isPesquisaRealizada() {
        return pesquisaRealizada;
    }

    public void setPesquisaRealizada(boolean pesquisaRealizada) {
        this.pesquisaRealizada = pesquisaRealizada;
    }

}
