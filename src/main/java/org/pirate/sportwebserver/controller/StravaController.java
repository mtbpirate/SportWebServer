package org.pirate.sportwebserver.controller;

import org.pirate.sportwebserver.dto.strava.*;
import org.pirate.sportwebserver.service.StravaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/strava")
public class StravaController
{
	private static final Logger log = LoggerFactory.getLogger(StravaController.class);

	@Autowired
	private StravaService stravaService;

	@GetMapping("/authorize")
	public RedirectView authorize()
	{
		String url = stravaService.getAuthorizationUrl();
		log.info("Redirecting to Strava authorize: {}", url);
		RedirectView x = new RedirectView(url);

		return x;
	}

	@GetMapping("/callback")
	public ResponseEntity<?> callback(@RequestParam(name = "code", required = false) String code, @RequestParam(name = "error", required = false) String error)
	{
		if (error != null)
		{
			log.warn("Strava returned error: {}", error);
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", error));
		}
		if (code == null)
		{
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "missing code"));
		}
		try
		{
			StravaToken token = stravaService.exchangeCodeForToken(code);
			return ResponseEntity.ok(token);
		}
		catch (Exception e)
		{
			log.error("Failed to exchange code for token", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(Map.of("error", e.getMessage()));
		}
	}

	@GetMapping("/activities")
	public ResponseEntity<?> activities(@RequestParam(name = "page", required = false, defaultValue = "1") int page, @RequestParam(name = "per_page", required = false, defaultValue = "30") int perPage)
	{
		try
		{
			List<StravaActivity> activities = stravaService.getActivities(page, perPage);
			return ResponseEntity.ok(activities);
		}
		catch (Exception e)
		{
			log.error("Failed to get activities", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
		}
	}

	@GetMapping("/token/status")
	public ResponseEntity<?> tokenStatus()
	{
		StravaToken token = stravaService.getCurrentToken();
		if (token == null)
			return ResponseEntity.ok(Map.of("authenticated", false));
		return ResponseEntity.ok(token);
	}

	@GetMapping("/activity/{id}")
	public ResponseEntity<?> getActivity(@PathVariable(name = "id") long activityId)
	{
		try
		{
			StravaActivity activity = stravaService.getActivityById(activityId);
			return ResponseEntity.ok(activity);
		}
		catch (Exception e)
		{
			log.error("Failed to get activity with ID {}", activityId, e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
		}
	}

	@GetMapping("/trackpoints/{id}")
	public ResponseEntity<?> getTrackpoints(@PathVariable(name = "id") long activityId)
	{
		try
		{
			List<StravaTrackPoint> trackpoints = stravaService.getActivityStream(activityId);
			return ResponseEntity.ok(trackpoints);
		}
		catch (Exception e)
		{
			log.error("Failed to get trackpoints with ID {}", activityId, e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
		}
	}

	@GetMapping("/athlete/{id}")
	public ResponseEntity<?> getAthlete(@PathVariable(name = "id") long athleteId)
	{
		try
		{
			StravaAthlete athlete = stravaService.getAthlete(athleteId);
			return ResponseEntity.ok(athlete);
		}
		catch (Exception e)
		{
			log.error("Failed to get athlete with ID {}", athleteId, e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
		}
	}

	@GetMapping("/createwebhook")
	public ResponseEntity<?> createWebhook()
	{
		try
		{
			List<StravaWebhook> webhooks = stravaService.getActivWebhooks();
			if (webhooks.isEmpty())
			{
				log.info("No active webhooks found, creating a new one.");
			}
			else
			{
				log.info("Active webhooks already exist: {}", webhooks);
				return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Active webhook already exists"));
			}

			StravaWebhook webhook = stravaService.createWebhook();
			return ResponseEntity.ok(webhook);
		}
		catch (Exception e)
		{
			log.error("Failed to create webhook", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
		}
	}

	@GetMapping("/activewebhooks")
	public ResponseEntity<?> getActiveWebhooks()
	{
		try
		{
			List<StravaWebhook> webhooks = stravaService.getActivWebhooks();
			return ResponseEntity.ok(webhooks);
		}
		catch (Exception e)
		{
			log.error("Failed to get active webhooks", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
		}
	}

	@GetMapping("/deleteallactivewebhooks")
	public ResponseEntity<?> deleteActiveWebhooks()
	{
		try
		{
			List<StravaWebhook> webhooks = stravaService.getActivWebhooks();
			for (StravaWebhook webhook : webhooks)
			{
				stravaService.deleteWebhook(webhook.getId());
			}
			return ResponseEntity.ok(Map.of("deleted", webhooks.size()));
		}
		catch (Exception e)
		{
			log.error("Failed to delete active webhooks", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
		}
	}

}