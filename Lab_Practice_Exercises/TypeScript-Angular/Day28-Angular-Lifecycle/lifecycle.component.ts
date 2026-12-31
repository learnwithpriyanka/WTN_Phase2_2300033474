import { Component, Input, OnChanges, OnInit, DoCheck, AfterContentInit,
         AfterContentChecked, AfterViewInit, AfterViewChecked, OnDestroy, SimpleChanges } from "@angular/core";
@Component({ selector:"app-lifecycle", standalone:true, template:`<p>{{ studentName }}</p>` })
export class LifecycleComponent implements OnChanges,OnInit,DoCheck,AfterContentInit,
    AfterContentChecked,AfterViewInit,AfterViewChecked,OnDestroy {
  @Input() studentName=""; students:any[]=[]; private timer:any;
  ngOnChanges(c:SimpleChanges){ console.log("ngOnChanges",c); }
  ngOnInit(){ console.log("ngOnInit - load students"); this.students=[{name:"Priyanka"}];
              this.timer=setInterval(()=>{},5000); }
  ngDoCheck(){ console.log("ngDoCheck"); }
  ngAfterContentInit(){ console.log("ngAfterContentInit"); }
  ngAfterContentChecked(){ console.log("ngAfterContentChecked"); }
  ngAfterViewInit(){ console.log("ngAfterViewInit"); }
  ngAfterViewChecked(){ console.log("ngAfterViewChecked"); }
  ngOnDestroy(){ console.log("ngOnDestroy - cleanup"); clearInterval(this.timer); }
}
