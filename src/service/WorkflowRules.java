package service;

import static model.ApplicationStatus.APPLIED;
import static model.ApplicationStatus.ELIGIBILITY_VERIFIED;
import static model.ApplicationStatus.INTERVIEWED;
import static model.ApplicationStatus.INTERVIEW_SCHEDULED;
import static model.ApplicationStatus.JOINED;
import static model.ApplicationStatus.OFFERED;
import static model.ApplicationStatus.REJECTED;
import static model.ApplicationStatus.SELECTED;
import static model.ApplicationStatus.SHORTLISTED;
import static model.ApplicationStatus.WITHDRAWN;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import model.ApplicationStatus;

/**
 * The recruitment workflow as data: which status may follow which.
 * Pure logic, no database, so it is easy to unit test.
 *
 * Main path: APPLIED -> SHORTLISTED -> INTERVIEW_SCHEDULED -> INTERVIEWED -> SELECTED -> OFFERED -> JOINED
 * (ELIGIBILITY_VERIFIED is an optional extra step after APPLIED.)
 * Any stage before JOINED can also end in REJECTED or WITHDRAWN.
 */
public final class WorkflowRules {

    private static final Map<ApplicationStatus, List<ApplicationStatus>> NEXT =
            new EnumMap<>(ApplicationStatus.class);

    static {
        NEXT.put(APPLIED,              Arrays.asList(ELIGIBILITY_VERIFIED, SHORTLISTED, REJECTED, WITHDRAWN));
        NEXT.put(ELIGIBILITY_VERIFIED, Arrays.asList(SHORTLISTED, REJECTED, WITHDRAWN));
        NEXT.put(SHORTLISTED,          Arrays.asList(INTERVIEW_SCHEDULED, REJECTED, WITHDRAWN));
        NEXT.put(INTERVIEW_SCHEDULED,  Arrays.asList(INTERVIEWED, REJECTED, WITHDRAWN));
        NEXT.put(INTERVIEWED,          Arrays.asList(INTERVIEW_SCHEDULED, SELECTED, REJECTED, WITHDRAWN));
        NEXT.put(SELECTED,             Arrays.asList(OFFERED, REJECTED, WITHDRAWN));
        NEXT.put(OFFERED,              Arrays.asList(JOINED, REJECTED, WITHDRAWN));
        NEXT.put(JOINED,               Collections.<ApplicationStatus>emptyList());
        NEXT.put(REJECTED,             Collections.<ApplicationStatus>emptyList());
        NEXT.put(WITHDRAWN,            Collections.<ApplicationStatus>emptyList());
    }

    private WorkflowRules() { }

    public static List<ApplicationStatus> nextStatuses(ApplicationStatus from) {
        return NEXT.get(from);
    }

    public static boolean canMove(ApplicationStatus from, ApplicationStatus to) {
        return NEXT.get(from).contains(to);
    }

    /** A final status has no next status. */
    public static boolean isFinal(ApplicationStatus status) {
        return NEXT.get(status).isEmpty();
    }
}
