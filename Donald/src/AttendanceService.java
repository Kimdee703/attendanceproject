
import java.util.Map;

public interface AttendanceService {
    void markAttendance(String studentId, String date, String status);
    Map<String, String> getAttendanceForDate(String date);
    double getAttendancePercentage(String studentId);
}