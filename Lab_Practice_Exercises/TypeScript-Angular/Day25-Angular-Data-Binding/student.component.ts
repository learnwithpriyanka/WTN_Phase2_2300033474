import { Component } from "@angular/core"; import { FormsModule } from "@angular/forms";
@Component({ selector:"app-student", standalone:true, imports:[FormsModule],
  template:`
    <h3>{{ studentName }}</h3>                       <!-- interpolation -->
    <img [src]="photoUrl" alt="student"/>            <!-- property binding -->
    <button (click)="showMarks()">Show Marks</button> <!-- event binding -->
    <input [(ngModel)]="studentName"/>               <!-- two-way binding -->
    <p *ngIf="visible">Marks: {{ marks }}</p>` })
export class StudentComponent {
  studentName="Priyanka"; marks=92; photoUrl="assets/student.png"; visible=false;
  showMarks(){ this.visible=true; }
}
