# language: pt
@SincronizacaoMautic
Funcionalidade: Testar o envio de orçamentos para o sistema de faturamento

  Contexto: Consultores cadastrados, com suas respectivas agenda

  Cenario: Teste sincronização
    Dado Uma Pessoa cheio de dado dinamico cadastrada
    Quando a pessoa é enviada com demanda para publicação
    Entao os dados do mautic são atualizados
