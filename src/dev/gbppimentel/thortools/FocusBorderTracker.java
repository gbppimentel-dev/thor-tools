package dev.gbppimentel.thortools;

/** Filters uncertain/short-lived focus samples independently of accessibility activity. */
final class FocusBorderTracker {
 static final long SETTLE_MS=250;
 private int confirmed=-1,pending=-1;
 private long pendingSince;
 static boolean supported(int display){return display==0||display==4;}
 // InputDispatcher has one global FocusedDisplayId even when each screen has a focused window.
 static int parseFocusedDisplay(String text){
  java.util.regex.Matcher match=java.util.regex.Pattern.compile("(?m)^\\s*FocusedDisplayId:\\s*(-?[0-9]+)\\s*$").matcher(text);
  if(!match.find())return -1;
  try{int display=Integer.parseInt(match.group(1));return supported(display)?display:-1;}
  catch(NumberFormatException e){return -1;}
 }
 int confirmedDisplay(){return confirmed;}
 int sample(int display,long now){
  if(!supported(display)){pending=-1;return -1;}
  if(display==confirmed){pending=-1;return -1;}
  if(display!=pending){pending=display;pendingSince=now;return -1;}
  if(now-pendingSince<SETTLE_MS)return -1;
  boolean initial=confirmed==-1;
  confirmed=display;pending=-1;
  // Connecting/re-enabling the service is not a user focus change.
  return initial?-1:display;
 }
 void acceptCommand(int display){if(supported(display)){confirmed=display;pending=-1;}}
 void reset(){confirmed=-1;pending=-1;}
}
