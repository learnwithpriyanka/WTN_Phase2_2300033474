import {useState} from "react";
export function Counter(){const [c,setC]=useState(0);
  return <div><p>Count: {c}</p><button onClick={()=>setC(c+1)}>Increment</button></div>;}
export function MarksCalculator(){const [marks,setMarks]=useState("");
  const list=marks.split(",").map(Number).filter(n=>!Number.isNaN(n));
  const total=list.reduce((a,b)=>a+b,0); const avg=list.length?total/list.length:0;
  return <div><input value={marks} onChange={e=>setMarks(e.target.value)} placeholder="80,90,75"/>
    <p>Total: {total} | Average: {avg.toFixed(2)} | {avg>=40?"Pass":"Fail"}</p></div>;}
export function StudentSearch({students}){const [q,setQ]=useState("");
  const result=students.filter(s=>s.studentName.toLowerCase().includes(q.toLowerCase()));
  return <div><input value={q} onChange={e=>setQ(e.target.value)} placeholder="Search student"/>
    {result.map(s=><p key={s.studentId}>{s.studentName}</p>)}</div>;}
