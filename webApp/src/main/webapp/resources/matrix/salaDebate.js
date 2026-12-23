/*
 * Sala de conversa Matrix (kiosk do Element em iframe) — tela de espera.
 *
 * O kiosk avisa a página pai, por postMessage, cada etapa até a sala ficar
 * pronta (protocolo em infraElementKiosk/README.md, seção 3). Enquanto não
 * chega "salaPronta", a tela de espera cobre o iframe com a frase fixa e uma
 * frase aleatória trocada a cada 5 segundos.
 *
 * Requisitos no link do iframe: modo=kiosk e incorporado=crm
 * (DefinicaoURLChat), e a origem do CRM em KIOSK_CND_ORIGENS_PAI do kiosk.
 *
 * Antes disso, enquanto o servidor ainda gera a sala, o bloco vem sem iframe
 * (só a espera, ou a falha) e o p:poll do componente o substitui quando a URL
 * da sala existir.
 *
 * Uso (feito pelo componente matrix/salaDebate): CarameloSalaMatrix.iniciar(idDoBloco)
 */
var CarameloSalaMatrix = window.CarameloSalaMatrix || (function () {
    "use strict";

    var FRASES = [
        "Passando um cafezinho ☕",
        "Ajustando a altura das cadeiras",
        "Passando um paninho na mesa",
        "Afofando as almofadas",
        "Abrindo a janela pra arejar",
        "Regando a plantinha do canto",
        "Endireitando o quadro torto da parede",
        "Escondendo a bagunça debaixo do tapete",
        "Trocando a lâmpada que piscava",
        "Ligando o ar-condicionado (no 23, pra ninguém brigar)"
    ];

    var CANAL = "kioskCND";
    var VERSAO_PROTOCOLO = 1;
    var TEMPO_FRASE = 5000;
    var TEMPO_TROCA_FRASE = 400;      // duração do fade (igual ao CSS)
    var INTERVALO_CONSULTA = 500;
    /* Sem nenhuma resposta do kiosk depois do load do iframe: a página aberta
       não é o kiosk (ex.: login no provedor de SSO, que precisa do usuário)
       ou o kiosk não está liberado para esta origem. Libera o iframe. */
    var PRAZO_SEM_RESPOSTA_APOS_LOAD = 8000;
    var PRAZO_SEM_RESPOSTA_INICIAL = 30000;

    var CLASSE_CARREGANDO = "SalaMatrix--carregando";
    var CLASSE_FALHA = "SalaMatrix--falha";

    var instancias = [];
    var ultimaFrase = -1;   // compartilhada: a troca do bloco (poll) não repete a frase
    var ouvindo = false;

    function noDocumento(inst) {
        return document.documentElement.contains(inst.raiz);
    }

    function encerrar(inst) {
        pararConsulta(inst);
        pararFrases(inst);
        if (inst.observadorTamanho) {
            inst.observadorTamanho.disconnect();
            inst.observadorTamanho = null;
        }
    }

    /* remove instâncias cujo bloco saiu da página (atualização ajax) */
    function limparInstancias() {
        instancias = instancias.filter(function (inst) {
            if (noDocumento(inst)) {
                return true;
            }
            encerrar(inst);
            return false;
        });
    }

    // ---------------------------------------------------------------- frases

    function sortearFrase(inst) {
        var indice;
        do {
            indice = Math.floor(Math.random() * FRASES.length);
        } while (FRASES.length > 1 && indice === ultimaFrase);
        ultimaFrase = indice;
        return FRASES[indice];
    }

    function trocarFrase(inst) {
        var el = inst.elFrase;
        if (!el) {
            return;
        }
        el.classList.add("SalaMatrix-espera-frase--saindo");
        clearTimeout(inst.timerFade);
        inst.timerFade = setTimeout(function () {
            el.textContent = sortearFrase(inst);
            el.classList.remove("SalaMatrix-espera-frase--saindo");
        }, TEMPO_TROCA_FRASE);
    }

    function iniciarFrases(inst) {
        if (inst.timerFrases) {
            return;
        }
        if (inst.elFrase) {
            inst.elFrase.textContent = sortearFrase(inst);
            inst.elFrase.classList.remove("SalaMatrix-espera-frase--saindo");
        }
        inst.timerFrases = setInterval(function () {
            if (!noDocumento(inst)) {
                return encerrar(inst);
            }
            trocarFrase(inst);
        }, TEMPO_FRASE);
    }

    function pararFrases(inst) {
        clearInterval(inst.timerFrases);
        clearTimeout(inst.timerFade);
        inst.timerFrases = null;
    }

    // ---------------------------------------------------- tamanho do iframe

    /* O iframe preenche o bloco por CSS (absolute + 100%), mas no WebView do
       Android (ex.: navegador interno do WhatsApp) a janela do documento do
       iframe fica com o tamanho que tinha ao ser criado: o bloco cresce, a
       caixa do iframe acompanha, e o Element continua desenhado só na faixa
       de cima (faixa branca embaixo). Com largura e altura explícitas em px,
       cada mudança vira um redimensionamento real do frame. */
    function ajustarTamanhoIframe(inst, forcar) {
        var iframe = inst.iframe;
        if (!iframe || !noDocumento(inst)) {
            return;
        }
        var largura = inst.raiz.clientWidth;
        var altura = inst.raiz.clientHeight;
        if (!largura || !altura) {
            return;   // bloco oculto (aba fechada, display:none): mede quando aparecer
        }
        if (!forcar && largura === inst.larguraIframe && altura === inst.alturaIframe) {
            return;
        }
        inst.larguraIframe = largura;
        inst.alturaIframe = altura;
        iframe.style.width = largura + "px";
        if (!forcar) {
            iframe.style.height = altura + "px";
            return;
        }
        /* mesmo tamanho não gera redimensionamento do frame: passa um quadro
           com 1px a menos (o navegador só repassa ao frame o tamanho que chega
           a ser desenhado) e volta à medida do bloco */
        iframe.style.height = Math.max(0, altura - 1) + "px";
        var quadro = window.requestAnimationFrame || function (f) {
            return setTimeout(f, 16);
        };
        quadro(function () {
            quadro(function () {
                if (inst.alturaIframe === altura) {
                    iframe.style.height = altura + "px";
                }
            });
        });
    }

    function acompanharTamanho(inst) {
        var ajustar = function () {
            ajustarTamanhoIframe(inst, false);
        };
        if (window.ResizeObserver) {
            inst.observadorTamanho = new ResizeObserver(function () {
                if (!noDocumento(inst)) {
                    inst.observadorTamanho.disconnect();
                    return;
                }
                ajustar();
            });
            inst.observadorTamanho.observe(inst.raiz);
        } else {
            window.addEventListener("resize", ajustar);
            window.addEventListener("orientationchange", ajustar);
        }
        ajustar();
    }

    // ---------------------------------------------------------------- estados

    function mostrarEspera(inst) {
        inst.raiz.classList.remove(CLASSE_FALHA);
        inst.raiz.classList.add(CLASSE_CARREGANDO);
        inst.raiz.setAttribute("aria-busy", "true");
        iniciarFrases(inst);
    }

    function liberarSala(inst) {
        inst.raiz.classList.remove(CLASSE_CARREGANDO, CLASSE_FALHA);
        inst.raiz.removeAttribute("aria-busy");
        pararFrases(inst);
        /* garante que o Element ocupe o bloco inteiro ao aparecer */
        ajustarTamanhoIframe(inst, true);
    }

    function mostrarFalha(inst) {
        inst.raiz.classList.add(CLASSE_CARREGANDO, CLASSE_FALHA);
        inst.raiz.removeAttribute("aria-busy");
        pararFrases(inst);
    }

    // ---------------------------------------------------- consulta ao kiosk

    function pararConsulta(inst) {
        clearInterval(inst.timerConsulta);
        inst.timerConsulta = null;
    }

    /* Pergunta o status a cada 500 ms até o kiosk responder (ele só responde
       depois de carregar). Sem resposta no prazo, libera o iframe. */
    function consultarAteResponder(inst, prazo) {
        pararConsulta(inst);
        inst.respondeu = false;
        var inicio = Date.now();
        var consultar = function () {
            if (!noDocumento(inst)) {
                return encerrar(inst);
            }
            if (inst.respondeu) {
                return pararConsulta(inst);
            }
            if (Date.now() - inicio > prazo) {
                pararConsulta(inst);
                if (window.console) {
                    console.warn("[salaMatrix] o kiosk não respondeu; liberando o iframe sem esperar a sala."
                            + " Confira modo=kiosk/incorporado no link e a origem do CRM em KIOSK_CND_ORIGENS_PAI.");
                }
                liberarSala(inst);
                return;
            }
            try {
                inst.iframe.contentWindow.postMessage({canal: CANAL, tipo: "consultarStatus"}, inst.origem);
            } catch (e) {
                /* iframe ainda sem janela */
            }
        };
        inst.timerConsulta = setInterval(consultar, INTERVALO_CONSULTA);
        consultar();
    }

    function aoMudarStatus(inst, status) {
        if (status.fase === "salaPronta") {
            liberarSala(inst);
        } else if (status.fase === "falha") {
            if (window.console) {
                console.warn("[salaMatrix] o kiosk não conseguiu abrir a sala", status.detalhe);
            }
            mostrarFalha(inst);
        } else {
            /* iniciando, login, redirecionandoSso, logado, entrandoNaSala:
               volta a cobrir o iframe (ex.: retorno do provedor de SSO) */
            mostrarEspera(inst);
        }
    }

    function aoReceberMensagem(evento) {
        var dados = evento.data;
        if (!dados || dados.canal !== CANAL || dados.tipo !== "status") {
            return;
        }
        limparInstancias();
        for (var i = 0; i < instancias.length; i++) {
            var inst = instancias[i];
            if (!inst.iframe || evento.source !== inst.iframe.contentWindow || evento.origin !== inst.origem) {
                continue;
            }
            if (dados.versaoProtocolo !== VERSAO_PROTOCOLO) {
                return;
            }
            inst.respondeu = true;
            pararConsulta(inst);
            var chave = dados.fase + "@" + dados.em;
            if (chave === inst.ultimoStatus) {
                return;   // resposta repetida a uma consulta
            }
            inst.ultimoStatus = chave;
            aoMudarStatus(inst, dados);
            return;
        }
    }

    // ------------------------------------------------------------- iniciar

    function iniciar(idBloco) {
        var raiz = document.getElementById(idBloco);
        if (!raiz || raiz.salaMatrix) {
            return;
        }
        limparInstancias();

        var iframe = raiz.querySelector(".SalaMatrix-iframe");
        var inst = {
            raiz: raiz,
            iframe: iframe,
            elFrase: raiz.querySelector(".SalaMatrix-espera-frase"),
            origem: null,
            ultimoStatus: "",
            respondeu: false,
            timerConsulta: null,
            timerFrases: null,
            timerFade: null
        };
        raiz.salaMatrix = inst;

        if (!ouvindo) {
            window.addEventListener("message", aoReceberMensagem);
            ouvindo = true;
        }

        if (!iframe) {
            /* sala ainda sendo gerada no servidor (p:poll do componente
               atualiza o bloco quando a URL existir) ou geração com falha */
            instancias.push(inst);
            if (raiz.classList.contains(CLASSE_FALHA)) {
                mostrarFalha(inst);
            } else {
                mostrarEspera(inst);
            }
            return;
        }

        var src = iframe.getAttribute("src");
        try {
            inst.origem = src ? new URL(src, window.location.href).origin : null;
        } catch (e) {
            inst.origem = null;
        }
        if (!inst.origem) {
            mostrarFalha(inst);
            return;
        }
        instancias.push(inst);

        var tentarNovamente = raiz.querySelector(".SalaMatrix-espera-tentarNovamente");
        if (tentarNovamente) {
            tentarNovamente.addEventListener("click", function (evento) {
                evento.preventDefault();
                inst.ultimoStatus = "";
                mostrarEspera(inst);
                iframe.src = src;
            });
        }

        /* cada carregamento do iframe (inclusive a ida e a volta do SSO) */
        iframe.addEventListener("load", function () {
            ajustarTamanhoIframe(inst, true);
            consultarAteResponder(inst, PRAZO_SEM_RESPOSTA_APOS_LOAD);
        });

        acompanharTamanho(inst);
        mostrarEspera(inst);
        /* o iframe pode já ter carregado antes deste script */
        consultarAteResponder(inst, PRAZO_SEM_RESPOSTA_INICIAL);
    }

    return {
        iniciar: iniciar,
        frases: FRASES
    };
})();
window.CarameloSalaMatrix = CarameloSalaMatrix;
