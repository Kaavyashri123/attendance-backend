package com.attendance.service;

import com.attendance.dto.AttendanceRequest;
import com.attendance.entity.Attendance;
import com.attendance.entity.User;
import com.attendance.repository.AttendanceRepository;
import com.attendance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private Map<String, Object> toMap(Attendance a) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", a.getId());
        map.put("date", a.getDate().toString());
        map.put("status", a.getStatus().name());
        map.put("checkInTime", a.getCheckInTime() != null ? a.getCheckInTime().toString() : null);
        map.put("checkOutTime", a.getCheckOutTime() != null ? a.getCheckOutTime().toString() : null);
        map.put("notes", a.getNotes());
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id", a.getUser().getId());
        userMap.put("name", a.getUser().getName());
        map.put("user", userMap);
        map.put("userName", a.getUser().getName());
        return map;
    }

    public Map<String, Object> markAttendance(AttendanceRequest request) {
        User user = getCurrentUser();
        LocalDate date = request.getDate();

        // Prevent duplicate for same day
        attendanceRepository.findByUserAndDate(user, date).ifPresent(existing -> {
            throw new RuntimeException("Attendance already marked for " + date);
        });

        Attendance attendance = Attendance.builder()
                .user(user)
                .date(date)
                .status(Attendance.Status.valueOf(request.getStatus().toUpperCase()))
                .checkInTime(request.getCheckInTime())
                .checkOutTime(request.getCheckOutTime())
                .notes(request.getNotes())
                .build();

        Attendance saved = attendanceRepository.save(attendance);
        return toMap(saved);
    }

    public List<Map<String, Object>> getMyAttendance() {
        User user = getCurrentUser();
        List<Attendance> list = attendanceRepository.findByUserOrderByDateDesc(user);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Attendance a : list) result.add(toMap(a));
        return result;
    }

    public List<Map<String, Object>> getAllAttendance() {
        List<Attendance> list = attendanceRepository.findAllByOrderByDateDesc();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Attendance a : list) result.add(toMap(a));
        return result;
    }

    public List<Map<String, Object>> getAttendanceByDate(LocalDate date) {
        List<Attendance> list = attendanceRepository.findByDate(date);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Attendance a : list) result.add(toMap(a));
        return result;
    }

    public List<Map<String, Object>> getAttendanceByUser(Long userId) {
        List<Attendance> list = attendanceRepository.findByUserId(userId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Attendance a : list) result.add(toMap(a));
        return result;
    }
}
