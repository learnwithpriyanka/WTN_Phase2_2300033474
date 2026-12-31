import { Routes } from "@angular/router";
import { HttpClient } from "@angular/common/http"; import { Injectable } from "@angular/core";
import { Observable } from "rxjs";
export const routes: Routes = [
  { path:"home", loadComponent:()=>import("./home.component").then(m=>m.HomeComponent) },
  { path:"students", loadComponent:()=>import("./student-list.component").then(m=>m.StudentListComponent) },
  { path:"students/:id", loadComponent:()=>import("./student-details.component").then(m=>m.StudentDetailsComponent) },
  { path:"add-student", loadComponent:()=>import("./student-form.component").then(m=>m.StudentFormComponent) },
  { path:"", redirectTo:"home", pathMatch:"full" },
];
@Injectable({ providedIn:"root" })
export class StudentApiService {
  private base="http://localhost:8080/api/students"; // through API Gateway
  constructor(private http: HttpClient) {}
  getStudents(): Observable<any[]> { return this.http.get<any[]>(this.base); }
  // Component sets loading=true before subscribe, error message in the error callback.
}
