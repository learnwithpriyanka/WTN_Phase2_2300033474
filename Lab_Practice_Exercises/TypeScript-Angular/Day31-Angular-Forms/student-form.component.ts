import { Component } from "@angular/core";
import { FormBuilder, Validators, ReactiveFormsModule } from "@angular/forms";
@Component({ selector:"app-student-form", standalone:true, imports:[ReactiveFormsModule],
  template:`<form [formGroup]="form" (ngSubmit)="submit()">
    <input formControlName="studentName" placeholder="Student Name"/>
    @if(form.get('studentName')?.touched && form.get('studentName')?.invalid){
      <small>Name is required (min 3 letters)</small>}
    <input formControlName="email" placeholder="Email"/>
    <input formControlName="marks" type="number" placeholder="Marks"/>
    <button [disabled]="form.invalid">Register</button></form>` })
export class StudentFormComponent {
  form=this.fb.group({
    studentName:["",[Validators.required,Validators.minLength(3)]],
    email:["",[Validators.required,Validators.email]],
    rollNumber:["",[Validators.required,Validators.pattern("^[0-9]{10}$")]],
    marks:[0,[Validators.min(0),Validators.max(100)]],
  });
  constructor(private fb: FormBuilder) {}
  submit(){ console.log("Submit to Spring Boot API", this.form.value); }
}
// Template-driven version uses ngModel + #form="ngForm" with the same validators as attributes.
