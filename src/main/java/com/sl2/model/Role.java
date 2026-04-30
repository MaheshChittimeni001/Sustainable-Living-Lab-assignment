package com.sl2.model;

/**
 * Enumeration of user roles in the SL2 system.
 * Each role has specific permissions and access levels.
 */
public enum Role {
    /**
     * Student - Can view sessions, track progress, and access learning materials.
     * Cannot create sessions or view institution-level summaries.
     */
    STUDENT,
    
    /**
     * Trainer - Can create sessions, manage batches, generate invite links.
     * Cannot view institution-level summaries.
     */
    TRAINER,
    
    /**
     * Institution - Can view all data, manage trainers and students, view summaries.
     * Highest level of institutional access.
     */
    INSTITUTION,
    
    /**
     * Programme Manager - Can manage programmes, view all data, create sessions.
     * Has overview of multiple institutions.
     */
    PROGRAMME_MANAGER,
    
    /**
     * Monitoring Officer - Can view data for monitoring purposes only.
     * Cannot create sessions or modify any data.
     */
    MONITORING_OFFICER
}
