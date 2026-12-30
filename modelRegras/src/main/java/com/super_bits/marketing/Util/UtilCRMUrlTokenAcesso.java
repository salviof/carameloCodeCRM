package com.super_bits.marketing.Util;

import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmCliente.FabAcaoCRMCliente;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.contatoProspecto.ContatoProspecto;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuarioCliente.UsuarioCrmCliente;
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
     *
     * Sem token (falha ao gerar, já relatada pelo gerador) devolve nulo.
     */
    public static String getUrl(TokenAcessoDinamico pToken) {
        if (pToken == null) {
            return null;
        }
        String url = SBCore.getServicoVisualizacao().getEndrRemotoFormularioTokenAcesso(pToken);
        if (url == null || !url.startsWith("http") || !url.endsWith(".html")) {
            return pToken.getCodigo() + "-" + pToken.getId() + ".html";
        }
        return url.replace("https://crm.", "https://atendimento.");
    }

    /**
     * Link do painel (dashboard) do cliente. O painel exige login: devolve nulo
     * se o contato não tiver usuário vinculado.
     */
    public static String getUrlPainelCliente(ContatoProspecto pContato) {
        UsuarioCrmCliente usuario = (UsuarioCrmCliente) pContato.getCPinst("usuarioVinculado").getValor();
        if (usuario == null) {
            return null;
        }
        return getUrl((TokenAcessoDinamico) SBCore.getServicoPermissao().gerarTokenDinamico(FabAcaoCRMCliente.DASHBOARD_MB_GESTAO,
                pContato, usuario.getEmail()));
    }
}
