// Higher Order Component: wraps a component and adds logging behaviour.
export function withLogger(Wrapped){
  return function Logged(props){ console.log("Rendering",Wrapped.name,props);
    return <Wrapped {...props}/>; };
}
// Render Props: component shares logic through a function-as-child.
export function DataProvider({data,children}){ return children(data); }
// Comparison: normal components reuse UI; HOCs reuse behaviour by wrapping;
// render props reuse logic by passing a render function - more flexible, no wrapper nesting.
