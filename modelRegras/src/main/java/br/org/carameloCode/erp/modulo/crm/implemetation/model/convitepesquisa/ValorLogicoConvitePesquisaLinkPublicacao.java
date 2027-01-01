package br.org.carameloCode.erp.modulo.crm.implemetation.model.convitepesquisa;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot.ConvitePesquisa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.dadosDinamicos.DadoCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.dadosDinamicos.FabDadoCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.dadosDinamicos.TipoDadoCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.Pessoa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.contatoProspecto.ContatoProspecto;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringUrl;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringValidador;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.calculos.ValorLogicoCalculoGenerico;
import br.org.carameloCode.erp.modulo.crm.api.model.convitepesquisa.ValorLogicoConvitePesquisa;
import br.org.carameloCode.erp.modulo.crm.api.model.convitepesquisa.ValoresLogicosConvitePesquisa;

@ValorLogicoConvitePesquisa(calculo = ValoresLogicosConvitePesquisa.LINKPUBLICACAO)
public class ValorLogicoConvitePesquisaLinkPublicacao
        extends
        ValorLogicoCalculoGenerico {

    private static final String PREFIXO_DADO_DINAMICO = "dados.";

    public ValorLogicoConvitePesquisaLinkPublicacao(ItfCampoInstanciado pCampo) {
        super(pCampo);
    }

    @Override
    public Object getValor(Object... pEntidade) {

        ConvitePesquisa convite = getConvitePesquisa();
        if (convite.getPessoa() != null && convite.getTipo() != null) {
            Pessoa pessoa = convite.getPessoa();
            ContatoProspecto contato = convite.getContatoAtendidoResponsavel();
            if (contato == null) {
                contato = (ContatoProspecto) pessoa.getCPinst("contatoPrincipal").getValor();
            }
            boolean contatoTemEmail = contato != null && !UtilCRCStringValidador.isNuloOuEmbranco(contato.getEmail());
            // link gravado antes do EMAIL: sem ele a resposta não acha o convite, então é refeito
            if (UtilCRCStringValidador.isNuloOuEmbranco(convite.getLinkPublicacao())
                    || (contatoTemEmail && !isTemParametroEmail(convite.getLinkPublicacao()))) {
                convite.setLinkPublicacao(gerarLink(convite, pessoa, contato));
            }
        }

        return getConvitePesquisa().getLinkPublicacao();
    }

    /**
     * @return true se o link já leva o parâmetro EMAIL
     */
    public static boolean isTemParametroEmail(String pLink) {
        return pLink != null && (pLink.contains("?EMAIL=") || pLink.contains("&EMAIL="));
    }

    private String gerarLink(ConvitePesquisa convite, Pessoa pessoa, ContatoProspecto contato) {
        StringBuilder link = new StringBuilder();
        link.append(convite.getTipo().getLink());
        link.append("?NOME=").append(codificar(contato == null ? null : contato.getNome()));
        link.append("&EMPRESA=").append(codificar(pessoa.getNome()));
        link.append("&SUCESSO=").append(codificar(pessoa.getUsuarioAtendimento() == null ? null : pessoa.getUsuarioAtendimento().getNome()));
        link.append("&REPRESENTANTE=").append(codificar(pessoa.getUsuarioResponsavel() == null ? null : pessoa.getUsuarioResponsavel().getNome()));
        // EMAIL identifica o contato na importação da resposta (e marca o convite como realizado)
        if (contato != null && !UtilCRCStringValidador.isNuloOuEmbranco(contato.getEmail())) {
            link.append("&EMAIL=").append(codificar(contato.getEmail()));
        }

        if (convite.getTipo().getDadosExtras() != null) {
            for (TipoDadoCRM tipoDado : convite.getTipo().getDadosExtras()) {
                // convite emitido só por WhatsApp não tem atividade
                DadoCRM dado = convite.getAtividade() == null
                        ? FabDadoCRM.getDadoNovoSeNaoExistir(pessoa, tipoDado)
                        : FabDadoCRM.getDadoNovoSeNaoExistir(convite.getAtividade(), tipoDado);
                // a variável no Typebot é dados. + nome exato do tipo de dado, como a importação espera
                link.append("&").append(codificar(PREFIXO_DADO_DINAMICO + dado.getTipoDadoCRM().getNome())).append("=");
                // sem valor vai vazio, e não o texto "Ñ Informado" do valor formatado
                if (!dado.getCampoInstanciado().isVazio()) {
                    link.append(codificar(dado.getCampoInstanciado().getValorTextoFormatado()));
                }
            }
        }
        return link.toString();
    }

    private String codificar(String pValor) {
        return pValor == null ? "" : UtilCRCStringUrl.gerarUrlCodificada(pValor);
    }

    public ConvitePesquisa getConvitePesquisa() {
        return (ConvitePesquisa) getCampoInst().getObjetoDoAtributo();
    }
}
