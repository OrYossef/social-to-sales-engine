package com.dreamisland.socialsales.service;

/**
 * Processes a stored social event. Phase 1 only moves the status; the agent pipeline plugs in here in phase 3.
 */
public interface EventProcessor {

    void process(Long socialEventId);
}
