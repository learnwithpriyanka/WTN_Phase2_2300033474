export default function Welcome(){
  const student={name:"Priyanka",roll:"2300033474",department:"CSE"};
  return <div><h1>Welcome to Student Management System</h1>
    <p>{student.name} | Roll: {student.roll} | {student.department}</p></div>;
}
