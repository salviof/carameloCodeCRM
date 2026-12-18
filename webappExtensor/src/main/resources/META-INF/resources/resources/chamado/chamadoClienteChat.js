/*
 * Chamado do cliente (chamado_visualizar.xhtml): mede onde começa o bloco
 * .ChamadoClienteVisualizar (abaixo da barra do topo e da migalha de pão,
 * que tem altura variável) e publica na variável --chamado-cliente-topo.
 * O chamado.css usa esse valor para o bloco ocupar só a altura visível que
 * sobra, deixando o campo de digitação do chat sempre à vista.
 */
(function () {
    function ajustarAlturaChatChamadoCliente() {
        var blocos = document.querySelectorAll('.ChamadoClienteVisualizar');
        var rolagem = window.pageYOffset || document.documentElement.scrollTop || 0;
        for (var i = 0; i < blocos.length; i++) {
            var topo = blocos[i].getBoundingClientRect().top + rolagem;
            blocos[i].style.setProperty('--chamado-cliente-topo', Math.max(0, Math.round(topo)) + 'px');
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
