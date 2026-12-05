package org.pirate.sportwebserver.controller;

import org.pirate.sportwebserver.service.DbConnectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ha")
public class HomeAssistantController
{
	private static final Logger log = LoggerFactory.getLogger(HomeAssistantController.class);

	@Autowired
	private DbConnectionService connectionService;

	@GetMapping("/radfahrstat")
	public ResponseEntity<Map<String, Object>> getRadfahrstat()
	{
		log.info("GET: /ha/radfahrstat");

		Map<String, Object> response = new HashMap<>();
		try
		{
			String sql = "SELECT \n" +
				"round(SUM(TOTAL_ELEVATION_GAIN)) AS ELEVATION,\n" +
				"round(SUM(DISTANCE)/1000.0,1) AS DISTANCE,\n" +
				"round(sum(ELAPSED_TIME/3600.0),2) AS DAUER,\n" +
				"(SELECT round(SUM(DISTANCE)/1000.0,1) FROM STRAVA_ACTIVITY WHERE YEAR(START_DATE_LOCAL) = YEAR(CURDATE() ))AS DISTANCEJAHR,\n" +
				"(SELECT round(SUM(TOTAL_ELEVATION_GAIN),0) FROM STRAVA_ACTIVITY WHERE YEAR(START_DATE_LOCAL) = YEAR(CURDATE() ))AS ELEVATIONJAHR,\n" +
				"(SELECT round(SUM(DISTANCE)/1000.0,1) FROM STRAVA_ACTIVITY \n" +
				" WHERE YEAR(START_DATE_LOCAL) = YEAR(CURDATE()) AND MONTH(START_DATE_LOCAL) = MONTH(CURDATE())  )AS DISTANCEMONAT,\n" +
				"(SELECT round(SUM(TOTAL_ELEVATION_GAIN),0) FROM STRAVA_ACTIVITY \n" +
				" WHERE YEAR(START_DATE_LOCAL) = YEAR(CURDATE()) AND MONTH(START_DATE_LOCAL) = MONTH(CURDATE())   )AS ELEVATIONMONAT \n" +
				"FROM STRAVA_ACTIVITY	";

			List<Map<String, Object>> results = connectionService.executeQuery(sql);
			if (!results.isEmpty())
			{
				Map<String, Object> row = results.get(0);

				response.put("elevation", ((Number) row.get("ELEVATION")).longValue());
				response.put("distance", ((Number) row.get("DISTANCE")).floatValue());
				response.put("duration", ((Number) row.get("DAUER")).floatValue());
				response.put("elevationjahr", ((Number) row.get("ELEVATIONJAHR")).longValue());
				response.put("distancejahr", ((Number) row.get("DISTANCEJAHR")).floatValue());
				response.put("elevationmonat", ((Number) row.get("ELEVATIONMONAT")).longValue());
				response.put("distancemonat", ((Number) row.get("DISTANCEMONAT")).floatValue());
			}
			else
			{
				log.warn("No results returned from query");
				throw new RuntimeException();
			}

		}
		catch (Exception e)
		{
			log.error("Error executing query", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
		}

		return ResponseEntity.ok(response);
	}

}
