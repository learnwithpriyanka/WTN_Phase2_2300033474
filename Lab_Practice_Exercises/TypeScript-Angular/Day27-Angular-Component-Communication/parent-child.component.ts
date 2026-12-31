import { Component, Input, Output, EventEmitter } from "@angular/core";
@Component({ selector:"app-student-card", standalone:true,
  template:`<div (click)="select.emit(student)">{{ student.name }} - {{ student.marks }}</div>` })
export class StudentCardComponent {
  @Input() student:any; @Output() select=new EventEmitter<any>();
}
@Component({ selector:"app-parent", standalone:true, imports:[StudentCardComponent],
  template:`@for(s of students; track s.id){
              <app-student-card [student]="s" (select)="selected=$event"></app-student-card>}
            <p>Selected: {{ selected?.name }}</p>` })
export class ParentComponent {
  students=[{id:1,name:"Priyanka",marks:92},{id:2,name:"Ravi",marks:78}]; selected:any;
}
