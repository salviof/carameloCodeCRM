package br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucaoAtividade;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot.TipoPesquisaChatBot;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucao.ExecucaoIA;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoCampo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoObjetoSB;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoPreparacaoObjeto;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.FabTipoAtributoObjeto;
import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import org.coletivojava.fw.api.tratamentoErros.ErroPreparandoObjeto;

/**
 * Execução de IA que revisa o fluxo de uma pesquisa no Typebot. A cada
 * execução o fluxo atual é lido no Typebot, para valer também o que foi
 * alterado direto lá.
 *
 * @author salvio
 */
@Entity
@InfoObjetoSB(plural = "Execuções de IA de pesquisa Typebot", tags = "Execução de IA de pesquisa Typebot", icone = "fa fa-comments")
public class ExecucaoIAPesquisaTypebot extends ExecucaoIA {

    @ManyToOne(targetEntity = TipoPesquisaChatBot.class)
    @InfoCampo(tipo = FabTipoAtributoObjeto.OBJETO_DE_UMA_LISTA, descricao = "Pesquisa cujo fluxo no Typebot é revisado pela IA nesta execução.", label = "Pesquisa")
    private TipoPesquisaChatBot tipoPesquisa;

    @Override
    @InfoPreparacaoObjeto(classesPrConstructorPrincipal = TipoPesquisaChatBot.class)
    public void prepararNovoObjeto(Object... parametros) throws ErroPreparandoObjeto {
        super.prepararNovoObjeto(parametros);

        setTipoPesquisa(getParametroInicialEnviado(TipoPesquisaChatBot.class, parametros));
        if (getTipoPesquisa().getPersonaCoautoria() == null) {
            throw new ErroPreparandoObjeto(this, "Persona não foi definida");
        }
        setPersona(getTipoPesquisa().getPersonaCoautoria());
        setEntidadeAlvoNome(TipoPesquisaChatBot.class.getSimpleName());
        setEntidadeAlvoCodigo(getTipoPesquisa().getId().toString());

    }

    public TipoPesquisaChatBot getTipoPesquisa() {
        return tipoPesquisa;
    }

    public void setTipoPesquisa(TipoPesquisaChatBot tipoPesquisa) {
        this.tipoPesquisa = tipoPesquisa;
        if (tipoPesquisa != null) {
            setEntidadeAlvoNome(TipoPesquisaChatBot.class.getSimpleName());
            setEntidadeAlvoCodigo(tipoPesquisa.getId().toString());
        }
    }

}
