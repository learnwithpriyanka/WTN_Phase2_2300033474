// Connect React to Spring Boot through the API Gateway (port 8080).
const BASE="http://localhost:8080";
export async function getStudents(token){
  const res=await fetch(`${BASE}/api/students`,{headers:{Authorization:`Bearer ${token}`}});
  if(!res.ok) throw new Error("Failed to load students: "+res.status);
  return res.json();
}
export async function createStudent(student,token){
  const res=await fetch(`${BASE}/api/students`,{method:"POST",
    headers:{"Content-Type":"application/json",Authorization:`Bearer ${token}`},
    body:JSON.stringify(student)});
  if(!res.ok) throw new Error("Failed to create student: "+res.status);
  return res.json();
}
// In the component: useState for loading/error, useEffect to call getStudents(),
// show "Loading..." while waiting and the error message on failure.
