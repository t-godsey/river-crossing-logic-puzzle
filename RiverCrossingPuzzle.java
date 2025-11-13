package PrologVSOOP;

import java.util.*;

// I used Claude to help with creating this code

// Enum to represent the items that need to cross
enum Item {
    FARMER, WOLF, SHEEP, CABBAGE
}

// Enum to represent the river bank
enum Bank {
    LEFT, RIGHT
}

// Class representing the state of the puzzle
class PuzzleState {
    private Map<Item, Bank> positions;
    private Bank boatPosition;
    
    public PuzzleState() {
        positions = new HashMap<>();
        // Everyone starts on the left bank
        for (Item item : Item.values()) {
            positions.put(item, Bank.LEFT);
        }
        boatPosition = Bank.LEFT;
    }
    
    public PuzzleState(PuzzleState other) {
        this.positions = new HashMap<>(other.positions);
        this.boatPosition = other.boatPosition;
    }
    
    public Bank getPosition(Item item) {
        return positions.get(item);
    }
    
    public Bank getBoatPosition() {
        return boatPosition;
    }
    
    public void move(Item item) {
        Bank newBank = (boatPosition == Bank.LEFT) ? Bank.RIGHT : Bank.LEFT;
        positions.put(Item.FARMER, newBank);
        if (item != null) {
            positions.put(item, newBank);
        }
        boatPosition = newBank;
    }
    
    public boolean isSafe() {
        // Check if wolf and sheep are alone together
        if (positions.get(Item.WOLF) == positions.get(Item.SHEEP) &&
            positions.get(Item.FARMER) != positions.get(Item.WOLF)) {
            return false;
        }
        // Check if sheep and cabbage are alone together
        if (positions.get(Item.SHEEP) == positions.get(Item.CABBAGE) &&
            positions.get(Item.FARMER) != positions.get(Item.SHEEP)) {
            return false;
        }
        return true;
    }
    
    public boolean isGoalState() {
        return positions.values().stream().allMatch(bank -> bank == Bank.RIGHT);
    }
    
    public List<Item> getValidMoves() {
        List<Item> moves = new ArrayList<>();
        // Farmer can go alone
        moves.add(null);
        // Farmer can take items that are on the same bank
        for (Item item : new Item[]{Item.WOLF, Item.SHEEP, Item.CABBAGE}) {
            if (positions.get(item) == boatPosition) {
                moves.add(item);
            }
        }
        return moves;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Left Bank: ");
        for (Item item : Item.values()) {
            if (positions.get(item) == Bank.LEFT) {
                sb.append(item).append(" ");
            }
        }
        sb.append("\nRight Bank: ");
        for (Item item : Item.values()) {
            if (positions.get(item) == Bank.RIGHT) {
                sb.append(item).append(" ");
            }
        }
        sb.append("\nBoat at: ").append(boatPosition);
        return sb.toString();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PuzzleState)) return false;
        PuzzleState that = (PuzzleState) o;
        return positions.equals(that.positions) && boatPosition == that.boatPosition;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(positions, boatPosition);
    }
}

// Class to represent a move in the solution
class Move {
    private Item item;
    private Bank from;
    private Bank to;
    
    public Move(Item item, Bank from, Bank to) {
        this.item = item;
        this.from = from;
        this.to = to;
    }
    
    @Override
    public String toString() {
        if (item == null) {
            return String.format("Farmer travels alone from %s to %s", from, to);
        }
        return String.format("Farmer takes %s from %s to %s", item, from, to);
    }
}

// Main solver class
class RiverCrossingSolver {
    public List<Move> solve() {
        Queue<List<PuzzleState>> queue = new LinkedList<>();
        Set<PuzzleState> visited = new HashSet<>();
        
        PuzzleState initial = new PuzzleState();
        List<PuzzleState> initialPath = new ArrayList<>();
        initialPath.add(initial);
        queue.offer(initialPath);
        visited.add(initial);
        
        while (!queue.isEmpty()) {
            List<PuzzleState> path = queue.poll();
            PuzzleState current = path.get(path.size() - 1);
            
            if (current.isGoalState()) {
                return convertToMoves(path);
            }
            
            for (Item move : current.getValidMoves()) {
                PuzzleState next = new PuzzleState(current);
                next.move(move);
                
                if (next.isSafe() && !visited.contains(next)) {
                    visited.add(next);
                    List<PuzzleState> newPath = new ArrayList<>(path);
                    newPath.add(next);
                    queue.offer(newPath);
                }
            }
        }
        
        return null; // No solution found
    }
    
    private List<Move> convertToMoves(List<PuzzleState> path) {
        List<Move> moves = new ArrayList<>();
        for (int i = 1; i < path.size(); i++) {
            PuzzleState prev = path.get(i - 1);
            PuzzleState curr = path.get(i);
            
            Bank from = prev.getBoatPosition();
            Bank to = curr.getBoatPosition();
            
            // Find what moved
            Item moved = null;
            for (Item item : new Item[]{Item.WOLF, Item.SHEEP, Item.CABBAGE}) {
                if (prev.getPosition(item) != curr.getPosition(item)) {
                    moved = item;
                    break;
                }
            }
            
            moves.add(new Move(moved, from, to));
        }
        return moves;
    }
}

// Main class to run the program
public class RiverCrossingPuzzle {
    public static void main(String[] args) {
        System.out.println("=== River Crossing Puzzle Solver ===\n");
        System.out.println("Initial Problem:");
        System.out.println("- Farmer, Wolf, Sheep, and Cabbage need to cross the river");
        System.out.println("- Boat holds farmer + one other item");
        System.out.println("- Wolf will eat sheep if left alone");
        System.out.println("- Sheep will eat cabbage if left alone\n");
        
        RiverCrossingSolver solver = new RiverCrossingSolver();
        List<Move> solution = solver.solve();
        
        if (solution != null) {
            System.out.println("Solution found in " + solution.size() + " moves:\n");
            for (int i = 0; i < solution.size(); i++) {
                System.out.println("Step " + (i + 1) + ": " + solution.get(i));
            }
        } else {
            System.out.println("No solution found!");
        }
    }
}