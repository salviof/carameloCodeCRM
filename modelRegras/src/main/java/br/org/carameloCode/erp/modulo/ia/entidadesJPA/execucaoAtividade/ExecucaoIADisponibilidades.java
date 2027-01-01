package br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucaoAtividade;

import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuario.UsuarioCRM;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.execucao.ExecucaoIA;
import br.org.carameloCode.erp.modulo.ia.entidadesJPA.persona.Persona;
import com.super_bits.modulosSB.Persistencia.dao.UtilSBPersistencia;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoCampo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoObjetoSB;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoPreparacaoObjeto;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.FabTipoAtributoObjeto;
import java.util.List;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityManager;
import javax.persistence.FetchType;
import javax.persistence.ManyToOne;
import org.coletivojava.fw.api.tratamentoErros.ErroPreparandoObjeto;

/**
 * Execução de IA que configura as disponibilidades de agenda de um atendente.
 *
 * Ainda não há conversa de ida e volta com a IA: o atendente responde às
 * perguntas prontas desta execução (cada uma é um campo, e vira uma coluna na
 * tabela única ExecucaoIA), a IA devolve uma proposta de mudanças (criar,
 * alterar ou encerrar disponibilidades) e o atendente decide se aplica. O
 * modo (ajustar ou do zero) e a resposta do que manter dizem à IA se as
 * respostas são a agenda inteira ou só um acréscimo.
 *
 * A execução é uma por atendente: a entidade alvo é o {@link UsuarioCRM}, não
 * uma disponibilidade, porque a IA olha o conjunto das disponibilidades dele.
 *
 * @author salvio
 */
@Entity
@InfoObjetoSB(plural = "Execuções de IA de disponibilidades", tags = "Execução de IA de disponibilidades", icone = "fa fa-calendar-check")
public class ExecucaoIADisponibilidades extends ExecucaoIA {

    /**
     * Tipo de persona (campo tipoPersona da Persona) usado para achar a
     * persona que configura agendas.
     */
    public static final String TIPO_PERSONA_AGENDA = "Agenda";

    /**
     * Ajusta o que já existe: as respostas dizem só o que entra ou muda, e o
     * resto fica como está.
     */
    public static final String MODO_AJUSTAR = "AJUSTAR";

    /**
     * Configura do zero: as respostas descrevem a agenda inteira, e as
     * disponibilidades atuais que não couberem nela deixam de valer.
     */
    public static final String MODO_DO_ZERO = "DO_ZERO";

    @ManyToOne(targetEntity = UsuarioCRM.class, fetch = FetchType.LAZY)
    @InfoCampo(tipo = FabTipoAtributoObjeto.OBJETO_DE_UMA_LISTA, label = "Atendente", somenteLeitura = true,
            descricao = "Atendente cujas disponibilidades de agenda são configuradas pela IA.")
    private UsuarioCRM usuarioAgenda;

    @Column(length = 20)
    @InfoCampo(tipo = FabTipoAtributoObjeto.TEXTO_SIMPLES, label = "Você quer ajustar o que já existe ou configurar do zero?",
            descricao = "AJUSTAR mantém o que já está cadastrado e muda só o que você contar; DO_ZERO troca a agenda inteira pelas suas respostas.")
    private String modoConfiguracao;

    @Column(length = 2000)
    @InfoCampo(tipo = FabTipoAtributoObjeto.DESCRITIVO, label = "O que você deseja manter do horário que já estava cadastrado?",
            descricao = "Exemplo: mantenha tudo e só acrescente as quintas à tarde; ou mantenha as primeiras consultorias de segunda.")
    private String respostaManter;

    @Column(length = 2000)
    @InfoCampo(tipo = FabTipoAtributoObjeto.DESCRITIVO, label = "Em quais dias e horários você vai atender?",
            descricao = "Exemplo: de segunda a sexta, das 8h às 12h e das 14h às 18h. Se você está ajustando, conte só o que entra ou muda.")
    private String respostaHorariosTrabalho;

    @Column(length = 2000)
    @InfoCampo(tipo = FabTipoAtributoObjeto.DESCRITIVO, label = "Você atende todos os tipos de reserva em qualquer um desses horários, ou quer separar algum?",
            descricao = "Exemplo: primeira consultoria só segunda e terça de manhã; reunião de briefing só quinta à tarde; o resto em qualquer horário.")
    private String respostaSeparacaoPorServico;

    @Column(length = 2000)
    @InfoCampo(tipo = FabTipoAtributoObjeto.DESCRITIVO, label = "Tem pausas ou dias sem atendimento?",
            descricao = "Exemplo: almoço das 12h às 13h; não atendo às sextas à tarde.")
    private String respostaPausas;

