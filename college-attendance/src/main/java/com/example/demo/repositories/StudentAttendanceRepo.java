package com.example.demo.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entityclasses.StudentAttendance;
import com.example.demo.entityclasses.StudentRegister;

public interface StudentAttendanceRepo extends JpaRepository<StudentAttendance, Long> 
{
    
	 List<StudentAttendance> findByStudentId(Long studentId);
	 long deleteByStudentId(Long studentId);
	List<StudentAttendance> findByStudentIdAndDate(Long studentId, LocalDate today);
	
}
