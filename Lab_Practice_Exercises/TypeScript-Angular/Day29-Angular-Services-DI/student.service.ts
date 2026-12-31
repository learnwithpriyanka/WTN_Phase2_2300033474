import { Injectable } from "@angular/core";
export interface Student { id:number; name:string; department:string; marks:number; }
@Injectable({ providedIn:"root" })
export class StudentService {
  private students: Student[]=[{id:1,name:"Priyanka",department:"CSE",marks:92}];
  getStudents(){ return this.students; }
  getStudentById(id:number){ return this.students.find(s=>s.id===id); }
  addStudent(s:Student){ this.students.push(s); }
  updateStudent(s:Student){ const i=this.students.findIndex(x=>x.id===s.id);
    if(i>=0) this.students[i]=s; }
  deleteStudent(id:number){ this.students=this.students.filter(s=>s.id!==id); }
}
// Component injects it: constructor(private studentService: StudentService) {}
