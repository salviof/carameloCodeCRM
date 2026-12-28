/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.super_bits.marketing.Util;

import br.org.carameloCode.erp.modulo.crm.api.email.ErroEnvioEmail;
import com.sun.mail.imap.IMAPMessage;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.contatoProspecto.ContatoProspecto;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.Pessoa;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.PessoaFisica;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.prospecto.PessoaJuridica;
import br.org.carameloCode.erp.modulo.crm.entidadesJPA.usuariosEPermissao.usuario.UsuarioCRM;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCEmail;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCEmailObjetos;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringValidador;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringsExtrator;
import com.super_bits.modulosSB.SBCore.modulos.email.ItfServidordisparoEmail;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoArquivo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.contato.ComoContatoHumano;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.apache.commons.mail.EmailAttachment;
import org.apache.commons.mail.EmailException;
import org.apache.commons.mail.HtmlEmail;
import br.org.carameloCode.erp.modulo.crm.api.model.arquivoanexado.CPArquivoAnexado;
import com.amazonaws.ClientConfiguration;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.AmazonSimpleEmailServiceClientBuilder;
import com.amazonaws.services.simpleemail.model.AmazonSimpleEmailServiceException;
import com.amazonaws.services.simpleemail.model.RawMessage;
import com.amazonaws.services.simpleemail.model.SendRawEmailRequest;
import com.amazonaws.services.simpleemail.model.SendRawEmailResult;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringNomeArquivosEDiretorios;
import com.super_bits.modulosSB.SBCore.modulos.email.FabConfigModuloEmailService;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.nio.ByteBuffer;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import javax.activation.DataHandler;
import javax.mail.Address;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Part;
import javax.mail.Session;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.util.ByteArrayDataSource;
import javax.naming.Context;
import javax.naming.NameNotFoundException;
import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import javax.persistence.EntityManager;
import org.coletivojava.fw.api.tratamentoErros.FabErro;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

/**
 *
 * @author desenvolvedor
 */
public class UtilCRCEmailAvancado {

    public static JSONObject getJsonFromListaContato(List<? extends ComoContatoHumano> contatos) {
        try {
            JSONObject resposta = new JSONObject();
            JSONArray contatosJson = new JSONArray();
            contatos.stream().forEach(cEmcp -> {
                JSONObject novoColaborador = new JSONObject();
                novoColaborador.put("email", cEmcp.getEmail());
                if (!UtilCRCStringValidador.isNuloOuEmbranco(cEmcp.getNome())) {
                    novoColaborador.put("nome", cEmcp.getNome());
                } else {
                    novoColaborador.put("nome", cEmcp.getEmail());
                }
                contatosJson.add(novoColaborador);

            });
            resposta.put("contatos", contatosJson);
            return resposta;
        } catch (Throwable t) {
            return null;
        }
    }

    public static List<ContatoProspecto> getContatosFromTextoPadraoProtocoloEmail(String pTextoMails) {
        JSONObject jsonFromStringPara = getJsonFromStringPara(pTextoMails);
        JSONArray contatos = (JSONArray) jsonFromStringPara.get("contatos");
        List<ContatoProspecto> contatosResposta = new ArrayList<>();
        for (Object contato : contatos) {
            ContatoProspecto novocontato = new ContatoProspecto();
            novocontato.setNome(((JSONObject) contato).get("nome").toString());
            novocontato.setEmail(((JSONObject) contato).get("email").toString());
            contatosResposta.add(novocontato);
        }
        return contatosResposta;

    }

