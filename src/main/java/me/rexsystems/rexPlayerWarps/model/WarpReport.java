package me.rexsystems.rexPlayerWarps.model;

import java.util.UUID;

public record WarpReport(long id, long warpId, UUID reporterId, String reporterName, String reason, long createdAt) {

    public WarpReport {
        reporterName = reporterName == null ? "" : reporterName;
        reason = reason == null ? "" : reason;
    }

    public WarpReport withId(long newId) {
        return new WarpReport(newId, warpId, reporterId, reporterName, reason, createdAt);
    }
}
