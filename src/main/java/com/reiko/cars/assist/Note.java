package com.reiko.cars.assist;

/** Something a car's assists have to tell whoever's driving it: with a sound, a few words, or both. */
public enum Note {
    CRUISE_SET, CRUISE_RESUMED, CRUISE_OFF,
    /** It can't hold a speed as it is: too slow, or no engine to do it with, or the wrong gear. */
    CRUISE_CANT, CRUISE_TOO_SLOW,
    /** Whatever's ahead is more than it'll manage by itself; and it's going slower than its radar's good for. */
    BRAKE, OVER_TO_YOU,
    LANE_ON, LANE_OFF, LANE_LOST, CROSSED_LEFT, CROSSED_RIGHT, CHANGED_LANES, CANT_CHANGE,
    PARK_LOOKING, PARK_NONE, PARK_STARTED, PARK_NO_WAY, PARK_STOPPED, PARK_BLOCKED, PARKED, PARK_CANT, PARK_OFF
}
