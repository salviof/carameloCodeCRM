package br.org.carameloCode.erp.crm.paginas.crmAgenda;

import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.disponibilidade.DisponibilidadeAtdmtPublico;
import br.org.carameloCode.erp.modulo.agenda.entidadesJPA.tipoAgendamentoPublico.TipoAgendamentoAtdmPublico;
import br.org.carameloCode.erp.modulo.crm.api.dominio.acoes.crmIA.UtilIADisponibilidades;
import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Visão geral das disponibilidades de uma pessoa, organizada pela semana: para
 * cada dia, as janelas de horário que valem nele, com os tipos de reserva e a
 * validade. Usada pelo componente crmAgenda/visaoGeralDisponibilidades.
 *
 * Uma disponibilidade vale em vários dias da semana, então ela aparece em cada
 * dia marcado. É a forma mais fácil de ver a agenda inteira de uma vez.
 *
 * @author salvio
 */
public class VisaoGeralDisponibilidades implements Serializable {

    private static final Locale PT_BR = new Locale("pt", "BR");

    private final List<DiaDaSemana> dias = new ArrayList<>();
    private final int quantidade;

    /**
     * @param pDisponibilidades disponibilidades a mostrar, normalmente as que
     * ainda valem (UtilIADisponibilidades.getDisponibilidadesVigentes)
     */
    public VisaoGeralDisponibilidades(List<DisponibilidadeAtdmtPublico> pDisponibilidades) {
        List<DisponibilidadeAtdmtPublico> disponibilidades = pDisponibilidades == null ? new ArrayList<>() : new ArrayList<>(pDisponibilidades);
        quantidade = disponibilidades.size();
        disponibilidades.sort(Comparator.comparing(
                (DisponibilidadeAtdmtPublico d) -> UtilIADisponibilidades.toLocalTime(d.getHorarioInicio()),
                Comparator.nullsLast(Comparator.naturalOrder())));
        for (int indice = 0; indice < 7; indice++) {
            DiaDaSemana dia = new DiaDaSemana(DayOfWeek.of(indice + 1).getDisplayName(TextStyle.SHORT, PT_BR));
            for (DisponibilidadeAtdmtPublico disponibilidade : disponibilidades) {
                String diasDaSemana = disponibilidade.getDiasDaSemana();
                if (diasDaSemana != null && diasDaSemana.length() == 7 && diasDaSemana.charAt(indice) == '1') {
                    dia.getJanelas().add(new Janela(disponibilidade));
                }
            }
            dias.add(dia);
        }
    }

    public List<DiaDaSemana> getDias() {
        return dias;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public String getDescricaoQuantidade() {
        return quantidade == 1 ? "1 disponibilidade valendo" : quantidade + " disponibilidades valendo";
    }

    public boolean isVazia() {
        return quantidade == 0;
    }

    public static class DiaDaSemana implements Serializable {

        private final String nome;
        private final List<Janela> janelas = new ArrayList<>();

        public DiaDaSemana(String pNome) {
            nome = pNome;
        }

        public String getNome() {
            return nome;
        }

        public List<Janela> getJanelas() {
            return janelas;
        }

        public boolean isSemAtendimento() {
            return janelas.isEmpty();
        }
    }

    public static class Janela implements Serializable {

        private final Long idDisponibilidade;
        private final String horario;
        private final String tipos;
        private final String validade;

        public Janela(DisponibilidadeAtdmtPublico pDisponibilidade) {
            idDisponibilidade = pDisponibilidade.getId();
            horario = UtilIADisponibilidades.formatarHora(pDisponibilidade.getHorarioInicio())
                    + " às " + UtilIADisponibilidades.formatarHora(pDisponibilidade.getHorarioFim());
            List<String> nomes = new ArrayList<>();
            if (pDisponibilidade.getTiposAgendamentosPublicos() != null) {
                for (TipoAgendamentoAtdmPublico tipo : pDisponibilidade.getTiposAgendamentosPublicos()) {
                    nomes.add(tipo.getNome());
                }
            }
            tipos = nomes.isEmpty() ? "Sem tipo de reserva" : String.join(", ", nomes);
            LocalDate inicio = UtilIADisponibilidades.toLocalDate(pDisponibilidade.getDiaInicial());
            LocalDate fim = UtilIADisponibilidades.toLocalDate(pDisponibilidade.getDiaFinal());
            if (inicio != null && inicio.isAfter(UtilIADisponibilidades.getHoje())) {
                validade = "de " + UtilIADisponibilidades.formatarData(inicio) + " a " + UtilIADisponibilidades.formatarData(fim);
            } else {
                validade = "até " + UtilIADisponibilidades.formatarData(fim);
            }
        }

        public Long getIdDisponibilidade() {
            return idDisponibilidade;
        }

        public String getHorario() {
            return horario;
        }

        public String getTipos() {
            return tipos;
        }

        public String getValidade() {
            return validade;
        }
    }

}
