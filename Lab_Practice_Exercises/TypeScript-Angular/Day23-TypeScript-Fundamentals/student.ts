interface Person { name: string; greet(): string; }
class Student implements Person {
  constructor(public name: string, public rollNumber: string,
              public department: string, public marks: number) {}
  greet(): string { return `Hello, I am ${this.name}`; }
  result(): string { return this.marks >= 40 ? "Pass" : "Fail"; }
}
class ScholarshipStudent extends Student {
  constructor(name:string, roll:string, dept:string, marks:number, public scholarship:number){
    super(name, roll, dept, marks); }
  details(): string { return `${this.name} - scholarship Rs.${this.scholarship}`; }
}
const students: Student[] = [
  new Student("Priyanka","2300033474","CSE",92),
  new ScholarshipStudent("Asha","2300033401","CSE",95,10000),
];
for (const s of students) console.log(s.greet(), s.department, s.marks, s.result());
