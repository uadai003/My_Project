package com.example.allocation.exception;
import com.example.allocation.model.*;
import com.example.allocation.repository.*;
import com.example.allocation.dto.*;
import com.example.allocation.service.*;
import java.util.*; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import org.springframework.web.bind.MethodArgumentNotValidException; import org.springframework.web.server.ResponseStatusException; import org.springframework.dao.DataIntegrityViolationException;
@RestControllerAdvice public class ApiErrors {
 @ExceptionHandler(ResponseStatusException.class) ResponseEntity<?> status(ResponseStatusException e){return ResponseEntity.status(e.getStatusCode()).body(Map.of("message",Objects.toString(e.getReason(),"Request failed")));}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<?> validation(MethodArgumentNotValidException e){Map<String,String> fields=new LinkedHashMap<>();e.getBindingResult().getFieldErrors().forEach(f->fields.put(f.getField(),Objects.toString(f.getDefaultMessage(),"Invalid value")));return ResponseEntity.badRequest().body(Map.of("message","Validation failed","fields",fields));}
 @ExceptionHandler({DataIntegrityViolationException.class,org.springframework.dao.TransientDataAccessException.class}) ResponseEntity<?> conflict(){return ResponseEntity.status(409).body(Map.of("message","Database constraint conflict"));}
}

