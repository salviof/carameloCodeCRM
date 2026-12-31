package br.org.coletivoJava.fw.projetos.carameloCodeCRM.api.model.execucaoiapesquisatypebot;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;
import br.org.coletivoJava.fw.projetos.carameloCodeCRM.api.model.execucaoiapesquisatypebot.ValoresLogicosExecucaoIAPesquisaTypebot;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucaoAtividade.ExecucaoIAPesquisaTypebot;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoReferenciaEntidade;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@InfoReferenciaEntidade(tipoObjeto = ExecucaoIAPesquisaTypebot.class)
public @interface ValorLogicoExecucaoIAPesquisaTypebot {

	ValoresLogicosExecucaoIAPesquisaTypebot calculo();
}