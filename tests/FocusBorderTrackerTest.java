package dev.gbppimentel.thortools;

/** Host-only regression checks; no device or Android runtime required. */
public final class FocusBorderTrackerTest {
 static void eq(int expected,int actual){if(expected!=actual)throw new AssertionError("Expected "+expected+", got "+actual);}
 public static void main(String[] args){
  eq(4,FocusBorderTracker.parseFocusedDisplay("  FocusedDisplayId: 4\n"));
  eq(0,FocusBorderTracker.parseFocusedDisplay("Input Dispatcher State:\n  FocusedDisplayId: 0\n"));
  eq(-1,FocusBorderTracker.parseFocusedDisplay("FocusedDisplayId: -1\n"));
  eq(-1,FocusBorderTracker.parseFocusedDisplay("FocusedDisplayId: 99\n"));
  eq(-1,FocusBorderTracker.parseFocusedDisplay("permission denied"));
  eq(-1,FocusBorderTracker.parseFocusedDisplay("FocusedDisplayId: 9999999999999999999\n"));
  eq(-1,FocusBorderTracker.parseFocusedDisplay("Window focused=true, displayId=0\nWindow focused=true, displayId=4"));
  FocusBorderTracker t=new FocusBorderTracker();
  eq(-1,t.sample(0,0));eq(-1,t.sample(0,300)); // silent initial baseline
  for(int i=0;i<100;i++)eq(-1,t.sample(0,400+i*100)); // idle never replays
  eq(-1,t.sample(4,11000));eq(-1,t.sample(0,11100)); // transient rejected
  for(int i=0;i<100;i++)eq(-1,t.sample(i%2==0?4:0,12000+i*100)); // oscillation rejected
  eq(-1,t.sample(4,23000));eq(-1,t.sample(-1,23200));
  eq(-1,t.sample(4,23300));eq(-1,t.sample(4,23549));eq(4,t.sample(4,23550)); // ambiguity restarts settling
  eq(-1,t.sample(4,25000));eq(-1,t.sample(-1,26000));eq(-1,t.sample(4,27000)); // uncertainty retains confirmed state
  eq(-1,t.sample(0,28000));eq(0,t.sample(0,28250)); // genuine return works
  t.reset();eq(-1,t.sample(4,29000));eq(-1,t.sample(4,29250));
  t.acceptCommand(0);eq(0,t.confirmedDisplay());eq(-1,t.sample(0,30000));
  t.acceptCommand(0);eq(0,t.confirmedDisplay()); // repeated command remains valid for a direct pulse
  t.acceptCommand(99);eq(0,t.confirmedDisplay());
  System.out.println("Focus border regression checks passed");
 }
}
