package org.pirate.sportwebserver.controller;

import org.pirate.sportwebserver.dto.strava.ActivityStreams;
import org.pirate.sportwebserver.dto.strava.StravaActivity;
import org.pirate.sportwebserver.dto.strava.StravaTrackPoint;
import org.pirate.sportwebserver.service.ActivityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ActivityController
{
	private static final Logger log = LoggerFactory.getLogger(ActivityController.class);
	@Autowired
	private ActivityService activityService;

	/**
	 *
	 */
	@GetMapping("/activities")
	public ResponseEntity<List<StravaActivity>> getActivities(
		@RequestParam(required = false) LocalDate vonDatum,
		@RequestParam(required = false) LocalDate bisDatum,
		@RequestParam(required = false) String sportart,
		@RequestParam(required = false) String textfilter)
	{
		log.info("GET: /api/activities ({},{},{},{}", vonDatum, bisDatum, sportart, textfilter);

		List<StravaActivity> activities = activityService.getActivities(vonDatum, bisDatum, sportart, textfilter);
		if (activities.isEmpty())
		{
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}

		return ResponseEntity.ok(activities);
	}

	/**
	 * Tour nach ID abrufen
	 */
	@GetMapping("/activity/{tourId}")
	public ResponseEntity<StravaActivity> getTourById(@PathVariable long tourId)
	{
		log.info("GET: /api/activity/{}", tourId);
		StravaActivity activity = activityService.getActivityById(tourId);
		if (activity == null)
		{
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}

		return ResponseEntity.ok(activity);
	}

	@GetMapping("/trackpoints/{activityid}")
	public ResponseEntity<List<StravaTrackPoint>> getTrackpointsByActivityId(@PathVariable long activityid)
	{
		log.info("GET: /api/trackpoints/{}", activityid);
		List<StravaTrackPoint> trackpoints = activityService.getTrackpointsByActivityId(activityid);
		if (trackpoints.isEmpty())
		{
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}
		return ResponseEntity.ok(trackpoints);
	}


	/**
	 * Tour nach ID abrufen
	 */
	@GetMapping("/activitystream/{tourId}")
	public ResponseEntity<ActivityStreams> getActivityStreamById(@PathVariable long tourId)
	{
		log.info("GET: /api/activitystream/{}", tourId);
		ActivityStreams activityStream = activityService.getActivityStreamById(tourId);
		if (activityStream == null)
		{
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}

		return ResponseEntity.ok(activityStream);
	}

	@GetMapping("/lastupdate")
	public ResponseEntity<Map<String, Object>> getLastUpdate()
	{
		log.info("GET: /api/lastupdate");
		return ResponseEntity.ok(activityService.getLastUpdate());
	}

}
