package com.dreamisland.socialsales.dto;

/**
 * @param received   comments found in the payload
 * @param accepted   comments stored for processing
 * @param duplicates comments skipped because they were already seen
 */
public record IngestionResult(int received, int accepted, int duplicates) {
}
