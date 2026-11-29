package com.example.task_planner_backend.constants;

public final class TaskMessages {

    private TaskMessages() {}

    public static final String TITLE_REQUIRED     = "Title is required";
    public static final String TITLE_MAX          = "Title must be at most 150 characters";
    public static final String DESCRIPTION_MAX    = "Description must be at most 5000 characters";
    public static final String ASSIGNEE_MAX       = "Assignee must be at most 100 characters";
    public static final String COLOR_FORMAT       = "Color must be in #RRGGBB format";
    public static final String DATE_RANGE_INVALID = "End date cannot be before start date";
    public static final String POSITION_NEGATIVE  = "Position cannot be negative";
    public static final String NOT_FOUND          = "Task not found: ";
}
