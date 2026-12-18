package br.org.carameloCode.erp.crm.paginas.servico;

import br.org.coletivoJava.fw.api.erp.chat.model.ComoChatSalaBean;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import java.io.Serializable;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import org.coletivojava.fw.api.tratamentoErros.FabErro;

/**
 * Carregamento de uma sala de chat (Matrix) fora da requisição.
 *
 * Criar a sala no servidor de chat pode demorar (criação da sala, convites,
 * usuários); a requisição da página só dispara o carregamento e segue. A tela
 * (componente matrix/salaDebate) mostra a espera e consulta por p:poll até a
 * sala ficar pronta ou falhar.
 *
 * A geração roda numa thread do pool, sem a sessão do usuário: o gerador não
 * pode depender de SBCore.getUsuarioLogado() nem do EntityManager da página.
 *
 * @author salvio
 */
public class CarregamentoSalaChat implements Serializable {

    /**
     * Prazo para desistir de um carregamento que não termina (o p:poll para
     * quando o estado deixa de ser CARREGANDO).
     */
    private static final long PRAZO_MAXIMO_MS = 3 * 60 * 1000;

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(4, new ThreadFactory() {
        private final AtomicInteger contador = new AtomicInteger();

        @Override
        public Thread newThread(Runnable pTarefa) {
            Thread thread = new Thread(pTarefa, "carregamentoSalaChat-" + contador.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        }
    });

    public enum EstadoCarregamento {
        CARREGANDO, PRONTA, FALHA
    }

    /**
     * Gerador da sala; lança exceção quando não consegue criar.
     */
    public interface GeradorSala {

        ComoChatSalaBean gerar() throws Throwable;
    }

    private final String chave;
    private final String descricao;
    private final long inicio;
    private volatile EstadoCarregamento estado = EstadoCarregamento.CARREGANDO;
    private volatile ComoChatSalaBean sala;
    private volatile String mensagemErro;
    private transient volatile Future<?> tarefa;

    /**
     * Inicia a geração da sala numa thread do pool.
     *
     * @param pChave identifica a sala pedida (ex.: "chamado:214"); o mesmo
     * pedido com a mesma chave reaproveita o carregamento
     * @param pDescricao usada nas mensagens de erro
     * @param pGerador gera a sala
     */
    public CarregamentoSalaChat(String pChave, String pDescricao, GeradorSala pGerador) {
        chave = pChave;
        descricao = pDescricao;
        inicio = System.currentTimeMillis();
        tarefa = EXECUTOR.submit(new Callable<Void>() {
            @Override
            public Void call() {
                executar(pGerador);
                return null;
            }
        });
    }

    private void executar(GeradorSala pGerador) {
        try {
            ComoChatSalaBean salaGerada = pGerador.gerar();
            if (estado != EstadoCarregamento.CARREGANDO) {
                return; // cancelado ou expirado enquanto gerava
            }
            if (salaGerada == null) {
                falhar("O serviço de chat não retornou a sala.");
            } else {
                sala = salaGerada;
                estado = EstadoCarregamento.PRONTA;
            }
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha criando sala de chat (" + descricao + "): " + t.getMessage(), t);
            falhar(t.getMessage());
        }
    }

    private void falhar(String pMensagem) {
        mensagemErro = pMensagem;
        estado = EstadoCarregamento.FALHA;
    }

    /**
     * Abandona o carregamento (a sala pedida mudou ou a tela pediu de novo).
     * Não interrompe a thread: a geração grava no banco e no servidor de chat,
     * e parar no meio deixaria a sala pela metade. O resultado é descartado.
     */
    public void cancelar() {
        if (estado == EstadoCarregamento.CARREGANDO) {
            falhar("Carregamento cancelado.");
        }
        Future<?> tarefaAtual = tarefa;
        if (tarefaAtual != null) {
            tarefaAtual.cancel(false);
        }
    }

    public EstadoCarregamento getEstado() {
        if (estado == EstadoCarregamento.CARREGANDO) {
            if (tarefa == null) {
                // a view foi serializada e restaurada: a thread se perdeu
                falhar("O carregamento da sala foi interrompido.");
            } else if (System.currentTimeMillis() - inicio > PRAZO_MAXIMO_MS) {
                cancelar();
                falhar("O serviço de chat demorou demais para criar a sala.");
            }
        }
        return estado;
    }

    public boolean isCarregando() {
        return getEstado() == EstadoCarregamento.CARREGANDO;
    }

    public boolean isPronta() {
        return getEstado() == EstadoCarregamento.PRONTA;
    }

    public boolean isFalhou() {
        return getEstado() == EstadoCarregamento.FALHA;
    }

    /**
     * @return a sala, ou null enquanto carrega ou se falhou
     */
    public ComoChatSalaBean getSala() {
        return isPronta() ? sala : null;
    }

    public String getMensagemErro() {
        return mensagemErro;
    }

    public String getChave() {
        return chave;
    }

}
