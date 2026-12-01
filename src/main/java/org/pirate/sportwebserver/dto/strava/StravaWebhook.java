package org.pirate.sportwebserver.dto.strava;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.time.Instant;

/** DTO für eine aktive Strava-Push-Subscription (Webhook). */
public class StravaWebhook implements Serializable
{
	private static final long serialVersionUID = 1L;

	private Long id;

	@JsonProperty("application_id")
	private Long applicationId;

	@JsonProperty("callback_url")
	private String callbackUrl;

	@JsonProperty("resource_state")
	private Integer resourceState;

	@JsonProperty("created_at")
	private Instant createdAt;

	@JsonProperty("updated_at")
	private Instant updatedAt;

	public StravaWebhook()
	{
	}

	public Long getId()
	{
		return id;
	}

	public void setId(Long id)
	{
		this.id = id;
	}

	public Long getApplicationId()
	{
		return applicationId;
	}

	public void setApplicationId(Long applicationId)
	{
		this.applicationId = applicationId;
	}

	public String getCallbackUrl()
	{
		return callbackUrl;
	}

	public void setCallbackUrl(String callbackUrl)
	{
		this.callbackUrl = callbackUrl;
	}

	public Integer getResourceState()
	{
		return resourceState;
	}

	public void setResourceState(Integer resourceState)
	{
		this.resourceState = resourceState;
	}

	public Instant getCreatedAt()
	{
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt)
	{
		this.createdAt = createdAt;
	}

	public Instant getUpdatedAt()
	{
		return updatedAt;
	}

	public void setUpdatedAt(Instant updatedAt)
	{
		this.updatedAt = updatedAt;
	}
}
