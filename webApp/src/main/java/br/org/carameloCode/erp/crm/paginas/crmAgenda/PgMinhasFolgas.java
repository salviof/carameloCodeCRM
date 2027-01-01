package br.org.carameloCode.erp.crm.paginas.crmAgenda;

import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.feriado.Feriado;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.feriado.FolgaPessoal;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.disponibilidades.FabAcaoAgendaMentoPublico;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.disponibilidades.InfoAcaoAgendamentoPublico;
import com.super_bits.modulos.SBAcessosModel.model.UsuarioSB;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.Persistencia.dao.consultaDinamica.ConsultaDinamicaDeEntidade;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios.MB_paginaCadastroEntidades;
import com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios.reflexao.anotacoes.InfoPagina;
import java.util.Comparator;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import org.coletivojava.fw.api.tratamentoErros.ErroPreparandoObjeto;
import org.coletivojava.fw.api.tratamentoErros.FabErro;

/**
 * Folgas pessoais do usuário logado. Não fica no menu: abre pelo botão da tela
 * Minhas disponibilidades. Lista só as folgas da própria pessoa, e a ação de
 * salvar recusa folga de outra pessoa.
 *
 * @author salvio
 */
@InfoAcaoAgendamentoPublico(acao = FabAcaoAgendaMentoPublico.MINHA_FOLGA_MB_GESTAO)
@Named
@ViewScoped
@InfoPagina(nomeCurto = "Minhas folgas", tags = {"minhasfolgas"})
public class PgMinhasFolgas extends MB_paginaCadastroEntidades<FolgaPessoal> {

    @PostConstruct
    public void inicio() {
        if (getAcaoSelecionada() == null) {
            executaAcaoSelecionadaPorEnum(FabAcaoAgendaMentoPublico.MINHA_FOLGA_FRM_LISTAR);
        }
    }

    @Override
    protected void autoexecEntidadeNova() {
        FolgaPessoal nova = new FolgaPessoal();
        try {
            nova.prepararNovoObjeto(UtilSBPersistencia.loadEntidade((UsuarioSB) SBCore.getUsuarioLogado(), getEMPagina()));
            setEntidadeSelecionada(nova);
        } catch (ErroPreparandoObjeto ex) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha criando nova folga pessoal", ex);
            setEntidadeSelecionada(null);
        }
    }

    @Override
    protected void listarDados(boolean mostrarInativos) {
        List<FolgaPessoal> folgas = new ConsultaDinamicaDeEntidade(FolgaPessoal.class, getEMPagina())
                .addCondicaoManyToOneIgualA("usuario", SBCore.getUsuarioLogado())
                .gerarResultados();
        //mais recente primeiro
        folgas.sort(Comparator.comparing(Feriado::getDataInicial, Comparator.nullsLast(Comparator.reverseOrder())));
        setEntidadesListadas(folgas);
    }

}
