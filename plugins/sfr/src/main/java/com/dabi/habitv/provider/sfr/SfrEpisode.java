package com.dabi.habitv.provider.sfr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Typed DTO for the SFR video-listing JSON (fields we care about only).
 *
 * <p>SFR's catalog endpoint returns a list of objects with many fields; this
 * record captures the two habiTv actually consumes. Unknown fields are
 * ignored so upstream additions don't break parsing.</p>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SfrEpisode(@JsonProperty("title") String title, @JsonProperty("pageUrl") String pageUrl) {}
