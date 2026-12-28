package br.org.carameloCode.erp.modulo.crm.api.model.tipoatividadelogacao;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;
import br.org.carameloCode.erp.modulo.crm.api.model.tipoatividadelogacao.ValoresLogicosTipoAtividadeLogAcao;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.Atividade.tipoAtividade.TipoAtividadeLogAcao;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoReferenciaEntidade;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@InfoReferenciaEntidade(tipoObjeto = TipoAtividadeLogAcao.class)
public @interface ValorLogicoTipoAtividadeLogAcao {

	ValoresLogicosTipoAtividadeLogAcao calculo();
}