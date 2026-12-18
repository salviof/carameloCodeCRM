/*
 * Chamado do cliente (chamado_visualizar.xhtml): o bloco .ChamadoClienteVisualizar
 * (cabeçalho + chat) ocupa exatamente a altura visível, sem a página rolar.
 * Publica duas variáveis usadas no chamado.css:
 *   --chamado-cliente-topo:   onde o bloco começa (abaixo da barra do topo e da
 *                             migalha de pão, que tem altura variável);
 *   --chamado-cliente-abaixo: o que a página tem depois do bloco (padding da área
 *                             de conteúdo, rodapé do template...).
 * Sem descontar o que vem depois, a página fica mais alta que a tela: o toque no
 * chat rola a página, o cabeçalho (sticky) cobre o topo da sala e aparece uma
 * faixa vazia embaixo do chat.
 */
(function () {
    function ajustarAlturaChatChamadoCliente() {
        var blocos = document.querySelectorAll('.ChamadoClienteVisualizar');
        var rolagem = window.pageYOffset || document.documentElement.scrollTop || 0;
        for (var i = 0; i < blocos.length; i++) {
            var bloco = blocos[i];
            var topo = bloco.getBoundingClientRect().top + rolagem;
            bloco.style.setProperty('--chamado-cliente-topo', Math.max(0, Math.round(topo)) + 'px');

            /* zera antes de medir: a medida não depende do valor anterior */
            bloco.style.setProperty('--chamado-cliente-abaixo', '0px');
            var fundo = bloco.getBoundingClientRect().bottom + rolagem;
            var abaixo = document.documentElement.scrollHeight - fundo;
            bloco.style.setProperty('--chamado-cliente-abaixo', Math.max(0, Math.ceil(abaixo)) + 'px');
        }
    }

    window.ajustarAlturaChatChamadoCliente = ajustarAlturaChatChamadoCliente;

    if (!window.ajustarAlturaChatChamadoClienteRegistrado) {
        window.ajustarAlturaChatChamadoClienteRegistrado = true;
        window.addEventListener('load', ajustarAlturaChatChamadoCliente);
        window.addEventListener('resize', ajustarAlturaChatChamadoCliente);
        window.addEventListener('orientationchange', ajustarAlturaChatChamadoCliente);
        document.addEventListener('DOMContentLoaded', ajustarAlturaChatChamadoCliente);
        if (window.jQuery) {
            window.jQuery(document).on('pfAjaxComplete', ajustarAlturaChatChamadoCliente);
        }
    }
    ajustarAlturaChatChamadoCliente();
})();
