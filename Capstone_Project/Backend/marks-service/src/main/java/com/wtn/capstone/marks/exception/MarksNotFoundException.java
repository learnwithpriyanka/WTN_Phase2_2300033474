package com.wtn.capstone.marks.exception;
public class MarksNotFoundException extends RuntimeException {
    public MarksNotFoundException(Long id){ super("Marks record not found with id: "+id); }
}
