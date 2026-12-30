/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmMauticInt;

import java.util.List;
import java.util.ArrayList;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringValidador;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.opcaoPersonalizada.OpcaoPersonalizada;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoEntidadeSimples;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.dadosDinamicos.DadoCRM;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.dadosDinamicos.TipoDadoCRM;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.TIPO_PRIMITIVO;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import jakarta.json.JsonObjectBuilder;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Tipos de campo personalizado do Mautic usados para os dados dinâmicos do CRM,
 * com a conversão do valor do DadoCRM para o formato aceito pela API.
 *
 * @author salvio
 */
public enum FabTypesMauticDadoDInamico {
    SELECT,
    NUMBER,
    BOOLEAN,
    DATE,
    TIME,
    DATETIME,
    EMAIL,
    URL,
    TEL,
    HTML,
    TEXTAREA,
    TEXT;

    /**
     * Valor do dado no formato aceito pela API do Mautic (String, Long, Double
     * ou Integer), ou null quando o dado está vazio
     */
    public Object getValor(DadoCRM pDado) {
        ItfCampoInstanciado campo = pDado.getCampoInstanciado();
        if (campo == null || campo.isVazio()) {
            return null;
        }
        switch (this) {
            case NUMBER:
                if (pDado.getTipoDadoCRM().getFabricaTipoAtributo().getTipoPrimitivo() == TIPO_PRIMITIVO.DECIMAL) {
                    return campo.getValorComoDouble();
                }
                return campo.getValorComoLong();
            case BOOLEAN:
                //o Mautic grava o boolean como 1 ou 0
                return campo.getValorComoBoolean() ? 1 : 0;
            case DATE:
                return formatarData(campo.getValorComoDate(), "yyyy-MM-dd");
            case TIME:
                return formatarData(campo.getValorComoDate(), "HH:mm");
            case DATETIME:
                return formatarData(campo.getValorComoDate(), "yyyy-MM-dd HH:mm:ss");
            case SELECT:
                return getNomeOpcaoSelecionada(pDado);
            case EMAIL:
            case URL:
            case HTML:
            case TEL:
            case TEXTAREA:
            case TEXT:
                String texto = campo.getValorTextoFormatado();
                return UtilCRCStringValidador.isNuloOuEmbranco(texto) ? null : texto;
            default:
                throw new AssertionError(this.name());
        }
    }

    /**
     * Adiciona o valor do dado ao JSON de atualização da empresa, indexado pelo
     * alias do campo; dado vazio não é enviado
     *
     * @return falso se o dado está vazio
     */
    public boolean adicionarValor(JsonObjectBuilder pJson, String pAlias, DadoCRM pDado) {
        Object valor = getValor(pDado);
        if (valor == null) {
            return false;
        } else if (valor instanceof Long) {
            pJson.add(pAlias, (Long) valor);
        } else if (valor instanceof Double) {
            pJson.add(pAlias, (Double) valor);
        } else if (valor instanceof Integer) {
            pJson.add(pAlias, (Integer) valor);
        } else {
            pJson.add(pAlias, valor.toString());
        }
        return true;
    }

    private static String formatarData(Date pData, String pFormato) {
        if (pData == null) {
            return null;
        }
        return new SimpleDateFormat(pFormato).format(pData);
    }

    /**
     * Nome do type na API do Mautic (o name() de enum é final no Java, por isso
     * o type é devolvido pelo toString())
     */
    @Override
    public String toString() {
        return name().toLowerCase();
    }

    public String getTypeNameJson() {
        return toString();
    }

    /**
     * O Mautic só exibe o valor igual ao value de uma das opções do campo, que
     * é o nome da opção (ver MauticSincCampoDinamico). O valor formatado não
     * serve: ele devolve a descrição da opção, quando preenchida
     */
    private static String getNomeOpcaoSelecionada(DadoCRM pDado) {
        Object selecionado = pDado.getCampoInstanciado().getValor();
        if (selecionado instanceof ComoEntidadeSimples) {
            Long id = ((ComoEntidadeSimples) selecionado).getId();
            for (OpcaoPersonalizada opcao : getOpcoesComNome(pDado.getTipoDadoCRM())) {
                if (opcao.getId() != null && opcao.getId().equals(id)) {
                    return opcao.getNome();
                }
            }
        } else if (selecionado != null) {
            // dado gravado como texto: nome, id ou descrição da opção
            String texto = selecionado.toString().trim();
            for (OpcaoPersonalizada opcao : getOpcoesComNome(pDado.getTipoDadoCRM())) {
                if (texto.equalsIgnoreCase(opcao.getNome().trim()) || texto.equals(String.valueOf(opcao.getId()))
                        || (opcao.getDescricao() != null && texto.equalsIgnoreCase(opcao.getDescricao().trim()))) {
                    return opcao.getNome();
                }
            }
        }
        throw new IllegalStateException("O valor [" + pDado.getValor() + "] não corresponde a nenhuma opção do dado");
    }

    /**
     * Opções do dado que podem ser enviadas ao Mautic, que exige um texto em
     * cada opção; as opções sem nome são ignoradas
     */
    public static List<OpcaoPersonalizada> getOpcoesComNome(TipoDadoCRM pTipoDado) {
        List<OpcaoPersonalizada> opcoes = new ArrayList<>();
        if (pTipoDado.getOpcoesPersonalizada() != null) {
            for (OpcaoPersonalizada opcao : pTipoDado.getOpcoesPersonalizada()) {
                if (!UtilCRCStringValidador.isNuloOuEmbranco(opcao.getNome())) {
                    opcoes.add(opcao);
                }
            }
        }
        return opcoes;
    }

    public static FabTypesMauticDadoDInamico getTypeByTipoDado(TipoDadoCRM pTipoDado) {
        if (!getOpcoesComNome(pTipoDado).isEmpty()) {
            return SELECT;
        }
        switch (pTipoDado.getFabricaTipoAtributo().getTipoPrimitivo()) {
            case INTEIRO:
            case NUMERO_LONGO:
            case DECIMAL:
                return NUMBER;
            case BOOLEAN:
                return BOOLEAN;
            case DATAS:
                switch (pTipoDado.getFabricaTipoAtributo()) {
                    case DATA:
                        return DATE;
                    case HORA:
                        return TIME;
                    default:
                        return DATETIME;
                }
            case LETRAS:
                switch (pTipoDado.getFabricaTipoAtributo()) {
                    case EMAIL:
                        return EMAIL;
                    case URL:
                    case SITE:
                        return URL;
                    case TELEFONE_CELULAR:
                    case TELEFONE_FIXO_INTERNACIONAL:
                    case TELEFONE_FIXO_NACIONAL:
                    case TELEFONE_GENERICO:
                        return TEL;
                    case HTML:
                    case HTML_TEMPLATE:
                        return HTML;
                    case DESCRITIVO:
                        return TEXTAREA;
                    default:
                        return TEXT;
                }
            case ENTIDADE:
                return TEXT;

            case OUTROS_OBJETOS:
                return TEXT;

            default:
                return TEXT;
        }
    }
}