    @Column(length = 500)
    @InfoCampo(tipo = FabTipoAtributoObjeto.DESCRITIVO, label = "A partir de quando e até quando esses horários valem?",
            descricao = "Exemplo: a partir de amanhã até o fim de junho. Se não souber, deixe em branco e a IA usa os próximos 6 meses.")
    private String respostaPeriodo;

    @Column(length = 2000)
    @InfoCampo(tipo = FabTipoAtributoObjeto.DESCRITIVO, label = "Algo mais que a IA precisa saber?",
            descricao = "Exemplo: quero apagar as disponibilidades antigas de reunião remota.")
    private String respostaObservacoes;

    /**
     * Hash do diálogo cuja proposta já foi aplicada nas disponibilidades. Evita
     * aplicar a mesma proposta duas vezes (o que duplicaria as criações).
     */
    @Column(length = 64)
    @InfoCampo(tipo = FabTipoAtributoObjeto.TEXTO_SIMPLES, somenteLeitura = true, label = "Proposta aplicada")
    private String hashPropostaAplicada;

    @Override
    @InfoPreparacaoObjeto(classesPrConstructorPrincipal = UsuarioCRM.class)
    public void prepararNovoObjeto(Object... parametros) throws ErroPreparandoObjeto {
        super.prepararNovoObjeto(parametros);
        setUsuarioAgenda(getParametroInicialEnviado(UsuarioCRM.class, parametros));
        Persona persona = getPersonaAgenda();
        if (persona == null) {
            throw new ErroPreparandoObjeto(this, "Persona não foi definida: cadastre uma persona ativa com o tipo de persona \"" + TIPO_PERSONA_AGENDA + "\"");
        }
        setPersona(persona);
        setEntidadeAlvoNome(UsuarioCRM.class.getSimpleName());
        setEntidadeAlvoCodigo(getUsuarioAgenda().getId().toString());
    }

    /**
     * Primeira persona ativa cujo tipo de persona é "Agenda", sem diferenciar
     * maiúsculas.
     *
     * @return a persona de agenda, ou null se não houver
     */
    public static Persona getPersonaAgenda() {
        EntityManager em = UtilSBPersistencia.getNovoEM();
        try {
            List<Persona> personas = UtilSBPersistencia.getListaTodos(Persona.class, em);
            if (personas == null) {
                return null;
            }
            for (Persona persona : personas) {
                if (persona.isAtivo() && persona.getTipoPersona() != null
                        && TIPO_PERSONA_AGENDA.equalsIgnoreCase(persona.getTipoPersona().trim())) {
                    return persona;
                }
            }
            return null;
        } finally {
            UtilSBPersistencia.fecharEM(em);
        }
    }

    public UsuarioCRM getUsuarioAgenda() {
        return usuarioAgenda;
    }

    public void setUsuarioAgenda(UsuarioCRM usuarioAgenda) {
        this.usuarioAgenda = usuarioAgenda;
        if (usuarioAgenda != null && usuarioAgenda.getId() != null) {
            setEntidadeAlvoNome(UsuarioCRM.class.getSimpleName());
            setEntidadeAlvoCodigo(usuarioAgenda.getId().toString());
        }
    }

    public String getModoConfiguracao() {
        return modoConfiguracao;
    }

    public void setModoConfiguracao(String modoConfiguracao) {
        this.modoConfiguracao = modoConfiguracao;
    }

    public boolean isModoAjustar() {
        return MODO_AJUSTAR.equals(modoConfiguracao);
    }

    public String getRespostaManter() {
        return respostaManter;
    }

    public void setRespostaManter(String respostaManter) {
        this.respostaManter = respostaManter;
    }

    public String getRespostaHorariosTrabalho() {
        return respostaHorariosTrabalho;
    }

    public void setRespostaHorariosTrabalho(String respostaHorariosTrabalho) {
        this.respostaHorariosTrabalho = respostaHorariosTrabalho;
    }

    public String getRespostaSeparacaoPorServico() {
        return respostaSeparacaoPorServico;
    }

    public void setRespostaSeparacaoPorServico(String respostaSeparacaoPorServico) {
        this.respostaSeparacaoPorServico = respostaSeparacaoPorServico;
    }

    public String getRespostaPausas() {
        return respostaPausas;
    }

    public void setRespostaPausas(String respostaPausas) {
        this.respostaPausas = respostaPausas;
    }

    public String getRespostaPeriodo() {
        return respostaPeriodo;
    }

    public void setRespostaPeriodo(String respostaPeriodo) {
        this.respostaPeriodo = respostaPeriodo;
    }

    public String getRespostaObservacoes() {
        return respostaObservacoes;
    }

    public void setRespostaObservacoes(String respostaObservacoes) {
        this.respostaObservacoes = respostaObservacoes;
    }

    public String getHashPropostaAplicada() {
        return hashPropostaAplicada;
    }

    public void setHashPropostaAplicada(String hashPropostaAplicada) {
        this.hashPropostaAplicada = hashPropostaAplicada;
    }

}
