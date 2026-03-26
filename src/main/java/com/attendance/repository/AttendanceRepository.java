package com.attendance.repository;

import com.attendance.entity.Attendance;
import com.attendance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByUser(User user);
    List<Attendance> findByDate(LocalDate date);
    List<Attendance> findByUserId(Long userId);
    Optional<Attendance> findByUserAndDate(User user, LocalDate date);
    List<Attendance> findAllByOrderByDateDesc();
    List<Attendance> findByUserOrderByDateDesc(User user);
}
