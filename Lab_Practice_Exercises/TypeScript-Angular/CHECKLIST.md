# TypeScript and Angular · 10 topics, 52 exercises

[Lab index](../README.md) · Student Management System · Exercise numbers restart under each topic.

## A01 · TypeScript fundamentals

- [x] 1. Install TypeScript and verify the compiler.
- [x] 2. Practice variables, types, arrays, functions, loops and conditions.
- [x] 3. Create a `Student` class with properties, constructor and methods.
- [x] 4. Demonstrate inheritance.
- [x] 5. Define and implement interfaces.
- [x] 6. Build and display an array of student objects.

## A02 · Angular CLI and project setup

- [x] 1. Install Node.js and Angular CLI.
- [x] 2. Create and run `student-angular-app` with `ng new` and `ng serve`.
- [x] 3. Explain `src`, `app`, `assets`, `angular.json`, `package.json` and `main.ts`.
- [x] 4. Create Header, Footer, Home and Student components.

## A03 · Components and data binding

- [x] 1. Create `StudentComponent`.
- [x] 2. Display values through interpolation.
- [x] 3. Implement property binding.
- [x] 4. Implement event binding.
- [x] 5. Use `ngModel` for two-way binding.
- [x] 6. Combine the examples in a Student Profile page.

## A04 · Directives and pipes

- [x] 1. Practice `@if`, `@for` and `@switch`.
- [x] 2. Explain `*ngIf`, `*ngFor` and `*ngSwitch`.
- [x] 3. Apply `ngClass` and `ngStyle`.
- [x] 4. Format values with uppercase, lowercase, date, currency and decimal pipes.
- [x] 5. Filter a student list by department.

## A05 · Nested components and communication

- [x] 1. Create parent and child components.
- [x] 2. Pass student data into the child using `@Input`.
- [x] 3. Emit a selection to the parent using `@Output` and `EventEmitter`.
- [x] 4. Build a reusable `StudentCard`.
- [x] 5. Display several cards in the parent component.

## A06 · Lifecycle methods

- [x] 1. Trace `ngOnChanges`, `ngOnInit`, `ngDoCheck`, the content/view initialization and check hooks, and `ngOnDestroy`.
- [x] 2. Load student records in `ngOnInit`.
- [x] 3. Track input changes in `ngOnChanges`.
- [x] 4. Release resources in `ngOnDestroy`.
- [x] 5. Use console output to verify hook order.

## A07 · Services and dependency injection

- [x] 1. Create `StudentService`.
- [x] 2. Move the student data out of `StudentComponent` into the service.
- [x] 3. Inject the service into the component.
- [x] 4. Implement `getStudents`, `getStudentById`, `addStudent`, `updateStudent` and `deleteStudent`.
- [x] 5. Explain how Angular resolves the service dependency.

## A08 · Routing and REST APIs

- [x] 1. Add `/home`, `/students`, `/students/:id` and `/add-student` routes.
- [x] 2. Connect `RouterLink` and `RouterOutlet`.
- [x] 3. Read an ID from a dynamic route.
- [x] 4. Use `HttpClient` to call Spring Boot endpoints.
- [x] 5. Display MySQL-backed student data from the API.
- [x] 6. Handle loading and failures.

## A09 · Forms

- [x] 1. Create a template-driven student registration form.
- [x] 2. Build its reactive counterpart.
- [x] 3. Apply required, minimum length, email, pattern, minimum and maximum validation.
- [x] 4. Show field-specific validation messages.
- [x] 5. Submit valid input to Spring Boot.

## A10 · Angular Material and evaluation

- [x] 1. Install Angular Material.
- [x] 2. Use toolbar, sidenav, table, paginator, sort, form field, input, button and dialog components.
- [x] 3. Build a Student Management Dashboard.
- [x] 4. Connect all CRUD operations to REST endpoints.
- [x] 5. Finish the Angular mini-project and demonstrate the dashboard.
