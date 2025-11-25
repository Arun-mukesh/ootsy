package frontend;

import java.util.*;
import java.util.concurrent.*;

// Event class to log each action
class Event {
    final int floor;
    final String action;
    final double time;
    Event(int floor, String action, double time){
        this.floor = floor;
        this.action = action;
        this.time = time;
    }
}

// Elevator class
class Elevator {
    int currentFloor;
    int targetFloor;
    String name;
    boolean moving = false;
    Random rand = new Random();
    List<Event> log = new ArrayList<>();
    double totalTime = 0.0;

    // Timings
    static final double FLOOR_TRAVEL = 1.0;
    static final double SLOWDOWN    = 0.5;
    static final double DOOR_OPEN   = 1.0;
    static final double DOOR_CLOSE  = 1.0;
    static final double REACCEL     = 0.5;

    Elevator(String name, int start){
        this.name = name;
        this.currentFloor = start;
    }

    void setTarget(int target){
        this.targetFloor = target;
        this.moving = true;
    }

    boolean moveStep(){
        if(currentFloor == targetFloor){
            moving = false;
            return false;
        }
        int step = currentFloor < targetFloor ? 1 : -1;
        currentFloor += step;
        totalTime += FLOOR_TRAVEL;
        log.add(new Event(currentFloor, "Reached floor", totalTime));

        // Random intermediate stop
        if(rand.nextDouble() < 0.3 && currentFloor != targetFloor){
            performStop(currentFloor);
        }
        return true;
    }

    void performStop(int floor){
        log.add(new Event(floor, "Slowing down", totalTime));
        totalTime += SLOWDOWN;
        log.add(new Event(floor, "Doors opening", totalTime));
        totalTime += DOOR_OPEN;

        if(rand.nextDouble() < 0.5){
            int dest = rand.nextInt(11);
            log.add(new Event(floor, "Passenger boarded to floor "+dest, totalTime));
            totalTime += 0.2;
        }

        log.add(new Event(floor, "Doors closing", totalTime));
        totalTime += DOOR_CLOSE;

        log.add(new Event(floor, "Re-accelerating", totalTime));
        totalTime += REACCEL;

        log.add(new Event(floor, "Completed stop", totalTime));
    }

    List<Event> getLog(){ return log; }
    double getTotalTime(){ return totalTime; }
}

// Main simulation class
public class ElevatorSimulationFull {
    static final int MAX_FLOORS = 10;
    static final int FRAME_DELAY_MS = 400; // milliseconds

    public static void main(String[] args) throws InterruptedException {
        Scanner sc = new Scanner(System.in);
        Random rand = new Random();

        int start1 = rand.nextInt(MAX_FLOORS + 1);
        int start2 = rand.nextInt(MAX_FLOORS + 1);

        Elevator e1 = new Elevator("E1", start1);
        Elevator e2 = new Elevator("E2", start2);

        System.out.printf("Initial positions: Elevator 1 at %d, Elevator 2 at %d\n", start1, start2);
        System.out.print("Enter your floor (0-10): ");
        int userFloor = sc.nextInt();

        // Dispatch nearest elevator
        Elevator chosen = (Math.abs(userFloor - start1) <= Math.abs(userFloor - start2)) ? e1 : e2;
        chosen.setTarget(userFloor);

        System.out.printf("%s is dispatched to floor %d\n\n", chosen.name, userFloor);

        // Animate movement
        while(e1.moving || e2.moving){
            clearScreen();
            drawBuilding(e1, e2, MAX_FLOORS, userFloor);
            Thread.sleep(FRAME_DELAY_MS);
            if(e1.moving) e1.moveStep();
            if(e2.moving) e2.moveStep();
        }

        // Final frame
        clearScreen();
        drawBuilding(e1, e2, MAX_FLOORS, userFloor);

        // Event table for chosen elevator
        System.out.println("\nDetailed Event Log for " + chosen.name + ":");
        System.out.printf("%-6s | %-40s | %-6s%n","Floor","Action","Time(s)");
        System.out.println("--------------------------------------------------------------");
        for(Event e : chosen.getLog()){
            System.out.printf("%-6d | %-40s | %-6.1f%n", e.floor, e.action, e.time);
        }

        System.out.printf("\n%s reached your floor in %.1f seconds.\n", chosen.name, chosen.getTotalTime());
    }

    static void drawBuilding(Elevator e1, Elevator e2, int maxFloor, int userFloor){
        System.out.println("Building Elevator Simulation (Top floor " + maxFloor + ")");
        for(int f=maxFloor; f>=0; f--){
            String fStr = String.format("%2d |", f);
            String e1Str = (e1.currentFloor==f) ? "[E1]" : "    ";
            String e2Str = (e2.currentFloor==f) ? "[E2]" : "    ";
            String userStr = (f==userFloor) ? " <- YOU" : "";
            System.out.println(fStr + e1Str + e2Str + userStr);
        }
        System.out.println("-----------------------------------------");
    }

    // ANSI escape code to clear screen
    static void clearScreen(){
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}
