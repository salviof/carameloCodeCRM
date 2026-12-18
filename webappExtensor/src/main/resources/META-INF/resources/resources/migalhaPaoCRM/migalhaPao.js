/*
 * Migalha de pão (componentes migalhaPaoCRM/*.xhtml): a trilha é sticky logo
 * abaixo da barra do topo e a altura dela varia (quebra de linha no celular).
 * Este script mede a altura e a publica em --altura-migalha-pao no <html>,
 * para outros elementos sticky grudarem logo abaixo dela, por exemplo o
 * cabeçalho do chamado (.ChamadoCabecalhoFixo em chamado/chamado.css).
 * Sem migalha na página, a variável fica em 0px.
 */
(function () {
    function publicarAlturaMigalhaPao() {
        var migalha = document.querySelector('.MenuMigalhaPao');
        var altura = migalha ? Math.round(migalha.getBoundingClientRect().height) : 0;
        document.documentElement.style.setProperty('--altura-migalha-pao', altura + 'px');
    }

    window.publicarAlturaMigalhaPao = publicarAlturaMigalhaPao;

    if (!window.publicarAlturaMigalhaPaoRegistrado) {
        window.publicarAlturaMigalhaPaoRegistrado = true;
        window.addEventListener('load', publicarAlturaMigalhaPao);
        window.addEventListener('resize', publicarAlturaMigalhaPao);
        window.addEventListener('orientationchange', publicarAlturaMigalhaPao);
        document.addEventListener('DOMContentLoaded', publicarAlturaMigalhaPao);
        if (window.jQuery) {
            window.jQuery(document).on('pfAjaxComplete', publicarAlturaMigalhaPao);
        }
        // fontes/ícones carregando depois mudam a altura sem disparar resize
        if (window.ResizeObserver) {
            var observar = function () {
                var migalha = document.querySelector('.MenuMigalhaPao');
                if (migalha) {
                    new ResizeObserver(publicarAlturaMigalhaPao).observe(migalha);
                }
            };
            if (document.readyState === 'loading') {
                document.addEventListener('DOMContentLoaded', observar);
            } else {
                observar();
            }
        }
    }
    publicarAlturaMigalhaPao();
})();
