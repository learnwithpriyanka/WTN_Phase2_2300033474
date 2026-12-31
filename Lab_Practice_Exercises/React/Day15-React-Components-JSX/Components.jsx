export const Header=()=><header><h2>Student Management</h2></header>;
export const Footer=()=><footer>WTN Phase 2 - Roll 2300033474</footer>;
export function StudentCard({student}){
  return <div className="card"><h3>{student.studentName}</h3>
    <p>{student.department} | Marks: {student.marks}</p></div>;}
export function StudentList({students}){
  return <div>{students.map(s=><StudentCard key={s.studentId} student={s}/>)}</div>;}
export const sampleStudents=[1,2,3,4,5].map(i=>({studentId:i,studentName:"Student "+i,department:"CSE",marks:70+i}));
