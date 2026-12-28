/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.carameloCode.erp.modulo.crm.entidadesJPA.solicitacao;

import java.util.List;
import java.util.ArrayList;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.acoes.ComoAcaoDoSistema;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmAtendimento.FabAcaoCRMAtendimento;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.arquivos.arquivoAnexado.ArquivoAnexado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoCampo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoObjetoSB;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoPreparacaoObjeto;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.FabTipoAtributoObjeto;
import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import org.coletivojava.fw.api.tratamentoErros.ErroPreparandoObjeto;

/**
 *
 * @author salvio
 */
@InfoObjetoSB(tags = "Solicitação atualização de arquivo", plural = "SOlicitações de atualização de arquivos")
@Entity
public class SolicitArqAtualizacaoEqp extends Solicitacao {

    public SolicitArqAtualizacaoEqp() {
        setTipoSolicitacao(FabTipoSolicitacao.SOLICITACAO_ATUALIZAR_DOCUMENTO_EQUIPE.getRegistro());
    }

    @ManyToOne(targetEntity = ArquivoAnexado.class)
    @InfoCampo(tipo = FabTipoAtributoObjeto.ARQUIVO_DE_ENTIDADE)
    private ArquivoAnexado arquivo;

    @Override
    @InfoPreparacaoObjeto(classesPrConstructorPrincipal = ArquivoAnexado.class)
    public void prepararNovoObjeto(Object... parametros) throws ErroPreparandoObjeto {
        super.prepararNovoObjeto(parametros);
        setStatus(FabStatusSolicitacao.EQUIPE_DEVENDO_ARQUIVO_A_EQUIPE.getRegistro());
        setTipoSolicitacao(FabTipoSolicitacao.SOLICITACAO_ATUALIZAR_DOCUMENTO_EQUIPE.getRegistro());
        setArquivo(getParametroInicialEnviado(ArquivoAnexado.class, parametros));
        setPessoa(arquivo.getProspecto());
    }

    public ArquivoAnexado getArquivo() {
        return arquivo;
    }

    public void setArquivo(ArquivoAnexado arquivo) {
        this.arquivo = arquivo;
    }

    /**
     * O status é compartilhado com SolicitacaoArquivoEquipe, mas o pedido de
     * atualização tem o seu próprio controller de envio.
     */
    @Override
    public List<ComoAcaoDoSistema> getAcoesDoStatus() {
        List<ComoAcaoDoSistema> acoes = new ArrayList<>();
        for (ComoAcaoDoSistema acao : super.getAcoesDoStatus()) {
            if (FabAcaoCRMAtendimento.SOLICITACAO_CTR_SOLICIATAR_ARQUIVO_EQUIPE.equals(acao.getEnumAcaoDoSistema())) {
                acoes.add(FabAcaoCRMAtendimento.SOLICITACAO_CTR_SOLICIATAR_ARQ_ATUALIZACAO_EQUIPE.getRegistro());
            } else {
                acoes.add(acao);
            }
        }
        return acoes;
    }

}
