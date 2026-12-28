/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.carameloCode.erp.modulo.crm.entidadesJPA.Atividade.tipoAtividade;

import br.org.carameloCode.erp.modulo.crm.api.model.tipoatividadelogacao.CPTipoAtividadeLogAcao;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.Persistencia.dao.consultaDinamica.ConsultaDinamicaDeEntidade;
import com.super_bits.modulosSB.SBCore.modulos.TratamentoDeErros.ErroRegraDeNegocio;
import com.super_bits.modulosSB.SBCore.modulos.fabrica.ComoFabricaAcoes;
import java.util.HashMap;
import java.util.Map;
import javax.persistence.EntityManager;
import org.coletivojava.fw.api.tratamentoErros.ErroPreparandoObjeto;

/**
 * Tipo de atividade usado para registrar a execução de uma ação do sistema. O
 * tipo é criado no banco no primeiro uso, por isso não depende dos registros
 * iniciais de cada CRM.
 *
 * @author salvio
 */
public class MapaTipoAtividadeAcaoDoSistema {

    private static final Map<ComoFabricaAcoes, TipoAtividadeLogAcao> MAPA = new HashMap<>();

    /**
     * @return O tipo de atividade da ação, desanexado: use loadEntidade antes de
     * vincular a outra entidade
     * @throws ErroRegraDeNegocio quando o tipo não existe e não pôde ser criado
     */
    public static synchronized TipoAtividadeCRM getTipoAtividade(ComoFabricaAcoes pAcao) throws ErroRegraDeNegocio {
        TipoAtividadeLogAcao tipo = MAPA.get(pAcao);
        if (tipo == null) {
            tipo = buscarNoBanco(pAcao);
            if (tipo == null) {
                tipo = criar(pAcao);
            }
            MAPA.put(pAcao, tipo);
        }
        return tipo;
    }

    private static TipoAtividadeLogAcao buscarNoBanco(ComoFabricaAcoes pAcao) {
        EntityManager em = UtilSBPersistencia.getEMPadraoNovo();
        try {
            ConsultaDinamicaDeEntidade consulta = new ConsultaDinamicaDeEntidade(TipoAtividadeLogAcao.class, em);
            consulta.addcondicaoCampoIgualA(CPTipoAtividadeLogAcao.nomeunicoacao, pAcao.getNomeUnico());
            return consulta.getPrimeiroRegistro();
        } finally {
            UtilSBPersistencia.fecharEM(em);
        }
    }

    private static TipoAtividadeLogAcao criar(ComoFabricaAcoes pAcao) throws ErroRegraDeNegocio {
        TipoAtividadeLogAcao novoTipo = new TipoAtividadeLogAcao();
        try {
            novoTipo.prepararNovoObjeto(pAcao.getRegistro());
        } catch (ErroPreparandoObjeto ex) {
            throw new ErroRegraDeNegocio("Falha criando o tipo de atividade da ação " + pAcao.getNomeUnico() + ": " + ex.getMessage());
        }
        TipoAtividadeLogAcao tipoSalvo = UtilSBPersistencia.mergeRegistro(novoTipo);
        if (tipoSalvo == null) {
            throw new ErroRegraDeNegocio("Falha salvando o tipo de atividade da ação " + pAcao.getNomeUnico());
        }
        return tipoSalvo;
    }

}
