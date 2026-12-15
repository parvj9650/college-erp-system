package erpsystem.model;

import erpsystem.AppException;
import erpsystem.security.Validator;

import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

/** One weekly class of a course. */
public record ClassTiming(int id, String courseCode, String courseName, String day,
                          LocalTime start, LocalTime end, String room) {
    public static final List<String> DAYS =
            List.of("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday");

    public static final Comparator<ClassTiming> WEEK_ORDER =
            Comparator.comparingInt((ClassTiming timing) -> DAYS.indexOf(timing.day()))
                    .thenComparing(ClassTiming::start);

    /** Checks what the admin typed. */
    public static ClassTiming fromForm(String day, String start, String end, String room) throws AppException {
        LocalTime startTime = Validator.time("Start time", start);
        LocalTime endTime = Validator.time("End time", end);
        if (!DAYS.contains(day)) {
            throw new AppException("Choose a day.");
        }
        if (!endTime.isAfter(startTime)) {
            throw new AppException("End time must be after the start time.");
        }
        return new ClassTiming(0, null, null, day, startTime, endTime, Validator.text("Room", room, 50));
    }
}
