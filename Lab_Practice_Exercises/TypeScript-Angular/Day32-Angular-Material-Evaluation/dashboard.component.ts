// Angular Material dashboard outline (ng add @angular/material first).
// MatToolbar + MatSidenav for layout, MatTable + MatPaginator + MatSort for students,
// MatFormField/MatInput for search, MatButton for actions, MatDialog for add/edit.
// The Capstone frontend is implemented in React (allowed choice); this dashboard
// shows the equivalent Angular Material structure practised in the lab.
import { Component } from "@angular/core";
import { MatToolbarModule } from "@angular/material/toolbar";
import { MatTableModule } from "@angular/material/table";
import { MatPaginatorModule } from "@angular/material/paginator";
import { MatSortModule } from "@angular/material/sort";
import { MatButtonModule } from "@angular/material/button";
@Component({ selector:"app-dashboard", standalone:true,
  imports:[MatToolbarModule,MatTableModule,MatPaginatorModule,MatSortModule,MatButtonModule],
  template:`<mat-toolbar color="primary">Student Management Dashboard</mat-toolbar>
    <table mat-table [dataSource]="students" matSort>
      <ng-container matColumnDef="name"><th mat-header-cell *matHeaderCellDef mat-sort-header>Name</th>
        <td mat-cell *matCellDef="let s">{{ s.name }}</td></ng-container>
      <tr mat-header-row *matHeaderRowDef="columns"></tr>
      <tr mat-row *matRowDef="let row; columns: columns"></tr>
    </table><mat-paginator [pageSize]="5"></mat-paginator>` })
export class DashboardComponent {
  columns=["name"]; students=[{name:"Priyanka"},{name:"Ravi"}];
}
