import {useEffect,useRef,useState} from "react";
export default function EventsRefs(){
  const inputRef=useRef(null); const [name,setName]=useState("");
  useEffect(()=>{ inputRef.current?.focus();           // componentDidMount equivalent
    return ()=>console.log("cleanup - componentWillUnmount equivalent"); },[]);
  useEffect(()=>{ document.title=name||"Students"; },[name]); // componentDidUpdate equivalent
  return <form onSubmit={e=>{e.preventDefault(); alert("Hello "+name);}}>
    <input ref={inputRef} value={name} onChange={e=>setName(e.target.value)} placeholder="Student name"/>
    <button type="submit">Submit</button></form>;
}
