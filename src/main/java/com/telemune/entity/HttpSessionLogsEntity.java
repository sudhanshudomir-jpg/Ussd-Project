package com.telemune.entity;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "http_session_logs")
public class HttpSessionLogsEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id; // primary key

	private String msisdn;

	private String shortcode;

	@Column(name = "number_of_item")
	private Integer numberOfItem;

	@Column(name = "status_code")
	private Integer statusCode;

	@Column(name = "start_time")
	private LocalDateTime startTime;

	@Column(name = "end_time")
	private LocalDateTime endTime;

	@Column(name = "server_id")
	private Integer serverId;

	public HttpSessionLogsEntity() {
		super();
		// TODO Auto-generated constructor stub
	}

	public HttpSessionLogsEntity(Long id, String msisdn, String shortcode, Integer numberOfItem, Integer statusCode,
			LocalDateTime startTime, LocalDateTime endTime, Integer serverId) {
		super();
		this.id = id;
		this.msisdn = msisdn;
		this.shortcode = shortcode;
		this.numberOfItem = numberOfItem;
		this.statusCode = statusCode;
		this.startTime = startTime;
		this.endTime = endTime;
		this.serverId = serverId;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getMsisdn() {
		return msisdn;
	}

	public void setMsisdn(String msisdn) {
		this.msisdn = msisdn;
	}

	public String getShortcode() {
		return shortcode;
	}

	public void setShortcode(String shortcode) {
		this.shortcode = shortcode;
	}

	public Integer getNumberOfItem() {
		return numberOfItem;
	}

	public void setNumberOfItem(Integer numberOfItem) {
		this.numberOfItem = numberOfItem;
	}

	public Integer getStatusCode() {
		return statusCode;
	}

	public void setStatusCode(Integer statusCode) {
		this.statusCode = statusCode;
	}

	public LocalDateTime getStartTime() {
		return startTime;
	}

	public void setStartTime(LocalDateTime startTime) {
		this.startTime = startTime;
	}

	public LocalDateTime getEndTime() {
		return endTime;
	}

	public void setEndTime(LocalDateTime endTime) {
		this.endTime = endTime;
	}

	public Integer getServerId() {
		return serverId;
	}

	public void setServerId(Integer serverId) {
		this.serverId = serverId;
	}

	@Override
	public String toString() {
		return "HttpSessionLogsEntity [id=" + id + ", msisdn=" + msisdn + ", shortcode=" + shortcode + ", numberOfItem="
				+ numberOfItem + ", statusCode=" + statusCode + ", startTime=" + startTime + ", endTime=" + endTime
				+ ", serverId=" + serverId + "]";
	}

}
