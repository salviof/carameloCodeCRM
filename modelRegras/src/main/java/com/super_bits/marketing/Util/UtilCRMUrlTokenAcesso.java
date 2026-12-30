package com.super_bits.marketing.Util;

import com.super_bits.modulos.SBAcessosModel.model.tokens.tokenLoginDinamico.TokenAcessoDinamico;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;

/**
 * Link de acesso por token usado nos dados dinâmicos (ValorLogicoDDToken*)
 */
public class UtilCRMUrlTokenAcesso {

    private UtilCRMUrlTokenAcesso() {
    }

    /**
     * URL completa de acesso, no domínio de atendimento ao cliente. O envio de
     * WhatsApp extrai dela só o parâmetro final (token.html), exigido pela url
     * dinâmica do template.
     *
     * Fora da aplicação web (ex.: testes do modelRegras) não existe url de
     * página, e é devolvido só o parâmetro final.
     */
    public static String getUrl(TokenAcessoDinamico pToken) {
        String url = SBCore.getServicoVisualizacao().getEndrRemotoFormularioTokenAcesso(pToken);
        if (url == null || !url.startsWith("http") || !url.endsWith(".html")) {
            return pToken.getCodigo() + "-" + pToken.getId() + ".html";
        }
        return url.replace("https://crm.", "https://atendimento.");
    }
}
