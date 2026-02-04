package com.example.demo.controllerclasses;

import java.util.List;
import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dtoclasses.LoginResDTO;
import com.example.demo.dtoclasses.StudentDTO;
import com.example.demo.dtoclasses.StudentRegDTO;
import com.example.demo.dtoclasses.StudentReqDTO;
import com.example.demo.dtoclasses.StudentResDTO;
import com.example.demo.dtoclasses.StudentRespDTO;
import com.example.demo.entityclasses.StudentRegister;
import com.example.demo.security.JwtUtil;
import com.example.demo.serviceclasses.StudentService;

@RestController
@RequestMapping("/attendance")
public class StudentController {

	@Autowired
	StudentService service;
	
	@PostMapping("/register")
	public StudentResDTO register(@RequestBody StudentRegDTO reg)
	{
	     StudentRegister register=service.register(reg);
	     StudentResDTO res=new StudentResDTO();
	     if(register!=null)
	     {
	    	 res.setStatus("ok");
	    	 res.setMessage("Register Successfully");
	     }
	     else
	     {
	    	 res.setStatus("ERROR");
	    	 res.setMessage("Email or Phone Number Already Exists");
	     }
	     return res;
	}
	
	@PostMapping("/login")
	public LoginResDTO login(@RequestBody StudentRegDTO reg) 
	{

	    String token = service.login(reg);

	    LoginResDTO res = new LoginResDTO();

	    if (token == null) 
	    {
	        res.setStatus("ERROR");
	        res.setMessage("Invalid email or password");
	       
	    }
	    else
	    {
	    res.setStatus("OK");
	    res.setMessage("Login successful");
	    res.setToken(token);
	    }
	    return res;
	}
	
/*	@PostMapping("/login")
	public StudentResDTO login(@RequestBody StudentRegDTO reg)
	{
		
		 return service.login(reg);
		
	}
	
	*/
	@PostMapping("/login/{studentId}")
	public StudentResDTO login(@PathVariable Long studentId) {

	    StudentDTO dto = service.login(studentId);
	    StudentResDTO res = new StudentResDTO();

	    if (dto != null) 
	    {
	        res.setStatus("OK");
	        res.setMessage("Login successful");
	        res.setDto(dto);
	    } 
	    else 
	    {
	        res.setStatus("ERROR");
	        res.setMessage("Student already logged in today");
	    }

	    return res;
	}

	
	@PostMapping("/mark")
	public StudentResDTO markAttendance(@RequestBody StudentReqDTO req)
	{
		StudentDTO dto=service.markAttendance(req);
		StudentResDTO res=new StudentResDTO();
		 if (dto != null) 
		 {
		    res.setStatus("OK");
		    res.setMessage("Attendance marked successfully");
		    res.setDto(dto);
		 } 
		 else 
		 {
		    res.setStatus("ERROR");
		    res.setMessage("Unable to mark attendance");
		    res.setDto(dto);
		 }
		    return res;
	}
	

	
	@GetMapping("/getall")
	public StudentRespDTO getAllAttendance()
	{
	   List<StudentDTO> dto=service.getAllAttendance();
	   StudentRespDTO res=new StudentRespDTO();
	   
	   if(dto!=null)
	   {
	    res.setStatus("OK");
	    res.setMessage("Attendance list fetched successfully");
	    res.setDto(dto);
	   }
	   else
	   {
		   res.setStatus("Error");
		   res.setMessage("No Attendance List");
		   res.setDto(null);
	   }

	    return res;
	}
	
	@GetMapping("/get/{studentId}")
	public StudentRespDTO getAttendance(@PathVariable Long studentId)
	{
		List<StudentDTO> dto=service.getAttendance(studentId);
		StudentRespDTO res=new StudentRespDTO();
		
		if(dto.isEmpty())
		{
			res.setStatus("ERROR");
	        res.setMessage("No attendance found for studentId " + studentId);
			
		}
		else
		{
			res.setStatus("ok");
			res.setMessage("Attendance fetched for studentId " + studentId);
			res.setDto(dto);
		}
		return res;
	}
	
	@DeleteMapping("/delete/{studentId}")
	public StudentResDTO deleteAttendance(@PathVariable Long studentId)
	{
		StudentDTO dto=service.deleteAttendance(studentId);
		StudentResDTO res=new StudentResDTO();
		if(dto!=null)
		{
			 res.setStatus("OK");
			 res.setMessage("Attendance deleted successfully for studentId " + studentId);
			 res.setDto(dto);
		}
		else
		{
			 res.setStatus("ERROR");
		     res.setMessage(studentId + " id not found");
		}
		return res;
	}
	
	@PutMapping("/update-phone")
	public String updatePhonenumber(@RequestHeader("authorization") String authHeader,@RequestBody Map<String,String> map )
	{
		String token=authHeader.substring(7);
		String email=JwtUtil.extractEmail(token);
		String number1=map.get("number");
		
		return service.updateNumber(email,number1);
	}
	
	
	@GetMapping("/allstudents")
    public StudentRespDTO getExternalStudents() 
	{
    
		List<StudentDTO> dto=service.getAllStudentsFromService();
		StudentRespDTO res=new StudentRespDTO();
		if(dto!=null)
		{
			res.setStatus("ok");
			res.setMessage(" Student data fetched successfully");
			res.setDto(dto);
		}
		else
		{
			res.setStatus("Error");
			res.setMessage("Student data not found");
			res.setDto(null);
		}
		return res;
    }
	
	/*
	@PostMapping("/check/{studentId}")
	public StudentResDTO checkAttendance(@RequestBody StudentReqDTO req,@PathVariable Long studentId)
	{
		
		StudentDTO dto=service.checkAttendance(req, studentId);
		StudentResDTO res=new StudentResDTO();
		if(dto!=null)
		{
			res.setStatus("ok");
			res.setMessage("Mark Attendance Successfully");
			res.setDto(dto);
		}
		else
		{
			res.setStatus("Error");
			res.setMessage("Student not found for Id "+studentId);
		}
		
		return res;
	}
	*/
	
	@PostMapping("/check/{studentId}")
	public ResponseEntity<StudentResDTO> checkAttendance(@RequestBody StudentReqDTO req,@PathVariable Long studentId) 
	{

	    StudentDTO dto = service.checkAttendance(req, studentId);

	    StudentResDTO res = new StudentResDTO();

	    if (dto == null) 
	    {
	        res.setStatus("ERROR");
	        res.setMessage("Student not found for Id " + studentId);
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(res);
	    }

	    
	    if ("Student service is down".equalsIgnoreCase(dto.getStatus())) 
	    {

	        res.setStatus("FAILED");
	        res.setMessage("Student service unavailable");
	        res.setDto(dto);

	        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(res);
	    }

	   
	    res.setStatus("OK");
	    res.setMessage("Mark Attendance Successfully");
	    res.setDto(dto);

	    return ResponseEntity.ok(res);
	}

}
