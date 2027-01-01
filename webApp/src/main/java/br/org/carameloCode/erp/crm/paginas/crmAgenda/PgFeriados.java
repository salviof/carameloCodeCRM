package br.org.carameloCode.erp.crm.paginas.crmAgenda;

import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.feriado.Feriado;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.feriado.FolgaPessoal;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.adminAgenda.FabAcaoAdminAgenda;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.adminAgenda.InfoAgendaAdmin;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios.MB_paginaCadastroEntidades;
import com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios.reflexao.anotacoes.InfoPagina;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import javax.inject.Named;

/**
 * Cadastro dos feriados gerais, para o administrador da agenda. As folgas
 * pessoais ficam na mesma tabela e não aparecem aqui: cada pessoa cuida das
 * suas no PgMinhasFolgas.
 *
 * @author salvio
 */
@InfoAgendaAdmin(acao = FabAcaoAdminAgenda.FERIADO_MB_GESTAO)
@Named
@ViewScoped
@InfoPagina(nomeCurto = "Feriados", tags = {"feriados"})
public class PgFeriados extends MB_paginaCadastroEntidades<Feriado> {

    @PostConstruct
    public void inicio() {
        if (getAcaoSelecionada() == null) {
            executaAcaoSelecionadaPorEnum(FabAcaoAdminAgenda.FERIADO_FRM_LISTAR);
        }
    }

    @Override
    protected void autoexecEntidadeNova() {
        Feriado novo = new Feriado();
        novo.setOrigem(Feriado.ORIGEM_MANUAL);
        setEntidadeSelecionada(novo);
    }

    @Override
    protected void listarDados(boolean mostrarInativos) {
        List<Feriado> gerais = new ArrayList<>();
        List<Feriado> todos = UtilSBPersistencia.getListaTodos(Feriado.class, getEMPagina());
        if (todos != null) {
            for (Feriado feriado : todos) {
                if (!(feriado instanceof FolgaPessoal)) {
                    gerais.add(feriado);
                }
            }
        }
        //mais recente primeiro
        gerais.sort(Comparator.comparing(Feriado::getDataInicial, Comparator.nullsLast(Comparator.reverseOrder())));
        setEntidadesListadas(gerais);
    }

}
