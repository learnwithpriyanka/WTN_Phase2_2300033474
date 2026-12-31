import { Component } from "@angular/core";
import { CommonModule } from "@angular/common"; import { FormsModule } from "@angular/forms";
@Component({ selector:"app-student-list", standalone:true, imports:[CommonModule,FormsModule],
  template:`
    <select [(ngModel)]="dept"><option value="">All</option><option>CSE</option><option>ECE</option></select>
    @for (s of filtered(); track s.id) {
      <p [ngClass]="{topper:s.marks>=90}" [ngStyle]="{color:s.marks>=40?'green':'red'}">
        {{ s.name | uppercase }} - {{ s.marks | number:'1.1-1' }} - {{ s.fee | currency:'INR' }}
        - {{ s.joined | date:'dd/MM/yyyy' }}</p>
    } @empty { <p>No students found</p> }` })
export class StudentListComponent {
  dept=""; students=[{id:1,name:"Priyanka",department:"CSE",marks:92,fee:50000,joined:new Date()},
                     {id:2,name:"Ravi",department:"ECE",marks:78,fee:45000,joined:new Date()}];
  filtered(){ return this.dept?this.students.filter(s=>s.department===this.dept):this.students; }
}
