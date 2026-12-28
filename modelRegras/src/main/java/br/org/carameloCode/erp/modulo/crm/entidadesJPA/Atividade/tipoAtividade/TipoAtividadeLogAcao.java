/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.carameloCode.erp.modulo.crm.entidadesJPA.Atividade.tipoAtividade;

import br.org.carameloCode.erp.modulo.crm.api.ERPCrm;
import com.super_bits.modulos.SBAcessosModel.model.acoes.AcaoDoSistema;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoCampo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoObjetoSB;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoPreparacaoObjeto;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.FabTipoAtributoObjeto;
import javax.persistence.Entity;
import org.coletivojava.fw.api.tratamentoErros.ErroPreparandoObjeto;

/**
 *
 * @author salvio
 */
@Entity
@InfoObjetoSB(tags = {"Tipo atividade Log de Evento "}, plural = "Tipos de ações de log de evento ", icone = "fa fa-paint-brush", modulo = ERPCrm.NOME_MODULO_ERP)
public class TipoAtividadeLogAcao extends TipoAtividadeCRM {

    @InfoCampo(tipo = FabTipoAtributoObjeto.TEXTO_SIMPLES, label = "Nome único da ação")
    private String nomeUnicoAcao;

    @Override
    @InfoPreparacaoObjeto(classesPrConstructorPrincipal = {AcaoDoSistema.class})
    public void prepararNovoObjeto(Object... parametros) throws ErroPreparandoObjeto {
        super.prepararNovoObjeto(parametros);
        AcaoDoSistema acao = getParametroInicialEnviado(AcaoDoSistema.class, parametros);
        nomeUnicoAcao = acao.getNomeUnico();
        setNome(acao.getNome());
        setNomeInicioAtivida(acao.getNome());
        setNomeFimAtividade(acao.getNome());
        setIconeAcao(acao.getIcone());

    }

    public String getNomeUnicoAcao() {
        return nomeUnicoAcao;
    }

    public void setNomeUnicoAcao(String nomeUnicoAcao) {
        this.nomeUnicoAcao = nomeUnicoAcao;
    }

}
