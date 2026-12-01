package org.pirate.sportwebserver.dto.strava;

import java.util.Map;

public class StravaWebhookEvent
{
	private String object_type;
	private Long object_id;
	private String aspect_type;
	private Map<String, Object> updates;
	private Long owner_id;
	private Integer subscription_id;
	private Long event_time;

	public String getObject_type()
	{
		return object_type;
	}

	public void setObject_type(String object_type)
	{
		this.object_type = object_type;
	}

	public Long getObject_id()
	{
		return object_id;
	}

	public void setObject_id(Long object_id)
	{
		this.object_id = object_id;
	}

	public String getAspect_type()
	{
		return aspect_type;
	}

	public void setAspect_type(String aspect_type)
	{
		this.aspect_type = aspect_type;
	}

	public Map<String, Object> getUpdates()
	{
		return updates;
	}

	public void setUpdates(Map<String, Object> updates)
	{
		this.updates = updates;
	}

	public Long getOwner_id()
	{
		return owner_id;
	}

	public void setOwner_id(Long owner_id)
	{
		this.owner_id = owner_id;
	}

	public Integer getSubscription_id()
	{
		return subscription_id;
	}

	public void setSubscription_id(Integer subscription_id)
	{
		this.subscription_id = subscription_id;
	}

	public Long getEvent_time()
	{
		return event_time;
	}

	public void setEvent_time(Long event_time)
	{
		this.event_time = event_time;
	}
}
