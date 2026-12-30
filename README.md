# JAVATRON

![Two light cycles racing until one hits a trail](javatron.gif)

A Tron light-cycle game for two players on one keyboard. Don't hit a wall or a trail, even your own. First to 3 rounds wins.

## Play it

You need Java (JDK 8 or newer). From the main folder:

```
javac -d out JAVATRON/src/javatron/*.java
java -cp out javatron.MainMenu
```

Player 1 uses WASD, player 2 uses the arrow keys. P pauses, Esc goes back to the menu.

## Where it came from

Four of us started this in 2016: hhscgups, katjimenez98, shivamdesai1 and umairsay. We got as far as a menu, a grid and bikes that moved, but never a full match. In 2026 it was finished, with most of the game code rewritten and keyboard controls instead of Xbox controllers. I just wanted to realize those kids' vision.

Our last 2016 version and the drafts are in [`2016`](2016). The Tron background and other pictures in there aren't ours.
