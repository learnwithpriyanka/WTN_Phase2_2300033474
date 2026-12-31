// Basic Node.js server using the http module - returns student JSON.
// Run: node node-server.js  then open http://localhost:3001/students
const http=require("http"); const fs=require("fs");
const students=[{studentId:1,studentName:"Priyanka",department:"CSE",marks:92}];
http.createServer((req,res)=>{
  if(req.url==="/students"){ res.writeHead(200,{"Content-Type":"application/json"});
    res.end(JSON.stringify(students)); }
  else { res.writeHead(404); res.end("Not found"); }
}).listen(3001,()=>console.log("Server running on http://localhost:3001"));
// Notes: modules = reusable files (require/import); npm = package manager;
// Buffer = raw binary data; Streams = data in chunks; fs = file system access.