    public static JSONObject getJsonFromStringPara(String pString) {
        String[] emailPaternEncontrado = pString.split(",");
        Map<String, String> mapaEmailNome = new HashMap<>();
        Stream.of(emailPaternEncontrado).forEach(emailContato -> {
            String email;
            String nome;
            if (emailContato.contains("<")) {
                email = UtilCRCEmailObjetos.extrairTextoEamailDeStringProtocoloPadrao(emailContato);
                nome = emailContato.substring(0, emailContato.indexOf("<"));
            } else {
                email = UtilCRCEmailObjetos.extrairTextoEamailDeStringProtocoloPadrao(emailContato);
                nome = email;
            }
            mapaEmailNome.put(email, nome);

        });

        JSONObject resposta = new JSONObject();
        JSONArray contatosJson = new JSONArray();
        mapaEmailNome.keySet().forEach(mail
                -> {
            JSONObject contatoMail = new JSONObject();
            contatoMail.put("email", mail);
            contatoMail.put("nome", mapaEmailNome.get(mail));
            contatosJson.add(contatoMail);
        });
        resposta.put("contatos", contatosJson);
        return resposta;
    }

    private static String enviarEmailComAnexoSESApi(ItfServidordisparoEmail pServidor,
            JSONObject pContatos, JSONObject pCopias, String pAssunto,
            String pConteudo, List<ComoArquivo> pAnexos) throws ErroEnvioEmail {

        Regions regiao = UtilCRCEmail.detectarRegiao(pServidor.getEnderecoServidor());
        System.out.println("=== SES DEBUG ===");
        System.out.println("Região: " + regiao.getName());
        System.out.println("Access Key: " + pServidor.getUsuarioSMTP().substring(0, 15) + "...");

        AmazonSimpleEmailService sesClient = null;

        try {
            BasicAWSCredentials awsCreds = new BasicAWSCredentials(
                    pServidor.getUsuarioSMTP().trim(),
                    pServidor.getSenhaSMTP().trim()
            );

            // Novo client a cada envio (evita contaminação após erro)
            sesClient = AmazonSimpleEmailServiceClientBuilder.standard()
                    .withRegion(regiao)
                    .withCredentials(new AWSStaticCredentialsProvider(awsCreds))
                    .build();

            Session session = Session.getInstance(new Properties());
            MimeMessage message = new MimeMessage(session);

            // Remetente
            message.setFrom(new InternetAddress(pServidor.getFromEmail(),
                    pServidor.getFromNome(), "UTF-8"));

            // Destinatários TO
            JSONArray contatosParaJson = (JSONArray) pContatos.get("contatos");
            for (Iterator iterator = contatosParaJson.iterator(); iterator.hasNext();) {
                JSONObject contato = (JSONObject) iterator.next();
                String nome = (String) contato.get("nome");
                String email = (String) contato.get("email");

                if (nome != null && !nome.contains("@")) {
                    message.addRecipient(Message.RecipientType.TO,
                            new InternetAddress(email, nome, "UTF-8"));
                } else {
                    message.addRecipient(Message.RecipientType.TO, new InternetAddress(email));
                }
            }

            // CC (se houver)
            if (pCopias != null) {
                JSONArray copiaJson = (JSONArray) pCopias.get("contatos");
                for (Iterator iterator = copiaJson.iterator(); iterator.hasNext();) {
                    JSONObject contato = (JSONObject) iterator.next();
                    String nome = (String) contato.get("nome");
                    String email = (String) contato.get("email");

                    if (nome != null && !nome.contains("@")) {
                        message.addRecipient(Message.RecipientType.CC,
                                new InternetAddress(email, nome, "UTF-8"));
                    } else {
                        message.addRecipient(Message.RecipientType.CC, new InternetAddress(email));
                    }
                }
            }

            if (message.getAllRecipients() == null || message.getAllRecipients().length == 0) {
                throw new ErroEnvioEmail("Nenhum destinatário foi adicionado");
            }

            message.setSubject(pAssunto, "UTF-8");

            // ====================== MULTIPART ======================
            MimeMultipart multipart = new MimeMultipart("mixed");

            // Parte HTML
            MimeBodyPart htmlPart = new MimeBodyPart();
            htmlPart.setContent(
                    UtilCRCEmail.gerarConteudoEmailNormatizado(pConteudo),
                    "text/html; charset=UTF-8"
            );
            multipart.addBodyPart(htmlPart);

            // ====================== ANEXOS ======================
            if (pAnexos != null) {
                for (ComoArquivo arquivo : pAnexos) {
                    MimeBodyPart attachmentPart = new MimeBodyPart();
                    String caminhoArquivo = arquivo.getCampoInstanciadoByNomeOuAnotacao(CPArquivoAnexado.arquivo)
                            .getComoArquivoDeEntidade()
                            .getCaminhoArquivoLocal();

                    String nomeArquivo = montarNomeArquivo(arquivo);

                    try {
                        if (caminhoArquivo.startsWith("http")) {
                            byte[] conteudo = org.apache.commons.io.IOUtils.toByteArray(new URL(caminhoArquivo).openStream());
                            attachmentPart.setDataHandler(new DataHandler(new ByteArrayDataSource(conteudo, "application/octet-stream")));
                        } else {
                            File arquivoLocal = new File(caminhoArquivo);
                            if (!arquivoLocal.exists()) {
                                throw new ErroEnvioEmail("Arquivo local " + nomeArquivo + " não foi encontrado.");
                            }
                            attachmentPart.attachFile(new File(caminhoArquivo));
                        }

                        attachmentPart.setFileName(nomeArquivo);
                        attachmentPart.setDisposition(Part.ATTACHMENT);
                        multipart.addBodyPart(attachmentPart);

                        System.out.println("✅ Anexo adicionado: " + nomeArquivo);
                    } catch (Exception e) {
                        System.err.println("❌ Falha ao adicionar anexo: " + nomeArquivo);
                        e.printStackTrace();
                    }
                }
            }

            message.setContent(multipart);
            message.saveChanges();   // ← Importante

            // ====================== ENVIO ======================
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            message.writeTo(outputStream);

            RawMessage rawMessage = new RawMessage(ByteBuffer.wrap(outputStream.toByteArray()));
            SendRawEmailRequest request = new SendRawEmailRequest(rawMessage);

            SendRawEmailResult result = sesClient.sendRawEmail(request);

            System.out.println("✅ Email com anexo enviado com sucesso! MessageId: " + result.getMessageId());
            return result.getMessageId();

        } catch (AmazonSimpleEmailServiceException ase) {
            System.err.println("AWS SES Error: " + ase.getErrorCode() + " - " + ase.getMessage());
            throw new ErroEnvioEmail("Erro AWS SES: " + ase.getErrorCode() + " - " + ase.getMessage());
        } catch (Exception ex) {
            Logger.getLogger(UtilCRCEmail.class.getName()).log(Level.SEVERE, null, ex);
            throw new ErroEnvioEmail("Erro enviando email: " + ex.getMessage());
        } finally {
            if (sesClient != null) {
                try {
                    sesClient.shutdown();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private static String montarNomeArquivo(ComoArquivo arquivo) {
        String ext = UtilCRCStringNomeArquivosEDiretorios.getExtencaoNomeArquivo(arquivo.getArquivo());
        StringBuilder sb = new StringBuilder();
        if (ext != null && !ext.isEmpty()) {
            sb.append(arquivo.getNome().replace(" ", "_").replace(ext, ""));
            sb.append(ext);
        } else {
            sb.append(arquivo.getArquivo().replace(" ", "_"));
        }
        return sb.toString();
    }

    public static String enviarEmailComAnexoV2(ItfServidordisparoEmail pServidor, JSONObject pContatos, JSONObject pCopias,
            String pAssunto, String pConteudo, List<ComoArquivo> pAnexos) throws ErroEnvioEmail {
        try {
            if (pServidor == null) {
                pServidor = UtilCRCEmail.getServidorDisparoEmail();
            }

            if (pServidor == null) {
                throw new UnsupportedOperationException("Os dados do servidor não foram enviados");
            }

            if (pServidor.getUsuarioSMTP().contains("AKIA")) {
                return enviarEmailComAnexoSESApi(pServidor, pContatos, pCopias, pAssunto, pConteudo, pAnexos);
            }

            HtmlEmail email = new HtmlEmail();
            //email.setCharset("text/html; charset=utf-8");
            email.setCharset("UTF-8");
            email.setAuthentication(pServidor.getUsuarioSMTP(), pServidor.getSenhaSMTP());
            email.setHostName(pServidor.getEnderecoServidor()); // o servidor SMTP para envio do e-mail

            if (pContatos.isEmpty()) {

                throw new UnsupportedOperationException("Você precisa especificar os contatos que irão receber o documento");

            }
            JSONArray contatosParaJson = (JSONArray) pContatos.get("contatos");

            for (Iterator iterator = contatosParaJson.iterator(); iterator.hasNext();) {
                JSONObject contato = (JSONObject) iterator.next();
                String nomecontato = (String) contato.get("nome");
                String emailcontato = (String) contato.get("email");
                if (nomecontato != null && !nomecontato.contains("@")) {
                    email.addTo(emailcontato, nomecontato);
                } else {
                    email.addTo(emailcontato);
                }

            }
            if (email.getToAddresses().isEmpty()) {
                throw new ErroEnvioEmail("Nenhum destinatário foi adicionando no campo para");
            }

            email.setFrom(pServidor.getFromEmail(), pServidor.getRemetenteNome()); //remetente
            email.setSubject(pAssunto); //Assunto
            //pConteudo = "<html> <head> <link rel=\"stylesheet\" "
            //      + "href=\"https://fonts.googleapis.com/css?family=Montserrat:200,600,amp;lang=br\" /> </head> \n"
            //    + pConteudo + "\n </html>";
            if (pCopias != null) {
                JSONArray contaotsEmcopiaJson = (JSONArray) pCopias.get("contatos");

                for (Iterator iterator = contaotsEmcopiaJson.iterator(); iterator.hasNext();) {
                    JSONObject contato = (JSONObject) iterator.next();
                    String nomecontato = (String) contato.get("nome");
                    String emailcontato = (String) contato.get("email");
                    if (nomecontato != null && !nomecontato.contains("@")) {
                        email.addCc(emailcontato, nomecontato);
                    } else {
                        email.addTo(emailcontato);
                    }

                }
            }

            email.setMsg(UtilCRCEmail.gerarConteudoEmailNormatizado(pConteudo));
            //email.setMsg(pConteudo);
            //email.setSmtpPort(465);
            if (pServidor.getPortaSMTP() == 0) {

                email.setSmtpPort(587);
                email.setSSL(true);
                email.setTLS(true);
            } else {
                email.setSmtpPort(pServidor.getPortaSMTP());
                email.setSSL(pServidor.isUsarSSLSMTP());
                email.setTLS(pServidor.isUsarTSLSMTP());
            }

            long tamanhoTotal = 0L;
            final long LIMITE = 10 * 1024 * 1024; // 10 MB

            if (pAnexos != null) {
                for (ComoArquivo arquivo : pAnexos) {
                    String caminhoArquivo = arquivo.getCampoInstanciadoByNomeOuAnotacao(CPArquivoAnexado.arquivo)
                            .getComoArquivoDeEntidade()
                            .getCaminhoArquivoLocal();
                    long tamanhoArquivo = 0L;

                    if (caminhoArquivo.startsWith("http")) {
                        // Para URL, podemos tentar pegar o tamanho pelo cabeçalho HTTP (Content-Length)
                        try {
                            URL url = new URL(caminhoArquivo);
                            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                            conn.setRequestMethod("HEAD");
                            conn.connect();
                            tamanhoArquivo = conn.getContentLengthLong(); // -1 se não informado
                            conn.disconnect();

                            // Se não conseguir pegar, é impossível calcular sem baixar o arquivo
                            if (tamanhoArquivo < 0) {
                                throw new ErroEnvioEmail("Não foi possível determinar o tamanho do anexo: " + arquivo.getNome());
                            }

                        } catch (IOException e) {
                            throw new ErroEnvioEmail("Erro verificando tamanho do anexo URL: " + arquivo.getNome());
                        }

                    } else {
                        File file = new File(caminhoArquivo);
                        if (!file.exists() || !file.isFile()) {
                            throw new ErroEnvioEmail("Arquivo não encontrado: " + arquivo.getNome());
                        }
                        tamanhoArquivo = file.length();
                    }

                    tamanhoTotal += tamanhoArquivo;
                    if (tamanhoTotal > LIMITE) {
                        throw new ErroEnvioEmail("O total de anexos excede 10 MB. Envio abortado.");
                    }
                }
            }

            if (pAnexos != null) {
                for (ComoArquivo arquivo : pAnexos) {

                    String caminhoArquivop = arquivo.getCampoInstanciadoByNomeOuAnotacao(CPArquivoAnexado.arquivo).getComoArquivoDeEntidade().getCaminhoArquivoLocal();
                    //  ItfCampoInstArquivoEntidade campoArquivoInstanciado = arquivo.getCampoInstanciadoByNomeOuAnotacao(CPArquivoAnexado.arquivo).getComoArquivoDeEntidade();
                    try {
                        if (caminhoArquivop.startsWith("http")) {
                            EmailAttachment attachment = new EmailAttachment();
                            attachment.setURL(new URL(caminhoArquivop));
                            if (arquivo.getCampoInstanciadoByNomeOuAnotacao(CPArquivoAnexado.arquivo).getValor() != null) {
                                attachment.setName(arquivo.getCampoInstanciadoByNomeOuAnotacao(CPArquivoAnexado.arquivo).getValor().toString());
                            } else {
                                attachment.setName(arquivo.getNome());
                            }
                            attachment.setDisposition(EmailAttachment.ATTACHMENT);
                            email.attach(attachment);

                        } else {
                            EmailAttachment attachment = new EmailAttachment();
                            attachment.setName(arquivo.getNome());
                            attachment.setPath(caminhoArquivop);
                            attachment.setDisposition(EmailAttachment.ATTACHMENT);
                            email.attach(attachment);
                        }
                    } catch (Throwable t) {
                        System.out.println(caminhoArquivop);
                        throw new ErroEnvioEmail("Erro anexando arquivo: " + arquivo.getNome());
                    }
                }
            }

            //email.attach(); // adiciona o anexo à mensagem
            String resp = email.send();// envia o e-mail
            System.out.println(resp);

            return pConteudo;

        } catch (EmailException t) {

            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro enviando email" + t.getMessage(), t);
            return null;
        } catch (ErroEnvioEmail erroEnvio) {
            throw erroEnvio;
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro enviando email" + t.getMessage(), t);
            return null;
        }
    }

    public static String enviarEmailComAnexoV2(JSONObject pContatos, String pAssunto, String pConteudo, List<ComoArquivo> pAnexos) throws ErroEnvioEmail {

        return enviarEmailComAnexoV2(UtilCRCEmail.getServidorDisparoEmail(), pContatos, null, pAssunto, pConteudo, pAnexos);
    }

    public static String getIdentificadorUnicoImapMessage(IMAPMessage pMensagem) {
        String codigo = null;
        try {
            codigo = pMensagem.getMessageID();
            if (codigo == null) {
                codigo = String.valueOf((pMensagem.getSubject() + pMensagem.getSender().toString() + pMensagem.getReceivedDate().getTime()).hashCode());
                return codigo;
            } else {
                return codigo;
            }
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro gerando identificado unico da mensagem", t);
            return codigo;
        }

    }

    /**
     * Provedores públicos de e-mail e plataformas usadas como site: o domínio
     * não identifica a empresa.
     */
    private static final Set<String> DOMINIOS_GENERICOS = new HashSet<>(Arrays.asList(
            "gmail.com", "googlemail.com", "google.com", "icloud.com", "me.com", "mac.com", "aol.com",
            "msn.com", "passport.com", "ymail.com", "rocketmail.com", "proton.me", "pm.me", "protonmail.com", "protonmail.ch",
            "tutanota.com", "tuta.io", "tuta.com", "gmx.com", "gmx.net", "gmx.de", "mail.com", "email.com", "mail.ru", "yandex.com", "yandex.ru",
            "zoho.com", "zohomail.com", "fastmail.com", "hushmail.com", "inbox.com", "qq.com", "163.com", "126.com",
            "uol.com.br", "bol.com.br", "terra.com.br", "ig.com.br", "globo.com", "globomail.com", "r7.com", "oi.com.br",
            "zipmail.com.br", "superig.com.br", "ibest.com.br", "pop.com.br", "click21.com.br", "veloxmail.com.br",
            "brturbo.com.br", "netsite.com.br", "sercomtel.com.br", "onda.com.br", "vivo.com.br", "sapo.pt",
            "facebook.com", "facebookmail.com", "fb.com", "instagram.com", "linkedin.com", "whatsapp.com", "wa.me", "youtube.com",
            "twitter.com", "x.com", "tiktok.com", "linktr.ee", "wixsite.com", "wordpress.com", "blogspot.com", "sites.google.com"));

    /**
     * Provedores com um domínio por país (yahoo.com.br, hotmail.fr, ...)
     */
    private static final Set<String> PROVEDORES_COM_DOMINIO_POR_PAIS = new HashSet<>(Arrays.asList("yahoo", "hotmail", "outlook", "live"));

    private static final Pattern REMETENTE_AUTOMATICO = Pattern.compile(
            "^(no[-_.]?reply|n[aã]o[-_.]?responda?|do[-_.]?not[-_.]?reply|mailer[-_.]?daemon|postmaster|bounces?|notifications?|notificac(ao|oes))([-_.+=].*)?$");

    /**
     * Só guarda respostas conclusivas do DNS
     */
    private static final Map<String, Boolean> DOMINIOS_COM_MX = new ConcurrentHashMap<>();

    /**
     * @return O e-mail do remetente em minúsculas, ou nulo se não houver
     */
    public static String getEmailRemetente(Message pMensagem) throws MessagingException {
        Address[] remetentes = pMensagem.getFrom();
        if (remetentes == null || remetentes.length == 0 || remetentes[0] == null) {
            return null;
        }
        String email = remetentes[0] instanceof InternetAddress ? ((InternetAddress) remetentes[0]).getAddress() : null;
        if (getDominioEmail(email) == null) {
            email = UtilCRCStringsExtrator.extrairEmail(remetentes[0].toString());
        }
        return getDominioEmail(email) == null ? null : email.trim().toLowerCase();
    }

    /**
     * @return O nome que acompanha o e-mail do remetente; sem ele, um nome
     * montado com o que vem antes do arroba (joao.silva: Joao Silva)
     */
    public static String getNomeRemetente(Message pMensagem) throws MessagingException {
        String email = getEmailRemetente(pMensagem);
        if (email == null) {
            return null;
        }
        Address remetente = pMensagem.getFrom()[0];
        String nome = remetente instanceof InternetAddress ? ((InternetAddress) remetente).getPersonal() : null;
        nome = nome == null ? "" : nome.replaceAll("[\"<>]", "").trim();
        if (nome.length() >= 2 && !nome.contains("@")) {
            return nome;
        }
        StringBuilder nomePeloEmail = new StringBuilder();
        for (String parte : email.substring(0, email.indexOf('@')).split("[._+-]+")) {
            if (!parte.isEmpty()) {
                nomePeloEmail.append(nomePeloEmail.length() == 0 ? "" : " ")
                        .append(Character.toUpperCase(parte.charAt(0))).append(parte.substring(1));
            }
        }
        return nomePeloEmail.length() >= 2 ? nomePeloEmail.toString() : email;
    }

    /**
     * @return O domínio do e-mail em minúsculas, ou nulo se não for um e-mail
     */
    public static String getDominioEmail(String pEmail) {
        if (pEmail == null) {
            return null;
        }
        String email = pEmail.trim().toLowerCase();
        int arroba = email.lastIndexOf('@');
        String dominio = email.substring(arroba + 1);
        return arroba > 0 && dominio.matches("[a-z0-9-]+(\\.[a-z0-9-]+)+") ? dominio : null;
    }

    /**
     * @return O domínio do site em minúsculas, sem protocolo, www, porta e
     * caminho, ou nulo se não for um endereço
     */
    public static String getDominioSite(String pSite) {
        if (pSite == null) {
            return null;
        }
        String dominio = pSite.trim().toLowerCase()
                .replaceFirst("^[a-z]+://", "")
                .replaceFirst("[/?#:].*$", "")
                .replaceFirst("^www\\.", "");
        return dominio.matches("[a-z0-9-]+(\\.[a-z0-9-]+)+") ? dominio : null;
    }

    /**
     * @return true se o domínio é de um provedor público ou plataforma, e
     * portanto não identifica uma empresa
     */
    public static boolean isDominioGenerico(String pDominio) {
        if (pDominio == null) {
            return true;
        }
        String dominio = pDominio.toLowerCase();
        return DOMINIOS_GENERICOS.contains(dominio)
                || (PROVEDORES_COM_DOMINIO_POR_PAIS.contains(dominio.substring(0, Math.max(0, dominio.indexOf('.'))))
                && dominio.matches("[a-z]+\\.(com?|[a-z]{2})(\\.[a-z]{2})?"));
    }

    /**
     * Link para o webmail (Roundcube) em webmail.[domínio da caixa], aberto na
     * mensagem quando a pasta e o UID são informados. Para caixas de provedores
     * públicos, a página do provedor.
     *
     * @return O link, ou nulo se a caixa não for um e-mail
     */
    public static String getLinkWebmail(String pEmailCaixaPostal, String pPasta, Long pUid) {
        String dominio = getDominioEmail(pEmailCaixaPostal);
        if (dominio == null) {
            return null;
        }
        if (isDominioGenerico(dominio)) {
            return "https://" + dominio;
        }
        String webmail = "https://webmail." + dominio + "/";
        if (UtilCRCStringValidador.isNuloOuEmbranco(pPasta) || pUid == null) {
            return webmail;
        }
        try {
            return webmail + "?_task=mail&_mbox=" + URLEncoder.encode(pPasta, "UTF-8") + "&_uid=" + pUid + "&_action=show";
        } catch (UnsupportedEncodingException ex) {
            throw new IllegalStateException(ex);
        }
    }

    /**
     * @return true para endereços de envio automático (noreply, mailer-daemon,
     * ...), que não são de uma pessoa
     */
    public static boolean isRemetenteAutomatico(String pEmail) {
        return getDominioEmail(pEmail) != null
                && REMETENTE_AUTOMATICO.matcher(pEmail.trim().toLowerCase().split("@")[0]).matches();
    }

    /**
     * @return true se o domínio está registrado e tem servidor de e-mail (MX).
     * Falha na consulta conta como não.
     */
    public static boolean isDominioComServidorDeEmail(String pDominio) {
        if (pDominio == null) {
            return false;
        }
        Boolean resultado = DOMINIOS_COM_MX.get(pDominio);
        if (resultado != null) {
            return resultado;
        }
        Hashtable<String, String> config = new Hashtable<>();
        config.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.dns.DnsContextFactory");
        config.put("com.sun.jndi.dns.timeout.initial", "2000");
        config.put("com.sun.jndi.dns.timeout.retries", "2");
        try {
            DirContext dns = new InitialDirContext(config);
            try {
                Attribute mx = dns.getAttributes(pDominio + ".", new String[]{"MX"}).get("MX");
                //"0 ." é a forma de um domínio declarar que não recebe e-mails
                resultado = mx != null && mx.size() > 0 && !(mx.size() == 1 && mx.get(0).toString().trim().matches("\\d+\\s+\\.?"));
            } finally {
                dns.close();
            }
        } catch (NameNotFoundException ex) {
            resultado = false;
        } catch (NamingException ex) {
            Logger.getLogger(UtilCRCEmailAvancado.class.getName()).log(Level.WARNING, "Falha consultando MX de " + pDominio, ex);
            return false;
        }
        DOMINIOS_COM_MX.put(pDominio, resultado);
        return resultado;
    }

    /**
     * @return O contato cadastrado com o e-mail, ou nulo
     */
    public static ContatoProspecto getContatoPorEmail(String pEmail, EntityManager pEm) {
        if (getDominioEmail(pEmail) == null) {
            return null;
        }
        List<ContatoProspecto> contatos = pEm.createQuery("select c from ContatoProspecto c where lower(c.email) = :email"
                + " and c.tipoContato = :tipo and c.prospecto is not null order by c.id", ContatoProspecto.class)
                .setParameter("email", pEmail.trim().toLowerCase())
                .setParameter("tipo", ContatoProspecto.class.getSimpleName())
                .setMaxResults(1).getResultList();
        return contatos.isEmpty() ? null : contatos.get(0);
    }

    /**
     * Identifica a empresa de um remetente ainda não cadastrado, pelo domínio
     * do e-mail:
     * <ul>
     * <li>provedor público, remetente automático ou domínio da própria equipe:
     * não identifica</li>
     * <li>domínio presente em contatos ou site de pessoas diferentes: não
     * identifica</li>
     * <li>dois ou mais contatos da mesma pessoa, ou o site dela: identifica</li>
     * <li>um único contato: identifica se o domínio tiver servidor de e-mail
     * (MX)</li>
     * </ul>
     *
     * @return A pessoa dona do domínio, ou nulo quando não for possível afirmar
     */
    public static Pessoa getPessoaPorDominioEmail(String pEmail, EntityManager pEm) {
        String dominio = getDominioEmail(pEmail);
        if (dominio == null || isDominioGenerico(dominio) || isRemetenteAutomatico(pEmail) || isDominioDaEquipe(dominio, pEm)) {
            return null;
        }

        Map<Long, Pessoa> pessoas = new HashMap<>();
        Set<String> emailsNoDominio = new HashSet<>();
        for (ContatoProspecto contato : pEm.createQuery("select c from ContatoProspecto c where lower(c.email) like :dominio"
                + " and c.tipoContato = :tipo and c.prospecto is not null", ContatoProspecto.class)
                .setParameter("dominio", "%@" + dominio + "%")
                .setParameter("tipo", ContatoProspecto.class.getSimpleName()).getResultList()) {
            if (dominio.equals(getDominioEmail(contato.getEmail()))) {
                pessoas.put(contato.getProspecto().getId(), contato.getProspecto());
                emailsNoDominio.add(contato.getEmail().trim().toLowerCase());
            }
        }

        boolean confirmadoPeloSite = false;
        for (Class<? extends Pessoa> tipoPessoa : Arrays.asList(PessoaJuridica.class, PessoaFisica.class)) {
            for (Object[] idSite : pEm.createQuery("select p.id, p.site from " + tipoPessoa.getSimpleName() + " p where lower(p.site) like :dominio", Object[].class)
                    .setParameter("dominio", "%" + dominio + "%").getResultList()) {
                if (dominio.equals(getDominioSite((String) idSite[1]))) {
                    confirmadoPeloSite = true;
                    pessoas.put((Long) idSite[0], pEm.find(tipoPessoa, idSite[0]));
                }
            }
        }

        if (pessoas.size() != 1) {
            return null;
        }
        if (confirmadoPeloSite || emailsNoDominio.size() > 1 || isDominioComServidorDeEmail(dominio)) {
            return pessoas.values().iterator().next();
        }
        return null;
    }

    private static boolean isDominioDaEquipe(String pDominio, EntityManager pEm) {
        return pEm.createQuery("select u from UsuarioCRM u where lower(u.email) like :dominio", UsuarioCRM.class)
                .setParameter("dominio", "%@" + pDominio).getResultList()
                .stream().anyMatch(usuario -> usuario.isUmUsuarioAtendimento() && pDominio.equals(getDominioEmail(usuario.getEmail())));
    }
}
