package com.HowTo.spring_boot_HowTo.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * Verschickt Mails ueber den konfigurierten SMTP-Server. Ist kein Mail-Konto
 * hinterlegt (MAIL_USERNAME leer) oder schlaegt der Versand fehl, wird die Mail
 * stattdessen ins Log geschrieben. So lassen sich Registrierungs- und
 * Passwort-Links auch lokal ohne Mail-Konto nutzen.
 */
@Component
public class MailDispatcher {

	private static final Logger logger = LoggerFactory.getLogger(MailDispatcher.class);

	private final JavaMailSender mailSender;
	private final boolean mailConfigured;

	@Autowired
	public MailDispatcher(JavaMailSender mailSender, @Value("${spring.mail.username:}") String mailUsername) {
		this.mailSender = mailSender;
		this.mailConfigured = mailUsername != null && !mailUsername.isBlank();
		if (!mailConfigured) {
			logger.info("Kein Mail-Konto konfiguriert: Mails werden ins Log geschrieben statt verschickt.");
		}
	}

	public void send(SimpleMailMessage email) {
		if (mailConfigured) {
			try {
				mailSender.send(email);
				return;
			} catch (MailException e) {
				logger.warn("Mailversand fehlgeschlagen ({}), Mail wird stattdessen geloggt.", e.getMessage());
			}
		}
		logger.info("\n===== Mail an {} =====\nBetreff: {}\n{}\n=====================",
				String.join(", ", email.getTo() == null ? new String[0] : email.getTo()),
				email.getSubject(), email.getText());
	}
}
