package org.pirate.sportwebserver.controller;

import org.pirate.sportwebserver.dto.strava.StravaWebhookEvent;
import org.pirate.sportwebserver.service.StravaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/strava/webhook")
public class StravaWebhookController
{

	private static final Logger log = LoggerFactory.getLogger(StravaWebhookController.class);

	@Autowired
	private StravaService stravaService;

	@Value("${strava.webhooktoken}")
	private String webhooktoken;

	@GetMapping
	public ResponseEntity<Map<String, Object>> verify(
		@RequestParam("hub.mode") String mode,
		@RequestParam("hub.challenge") String challenge,
		@RequestParam("hub.verify_token") String verifyToken)
	{
		log.info("receive Verify: {}, {}, {}", mode, challenge, verifyToken);

		if (!webhooktoken.equals(verifyToken))
		{
			log.error("Invalid webhook token");
			return ResponseEntity
				.status(HttpStatus.UNAUTHORIZED)
				.body(Map.of("error", "Not authorized"));
		}

		return ResponseEntity.ok(Map.of(
			"hub.challenge", challenge
		));
	}

	/**
	 * Empfang der Events
	 */
	@PostMapping
	public ResponseEntity<Void> receiveWebhook(
		@RequestBody StravaWebhookEvent event)
	{
		// Sofort antworten
		processEventAsync(event);
		return ResponseEntity.ok().build();
	}

	private void processEventAsync(StravaWebhookEvent event)
	{

		System.out.println("Strava Event erhalten:");
		System.out.println("Object Type : " + event.getObject_type());
		System.out.println("Aspect Type : " + event.getAspect_type());
		System.out.println("Object ID   : " + event.getObject_id());

		switch (event.getAspect_type())
		{
			case "create" -> handleCreate(event);
			case "update" -> handleUpdate(event);
			case "delete" -> handleDelete(event);
		}
	}

	private void handleCreate(StravaWebhookEvent event)
	{
		log.info("Activity {} wurde erstellt", event.getObject_id());
		// Activity über Strava API nachladen
		stravaService.importStravaActivityToDB(event.getObject_id());
	}

	private void handleUpdate(StravaWebhookEvent event)
	{
		log.info("Activity {} wurde aktualisiert", event.getObject_id());
		handleDelete(event);
		handleCreate(event);
	}

	private void handleDelete(StravaWebhookEvent event)
	{
		log.info("Activity {} wurde gelöscht", event.getObject_id());
		stravaService.deleteStravaActivityFromDB(event.getObject_id());
	}

}
