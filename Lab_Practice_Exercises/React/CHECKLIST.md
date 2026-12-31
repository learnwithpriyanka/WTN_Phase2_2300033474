# React JS · 9 topics, 40 exercises

[Lab index](../README.md) · Student Management System · Use the Spring REST endpoints from the [backend track](../Backend/README.md) for integration.

## R01 · Project setup

- [x] 1. Install Node.js and npm and check their versions.
- [x] 2. Create and start a React project. The handout permits Vite when approved and notes the deprecation of Create React App.
- [x] 3. Explain `package.json`, `src/`, `public/`, `App.jsx` and `main.jsx`.
- [x] 4. Display student information in a `Welcome` component.

## R02 · Components and JSX

- [x] 1. Create `Header`, `Footer`, `StudentList` and `StudentDetails`.
- [x] 2. Compose them in `App.jsx`.
- [x] 3. Build a reusable `StudentCard`.
- [x] 4. Display five student records with the components.

## R03 · Props and state

- [x] 1. Pass student ID, name, department and marks to `StudentCard` through props.
- [x] 2. Build a counter using `useState`.
- [x] 3. Accept marks and calculate total, average and pass/fail status.
- [x] 4. Filter a student list using a search value held in state.

## R04 · Events, refs and lifecycle

- [x] 1. Handle `onClick`, `onChange` and `onSubmit`.
- [x] 2. Use `useRef` to access an input element, focus it and read its value.
- [x] 3. Trace `componentDidMount`, `componentDidUpdate` and `componentWillUnmount`.
- [x] 4. Recreate the lifecycle behavior using `useEffect` and cleanup.

## R05 · Component composition and forms

- [x] 1. Build a reusable registration form for name, roll number, email, department and gender.
- [x] 2. Implement a controlled version.
- [x] 3. Implement an uncontrolled version.
- [x] 4. Validate required fields, email and roll number.
- [x] 5. Display the submitted details.

## R06 · Higher-order components and render props

- [x] 1. Create `withLogger`.
- [x] 2. Wrap `StudentList` and `CourseList` in it.
- [x] 3. Implement a render-prop example.
- [x] 4. Compare plain components, higher-order components and render props.

## R07 · Context and routing

- [x] 1. Create Home, Student, Courses and About pages.
- [x] 2. Connect them using React Router.
- [x] 3. Share state through a context provider.
- [x] 4. Implement authentication context.
- [x] 5. Protect the student dashboard route and check signed-in and signed-out navigation.

## R08 · Routing and Node.js practice

- [x] 1. Add nested routes.
- [x] 2. Route to a student detail page using a dynamic student ID.
- [x] 3. Navigate between pages.
- [x] 4. Create a standalone lab server using Node's `http` module.
- [x] 5. Explore modules, npm, buffers, streams and the file system.
- [x] 6. Serve a JSON student record in this standalone exercise.

## R09 · Evaluation and backend integration

- [x] 1. Connect React to Spring Boot via `fetch` or Axios.
- [x] 2. Add student registration, listing, edit, deletion and search.
- [x] 3. Show loading and error states.
- [x] 4. Complete the React Student Management mini-project.

**Evidence:** GitHub link, screenshots, source and a demonstration of the API integration.
