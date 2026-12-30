package br.org.carameloCode.erp.modulo.crm.entidadesJPA.chatBot;

import br.org.carameloCode.erp.modulo.crm.api.ERPCrm;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.dadosDinamicos.TipoDadoCRM;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucao.TipoExecucaoIA;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.persona.Persona;
import com.super_bits.modulosSB.Persistencia.registro.persistidos.EntidadeSimplesORM;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoCampo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoObjetoSB;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.FabTipoAtributoObjeto;
import java.util.List;
import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;

@Entity
@InfoObjetoSB(tags = "Formulario de Pesquisa", plural = "Formulario de Pesquisa", modulo = ERPCrm.NOME_MODULO_ERP)
public class TipoPesquisaChatBot extends EntidadeSimplesORM {

    @Id
    @InfoCampo(tipo = FabTipoAtributoObjeto.ID)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @InfoCampo(tipo = FabTipoAtributoObjeto.NOME)
    private String nome;

    @InfoCampo(tipo = FabTipoAtributoObjeto.URL)
    private String link;

    @ManyToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinTable(name = "tipoDado_tipoChat",
            joinColumns = @JoinColumn(name = "tipoChat_id"),
            inverseJoinColumns = @JoinColumn(name = "tipoDado_id"))
    @InfoCampo(tipo = FabTipoAtributoObjeto.LISTA_OBJETOS_PUBLICOS)
    private List<TipoDadoCRM> dadosExtras;

    @InfoCampo(tipo = FabTipoAtributoObjeto.OBJETO_DE_UMA_LISTA, label = "Persona coautora", descricao = "Persona usada pela IA para revisar o fluxo desta pesquisa no Typebot.")
    @ManyToOne(targetEntity = Persona.class)
    private Persona personaCoautoria;

    @InfoCampo(tipo = FabTipoAtributoObjeto.OBJETO_DE_UMA_LISTA, label = "Tipo de execução de IA", descricao = "Tipo de execução cadastrado no sistema, com a instrução e a saída (resumoAlteracoes e typebotJson) usadas na revisão do fluxo.")
    @ManyToOne(targetEntity = TipoExecucaoIA.class)
    private TipoExecucaoIA tipoExecucaoIA;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public List<TipoDadoCRM> getDadosExtras() {
        return dadosExtras;
    }

    public void setDadosExtras(List<TipoDadoCRM> dadosExtras) {
        this.dadosExtras = dadosExtras;
    }

    public Persona getPersonaCoautoria() {
        return personaCoautoria;
    }

    public void setPersonaCoautoria(Persona personaCoautoria) {
        this.personaCoautoria = personaCoautoria;
    }

    public TipoExecucaoIA getTipoExecucaoIA() {
        return tipoExecucaoIA;
    }

    public void setTipoExecucaoIA(TipoExecucaoIA tipoExecucaoIA) {
        this.tipoExecucaoIA = tipoExecucaoIA;
    }

}
