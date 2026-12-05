package be.wacken.planner.application.planning.api;

import be.wacken.planner.application.SharedSchedule;

/** Schedule generation consumes festival intent, never overall or performance opinions. */
@FunctionalInterface
public interface GroupPlanning { SharedSchedule generate(); }
