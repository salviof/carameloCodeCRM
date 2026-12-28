package com.super_bits.marketing.Util;

import java.util.Properties;
import javax.mail.Session;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import static org.junit.Assert.*;
import org.junit.Test;

/**
 * Regras de domínio do remetente que não dependem do banco nem da rede.
 */
public class UtilCRCEmailAvancadoDominioTest {

    @Test
    public void dominioDoEmail() {
        assertEquals("empresa.com.br", UtilCRCEmailAvancado.getDominioEmail(" Joao@Empresa.com.br "));
        assertNull(UtilCRCEmailAvancado.getDominioEmail("joao"));
        assertNull(UtilCRCEmailAvancado.getDominioEmail("@empresa.com"));
        assertNull(UtilCRCEmailAvancado.getDominioEmail(null));
    }

    @Test
    public void dominioDoSite() {
        assertEquals("empresa.com.br", UtilCRCEmailAvancado.getDominioSite("https://www.Empresa.com.br/contato?x=1"));
        assertEquals("empresa.com.br", UtilCRCEmailAvancado.getDominioSite("www.empresa.com.br"));
        assertEquals("empresa.com.br", UtilCRCEmailAvancado.getDominioSite("empresa.com.br:8080"));
        assertNull(UtilCRCEmailAvancado.getDominioSite("não tem"));
    }

    @Test
    public void dominioGenerico() {
        for (String dominio : new String[]{"gmail.com", "hotmail.com", "hotmail.com.br", "yahoo.com.br", "yahoo.co.uk", "outlook.com",
            "live.com", "uol.com.br", "bol.com.br", "facebook.com"}) {
            assertTrue(dominio, UtilCRCEmailAvancado.isDominioGenerico(dominio));
        }
        for (String dominio : new String[]{"empresa.com.br", "livefitness.com.br", "live.empresa.com.br", "meugmail.com"}) {
            assertFalse(dominio, UtilCRCEmailAvancado.isDominioGenerico(dominio));
        }
    }

    @Test
    public void linkWebmail() {
        assertEquals("https://webmail.empresa.com.br/?_task=mail&_mbox=INBOX.Caixa+2&_uid=42&_action=show",
                UtilCRCEmailAvancado.getLinkWebmail("vendas@empresa.com.br", "INBOX.Caixa 2", 42L));
        assertEquals("https://webmail.empresa.com.br/", UtilCRCEmailAvancado.getLinkWebmail("vendas@empresa.com.br", null, null));
        assertEquals("https://gmail.com", UtilCRCEmailAvancado.getLinkWebmail("empresa@gmail.com", "INBOX", 42L));
        assertNull(UtilCRCEmailAvancado.getLinkWebmail("sem-arroba", "INBOX", 42L));
    }

    @Test
    public void remetenteAutomatico() {
        for (String email : new String[]{"noreply@a.com", "no-reply@a.com", "nao-responda@a.com", "MAILER-DAEMON@a.com", "bounces+123@a.com"}) {
            assertTrue(email, UtilCRCEmailAvancado.isRemetenteAutomatico(email));
        }
        for (String email : new String[]{"noel@a.com", "contato@a.com", "joao.silva@a.com"}) {
            assertFalse(email, UtilCRCEmailAvancado.isRemetenteAutomatico(email));
        }
    }

    @Test
    public void remetenteDaMensagem() throws Exception {
        MimeMessage mensagem = new MimeMessage(Session.getInstance(new Properties()));
        assertNull(UtilCRCEmailAvancado.getEmailRemetente(mensagem));

        mensagem.setFrom(new InternetAddress("Joao.Silva+crm@Empresa.com", "João da Silva", "UTF-8"));
        assertEquals("joao.silva+crm@empresa.com", UtilCRCEmailAvancado.getEmailRemetente(mensagem));
        assertEquals("João da Silva", UtilCRCEmailAvancado.getNomeRemetente(mensagem));

        mensagem.setFrom(new InternetAddress("joao.silva@empresa.com"));
        assertEquals("Joao Silva", UtilCRCEmailAvancado.getNomeRemetente(mensagem));
    }
}
