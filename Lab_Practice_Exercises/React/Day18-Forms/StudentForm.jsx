import {useState} from "react";
export default function StudentForm(){
  const [form,setForm]=useState({studentName:"",rollNumber:"",email:"",department:"CSE",gender:""});
  const [error,setError]=useState(""); const [submitted,setSubmitted]=useState(null);
  const change=e=>setForm({...form,[e.target.name]:e.target.value});
  const submit=e=>{e.preventDefault();
    if(!form.studentName||!form.rollNumber) return setError("Name and roll number are required");
    if(!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(form.email)) return setError("Enter a valid email");
    setError(""); setSubmitted(form);};
  return <form onSubmit={submit}>
    <input name="studentName" placeholder="Student Name" onChange={change}/>
    <input name="rollNumber" placeholder="Roll Number" onChange={change}/>
    <input name="email" placeholder="Email" onChange={change}/>
    <select name="department" onChange={change}><option>CSE</option><option>ECE</option><option>IT</option></select>
    <label><input type="radio" name="gender" value="Female" onChange={change}/> Female</label>
    <label><input type="radio" name="gender" value="Male" onChange={change}/> Male</label>
    {error&&<p style={{color:"red"}}>{error}</p>}<button>Register</button>
    {submitted&&<pre>{JSON.stringify(submitted,null,2)}</pre>}</form>;
}
