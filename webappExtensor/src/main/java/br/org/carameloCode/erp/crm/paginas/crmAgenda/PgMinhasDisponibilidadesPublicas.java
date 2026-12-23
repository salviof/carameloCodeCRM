/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package br.org.carameloCode.erp.crm.paginas.crmAgenda;

import br.org.carameloCode.erp.modulo.crm.api.model.disponibilidadeatdmtpublico.CPDisponibilidadeAtdmtPublico;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.Persistencia.dao.consultaDinamica.ConsultaDinamicaDeEntidade;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios.MB_paginaCadastroEntidades;
import com.super_bits.modulosSB.webPaginas.JSFManagedBeans.formularios.reflexao.anotacoes.InfoPagina;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.faces.view.ViewScoped;
import javax.inject.Named;

import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.disponibilidades.FabAcaoAgendaMentoPublico;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.disponibilidade.DisponibilidadeAtdmtPublico;
import br.org.carameloCode.erp.modulo.agenda.regradeNegocio.disponibilidades.InfoAcaoAgendamentoPublico;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.TIPO_PARTE_URL;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.acoes.ComoAcaoDoSistema;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.permissoes.ItfAcaoFormularioEntidade;
import com.super_bits.modulosSB.webPaginas.controller.servletes.urls.parametrosURL.InfoParametroURL;
import com.super_bits.modulosSB.webPaginas.controller.servletes.urls.parametrosURL.ParametroURL;

/**
 *
 * @author sfurbino
 */
@InfoAcaoAgendamentoPublico(acao = FabAcaoAgendaMentoPublico.MINHA_DISPONIBILIDADE_MB_GESTAO)
@Named
@ViewScoped
@InfoPagina(nomeCurto = "Minhas disponibilidades", tags = {"minhadisp"})
public class PgMinhasDisponibilidadesPublicas extends MB_paginaCadastroEntidades<DisponibilidadeAtdmtPublico> {

    @InfoParametroURL(nome = "prDispo", tipoParametro = TIPO_PARTE_URL.ENTIDADE, obrigatorio = false, representaEntidadePrincipalMB = true, tipoEntidade = DisponibilidadeAtdmtPublico.class)
    private ParametroURL prDisponibilidade;

    @Override
    protected void autoexecEntidadeNova() {
        setEntidadeSelecionada(new DisponibilidadeAtdmtPublico());
        getEntidadeSelecionada().setUsuarioResponsavel(UtilSBPersistencia.loadEntidade(SBCore.getUsuarioLogado(), getEMPagina()));
        getEntidadeSelecionada().setAtendentesDisponiveis(new ArrayList<>());
        getEntidadeSelecionada().getAtendentesDisponiveis().add(UtilSBPersistencia.loadEntidade(SBCore.getUsuarioLogado(), getEMPagina()));
    }

    public void editarEntidade() {
        setAcaoSelecionada(FabAcaoAgendaMentoPublico.MINHA_DISPONIBILIDADE_FRM_EDITAR.getRegistro());
        executarAcaoSelecionada();
    }

    @Override
    public List<ItfAcaoFormularioEntidade> getAcoesNovoRegistro() {
        return super.getAcoesNovoRegistro(); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
    }

    @Override
    public void executarAcaoSelecionada() {
        super.executarAcaoSelecionada(); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    protected void listarDados(boolean mostrarInativos) {

        FabAcaoAgendaMentoPublico acao = getEnumAcaoAtual();
        if (acao != null) {
            switch (acao) {
                case MINHA_DISPONIBILIDADE_FRM_LISTAR_MINAS_DISPONIBILIDADES_ATIVAS:
                    // diaFinal não tem hora: "maior que hoje" equivale a "a partir da meia-noite de amanhã"
                    Date inicioDeAmanha = Date.from(LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
                    ConsultaDinamicaDeEntidade consultaDisponibilidadesAtivas = new ConsultaDinamicaDeEntidade(DisponibilidadeAtdmtPublico.class, getEMPagina())
                            .addCondicaoManyToOneIgualA(CPDisponibilidadeAtdmtPublico.usuarioresponsavel, SBCore.getUsuarioLogado())
                            .addCondicaoDataHoraMaiorOuIgualA(CPDisponibilidadeAtdmtPublico.diafinal, inicioDeAmanha);
                    List<DisponibilidadeAtdmtPublico> disponibilidadesAtivas = consultaDisponibilidadesAtivas.gerarResultados();
                    setEntidadesListadas(disponibilidadesAtivas);
                    break;
                default:
                    ConsultaDinamicaDeEntidade consultaMinhasDisponibilidades = new ConsultaDinamicaDeEntidade(DisponibilidadeAtdmtPublico.class, getEMPagina()).addCondicaoManyToOneIgualA(CPDisponibilidadeAtdmtPublico.usuarioresponsavel, SBCore.getUsuarioLogado());
                    List<DisponibilidadeAtdmtPublico> disponibilidades = consultaMinhasDisponibilidades.gerarResultados();
                    setEntidadesListadas(disponibilidades);
            }
        }

    }

    @Override
    public void setAcaoSelecionada(ComoAcaoDoSistema acaoSelecionada) {
        super.setAcaoSelecionada(acaoSelecionada); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public void executarAcao(DisponibilidadeAtdmtPublico pEntidadeSelecionada) {
        super.executarAcao(pEntidadeSelecionada); //To change body of generated methods, choose Tools | Templates.
    }

}
