import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import java.awt.event.*;
import java.util.List;


class AttendanceManager implements AttendanceService {
    // records: studentId -> (date -> status)
    private Map<String, Map<String, String>> records = new HashMap<>();
    private List<String> allDates = new ArrayList<>();

    public void addDate(String date) {
        if (!allDates.contains(date)) allDates.add(date);
    }

    @Override

    public void markAttendance(String studentId, String date, String status) {
        records.computeIfAbsent(studentId, k -> new HashMap<>()).put(date, status);
    }

    @Override
    public Map<String, String> getAttendanceForDate(String date) {
        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, Map<String, String>> entry : records.entrySet()) {
            String status = entry.getValue().getOrDefault(date, "—");
            result.put(entry.getKey(), status);
        }
        return result;
    }

    @Override
    public double getAttendancePercentage(String studentId) {
        Map<String, String> studentRecords = records.get(studentId);
        if (studentRecords == null || allDates.isEmpty()) return 0.0;
        long present = studentRecords.values().stream()
                .filter(s -> s.equals("Present")).count();
        long total = allDates.stream()
                .filter(d -> studentRecords.containsKey(d)).count();
        return total == 0 ? 0.0 : (present * 100.0 / total);
    }

    public List<String> getAllDates() { return allDates; }
    public Map<String, Map<String, String>> getAllRecords() { return records; }
}
